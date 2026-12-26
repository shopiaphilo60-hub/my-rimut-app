import {
  el, todayIso, roleLabel, isStaffAdminRole, canEditArticles, matchesAudience,
  QUOTE_TEMPLATES, quoteTemplateFor, compressImageToDataUri, isSafeUrl, sanitizeId
} from './utils.js';
import {
  COLS, signInGoogle, logoutUser, completeRegistration, upsertOp, deleteOp,
  recPayload, toast
} from './store.js';

export function renderAuthScreen(state) {
  const errBox = state.authError ? el('div', { class: 'notice danger', style: { marginBottom: '12px' } }, state.authError) : null;
  const ua = navigator.userAgent || '';
  const isIOS = /iPad|iPhone|iPod/.test(ua) || (navigator.platform === 'MacIntel' && navigator.maxTouchPoints > 1);
  const iosTip = isIOS
    ? el('div', { class: 'notice warn', style: { marginTop: '12px' } }, 'Tips iPhone: Ketuk ikon Bagikan di Safari lalu pilih "Tambahkan ke Layar Utama" agar MY RIMUT terpasang seperti aplikasi asli.')
    : null;

  return el('div', { class: 'auth-screen' },
    el('img', { src: '../assets/icons/apple-touch-icon.png', alt: 'Logo MY RIMUT', class: 'boot-logo' }),
    el('h1', { class: 'brand-title' }, 'MY RIMUT'),
    el('p', { class: 'boot-sub' }, 'Pondok Pesantren Riyadlul Muttaqien • Aplikasi iPhone, Web & Android'),
    el('div', { class: 'auth-card' },
      el('h2', { style: { fontSize: '18px', fontWeight: '800', color: 'var(--emerald-900)', marginBottom: '6px' } }, 'Masuk ke Akun Anda'),
      el('p', { class: 'text-muted', style: { marginBottom: '14px' } }, 'Gunakan akun Google yang sama dengan aplikasi Android agar seluruh data tersinkron otomatis.'),
      errBox,
      el('button', { class: 'btn btn-primary btn-block', onClick: signInGoogle }, 'Masuk dengan Google'),
      iosTip,
      el('div', { class: 'divider', style: { margin: '14px 0 10px' } }),
      el('a', { href: '../', style: { fontSize: '13px', fontWeight: '700', color: 'var(--emerald-900)', textDecoration: 'none', display: 'block', textAlign: 'center' } }, '← Kembali ke Halaman Unduh APK Android')
    )
  );
}

