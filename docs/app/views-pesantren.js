import { el, todayIso, isStaffAdminRole, canEditEducation, sanitizeId } from './utils.js';
import {
  COLS, upsertOp, deleteOp, recPayload, resolveRecipientsForNis,
  saveSantriLookup, saveUstazDoc, saveAlumniDoc, saveJamaahDoc, toast
} from './store.js';

export function renderSantri(state, ctx) {
  const canEdit = isStaffAdminRole(state.profile?.roleCode);
  const items = state.data[COLS.SANTRI] || [];
  const openForm = (existing) => {
    const d = existing ? recPayload(existing) : {};
    const nis = el('input', { class: 'input', value: d.nis || '', placeholder: 'Nomor Induk Santri (unik)' });
    const nama = el('input', { class: 'input', value: d.namaLengkap || '', placeholder: 'Nama lengkap santri' });
    const kelas = el('input', { class: 'input', value: d.kelas || 'Wustha 1' });
    const kelompok = el('input', { class: 'input', value: d.kelompokKajian || '' });
    const waliHp = el('input', { class: 'input', type: 'tel', value: d.waliHp || '', placeholder: 'No HP Wali untuk sinkron otomatis' });
    const status = el('select', { class: 'select' },
      ['Aktif', 'Boyong', 'Cuti'].map((s) => el('option', { value: s, selected: (d.status || 'Aktif') === s }, s))
    );
    ctx.openSheet(existing ? 'Edit Data Santri' : 'Tambah Santri', [
      el('div', { class: 'field' }, el('label', {}, 'NIS'), nis),
      el('div', { class: 'field' }, el('label', {}, 'Nama Lengkap'), nama),
      el('div', { class: 'grid-2' },
        el('div', { class: 'field' }, el('label', {}, 'Kelas'), kelas),
        el('div', { class: 'field' }, el('label', {}, 'Status'), status)
      ),
      el('div', { class: 'field' }, el('label', {}, 'Kelompok Kajian'), kelompok),
      el('div', { class: 'field' }, el('label', {}, 'No. HP Wali (Sinkron Otomatis)'), waliHp),
      el('button', { class: 'btn btn-primary btn-block', onClick: async () => {
        if (!nis.value.trim() || !nama.value.trim()) return toast('NIS dan nama santri wajib diisi.', true);
        const key = existing?.docKey || sanitizeId(`snt_${nis.value.trim()}`);
        try {
          const obj = { nis: nis.value.trim(), namaLengkap: nama.value.trim(), kelas: kelas.value.trim(), kelompokKajian: kelompok.value.trim(), waliHp: waliHp.value.trim(), status: status.value };
          await upsertOp(COLS.SANTRI, key, { title: `${obj.namaLengkap} (${obj.nis})`, santriNis: obj.nis, status: obj.status, category: obj.kelas, targetAudience: 'Pengurus' }, obj);
          await saveSantriLookup(obj);
          ctx.closeSheet();
          toast('Data santri tersimpan & indeks Wali tersinkron.');
        } catch (e) { toast(e.message, true); }
      } }, 'Simpan Santri')
    ]);
  };
  return [
    canEdit ? el('button', { class: 'btn btn-primary btn-block', onClick: () => openForm(null) }, '+ Tambah Santri') : null,
    ...(items.length ? items.map((rec) => {
      const d = recPayload(rec);
      return el('div', { class: 'card' },
        el('div', { class: 'card-header' },
          el('div', { class: 'card-title' }, d.namaLengkap || rec.title),
          el('span', { class: 'pill ok' }, d.status || rec.status || 'Aktif')
        ),
        el('div', { class: 'card-meta' }, `NIS: ${d.nis || rec.santriNis} • Kelas: ${d.kelas || '-'} • HP Wali: ${d.waliHp || '-'}`),
        canEdit ? el('div', { class: 'btn-row' },
          el('button', { class: 'btn btn-sm btn-tonal', onClick: () => openForm(rec) }, 'Edit'),
          el('button', { class: 'btn btn-sm btn-danger', onClick: async () => {
            if (!confirm('Hapus data santri ini?')) return;
            try { await deleteOp(COLS.SANTRI, rec.docKey || rec._id); toast('Santri dihapus.'); } catch (e) { toast(e.message, true); }
          } }, 'Hapus')
        ) : null
      );
    }) : [el('div', { class: 'empty-box' }, 'Belum ada data santri yang dapat ditampilkan untuk peran ini.')])
  ];
}

