package com.example.vaivoltaapp.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.core.graphics.scale
import androidx.core.net.toUri
import androidx.exifinterface.media.ExifInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fotos dos objetos ficam no armazenamento interno do app (files/photos), reduzidas a no máximo
 * 1600 px e JPEG 85%. Nada vai para a galeria pública e nenhuma permissão de armazenamento é pedida.
 */
@Singleton
class PhotoStorage @Inject constructor(@ApplicationContext private val context: Context) {

    private val dir get() = File(context.filesDir, "photos").apply { mkdirs() }

    /** Arquivo temporário para a câmera escrever (via FileProvider). */
    fun newCameraUri(): Uri {
        val file = File(File(context.cacheDir, "camera").apply { mkdirs() }, "capture-${UUID.randomUUID()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    /** Copia e reduz a imagem escolhida. Devolve o URI file:// salvo, ou null se não deu para ler. */
    suspend fun import(source: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0) return@runCatching null
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2
            val bitmap = context.contentResolver.openInputStream(source)?.use {
                BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
            } ?: return@runCatching null
            val rotated = bitmap.rotate(orientation(source))
            val scaled = rotated.fit(MAX_SIDE)
            val out = File(dir, "${UUID.randomUUID()}.jpg")
            out.outputStream().use { scaled.compress(Bitmap.CompressFormat.JPEG, 85, it) }
            Uri.fromFile(out).toString()
        }.getOrNull().also { clearCameraCache() }
    }

    /** A foto da câmera já foi copiada (ou descartada): o temporário em cache/camera não serve mais. */
    private fun clearCameraCache() {
        File(context.cacheDir, "camera").listFiles()?.forEach { it.delete() }
    }

    fun delete(uri: String) {
        val path = uri.toUri().path ?: return
        val file = File(path)
        if (file.parentFile == dir) file.delete()
    }

    private fun orientation(uri: Uri): Int = runCatching {
        context.contentResolver.openInputStream(uri)?.use {
            ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }
    }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

    private fun Bitmap.rotate(exif: Int): Bitmap {
        val degrees = when (exif) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return this
        }
        return Bitmap.createBitmap(this, 0, 0, width, height, Matrix().apply { postRotate(degrees) }, true)
    }

    private fun Bitmap.fit(max: Int): Bitmap {
        val side = maxOf(width, height)
        if (side <= max) return this
        val ratio = max.toFloat() / side
        return scale((width * ratio).toInt(), (height * ratio).toInt())
    }

    companion object {
        private const val MAX_SIDE = 1600
    }
}
