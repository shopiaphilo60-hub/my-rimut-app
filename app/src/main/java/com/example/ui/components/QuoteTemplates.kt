package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt

data class QuoteTemplateStyle(
    val id: String,
    val label: String,
    val gradient: List<Color>,
    val titleColor: Color,
    val quoteColor: Color,
    val metaColor: Color,
    val useArtworkOverlay: Boolean = false
)

object QuoteTemplates {
    val styles: List<QuoteTemplateStyle> = listOf(
        QuoteTemplateStyle(
            id = "EMERALD",
            label = "Zamrud Klasik",
            gradient = listOf(Color(0xFF062C20), Color(0xFF0D4A36), Color(0xFF145E45)),
            titleColor = Gold200,
            quoteColor = PureWhite,
            metaColor = Emerald100,
            useArtworkOverlay = true
        ),
        QuoteTemplateStyle(
            id = "GOLD",
            label = "Emas Nabawi",
            gradient = listOf(Color(0xFF4A3310), Color(0xFF7A5618), Color(0xFF9E7022)),
            titleColor = Color(0xFFFFF3C4),
            quoteColor = PureWhite,
            metaColor = Color(0xFFFDE68A)
        ),
        QuoteTemplateStyle(
            id = "MIDNIGHT",
            label = "Malam Qiyam",
            gradient = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0F3D3E)),
            titleColor = Color(0xFF93C5FD),
            quoteColor = PureWhite,
            metaColor = Color(0xFFCBD5E1)
        ),
        QuoteTemplateStyle(
            id = "DAWN",
            label = "Fajar Madinah",
            gradient = listOf(Color(0xFF134E4A), Color(0xFF0F766E), Color(0xFF2B6CB0)),
            titleColor = Gold200,
            quoteColor = PureWhite,
            metaColor = Color(0xFFCCFBF1)
        ),
        QuoteTemplateStyle(
            id = "PARCHMENT",
            label = "Perkamen Kitab",
            gradient = listOf(Color(0xFFFBF7EE), Color(0xFFF3E9D2)),
            titleColor = Emerald900,
            quoteColor = Color(0xFF1F2937),
            metaColor = Gold700
        ),
        QuoteTemplateStyle(
            id = "NUSANTARA",
            label = "Nusantara",
            gradient = listOf(Color(0xFF1E3A2F), Color(0xFF3E5C3E), Color(0xFF7C5A28)),
            titleColor = Gold200,
            quoteColor = PureWhite,
            metaColor = Color(0xFFE7F0E4)
        )
    )

    fun styleFor(templateId: String): QuoteTemplateStyle =
        styles.firstOrNull { it.id.equals(templateId, ignoreCase = true) } ?: styles.first()
}

/**
 * Decodes a data:image/...;base64,... URI into a Bitmap for instant offline Compose rendering.
 */
fun decodeDataUriBitmap(uri: String): Bitmap? {
    if (!uri.startsWith("data:image/")) return null
    return runCatching {
        val base64Part = uri.substringAfter("base64,", "")
        if (base64Part.isBlank()) return null
        val bytes = Base64.decode(base64Part, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }.getOrNull()
}

/**
 * Compresses a picked image via Photo Picker into a compact JPEG data URI (~60-120 KB)
 * so quote posters sync directly via Firestore across all registered devices.
 */
suspend fun compressQuoteImageToDataUri(context: Context, sourceUri: Uri): Result<String> =
    withContext(Dispatchers.IO) {
        runCatching {
            val rawBytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                ?: throw IllegalStateException("Tidak dapat membaca file gambar.")
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
            var sample = 1
            while (bounds.outWidth / sample > 1200 || bounds.outHeight / sample > 1200) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, opts)
                ?: throw IllegalStateException("Format gambar tidak didukung.")

            val maxDim = 720f
            val scale = minOf(1f, maxDim / maxOf(decoded.width, decoded.height))
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).roundToInt().coerceAtLeast(1),
                    (decoded.height * scale).roundToInt().coerceAtLeast(1),
                    true
                )
            } else decoded

            var quality = 78
            var encodedBytes: ByteArray
            do {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                encodedBytes = out.toByteArray()
                quality -= 10
            } while (encodedBytes.size > 140_000 && quality >= 38)

            if (scaled !== decoded) scaled.recycle()
            decoded.recycle()

            val b64 = Base64.encodeToString(encodedBytes, Base64.NO_WRAP)
            "data:image/jpeg;base64,$b64"
        }
    }

@Composable
fun QuotePosterCard(
    judul: String,
    kutipan: String,
    sumber: String,
    referensi: String,
    imageUri: String,
    templateId: String,
    modifier: Modifier = Modifier,
    showZoomHint: Boolean = false,
    onClickImage: (() -> Unit)? = null
) {
    val style = remember(templateId) { QuoteTemplates.styleFor(templateId) }
    val dataBitmap = remember(imageUri) { decodeDataUriBitmap(imageUri) }
    val hasCustomImage = imageUri.isNotBlank()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 162.dp)
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Brush.linearGradient(style.gradient))
            .then(
                if (onClickImage != null && hasCustomImage) Modifier.clickable { onClickImage() }
                else Modifier
            )
    ) {
        when {
            dataBitmap != null -> {
                Image(
                    bitmap = dataBitmap.asImageBitmap(),
                    contentDescription = judul,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Emerald950.copy(alpha = 0.62f))
                )
            }
            hasCustomImage -> {
                AsyncImage(
                    model = imageUri,
                    contentDescription = judul,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Emerald950.copy(alpha = 0.62f))
                )
            }
            style.useArtworkOverlay -> {
                Image(
                    painter = painterResource(id = R.drawable.img_quotes_bg),
                    contentDescription = judul,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                    alpha = 0.42f
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Emerald950.copy(alpha = 0.72f))))
                )
            }
        }

        val textTitleColor = if (hasCustomImage) Gold200 else style.titleColor
        val textQuoteColor = if (hasCustomImage) PureWhite else style.quoteColor
        val textMetaColor = if (hasCustomImage) Emerald100 else style.metaColor

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    judul.ifBlank { "HIKMAH HARIAN" }.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = textTitleColor,
                    fontWeight = FontWeight.Bold
                )
                if (showZoomHint && hasCustomImage) {
                    Icon(
                        Icons.Outlined.ZoomIn,
                        contentDescription = "Perbesar gambar quote",
                        tint = Gold200,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                "“${kutipan.ifBlank { "Tulis kutipan Islami Anda di sini..." }}”",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Serif),
                color = textQuoteColor,
                fontWeight = FontWeight.SemiBold
            )
            val metaText = buildString {
                append("— ")
                append(sumber.ifBlank { "Sumber / Perawi" })
                if (referensi.isNotBlank()) append(" ($referensi)")
            }
            Text(
                metaText,
                style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                color = textMetaColor
            )
        }
    }
}
