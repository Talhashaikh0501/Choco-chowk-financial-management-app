package com.chocochowk.admin.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Full local backup archive. The archive contains a versioned JSON manifest and the
 * private bill-photo files. Restore replaces the current local database atomically.
 */
object BackupManager {
    private const val BACKUP_FORMAT = "cc-admin-backup"
    private const val BACKUP_VERSION = 1
    private const val MANIFEST_ENTRY = "backup.json"
    private const val MAX_MANIFEST_BYTES = 20L * 1024L * 1024L
    private const val MAX_PHOTO_BYTES = 20L * 1024L * 1024L
    private const val MAX_TOTAL_PHOTO_BYTES = 250L * 1024L * 1024L

    suspend fun exportBackup(
        context: Context,
        destination: Uri,
        database: CCAdminDatabase
    ) = withContext(Dispatchers.IO) {
        val events = database.eventDao().getAll()
        val accounts = database.dailyAccountDao().getAll()
        val expenses = database.expenseDao().getAll()
        val photos = database.expensePhotoDao().getAll()
        val inventory = database.inventoryDao().getAll()
        val shoppingLists = database.shoppingDao().getAllLists()
        val shoppingItems = database.shoppingDao().getAllItems()

        val photoFiles = photos.map { photo ->
            val file = checkedPrivatePhotoFile(context, photo.filePath)
            require(file.isFile) { "A saved bill photo is missing: " + photo.id }
            require(file.length() <= MAX_PHOTO_BYTES) {
                "A saved bill photo exceeds the 20 MB backup limit: " + photo.id
            }
            val extension = file.extension.lowercase().takeIf {
                it.matches(Regex("[a-z0-9]{2,5}"))
            } ?: "img"
            val entryName = "photos/" + photo.id + "." + extension
            Triple(photo, file, entryName)
        }
        val totalPhotoBytes = photoFiles.sumOf { it.second.length() }
        require(totalPhotoBytes <= MAX_TOTAL_PHOTO_BYTES) {
            "Bill photos exceed the 250 MB total backup limit. Remove or export some older photos first."
        }

        val manifest = JSONObject().apply {
            put("format", BACKUP_FORMAT)
            put("version", BACKUP_VERSION)
            put("createdAtEpochMillis", System.currentTimeMillis())
            put("events", JSONArray().apply { events.forEach { put(eventJson(it)) } })
            put("dailyAccounts", JSONArray().apply { accounts.forEach { put(accountJson(it)) } })
            put("expenses", JSONArray().apply { expenses.forEach { put(expenseJson(it)) } })
            put("expensePhotos", JSONArray().apply {
                photoFiles.forEach { (photo, _, entryName) ->
                    put(photoJson(photo, entryName))
                }
            })
            put("inventoryItems", JSONArray().apply { inventory.forEach { put(inventoryJson(it)) } })
            put("shoppingLists", JSONArray().apply { shoppingLists.forEach { put(shoppingListJson(it)) } })
            put("shoppingItems", JSONArray().apply { shoppingItems.forEach { put(shoppingItemJson(it)) } })
        }
        val manifestBytes = manifest.toString().toByteArray(Charsets.UTF_8)
        require(manifestBytes.size <= MAX_MANIFEST_BYTES) { "The backup manifest is unexpectedly large." }

        val output = context.contentResolver.openOutputStream(destination)
            ?: error("Unable to open the selected backup destination.")
        ZipOutputStream(BufferedOutputStream(output)).use { zip ->
            zip.putNextEntry(ZipEntry(MANIFEST_ENTRY))
            zip.write(manifestBytes)
            zip.closeEntry()

            photoFiles.forEach { (_, file, entryName) ->
                zip.putNextEntry(ZipEntry(entryName))
                file.inputStream().buffered().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
    }

    suspend fun restoreBackup(
        context: Context,
        source: Uri,
        database: CCAdminDatabase
    ) = withContext(Dispatchers.IO) {
        val staging = File(context.cacheDir, "cc-admin-restore-" + UUID.randomUUID())
        check(staging.mkdirs()) { "Unable to create temporary restore storage." }

        val copiedFiles = mutableListOf<File>()
        val oldPhotoPaths: Set<String>
        try {
            val manifestBytes = ByteArrayOutputStream()
            val stagedPhotos = mutableMapOf<String, File>()
            var totalPhotoBytes = 0L
            var foundManifest = false

            val input = context.contentResolver.openInputStream(source)
                ?: error("Unable to read the selected backup.")
            ZipInputStream(BufferedInputStream(input)).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    require(!entry.isDirectory) { "Unexpected folder entry in backup." }

                    when {
                        entry.name == MANIFEST_ENTRY -> {
                            require(!foundManifest) { "Backup contains duplicate manifests." }
                            foundManifest = true
                            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                            var count = 0L
                            while (true) {
                                val read = zip.read(buffer)
                                if (read < 0) break
                                count += read
                                require(count <= MAX_MANIFEST_BYTES) { "Backup manifest exceeds the size limit." }
                                manifestBytes.write(buffer, 0, read)
                            }
                        }
                        entry.name.matches(Regex("photos/[A-Za-z0-9-]{1,80}\\.[a-z0-9]{2,5}")) -> {
                            val destination = File(staging, entry.name.substringAfter("photos/"))
                            FileOutputStream(destination).use { fileOutput ->
                                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                                var count = 0L
                                while (true) {
                                    val read = zip.read(buffer)
                                    if (read < 0) break
                                    count += read
                                    totalPhotoBytes += read
                                    require(count <= MAX_PHOTO_BYTES) { "A bill photo exceeds the 20 MB backup limit." }
                                    require(totalPhotoBytes <= MAX_TOTAL_PHOTO_BYTES) {
                                        "Backup photos exceed the 250 MB total limit."
                                    }
                                    fileOutput.write(buffer, 0, read)
                                }
                                fileOutput.fd.sync()
                            }
                            require(stagedPhotos.put(entry.name, destination) == null) {
                                "Backup contains duplicate photo file entries."
                            }
                        }
                        else -> error("Backup contains an unexpected entry: " + entry.name)
                    }
                    zip.closeEntry()
                }
            }

            require(foundManifest && manifestBytes.size() > 0) { "This ZIP does not contain a C.C. Admin backup." }
            val manifest = JSONObject(manifestBytes.toString(Charsets.UTF_8.name()))
            require(manifest.getString("format") == BACKUP_FORMAT) { "This file is not a C.C. Admin backup." }
            require(manifest.getInt("version") == BACKUP_VERSION) {
                "This backup version is not supported by this app version."
            }

            val events = parseArray(manifest, "events", ::parseEvent)
            val accounts = parseArray(manifest, "dailyAccounts", ::parseAccount)
            val expenses = parseArray(manifest, "expenses", ::parseExpense)
            val inventory = parseArray(manifest, "inventoryItems", ::parseInventory)
            val shoppingLists = parseArray(manifest, "shoppingLists", ::parseShoppingList)
            val shoppingItems = parseArray(manifest, "shoppingItems", ::parseShoppingItem)

            val expenseIds = expenses.map { it.id }.toSet()
            val eventIds = events.map { it.id }.toSet()
            val inventoryIds = inventory.map { it.id }.toSet()
            val listIds = shoppingLists.map { it.id }.toSet()
            require(accounts.all { it.eventId in eventIds }) { "A daily account references a missing event." }
            require(expenses.all { it.eventId in eventIds }) { "An expense references a missing event." }
            require(photosAreUniqueAndValid(manifest.getJSONArray("expensePhotos"), expenseIds)) {
                "A bill photo references a missing expense or has duplicate metadata."
            }
            val photoArray = manifest.getJSONArray("expensePhotos")
            val expectedPhotoEntries = (0 until photoArray.length())
                .map { photoArray.getJSONObject(it).getString("fileEntry") }
                .toSet()
            require(stagedPhotos.keys == expectedPhotoEntries) {
                "Backup contains missing or unreferenced bill photo files."
            }
            require(shoppingLists.all { it.eventId in eventIds }) { "A shopping list references a missing event." }
            require(shoppingItems.all {
                it.shoppingListId in listIds &&
                    (it.inventoryItemId == null || it.inventoryItemId in inventoryIds) &&
                    (it.generatedExpenseId == null || it.generatedExpenseId in expenseIds)
            }) { "A shopping item references missing backup data." }

            val oldPhotos = database.expensePhotoDao().getAll()
            oldPhotoPaths = oldPhotos.map { it.filePath }.toSet()

            val restoredPhotos = mutableListOf<ExpensePhotoEntity>()
            for (index in 0 until photoArray.length()) {
                val item = photoArray.getJSONObject(index)
                val id = item.getString("id")
                val expenseId = item.getString("expenseId")
                val addedAt = item.getLong("addedAtEpochMillis")
                val entryName = item.getString("fileEntry")
                val staged = stagedPhotos[entryName]
                    ?: error("A bill photo is missing from the backup: " + id)
                val extension = entryName.substringAfterLast('.')
                val directory = File(context.filesDir, "expense-photos/$expenseId")
                if (!directory.exists()) {
                    check(directory.mkdirs()) { "Unable to create private photo storage." }
                }
                val destination = File(directory, UUID.randomUUID().toString() + "." + extension).canonicalFile
                val allowedRoot = File(context.filesDir, "expense-photos").canonicalFile
                require(destination.path.startsWith(allowedRoot.path + File.separator)) {
                    "Invalid bill photo destination in backup."
                }
                try {
                    staged.inputStream().buffered().use { source ->
                        FileOutputStream(destination).use { output ->
                            source.copyTo(output)
                            output.fd.sync()
                        }
                    }
                    copiedFiles += destination
                } catch (exception: Exception) {
                    destination.delete()
                    throw exception
                }
                restoredPhotos += ExpensePhotoEntity(
                    id = id,
                    expenseId = expenseId,
                    filePath = destination.absolutePath,
                    addedAtEpochMillis = addedAt
                )
            }

            database.withTransaction {
                database.shoppingDao().clearAllItems()
                database.shoppingDao().clearAllLists()
                database.expensePhotoDao().clearAll()
                database.expenseDao().clearAll()
                database.dailyAccountDao().clearAll()
                database.inventoryDao().clearAll()
                database.eventDao().clearAll()

                if (events.isNotEmpty()) database.eventDao().insertAll(events)
                if (inventory.isNotEmpty()) database.inventoryDao().insertAll(inventory)
                if (accounts.isNotEmpty()) database.dailyAccountDao().insertAll(accounts)
                if (expenses.isNotEmpty()) database.expenseDao().insertAll(expenses)
                if (restoredPhotos.isNotEmpty()) database.expensePhotoDao().insertAll(restoredPhotos)
                if (shoppingLists.isNotEmpty()) database.shoppingDao().insertLists(shoppingLists)
                if (shoppingItems.isNotEmpty()) database.shoppingDao().insertItems(shoppingItems)
            }

            // Remove old attachment files only after the database replacement has committed.
            oldPhotoPaths
                .filterNot { oldPath -> restoredPhotos.any { it.filePath == oldPath } }
                .forEach { oldPath ->
                    runCatching { ExpensePhotoStorage.deleteFromAppStorage(context, oldPath) }
                }
        } catch (exception: Exception) {
            copiedFiles.forEach { it.delete() }
            throw exception
        } finally {
            staging.deleteRecursively()
        }
    }

