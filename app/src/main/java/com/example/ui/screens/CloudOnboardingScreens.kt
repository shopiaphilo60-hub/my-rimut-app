package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import com.example.ui.components.WaliDualAffiliationFormSection
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudUserProfile
import com.example.data.model.UserRole
import com.example.ui.theme.*
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

@Composable
fun CloudLoadingScreen(message: String = "Menyinkronkan akun online...") {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            CircularProgressIndicator(color = Emerald800)
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun CompleteRegistrationScreen(
    firebaseUser: FirebaseUser,
    isSubmitting: Boolean,
    errorMessage: String?,
    onLookupNis: suspend (String) -> Result<List<String>> = { Result.success(emptyList()) },
    onSubmit: (
        fullName: String,
        phone: String,
        role: UserRole,
        santriNis: String,
        tahunMasuk: String,
        tahunLulus: String,
        kelasTerakhir: String,
        jenisKelamin: String,
        pekerjaan: String,
        instansi: String,
        kota: String,
        pesan: String,
        jamaahMajelis: String,
        jamaahTahunBergabung: String,
        isAlsoAlumni: Boolean,
        isAlsoJamaah: Boolean,
        alumniAngkatan: String,
        jamaahKota: String
    ) -> Unit,
    onSignOut: () -> Unit
) {
    val selectableRoles = remember {
        listOf(
            UserRole.WALI_SANTRI,
            UserRole.ALUMNI,
            UserRole.JAMAAH,
            UserRole.USTAZ,
            UserRole.PIMPINAN,
            UserRole.ADMIN
        )
    }

    val googleDisplayName = remember(firebaseUser.uid) { firebaseUser.displayName?.trim().orEmpty() }
    val scope = rememberCoroutineScope()
    var selectedRole by remember { mutableStateOf(UserRole.WALI_SANTRI) }
    // Account name may optionally match the Google display name or be customized
    var fullName by remember(firebaseUser.uid) { mutableStateOf(googleDisplayName) }
    var phone by remember { mutableStateOf(firebaseUser.phoneNumber.orEmpty()) }
    var santriNis by remember { mutableStateOf("") }
    var nisPreviewResults by remember { mutableStateOf<List<String>>(emptyList()) }
    var nisChecking by remember { mutableStateOf(false) }
    var nisCheckError by remember { mutableStateOf<String?>(null) }

    // Alumni auto-registration fields
    var tahunMasuk by remember { mutableStateOf("2018") }
    var tahunLulus by remember { mutableStateOf("2024") }
    var kelasTerakhir by remember { mutableStateOf("Ulya A") }
    var jk by remember { mutableStateOf("L") }
    var pekerjaan by remember { mutableStateOf("") }
    var instansi by remember { mutableStateOf("") }
    var kota by remember { mutableStateOf("") }
    var pesan by remember { mutableStateOf("") }

    // Jama'ah auto-registration fields
    var jamaahMajelis by remember { mutableStateOf("Majelis Ta'lim Ahad Pagi") }
    var jamaahTahun by remember { mutableStateOf("2026") }

    // Dual-affiliation data-only flags for Wali Santri
    var isAlsoAlumni by remember { mutableStateOf(false) }
    var isAlsoJamaah by remember { mutableStateOf(false) }
    var alumniAngkatan by remember { mutableStateOf("") }
    var jamaahKota by remember { mutableStateOf("") }

    val needsApproval = selectedRole in setOf(UserRole.ADMIN, UserRole.PIMPINAN, UserRole.USTAZ)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Lengkapi Pendaftaran Akun", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Surface(shape = RoundedCornerShape(12.dp), color = Emerald50, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Akun Google: ${firebaseUser.email ?: "-"}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Emerald900
                    )
                    if (googleDisplayName.isNotBlank()) {
                        Text(
                            "Nama Google: $googleDisplayName (boleh dipakai atau diganti sesuai keinginan)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald800
                        )
                    }
                }
            }

            ElevatedCard(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Pilih Peran Anda:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(selectableRoles, key = { it.code }) { r ->
                            FilterChip(
                                selected = selectedRole == r,
                                onClick = { selectedRole = r },
                                label = { Text(r.label) },
                                modifier = Modifier.testTag("reg_role_${r.code.lowercase()}")
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (needsApproval) StatusWarningBg else Emerald50,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                if (needsApproval) Icons.Outlined.HourglassTop else Icons.Outlined.Verified,
                                contentDescription = null,
                                tint = if (needsApproval) StatusWarning else Emerald800,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                when (selectedRole) {
                                    UserRole.WALI_SANTRI ->
                                        "Langsung aktif! Tautkan NIS anak Anda agar data santri & wali langsung tersinkron otomatis ke aplikasi Super Admin dan Admin."
                                    UserRole.ALUMNI ->
                                        "Langsung aktif & otomatis tercatat sebagai Alumni di direktori tanpa perlu input tambahan."
                                    UserRole.JAMAAH ->
                                        "Langsung aktif & otomatis tercatat sebagai Jama'ah di direktori untuk silaturahmi serta kirim Zakat & Shodaqoh."
                                    UserRole.USTAZ ->
                                        "Akun Ustaz akan berstatus MENUNGGU hingga dikonfirmasi Super Admin atau Admin Terpadu. Setelah disetujui, otomatis masuk ke Data Ustaz untuk diberi kelas & santri binaan."
                                    UserRole.ADMIN ->
                                        "Akun Admin Terpadu wajib dikonfirmasi oleh Super Admin (Pengembang)."
                                    else ->
                                        "Akun ${selectedRole.label} akan berstatus MENUNGGU hingga dikonfirmasi Super Admin atau Admin Terpadu."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (needsApproval) StatusWarning else Emerald900
                            )
                        }
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Nama Akun (Opsional sama dengan Google)") },
                        placeholder = { Text("Tulis nama lengkap atau panggilan Anda") },
                        leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                        supportingText = {
                            Text("Boleh sama dengan nama profil Google Anda, atau gunakan nama lain.")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("reg_fullname_input")
                    )
                    if (googleDisplayName.isNotBlank() && !fullName.trim().equals(googleDisplayName, ignoreCase = true)) {
                        TextButton(
                            onClick = { fullName = googleDisplayName },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("btn_use_google_name")
                        ) {
                            Icon(Icons.Outlined.AccountCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Gunakan Nama Google ($googleDisplayName)")
                        }
                    }

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.filter { c -> c.isDigit() || c == '+' || c == '-' || c == ' ' } },
                        label = {
                            Text(if (selectedRole == UserRole.WALI_SANTRI) "No. HP / WhatsApp Wali (untuk sinkron anak)" else "No. HP / WhatsApp")
                        },
                        leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("reg_phone_input")
                    )

                    if (selectedRole == UserRole.WALI_SANTRI) {
                        OutlinedTextField(
                            value = santriNis,
                            onValueChange = {
                                santriNis = it
                                nisCheckError = null
                            },
                            label = { Text("NIS Anak (Pisahkan koma jika lebih dari 1)") },
                            placeholder = { Text("Contoh: RM-2026-001") },
                            leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("reg_nis_input")
                        )
                        FilledTonalButton(
                            enabled = !nisChecking && santriNis.trim().length >= 2,
                            onClick = {
                                scope.launch {
                                    nisChecking = true
                                    nisCheckError = null
                                    onLookupNis(santriNis)
                                        .onSuccess { list ->
                                            nisPreviewResults = list
                                            if (list.isEmpty()) {
                                                nisCheckError = "NIS belum ditemukan di cloud. Anda tetap bisa mendaftar dan tersinkron otomatis saat Admin menambahkan/menyinkronkan santri."
                                            }
                                        }
                                        .onFailure {
                                            nisCheckError = "Gagal memeriksa NIS: ${it.message}"
                                        }
                                    nisChecking = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("reg_check_nis_btn")
                        ) {
                            if (nisChecking) {
                                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Memeriksa NIS...")
                            } else {
                                Icon(Icons.Outlined.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Cek & Tautkan NIS Anak")
                            }
                        }
                        if (nisPreviewResults.isNotEmpty()) {
                            Surface(shape = RoundedCornerShape(10.dp), color = StatusSuccessBg, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    "Ditemukan: ${nisPreviewResults.joinToString(", ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusSuccess,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        if (!nisCheckError.isNullOrBlank()) {
                            Surface(shape = RoundedCornerShape(10.dp), color = StatusWarningBg, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    nisCheckError.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusWarning,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        WaliDualAffiliationFormSection(
                            isAlsoAlumni = isAlsoAlumni,
                            onAlsoAlumniChange = { isAlsoAlumni = it },
                            alumniTahunLulus = tahunLulus,
                            onAlumniTahunLulusChange = { tahunLulus = it },
                            alumniAngkatan = alumniAngkatan,
                            onAlumniAngkatanChange = { alumniAngkatan = it },
                            alumniKota = kota,
                            onAlumniKotaChange = { kota = it },
                            isAlsoJamaah = isAlsoJamaah,
                            onAlsoJamaahChange = { isAlsoJamaah = it },
                            jamaahMajelis = jamaahMajelis,
                            onJamaahMajelisChange = { jamaahMajelis = it },
                            jamaahTahunBergabung = jamaahTahun,
                            onJamaahTahunBergabungChange = { jamaahTahun = it },
                            jamaahKota = jamaahKota,
                            onJamaahKotaChange = { jamaahKota = it }
                        )
                    }

                    if (selectedRole == UserRole.ALUMNI) {
                        Text("Data Kelulusan Alumni (Otomatis Tercatat):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = jk == "L", onClick = { jk = "L" }, label = { Text("Putra") })
                            FilterChip(selected = jk == "P", onClick = { jk = "P" }, label = { Text("Putri") })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = tahunMasuk,
                                onValueChange = { tahunMasuk = it.filter { c -> c.isDigit() }.take(4) },
                                label = { Text("Thn Masuk") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = tahunLulus,
                                onValueChange = { tahunLulus = it.filter { c -> c.isDigit() }.take(4) },
                                label = { Text("Thn Lulus") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = kelasTerakhir,
                            onValueChange = { kelasTerakhir = it },
                            label = { Text("Kelas Terakhir") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = pekerjaan,
                            onValueChange = { pekerjaan = it },
                            label = { Text("Pekerjaan / Profesi (Opsional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = instansi,
                            onValueChange = { instansi = it },
                            label = { Text("Instansi / Kampus (Opsional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = kota,
                            onValueChange = { kota = it },
                            label = { Text("Kota Domisili (Opsional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = pesan,
                            onValueChange = { pesan = it },
                            label = { Text("Pesan untuk Pesantren (Opsional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (selectedRole == UserRole.JAMAAH) {
                        Text("Profil Jama'ah (Otomatis Tercatat):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = jk == "L", onClick = { jk = "L" }, label = { Text("Ikhwan") })
                            FilterChip(selected = jk == "P", onClick = { jk = "P" }, label = { Text("Akhwat") })
                        }
                        OutlinedTextField(
                            value = jamaahMajelis,
                            onValueChange = { jamaahMajelis = it },
                            label = { Text("Kelompok Majelis / Kajian") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = jamaahTahun,
                            onValueChange = { jamaahTahun = it.filter { c -> c.isDigit() }.take(4) },
                            label = { Text("Tahun Bergabung") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = pekerjaan,
                            onValueChange = { pekerjaan = it },
                            label = { Text("Pekerjaan / Profesi (Opsional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = kota,
                            onValueChange = { kota = it },
                            label = { Text("Kota Domisili (Opsional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = pesan,
                            onValueChange = { pesan = it },
                            label = { Text("Pesan / Doa untuk Pesantren (Opsional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Surface(color = StatusDangerBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(errorMessage, color = StatusDanger, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                        }
                    }

                    Button(
                        enabled = !isSubmitting && fullName.trim().length >= 2,
                        onClick = {
                            onSubmit(
                                fullName,
                                phone,
                                selectedRole,
                                santriNis,
                                tahunMasuk,
                                tahunLulus,
                                kelasTerakhir,
                                jk,
                                pekerjaan,
                                instansi,
                                kota,
                                pesan,
                                jamaahMajelis,
                                jamaahTahun,
                                isAlsoAlumni,
                                isAlsoJamaah,
                                alumniAngkatan,
                                jamaahKota
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_registration_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(color = PureWhite, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        } else {
                            Text(
                                if (needsApproval) "Ajukan Akun & Tunggu Konfirmasi"
                                else "Daftar & Masuk Sekarang"
                            )
                        }
                    }

                    TextButton(onClick = onSignOut, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        Text("Gunakan Akun Google Lain")
                    }
                }
            }
        }
    }
}

@Composable
fun PendingApprovalScreen(
    profile: CloudUserProfile,
    onSignOut: () -> Unit
) {
    val roleLabel = UserRole.fromCode(profile.roleCode).label
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        ElevatedCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp)) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(shape = RoundedCornerShape(999.dp), color = StatusWarningBg, modifier = Modifier.size(72.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.HourglassTop, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(36.dp))
                    }
                }
                Text("Menunggu Konfirmasi Admin", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "Akun Anda (${profile.email}) terdaftar sebagai $roleLabel dan sedang menunggu persetujuan Super Admin / Admin Terpadu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(shape = RoundedCornerShape(12.dp), color = Emerald50, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Halaman ini akan masuk otomatis ke aplikasi begitu akun Anda disetujui. Jika mendaftar sebagai Ustaz, data Anda langsung tersinkron ke daftar Ustaz untuk diberi kelas & santri binaan.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald900,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pending_sign_out")
                ) {
                    Icon(Icons.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Keluar / Ganti Akun")
                }
            }
        }
    }
}

@Composable
fun RejectedAccountScreen(
    profile: CloudUserProfile,
    isSubmitting: Boolean,
    onResubmitAsRole: (UserRole) -> Unit,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        ElevatedCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp)) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(shape = RoundedCornerShape(999.dp), color = StatusDangerBg, modifier = Modifier.size(72.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Block, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(36.dp))
                    }
                }
                Text("Pengajuan Peran Ditolak", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    profile.approvalNote.ifBlank { "Pengajuan sebagai ${UserRole.fromCode(profile.roleCode).label} belum disetujui oleh Super Admin." },
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusDanger
                )
                Button(
                    enabled = !isSubmitting,
                    onClick = { onResubmitAsRole(UserRole.WALI_SANTRI) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Masuk sebagai Wali Santri (Aktif Otomatis)") }
                FilledTonalButton(
                    enabled = !isSubmitting,
                    onClick = { onResubmitAsRole(UserRole.ALUMNI) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Masuk sebagai Alumni (Aktif Otomatis)") }
                OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                    Text("Keluar / Ganti Akun")
                }
            }
        }
    }
}
