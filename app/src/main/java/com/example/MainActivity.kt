package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bahtsul.ai.configureAppCheck
import com.example.data.cloud.AccountStatus
import com.example.data.cloud.CloudUserProfile
import com.example.data.cloud.signOutGoogle
import com.example.ui.MyRimutRoot
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CloudLoadingScreen
import com.example.ui.screens.CompleteRegistrationScreen
import com.example.ui.screens.PendingApprovalScreen
import com.example.ui.screens.RejectedAccountScreen
import com.example.ui.theme.MyRimutTheme
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val app = application as MyRimutApp
            val appConfig by app.prefsManager.appConfig.collectAsStateWithLifecycle(
                initialValue = com.example.data.local.AppConfigPrefs()
            )

            MyRimutTheme(darkTheme = appConfig.darkMode) {
                if (!app.isFirebaseReady) {
                    FirebaseConfigMissingScreen(
                        detail = app.firebaseInitError,
                        onClose = { finish() }
                    )
                } else {
                    val authInstance = remember {
                        runCatching { Firebase.auth }.getOrNull()
                    }
                    if (authInstance == null) {
                        FirebaseConfigMissingScreen(
                            detail = "Layanan Firebase Auth tidak dapat dimulai di perangkat ini.",
                            onClose = { finish() }
                        )
                    } else {
                        var firebaseUser by remember { mutableStateOf(authInstance.currentUser) }

                        DisposableEffect(authInstance) {
                            val listener = FirebaseAuth.AuthStateListener { auth ->
                                firebaseUser = auth.currentUser
                            }
                            authInstance.addAuthStateListener(listener)
                            onDispose { authInstance.removeAuthStateListener(listener) }
                        }

                        if (firebaseUser == null) {
                            AuthScreen(
                                customLogoUri = appConfig.customLogoUri,
                                onAuthSuccess = { firebaseUser = authInstance.currentUser }
                            )
                        } else {
                            val uid = firebaseUser!!.uid
                            key(uid) {
                                AuthenticatedCloudGate(
                                    app = app,
                                    firebaseUser = firebaseUser!!,
                                    onSignedOut = { firebaseUser = null }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FirebaseConfigMissingScreen(
    detail: String?,
    onClose: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.CloudOff,
                        contentDescription = "Konfigurasi Firebase belum tersedia",
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Konfigurasi Firebase Belum Aktif",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "APK ini dibangun tanpa konfigurasi Firebase yang lengkap sehingga aplikasi tidak bisa terhubung ke server dan login Google.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Cara memperbaiki:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "1. Pastikan file app/google-services.json ikut ter-push ke repositori GitHub Anda (atau isi secret GOOGLE_SERVICES_JSON di Settings -> Secrets and variables -> Actions).",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "2. Jalankan ulang workflow Build & Release MY RIMUT APK di GitHub Actions.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "3. Unduh dan pasang APK versi terbaru hasil build tersebut.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (!detail.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Detail: $detail",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = onClose,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 320.dp)
                    .heightIn(min = 48.dp)
                    .testTag("firebase_missing_close_button")
            ) {
                Text("Tutup Aplikasi")
            }
        }
    }
}

@Composable
private fun AuthenticatedCloudGate(
    app: MyRimutApp,
    firebaseUser: FirebaseUser,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val cloudRepo = app.cloudRepository
    val vm: MainViewModel = viewModel(key = firebaseUser.uid)

    var profileLoaded by remember(firebaseUser.uid) { mutableStateOf(false) }
    var profile by remember(firebaseUser.uid) { mutableStateOf<CloudUserProfile?>(null) }
    var profileError by remember(firebaseUser.uid) { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    val doSignOut: () -> Unit = {
        vm.detachListenersBeforeSignOut()
        signOutGoogle(credentialManager, scope) {
            onSignedOut()
        }
    }

    // Bootstrap Super Admin (Pengembang) synced to Google AI Studio account when eligible
    LaunchedEffect(firebaseUser.uid) {
        if (cloudRepo.isBootstrapSuperAdmin(firebaseUser)) {
            cloudRepo.bootstrapSuperAdminIfEligible(firebaseUser)
                .onFailure { profileError = it.message }
        }
    }

    // Live profile observation (gated to authenticated UID)
    LaunchedEffect(firebaseUser.uid) {
        cloudRepo.observeUserProfile(firebaseUser.uid)
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                profileError = (fsErr ?: error).message ?: "Gagal memuat profil online."
                profileLoaded = true
            }
            .collect { doc ->
                profile = doc
                profileLoaded = true
                profileError = null
            }
    }

    when {
        !profileLoaded -> CloudLoadingScreen("Memeriksa status akun online...")
        profile == null -> CompleteRegistrationScreen(
            firebaseUser = firebaseUser,
            isSubmitting = isSubmitting,
            errorMessage = formError ?: profileError,
            onLookupNis = { nisRaw -> cloudRepo.previewSantriByNis(nisRaw) },
            onSubmit = { fullName, phone, role, nis, thnMasuk, thnLulus, kelas, jk, job, instansi, kota, pesan, jamaahMajelis, jamaahTahun, isAlsoAlumni, isAlsoJamaah, alumniAngkatan, jamaahKota ->
                scope.launch {
                    isSubmitting = true
                    formError = null
                    cloudRepo.registerOnlineAccount(
                        user = firebaseUser,
                        fullName = fullName,
                        phone = phone,
                        role = role,
                        santriNisInput = nis,
                        alumniTahunMasuk = thnMasuk,
                        alumniTahunLulus = thnLulus,
                        alumniKelasTerakhir = kelas,
                        alumniJenisKelamin = jk,
                        alumniPekerjaan = job,
                        alumniInstansi = instansi,
                        alumniKota = kota,
                        alumniPesan = pesan,
                        jamaahMajelis = jamaahMajelis,
                        jamaahTahunBergabung = jamaahTahun,
                        isAlsoAlumni = isAlsoAlumni,
                        isAlsoJamaah = isAlsoJamaah,
                        alumniAngkatan = alumniAngkatan,
                        jamaahKota = jamaahKota
                    ).onSuccess { created ->
                        profile = created
                    }.onFailure { err ->
                        formError = err.message ?: "Pendaftaran gagal disimpan."
                    }
                    isSubmitting = false
                }
            },
            onSignOut = doSignOut
        )
        profile!!.status == AccountStatus.PENDING -> PendingApprovalScreen(
            profile = profile!!,
            onSignOut = doSignOut
        )
        profile!!.status == AccountStatus.REJECTED -> RejectedAccountScreen(
            profile = profile!!,
            isSubmitting = isSubmitting,
            onResubmitAsRole = { newRole ->
                scope.launch {
                    isSubmitting = true
                    cloudRepo.resubmitAfterRejection(
                        user = firebaseUser,
                        fullName = profile!!.fullName,
                        phone = profile!!.phone,
                        role = newRole
                    )
                    isSubmitting = false
                }
            },
            onSignOut = doSignOut
        )
        else -> {
            LaunchedEffect(firebaseUser.uid, profile) {
                vm.attachCloudSession(firebaseUser, profile!!)
            }
            val localUser by vm.currentUser.collectAsStateWithLifecycle()
            if (localUser == null) {
                CloudLoadingScreen("Menyiapkan ruang kerja ${profile!!.fullName}...")
            } else {
                MyRimutRoot(vm = vm, cloudProfile = profile, onSignOut = doSignOut)
            }
        }
    }
}
