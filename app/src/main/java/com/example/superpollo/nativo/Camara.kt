package com.example.superpollo.nativo

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
object Camara {

    fun crearArchivoFoto(context: Context, idGalpon: Int): File {
        val carpeta = File(context.filesDir, "fotos").apply { mkdirs() }
        return File(carpeta, "galpon_${idGalpon}_${System.currentTimeMillis()}.jpg")
    }

    fun uriSegura(context: Context, archivo: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
}
