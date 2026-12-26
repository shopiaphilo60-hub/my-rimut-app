import { el, clearNode, roleLabel, isStaffAdminRole, calculatePrayerTimes } from './utils.js';
import { state, subscribe, initAuth, setToastHandler, toast, markAllNotifsRead } from './store.js';
import {
  renderAuthScreen, renderOnboardingScreen, renderPendingScreen,
  renderDashboard, renderPengumuman, renderKegiatan, renderArtikel, renderQuotes
} from './views-core.js';
import { renderPrayer, playAdzanAudio } from './views-prayer.js';
import {
  renderSantri, renderPenilaian, renderHafalan, renderPerizinan, renderKitab, renderKomunitas
} from './views-pesantren.js';
import { renderRekening, renderBills, renderKiriman, renderDanaSummary } from './views-finance.js';
import { renderSettings, renderUsersAdmin } from './views-settings.js';

const root = document.getElementById('app-root');
const modalRoot = document.getElementById('modal-root');
const drawerRoot = document.getElementById('drawer-root');
const toastRoot = document.getElementById('toast-root');

const ROUTE_TITLES = {
  dashboard: 'Beranda',
  pengumuman: 'Pengumuman',
  kegiatan: 'Agenda & Jadwal',
  artikel: 'Artikel Mini',
  quotes: 'Quotes Islami',
  prayer: 'Jadwal Sholat & Adzan',
  santri: 'Data Santri',
  penilaian: 'Penilaian Santri',
  hafalan: 'Hafalan Kitab',
  perizinan: 'Perizinan Santri',
  kitab: 'Kajian Kitab Kuning',
  ustaz: 'Direktori Ustaz',
  alumni: 'Direktori Alumni',
  jamaah: "Direktori Jama'ah",
  rekening: 'Rekening Pesantren',
  bills: 'Tagihan Santri',
  kiriman: 'Kiriman Uang',
  dana: 'Ringkasan Dana',
  users: 'Kelola Akun',
  settings: 'Pengaturan'
};

setToastHandler((msg, isError) => {
  const node = el('div', { class: `toast ${isError ? 'error' : ''}` }, msg);
  toastRoot.appendChild(node);
  setTimeout(() => node.remove(), 3600);
});

const ctx = {
  navigate(route) {
    state.route = route;
    closeDrawer();
    render();
    window.scrollTo({ top: 0, behavior: 'instant' });
  },
  openSheet(title, children) {
    clearNode(modalRoot);
    const overlay = el('div', { class: 'overlay', onClick: (e) => { if (e.target === overlay) ctx.closeSheet(); } },
      el('div', { class: 'sheet' },
        el('div', { class: 'sheet-header' },
          el('div', { class: 'sheet-title' }, title),
          el('button', { class: 'icon-btn', onClick: ctx.closeSheet, 'aria-label': 'Tutup' }, '✕')
        ),
        ...children
      )
    );
    modalRoot.appendChild(overlay);
  },
  closeSheet() { clearNode(modalRoot); }
};

function closeDrawer() { clearNode(drawerRoot); }

function openDrawer() {
  clearNode(drawerRoot);
  const staff = isStaffAdminRole(state.profile?.roleCode);
  const groups = [
    ['Utama', [['🏠', 'Beranda', 'dashboard'], ['📢', 'Pengumuman', 'pengumuman'], ['🗓️', 'Agenda & Jadwal', 'kegiatan'], ['🕌', 'Jadwal Sholat & Adzan', 'prayer']]],
    ['Dakwah', [['📰', 'Artikel Mini', 'artikel'], ['✨', 'Quotes Islami', 'quotes'], ['📚', 'Kajian Kitab', 'kitab']]],
    ['Pendidikan', [['🎓', 'Data Santri', 'santri'], ['📝', 'Penilaian Santri', 'penilaian'], ['📖', 'Hafalan Kitab', 'hafalan'], ['🚪', 'Perizinan Santri', 'perizinan']]],
    ['Keuangan', [['🏦', 'Rekening Pesantren', 'rekening'], ['🧾', 'Tagihan Santri', 'bills'], ['💸', 'Kiriman Uang', 'kiriman'], ['📊', 'Ringkasan Dana', 'dana']]],
    ['Komunitas & Sistem', [['🧑‍🏫', 'Ustaz', 'ustaz'], ['🎖️', 'Alumni', 'alumni'], ['🤲', "Jama'ah", 'jamaah'], ...(staff ? [['👥', 'Kelola Akun', 'users']] : []), ['⚙️', 'Pengaturan', 'settings']]]
  ];
  const overlay = el('div', { class: 'drawer-overlay', onClick: (e) => { if (e.target === overlay) closeDrawer(); } },
    el('div', { class: 'drawer-panel' },
      el('div', { class: 'drawer-head' },
        el('div', { style: { fontWeight: '800', fontSize: '16px' } }, state.profile?.fullName || 'MY RIMUT'),
        el('div', { style: { fontSize: '12px', color: 'var(--gold-400)' } }, roleLabel(state.profile?.roleCode))
      ),
      ...groups.flatMap(([title, items]) => [
        el('div', { class: 'drawer-group' }, title),
        ...items.map(([ico, lbl, rt]) => el('button', {
          class: `drawer-item ${state.route === rt ? 'active' : ''}`,
          onClick: () => ctx.navigate(rt)
        }, el('span', {}, ico), el('span', {}, lbl)))
      ])
    )
  );
  drawerRoot.appendChild(overlay);
}