export function renderOnboardingScreen(state) {
  const u = state.user;
  const googleName = u?.displayName || '';
  const rejected = state.profile?.status === 'REJECTED';
  const nameInput = el('input', {
    class: 'input', type: 'text',
    value: state.profile?.fullName || googleName,
    placeholder: 'Nama lengkap akun MY RIMUT'
  });
  const roleSel = el('select', { class: 'select' },
    el('option', { value: 'WALI_SANTRI' }, 'Wali Santri (Aktif Langsung)'),
    el('option', { value: 'ALUMNI' }, 'Alumni (Aktif Langsung)'),
    el('option', { value: 'JAMAAH' }, "Jama'ah (Aktif Langsung)"),
    el('option', { value: 'USTAZ' }, 'Ustaz / Pengajar (Menunggu Konfirmasi)'),
    el('option', { value: 'PIMPINAN' }, 'Pimpinan Pondok (Menunggu Konfirmasi)'),
    el('option', { value: 'ADMIN' }, 'Admin Terpadu (Menunggu Konfirmasi)')
  );
  const phoneInput = el('input', { class: 'input', type: 'tel', value: state.profile?.phone || '', placeholder: 'Contoh: 081234567890' });
  const nisInput = el('input', { class: 'input', type: 'text', value: state.profile?.linkedSantriNis || '', placeholder: 'Opsional: NIS anak (pisahkan koma)' });
  const nisWrap = el('div', { class: 'field' }, el('label', {}, 'NIS Anak (Untuk Wali Santri)'), nisInput);
  const syncVis = () => { nisWrap.style.display = roleSel.value === 'WALI_SANTRI' ? 'flex' : 'none'; };
  roleSel.addEventListener('change', syncVis);
  if (state.profile?.roleCode) roleSel.value = state.profile.roleCode;
  syncVis();

  const errEl = el('div', { class: 'notice danger', style: { display: 'none', marginBottom: '10px' } });
  const submitBtn = el('button', {
    class: 'btn btn-primary btn-block',
    onClick: async () => {
      errEl.style.display = 'none';
      submitBtn.disabled = true;
      try {
        await completeRegistration({
          fullName: nameInput.value,
          roleCode: roleSel.value,
          phone: phoneInput.value,
          linkedSantriNis: nisInput.value
        });
      } catch (e) {
        errEl.textContent = e.message || 'Gagal menyimpan pendaftaran.';
        errEl.style.display = 'block';
        submitBtn.disabled = false;
      }
    }
  }, rejected ? 'Kirim Ulang Pendaftaran' : 'Simpan & Lanjutkan');

  return el('div', { class: 'auth-screen' },
    el('h1', { class: 'brand-title', style: { fontSize: '26px' } }, 'Lengkapi Profil'),
    el('p', { class: 'boot-sub' }, u?.email || ''),
    el('div', { class: 'auth-card' },
      rejected ? el('div', { class: 'notice danger', style: { marginBottom: '10px' } }, `Pengajuan sebelumnya ditolak: ${state.profile?.approvalNote || 'Periksa kembali data Anda.'}`) : null,
      errEl,
      el('div', { class: 'field' },
        el('label', {}, 'Nama Akun MY RIMUT (Boleh sama/berbeda dengan Google)'),
        nameInput,
        googleName ? el('button', {
          type: 'button', class: 'btn btn-tonal btn-sm', style: { alignSelf: 'flex-start', marginTop: '4px' },
          onClick: () => { nameInput.value = googleName; }
        }, `Gunakan Nama Google: ${googleName}`) : null
      ),
      el('div', { class: 'field' }, el('label', {}, 'Peran Pengguna'), roleSel),
      el('div', { class: 'field' }, el('label', {}, 'Nomor WhatsApp / HP'), phoneInput),
      nisWrap,
      submitBtn,
      el('button', { class: 'btn btn-outline btn-block', style: { marginTop: '8px' }, onClick: logoutUser }, 'Ganti Akun Google')
    )
  );
}

export function renderPendingScreen(state) {
  return el('div', { class: 'auth-screen' },
    el('img', { src: '../assets/icons/apple-touch-icon.png', alt: 'Logo MY RIMUT', class: 'boot-logo' }),
    el('h1', { class: 'brand-title', style: { fontSize: '26px' } }, 'Menunggu Konfirmasi'),
    el('div', { class: 'auth-card', style: { textAlign: 'center' } },
      el('p', { style: { fontWeight: '700', marginBottom: '6px' } }, `${state.profile?.fullName || ''}`),
      el('span', { class: 'pill gold', style: { marginBottom: '10px' } }, roleLabel(state.profile?.roleCode)),
      el('p', { class: 'text-muted', style: { marginBottom: '14px' } }, 'Akun peran pengurus/pengajar Anda sedang menunggu persetujuan Admin Terpadu atau Super Admin. Layar akan terbuka otomatis setelah disetujui.'),
      el('button', { class: 'btn btn-outline btn-block', onClick: logoutUser }, 'Keluar Akun')
    )
  );
}