export function renderPenilaian(state, ctx) {
  const canEdit = canEditEducation(state.profile?.roleCode);
  const items = state.data[COLS.PENILAIAN] || [];
  const openForm = (existing) => {
    const d = existing ? recPayload(existing) : {};
    const nis = el('input', { class: 'input', value: d.nis || '', placeholder: 'NIS santri' });
    const nama = el('input', { class: 'input', value: d.santriNama || '', placeholder: 'Nama santri' });
    const periode = el('input', { class: 'input', value: d.periode || 'Semester Ganjil 2026' });
    const adab = el('input', { class: 'input', type: 'number', value: String(d.nilaiAdab ?? 85) });
    const ibadah = el('input', { class: 'input', type: 'number', value: String(d.nilaiIbadah ?? 85) });
    const akad = el('input', { class: 'input', type: 'number', value: String(d.nilaiAkademik ?? 85) });
    const haf = el('input', { class: 'input', type: 'number', value: String(d.nilaiHafalan ?? 85) });
    const cat = el('textarea', { class: 'textarea', placeholder: 'Catatan ustaz untuk wali santri' }, d.catatanUstaz || '');
    ctx.openSheet('Input Penilaian Santri', [
      el('div', { class: 'grid-2' },
        el('div', { class: 'field' }, el('label', {}, 'NIS'), nis),
        el('div', { class: 'field' }, el('label', {}, 'Nama Santri'), nama)
      ),
      el('div', { class: 'field' }, el('label', {}, 'Periode'), periode),
      el('div', { class: 'grid-2' },
        el('div', { class: 'field' }, el('label', {}, 'Adab'), adab),
        el('div', { class: 'field' }, el('label', {}, 'Ibadah'), ibadah),
        el('div', { class: 'field' }, el('label', {}, 'Akademik'), akad),
        el('div', { class: 'field' }, el('label', {}, 'Hafalan'), haf)
      ),
      el('div', { class: 'field' }, el('label', {}, 'Catatan Ustaz'), cat),
      el('button', { class: 'btn btn-primary btn-block', onClick: async () => {
        if (!nis.value.trim() || !nama.value.trim()) return toast('NIS dan nama wajib diisi.', true);
        const avg = Math.round((Number(adab.value) + Number(ibadah.value) + Number(akad.value) + Number(haf.value)) / 4);
        const pred = avg >= 90 ? 'Mumtaz' : avg >= 80 ? 'Jayyid Jiddan' : avg >= 70 ? 'Jayyid' : 'Perlu Bimbingan';
        const key = existing?.docKey || sanitizeId(`nil_${periode.value.trim()}_${nis.value.trim()}`);
        try {
          const recips = await resolveRecipientsForNis(nis.value.trim());
          await upsertOp(COLS.PENILAIAN, key, {
            title: `Penilaian ${nama.value.trim()} (${periode.value.trim()})`,
            santriNis: nis.value.trim(), status: pred, category: periode.value.trim(), nominal: avg,
            ownerUid: recips[0] || state.user.uid, recipientUids: recips, targetAudience: 'Wali Santri'
          }, {
            santriNama: nama.value.trim(), nis: nis.value.trim(), periode: periode.value.trim(), tanggal: todayIso(),
            ustazNama: state.profile.fullName, nilaiAdab: Number(adab.value), nilaiIbadah: Number(ibadah.value),
            nilaiAkademik: Number(akad.value), nilaiHafalan: Number(haf.value), nilaiKebersihan: avg,
            rataRata: avg, predikat: pred, catatanUstaz: cat.value.trim()
          });
          ctx.closeSheet();
          toast('Penilaian disimpan & langsung terhubung ke akun Wali Santri.');
        } catch (e) { toast(e.message, true); }
      } }, 'Simpan Penilaian')
    ]);
  };
  return [
    canEdit ? el('button', { class: 'btn btn-primary btn-block', onClick: () => openForm(null) }, '+ Input Penilaian') : null,
    ...(items.length ? items.map((rec) => {
      const d = recPayload(rec);
      return el('div', { class: 'card' },
        el('div', { class: 'card-header' },
          el('div', { class: 'card-title' }, `${d.santriNama || rec.title} (${d.periode || rec.category})`),
          el('span', { class: 'pill ok' }, `${d.rataRata ?? rec.nominal} • ${d.predikat || rec.status}`)
        ),
        el('div', { class: 'card-meta' }, `Adab ${d.nilaiAdab || 0} • Ibadah ${d.nilaiIbadah || 0} • Akademik ${d.nilaiAkademik || 0} • Hafalan ${d.nilaiHafalan || 0}`),
        d.catatanUstaz ? el('div', { class: 'card-body' }, d.catatanUstaz) : null
      );
    }) : [el('div', { class: 'empty-box' }, 'Belum ada data penilaian santri.')])
  ];
}

