import { initializeApp } from 'https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js';
import {
  getAuth, GoogleAuthProvider, signInWithPopup, signInWithRedirect,
  getRedirectResult, onAuthStateChanged, signOut
} from 'https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js';
import {
  getFirestore, collection, doc, getDoc, getDocs, setDoc, updateDoc, deleteDoc,
  onSnapshot, query, where, serverTimestamp, arrayUnion
} from 'https://www.gstatic.com/firebasejs/11.1.0/firebase-firestore.js';
import { FIREBASE_CONFIG, FIRESTORE_DATABASE_ID, BOOTSTRAP_SUPER_ADMIN_EMAIL } from './firebase-config.js';
import { sanitizeId, normalizePhone, safeParseJson, todayIso, nowLabel, isStaffAdminRole, isPimpinanRole, isUstazRole } from './utils.js';

export const COLS = {
  SANTRI: 'santri_cloud',
  KIRIMAN: 'kiriman_uang_cloud',
  BILLS: 'student_bills_cloud',
  REKENING: 'rekening_cloud',
  TX: 'finance_tx_cloud',
  ZAKAT_IN: 'zakat_receipts_cloud',
  ZAKAT_OUT: 'zakat_distributions_cloud',
  SHODAQOH: 'shodaqoh_receipts_cloud',
  DEV_PROJ: 'dev_projects_cloud',
  DEV_DON: 'dev_donations_cloud',
  DEV_EXP: 'dev_expenses_cloud',
  ABSENSI: 'absensi_cloud',
  PERIZINAN: 'perizinan_cloud',
  PEMBINAAN: 'pembinaan_cloud',
  KITAB: 'kitab_cloud',
  MATERI: 'materi_cloud',
  HAFALAN: 'hafalan_cloud',
  PENILAIAN: 'penilaian_cloud',
  PENGUMUMAN: 'pengumuman_cloud',
  KEGIATAN: 'kegiatan_cloud',
  QUOTES: 'quotes_cloud',
  ARTICLES: 'articles_cloud'
};

const app = initializeApp(FIREBASE_CONFIG);
export const auth = getAuth(app);
export const db = getFirestore(app, FIRESTORE_DATABASE_ID);

const listeners = new Set();
let unsubs = [];

export const state = {
  booting: true,
  user: null,
  profile: null,
  authError: '',
  route: 'dashboard',
  notifications: [],
  seenNotifIds: new Set(JSON.parse(localStorage.getItem('mr_seen_notifs') || '[]')),
  release: null,
  users: [],
  santriLookups: [],
  alumni: [],
  jamaah: [],
  ustaz: [],
  auditLogs: [],
  data: Object.fromEntries(Object.values(COLS).map((k) => [k, []])),
  prayer: JSON.parse(localStorage.getItem('mr_prayer_prefs') || JSON.stringify({
    city: 'Kab. Sumedang',
    province: 'Jawa Barat',
    lat: -6.8586,
    lng: 107.9207,
    tzOffset: 7,
    soundMode: 'ADZAN_MAKKAH',
    reminderMinutes: 10
  }))
};

export function subscribe(fn) {
  listeners.add(fn);
  return () => listeners.delete(fn);
}

export function emit() {
  listeners.forEach((fn) => fn(state));
}

export function savePrayerPrefs(next) {
  state.prayer = { ...state.prayer, ...next };
  localStorage.setItem('mr_prayer_prefs', JSON.stringify(state.prayer));
  emit();
}

export function isBootstrapSuperAdmin(u = state.user) {
  return Boolean(u && u.emailVerified && String(u.email || '').toLowerCase() === BOOTSTRAP_SUPER_ADMIN_EMAIL.toLowerCase());
}

export function detachListeners() {
  unsubs.forEach((fn) => { try { fn(); } catch {} });
  unsubs = [];
}

function addToastCallback(cb) { toastFn = cb; }
let toastFn = () => {};
export function setToastHandler(fn) { addToastCallback(fn); }
export function toast(msg, isError = false) { toastFn(msg, isError); }

function pushNotif(id, title, body, route) {
  if (state.seenNotifIds.has(id)) return;
  state.seenNotifIds.add(id);
  const items = Array.from(state.seenNotifIds).slice(-200);
  localStorage.setItem('mr_seen_notifs', JSON.stringify(items));
  state.notifications = [{ id, title, body, route, time: nowLabel(), read: false }, ...state.notifications].slice(0, 50);
}

export function markAllNotifsRead() {
  state.notifications = state.notifications.map((n) => ({ ...n, read: true }));
  emit();
}