export function renderDashboard(state, ctx) {
  const p = state.profile;
  const staff = isStaffAdminRole(p?.roleCode);
  const anns = (state.data[COLS.PENGUMUMAN] || []).filter((r) => matchesAudience(r.targetAudience, p));
  const kegs = (state.data[COLS.KEGIATAN] || []).filter((r) => matchesAudience(r.targetAudience, p));
  const quotes = state.data[COLS.QUOTES] || [];
  const bills = state.data[COLS.BILLS] || [];
  const kirimanPending = (state.data[COLS.KIRIMAN] || []).filter((r) => r.status === 'Menunggu').length;
  const pendingUsers = state.users.filter((u) => u.status === 'PENDING').length;

  const shortcuts = [
    ['📢', 'Info', 'pengumuman'],
    ['🕌', 'Sholat', 'prayer'],
    ['📰', 'Artikel', 'artikel'],
    ['✨', 'Quotes', 'quotes'],
    ['🗓️', 'Agenda', 'kegiatan'],
    ['🎓', 'Santri', 'santri'],
    ['🧾', 'Tagihan', 'bills'],
    ['⚙️', 'Pengaturan', 'settings']
  ];

  const statsRow = staff
    ? el('div', { class: 'grid-2' },
        el('div', { class: 'stat-tile' }, el('span', { class: 'stat-value' }, String(state.data[COLS.SANTRI]?.length || 0)), el('span', { class: 'stat-label' }, 'Total Santri')),
        el('div', { class: 'stat-tile' }, el('span', { class: 'stat-value' }, String(pendingUsers)), el('span', { class: 'stat-label' }, 'Akun Pending')),
        el('div', { class: 'stat-tile' }, el('span', { class: 'stat-value' }, String(kirimanPending)), el('span', { class: 'stat-label' }, 'Kiriman Pending')),
        el('div', { class: 'stat-tile' }, el('span', { class: 'stat-value' }, String(anns.length)), el('span', { class: 'stat-label' }, 'Pengumuman'))
      )
    : el('div', { class: 'grid-2' },
        el('div', { class: 'stat-tile' }, el('span', { class: 'stat-value' }, String(anns.length)), el('span', { class: 'stat-label' }, 'Pengumuman')),
        el('div', { class: 'stat-tile' }, el('span', { class: 'stat-value' }, String(bills.length)), el('span', { class: 'stat-label' }, 'Tagihan Terkait'))
      );

  const latestQuote = quotes[0];
  return [
    el('div', { class: 'hero-card' },
      el('div', { class: 'hero-eyebrow' }, `Assalamu'alaikum • ${roleLabel(p?.roleCode)}`),
      el('div', { class: 'hero-title' }, p?.fullName || state.user?.displayName || 'Pengguna MY RIMUT'),
      el('div', { class: 'hero-sub' }, 'Sinkron real-time dengan server Firebase Riyadlul Muttaqien (iPhone & Android).'),
      state.release?.isSharedToUsers ? el('div', { class: 'notice warn', style: { marginTop: '4px' } }, `Update Android v${state.release.latestVersionName} sedang dibagikan ke semua akun.`) : null
    ),
    statsRow,
    el('div', { class: 'section-row' }, el('div', { class: 'section-title' }, 'Akses Cepat')),
    el('div', { class: 'grid-4' },
      shortcuts.map(([ico, lbl, rt]) => el('button', { class: 'quick-btn', onClick: () => ctx.navigate(rt) },
        el('span', { class: 'quick-icon' }, ico), el('span', {}, lbl)
      ))
    ),
    latestQuote ? buildQuoteCard(latestQuote, null, null) : null,
    el('div', { class: 'section-row' },
      el('div', { class: 'section-title' }, 'Pengumuman Terbaru'),
      el('button', { class: 'btn btn-sm btn-tonal', onClick: () => ctx.navigate('pengumuman') }, 'Semua')
    ),
    ...(anns.length
      ? anns.slice(0, 3).map((rec) => {
          const d = recPayload(rec);
          return el('div', { class: 'card' },
            el('div', { class: 'card-header' },
              el('div', { class: 'card-title' }, d.judul || rec.title),
              el('span', { class: 'pill' }, d.targetPenerima || rec.targetAudience || 'Semua')
            ),
            el('div', { class: 'card-body' }, (d.isi || '').slice(0, 140)),
            el('div', { class: 'card-meta' }, `${d.tanggal || rec.dateIso} • ${d.pembuat || rec.updatedBy || 'Admin'}`)
          );
        })
      : [el('div', { class: 'empty-box' }, 'Belum ada pengumuman terbaru.')]),
    kegs.length ? el('div', { class: 'section-row' }, el('div', { class: 'section-title' }, 'Agenda Terdekat')) : null,
    ...kegs.slice(0, 2).map((rec) => {
      const d = recPayload(rec);
      return el('div', { class: 'card' },
        el('div', { class: 'card-title' }, d.namaKegiatan || rec.title),
        el('div', { class: 'card-meta' }, `${d.tanggal || rec.dateIso} • ${d.waktu || ''} • ${d.lokasi || ''}`)
      );
    })
  ];
}

