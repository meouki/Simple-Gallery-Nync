package com.simplemobiletools.gallery.pro.helpers

import android.content.Context
import android.graphics.*
import android.net.Uri
import android.util.Log
import com.davemorrissey.labs.subscaleview.ImageRegionDecoder
import java.io.FileInputStream

class PicassoRegionDecoder(
    val showHighestQuality: Boolean,
    val screenWidth: Int,
    val screenHeight: Int,
    val minTileDpi: Int
) : ImageRegionDecoder {
    private var decoder: BitmapRegionDecoder? = null
    private val decoderLock = Any()

    companion object {
        private const val TAG = "NyncDeepZoom"
    }

    override fun init(context: Context, uri: Uri): Point {
        return try {
            // SubsamplingScaleImageView passes plain file paths (and sometimes file:// URIs) here.
            // ContentResolver.openInputStream() only accepts content:// URIs on Android 15+, so
            // open local files directly instead of letting it fail with "No content provider".
            val inputStream = if (uri.scheme == "content") {
                context.contentResolver.openInputStream(uri)
            } else {
                FileInputStream(uri.path ?: uri.toString())
            }
            decoder = BitmapRegionDecoder.newInstance(inputStream!!, false)
            val size = Point(decoder!!.width, decoder!!.height)
            Log.d(TAG, "regionDecoder.init uri=$uri path=${uri.path} size=${size.x}x${size.y} showHQ=$showHighestQuality minTileDpi=$minTileDpi screen=${screenWidth}x${screenHeight}")
            inputStream.close()
            size
        } catch (e: Exception) {
            Log.e(TAG, "regionDecoder.init FAILED uri=$uri", e)
            throw e
        }
    }

    override fun decodeRegion(rect: Rect, sampleSize: Int): Bitmap {
        synchronized(decoderLock) {
            var newSampleSize = sampleSize
            if (!showHighestQuality && minTileDpi == LOW_TILE_DPI) {
                if ((rect.width() > rect.height() && screenWidth > screenHeight) || (rect.height() > rect.width() && screenHeight > screenWidth)) {
                    if ((rect.width() / sampleSize > screenWidth || rect.height() / sampleSize > screenHeight)) {
                        newSampleSize *= 2
                    }
                }
            }

            if (newSampleSize != sampleSize || sampleSize <= 2) {
                Log.d(TAG, "decodeRegion rect=$rect sample=$sampleSize -> $newSampleSize minTileDpi=$minTileDpi showHQ=$showHighestQuality")
            }
            val options = BitmapFactory.Options()
            options.inSampleSize = newSampleSize
            options.inPreferredConfig = Bitmap.Config.ARGB_8888
            val bitmap = decoder!!.decodeRegion(rect, options)
            if (bitmap == null) {
                Log.e(TAG, "decodeRegion returned null rect=$rect sample=$newSampleSize")
            }
            return bitmap ?: throw RuntimeException("Region decoder returned null bitmap - image format may not be supported")
        }
    }

    override fun isReady() = decoder != null && !decoder!!.isRecycled

    override fun recycle() {
        decoder!!.recycle()
    }
}