export function renderHafalan(state, ctx) {
  const canEdit = canEditEducation(state.profile?.roleCode);
  const items = state.data[COLS.HAFALAN] || [];
  const openForm = () => {
    const nis = el('input', { class: 'input', placeholder: 'NIS santri' });
    const nama = el('input', { class: 'input', placeholder: 'Nama santri' });
    const kitab = el('input', { class: 'input', placeholder: 'Nama kitab' });
    const bab = el('input', { class: 'input', placeholder: 'Bab / Bait / Halaman' });
    const nilai = el('input', { class: 'input', type: 'number', value: '85' });
    const status = el('select', { class: 'select' }, ['Lulus', 'Mengulang', 'Dalam Proses'].map((s) => el('option', { value: s }, s)));
    ctx.openSheet('Catat Setoran Hafalan', [
      el('div', { class: 'grid-2' },
        el('div', { class: 'field' }, el('label', {}, 'NIS'), nis),
        el('div', { class: 'field' }, el('label', {}, 'Nama Santri'), nama)
      ),
      el('div', { class: 'field' }, el('label', {}, 'Kitab'), kitab),
      el('div', { class: 'field' }, el('label', {}, 'Bab / Bagian'), bab),
      el('div', { class: 'grid-2' },
        el('div', { class: 'field' }, el('label', {}, 'Nilai'), nilai),
        el('div', { class: 'field' }, el('label', {}, 'Status'), status)
      ),
      el('button', { class: 'btn btn-primary btn-block', onClick: async () => {
        if (!nis.value.trim() || !kitab.value.trim()) return toast('NIS dan kitab wajib diisi.', true);
        const recips = await resolveRecipientsForNis(nis.value.trim());
        const tgl = todayIso();
        const key = sanitizeId(`haf_${tgl}_${nis.value.trim()}_${kitab.value.trim().slice(0, 18)}`);
        try {
          await upsertOp(COLS.HAFALAN, key, {
            title: `${kitab.value.trim()} - ${nama.value.trim()}`, santriNis: nis.value.trim(),
            status: status.value, category: 'Hafalan', nominal: Number(nilai.value) || 0, dateIso: tgl,
            ownerUid: recips[0] || state.user.uid, recipientUids: recips, targetAudience: 'Wali Santri'
          }, {
            santriNama: nama.value.trim(), nis: nis.value.trim(), kitabNama: kitab.value.trim(), babBagian: bab.value.trim(),
            tanggalSetoran: tgl, ustazPemeriksa: state.profile.fullName, nilai: Number(nilai.value) || 0, status: status.value, predikat: status.value
          });
          ctx.closeSheet();
          toast('Setoran hafalan disimpan.');
        } catch (e) { toast(e.message, true); }
      } }, 'Simpan Hafalan')
    ]);
  };
  return [
    canEdit ? el('button', { class: 'btn btn-primary btn-block', onClick: openForm }, '+ Catat Hafalan') : null,
    ...(items.length ? items.map((rec) => {
      const d = recPayload(rec);
      return el('div', { class: 'card' },
        el('div', { class: 'card-header' },
          el('div', { class: 'card-title' }, `${d.kitabNama || rec.title} (${d.babBagian || '-'})`),
          el('span', { class: 'pill ok' }, `${d.nilai ?? rec.nominal} • ${d.status || rec.status}`)
        ),
        el('div', { class: 'card-meta' }, `${d.santriNama || ''} • ${d.tanggalSetoran || rec.dateIso} • ${d.ustazPemeriksa || ''}`)
      );
    }) : [el('div', { class: 'empty-box' }, 'Belum ada catatan hafalan.')])
  ];
}

