package com.example.bahtsul.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bahtsul.data.*
import com.example.bahtsul.viewmodel.BahtsulMasailViewModel
import com.example.data.cloud.CloudUserProfile
import com.example.data.model.RoleAccess
import com.example.data.model.UserRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BahtsulMasailRoot(
    role: UserRole,
    profile: CloudUserProfile?,
    allCloudUsers: List<CloudUserProfile>,
    onNotifyMain: (String) -> Unit,
    onPushToKajian: (
        kitab: KitabEntry,
        bidang: String,
        tingkatan: String,
        jenisPembelajaran: String,
        kelompok: String,
        ustaz: String,
        jadwal: String
    ) -> Unit = { _, _, _, _, _, _, _ -> },
    bahtsulVm: BahtsulMasailViewModel = viewModel()
) {
    val allowed = remember(role, profile) { BahtsulAccessPolicy.canAccess(role, profile) }

    if (!allowed || profile == null) {
        BahtsulAccessDeniedView(roleLabel = role.label)
        return
    }

    LaunchedEffect(profile.uid, role) {
        bahtsulVm.attachIfAllowed(role, profile)
    }

    LaunchedEffect(Unit) {
        bahtsulVm.toastMessage.collect { msg -> onNotifyMain(msg) }
    }

    val simpleTab by bahtsulVm.simpleTab.collectAsStateWithLifecycle()
    val roomViewMode by bahtsulVm.roomViewMode.collectAsStateWithLifecycle()
    val kitabList by bahtsulVm.kitabList.collectAsStateWithLifecycle()
    val ingestionJobs by bahtsulVm.ingestionJobs.collectAsStateWithLifecycle()
    val privateQaList by bahtsulVm.privateQaList.collectAsStateWithLifecycle()
    val fourMadzhabState by bahtsulVm.fourMadzhabState.collectAsStateWithLifecycle()
    val aiSettings by bahtsulVm.aiSettings.collectAsStateWithLifecycle()
    val aiUsageLogs by bahtsulVm.aiUsageLogs.collectAsStateWithLifecycle()
    val isSeedingCatalog by bahtsulVm.isSeedingCatalog.collectAsStateWithLifecycle()

    val canManageLibrary = BahtsulAccessPolicy.canManageLibrary(role)
    val canProposeRef = BahtsulAccessPolicy.canProposeReference(role, profile)
    val canPushToKajian = RoleAccess.canManageKitab(role)
    val canManageAi = BahtsulAccessPolicy.canManageAiSettings(role)

    var showAiSettings by remember { mutableStateOf(false) }
    var prefillQuestion by remember { mutableStateOf("") }
    var prefillMazhabs by remember { mutableStateOf(MazhabOption.fourMazhab.toSet()) }

    BackHandler(enabled = showAiSettings || simpleTab != BahtsulSimpleTab.TANYA_3D) {
        if (showAiSettings) showAiSettings = false
        else bahtsulVm.selectSimpleTab(BahtsulSimpleTab.TANYA_3D)
    }

    if (showAiSettings && canManageAi) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { showAiSettings = false }) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali")
                }
                Text(
                    "Pengaturan AI & Kuota",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            HorizontalDivider()
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                BahtsulAiSettingsScreen(
                    settings = aiSettings,
                    usageLogs = aiUsageLogs,
                    allUsers = allCloudUsers,
                    canManageAi = canManageAi,
                    onSaveSettings = { bahtsulVm.updateAiSettings(profile, it) },
                    onToggleDualUstaz = { uid, enabled -> bahtsulVm.setUserDualUstazFlag(profile, uid, enabled) }
                )
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PrimaryTabRow(
                        selectedTabIndex = simpleTab.ordinal,
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.weight(1f)
                    ) {
                        BahtsulSimpleTab.entries.forEach { tab ->
                            Tab(
                                selected = simpleTab == tab,
                                onClick = { bahtsulVm.selectSimpleTab(tab) },
                                text = {
                                    Text(
                                        tab.label,
                                        maxLines = 1,
                                        fontWeight = if (simpleTab == tab) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                modifier = Modifier.testTag("bahtsul_simple_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                    if (canManageAi) {
                        IconButton(
                            onClick = { showAiSettings = true },
                            modifier = Modifier.testTag("bahtsul_ai_settings_icon")
                        ) {
                            Icon(Icons.Outlined.Settings, contentDescription = "Pengaturan AI")
                        }
                    }
                }
                HorizontalDivider()
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
            when (simpleTab) {
                BahtsulSimpleTab.TANYA_3D -> BahtsulFourMadzhabRoomScreen(
                    kitabList = kitabList,
                    roomViewMode = roomViewMode,
                    aiState = fourMadzhabState,
                    initialQuestion = prefillQuestion,
                    initialMazhabs = prefillMazhabs,
                    onChangeMode = { bahtsulVm.setRoomViewMode(it) },
                    onAskQuestion = { q, mazhabs ->
                        prefillQuestion = q
                        prefillMazhabs = mazhabs.toSet()
                        bahtsulVm.askFourMadzhab(profile, q, mazhabs)
                    },
                    onResetState = {
                        prefillQuestion = ""
                        prefillMazhabs = MazhabOption.fourMazhab.toSet()
                        bahtsulVm.resetFourMadzhabState()
                    },
                    onOpenPustaka = { bahtsulVm.selectSimpleTab(BahtsulSimpleTab.PUSTAKA) },
                    onCopyFeedback = { msg -> onNotifyMain(msg) }
                )

                BahtsulSimpleTab.PUSTAKA -> BahtsulLibraryScreen(
                    kitabList = kitabList,
                    ingestionJobs = ingestionJobs,
                    canManageLibrary = canManageLibrary,
                    canProposeReference = canProposeRef,
                    isSeedingCatalog = isSeedingCatalog,
                    canPushToKajian = canPushToKajian,
                    defaultUstazName = profile.fullName,
                    onSyncLegalCatalog = { bahtsulVm.seedLegalCatalog(profile, auto = false) },
                    onPushToKajian = { kitab, tingkatan, jenis, kelompok, ustaz, jadwal ->
                        val mappedBidang = when (kitab.fanIlmu.lowercase()) {
                            "fiqh" -> "Fiqih"
                            "ushul fiqh" -> "Ushul Fiqih"
                            "qawaid fiqhiyyah" -> "Fiqih"
                            "akidah / tauhid" -> "Tauhid"
                            "tafsir", "ulumul qur'an", "tafsir & ulumul qur'an" -> "Tafsir"
                            "hadis", "ulumul hadis", "hadis & ulumul hadis" -> "Hadis"
                            "tasawuf", "tasawuf & akhlak" -> "Tasawuf"
                            "akhlak" -> "Akhlak"
                            "nahwu" -> "Nahwu"
                            "sharaf" -> "Sharaf"
                            "balaghah" -> "Balaghah"
                            else -> "Fiqih"
                        }
                        onPushToKajian(kitab, mappedBidang, tingkatan, jenis, kelompok, ustaz, jadwal)
                    },
                    onAddKitab = { bahtsulVm.addKitab(profile, it) },
                    onImportBatchCsv = { bahtsulVm.importBatchCsv(profile, it) },
                    onAddChunk = { k, vol, page, ch, arab, tr, cb, ca, ver ->
                        bahtsulVm.addChunk(profile, k, vol, page, ch, arab, tr, cb, ca, ver)
                    },
                    onUpdateStatus = { k, st -> bahtsulVm.updateKitabStatus(profile, k, st) }
                )

                BahtsulSimpleTab.ARSIP -> BahtsulPrivateArchiveScreen(
                    entries = privateQaList,
                    onAskAgain = { q, mazhabs ->
                        prefillQuestion = q
                        prefillMazhabs = mazhabs.toSet()
                        bahtsulVm.selectSimpleTab(BahtsulSimpleTab.TANYA_3D)
                        bahtsulVm.askFourMadzhab(profile, q, mazhabs)
                    },
                    onDelete = { qaId -> bahtsulVm.deletePrivateQa(qaId) },
                    onCopyFeedback = { msg -> onNotifyMain(msg) }
                )
            }
        }
    }
}