export function renderPengumuman(state, ctx) {
  const canEdit = isStaffAdminRole(state.profile?.roleCode);
  const items = (state.data[COLS.PENGUMUMAN] || []).filter((r) => matchesAudience(r.targetAudience, state.profile));
  const openForm = (existing) => {
    const d = existing ? recPayload(existing) : {};
    const judul = el('input', { class: 'input', value: d.judul || '', placeholder: 'Judul pengumuman' });
    const isi = el('textarea', { class: 'textarea', placeholder: 'Tulis isi pengumuman...' }, d.isi || '');
    const target = el('select', { class: 'select' },
      ['Semua Pengguna', 'Wali Santri', 'Ustaz', 'Alumni', "Jama'ah"].map((t) => el('option', { value: t, selected: (d.targetPenerima || 'Semua Pengguna') === t }, t))
    );
    const tgl = el('input', { class: 'input', type: 'date', value: d.tanggal || todayIso() });
    ctx.openSheet(existing ? 'Edit Pengumuman' : 'Buat Pengumuman', [
      el('div', { class: 'field' }, el('label', {}, 'Judul'), judul),
      el('div', { class: 'field' }, el('label', {}, 'Target Penerima'), target),
      el('div', { class: 'field' }, el('label', {}, 'Tanggal'), tgl),
      el('div', { class: 'field' }, el('label', {}, 'Isi Pengumuman'), isi),
      el('button', {
        class: 'btn btn-primary btn-block',
        onClick: async () => {
          if (!judul.value.trim() || !isi.value.trim()) return toast('Judul dan isi wajib diisi.', true);
          const key = existing?.docKey || sanitizeId(`ann_${tgl.value}_${judul.value.slice(0, 40)}`);
          try {
            await upsertOp(COLS.PENGUMUMAN, key, { title: judul.value.trim(), status: 'Diterbitkan', category: target.value, targetAudience: target.value, dateIso: tgl.value }, {
              judul: judul.value.trim(), isi: isi.value.trim(), tanggal: tgl.value, pembuat: state.profile.fullName, targetPenerima: target.value, status: 'Diterbitkan'
            });
            ctx.closeSheet();
            toast('Pengumuman diterbitkan & tersinkron ke semua akun.');
          } catch (e) { toast(e.message, true); }
        }
      }, 'Terbitkan Pengumuman')
    ]);
  };
  return [
    canEdit ? el('button', { class: 'btn btn-primary btn-block', onClick: () => openForm(null) }, '+ Buat Pengumuman Baru') : null,
    ...(items.length ? items.map((rec) => {
      const d = recPayload(rec);
      return el('div', { class: 'card' },
        el('div', { class: 'card-header' },
          el('div', { class: 'card-title' }, d.judul || rec.title),
          el('span', { class: 'pill' }, d.targetPenerima || rec.targetAudience || 'Semua')
        ),
        el('div', { class: 'card-body' }, d.isi || ''),
        el('div', { class: 'card-meta' }, `${d.tanggal || rec.dateIso} • Oleh ${d.pembuat || rec.updatedBy || 'Admin'}`),
        canEdit ? el('div', { class: 'btn-row' },
          el('button', { class: 'btn btn-sm btn-tonal', onClick: () => openForm(rec) }, 'Edit'),
          el('button', { class: 'btn btn-sm btn-danger', onClick: async () => {
            if (!confirm('Hapus pengumuman ini?')) return;
            try { await deleteOp(COLS.PENGUMUMAN, rec.docKey || rec._id); toast('Pengumuman dihapus.'); } catch (e) { toast(e.message, true); }
          } }, 'Hapus')
        ) : null
      );
    }) : [el('div', { class: 'empty-box' }, 'Belum ada pengumuman yang sesuai peran Anda.')])
  ];
}