    private fun checkedPrivatePhotoFile(context: Context, path: String): File {
        val root = File(context.filesDir, "expense-photos").canonicalFile
        val file = File(path).canonicalFile
        require(file.path.startsWith(root.path + File.separator)) {
            "A bill photo is outside private app storage."
        }
        return file
    }

    private fun photosAreUniqueAndValid(array: JSONArray, expenseIds: Set<String>): Boolean {
        val seenIds = mutableSetOf<String>()
        val seenEntries = mutableSetOf<String>()
        for (index in 0 until array.length()) {
            val item = array.getJSONObject(index)
            val id = item.optString("id")
            val expenseId = item.optString("expenseId")
            val entry = item.optString("fileEntry")
            if (!id.matches(Regex("[A-Za-z0-9-]{1,80}"))) return false
            if (!expenseId.matches(Regex("[A-Za-z0-9-]{1,80}"))) return false
            if (expenseId !in expenseIds) return false
            if (!entry.matches(Regex("photos/[A-Za-z0-9-]{1,80}\\.[a-z0-9]{2,5}"))) return false
            if (entry.substringAfter("photos/").substringBeforeLast('.') != id) return false
            if (!seenIds.add(id) || !seenEntries.add(entry)) return false
        }
        return true
    }

    private fun <T> parseArray(root: JSONObject, key: String, parser: (JSONObject) -> T): List<T> {
        val array = root.getJSONArray(key)
        return (0 until array.length()).map { parser(array.getJSONObject(it)) }
    }

