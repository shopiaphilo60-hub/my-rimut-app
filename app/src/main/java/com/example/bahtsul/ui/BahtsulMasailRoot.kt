package com.example.bahtsul.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bahtsul.data.*
import com.example.bahtsul.viewmodel.BahtsulMasailViewModel
import com.example.data.cloud.CloudUserProfile
import com.example.data.model.RoleAccess
import com.example.data.model.UserRole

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
    val effectiveRoleLabel = remember(role, profile) { BahtsulAccessPolicy.effectiveRoleLabel(role, profile) }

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

    val currentMenu by bahtsulVm.currentMenu.collectAsStateWithLifecycle()
    val selectedMazhab by bahtsulVm.selectedMazhab.collectAsStateWithLifecycle()
    val roomViewMode by bahtsulVm.roomViewMode.collectAsStateWithLifecycle()
    val kitabList by bahtsulVm.kitabList.collectAsStateWithLifecycle()
    val chunks by bahtsulVm.chunks.collectAsStateWithLifecycle()
    val ingestionJobs by bahtsulVm.ingestionJobs.collectAsStateWithLifecycle()
    val problems by bahtsulVm.problems.collectAsStateWithLifecycle()
    val sessions by bahtsulVm.sessions.collectAsStateWithLifecycle()
    val discussions by bahtsulVm.discussions.collectAsStateWithLifecycle()
    val decisions by bahtsulVm.decisions.collectAsStateWithLifecycle()
    val auditLogs by bahtsulVm.auditLogs.collectAsStateWithLifecycle()
    val aiSettings by bahtsulVm.aiSettings.collectAsStateWithLifecycle()
    val aiUsageLogs by bahtsulVm.aiUsageLogs.collectAsStateWithLifecycle()
    val aiState by bahtsulVm.aiState.collectAsStateWithLifecycle()
    val activeSessionId by bahtsulVm.activeSessionId.collectAsStateWithLifecycle()
    val isSeedingCatalog by bahtsulVm.isSeedingCatalog.collectAsStateWithLifecycle()

    val canManageLibrary = BahtsulAccessPolicy.canManageLibrary(role)
    val canProposeRef = BahtsulAccessPolicy.canProposeReference(role, profile)
    val canPushToKajian = RoleAccess.canManageKitab(role)
    val canCreateDraft = BahtsulAccessPolicy.canCreateSessionOrDraft(role, profile)
    val canRatify = BahtsulAccessPolicy.canRatifyDecision(role)
    val canManageAi = BahtsulAccessPolicy.canManageAiSettings(role)

    BackHandler(enabled = currentMenu != BahtsulMenu.DASHBOARD) {
        bahtsulVm.selectMenu(BahtsulMenu.DASHBOARD)
    }

    val visibleMenus = remember(canManageAi) {
        BahtsulMenu.entries.filter { it != BahtsulMenu.PENGATURAN_AI || canManageAi }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Horizontal 12-menu tab strip for quick one-tap switching
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            visibleMenus.forEach { menu ->
                FilterChip(
                    selected = currentMenu == menu,
                    onClick = { bahtsulVm.selectMenu(menu) },
                    label = { Text(menu.shortLabel) },
                    leadingIcon = if (menu == BahtsulMenu.DASHBOARD) {
                        { Icon(Icons.Outlined.Home, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    modifier = Modifier.testTag("bahtsul_tab_${menu.name.lowercase()}")
                )
            }
        }
        HorizontalDivider()

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (currentMenu) {
                BahtsulMenu.DASHBOARD -> BahtsulDashboardScreen(
                    effectiveRoleLabel = effectiveRoleLabel,
                    kitabList = kitabList,
                    chunks = chunks,
                    problems = problems,
                    sessions = sessions,
                    decisions = decisions,
                    aiSettings = aiSettings,
                    canManageAi = canManageAi,
                    onSelectMenu = { bahtsulVm.selectMenu(it) }
                )
                BahtsulMenu.ROOM_3D -> BahtsulVirtualRoomScreen(
                    sessions = sessions,
                    activeSessionId = activeSessionId,
                    problems = problems,
                    discussions = discussions,
                    roomViewMode = roomViewMode,
                    canCreateSession = canCreateDraft,
                    onChangeMode = { bahtsulVm.setRoomViewMode(it) },
                    onSelectSession = { bahtsulVm.selectSession(it) },
                    onCreateSession = { title, prob, mazhab -> bahtsulVm.createSession(profile, title, prob, mazhab, "") },
                    onJoinOrSpeak = { ses, seatRole, speak -> bahtsulVm.joinOrSpeak(profile, ses, seatRole, speak) },
                    onPostRoomMessage = { ses, text ->
                        bahtsulVm.postMessage(profile, ses.id, ses.problemId, ses.mazhab, "PENDAPAT", text, null)
                    }
                )
                BahtsulMenu.TANYA_AI -> BahtsulAiQueryScreen(
                    modeLabel = "Tanya AI Bahtsul Masail",
                    singleKitabMode = false,
                    kitabList = kitabList,
                    chunks = chunks,
                    aiState = aiState,
                    defaultMazhab = selectedMazhab,
                    onAsk = { q, mazhab, _, _ ->
                        bahtsulVm.askBahtsulAi(profile, q, "Tanya AI Bahtsul Masail", mazhab)
                    },
                    onReset = { bahtsulVm.resetAiState() },
                    onNotify = onNotifyMain,
                    onSendToForum = { ans ->
                        bahtsulVm.postMessage(
                            profile,
                            activeSessionId,
                            "",
                            selectedMazhab.code,
                            "IBARAT",
                            "[Analisis Awal AI — Bukan Fatwa]\n${ans.problemSummary}\n\nRumusan Sementara: ${ans.temporaryAnalysis}",
                            ans.usedChunks.firstOrNull()
                        )
                        bahtsulVm.selectMenu(BahtsulMenu.FORUM)
                    }
                )
                BahtsulMenu.TANYA_SATU_KITAB -> BahtsulAiQueryScreen(
                    modeLabel = "Tanya Satu Kitab",
                    singleKitabMode = true,
                    kitabList = kitabList,
                    chunks = chunks,
                    aiState = aiState,
                    defaultMazhab = selectedMazhab,
                    onAsk = { q, mazhab, kitab, vol ->
                        bahtsulVm.askBahtsulAi(profile, q, "Tanya Satu Kitab", mazhab, kitab, vol)
                    },
                    onReset = { bahtsulVm.resetAiState() },
                    onNotify = onNotifyMain,
                    onSendToForum = { ans ->
                        bahtsulVm.postMessage(
                            profile,
                            activeSessionId,
                            "",
                            selectedMazhab.code,
                            "IBARAT",
                            "[Kajian Satu Kitab — Analisis Awal AI]\n${ans.problemSummary}\n\n${ans.temporaryAnalysis}",
                            ans.usedChunks.firstOrNull()
                        )
                        bahtsulVm.selectMenu(BahtsulMenu.FORUM)
                    }
                )
                BahtsulMenu.CARI_IBARAT -> PencarianIbaratScreen(
                    chunks = chunks,
                    searchFn = { q, m, f -> bahtsulVm.searchIbarat(q, m, f) },
                    onNotify = onNotifyMain
                )
                BahtsulMenu.EMPAT_MAZHAB -> EmpatMazhabScreen(
                    selectedMazhab = selectedMazhab,
                    kitabList = kitabList,
                    chunks = chunks,
                    decisions = decisions,
                    onSelectMazhab = { bahtsulVm.selectMazhab(it) },
                    onAskAiForMazhab = { m ->
                        bahtsulVm.selectMazhab(m)
                        bahtsulVm.selectMenu(BahtsulMenu.TANYA_AI)
                    },
                    onOpenForumForMazhab = { m ->
                        bahtsulVm.selectMazhab(m)
                        bahtsulVm.selectMenu(BahtsulMenu.FORUM)
                    }
                )
                BahtsulMenu.PERPUSTAKAAN -> BahtsulLibraryScreen(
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
                            "tafsir" -> "Tafsir"
                            "hadis", "ulumul hadis" -> "Hadis"
                            "tasawuf" -> "Tasawuf"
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
                BahtsulMenu.FORUM -> BahtsulForumScreen(
                    discussions = discussions,
                    chunks = chunks,
                    selectedMazhab = selectedMazhab,
                    onPostMessage = { m, t, c, chunk ->
                        bahtsulVm.postMessage(profile, activeSessionId, "", m, t, c, chunk)
                    }
                )
                BahtsulMenu.PENGAJUAN -> BahtsulProblemsScreen(
                    problems = problems,
                    onSubmitProblem = { title, desc, fan, m, urg, ref ->
                        bahtsulVm.submitProblem(profile, title, desc, fan, m, urg, ref)
                    }
                )
                BahtsulMenu.KEPUTUSAN -> BahtsulDecisionsScreen(
                    problems = problems,
                    decisions = decisions,
                    canCreateDraft = canCreateDraft,
                    canRatify = canRatify,
                    onCreateDraft = { p, title, m, conc, refs, notes ->
                        bahtsulVm.saveDecisionDraft(profile, p, title, m, conc, refs, notes)
                    },
                    onTransition = { d, tgt, note ->
                        bahtsulVm.transitionDecision(profile, d, tgt, note, canRatify)
                    }
                )
                BahtsulMenu.ARSIP -> BahtsulArchiveScreen(
                    decisions = decisions,
                    auditLogs = auditLogs,
                    onNotify = onNotifyMain
                )
                BahtsulMenu.PENGATURAN_AI -> BahtsulAiSettingsScreen(
                    settings = aiSettings,
                    usageLogs = aiUsageLogs,
                    allUsers = allCloudUsers,
                    canManageAi = canManageAi,
                    onSaveSettings = { bahtsulVm.updateAiSettings(profile, it) },
                    onToggleDualUstaz = { uid, enabled -> bahtsulVm.setUserDualUstazFlag(profile, uid, enabled) }
                )
            }
        }
    }
}
