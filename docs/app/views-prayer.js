import { el, CITIES, calculatePrayerTimes, getHijriLabel, downloadPrayerIcs } from './utils.js';
import { savePrayerPrefs, toast } from './store.js';

let adzanAudio = null;
let activePlayingId = '';

const ADZAN_OPTIONS = [
  { id: 'ADZAN_MAKKAH', label: 'Adzan Makkah', sub: 'Masjidil Haram • Offline bawaan', src: '../assets/audio/adzan_makkah.mp3' },
  { id: 'ADZAN_MADINAH', label: 'Adzan Madinah', sub: 'Masjid Nabawi • Offline bawaan', src: '../assets/audio/adzan_madinah.mp3' },
  { id: 'ADZAN_SUBUH', label: 'Adzan Subuh / Halab', sub: 'Lembut & khusyuk • Offline bawaan', src: '../assets/audio/adzan_subuh.mp3' }
];

export function stopAdzanAudio() {
  if (adzanAudio) {
    try { adzanAudio.pause(); adzanAudio.currentTime = 0; } catch {}
    adzanAudio = null;
    activePlayingId = '';
  }
}

export function playAdzanAudio(soundMode) {
  stopAdzanAudio();
  const opt = ADZAN_OPTIONS.find((o) => o.id === soundMode) || ADZAN_OPTIONS[0];
  adzanAudio = new Audio(opt.src);
  activePlayingId = opt.id;
  adzanAudio.onended = () => { activePlayingId = ''; };
  adzanAudio.play().catch(() => {
    toast('Safari memblokir putar otomatis. Ketuk tombol Putar Uji untuk mendengar adzan.', true);
  });
}