export function renderKegiatan(state, ctx) {
  const canEdit = isStaffAdminRole(state.profile?.roleCode);
  const items = (state.data[COLS.KEGIATAN] || []).filter((r) => matchesAudience(r.targetAudience, state.profile));
  const openForm = (existing) => {
    const d = existing ? recPayload(existing) : {};
    const nama = el('input', { class: 'input', value: d.namaKegiatan || '', placeholder: 'Nama agenda / jadwal' });
    const tgl = el('input', { class: 'input', type: 'date', value: d.tanggal || todayIso() });
    const waktu = el('input', { class: 'input', value: d.waktu || '08:00 WIB', placeholder: '08:00 WIB' });
    const lokasi = el('input', { class: 'input', value: d.lokasi || 'Komplek Pesantren' });
    const peserta = el('select', { class: 'select' },
      ['Semua Pengguna', 'Santri', 'Wali Santri', 'Ustaz', 'Alumni', "Jama'ah"].map((t) => el('option', { value: t, selected: (d.peserta || 'Semua Pengguna') === t }, t))
    );
    const desk = el('textarea', { class: 'textarea', placeholder: 'Keterangan kegiatan' }, d.deskripsi || '');
    ctx.openSheet(existing ? 'Edit Agenda' : 'Tambah Agenda / Jadwal', [
      el('div', { class: 'field' }, el('label', {}, 'Nama Kegiatan'), nama),
      el('div', { class: 'grid-2' },
        el('div', { class: 'field' }, el('label', {}, 'Tanggal'), tgl),
        el('div', { class: 'field' }, el('label', {}, 'Waktu'), waktu)
      ),
      el('div', { class: 'field' }, el('label', {}, 'Lokasi'), lokasi),
      el('div', { class: 'field' }, el('label', {}, 'Peserta'), peserta),
      el('div', { class: 'field' }, el('label', {}, 'Deskripsi'), desk),
      el('button', {
        class: 'btn btn-primary btn-block',
        onClick: async () => {
          if (!nama.value.trim()) return toast('Nama kegiatan wajib diisi.', true);
          const key = existing?.docKey || sanitizeId(`keg_${tgl.value}_${nama.value.slice(0, 40)}`);
          try {
            await upsertOp(COLS.KEGIATAN, key, { title: nama.value.trim(), status: 'Terjadwal', category: peserta.value, targetAudience: peserta.value, dateIso: tgl.value }, {
              namaKegiatan: nama.value.trim(), tanggal: tgl.value, waktu: waktu.value.trim(), lokasi: lokasi.value.trim(), penanggungJawab: state.profile.fullName, deskripsi: desk.value.trim(), peserta: peserta.value, status: 'Terjadwal'
            });
            ctx.closeSheet();
            toast('Agenda berhasil disimpan & disinkronkan.');
          } catch (e) { toast(e.message, true); }
        }
      }, 'Simpan Agenda')
    ]);
  };
  return [
    canEdit ? el('button', { class: 'btn btn-primary btn-block', onClick: () => openForm(null) }, '+ Tambah Agenda / Jadwal') : null,
    ...(items.length ? items.map((rec) => {
      const d = recPayload(rec);
      return el('div', { class: 'card' },
        el('div', { class: 'card-header' },
          el('div', { class: 'card-title' }, d.namaKegiatan || rec.title),
          el('span', { class: 'pill gold' }, d.peserta || rec.targetAudience || 'Semua')
        ),
        el('div', { class: 'card-meta' }, `📅 ${d.tanggal || rec.dateIso} • 🕒 ${d.waktu || '-'} • 📍 ${d.lokasi || '-'}`),
        d.deskripsi ? el('div', { class: 'card-body' }, d.deskripsi) : null,
        canEdit ? el('div', { class: 'btn-row' },
          el('button', { class: 'btn btn-sm btn-tonal', onClick: () => openForm(rec) }, 'Edit'),
          el('button', { class: 'btn btn-sm btn-danger', onClick: async () => {
            if (!confirm('Hapus agenda ini?')) return;
            try { await deleteOp(COLS.KEGIATAN, rec.docKey || rec._id); toast('Agenda dihapus.'); } catch (e) { toast(e.message, true); }
          } }, 'Hapus')
        ) : null
      );
    }) : [el('div', { class: 'empty-box' }, 'Belum ada jadwal agenda.')])
  ];
}

