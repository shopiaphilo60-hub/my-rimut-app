// Safe DOM builder, formatting, roles, quote templates, and offline prayer time calculator

export function el(tag, attrs = {}, ...children) {
  const node = document.createElement(tag);
  for (const [k, v] of Object.entries(attrs || {})) {
    if (v === null || v === undefined || v === false) continue;
    if (k === 'class') node.className = v;
    else if (k === 'style' && typeof v === 'object') Object.assign(node.style, v);
    else if (k.startsWith('on') && typeof v === 'function') node.addEventListener(k.slice(2).toLowerCase(), v);
    else if (k === 'checked' || k === 'disabled' || k === 'selected') node[k] = Boolean(v);
    else node.setAttribute(k, v === true ? '' : String(v));
  }
  const append = (child) => {
    if (child === null || child === undefined || child === false) return;
    if (Array.isArray(child)) child.forEach(append);
    else if (child instanceof Node) node.appendChild(child);
    else node.appendChild(document.createTextNode(String(child)));
  };
  children.forEach(append);
  return node;
}

export function clearNode(node) {
  while (node.firstChild) node.removeChild(node.firstChild);
}

export function sanitizeId(raw) {
  return String(raw || '').trim().replace(/[^a-zA-Z0-9_\-]/g, '_').slice(0, 120) || 'item';
}

export function normalizePhone(raw) {
  const digits = String(raw || '').replace(/\D/g, '');
  if (digits.startsWith('62')) return ('0' + digits.slice(2)).slice(0, 24);
  if (digits.startsWith('8') && digits.length >= 9) return ('0' + digits).slice(0, 24);
  return digits.slice(0, 24);
}

export function todayIso() {
  const d = new Date();
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
}

export function nowLabel() {
  return new Date().toLocaleString('id-ID', {
    day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit'
  });
}

export function formatRp(n) {
  const num = Number(n || 0);
  return 'Rp ' + Math.round(num).toLocaleString('id-ID');
}

export function safeParseJson(raw) {
  try { return JSON.parse(raw || '{}') || {}; } catch { return {}; }
}

export function isSafeUrl(raw) {
  const s = String(raw || '').trim();
  return s.startsWith('https://') || s.startsWith('http://');
}

export const ROLES = [
  { code: 'WALI_SANTRI', label: 'Wali Santri', autoApprove: true },
  { code: 'ALUMNI', label: 'Alumni', autoApprove: true },
  { code: 'JAMAAH', label: "Jama'ah", autoApprove: true },
  { code: 'USTAZ', label: 'Ustaz / Pengajar', autoApprove: false },
  { code: 'PIMPINAN', label: 'Pimpinan Pondok', autoApprove: false },
  { code: 'ADMIN', label: 'Admin Terpadu', autoApprove: false },
  { code: 'SUPER_ADMIN', label: 'Super Admin', autoApprove: false }
];

export function roleLabel(code) {
  return ROLES.find((r) => r.code === code)?.label || code || 'Pengguna';
}

export const isSuperAdminRole = (code) => code === 'SUPER_ADMIN';
export const isStaffAdminRole = (code) => code === 'SUPER_ADMIN' || code === 'ADMIN';
export const isPimpinanRole = (code) => code === 'PIMPINAN';
export const isUstazRole = (code) => code === 'USTAZ';
export const canEditEducation = (code) => isStaffAdminRole(code) || isUstazRole(code);
export const canEditArticles = (code) => isStaffAdminRole(code) || isUstazRole(code) || isPimpinanRole(code);