function watchCol(colName, qRef, handler) {
  const unsub = onSnapshot(qRef, (snap) => {
    const items = snap.docs.map((d) => ({ _id: d.id, ...d.data() }));
    if (handler) handler(items);
    else {
      state.data[colName] = items.sort((a, b) => String(b.dateIso || '').localeCompare(String(a.dateIso || '')));
    }
    emit();
  }, (err) => {
    console.warn('Listener error on', colName, err.message);
  });
  unsubs.push(unsub);
}

function attachApprovedListeners(uid, profile) {
  detachListeners();
  const role = profile.roleCode;
  const staff = isStaffAdminRole(role) || isBootstrapSuperAdmin();
  const pimpinan = isPimpinanRole(role);
  const ustaz = isUstazRole(role);

  // Release info (all signed-in)
  unsubs.push(onSnapshot(doc(db, 'app_meta', 'release_info'), (snap) => {
    state.release = snap.exists() ? snap.data() : null;
    if (state.release?.isSharedToUsers && state.release?.latestVersionName) {
      pushNotif(`rel_${state.release.latestVersionCode}`, `Update MY RIMUT v${state.release.latestVersionName}`, state.release.releaseNotes || 'Pembaruan tersedia.', 'settings');
    }
    emit();
  }));

  // Public approved collections
  const publicCols = [COLS.PENGUMUMAN, COLS.KEGIATAN, COLS.QUOTES, COLS.ARTICLES, COLS.KITAB, COLS.MATERI, COLS.REKENING, COLS.DEV_PROJ, COLS.DEV_DON];
  publicCols.forEach((c) => watchCol(c, collection(db, c)));

  // Directories
  watchCol('alumni', collection(db, 'alumni_cloud'), (items) => { state.alumni = items; });
  watchCol('jamaah', collection(db, 'jamaah_cloud'), (items) => { state.jamaah = items; });
  watchCol('ustaz', collection(db, 'ustaz_cloud'), (items) => { state.ustaz = items; });

  // Staff/Pimpinan/Ustaz vs Wali scoped operational collections
  if (staff || pimpinan) {
    watchCol('users', collection(db, 'users'), (items) => { state.users = items; });
    watchCol('santri_lookup', collection(db, 'santri_lookup'), (items) => { state.santriLookups = items; });
    watchCol('cloud_audit_logs', collection(db, 'cloud_audit_logs'), (items) => {
      state.auditLogs = items.sort((a, b) => (b.createdAt?.seconds || 0) - (a.createdAt?.seconds || 0)).slice(0, 80);
    });
    [COLS.SANTRI, COLS.KIRIMAN, COLS.BILLS, COLS.TX, COLS.ZAKAT_IN, COLS.ZAKAT_OUT, COLS.SHODAQOH, COLS.DEV_EXP, COLS.ABSENSI, COLS.PERIZINAN, COLS.PEMBINAAN, COLS.HAFALAN, COLS.PENILAIAN]
      .forEach((c) => watchCol(c, collection(db, c)));
  } else if (ustaz) {
    watchCol('santri_lookup', collection(db, 'santri_lookup'), (items) => { state.santriLookups = items; });
    [COLS.SANTRI, COLS.ABSENSI, COLS.PERIZINAN, COLS.PEMBINAAN, COLS.HAFALAN, COLS.PENILAIAN]
      .forEach((c) => watchCol(c, collection(db, c)));
  } else {
    // Wali / Alumni / Jamaah: strictly filtered queries matching firestore.rules
    watchCol(COLS.KIRIMAN, query(collection(db, COLS.KIRIMAN), where('ownerUid', '==', uid)));
    watchCol(COLS.ABSENSI, query(collection(db, COLS.ABSENSI), where('ownerUid', '==', uid)));
    watchCol(COLS.PERIZINAN, query(collection(db, COLS.PERIZINAN), where('ownerUid', '==', uid)));
    watchCol(COLS.BILLS, query(collection(db, COLS.BILLS), where('recipientUids', 'array-contains', uid)));
    watchCol(COLS.PENILAIAN, query(collection(db, COLS.PENILAIAN), where('recipientUids', 'array-contains', uid)));
    watchCol(COLS.HAFALAN, query(collection(db, COLS.HAFALAN), where('recipientUids', 'array-contains', uid)));
  }
}

