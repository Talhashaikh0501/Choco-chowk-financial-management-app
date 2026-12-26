package com.chocochowk.admin.data

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ExpensePhotoStorage {
    private const val MAX_PHOTO_BYTES = 20L * 1024L * 1024L

    suspend fun copyIntoAppStorage(
        context: Context,
        expenseId: String,
        sourceUri: Uri
    ): String = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(sourceUri)
            ?: throw IllegalArgumentException("Unable to identify the selected image type.")
        require(mimeType.startsWith("image/")) { "Only image files can be attached to an expense." }

        val extension = MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(mimeType)
            ?.lowercase()
            ?.takeIf { it.matches(Regex("[a-z0-9]{2,5}")) }
            ?: "img"

        val expenseDirectory = File(context.filesDir, "expense-photos/$expenseId")
        if (!expenseDirectory.exists() && !expenseDirectory.mkdirs()) {
            throw IllegalStateException("Unable to create private expense photo storage.")
        }

        val destination = File(expenseDirectory, UUID.randomUUID().toString() + "." + extension)
        try {
            val input = resolver.openInputStream(sourceUri)
                ?: throw IllegalArgumentException("Unable to read the selected image.")
            input.use { source ->
                FileOutputStream(destination).use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var total = 0L
                    while (true) {
                        val read = source.read(buffer)
                        if (read < 0) break
                        total += read
                        require(total <= MAX_PHOTO_BYTES) {
                            "Each bill photo must be 20 MB or smaller."
                        }
                        output.write(buffer, 0, read)
                    }
                    output.fd.sync()
                }
            }
            destination.absolutePath
        } catch (exception: Exception) {
            destination.delete()
            throw exception
        }
    }

    suspend fun deleteFromAppStorage(context: Context, path: String) =
        withContext(Dispatchers.IO) {
            val root = File(context.filesDir, "expense-photos").canonicalFile
            val file = File(path).canonicalFile
            require(file.path.startsWith(root.path + File.separator)) {
                "The selected photo is outside private expense storage."
            }
            file.delete()
            file.parentFile?.takeIf { it.exists() && it.list().isNullOrEmpty() }?.delete()
        }
}