export function renderPerizinan(state, ctx) {
  const staff = isStaffAdminRole(state.profile?.roleCode);
  const items = state.data[COLS.PERIZINAN] || [];
  const openForm = () => {
    const nama = el('input', { class: 'input', placeholder: 'Nama santri' });
    const nis = el('input', { class: 'input', value: state.profile?.linkedSantriNis?.split(',')[0]?.trim() || '', placeholder: 'NIS santri' });
    const alasan = el('textarea', { class: 'textarea', placeholder: 'Alasan izin pulang / sakit / keperluan' });
    const tgl = el('input', { class: 'input', type: 'date', value: todayIso() });
    ctx.openSheet('Ajukan Perizinan Santri', [
      el('div', { class: 'field' }, el('label', {}, 'Nama Santri'), nama),
      el('div', { class: 'field' }, el('label', {}, 'NIS'), nis),
      el('div', { class: 'field' }, el('label', {}, 'Tanggal'), tgl),
      el('div', { class: 'field' }, el('label', {}, 'Alasan'), alasan),
      el('button', { class: 'btn btn-primary btn-block', onClick: async () => {
        if (!nama.value.trim() || !alasan.value.trim()) return toast('Nama dan alasan wajib diisi.', true);
        const key = sanitizeId(`iz_${tgl.value}_${nama.value.trim().slice(0, 24)}_${Date.now().toString().slice(-4)}`);
        try {
          await upsertOp(COLS.PERIZINAN, key, {
            title: `Izin ${nama.value.trim()}`, santriNis: nis.value.trim(), status: 'Menunggu', category: 'Perizinan', dateIso: tgl.value, ownerUid: state.user.uid
          }, { santriNama: nama.value.trim(), nis: nis.value.trim(), tanggal: tgl.value, alasan: alasan.value.trim(), status: 'Menunggu' });
          ctx.closeSheet();
          toast('Permohonan izin dikirim.');
        } catch (e) { toast(e.message, true); }
      } }, 'Kirim Permohonan')
    ]);
  };
  return [
    el('button', { class: 'btn btn-primary btn-block', onClick: openForm }, '+ Ajukan Perizinan'),
    ...(items.length ? items.map((rec) => {
      const d = recPayload(rec);
      const st = d.status || rec.status;
      return el('div', { class: 'card' },
        el('div', { class: 'card-header' },
          el('div', { class: 'card-title' }, rec.title || d.santriNama),
          el('span', { class: `pill ${st === 'Disetujui' ? 'ok' : st === 'Ditolak' ? 'danger' : 'warn'}` }, st)
        ),
        el('div', { class: 'card-body' }, d.alasan || ''),
        el('div', { class: 'card-meta' }, `${d.tanggal || rec.dateIso} • NIS ${d.nis || rec.santriNis || '-'}`),
        (staff && st === 'Menunggu') ? el('div', { class: 'btn-row' },
          el('button', { class: 'btn btn-sm btn-primary', onClick: async () => {
            await upsertOp(COLS.PERIZINAN, rec.docKey || rec._id, { ...rec, status: 'Disetujui' }, { ...d, status: 'Disetujui' });
            toast('Izin disetujui.');
          } }, 'Setujui'),
          el('button', { class: 'btn btn-sm btn-danger', onClick: async () => {
            await upsertOp(COLS.PERIZINAN, rec.docKey || rec._id, { ...rec, status: 'Ditolak' }, { ...d, status: 'Ditolak' });
            toast('Izin ditolak.');
          } }, 'Tolak')
        ) : null
      );
    }) : [el('div', { class: 'empty-box' }, 'Belum ada data perizinan.')])
  ];
}