export async function initAuth() {
  try {
    await getRedirectResult(auth);
  } catch (err) {
    state.authError = mapAuthError(err);
  }
  onAuthStateChanged(auth, async (u) => {
    detachListeners();
    state.user = u;
    state.profile = null;
    state.booting = false;
    if (!u) {
      emit();
      return;
    }
    unsubs.push(onSnapshot(doc(db, 'users', u.uid), async (snap) => {
      if (!snap.exists()) {
        if (isBootstrapSuperAdmin(u)) {
          await setDoc(doc(db, 'users', u.uid), {
            uid: u.uid,
            fullName: u.displayName || 'Super Admin',
            googleName: u.displayName || '',
            email: u.email,
            roleCode: 'SUPER_ADMIN',
            status: 'APPROVED',
            authProvider: 'google.com',
            createdAt: serverTimestamp(),
            updatedAt: serverTimestamp()
          });
          return;
        }
        state.profile = null;
        emit();
        return;
      }
      const p = { _id: snap.id, ...snap.data() };
      const prevStatus = state.profile?.status;
      state.profile = p;
      if (p.status === 'APPROVED' && (prevStatus !== 'APPROVED' || unsubs.length <= 1)) {
        attachApprovedListeners(u.uid, p);
      }
      emit();
    }, (err) => {
      state.authError = err.message;
      emit();
    }));
    emit();
  });
}

function mapAuthError(err) {
  const code = err?.code || '';
  if (code === 'auth/unauthorized-domain') {
    return `Domain ${window.location.hostname} belum ditambahkan di Firebase Console → Authentication → Settings → Authorized domains.`;
  }
  if (code === 'auth/popup-closed-by-user') return 'Login Google dibatalkan.';
  return err?.message || 'Gagal masuk dengan Google.';
}

export async function signInGoogle() {
  state.authError = '';
  emit();
  const provider = new GoogleAuthProvider();
  provider.setCustomParameters({ prompt: 'select_account' });
  try {
    await signInWithPopup(auth, provider);
  } catch (err) {
    if (err?.code === 'auth/popup-blocked' || err?.code === 'auth/operation-not-supported-in-this-environment') {
      await signInWithRedirect(auth, provider);
    } else {
      state.authError = mapAuthError(err);
      emit();
    }
  }
}

export async function logoutUser() {
  detachListeners();
  await signOut(auth);
  state.user = null;
  state.profile = null;
  state.route = 'dashboard';
  emit();
}

export async function completeRegistration(form) {
  const u = state.user;
  if (!u) throw new Error('Belum masuk akun Google.');
  const cleanName = String(form.fullName || '').trim();
  if (cleanName.length < 2) throw new Error('Nama akun minimal 2 karakter.');
  const roleCode = isBootstrapSuperAdmin(u) ? 'SUPER_ADMIN' : form.roleCode;
  const status = (isBootstrapSuperAdmin(u) || ['WALI_SANTRI', 'ALUMNI', 'JAMAAH'].includes(roleCode)) ? 'APPROVED' : 'PENDING';
  const phoneNorm = normalizePhone(form.phone || '');

  let linkedNis = String(form.linkedSantriNis || '').trim();
  let linkedNames = '';
  if (roleCode === 'WALI_SANTRI' && phoneNorm) {
    try {
      const idx = await getDoc(doc(db, 'wali_phone_index', phoneNorm));
      if (idx.exists()) {
        const d = idx.data();
        if (!linkedNis && Array.isArray(d.santriNisList)) linkedNis = d.santriNisList.join(', ');
        if (Array.isArray(d.santriNamesList)) linkedNames = d.santriNamesList.join(', ');
      }
    } catch {}
  }

  const profilePayload = {
    uid: u.uid,
    fullName: cleanName.slice(0, 100),
    googleName: String(u.displayName || '').slice(0, 100),
    email: String(u.email || '').slice(0, 120),
    phone: String(form.phone || '').slice(0, 30),
    phoneNormalized: phoneNorm,
    roleCode,
    status,
    linkedSantriNis: linkedNis.slice(0, 300),
    linkedSantriNames: linkedNames.slice(0, 500),
    authProvider: 'google.com',
    isAlsoAlumni: Boolean(form.isAlsoAlumni),
    isAlsoJamaah: Boolean(form.isAlsoJamaah),
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  };

  if (state.profile?.status === 'REJECTED') {
    await updateDoc(doc(db, 'users', u.uid), {
      fullName: profilePayload.fullName,
      googleName: profilePayload.googleName,
      phone: profilePayload.phone,
      phoneNormalized: phoneNorm,
      roleCode,
      status,
      linkedSantriNis: profilePayload.linkedSantriNis,
      linkedSantriNames: profilePayload.linkedSantriNames,
      approvalNote: '',
      updatedAt: serverTimestamp()
    });
  } else {
    await setDoc(doc(db, 'users', u.uid), profilePayload);
  }
  toast(status === 'APPROVED' ? 'Akun aktif! Selamat datang di MY RIMUT.' : 'Pendaftaran dikirim. Menunggu persetujuan Admin/Super Admin.');
}

