package com.example.projec.helpar

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

object FileUtils {

    // ===============================
    // ⬅️ INI KODE LAMA (JANGAN DIHAPUS)
    // ===============================
    fun getPath(context: Context, uri: Uri): String {
        var path = ""
        val projection = arrayOf(MediaStore.Images.Media.DATA)
        val cursor: Cursor? =
            context.contentResolver.query(uri, projection, null, null, null)
        cursor?.let {
            if (it.moveToFirst()) {
                val index = it.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                path = it.getString(index)
            }
            it.close()
        }
        return path
    }

    // ===============================
    // ✅ TAMBAHAN BARU (UNTUK PROFILE)
    // ===============================
    fun from(context: Context, uri: Uri): File {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Tidak bisa membuka URI")

        val tempFile = File.createTempFile("upload_", ".jpg", context.cacheDir)
        val outputStream = FileOutputStream(tempFile)

        inputStream.copyTo(outputStream)

        inputStream.close()
        outputStream.close()

        return tempFile
    }
}