    private fun eventJson(value: EventEntity) = JSONObject().apply {
        put("id", value.id)
        put("name", value.name)
        put("venue", value.venue)
        put("startDate", value.startDate)
        put("endDate", value.endDate)
        put("description", value.description)
        put("isCompleted", value.isCompleted)
        put("createdAtEpochMillis", value.createdAtEpochMillis)
        put("completedAtEpochMillis", value.completedAtEpochMillis ?: JSONObject.NULL)
    }

    private fun parseEvent(value: JSONObject) = EventEntity(
        id = value.getString("id"),
        name = value.getString("name"),
        venue = value.getString("venue"),
        startDate = value.getString("startDate"),
        endDate = value.getString("endDate"),
        description = value.getString("description"),
        isCompleted = value.getBoolean("isCompleted"),
        createdAtEpochMillis = value.getLong("createdAtEpochMillis"),
        completedAtEpochMillis = nullableLong(value, "completedAtEpochMillis")
    )

    private fun accountJson(value: DailyAccountEntity) = JSONObject().apply {
        put("id", value.id)
        put("eventId", value.eventId)
        put("date", value.date)
        put("cashSalesPaise", value.cashSalesPaise)
        put("upiSalesPaise", value.upiSalesPaise)
        put("remarks", value.remarks)
        put("updatedAtEpochMillis", value.updatedAtEpochMillis)
    }