export async function updateOwnDisplayName(newName) {
  const u = state.user;
  const clean = String(newName || '').trim();
  if (!u || clean.length < 2) throw new Error('Nama akun minimal 2 karakter.');
  await updateDoc(doc(db, 'users', u.uid), {
    fullName: clean.slice(0, 100),
    updatedAt: serverTimestamp()
  });
  toast(`Nama akun diperbarui menjadi "${clean}".`);
}

// Generic operational record upsert & delete matching CloudPayloadMapper & firestore.rules 100%
export async function upsertOp(colName, docKey, fields, payloadObj) {
  const u = state.user;
  const p = state.profile;
  if (!u || !p) throw new Error('Silakan masuk terlebih dahulu.');
  const key = sanitizeId(docKey);
  const rec = {
    docKey: key,
    collectionType: colName,
    ownerUid: String(fields.ownerUid || u.uid).slice(0, 128),
    title: String(fields.title || '').slice(0, 150),
    status: String(fields.status || 'Aktif').slice(0, 50),
    category: String(fields.category || '').slice(0, 80),
    nominal: Math.max(0, Math.round(Number(fields.nominal || 0))),
    dateIso: String(fields.dateIso || todayIso()).slice(0, 30),
    targetAudience: String(fields.targetAudience || 'Semua Pengguna').slice(0, 80),
    payloadJson: JSON.stringify(payloadObj || {}),
    updatedBy: String(p.fullName || u.displayName || 'Admin').slice(0, 120),
    updatedAt: serverTimestamp()
  };
  if (fields.ownerEmail) rec.ownerEmail = String(fields.ownerEmail).slice(0, 120);
  if (fields.santriNis) rec.santriNis = String(fields.santriNis).slice(0, 40);
  if (Array.isArray(fields.recipientUids) && fields.recipientUids.length) {
    rec.recipientUids = Array.from(new Set(fields.recipientUids.filter(Boolean))).slice(0, 40);
  }
  await setDoc(doc(db, colName, key), rec);
  return key;
}

export async function deleteOp(colName, docKey) {
  await deleteDoc(doc(db, colName, sanitizeId(docKey)));
}

export async function resolveRecipientsForNis(nis) {
  const cleanNis = sanitizeId(nis);
  if (!cleanNis) return [];
  const uids = new Set();
  state.users.forEach((usr) => {
    const list = String(usr.linkedSantriNis || '').split(/[,;\s]+/).map((s) => s.trim().toLowerCase()).filter(Boolean);
    if (list.includes(String(nis).trim().toLowerCase())) uids.add(usr.uid);
  });
  try {
    const lk = await getDoc(doc(db, 'santri_lookup', cleanNis));
    if (lk.exists() && Array.isArray(lk.data().waliUids)) {
      lk.data().waliUids.forEach((id) => uids.add(id));
    }
  } catch {}
  return Array.from(uids);
}

export async function saveSantriLookup(santri) {
  const key = sanitizeId(santri.nis);
  const phoneNorm = normalizePhone(santri.waliHp || '');
  const waliUids = await resolveRecipientsForNis(santri.nis);
  await setDoc(doc(db, 'santri_lookup', key), {
    ownerId: state.user.uid,
    nis: String(santri.nis).slice(0, 40),
    namaLengkap: String(santri.namaLengkap).slice(0, 100),
    kelas: String(santri.kelas || 'Umum').slice(0, 60),
    kelompokKajian: String(santri.kelompokKajian || '').slice(0, 80),
    ustazPengampuNama: String(santri.ustazPengampuNama || '').slice(0, 100),
    waliPhoneNormalized: phoneNorm,
    waliUids: waliUids.slice(0, 20),
    status: String(santri.status || 'Aktif').slice(0, 30),
    updatedAt: serverTimestamp()
  });
  if (phoneNorm.length >= 6) {
    await setDoc(doc(db, 'wali_phone_index', phoneNorm), {
      ownerId: state.user.uid,
      phoneNormalized: phoneNorm,
      santriNisList: arrayUnion(String(santri.nis)),
      santriNamesList: arrayUnion(String(santri.namaLengkap)),
      updatedAt: serverTimestamp()
    }, { merge: true });
  }
}

