package com.fourleaftime.forgeevolution.data.coach

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * In-memory physique/progress photo prepared for local preview + multimodal AI analysis.
 * Never persisted to disk or database — stays strictly ephemeral in memory.
 */
data class AttachedPhysiquePhoto(
    val id: Long,
    val uri: Uri,
    val bitmap: Bitmap,
    val jpegBase64: String,
    val poseLabel: String = "Photo"
)

object PhysiquePhotoHelper {

    private const val MAX_EDGE_PX = 768
    private const val JPEG_QUALITY = 80

    val defaultPoseLabels = listOf("Front", "Back", "Side")

    suspend fun loadFromUri(
        context: Context,
        uri: Uri,
        poseLabel: String = "Photo"
    ): AttachedPhysiquePhoto? = withContext(Dispatchers.IO) {
        runCatching {
            val decoded = decodeScaledBitmap(context, uri) ?: return@runCatching null
            val out = ByteArrayOutputStream()
            decoded.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
            val base64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            AttachedPhysiquePhoto(
                id = System.nanoTime(),
                uri = uri,
                bitmap = decoded,
                jpegBase64 = base64,
                poseLabel = poseLabel
            )
        }.getOrNull()
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val w = info.size.width
                val h = info.size.height
                val largest = max(w, h)
                if (largest > MAX_EDGE_PX && largest > 0) {
                    val scale = MAX_EDGE_PX.toFloat() / largest.toFloat()
                    decoder.setTargetSize(
                        (w * scale).roundToInt().coerceAtLeast(1),
                        (h * scale).roundToInt().coerceAtLeast(1)
                    )
                }
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val largest = max(bounds.outWidth, bounds.outHeight)
            var sampleSize = 1
            while (largest / sampleSize > MAX_EDGE_PX * 2) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null
            val curLargest = max(raw.width, raw.height)
            if (curLargest > MAX_EDGE_PX && curLargest > 0) {
                val scale = MAX_EDGE_PX.toFloat() / curLargest.toFloat()
                val scaled = Bitmap.createScaledBitmap(
                    raw,
                    (raw.width * scale).roundToInt().coerceAtLeast(1),
                    (raw.height * scale).roundToInt().coerceAtLeast(1),
                    true
                )
                if (scaled !== raw) raw.recycle()
                scaled
            } else {
                raw
            }
        }
    }
}