export function matchesAudience(target, profile) {
  if (!profile) return true;
  const clean = String(target || '').trim().toLowerCase();
  if (!clean || clean.includes('semua') || clean.includes('seluruh') || clean.includes('umum')) return true;
  const role = profile.roleCode;
  if (role === 'SUPER_ADMIN' || role === 'ADMIN' || role === 'PIMPINAN') return true;
  if (role === 'WALI_SANTRI') {
    return clean.includes('wali') || clean.includes('orang tua') || clean.includes('santri') ||
      (profile.isAlsoAlumni && clean.includes('alumni')) ||
      (profile.isAlsoJamaah && (clean.includes('jamaah') || clean.includes("jama'ah")));
  }
  if (role === 'USTAZ') {
    return ['ustaz', 'ustadz', 'asatidz', 'pengajar', 'pengurus', 'guru', 'santri'].some((k) => clean.includes(k));
  }
  if (role === 'ALUMNI') return clean.includes('alumni');
  if (role === 'JAMAAH') return clean.includes('jamaah') || clean.includes("jama'ah") || clean.includes('majelis');
  return true;
}

export const QUOTE_TEMPLATES = [
  { id: 'EMERALD', label: 'Zamrud', bg: 'linear-gradient(145deg,#06281d,#0d4a36,#146248)', fg: '#ffffff', accent: '#e0b84f' },
  { id: 'GOLD', label: 'Emas Madinah', bg: 'linear-gradient(145deg,#4f3706,#8a6412,#c89b2b)', fg: '#fffaf0', accent: '#fef3c7' },
  { id: 'MIDNIGHT', label: 'Malam Syahdu', bg: 'linear-gradient(145deg,#0b132b,#1c2541,#3a506b)', fg: '#ffffff', accent: '#f6d57a' },
  { id: 'DAWN', label: 'Fajar Subuh', bg: 'linear-gradient(145deg,#2c3e50,#4a6fa5,#9db5d6)', fg: '#ffffff', accent: '#fef08a' },
  { id: 'PARCHMENT', label: 'Kertas Kitab', bg: 'linear-gradient(145deg,#fbf5e6,#f0e3c4,#e6d3a7)', fg: '#2b2112', accent: '#7c5812' },
  { id: 'NUSANTARA', label: 'Nusantara', bg: 'linear-gradient(145deg,#3b1d2e,#6d2e46,#a26769)', fg: '#fff9f5', accent: '#f4d58d' }
];

export function quoteTemplateFor(id) {
  return QUOTE_TEMPLATES.find((t) => t.id === id) || QUOTE_TEMPLATES[0];
}

export async function compressImageToDataUri(file, maxDim = 680, maxBytes = 140000) {
  const bitmap = await createImageBitmap(file);
  const scale = Math.min(1, maxDim / Math.max(bitmap.width, bitmap.height));
  const w = Math.max(1, Math.round(bitmap.width * scale));
  const h = Math.max(1, Math.round(bitmap.height * scale));
  const canvas = document.createElement('canvas');
  canvas.width = w;
  canvas.height = h;
  const ctx = canvas.getContext('2d');
  ctx.drawImage(bitmap, 0, 0, w, h);
  for (const q of [0.78, 0.65, 0.52, 0.4, 0.3]) {
    const uri = canvas.toDataURL('image/jpeg', q);
    if (uri.length <= maxBytes) return uri;
  }
  throw new Error('Gambar terlalu besar setelah dikompresi. Pilih gambar yang lebih ringan.');
}