export function renderPrayer(state, ctx) {
  const pref = state.prayer;
  const now = new Date();
  const today = calculatePrayerTimes(now, pref.lat, pref.lng, pref.tzOffset, 2);
  const nowMins = now.getHours() * 60 + now.getMinutes();
  const next = today.list.find((p) => p.mins > nowMins) || { ...today.list[0], tomorrow: true };
  const diffMins = (next.tomorrow ? next.mins + 1440 : next.mins) - nowMins;
  const diffH = Math.floor(diffMins / 60);
  const diffM = diffMins % 60;

  const openCityPicker = () => {
    ctx.openSheet('Pilih Kota / Wilayah', CITIES.map((c) => el('button', {
      class: `btn btn-block ${c.city === pref.city ? 'btn-primary' : 'btn-outline'}`,
      style: { justifyContent: 'space-between' },
      onClick: () => {
        savePrayerPrefs({ city: c.city, province: c.province, lat: c.lat, lng: c.lng, tzOffset: c.tzOffset });
        ctx.closeSheet();
        toast(`Jadwal sholat diubah ke ${c.city}.`);
      }
    }, el('span', {}, c.city), el('span', { style: { fontSize: '12px', opacity: '0.8' } }, c.province))));
  };

  const useGps = () => {
    if (!navigator.geolocation) return toast('Perangkat tidak mendukung GPS browser.', true);
    toast('Mengambil lokasi GPS...');
    navigator.geolocation.getCurrentPosition((pos) => {
      const tzOffset = Math.round(-new Date().getTimezoneOffset() / 60);
      savePrayerPrefs({
        city: `GPS (${pos.coords.latitude.toFixed(2)}, ${pos.coords.longitude.toFixed(2)})`,
        province: 'Lokasi Otomatis',
        lat: pos.coords.latitude,
        lng: pos.coords.longitude,
        tzOffset
      });
      toast('Lokasi GPS berhasil diperbarui.');
    }, () => toast('Izin lokasi ditolak. Pilih kota secara manual.', true));
  };

  const weekRows = [];
  for (let i = 0; i < 7; i++) {
    const d = new Date(now);
    d.setDate(now.getDate() + i);
    const t = calculatePrayerTimes(d, pref.lat, pref.lng, pref.tzOffset, 2);
    weekRows.push(el('div', { class: 'card' },
      el('div', { class: 'card-title', style: { color: 'var(--emerald-900)' } }, d.toLocaleDateString('id-ID', { weekday: 'short', day: 'numeric', month: 'short' })),
      el('div', { class: 'grid-3', style: { fontSize: '12px' } },
        el('div', {}, `Subuh: ${t.subuh}`), el('div', {}, `Dzuhur: ${t.dzuhur}`), el('div', {}, `Ashar: ${t.ashar}`),
        el('div', {}, `Maghrib: ${t.maghrib}`), el('div', {}, `Isya: ${t.isya}`), el('div', {}, `Imsak: ${t.imsak}`)
      )
    ));
  }

  return [
    el('div', { class: 'hero-card' },
      el('div', { class: 'hero-eyebrow' }, `Jadwal Sholat Personal • ${getHijriLabel(now)}`),
      el('div', { class: 'hero-title' }, pref.city),
      el('div', { class: 'hero-sub' }, `${pref.province} • Kemenag RI (Offline Siap)`),
      el('div', { class: 'divider', style: { background: 'rgba(255,255,255,0.2)' } }),
      el('div', { class: 'section-row' },
        el('div', {},
          el('div', { style: { fontSize: '11px', color: 'var(--emerald-100)' } }, 'Sholat Berikutnya'),
          el('div', { style: { fontSize: '20px', fontWeight: '800' } }, `${next.name} • ${next.time}`)
        ),
        el('div', { style: { fontSize: '22px', fontWeight: '800', color: 'var(--gold-400)' }, class: 'mono' }, `${diffH}j ${diffM}m`)
      )
    ),
    el('div', { class: 'btn-row' },
      el('button', { class: 'btn btn-primary', onClick: useGps }, '📍 GPS Otomatis'),
      el('button', { class: 'btn btn-outline', onClick: openCityPicker }, '🏙️ Pilih Kota')
    ),
    el('div', { class: 'section-title' }, 'Jadwal Hari Ini'),
    ...[
      ['Imsak', today.imsak, false],
      ['Subuh', today.subuh, next.name === 'Subuh'],
      ['Terbit', today.terbit, false],
      ['Dzuhur', today.dzuhur, next.name === 'Dzuhur'],
      ['Ashar', today.ashar, next.name === 'Ashar'],
      ['Maghrib', today.maghrib, next.name === 'Maghrib'],
      ['Isya', today.isya, next.name === 'Isya']
    ].map(([name, time, isNext]) => el('div', { class: `prayer-row ${isNext ? 'next' : ''}` },
      el('span', { class: 'prayer-name' }, name),
      el('span', { class: 'prayer-time mono' }, time)
    )),
    el('div', { class: 'card' },
      el('div', { class: 'card-title' }, 'Suara Adzan Offline (Siap Tanpa Unduh)'),
      el('div', { class: 'notice info' }, 'Di iPhone Safari, pengingat otomatis 10 menit sebelum sholat dan adzan aktif saat aplikasi dibuka. Untuk alarm saat layar terkunci, ketuk "Tambah ke Kalender iPhone" di bawah.'),
      ...ADZAN_OPTIONS.map((opt) => el('button', {
        class: `btn btn-block ${pref.soundMode === opt.id ? 'btn-tonal' : 'btn-outline'}`,
        style: { justifyContent: 'space-between' },
        onClick: () => { savePrayerPrefs({ soundMode: opt.id }); toast(`${opt.label} dipilih.`); }
      },
        el('div', { style: { textAlign: 'left' } },
          el('div', { style: { fontWeight: '800', fontSize: '14px' } }, opt.label),
          el('div', { style: { fontSize: '11.5px', fontWeight: '500', color: 'var(--muted)' } }, opt.sub)
        ),
        el('span', { class: 'pill ok' }, pref.soundMode === opt.id ? 'Aktif' : 'Pilih')
      )),
      el('div', { class: 'btn-row' },
        el('button', { class: 'btn btn-primary', onClick: () => { playAdzanAudio(pref.soundMode); toast('Memutar pratinjau adzan...'); } }, '🔊 Putar Uji'),
        el('button', { class: 'btn btn-danger', onClick: () => { stopAdzanAudio(); toast('Audio adzan dihentikan.'); } }, '⏹ Hentikan')
      ),
      el('button', { class: 'btn btn-gold btn-block', onClick: () => { downloadPrayerIcs(pref.city, today); toast('File Kalender iPhone (.ics) dibuat dengan pengingat 10 menit & tepat waktu.'); } }, '📅 Tambah ke Kalender iPhone (Alarm Latar)')
    ),
    el('div', { class: 'section-title' }, 'Jadwal 7 Hari'),
    ...weekRows
  ];
}