export function renderArtikel(state, ctx) {
  const canEdit = canEditArticles(state.profile?.roleCode);
  const canDelete = isStaffAdminRole(state.profile?.roleCode);
  const items = state.data[COLS.ARTICLES] || [];
  const openForm = (existing) => {
    const d = existing ? recPayload(existing) : {};
    const judul = el('input', { class: 'input', value: d.judul || '', placeholder: 'Judul artikel mini' });
    const kat = el('select', { class: 'select' },
      ['Akhlak', 'Fiqih', 'Tauhid', 'Tafsir', 'Sejarah', 'Nasihat'].map((k) => el('option', { value: k, selected: (d.kategori || 'Akhlak') === k }, k))
    );
    const ref = el('input', { class: 'input', value: d.referensi || '', placeholder: 'Sumber / kitab referensi' });
    const isi = el('textarea', { class: 'textarea', style: { minHeight: '140px' }, placeholder: 'Tulis artikel mini Islami...' }, d.isi || '');
    ctx.openSheet(existing ? 'Edit Artikel Mini' : 'Tulis Artikel Mini', [
      el('div', { class: 'field' }, el('label', {}, 'Judul'), judul),
      el('div', { class: 'field' }, el('label', {}, 'Kategori'), kat),
      el('div', { class: 'field' }, el('label', {}, 'Referensi'), ref),
      el('div', { class: 'field' }, el('label', {}, 'Isi Artikel'), isi),
      el('button', {
        class: 'btn btn-primary btn-block',
        onClick: async () => {
          if (!judul.value.trim() || !isi.value.trim()) return toast('Judul dan isi wajib diisi.', true);
          const tgl = d.tanggalPublikasi || todayIso();
          const key = existing?.docKey || sanitizeId(`art_${tgl}_${judul.value.slice(0, 40)}`);
          const est = Math.max(2, Math.round(isi.value.trim().split(/\s+/).length / 180));
          try {
            await upsertOp(COLS.ARTICLES, key, { title: judul.value.trim(), status: 'Diterbitkan', category: kat.value, dateIso: tgl }, {
              judul: judul.value.trim(), kategori: kat.value, isi: isi.value.trim(), penulis: state.profile.fullName, referensi: ref.value.trim(), tanggalPublikasi: tgl, estimasiMenit: est, isWeekly: false, status: 'Diterbitkan'
            });
            ctx.closeSheet();
            toast('Artikel mini diterbitkan ke semua akun.');
          } catch (e) { toast(e.message, true); }
        }
      }, 'Terbitkan Artikel')
    ]);
  };

  return [
    canEdit ? el('button', { class: 'btn btn-primary btn-block', onClick: () => openForm(null) }, '+ Tulis Artikel Mini') : null,
    ...(items.length ? items.map((rec) => {
      const d = recPayload(rec);
      return el('div', { class: 'card' },
        el('div', { class: 'card-header' },
          el('div', { class: 'card-title' }, d.judul || rec.title),
          el('span', { class: 'pill' }, d.kategori || rec.category || 'Artikel')
        ),
        el('div', { class: 'card-meta' }, `${d.penulis || rec.updatedBy} • ${d.tanggalPublikasi || rec.dateIso} • ${d.estimasiMenit || 2} mnt baca`),
        el('div', { class: 'card-body' }, d.isi || ''),
        d.referensi ? el('div', { class: 'card-meta', style: { fontStyle: 'italic' } }, `Sumber: ${d.referensi}`) : null,
        (canEdit || canDelete) ? el('div', { class: 'btn-row' },
          canEdit ? el('button', { class: 'btn btn-sm btn-tonal', onClick: () => openForm(rec) }, 'Edit') : null,
          canDelete ? el('button', { class: 'btn btn-sm btn-danger', onClick: async () => {
            if (!confirm('Hapus artikel ini?')) return;
            try { await deleteOp(COLS.ARTICLES, rec.docKey || rec._id); toast('Artikel dihapus.'); } catch (e) { toast(e.message, true); }
          } }, 'Hapus') : null
        ) : null
      );
    }) : [el('div', { class: 'empty-box' }, 'Belum ada artikel mini Islami.')])
  ];
}

