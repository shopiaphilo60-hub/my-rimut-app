import { el, roleLabel, isStaffAdminRole, isSuperAdminRole, ROLES } from './utils.js';
import { WEB_APP_VERSION } from './firebase-config.js';
import { updateOwnDisplayName, approveOrUpdateUser, saveReleaseConfig, logoutUser, toast } from './store.js';

export function renderSettings(state) {
  const p = state.profile;
  const staff = isStaffAdminRole(p?.roleCode);
  const superAdmin = isSuperAdminRole(p?.roleCode);
  const googleName = state.user?.displayName || p?.googleName || '';

  const nameInput = el('input', { class: 'input', value: p?.fullName || '', placeholder: 'Nama tampilan akun' });
  const nameCard = el('div', { class: 'card' },
    el('div', { class: 'card-title' }, 'Nama Akun MY RIMUT'),
    el('div', { class: 'card-meta' }, 'Nama akun boleh sama atau berbeda dengan nama akun Google Anda.'),
    nameInput,
    el('div', { class: 'btn-row' },
      googleName ? el('button', { class: 'btn btn-sm btn-outline', onClick: () => { nameInput.value = googleName; } }, 'Pakai Nama Google') : null,
      el('button', { class: 'btn btn-sm btn-primary', onClick: async () => {
        try { await updateOwnDisplayName(nameInput.value); } catch (e) { toast(e.message, true); }
      } }, 'Simpan Nama')
    )
  );

  const rel = state.release || {};
  const releaseCard = staff ? (() => {
    const vName = el('input', { class: 'input', value: rel.latestVersionName || WEB_APP_VERSION });
    const vCode = el('input', { class: 'input', type: 'number', value: String(rel.latestVersionCode || 1) });
    const webUrl = el('input', { class: 'input', value: rel.webPageUrl || '' });
    const apkUrl = el('input', { class: 'input', value: rel.apkDownloadUrl || '' });
    const jsonUrl = el('input', { class: 'input', value: rel.versionJsonUrl || '' });
    const notes = el('textarea', { class: 'textarea' }, rel.releaseNotes || '');
    const shareChk = el('input', { type: 'checkbox', checked: Boolean(rel.isSharedToUsers) });
    return el('div', { class: 'card' },
      el('div', { class: 'card-header' },
        el('div', { class: 'card-title' }, 'Panel Rilis APK (Admin & Super Admin)'),
        el('span', { class: `pill ${rel.isSharedToUsers ? 'ok' : 'muted'}` }, rel.isSharedToUsers ? 'Dibagikan' : 'Draf')
      ),
      el('div', { class: 'grid-2' },
        el('div', { class: 'field' }, el('label', {}, 'Nama Versi'), vName),
        el('div', { class: 'field' }, el('label', {}, 'Kode Versi'), vCode)
      ),
      el('div', { class: 'field' }, el('label', {}, 'URL GitHub Pages'), webUrl),
      el('div', { class: 'field' }, el('label', {}, 'URL Download APK'), apkUrl),
      el('div', { class: 'field' }, el('label', {}, 'URL version.json'), jsonUrl),
      el('div', { class: 'field' }, el('label', {}, 'Catatan Pembaruan'), notes),
      el('label', { class: 'switch-row' },
        el('span', { style: { fontWeight: '700', fontSize: '13.5px' } }, 'Bagikan Update ke Semua Akun'),
        shareChk
      ),
      el('button', { class: 'btn btn-primary btn-block', onClick: async () => {
        try {
          await saveReleaseConfig({
            latestVersionName: vName.value,
            latestVersionCode: vCode.value,
            webPageUrl: webUrl.value,
            apkDownloadUrl: apkUrl.value,
            versionJsonUrl: jsonUrl.value,
            releaseNotes: notes.value,
            isSharedToUsers: shareChk.checked
          });
          toast(shareChk.checked ? 'Update disimpan & langsung dibagikan ke seluruh akun.' : 'Rilis disimpan sebagai draf (tanpa notif).');
        } catch (e) { toast(e.message, true); }
      } }, 'Simpan Pengaturan Rilis')
    );
  })() : null;

  return [
    el('div', { class: 'card' },
      el('div', { class: 'card-title' }, p?.fullName || state.user?.displayName || ''),
      el('div', { class: 'card-meta' }, `${state.user?.email || ''} • ${roleLabel(p?.roleCode)}`),
      el('span', { class: 'pill ok', style: { alignSelf: 'flex-start' } }, `Web App iPhone (PWA) v${WEB_APP_VERSION}`)
    ),
    nameCard,
    releaseCard,
    el('div', { class: 'card' },
      el('div', { class: 'card-title' }, 'Pasang di Layar Utama iPhone'),
      el('div', { class: 'card-body' }, '1. Buka tautan ini di Safari iPhone.\n2. Ketuk ikon Bagikan (Share).\n3. Pilih "Tambahkan ke Layar Utama" (Add to Home Screen).')
    ),
    el('a', { href: '../', class: 'btn btn-tonal btn-block', style: { textDecoration: 'none' } }, 'Halaman Download APK Android'),
    el('button', { class: 'btn btn-danger btn-block', onClick: logoutUser }, 'Keluar Akun Google')
  ];
}

export function renderUsersAdmin(state) {
  const staff = isStaffAdminRole(state.profile?.roleCode);
  const superAdmin = isSuperAdminRole(state.profile?.roleCode);
  if (!staff) return [el('div', { class: 'empty-box' }, 'Hanya Admin Terpadu & Super Admin yang dapat mengelola akun.')];
  const users = [...state.users].sort((a, b) => (a.status === 'PENDING' ? -1 : 1) - (b.status === 'PENDING' ? -1 : 1));
  return users.map((u) => {
    const canTouch = superAdmin || !['SUPER_ADMIN', 'ADMIN'].includes(u.roleCode);
    const roleSel = el('select', { class: 'select', style: { minHeight: '38px' } },
      ROLES.filter((r) => superAdmin || !['SUPER_ADMIN', 'ADMIN'].includes(r.code))
        .map((r) => el('option', { value: r.code, selected: u.roleCode === r.code }, r.label))
    );
    return el('div', { class: 'card' },
      el('div', { class: 'card-header' },
        el('div', { class: 'card-title' }, u.fullName || u.email),
        el('span', { class: `pill ${u.status === 'APPROVED' ? 'ok' : u.status === 'REJECTED' ? 'danger' : 'warn'}` }, u.status)
      ),
      el('div', { class: 'card-meta' }, `${u.email} • ${roleLabel(u.roleCode)}${u.linkedSantriNis ? ` • NIS: ${u.linkedSantriNis}` : ''}`),
      canTouch ? el('div', { class: 'btn-row' },
        roleSel,
        el('button', { class: 'btn btn-sm btn-primary', onClick: async () => {
          try { await approveOrUpdateUser(u, roleSel.value, 'APPROVED', 'Disetujui melalui Web App'); toast(`${u.fullName} disetujui.`); } catch (e) { toast(e.message, true); }
        } }, 'Setujui'),
        el('button', { class: 'btn btn-sm btn-danger', onClick: async () => {
          try { await approveOrUpdateUser(u, u.roleCode, 'REJECTED', 'Perlu perbaikan data'); toast(`${u.fullName} ditolak.`); } catch (e) { toast(e.message, true); }
        } }, 'Tolak')
      ) : null
    );
  });
}
