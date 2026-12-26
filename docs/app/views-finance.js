import { el, todayIso, formatRp, isStaffAdminRole, sanitizeId } from './utils.js';
import { COLS, upsertOp, deleteOp, recPayload, resolveRecipientsForNis, toast } from './store.js';

export function renderRekening(state, ctx) {
  const staff = isStaffAdminRole(state.profile?.roleCode);
  const items = state.data[COLS.REKENING] || [];
  const openForm = (existing) => {
    const d = existing ? recPayload(existing) : {};
    const bank = el('input', { class: 'input', value: d.namaBank || '', placeholder: 'BSI / BRI / BCA / Mandiri' });
    const norek = el('input', { class: 'input', value: d.nomorRekening || '', placeholder: 'Nomor rekening' });
    const an = el('input', { class: 'input', value: d.atasNama || 'Pondok Pesantren Riyadlul Muttaqien' });
    const untuk = el('input', { class: 'input', value: d.peruntukan || 'Semua Pembayaran' });
    ctx.openSheet(existing ? 'Edit Rekening Pesantren' : 'Tambah Rekening Pesantren', [
      el('div', { class: 'field' }, el('label', {}, 'Nama Bank'), bank),
      el('div', { class: 'field' }, el('label', {}, 'Nomor Rekening'), norek),
      el('div', { class: 'field' }, el('label', {}, 'Atas Nama'), an),
      el('div', { class: 'field' }, el('label', {}, 'Peruntukan'), untuk),
      el('button', { class: 'btn btn-primary btn-block', onClick: async () => {
        if (!bank.value.trim() || !norek.value.trim()) return toast('Bank dan nomor rekening wajib diisi.', true);
        const key = existing?.docKey || sanitizeId(`rek_${bank.value.trim().slice(0, 14)}_${norek.value.replace(/\D/g, '')}`);
        try {
          await upsertOp(COLS.REKENING, key, { title: `${bank.value.trim()} • ${norek.value.trim()}`, status: 'Aktif', category: untuk.value.trim() }, {
            namaBank: bank.value.trim(), nomorRekening: norek.value.trim(), atasNama: an.value.trim(), peruntukan: untuk.value.trim(), saldoTercatat: d.saldoTercatat || 0, isActive: true
          });
          ctx.closeSheet();
          toast('Rekening pesantren disimpan.');
        } catch (e) { toast(e.message, true); }
      } }, 'Simpan Rekening')
    ]);
  };
  return [
    staff ? el('button', { class: 'btn btn-primary btn-block', onClick: () => openForm(null) }, '+ Tambah Rekening Pesantren') : null,
    ...(items.length ? items.map((rec) => {
      const d = recPayload(rec);
      return el('div', { class: 'card' },
        el('div', { class: 'card-header' },
          el('div', { class: 'card-title' }, d.namaBank || rec.title),
          el('span', { class: 'pill ok' }, d.peruntukan || 'Aktif')
        ),
        el('div', { style: { fontSize: '19px', fontWeight: '800', color: 'var(--emerald-900)' }, class: 'mono' }, d.nomorRekening || ''),
        el('div', { class: 'card-meta' }, `a.n. ${d.atasNama || '-'}`),
        el('div', { class: 'btn-row' },
          el('button', { class: 'btn btn-sm btn-tonal', onClick: () => navigator.clipboard?.writeText(d.nomorRekening || '').then(() => toast('Nomor rekening disalin.')) }, 'Salin No. Rek'),
          staff ? el('button', { class: 'btn btn-sm btn-outline', onClick: () => openForm(rec) }, 'Edit') : null,
          staff ? el('button', { class: 'btn btn-sm btn-danger', onClick: async () => {
            if (!confirm('Hapus rekening ini?')) return;
            try { await deleteOp(COLS.REKENING, rec.docKey || rec._id); toast('Rekening dihapus.'); } catch (e) { toast(e.message, true); }
          } }, 'Hapus') : null
        )
      );
    }) : [el('div', { class: 'empty-box' }, 'Belum ada rekening pesantren terdaftar.')])
  ];
}

