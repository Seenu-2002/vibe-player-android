package com.seenu.dev.android.vibeplayer.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object FileUtils {
    suspend fun copyUriToCache(
        context: Context,
        uri: Uri,
        fileName: String = "img_${System.currentTimeMillis()}"
    ): File {
        return withContext(Dispatchers.IO) {
            val cacheFile = File(context.cacheDir, fileName)
            if (cacheFile.exists()) {
                cacheFile.delete()
            }

            context.contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input) { "Unable to open URI: $uri" }

                cacheFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            cacheFile
        }
    }
}