function buildQuoteCard(rec, onEdit, onDelete) {
  const d = recPayload(rec);
  const tpl = quoteTemplateFor(d.templateId);
  const imgSrc = (d.imageUri && (d.imageUri.startsWith('data:image/') || isSafeUrl(d.imageUri))) ? d.imageUri : '';
  return el('div', { class: 'quote-poster', style: { background: tpl.bg, color: tpl.fg } },
    imgSrc ? el('img', { src: imgSrc, alt: '', class: 'quote-poster-img' }) : null,
    el('div', { class: 'quote-poster-title', style: { color: tpl.accent } }, d.judul || rec.title || 'Hikmah Harian'),
    el('div', { class: 'quote-poster-text' }, `“${d.kutipan || ''}”`),
    el('div', { class: 'quote-poster-source', style: { color: tpl.accent } }, `— ${d.sumber || 'Ulama Salaf'}${d.referensi ? ` (${d.referensi})` : ''}`),
    el('div', { class: 'btn-row', style: { marginTop: '6px' } },
      el('button', { class: 'btn btn-sm', style: { background: 'rgba(255,255,255,0.2)', color: tpl.fg }, onClick: () => {
        navigator.clipboard?.writeText(`“${d.kutipan || ''}” — ${d.sumber || ''}\n(MY RIMUT)`).then(() => toast('Kutipan disalin.'));
      } }, 'Salin'),
      onEdit ? el('button', { class: 'btn btn-sm', style: { background: 'rgba(255,255,255,0.22)', color: tpl.fg }, onClick: () => onEdit(rec) }, 'Edit') : null,
      onDelete ? el('button', { class: 'btn btn-sm', style: { background: 'rgba(180,35,24,0.85)', color: '#fff' }, onClick: () => onDelete(rec) }, 'Hapus') : null
    )
  );
}

