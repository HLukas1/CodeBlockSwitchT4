// Brücke zwischen den Seiten aus WebPages.h und der App.
// Wird vor allen anderen Skripten geladen.
(function () {
  // ---------- fetch('/api/...') geht über Bluetooth ----------
  const native = window.T4Native, netFetch = window.fetch.bind(window);
  const open = new Map();
  let nextId = 1;

  window.fetch = (url, opt) => {
    if (typeof url !== 'string' || !url.startsWith('/api/')) return netFetch(url, opt);
    return new Promise((resolve, reject) => {
      const id = nextId++;
      open.set(id, { resolve, reject });
      native.request(id, (opt && opt.method) || 'GET', url);
    });
  };

  window.t4Reply = (id, status, body) => {
    const p = open.get(id);
    if (!p) return;
    open.delete(id);
    if (status) p.resolve(new Response(body, { status, headers: { 'Content-Type': 'application/json' } }));
    else p.reject(new TypeError('Gerät nicht erreichbar'));
  };

  // ---------- Fehlerbericht speichern ----------
  const blobs = new Map();
  const createUrl = URL.createObjectURL.bind(URL);
  URL.createObjectURL = b => { const u = createUrl(b); blobs.set(u, b); return u; };
  document.addEventListener('click', e => {
    const a = e.target.closest && e.target.closest('a[download]');
    if (!a || !blobs.has(a.href)) return;
    e.preventDefault();
    blobs.get(a.href).text().then(t => native.save(a.download, t));
    blobs.delete(a.href);
  }, true);

  // ---------- Verbindungsstatus ----------
  // [Titel, Text, Knopf]; ohne Knopf wartet die App von selbst weiter
  const FULL = {
    NO_PERMISSION: ['Bluetooth erlauben', 'Die App braucht die Berechtigung, um sich mit dem Gerät im Auto zu verbinden.', 'Erlauben'],
    BLUETOOTH_OFF: ['Bluetooth ist aus', 'Schalte Bluetooth ein, um dich mit dem Gerät zu verbinden.', 'Einschalten'],
    NOT_PAIRED: ['Kein Gerät gekoppelt', 'Schalte die Zündung ein und suche nach dem Gerät.', 'Suchen'],
    SEARCHING: ['Gerät wird gesucht …', 'Zündung einschalten und das Handy in die Nähe des Geräts halten.', ''],
    PAIRING: ['Code eingeben', 'Auf dem OLED steht ein 6-stelliger Code. Gib ihn in das Android-Fenster ein. Erscheint kein Fenster, schau in die Benachrichtigungen.', ''],
    PAIR_FAILED: ['Kopplung fehlgeschlagen', 'Der Code war falsch oder die Zeit ist abgelaufen.', 'Nochmal versuchen'],
    BOND_LOST: ['Neu koppeln', 'Das Gerät kennt dieses Handy nicht mehr. Entferne „CodeBlockSwitchT4“ in den Bluetooth-Einstellungen und komm hierher zurück.', 'Bluetooth-Einstellungen']
  };
  let state = 'CONNECTING', known = true, timer = 0;

  function el(id, cls, html) {
    let e = document.getElementById(id);
    if (!e) { e = document.createElement('div'); e.id = id; e.className = cls; e.innerHTML = html; e.hidden = true; document.body.appendChild(e); }
    return e;
  }

  function draw() {
    if (!document.body) return;
    // Erste Verbindung nach der Suche: Vollbild stehen lassen
    const info = FULL[state] || (state === 'CONNECTING' && !known ? ['Verbinde …', 'Das Gerät wurde gefunden.', ''] : null);
    const full = el('t4full', 'modal', '<div class="dlg" role="dialog" aria-modal="true" aria-labelledby="t4t"><h3 id="t4t"></h3><p id="t4p"></p><button class="btn pri" id="t4b"></button></div>');
    const bar = el('t4bar', 'toast', 'Verbinde mit dem Gerät …');
    bar.setAttribute('role', 'status');
    full.hidden = !info;
    if (info) {
      document.getElementById('t4t').textContent = info[0];
      const p = document.getElementById('t4p'), b = document.getElementById('t4b');
      p.textContent = info[1];
      p.style.marginBottom = info[2] ? '' : '0';
      b.hidden = !info[2]; b.style.display = info[2] ? '' : 'none';
      b.textContent = info[2];
      b.onclick = () => native.act();
    }
    // Kurzes Verbinden beim Seitenwechsel oder Start nicht anzeigen
    clearTimeout(timer);
    if (state === 'CONNECTING' && known) timer = setTimeout(() => { bar.hidden = false; }, 1500);
    else bar.hidden = true;
  }

  window.t4State = (s, hasDevice) => { state = s; known = hasDevice; draw(); };
  document.addEventListener('DOMContentLoaded', () => native.ready());
})();