export function renderBills(state, ctx) {
  const staff = isStaffAdminRole(state.profile?.roleCode);
  const items = state.data[COLS.BILLS] || [];
  const openForm = () => {
    const nis = el('input', { class: 'input', placeholder: 'NIS santri' });
    const nama = el('input', { class: 'input', placeholder: 'Nama santri' });
    const judul = el('input', { class: 'input', placeholder: 'Contoh: SPP & Uang Makan Mei 2026' });
    const periode = el('input', { class: 'input', value: todayIso().slice(0, 7) });
    const nominal = el('input', { class: 'input', type: 'number', placeholder: 'Contoh: 500000' });
    const jatuh = el('input', { class: 'input', type: 'date', value: todayIso() });
    ctx.openSheet('Buat Tagihan Santri', [
      el('div', { class: 'grid-2' },
        el('div', { class: 'field' }, el('label', {}, 'NIS'), nis),
        el('div', { class: 'field' }, el('label', {}, 'Nama Santri'), nama)
      ),
      el('div', { class: 'field' }, el('label', {}, 'Judul Tagihan'), judul),
      el('div', { class: 'grid-2' },
        el('div', { class: 'field' }, el('label', {}, 'Nominal (Rp)'), nominal),
        el('div', { class: 'field' }, el('label', {}, 'Jatuh Tempo'), jatuh)
      ),
      el('div', { class: 'field' }, el('label', {}, 'Periode (YYYY-MM)'), periode),
      el('button', { class: 'btn btn-primary btn-block', onClick: async () => {
        if (!nis.value.trim() || !judul.value.trim()) return toast('NIS dan judul wajib diisi.', true);
        const recips = await resolveRecipientsForNis(nis.value.trim());
        const key = sanitizeId(`bill_${nis.value.trim()}_${periode.value.trim()}_${judul.value.trim().slice(0, 20)}`);
        try {
          await upsertOp(COLS.BILLS, key, {
            title: `${judul.value.trim()} - ${nama.value.trim()}`, santriNis: nis.value.trim(),
            status: 'Belum Lunas', category: 'Bulanan', nominal: Number(nominal.value) || 0, dateIso: jatuh.value,
            ownerUid: recips[0] || state.user.uid, recipientUids: recips, targetAudience: 'Wali Santri'
          }, {
            santriNama: nama.value.trim(), nis: nis.value.trim(), judulTagihan: judul.value.trim(), jenis: 'Bulanan',
            bulanPeriode: periode.value.trim(), nominal: Number(nominal.value) || 0, terbayar: 0, status: 'Belum Lunas',
            jatuhTempo: jatuh.value, statusVerifikasi: 'BELUM_BAYAR'
          });
          ctx.closeSheet();
          toast('Tagihan dibuat & dikirim ke akun Wali Santri.');
        } catch (e) { toast(e.message, true); }
      } }, 'Terbitkan Tagihan')
    ]);
  };
  return [
    staff ? el('button', { class: 'btn btn-primary btn-block', onClick: openForm }, '+ Buat Tagihan Santri') : null,
    ...(items.length ? items.map((rec) => {
      const d = recPayload(rec);
      const st = d.status || rec.status;
      return el('div', { class: 'card' },
        el('div', { class: 'card-header' },
          el('div', { class: 'card-title' }, d.judulTagihan || rec.title),
          el('span', { class: `pill ${st === 'Lunas' ? 'ok' : 'warn'}` }, st)
        ),
        el('div', { style: { fontSize: '18px', fontWeight: '800', color: 'var(--emerald-900)' } }, formatRp(d.nominal || rec.nominal)),
        el('div', { class: 'card-meta' }, `${d.santriNama || ''} (NIS ${d.nis || rec.santriNis}) • Tempo ${d.jatuhTempo || rec.dateIso}`),
        (staff && st !== 'Lunas') ? el('button', { class: 'btn btn-sm btn-primary', onClick: async () => {
          await upsertOp(COLS.BILLS, rec.docKey || rec._id, { ...rec, status: 'Lunas' }, { ...d, status: 'Lunas', terbayar: d.nominal || rec.nominal, verifikasiOleh: state.profile.fullName });
          toast('Tagihan ditandai Lunas.');
        } }, 'Tandai Lunas') : null
      );
    }) : [el('div', { class: 'empty-box' }, 'Belum ada tagihan santri.')])
  ];
}