export function renderKitab(state, ctx) {
  const canEdit = canEditEducation(state.profile?.roleCode);
  const items = state.data[COLS.KITAB] || [];
  const openForm = () => {
    const nama = el('input', { class: 'input', placeholder: 'Nama kitab kuning' });
    const bidang = el('input', { class: 'input', value: 'Fiqih' });
    const pengarang = el('input', { class: 'input', placeholder: 'Pengarang' });
    const jadwal = el('input', { class: 'input', placeholder: 'Contoh: Senin Ba\'da Maghrib' });
    ctx.openSheet('Tambah Kajian Kitab', [
      el('div', { class: 'field' }, el('label', {}, 'Nama Kitab'), nama),
      el('div', { class: 'field' }, el('label', {}, 'Pengarang'), pengarang),
      el('div', { class: 'field' }, el('label', {}, 'Bidang'), bidang),
      el('div', { class: 'field' }, el('label', {}, 'Jadwal'), jadwal),
      el('button', { class: 'btn btn-primary btn-block', onClick: async () => {
        if (!nama.value.trim()) return toast('Nama kitab wajib diisi.', true);
        const key = sanitizeId(`ktb_${nama.value.trim().slice(0, 36)}_${bidang.value.trim().slice(0, 16)}`);
        try {
          await upsertOp(COLS.KITAB, key, { title: nama.value.trim(), status: 'Aktif', category: bidang.value.trim() }, {
            namaKitab: nama.value.trim(), pengarang: pengarang.value.trim(), bidang: bidang.value.trim(), tingkatan: 'Wustha', ustazPengampu: state.profile.fullName, jadwal: jadwal.value.trim(), isActive: true
          });
          ctx.closeSheet();
          toast('Kitab ditambahkan.');
        } catch (e) { toast(e.message, true); }
      } }, 'Simpan Kitab')
    ]);
  };
  return [
    canEdit ? el('button', { class: 'btn btn-primary btn-block', onClick: openForm }, '+ Tambah Kitab Kuning') : null,
    ...(items.length ? items.map((rec) => {
      const d = recPayload(rec);
      return el('div', { class: 'card' },
        el('div', { class: 'card-header' },
          el('div', { class: 'card-title' }, d.namaKitab || rec.title),
          el('span', { class: 'pill' }, d.bidang || rec.category)
        ),
        el('div', { class: 'card-meta' }, `${d.pengarang || '-'} • ${d.ustazPengampu || ''} • ${d.jadwal || ''}`)
      );
    }) : [el('div', { class: 'empty-box' }, 'Belum ada daftar kitab kuning.')])
  ];
}

export function renderKomunitas(state, ctx, kind) {
  const staff = isStaffAdminRole(state.profile?.roleCode);
  const items = kind === 'ustaz' ? state.ustaz : kind === 'alumni' ? state.alumni : state.jamaah;
  const label = kind === 'ustaz' ? 'Ustaz' : kind === 'alumni' ? 'Alumni' : "Jama'ah";

  const openForm = () => {
    const nama = el('input', { class: 'input', placeholder: `Nama lengkap ${label}` });
    const kode = el('input', { class: 'input', placeholder: kind === 'ustaz' ? 'Kode Ustaz' : kind === 'alumni' ? 'NIS / Tahun' : 'Kode Jamaah' });
    const extra = el('input', { class: 'input', placeholder: kind === 'ustaz' ? 'Kelompok kajian' : kind === 'alumni' ? 'Angkatan / Kota' : 'Kelompok majelis' });
    ctx.openSheet(`Tambah ${label}`, [
      el('div', { class: 'field' }, el('label', {}, 'Nama Lengkap'), nama),
      el('div', { class: 'field' }, el('label', {}, 'Kode / ID'), kode),
      el('div', { class: 'field' }, el('label', {}, 'Kelompok / Angkatan'), extra),
      el('button', { class: 'btn btn-primary btn-block', onClick: async () => {
        if (!nama.value.trim()) return toast('Nama wajib diisi.', true);
        try {
          if (kind === 'ustaz') await saveUstazDoc({ kodeUstaz: kode.value.trim() || nama.value.trim(), namaLengkap: nama.value.trim(), kelompokKajian: extra.value.trim() || 'Umum' });
          else if (kind === 'alumni') await saveAlumniDoc({ nis: kode.value.trim(), namaLengkap: nama.value.trim(), angkatan: extra.value.trim() || '2024', tahunLulus: '2024' });
          else await saveJamaahDoc({ kodeJamaah: kode.value.trim(), namaLengkap: nama.value.trim(), kelompokMajelis: extra.value.trim() || 'Majelis Umum' });
          ctx.closeSheet();
          toast(`Data ${label} disimpan.`);
        } catch (e) { toast(e.message, true); }
      } }, `Simpan ${label}`)
    ]);
  };

  return [
    staff ? el('button', { class: 'btn btn-primary btn-block', onClick: openForm }, `+ Tambah ${label}`) : null,
    ...(items.length ? items.map((d) => el('div', { class: 'card' },
      el('div', { class: 'card-title' }, d.namaLengkap || d._id),
      el('div', { class: 'card-meta' }, kind === 'ustaz'
        ? `${d.kodeUstaz || ''} • ${d.kelompokKajian || ''}`
        : kind === 'alumni'
          ? `Angkatan ${d.angkatan || '-'} • ${d.kotaDomisili || '-'}`
          : `${d.kelompokMajelis || 'Majelis Umum'} • ${d.kotaDomisili || '-'}`)
    )) : [el('div', { class: 'empty-box' }, `Belum ada data ${label}.`)])
  ];
}