export function renderQuotes(state, ctx) {
  const canEdit = isStaffAdminRole(state.profile?.roleCode);
  const items = state.data[COLS.QUOTES] || [];

  const openForm = (existing) => {
    const d = existing ? recPayload(existing) : {};
    let selectedTpl = d.templateId || 'EMERALD';
    let imageUri = d.imageUri || '';
    const judul = el('input', { class: 'input', value: d.judul || '', placeholder: 'Judul singkat hikmah' });
    const kutipan = el('textarea', { class: 'textarea', placeholder: 'Tulis kutipan...' }, d.kutipan || '');
    const sumber = el('input', { class: 'input', value: d.sumber || '', placeholder: 'Contoh: Imam Al-Ghazali' });
    const ref = el('input', { class: 'input', value: d.referensi || '', placeholder: 'Kitab / Surah (opsional)' });
    const urlInput = el('input', { class: 'input', value: isSafeUrl(imageUri) ? imageUri : '', placeholder: 'https://... (opsional)' });
    const previewWrap = el('div');

    const updatePreview = () => {
      const tpl = quoteTemplateFor(selectedTpl);
      previewWrap.replaceChildren(el('div', { class: 'quote-poster', style: { background: tpl.bg, color: tpl.fg, minHeight: '140px' } },
        imageUri ? el('img', { src: imageUri, alt: '', class: 'quote-poster-img' }) : null,
        el('div', { class: 'quote-poster-title', style: { color: tpl.accent } }, judul.value || 'Judul Hikmah'),
        el('div', { class: 'quote-poster-text', style: { fontSize: '16px' } }, `“${kutipan.value || 'Pratinjau kutipan akan tampil di sini.'}”`),
        el('div', { class: 'quote-poster-source', style: { color: tpl.accent } }, `— ${sumber.value || 'Sumber'}`)
      ));
    };

    const fileInput = el('input', { type: 'file', accept: 'image/*', class: 'input', style: { padding: '8px' }, onChange: async (e) => {
      const file = e.target.files?.[0];
      if (!file) return;
      try {
        imageUri = await compressImageToDataUri(file);
        urlInput.value = '';
        updatePreview();
        toast('Gambar siap disinkronkan bersama quote.');
      } catch (err) { toast(err.message, true); }
    } });
    [judul, kutipan, sumber].forEach((i) => i.addEventListener('input', updatePreview));
    urlInput.addEventListener('input', () => { if (isSafeUrl(urlInput.value)) { imageUri = urlInput.value.trim(); updatePreview(); } });

    const chipRow = el('div', { class: 'chip-row' });
    const drawChips = () => {
      chipRow.replaceChildren(...QUOTE_TEMPLATES.map((t) => el('button', {
        type: 'button', class: `chip ${selectedTpl === t.id ? 'active' : ''}`,
        onClick: () => { selectedTpl = t.id; drawChips(); updatePreview(); }
      }, t.label)));
    };
    drawChips();
    updatePreview();

    ctx.openSheet(existing ? 'Edit Quote Poster' : 'Buat Quote Poster', [
      previewWrap,
      el('div', { class: 'field' }, el('label', {}, 'Pilih Template Latar'), chipRow),
      el('div', { class: 'field' }, el('label', {}, 'Judul'), judul),
      el('div', { class: 'field' }, el('label', {}, 'Kutipan'), kutipan),
      el('div', { class: 'grid-2' },
        el('div', { class: 'field' }, el('label', {}, 'Sumber'), sumber),
        el('div', { class: 'field' }, el('label', {}, 'Referensi'), ref)
      ),
      el('div', { class: 'field' }, el('label', {}, 'Unggah Gambar Latar (Tersinkron Otomatis)'), fileInput),
      el('div', { class: 'field' }, el('label', {}, 'Atau URL Gambar HTTPS'), urlInput),
      el('button', {
        class: 'btn btn-primary btn-block',
        onClick: async () => {
          if (!judul.value.trim() || !kutipan.value.trim()) return toast('Judul dan kutipan wajib diisi.', true);
          const tgl = d.tanggal || todayIso();
          const newKey = sanitizeId(`qt_${tgl}_${judul.value.trim().slice(0, 36)}`);
          try {
            if (existing?.docKey && existing.docKey !== newKey) {
              await deleteOp(COLS.QUOTES, existing.docKey);
            }
            await upsertOp(COLS.QUOTES, newKey, { title: judul.value.trim(), status: 'Terbit', category: 'Quotes', dateIso: tgl }, {
              judul: judul.value.trim(), kutipan: kutipan.value.trim(), sumber: sumber.value.trim() || 'Ulama Salaf', referensi: ref.value.trim(), penjelasan: d.penjelasan || '', tanggal: tgl, imageUri, templateId: selectedTpl
            });
            ctx.closeSheet();
            toast('Quote diterbitkan & disinkronkan ke semua akun.');
          } catch (e) { toast(e.message, true); }
        }
      }, existing ? 'Simpan Perubahan' : 'Terbitkan Quote')
    ]);
  };

  return [
    canEdit ? el('button', { class: 'btn btn-primary btn-block', onClick: () => openForm(null) }, '+ Buat Quote Poster') : null,
    ...(items.length ? items.map((rec) => buildQuoteCard(
      rec,
      canEdit ? openForm : null,
      canEdit ? async (r) => {
        if (!confirm('Hapus quote ini?')) return;
        try { await deleteOp(COLS.QUOTES, r.docKey || r._id); toast('Quote dihapus.'); } catch (e) { toast(e.message, true); }
      } : null
    )) : [el('div', { class: 'empty-box' }, 'Belum ada Quote Islami.')])
  ];
}
