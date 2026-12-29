package com.example.bahtsul.ui

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bahtsul.data.BahtsulAccessPolicy
import com.example.bahtsul.data.KitabEntry
import com.example.bahtsul.viewmodel.PustakaKitabViewModel
import com.example.data.cloud.CloudUserProfile
import com.example.data.model.RoleAccess
import com.example.data.model.UserRole

/**
 * Standalone Pustaka Kitab root (12 fan ilmu, 320+ kitab).
 * Strictly hidden and guarded from Wali Santri and Jama'ah accounts (unless also Ustaz).
 */
@Composable
fun PustakaKitabRoot(
    role: UserRole,
    profile: CloudUserProfile?,
    onNotifyMain: (String) -> Unit,
    onPushToKajian: (
        kitab: KitabEntry,
        bidang: String,
        tingkatan: String,
        jenisPembelajaran: String,
        kelompok: String,
        ustaz: String,
        jadwal: String
    ) -> Unit,
    vm: PustakaKitabViewModel = viewModel()
) {
    val allowed = RoleAccess.canViewPustakaAndKalkulator(role, profile?.isAlsoUstaz == true)
    if (!allowed || profile == null) {
        BahtsulAccessDeniedView(roleLabel = role.label)
        return
    }

    LaunchedEffect(profile.uid) {
        vm.attach(profile)
    }

    LaunchedEffect(vm) {
        vm.toastMessage.collect { onNotifyMain(it) }
    }

    val kitabList by vm.kitabList.collectAsStateWithLifecycle()
    val ingestionJobs by vm.ingestionJobs.collectAsStateWithLifecycle()
    val isSeedingCatalog by vm.isSeedingCatalog.collectAsStateWithLifecycle()

    val canManageLibrary = BahtsulAccessPolicy.canManageLibrary(role)
    val canProposeReference = BahtsulAccessPolicy.canProposeReference(role, profile)
    val canPush = role in setOf(
        UserRole.SUPER_ADMIN, UserRole.ADMIN, UserRole.PIMPINAN, UserRole.USTAZ
    ) || profile.isAlsoUstaz

    BahtsulLibraryScreen(
        kitabList = kitabList,
        ingestionJobs = ingestionJobs,
        canManageLibrary = canManageLibrary,
        canProposeReference = canProposeReference,
        isSeedingCatalog = isSeedingCatalog,
        canPushToKajian = canPush,
        defaultUstazName = profile.fullName.ifBlank { profile.email },
        onSyncLegalCatalog = { vm.syncCatalogToCloud(profile) },
        onPushToKajian = { kitab, tingkatan, jenis, kelompok, ustaz, jadwal ->
            onPushToKajian(kitab, kitab.fanIlmu, tingkatan, jenis, kelompok, ustaz, jadwal)
        },
        onAddKitab = { vm.addKitab(profile, it) },
        onImportBatchCsv = { vm.importBatchCsv(profile, it) },
        onAddChunk = { kitab, volume, page, chapter, arabicText, translationId, ctxBefore, ctxAfter, markVerified ->
            vm.addChunk(profile, kitab, volume, page, chapter, arabicText, translationId, ctxBefore, ctxAfter, markVerified)
        },
        onUpdateStatus = { kitab, status -> vm.updateStatus(profile, kitab, status) }
    )
}
