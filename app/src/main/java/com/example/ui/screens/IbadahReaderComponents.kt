package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

object IbadahShareHelper {
    fun copyText(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareText(context: Context, subject: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Bagikan $subject"))
        }
    }
}

@Composable
fun IbadahHeroBanner(
    eyebrow: String,
    title: String,
    subtitle: String,
    trailingBadge: String? = null
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Emerald950, Emerald800)))
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = eyebrow.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Gold200,
                        fontWeight = FontWeight.Bold
                    )
                    if (!trailingBadge.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Gold500.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, Gold200.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = trailingBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = Gold200,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Emerald100
                )
            }
        }
    }
}

@Composable
fun IbadahReaderControlsBar(
    showLatin: Boolean,
    onToggleLatin: () -> Unit,
    showTranslation: Boolean,
    onToggleTranslation: () -> Unit,
    arabicSizeSp: Float,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = showLatin,
                    onClick = onToggleLatin,
                    label = { Text("Latin", style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("reader_toggle_latin")
                )
                FilterChip(
                    selected = showTranslation,
                    onClick = onToggleTranslation,
                    label = { Text("Arti", style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("reader_toggle_translation")
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onDecreaseFont,
                    enabled = arabicSizeSp > 20f,
                    modifier = Modifier.testTag("reader_font_decrease")
                ) {
                    Text(
                        "A-",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    "${arabicSizeSp.toInt()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                IconButton(
                    onClick = onIncreaseFont,
                    enabled = arabicSizeSp < 40f,
                    modifier = Modifier.testTag("reader_font_increase")
                ) {
                    Text(
                        "A+",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ArabicScriptBlock(
    arabic: String,
    fontSizeSp: Float,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = arabic,
            fontFamily = ArabicFontFamily,
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * 1.9f).sp,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Right,
            style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
            modifier = modifier.fillMaxWidth()
        )
    }
}

@Composable
fun InlineTasbihCounter(
    count: Int,
    target: Int,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    tagPrefix: String
) {
    val haptics = LocalHapticFeedback.current
    val done = count >= target
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (done) Emerald50 else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(
            1.dp,
            if (done) Emerald700.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (done) Icons.Outlined.CheckCircle else Icons.Outlined.TouchApp,
                    contentDescription = if (done) "Hitungan selesai" else "Ketuk untuk menghitung",
                    tint = if (done) Emerald800 else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "$count / $target×",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (done) Emerald900 else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (done) "Alhamdulillah selesai" else "Tasbih digital",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (count > 0) {
                    IconButton(
                        onClick = onReset,
                        modifier = Modifier.testTag("${tagPrefix}_reset")
                    ) {
                        Icon(
                            Icons.Outlined.Refresh,
                            contentDescription = "Ulangi hitungan",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                FilledTonalButton(
                    onClick = {
                        haptics.performHapticFeedback(
                            if (count + 1 == target) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                        )
                        onIncrement()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (done) Emerald800 else Gold500,
                        contentColor = if (done) PureWhite else Emerald950
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("${tagPrefix}_increment")
                ) {
                    Text("+1", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun IbadahLatinAndTranslation(
    latin: String,
    translation: String,
    showLatin: Boolean,
    showTranslation: Boolean
) {
    AnimatedVisibility(visible = showLatin) {
        Text(
            text = latin,
            style = MaterialTheme.typography.bodyMedium,
            fontStyle = FontStyle.Italic,
            color = Emerald800
        )
    }
    AnimatedVisibility(visible = showTranslation) {
        Text(
            text = translation,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