export const CITIES = [
  { city: 'Kab. Sumedang', province: 'Jawa Barat', lat: -6.8586, lng: 107.9207, tzOffset: 7 },
  { city: 'Kota Bandung', province: 'Jawa Barat', lat: -6.9175, lng: 107.6191, tzOffset: 7 },
  { city: 'Kota Jakarta Pusat', province: 'DKI Jakarta', lat: -6.1865, lng: 106.8341, tzOffset: 7 },
  { city: 'Kota Bogor', province: 'Jawa Barat', lat: -6.5971, lng: 106.806, tzOffset: 7 },
  { city: 'Kota Garut', province: 'Jawa Barat', lat: -7.2279, lng: 107.9087, tzOffset: 7 },
  { city: 'Kota Tasikmalaya', province: 'Jawa Barat', lat: -7.3274, lng: 108.2207, tzOffset: 7 },
  { city: 'Kota Cirebon', province: 'Jawa Barat', lat: -6.732, lng: 108.5523, tzOffset: 7 },
  { city: 'Kota Semarang', province: 'Jawa Tengah', lat: -6.9667, lng: 110.4167, tzOffset: 7 },
  { city: 'Kota Yogyakarta', province: 'DI Yogyakarta', lat: -7.7956, lng: 110.3695, tzOffset: 7 },
  { city: 'Kota Surabaya', province: 'Jawa Timur', lat: -7.2575, lng: 112.7521, tzOffset: 7 },
  { city: 'Kota Malang', province: 'Jawa Timur', lat: -7.9666, lng: 112.6326, tzOffset: 7 },
  { city: 'Kota Medan', province: 'Sumatera Utara', lat: 3.5952, lng: 98.6722, tzOffset: 7 },
  { city: 'Kota Palembang', province: 'Sumatera Selatan', lat: -2.9761, lng: 104.7754, tzOffset: 7 },
  { city: 'Kota Makassar', province: 'Sulawesi Selatan', lat: -5.1477, lng: 119.4327, tzOffset: 8 },
  { city: 'Kota Denpasar', province: 'Bali', lat: -8.6705, lng: 115.2126, tzOffset: 8 },
  { city: 'Kota Balikpapan', province: 'Kalimantan Timur', lat: -1.2379, lng: 116.8529, tzOffset: 8 },
  { city: 'Kota Jayapura', province: 'Papua', lat: -2.5337, lng: 140.7181, tzOffset: 9 }
];

// Accurate Kemenag RI astronomical prayer calculation (works 100% offline on iPhone)
const rad = (d) => (d * Math.PI) / 180;
const deg = (r) => (r * 180) / Math.PI;
const fixAngle = (a) => a - 360 * Math.floor(a / 360);
const fixHour = (a) => a - 24 * Math.floor(a / 24);

function julianDate(y, m, d) {
  if (m <= 2) { y -= 1; m += 12; }
  const A = Math.floor(y / 100);
  const B = 2 - A + Math.floor(A / 4);
  return Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + d + B - 1524.5;
}

function sunPos(jd) {
  const D = jd - 2451545.0;
  const g = fixAngle(357.529 + 0.98560028 * D);
  const q = fixAngle(280.459 + 0.98564736 * D);
  const L = fixAngle(q + 1.915 * Math.sin(rad(g)) + 0.02 * Math.sin(rad(2 * g)));
  const e = 23.439 - 0.00000036 * D;
  const RA = deg(Math.atan2(Math.cos(rad(e)) * Math.sin(rad(L)), Math.cos(rad(L)))) / 15;
  const decl = deg(Math.asin(Math.sin(rad(e)) * Math.sin(rad(L))));
  const eqt = q / 15 - fixHour(RA);
  return { decl, eqt };
}

