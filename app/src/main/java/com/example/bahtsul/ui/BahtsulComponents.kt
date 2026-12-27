package com.example.bahtsul.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bahtsul.data.DecisionStatus
import com.example.bahtsul.data.KitabSourceStatus
import com.example.bahtsul.data.Structured11PartAnswer
import com.example.ui.theme.*

@Composable
fun BahtsulAccessDeniedView(
    roleLabel: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = StatusDangerBg,
            modifier = Modifier.size(72.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Outlined.Lock,
                    contentDescription = "Akses ditolak",
                    tint = StatusDanger,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "Akses Bahtsul Masail Terbatas",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Akun dengan peran $roleLabel saja tidak memperoleh akses ke modul MY RIMUT BAHTSUL MASAIL AI 3D. Hak akses hanya tersedia untuk Super Admin, Admin Terpadu, Pimpinan, Ustaz, Alumni, atau akun ganda (Wali Santri yang juga Alumni/Ustaz).",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun BahtsulBadge(
    text: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        modifier = modifier
    ) {
        Text(
            text = text,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

fun sourceStatusColors(status: KitabSourceStatus): Pair<Color, Color> = when (status) {
    KitabSourceStatus.VERIFIED_INDEXED -> StatusSuccessBg to StatusSuccess
    KitabSourceStatus.TEXT_IMPORTED -> StatusInfoBg to StatusInfo
    KitabSourceStatus.SOURCE_LINKED -> Gold50 to Gold700
    KitabSourceStatus.OCR_PENDING -> StatusWarningBg to StatusWarning
    KitabSourceStatus.METADATA_ONLY -> SoftCream to InkMuted
}

fun decisionStatusColors(status: DecisionStatus): Pair<Color, Color> = when (status) {
    DecisionStatus.DISAHKAN -> StatusSuccessBg to StatusSuccess
    DecisionStatus.DIARSIPKAN -> Emerald100 to Emerald900
    DecisionStatus.DITOLAK -> StatusDangerBg to StatusDanger
    DecisionStatus.MENUNGGU_PENGESAHAN -> Gold50 to Gold700
    DecisionStatus.REVISI, DecisionStatus.KOREKSI -> StatusWarningBg to StatusWarning
    else -> StatusInfoBg to StatusInfo
}

@Composable
fun ArabicIbaratBox(
    arabicText: String,
    citation: String = "",
    translation: String = "",
    fontSp: Float = 20f,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Gold50.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, Gold200),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = arabicText,
                    fontFamily = ArabicFontFamily,
                    fontSize = fontSp.sp,
                    lineHeight = (fontSp * 1.75f).sp,
                    color = InkDark,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (translation.isNotBlank()) {
                HorizontalDivider(color = Gold200.copy(alpha = 0.7f))
                Text(
                    text = translation,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkDark
                )
            }
            if (citation.isNotBlank()) {
                Text(
                    text = citation,
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold700,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun Structured11PartCard(
    answer: Structured11PartAnswer,
    onCopyAll: () -> Unit,
    onSaveToDiscussion: (() -> Unit)? = null
) {
    ElevatedCard(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StatusWarningBg,
                border = BorderStroke(1.dp, Gold200),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(18.dp))
                    Text(
                        text = answer.officialStatusNotice,
                        style = MaterialTheme.typography.labelSmall,
                        color = StatusWarning,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BahtsulBadge("${answer.modeLabel} • ${answer.usedChunks.size} sumber", Emerald50, Emerald800)
                BahtsulBadge(answer.modelUsed, SoftCream, InkMuted)
            }

            PartSection("1. Ringkasan Permasalahan", answer.problemSummary)
            PartSection("2. Klasifikasi Fan Ilmu & Mazhab", answer.classificationAndMazhab)

            Text("3. Kutipan Ibarat Arab Asli (Dari Sumber)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Emerald900)
            if (answer.primaryArabicQuotes.isEmpty()) {
                Text("Tidak ada kutipan Arab langsung yang tersimpan.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                answer.primaryArabicQuotes.forEachIndexed { idx, arab ->
                    ArabicIbaratBox(
                        arabicText = arab,
                        translation = answer.translations.getOrNull(idx).orEmpty(),
                        citation = answer.exactCitations.getOrNull(idx).orEmpty()
                    )
                }
            }

            if (answer.exactCitations.isNotEmpty()) {
                PartSection(
                    "4–5. Terjemahan & Rujukan Lengkap",
                    answer.exactCitations.mapIndexed { idx, cite ->
                        val tr = answer.translations.getOrNull(idx)?.let { "\n   Terjemahan: $it" }.orEmpty()
                        "• $cite$tr"
                    }.joinToString("\n")
                )
            }

            PartSection("6. Penjelasan AI (Non-Otoritatif)", answer.aiExplanation)
            PartSection("7. Perbandingan Antarmazhab", answer.mazhabComparison.ifBlank { "Sumber terindeks saat ini terbatas pada satu fokus mazhab." })
            PartSection("8. Analisis & Rumusan Sementara", answer.temporaryAnalysis)
            PartSection("9. Poin Untuk Musyawarah Manusia", answer.pointsForDeliberation)
            PartSection("10. Keterbatasan Sumber & Verifikasi", answer.sourceLimitations)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCopyAll,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Salin Hasil", maxLines = 1)
                }
                if (onSaveToDiscussion != null) {
                    Button(
                        onClick = onSaveToDiscussion,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Outlined.Forum, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Kirim ke Forum", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun PartSection(heading: String, body: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(heading, style = MaterialTheme.typography.labelLarge, color = Emerald800, fontWeight = FontWeight.Bold)
        Text(body.ifBlank { "-" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
    }
}
