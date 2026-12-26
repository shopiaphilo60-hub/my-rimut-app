package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ibadah.SholawatData
import com.example.data.ibadah.SholawatItem
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

private const val PREFS_IBADAH = "my_rimut_ibadah_prefs"
private const val KEY_FAVORITES = "favorite_sholawat_ids"

@Composable
fun SholawatScreen(vm: MainViewModel) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences(PREFS_IBADAH, Context.MODE_PRIVATE) }

    var favoriteIds by remember {
        mutableStateOf(prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet())
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var activeItem by remember { mutableStateOf<SholawatItem?>(null) }

    val toggleFavorite: (String) -> Unit = { id ->
        val updated = if (id in favoriteIds) favoriteIds - id else favoriteIds + id
        favoriteIds = updated
        prefs.edit().putStringSet(KEY_FAVORITES, updated).apply()
        vm.showMessage(if (id in updated) "Ditambahkan ke Sholawat Favorit." else "Dihapus dari Favorit.")
    }

    activeItem?.let { item ->
        BackHandler { activeItem = null }
        SholawatDetailReader(
            item = item,
            isFavorite = item.id in favoriteIds,
            onBack = { activeItem = null },
            onToggleFavorite = { toggleFavorite(item.id) },
            onNotify = { vm.showMessage(it) }
        )
        return
    }

    val filtered = remember(searchQuery, selectedCategory, favoriteIds) {
        SholawatData.items.filter { item ->
            val matchCat = when (selectedCategory) {
                "Semua" -> true
                "Favorit" -> item.id in favoriteIds
                else -> item.category == selectedCategory
            }
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.subtitle.lowercase().contains(q) ||
                item.latin.lowercase().contains(q)
            matchCat && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            IbadahHeroBanner(
                eyebrow = "Wirid & Qasidah • ala NU Online",
                title = "Kumpulan Sholawat",
                subtitle = "Nariyah, Tibbil Qulub, Munjiyat, Badar, Ibrahimiyah, Jibril, Asyghil, Busyro & Mahallul Qiyam.",
                trailingBadge = "${SholawatData.items.size} bacaan"
            )
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari sholawat...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Outlined.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sholawat_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SholawatData.categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = {
                            Text(
                                if (cat == "Favorit" && favoriteIds.isNotEmpty()) "$cat (${favoriteIds.size})" else cat
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sholawat_cat_${cat.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            if (selectedCategory == "Favorit") "Belum ada sholawat favorit." else "Sholawat tidak ditemukan.",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            if (selectedCategory == "Favorit") "Ketuk ikon bookmark pada bacaan untuk menyimpannya." else "Coba kata kunci lain.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                SholawatListCard(
                    item = item,
                    isFavorite = item.id in favoriteIds,
                    onClick = { activeItem = item },
                    onToggleFavorite = { toggleFavorite(item.id) }
                )
            }
        }
    }
}

@Composable
private fun SholawatListCard(
    item: SholawatItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("sholawat_card_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Gold50,
                            border = BorderStroke(1.dp, Gold200)
                        ) {
                            Text(
                                item.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = Gold700,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            "Anjuran ${item.recommendedCount}×",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald800,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("sholawat_fav_${item.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isFavorite) "Hapus dari favorit" else "Simpan ke favorit",
                        tint = if (isFavorite) Gold700 else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = item.arabic,
                fontFamily = ArabicFontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SholawatDetailReader(
    item: SholawatItem,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var showLatin by remember { mutableStateOf(true) }
    var showTranslation by remember { mutableStateOf(true) }
    var arabicSizeSp by remember { mutableFloatStateOf(28f) }
    var count by remember(item.id) { mutableIntStateOf(0) }
    val presets = listOf(1, 3, 7, 11, 33, 41, 100)
    var target by remember(item.id) { mutableIntStateOf(item.recommendedCount.coerceAtLeast(1)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = onBack,
                modifier = Modifier.heightIn(min = 48.dp).testTag("sholawat_detail_back")
            ) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali ke daftar sholawat")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Daftar Sholawat")
            }
            Row {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isFavorite) "Hapus dari favorit" else "Simpan favorit",
                        tint = if (isFavorite) Gold700 else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = {
                    val payload = "${item.title}\n\n${item.arabic}\n\n${item.latin}\n\nArtinya: ${item.translation}"
                    IbadahShareHelper.copyText(context, item.title, payload)
                    onNotify("Sholawat disalin ke clipboard.")
                }) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Salin sholawat")
                }
                IconButton(onClick = {
                    val payload = "*${item.title}*\n\n${item.arabic}\n\n${item.latin}\n\nArtinya: ${item.translation}\n\n— MY RIMUT (Sholawat)"
                    IbadahShareHelper.shareText(context, item.title, payload)
                }) {
                    Icon(Icons.Outlined.Share, contentDescription = "Bagikan sholawat")
                }
            }
        }

        IbadahHeroBanner(
            eyebrow = item.category,
            title = item.title,
            subtitle = item.subtitle,
            trailingBadge = "Anjuran ${item.recommendedCount}×"
        )

        IbadahReaderControlsBar(
            showLatin = showLatin,
            onToggleLatin = { showLatin = !showLatin },
            showTranslation = showTranslation,
            onToggleTranslation = { showTranslation = !showTranslation },
            arabicSizeSp = arabicSizeSp,
            onDecreaseFont = { arabicSizeSp = (arabicSizeSp - 2f).coerceAtLeast(20f) },
            onIncreaseFont = { arabicSizeSp = (arabicSizeSp + 2f).coerceAtMost(40f) }
        )

        ElevatedCard(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ArabicScriptBlock(arabic = item.arabic, fontSizeSp = arabicSizeSp)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                IbadahLatinAndTranslation(
                    latin = item.latin,
                    translation = item.translation,
                    showLatin = showLatin,
                    showTranslation = showTranslation
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Emerald50,
            border = BorderStroke(1.dp, Emerald100),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = Emerald800, modifier = Modifier.size(20.dp))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "Fadhilah & Anjuran Amalan",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Emerald900
                    )
                    Text(
                        item.fadhilah,
                        style = MaterialTheme.typography.bodySmall,
                        color = Emerald950
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Target Hitungan Tasbih",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(presets) { p ->
                    FilterChip(
                        selected = target == p,
                        onClick = { target = p },
                        label = { Text("${p}×") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            InlineTasbihCounter(
                count = count,
                target = target,
                onIncrement = { count += 1 },
                onReset = { count = 0 },
                tagPrefix = "sholawat_counter_${item.id}"
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