export function calculatePrayerTimes(dateObj, lat, lng, tzOffset = 7, ihtiyati = 2) {
  const jd = julianDate(dateObj.getFullYear(), dateObj.getMonth() + 1, dateObj.getDate()) - lng / (15 * 24);
  const sunAngleTime = (angle, t, isCCW = false) => {
    const { decl, eqt } = sunPos(jd + t);
    const noon = fixHour(12 - eqt);
    const num = -Math.sin(rad(angle)) - Math.sin(rad(decl)) * Math.sin(rad(lat));
    const den = Math.cos(rad(decl)) * Math.cos(rad(lat));
    const v = Math.max(-1, Math.min(1, num / den));
    const diff = deg(Math.acos(v)) / 15;
    return noon + (isCCW ? -diff : diff);
  };
  const asrTime = (factor, t) => {
    const { decl, eqt } = sunPos(jd + t);
    const angle = -deg(Math.atan(1 / (factor + Math.tan(rad(Math.abs(lat - decl))))));
    const noon = fixHour(12 - eqt);
    const num = -Math.sin(rad(angle)) - Math.sin(rad(decl)) * Math.sin(rad(lat));
    const den = Math.cos(rad(decl)) * Math.cos(rad(lat));
    const v = Math.max(-1, Math.min(1, num / den));
    return noon + deg(Math.acos(v)) / 15;
  };
  const shift = (h) => h + tzOffset - lng / 15;
  const toMins = (h, add) => Math.round(fixHour(shift(h)) * 60) + add;
  const fmt = (m) => {
    const norm = ((m % 1440) + 1440) % 1440;
    return String(Math.floor(norm / 60)).padStart(2, '0') + ':' + String(norm % 60).padStart(2, '0');
  };
  const { eqt } = sunPos(jd + 0.5);
  const subuhM = toMins(sunAngleTime(20, 5 / 24, true), ihtiyati);
  const terbitM = toMins(sunAngleTime(0.833, 6 / 24, true), -ihtiyati);
  const dzuhurM = toMins(fixHour(12 - eqt), ihtiyati);
  const asharM = toMins(asrTime(1, 13 / 24), ihtiyati);
  const maghribM = toMins(sunAngleTime(0.833, 18 / 24, false), ihtiyati);
  const isyaM = toMins(sunAngleTime(18, 18 / 24, false), ihtiyati);
  const imsakM = subuhM - 10;

  return {
    imsak: fmt(imsakM),
    subuh: fmt(subuhM),
    terbit: fmt(terbitM),
    dzuhur: fmt(dzuhurM),
    ashar: fmt(asharM),
    maghrib: fmt(maghribM),
    isya: fmt(isyaM),
    list: [
      { name: 'Subuh', mins: subuhM, time: fmt(subuhM) },
      { name: 'Dzuhur', mins: dzuhurM, time: fmt(dzuhurM) },
      { name: 'Ashar', mins: asharM, time: fmt(asharM) },
      { name: 'Maghrib', mins: maghribM, time: fmt(maghribM) },
      { name: 'Isya', mins: isyaM, time: fmt(isyaM) }
    ]
  };
}

export function getHijriLabel(dateObj = new Date()) {
  try {
    return new Intl.DateTimeFormat('id-ID-u-ca-islamic', {
      day: 'numeric', month: 'long', year: 'numeric'
    }).format(dateObj) + ' H';
  } catch {
    return dateObj.toLocaleDateString('id-ID');
  }
}

export function downloadPrayerIcs(city, times) {
  const pad = (n) => String(n).padStart(2, '0');
  const now = new Date();
  const ymd = `${now.getFullYear()}${pad(now.getMonth() + 1)}${pad(now.getDate())}`;
  const events = times.list.map((p) => {
    const hh = pad(Math.floor((p.mins % 1440) / 60));
    const mm = pad(p.mins % 60);
    return [
      'BEGIN:VEVENT',
      `UID:myrimut-${p.name.toLowerCase()}-${ymd}@myrimut`,
      `SUMMARY:Adzan ${p.name} (${city})`,
      `DESCRIPTION:Pengingat waktu sholat ${p.name} dari MY RIMUT`,
      `DTSTART:${ymd}T${hh}${mm}00`,
      `DTEND:${ymd}T${hh}${mm}00`,
      'RRULE:FREQ=DAILY',
      'BEGIN:VALARM',
      'TRIGGER:-PT10M',
      'ACTION:DISPLAY',
      `DESCRIPTION:10 menit menuju ${p.name}`,
      'END:VALARM',
      'BEGIN:VALARM',
      'TRIGGER:PT0M',
      'ACTION:DISPLAY',
      `DESCRIPTION:Waktunya Sholat ${p.name}`,
      'END:VALARM',
      'END:VEVENT'
    ].join('\r\n');
  });
  const ics = ['BEGIN:VCALENDAR', 'VERSION:2.0', 'PRODID:-//MY RIMUT//Prayer//ID', ...events, 'END:VCALENDAR'].join('\r\n');
  const blob = new Blob([ics], { type: 'text/calendar;charset=utf-8' });
  const a = document.createElement('a');
  a.href = URL.createObjectURL(blob);
  a.download = 'jadwal-sholat-my-rimut.ics';
  a.click();
  setTimeout(() => URL.revokeObjectURL(a.href), 1500);
}
