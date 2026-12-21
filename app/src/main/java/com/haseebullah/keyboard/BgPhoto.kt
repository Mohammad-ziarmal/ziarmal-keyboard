package com.haseebullah.keyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import java.io.File
import java.io.FileOutputStream

/** v6: Haseebullah's own photo as the keyboard background, behind the letters.
 *  The picked photo is copied into the app's private folder on the phone
 *  only — no internet, no permission, never sent anywhere. */
object BgPhoto {
    private const val FILE = "bg_photo.jpg"
    private var cached: Bitmap? = null
    private var cachedStamp = 0L
    private var cachedBlur = -1

    fun file(ctx: Context): File = File(ctx.filesDir, FILE)
    fun exists(ctx: Context): Boolean = file(ctx).exists() && file(ctx).length() > 0

    fun remove(ctx: Context) {
        try { file(ctx).delete() } catch (e: Exception) { /* ignore */ }
        // Also hide the built-in profile photo until he picks one again.
        Prefs.setBool(ctx, "bg_off", true)
        cached = null; cachedStamp = 0L; cachedBlur = -1
    }

    /** Put Haseebullah's own profile photo (built into the app) back on. */
    fun useProfile(ctx: Context) {
        try { file(ctx).delete() } catch (e: Exception) { /* ignore */ }
        Prefs.setBool(ctx, "bg_off", false)
        cached = null; cachedStamp = 0L; cachedBlur = -1
    }

    fun usingProfile(ctx: Context): Boolean =
        !exists(ctx) && !Prefs.bool(ctx, "bg_off", false)

    /** Copy the gallery photo in, upright (EXIF), downscaled to max 1440px. */
    fun save(ctx: Context, uri: Uri): Boolean {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            ctx.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            } ?: return false
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= 1440 ||
                bounds.outHeight / (sample * 2) >= 1440
            ) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            var bmp = ctx.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            } ?: return false
            // Upright it the way the camera saved it.
            // ExifInterface(InputStream) needs Android 7+; on Android 5/6
            // keep the photo as-is (still works, may need re-pick if rotated).
            try {
                if (Build.VERSION.SDK_INT >= 24) ctx.contentResolver.openInputStream(uri)?.use { input ->
                    val exif = ExifInterface(input)
                    val orient = exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
                    )
                    val matrix = Matrix()
                    when (orient) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
                    }
                    if (!matrix.isIdentity) {
                        val rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)
                        if (rotated !== bmp) bmp.recycle()
                        bmp = rotated
                    }
                }
            } catch (e: Exception) { /* keep as-is */ }
            FileOutputStream(file(ctx)).use { out ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            bmp.recycle()
            Prefs.setBool(ctx, "bg_off", false)
            cached = null; cachedStamp = 0L; cachedBlur = -1
            true
        } catch (e: Exception) {
            false
        }
    }

    /** Load (cached) at keyboard size; blur 0..10 softens it behind letters. */
    fun load(ctx: Context, blur: Int): Bitmap? {
        val f = file(ctx)
        if (Prefs.bool(ctx, "bg_off", false)) return null
        // Default: Haseebullah's profile photo, built into the app, behind
        // the letters. A gallery pick replaces it; remove hides both.
        val stamp = if (exists(ctx)) f.lastModified() * 31 + f.length() else -7L
        if (cached != null && cachedStamp == stamp && cachedBlur == blur) return cached
        val bmp = try {
            if (exists(ctx)) {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(f.absolutePath, bounds)
                var sample = 1
                while (bounds.outWidth / (sample * 2) >= 1080) sample *= 2
                BitmapFactory.decodeFile(
                    f.absolutePath,
                    BitmapFactory.Options().apply { inSampleSize = sample }
                )
            } else {
                ctx.assets.open("profile_bg.jpg").use { BitmapFactory.decodeStream(it) }
            }
        } catch (e: Exception) {
            null
        } ?: return null
        val result = if (blur > 0) blurBitmap(bmp, blur) else bmp
        cached = result; cachedStamp = stamp; cachedBlur = blur
        return result
    }

    /** Cheap blur: shrink hard, box-blur the small copy, it is drawn scaled up. */
    private fun blurBitmap(src: Bitmap, blur: Int): Bitmap {
        val factor = (blur + 1).coerceIn(2, 11)
        val w = (src.width / factor).coerceAtLeast(8)
        val h = (src.height / factor).coerceAtLeast(8)
        val small = Bitmap.createScaledBitmap(src, w, h, true)
        if (small !== src) src.recycle()
        val radius = (blur / 2).coerceIn(1, 5)
        val pixels = IntArray(w * h)
        small.getPixels(pixels, 0, w, 0, 0, w, h)
        val tmp = IntArray(w * h)
        // horizontal pass
        for (y in 0 until h) {
            var r = 0; var g = 0; var b = 0; var count = 0
            for (x in -radius..radius) {
                val p = pixels[y * w + x.coerceIn(0, w - 1)]
                r += (p shr 16) and 0xFF; g += (p shr 8) and 0xFF; b += p and 0xFF; count++
            }
            for (x in 0 until w) {
                tmp[y * w + x] = (0xFF shl 24) or ((r / count) shl 16) or
                    ((g / count) shl 8) or (b / count)
                val outP = pixels[y * w + (x - radius).coerceIn(0, w - 1)]
                val inP = pixels[y * w + (x + radius + 1).coerceIn(0, w - 1)]
                r += ((inP shr 16) and 0xFF) - ((outP shr 16) and 0xFF)
                g += ((inP shr 8) and 0xFF) - ((outP shr 8) and 0xFF)
                b += (inP and 0xFF) - (outP and 0xFF)
            }
        }
        // vertical pass
        for (x in 0 until w) {
            var r = 0; var g = 0; var b = 0; var count = 0
            for (y in -radius..radius) {
                val p = tmp[y.coerceIn(0, h - 1) * w + x]
                r += (p shr 16) and 0xFF; g += (p shr 8) and 0xFF; b += p and 0xFF; count++
            }
            for (y in 0 until h) {
                pixels[y * w + x] = (0xFF shl 24) or ((r / count) shl 16) or
                    ((g / count) shl 8) or (b / count)
                val outP = tmp[(y - radius).coerceIn(0, h - 1) * w + x]
                val inP = tmp[(y + radius + 1).coerceIn(0, h - 1) * w + x]
                r += ((inP shr 16) and 0xFF) - ((outP shr 16) and 0xFF)
                g += ((inP shr 8) and 0xFF) - ((outP shr 8) and 0xFF)
                b += (inP and 0xFF) - (outP and 0xFF)
            }
        }
        small.setPixels(pixels, 0, w, 0, 0, w, h)
        return small
    }
}