export async function approveOrUpdateUser(target, newRole, newStatus, note = '') {
  const actor = state.profile;
  const actorName = actor?.fullName || 'Admin';
  await updateDoc(doc(db, 'users', target.uid), {
    roleCode: newRole,
    status: newStatus,
    approvalNote: String(note || '').slice(0, 300),
    approvedBy: actorName.slice(0, 120),
    updatedAt: serverTimestamp()
  });
  if (isBootstrapSuperAdmin() || actor?.roleCode === 'SUPER_ADMIN') {
    if (newRole === 'ADMIN' && newStatus === 'APPROVED') {
      await setDoc(doc(db, 'staff_admins', target.uid), {
        uid: target.uid,
        email: target.email,
        approvedBy: actorName.slice(0, 120),
        createdAt: serverTimestamp()
      });
    } else if (target.roleCode === 'ADMIN' && (newRole !== 'ADMIN' || newStatus !== 'APPROVED')) {
      try { await deleteDoc(doc(db, 'staff_admins', target.uid)); } catch {}
    }
  }
}

export async function saveReleaseConfig(cfg) {
  const actorName = state.profile?.fullName || 'Admin';
  await setDoc(doc(db, 'app_meta', 'release_info'), {
    latestVersionName: String(cfg.latestVersionName).trim().slice(0, 40),
    latestVersionCode: Math.max(1, Math.round(Number(cfg.latestVersionCode) || 1)),
    apkDownloadUrl: String(cfg.apkDownloadUrl || '').trim().slice(0, 500),
    webPageUrl: String(cfg.webPageUrl || '').trim().slice(0, 500),
    versionJsonUrl: String(cfg.versionJsonUrl || '').trim().slice(0, 500),
    releaseNotes: String(cfg.releaseNotes || '').trim().slice(0, 2000),
    publishedDate: todayIso(),
    isForceUpdate: false,
    isSharedToUsers: Boolean(cfg.isSharedToUsers),
    sharedAtLabel: cfg.isSharedToUsers ? nowLabel() : '',
    updatedBy: actorName.slice(0, 120),
    updatedAt: serverTimestamp()
  });
}

export async function saveUstazDoc(u) {
  const key = sanitizeId(u.kodeUstaz || u.namaLengkap);
  await setDoc(doc(db, 'ustaz_cloud', key), {
    kodeUstaz: String(u.kodeUstaz).slice(0, 40),
    namaLengkap: String(u.namaLengkap).slice(0, 100),
    jenisKelamin: u.jenisKelamin === 'P' ? 'P' : 'L',
    noHp: String(u.noHp || '').slice(0, 30),
    email: String(u.email || '').slice(0, 120),
    keahlian: String(u.keahlian || '').slice(0, 120),
    kelompokKajian: String(u.kelompokKajian || 'Umum').slice(0, 100),
    isActive: true,
    visibility: 'PESANTREN_STAFF',
    updatedAt: serverTimestamp()
  });
}

export async function saveAlumniDoc(a) {
  const key = sanitizeId(a.nis || a.namaLengkap);
  await setDoc(doc(db, 'alumni_cloud', key), {
    userId: state.user.uid,
    nis: String(a.nis || key).slice(0, 40),
    namaLengkap: String(a.namaLengkap).slice(0, 100),
    tahunLulus: String(a.tahunLulus || '2024').slice(0, 10),
    angkatan: String(a.angkatan || '2024').slice(0, 40),
    pekerjaan: String(a.pekerjaan || '').slice(0, 80),
    kotaDomisili: String(a.kotaDomisili || '').slice(0, 60),
    visibility: 'ALUMNI_NETWORK',
    verified: true,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  });
}

export async function saveJamaahDoc(j) {
  const key = sanitizeId(j.kodeJamaah || j.namaLengkap);
  await setDoc(doc(db, 'jamaah_cloud', key), {
    userId: state.user.uid,
    kodeJamaah: String(j.kodeJamaah || key).slice(0, 40),
    namaLengkap: String(j.namaLengkap).slice(0, 100),
    kelompokMajelis: String(j.kelompokMajelis || 'Majelis Umum').slice(0, 80),
    tahunBergabung: String(j.tahunBergabung || '2026').slice(0, 10),
    kotaDomisili: String(j.kotaDomisili || '').slice(0, 60),
    statusKeaktifan: 'Aktif',
    visibility: 'JAMAAH_NETWORK',
    verified: true,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  });
}

export function recPayload(rec) {
  return safeParseJson(rec?.payloadJson);
}