    private fun parseAccount(value: JSONObject) = DailyAccountEntity(
        id = value.getString("id"),
        eventId = value.getString("eventId"),
        date = value.getString("date"),
        cashSalesPaise = value.getLong("cashSalesPaise"),
        upiSalesPaise = value.getLong("upiSalesPaise"),
        remarks = value.getString("remarks"),
        updatedAtEpochMillis = value.getLong("updatedAtEpochMillis")
    )

    private fun expenseJson(value: ExpenseEntity) = JSONObject().apply {
        put("id", value.id)
        put("eventId", value.eventId)
        put("expenseDate", value.expenseDate)
        put("title", value.title)
        put("category", value.category)
        put("amountPaise", value.amountPaise)
        put("notes", value.notes)
        put("isOneTime", value.isOneTime)
        put("createdAtEpochMillis", value.createdAtEpochMillis)
    }

    private fun parseExpense(value: JSONObject) = ExpenseEntity(
        id = value.getString("id"),
        eventId = value.getString("eventId"),
        expenseDate = value.getString("expenseDate"),
        title = value.getString("title"),
        category = value.getString("category"),
        amountPaise = value.getLong("amountPaise"),
        notes = value.getString("notes"),
        isOneTime = value.getBoolean("isOneTime"),
        createdAtEpochMillis = value.getLong("createdAtEpochMillis")
    )

    private fun photoJson(value: ExpensePhotoEntity, entryName: String) = JSONObject().apply {
        put("id", value.id)
        put("expenseId", value.expenseId)
        put("fileEntry", entryName)
        put("addedAtEpochMillis", value.addedAtEpochMillis)
    }

    private fun inventoryJson(value: InventoryItemEntity) = JSONObject().apply {
        put("id", value.id)
        put("name", value.name)
        put("category", value.category)
        put("unit", value.unit)
        put("currentPricePaise", value.currentPricePaise)
        put("shopName", value.shopName)
        put("shopLocation", value.shopLocation)
        put("supplierContact", value.supplierContact)
        put("notes", value.notes)
        put("lastUpdatedEpochMillis", value.lastUpdatedEpochMillis)
    }

    private fun parseInventory(value: JSONObject) = InventoryItemEntity(
        id = value.getString("id"),
        name = value.getString("name"),
        category = value.getString("category"),
        unit = value.getString("unit"),
        currentPricePaise = value.getLong("currentPricePaise"),
        shopName = value.getString("shopName"),
        shopLocation = value.getString("shopLocation"),
        supplierContact = value.getString("supplierContact"),
        notes = value.getString("notes"),
        lastUpdatedEpochMillis = value.getLong("lastUpdatedEpochMillis")
    )

    private fun shoppingListJson(value: ShoppingListEntity) = JSONObject().apply {
        put("id", value.id)
        put("eventId", value.eventId)
        put("intendedDate", value.intendedDate)
        put("notes", value.notes)
        put("createdAtEpochMillis", value.createdAtEpochMillis)
    }

    private fun parseShoppingList(value: JSONObject) = ShoppingListEntity(
        id = value.getString("id"),
        eventId = value.getString("eventId"),
        intendedDate = value.getString("intendedDate"),
        notes = value.getString("notes"),
        createdAtEpochMillis = value.getLong("createdAtEpochMillis")
    )

    private fun shoppingItemJson(value: ShoppingItemEntity) = JSONObject().apply {
        put("id", value.id)
        put("shoppingListId", value.shoppingListId)
        put("inventoryItemId", value.inventoryItemId ?: JSONObject.NULL)
        put("itemName", value.itemName)
        put("quantity", value.quantity)
        put("estimatedPricePaise", value.estimatedPricePaise)
        put("shopName", value.shopName)
        put("isPurchased", value.isPurchased)
        put("actualPricePaise", value.actualPricePaise ?: JSONObject.NULL)
        put("generatedExpenseId", value.generatedExpenseId ?: JSONObject.NULL)
    }

    private fun parseShoppingItem(value: JSONObject) = ShoppingItemEntity(
        id = value.getString("id"),
        shoppingListId = value.getString("shoppingListId"),
        inventoryItemId = nullableString(value, "inventoryItemId"),
        itemName = value.getString("itemName"),
        quantity = value.getString("quantity"),
        estimatedPricePaise = value.getLong("estimatedPricePaise"),
        shopName = value.getString("shopName"),
        isPurchased = value.getBoolean("isPurchased"),
        actualPricePaise = nullableLong(value, "actualPricePaise"),
        generatedExpenseId = nullableString(value, "generatedExpenseId")
    )

    private fun nullableLong(value: JSONObject, key: String): Long? =
        if (value.isNull(key)) null else value.getLong(key)

    private fun nullableString(value: JSONObject, key: String): String? =
        if (value.isNull(key)) null else value.getString(key)
}
