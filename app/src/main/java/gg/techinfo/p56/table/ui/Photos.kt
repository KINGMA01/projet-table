package gg.techinfo.p56.table.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.io.ByteArrayOutputStream

fun encoderPhoto(bitmap: Bitmap): String {
    val flux = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, flux)
    return Base64.encodeToString(flux.toByteArray(), Base64.NO_WRAP)
}

fun decoderPhoto(photo: String): Bitmap? {
    if (photo.isBlank()) return null
    return try {
        val octets = Base64.decode(photo, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(octets, 0, octets.size)
    } catch (e: IllegalArgumentException) {
        null
    }
}