export function renderKiriman(state, ctx) {
  const staff = isStaffAdminRole(state.profile?.roleCode);
  const items = state.data[COLS.KIRIMAN] || [];
  const openSubmit = () => {
    const nama = el('input', { class: 'input', placeholder: 'Nama santri / pengirim' });
    const nis = el('input', { class: 'input', value: state.profile?.linkedSantriNis?.split(',')[0]?.trim() || '', placeholder: 'NIS (jika untuk santri)' });
    const kep = el('select', { class: 'select' }, ['Kirim Uang Anak', 'SPP / Bulanan', 'Uang Makan', 'Shodaqoh', 'Zakat'].map((k) => el('option', { value: k }, k)));
    const nom = el('input', { class: 'input', type: 'number', placeholder: 'Nominal (Rp)' });
    const rek = el('select', { class: 'select' },
      (state.data[COLS.REKENING] || []).map((r) => {
        const d = recPayload(r);
        const txt = `${d.namaBank} - ${d.nomorRekening}`;
        return el('option', { value: txt }, txt);
      }).concat(el('option', { value: 'Transfer Bank' }, 'Transfer Bank Lainnya'))
    );
    const cat = el('textarea', { class: 'textarea', placeholder: 'Catatan transfer / nama pengirim' });
    ctx.openSheet('Konfirmasi Kiriman Uang', [
      el('div', { class: 'field' }, el('label', {}, 'Nama Santri / Peruntukan'), nama),
      el('div', { class: 'field' }, el('label', {}, 'NIS'), nis),
      el('div', { class: 'field' }, el('label', {}, 'Keperluan'), kep),
      el('div', { class: 'field' }, el('label', {}, 'Nominal (Rp)'), nom),
      el('div', { class: 'field' }, el('label', {}, 'Rekening Tujuan'), rek),
      el('div', { class: 'field' }, el('label', {}, 'Catatan'), cat),
      el('button', { class: 'btn btn-primary btn-block', onClick: async () => {
        if (!nom.value || Number(nom.value) <= 0) return toast('Nominal wajib lebih dari 0.', true);
        const no = `KRM-${Date.now().toString().slice(-7)}`;
        try {
          await upsertOp(COLS.KIRIMAN, no, {
            title: `${kep.value}: ${nama.value.trim() || state.profile.fullName}`, santriNis: nis.value.trim(),
            status: 'Menunggu', category: kep.value, nominal: Number(nom.value), dateIso: todayIso(),
            ownerUid: state.user.uid, ownerEmail: state.user.email, targetAudience: 'Pengurus'
          }, {
            nomorKiriman: no, santriNama: nama.value.trim(), nis: nis.value.trim(), waliNama: state.profile.fullName,
            keperluan: kep.value, nominal: Number(nom.value), tanggal: todayIso(), metode: 'Transfer Bank',
            rekeningTujuan: rek.value, catatan: cat.value.trim(), status: 'Menunggu'
          });
          ctx.closeSheet();
          toast('Konfirmasi kiriman dikirim untuk verifikasi Admin.');
        } catch (e) { toast(e.message, true); }
      } }, 'Kirim Konfirmasi')
    ]);
  };

  return [
    !staff ? el('button', { class: 'btn btn-primary btn-block', onClick: openSubmit }, '+ Kirim Konfirmasi Transfer')
           : el('div', { class: 'notice info' }, 'Akun Admin & Super Admin mengelola verifikasi transaksi kiriman masuk dan mengatur daftar rekening pesantren.'),
    ...(items.length ? items.map((rec) => {
      const d = recPayload(rec);
      const st = d.status || rec.status;
      return el('div', { class: 'card' },
        el('div', { class: 'card-header' },
          el('div', { class: 'card-title' }, rec.title || d.nomorKiriman),
          el('span', { class: `pill ${st === 'Diterima' ? 'ok' : st === 'Ditolak' ? 'danger' : 'warn'}` }, st)
        ),
        el('div', { style: { fontSize: '18px', fontWeight: '800', color: 'var(--emerald-900)' } }, formatRp(d.nominal || rec.nominal)),
        el('div', { class: 'card-meta' }, `${d.waliNama || rec.updatedBy} • ${d.rekeningTujuan || ''} • ${d.tanggal || rec.dateIso}`),
        (staff && st === 'Menunggu') ? el('div', { class: 'btn-row' },
          el('button', { class: 'btn btn-sm btn-primary', onClick: async () => {
            await upsertOp(COLS.KIRIMAN, rec.docKey || rec._id, { ...rec, status: 'Diterima' }, { ...d, status: 'Diterima', verifikasiOleh: state.profile.fullName });
            toast('Kiriman diverifikasi Diterima.');
          } }, 'Terima'),
          el('button', { class: 'btn btn-sm btn-danger', onClick: async () => {
            await upsertOp(COLS.KIRIMAN, rec.docKey || rec._id, { ...rec, status: 'Ditolak' }, { ...d, status: 'Ditolak', verifikasiOleh: state.profile.fullName });
            toast('Kiriman ditolak.');
          } }, 'Tolak')
        ) : null
      );
    }) : [el('div', { class: 'empty-box' }, 'Belum ada transaksi kiriman uang.')])
  ];
}

export function renderDanaSummary(state) {
  const sum = (col) => (state.data[col] || []).reduce((acc, r) => acc + Number(r.nominal || 0), 0);
  const items = [
    ['Kas / Transaksi Umum', sum(COLS.TX)],
    ['Penerimaan Zakat', sum(COLS.ZAKAT_IN)],
    ['Penyaluran Zakat', sum(COLS.ZAKAT_OUT)],
    ['Shodaqoh', sum(COLS.SHODAQOH)],
    ['Donasi Pembangunan', sum(COLS.DEV_DON)],
    ['Pengeluaran Pembangunan', sum(COLS.DEV_EXP)]
  ];
  return [
    el('div', { class: 'grid-2' },
      items.map(([label, val]) => el('div', { class: 'stat-tile' },
        el('span', { class: 'stat-label' }, label),
        el('span', { class: 'stat-value', style: { fontSize: '16px' } }, formatRp(val))
      ))
    ),
    el('div', { class: 'notice info' }, 'Data keuangan selalu sinkron real-time antara aplikasi Android dan Web App iPhone sesuai hak akses peran Anda.')
  ];
}