function openNotifications() {
  markAllNotifsRead();
  ctx.openSheet('Notifikasi', state.notifications.length
    ? state.notifications.map((n) => el('div', { class: 'card', onClick: () => { ctx.closeSheet(); if (n.route) ctx.navigate(n.route); } },
        el('div', { class: 'card-title' }, n.title),
        el('div', { class: 'card-body' }, n.body),
        el('div', { class: 'card-meta' }, n.time)
      ))
    : [el('div', { class: 'empty-box' }, 'Belum ada notifikasi baru.')]
  );
}

function render() {
  clearNode(root);
  if (state.booting) {
    root.appendChild(el('div', { class: 'boot-screen' },
      el('img', { src: '../assets/icons/apple-touch-icon.png', alt: 'Logo', class: 'boot-logo' }),
      el('h1', { class: 'brand-title' }, 'MY RIMUT'),
      el('div', { class: 'spinner' })
    ));
    return;
  }
  if (!state.user) { root.appendChild(renderAuthScreen(state)); return; }
  if (!state.profile || state.profile.status === 'REJECTED') { root.appendChild(renderOnboardingScreen(state)); return; }
  if (state.profile.status === 'PENDING') { root.appendChild(renderPendingScreen(state)); return; }

  const unread = state.notifications.filter((n) => !n.read).length;
  const content = (() => {
    switch (state.route) {
      case 'pengumuman': return renderPengumuman(state, ctx);
      case 'kegiatan': return renderKegiatan(state, ctx);
      case 'artikel': return renderArtikel(state, ctx);
      case 'quotes': return renderQuotes(state, ctx);
      case 'prayer': return renderPrayer(state, ctx);
      case 'santri': return renderSantri(state, ctx);
      case 'penilaian': return renderPenilaian(state, ctx);
      case 'hafalan': return renderHafalan(state, ctx);
      case 'perizinan': return renderPerizinan(state, ctx);
      case 'kitab': return renderKitab(state, ctx);
      case 'ustaz': return renderKomunitas(state, ctx, 'ustaz');
      case 'alumni': return renderKomunitas(state, ctx, 'alumni');
      case 'jamaah': return renderKomunitas(state, ctx, 'jamaah');
      case 'rekening': return renderRekening(state, ctx);
      case 'bills': return renderBills(state, ctx);
      case 'kiriman': return renderKiriman(state, ctx);
      case 'dana': return renderDanaSummary(state);
      case 'users': return renderUsersAdmin(state);
      case 'settings': return renderSettings(state);
      default: return renderDashboard(state, ctx);
    }
  })();

  const navItems = [
    ['🏠', 'Beranda', 'dashboard'],
    ['📢', 'Info', 'pengumuman'],
    ['🕌', 'Sholat', 'prayer'],
    ['🧾', 'Keuangan', isStaffAdminRole(state.profile?.roleCode) ? 'kiriman' : 'bills'],
    ['☰', 'Menu', '__drawer']
  ];

  root.appendChild(el('header', { class: 'topbar' },
    el('div', { class: 'topbar-inner' },
      el('button', { class: 'icon-btn', onClick: openDrawer, 'aria-label': 'Menu' }, '☰'),
      el('div', { class: 'topbar-title-wrap' },
        el('div', { class: 'topbar-title' }, ROUTE_TITLES[state.route] || 'MY RIMUT'),
        el('div', { class: 'topbar-sub' }, `${roleLabel(state.profile?.roleCode)} • MY RIMUT`)
      ),
      el('button', { class: 'icon-btn', onClick: openNotifications, 'aria-label': 'Notifikasi' },
        '🔔',
        unread > 0 ? el('span', { class: 'notif-badge' }, String(unread)) : null
      )
    )
  ));

  root.appendChild(el('main', { class: 'main-content' }, content));

  root.appendChild(el('nav', { class: 'bottom-nav' },
    navItems.map(([ico, lbl, rt]) => el('button', {
      class: `nav-item ${state.route === rt ? 'active' : ''}`,
      onClick: () => (rt === '__drawer' ? openDrawer() : ctx.navigate(rt))
    }, el('span', { class: 'nav-icon' }, ico), el('span', {}, lbl)))
  ));
}

// Active foreground prayer watcher: 10-min pre-reminder + adzan when tab is open
let lastAlertKey = '';
setInterval(() => {
  if (!state.profile || state.profile.status !== 'APPROVED') return;
  const now = new Date();
  const mins = now.getHours() * 60 + now.getMinutes();
  const today = calculatePrayerTimes(now, state.prayer.lat, state.prayer.lng, state.prayer.tzOffset, 2);
  today.list.forEach((p) => {
    const keyPre = `${now.toDateString()}_${p.name}_pre`;
    const keyExact = `${now.toDateString()}_${p.name}_exact`;
    if (mins === p.mins - 10 && lastAlertKey !== keyPre) {
      lastAlertKey = keyPre;
      if (navigator.vibrate) navigator.vibrate([300, 150, 300]);
      toast(`10 menit menuju waktu Sholat ${p.name} (${p.time}).`);
    } else if (mins === p.mins && lastAlertKey !== keyExact) {
      lastAlertKey = keyExact;
      toast(`Waktunya Sholat ${p.name} (${p.time}). Memutar adzan...`);
      playAdzanAudio(state.prayer.soundMode);
    }
  });
}, 25000);

if ('serviceWorker' in navigator) {
  navigator.serviceWorker.register('../sw.js').catch(() => {});
}

subscribe(render);
render();
initAuth();
