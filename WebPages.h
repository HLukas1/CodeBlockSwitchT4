#pragma once
#include <Arduino.h>

// =====================================================
// GEMEINSAMES STYLESHEET (/app.css)
// =====================================================
const char APP_CSS[] PROGMEM = R"rawliteral(
:root{color-scheme:dark;--bg:#000;--surface:#121315;--surface2:#1c1e21;--surface3:#26292d;--line:#24272b;--line2:#363a40;--text:#f3f5f7;--text2:#c6cbd1;--muted:#8f969f;--faint:#5e646c;--accent:#4fb8ff;--accent-bg:rgba(79,184,255,.14);--on-accent:#03121e;--green:#37c97f;--green-bg:rgba(55,201,127,.14);--red:#ff5f6d;--red-bg:rgba(255,95,109,.14);--amber:#f5b240;--amber-bg:rgba(245,178,64,.14);--r:16px;--r-md:12px;--r-sm:10px;--fs-display:60px;--fs-title:30px;--fs-body:15px;--fs-cap:12px}
*{box-sizing:border-box;-webkit-tap-highlight-color:transparent}
html{background:var(--bg);-webkit-text-size-adjust:100%}
body{margin:0;min-height:100vh;font-family:-apple-system,BlinkMacSystemFont,"SF Pro Text",system-ui,Roboto,"Segoe UI",sans-serif;font-size:var(--fs-body);color:var(--text);background:var(--bg);line-height:1.45;padding-bottom:calc(88px + env(safe-area-inset-bottom))}
main{max-width:720px;margin:0 auto;padding:4px 16px 24px}
header{position:sticky;top:0;z-index:5;background:rgba(0,0,0,.88);backdrop-filter:saturate(1.4) blur(18px);-webkit-backdrop-filter:saturate(1.4) blur(18px);padding-top:env(safe-area-inset-top)}
.hd{max-width:720px;margin:0 auto;padding:14px 16px 12px;display:flex;align-items:flex-end;justify-content:space-between;gap:12px}
.hd>div{min-width:0}
h1{margin:0;font-size:var(--fs-title);font-weight:750;letter-spacing:-.025em;line-height:1.1}
.sub{font-size:13px;color:var(--muted);margin-top:4px;overflow-wrap:anywhere}
.pill{display:inline-flex;align-items:center;gap:6px;flex:none;font-size:12px;font-weight:650;padding:5px 10px;border-radius:999px;background:var(--surface2);color:var(--muted);white-space:nowrap;margin-bottom:3px}
.pill::before{content:"";width:6px;height:6px;border-radius:50%;background:currentColor}
.pill.ok{background:var(--green-bg);color:var(--green)}
.pill.err{background:var(--red-bg);color:var(--red)}
.pill.run{background:var(--amber-bg);color:var(--amber)}
h2{font-size:13px;font-weight:600;color:var(--muted);margin:26px 4px 8px}
.hero{margin-top:10px;padding:18px 18px 20px;border-radius:var(--r);background:var(--surface)}
.hero[hidden]{display:none}
.hero .k{display:flex;align-items:center;gap:7px;font-size:11px;font-weight:700;letter-spacing:.12em;text-transform:uppercase;color:var(--accent)}
.hero .k::before{content:"";width:7px;height:7px;border-radius:50%;background:var(--accent);box-shadow:0 0 0 4px var(--accent-bg)}
.hero .n{margin-top:10px;font-size:15px;font-weight:600;color:var(--text2);overflow:hidden;text-overflow:ellipsis;white-space:nowrap}
.hero .v{margin-top:2px;font-size:var(--fs-display);font-weight:700;letter-spacing:-.045em;line-height:1.05;font-variant-numeric:tabular-nums;overflow:hidden;text-overflow:ellipsis;white-space:nowrap}
.hero .v small{margin-left:8px;font-size:18px;font-weight:600;letter-spacing:0;color:var(--muted)}
.grid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:8px;margin-top:8px}
@media(min-width:640px){.grid{grid-template-columns:repeat(3,minmax(0,1fr))}}
.card{position:relative;display:grid;grid-template-columns:auto 1fr;align-items:baseline;column-gap:5px;background:var(--surface);border-radius:var(--r);padding:14px 14px 13px;min-width:0;box-shadow:inset 0 0 0 1px transparent}
.card.on{box-shadow:inset 0 0 0 1.5px var(--accent)}
.card.pick{cursor:pointer}
.lbl{grid-column:1/-1;font-size:var(--fs-cap);font-weight:600;color:var(--muted);overflow:hidden;text-overflow:ellipsis;white-space:nowrap}
.card.on .lbl{padding-right:18px}
.val{margin-top:6px;font-size:28px;font-weight:700;letter-spacing:-.03em;line-height:1.1;font-variant-numeric:tabular-nums;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;min-width:0}
.val.dim{color:var(--faint)}
.unit{font-size:13px;font-weight:600;color:var(--muted);overflow:hidden;text-overflow:ellipsis;white-space:nowrap;min-width:0}
.badge{position:absolute;top:15px;right:14px;width:8px;height:8px;padding:0;border-radius:50%;background:var(--accent);font-size:0;color:transparent;box-shadow:0 0 0 4px var(--accent-bg)}
.raw{grid-column:1/-1;font-size:11px;color:var(--faint);margin-top:8px;font-variant-numeric:tabular-nums}
.cbcard{display:flex;flex-direction:column;align-items:stretch;gap:10px;grid-column:1/-1}
.cbcard .lbl{padding:0}
.cbcard .badge{top:16px}
.cbcard .unit[hidden]{display:none}
.seg{display:grid;grid-template-columns:1fr 1fr;gap:4px;padding:4px;border-radius:var(--r-md);background:var(--bg)}
.seg button{height:48px;border-radius:9px;font-size:17px;font-weight:700;color:var(--muted);font-variant-numeric:tabular-nums}
.seg button.act{background:var(--surface3);color:var(--text);box-shadow:inset 0 0 0 1px var(--line2)}
.seg button:disabled{opacity:1;cursor:default}
.seg button:disabled:not(.act){color:var(--faint)}
.note{background:var(--surface);border-radius:var(--r-md);padding:12px 14px;color:var(--text2);font-size:14px;margin-top:12px}
.note[hidden]{display:none}
.note.warn{background:var(--amber-bg);color:var(--amber)}
.hint{font-size:13px;color:var(--faint);margin:10px 4px 0}
.hint b{color:var(--muted)}
button{font:inherit;color:inherit;cursor:pointer;border:0;background:none}
button:disabled{opacity:.4;cursor:default}
:focus-visible{outline:2px solid var(--accent);outline-offset:2px}
.btn{display:flex;align-items:center;justify-content:center;gap:8px;width:100%;min-height:50px;padding:0 16px;border-radius:var(--r-md);font-size:16px;font-weight:650;background:var(--surface2);color:var(--text)}
.btn.pri{background:var(--accent);color:var(--on-accent)}
.btn.dan{background:var(--red-bg);color:var(--red)}
.btns{display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-top:12px}
.row{display:flex;align-items:center;gap:4px;min-height:58px;background:var(--surface);border-radius:var(--r-md);padding:6px 6px 6px 16px;margin-bottom:8px}
.row span{flex:1;min-width:0;font-size:15px;font-weight:550;line-height:1.3;overflow-wrap:break-word;-webkit-hyphens:auto;hyphens:auto}
.row small{color:var(--faint);font-weight:500;font-size:12px}
.ib{flex:none;display:grid;place-items:center;width:44px;height:44px;border-radius:var(--r-sm);background:var(--surface2);color:var(--text2);font-size:16px}
.ib.del{background:var(--red-bg);color:var(--red)}
.ib.add{background:var(--green-bg);color:var(--green)}
.ib svg{width:18px;height:18px;fill:none;stroke:currentColor;stroke-width:2;stroke-linecap:round;stroke-linejoin:round}
.step{display:grid;grid-template-columns:52px 1fr 52px;gap:8px;margin-top:10px}
.step input{min-width:0;height:52px;text-align:center;font:inherit;font-size:22px;font-weight:700;font-variant-numeric:tabular-nums;color:var(--text);background:var(--surface);border:0;border-radius:var(--r-md)}
.step .ib{width:52px;height:52px;font-size:22px;border-radius:var(--r-md);background:var(--surface)}
.f{background:var(--surface);border-radius:var(--r);padding:16px;margin-bottom:8px}
.top{display:flex;justify-content:space-between;align-items:center;gap:10px}
.code{font-size:22px;font-weight:750;letter-spacing:.01em;font-variant-numeric:tabular-nums}
.obd{font-size:12px;color:var(--accent);margin-left:8px;font-weight:700}
.tag{font-size:12px;font-weight:650;padding:4px 10px;border-radius:999px;background:var(--red-bg);color:var(--red)}
.sp .tag{background:var(--amber-bg);color:var(--amber)}
.ttl{font-size:16px;font-weight:650;margin-top:8px;line-height:1.35}
.txt{color:var(--text2);margin-top:4px;font-size:14px}
.sec{margin-top:12px;padding-top:12px;border-top:1px solid var(--line);font-size:14px;color:var(--text2)}
.sec+.sec{margin-top:10px;padding-top:0;border-top:0}
.sec b{display:block;color:var(--muted);font-size:12px;font-weight:600;margin-bottom:2px}
.unk{margin-top:8px;font-size:13px;color:var(--amber)}
.empty{display:flex;align-items:center;justify-content:center;gap:10px;color:var(--green);background:var(--green-bg);border-radius:var(--r);padding:22px;font-weight:650}
.empty::before{content:"";width:18px;height:18px;flex:none;background:currentColor;-webkit-mask:url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='black' stroke-width='2.4' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpath d='M5 12.5l4.5 4.5L19 7.5'/%3E%3C/svg%3E") center/contain no-repeat;mask:url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='black' stroke-width='2.4' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpath d='M5 12.5l4.5 4.5L19 7.5'/%3E%3C/svg%3E") center/contain no-repeat}
.set{background:var(--surface);border-radius:var(--r);padding:16px;margin-bottom:8px}
.set-h{display:flex;align-items:center;gap:10px}
.set-h label{flex:1;font-size:16px;font-weight:600}
.info{position:relative;flex:none;width:26px;height:26px;border-radius:50%;background:var(--surface2);color:var(--accent);font-size:13px;font-weight:750;font-style:italic;font-family:Georgia,serif}
.info::after{content:"";position:absolute;inset:-9px}
.info[aria-expanded=true]{background:var(--accent);color:var(--on-accent)}
.desc{display:none;font-size:14px;color:var(--text2);background:var(--surface2);border-radius:var(--r-sm);padding:12px 14px;margin-top:12px;line-height:1.5}
.desc.open{display:block}
.desc b{color:var(--text)}
.ctl{display:flex;align-items:center;gap:8px;margin-top:12px}
.ctl input{flex:1;min-width:0;height:48px;text-align:center;font:inherit;font-size:19px;font-weight:700;font-variant-numeric:tabular-nums;color:var(--text);background:var(--bg);border:1px solid var(--line);border-radius:var(--r-sm)}
.ctl input:disabled{color:var(--faint)}
.ctl .ib{width:48px;height:48px;font-size:20px}
.ctl .u{width:24px;color:var(--muted);font-size:14px}
.ctl .sv{flex:none;width:auto;min-height:48px;padding:0 14px;font-size:14px}
.meta{font-size:13px;color:var(--faint);margin-top:10px}
.meta b{color:var(--text2);font-weight:600}
.group{background:var(--surface);border-radius:var(--r);overflow:hidden;margin-bottom:8px}
.group>.set{background:none;border-radius:0;margin:0}
.group>.set+.set{box-shadow:0 -1px 0 var(--line)}
.set.na{opacity:.5}
.list{background:var(--surface);border-radius:var(--r);overflow:hidden}
.list>.row{background:none;border-radius:0;margin:0}
.list>.row+.row{box-shadow:0 -1px 0 var(--line)}
.list>.hint{margin:0;padding:16px}
.svc{display:flex;align-items:center;gap:14px}
.svc>div{flex:1;min-width:0}
.svc .lbl{font-size:13px}
.svc .big{font-size:26px;font-weight:750;letter-spacing:-.02em;margin-top:2px}
.svc .big.due{color:var(--amber)}
.svc .big.okk{color:var(--green)}
.svc .btn{flex:none;width:auto;padding:0 16px}
.modal{position:fixed;inset:0;z-index:20;display:grid;place-items:end center;padding:16px 16px calc(16px + env(safe-area-inset-bottom));background:rgba(0,0,0,.66)}
.modal[hidden]{display:none}
.dlg{width:100%;max-width:420px;background:var(--surface2);border-radius:20px;padding:24px 20px 20px;text-align:center}
.dlg h3{margin:0;font-size:20px;font-weight:720;letter-spacing:-.01em}
.dlg p{margin:10px 0 20px;font-size:15px;color:var(--text2)}
.dlg .btns{margin-top:0}
.dlg .btn:not(.pri){background:var(--surface3)}
.grp{margin-top:20px}
.grp-h{display:flex;justify-content:space-between;align-items:center;gap:10px;margin:0 4px 8px}
.grp-h b{font-size:15px}
.kv{display:flex;justify-content:space-between;gap:12px;padding:12px 0;box-shadow:0 -1px 0 var(--line);font-size:15px}
.kv:first-child{box-shadow:none}
.kv b{font-weight:650;white-space:nowrap;font-variant-numeric:tabular-nums}
.kv b.dim{color:var(--faint);font-weight:500}
.ecu{display:block;width:100%;height:52px;margin-top:10px;padding:0 16px;font:inherit;font-size:16px;font-weight:600;color:var(--text);background:var(--surface);border:0;border-radius:var(--r-md);-webkit-appearance:none;appearance:none;background-image:url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%238f969f' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpath d='M7 10l5 5 5-5'/%3E%3C/svg%3E");background-repeat:no-repeat;background-position:right 14px center;background-size:20px}
.card.sk .lbl,.card.sk .val,.card.sk .unit{color:transparent;background:var(--surface2);border-radius:6px}
.card.sk{overflow:hidden}
.card.sk .lbl{width:55%}
.card.sk .val{width:60px}
.card.sk .unit{width:28px;min-height:12px}
.card.sk::after{content:"";position:absolute;inset:0;transform:translateX(-100%);background:linear-gradient(90deg,transparent,rgba(255,255,255,.045),transparent);animation:sh 1.3s infinite}
@keyframes sh{to{transform:translateX(100%)}}
.toast{position:fixed;left:16px;right:16px;bottom:calc(80px + env(safe-area-inset-bottom));z-index:15;max-width:528px;margin:0 auto;padding:14px 16px;border-radius:var(--r-md);background:var(--surface3);font-size:15px;font-weight:600;box-shadow:0 10px 30px rgba(0,0,0,.6)}
.toast.err{color:var(--red)}
.toast[hidden]{display:none}
.btn,.ib,.card.pick,.seg button{transition:transform .12s ease,background-color .15s,color .15s}
.btn:active:not(:disabled),.ib:active:not(:disabled),.card.pick:active,.seg button:active:not(:disabled){transform:scale(.97)}
nav.tabs{position:fixed;left:0;right:0;bottom:0;z-index:10;background:rgba(0,0,0,.9);backdrop-filter:saturate(1.4) blur(18px);-webkit-backdrop-filter:saturate(1.4) blur(18px);box-shadow:0 -1px 0 var(--line);padding-bottom:env(safe-area-inset-bottom)}
nav.tabs div{max-width:560px;margin:0 auto;display:grid;grid-template-columns:repeat(6,1fr)}
nav.tabs a{display:flex;flex-direction:column;align-items:center;gap:4px;min-height:56px;padding:8px 1px 8px;color:var(--faint);text-decoration:none;font-size:10px;font-weight:600;letter-spacing:-.01em}
nav.tabs a:active{opacity:.6}
nav.tabs a.act{color:var(--text)}
nav.tabs a.act svg{stroke:var(--accent)}
nav.tabs svg{width:24px;height:24px;fill:none;stroke:currentColor;stroke-width:1.8;stroke-linecap:round;stroke-linejoin:round}
@media(prefers-reduced-motion:reduce){*{transition:none!important;animation:none!important}}
)rawliteral";

// App-Infos für "Zum Startbildschirm hinzufügen" (/manifest.json)
const char APP_MANIFEST[] PROGMEM = R"rawliteral({"name":"CodeBlockSwitchT4","short_name":"T4","start_url":"/","scope":"/","display":"standalone","background_color":"#000000","theme_color":"#000000","lang":"de","icons":[{"src":"/icon.png","sizes":"192x192","type":"image/png","purpose":"any maskable"}]})rawliteral";

// Untere Navigation, in jede Seite eingebaut (aktiver Tab per JS)
#define NAV_HTML R"rawliteral(
<nav class="tabs" aria-label="Navigation"><div>
<a href="/" data-p="/"><svg viewBox="0 0 24 24"><path d="M4 14a8 8 0 0 1 16 0"/><path d="M12 14l4-4"/><path d="M4 18h16"/></svg>Live</a>
<a href="/mwb" data-p="/mwb"><svg viewBox="0 0 24 24"><rect x="4" y="4" width="7" height="7" rx="1.5"/><rect x="13" y="4" width="7" height="7" rx="1.5"/><rect x="4" y="13" width="7" height="7" rx="1.5"/><rect x="13" y="13" width="7" height="7" rx="1.5"/></svg>Messwerte</a>
<a href="/faults" data-p="/faults"><svg viewBox="0 0 24 24"><path d="M12 4l9 16H3z"/><path d="M12 10v4"/><path d="M12 17v.5"/></svg>Fehler</a>
<a href="/oled" data-p="/oled"><svg viewBox="0 0 24 24"><rect x="5" y="3" width="14" height="18" rx="2.5"/><rect x="8" y="6" width="8" height="6" rx="1"/><circle cx="12" cy="16.5" r="1.5"/></svg>OLED</a>
<a href="/service" data-p="/service"><svg viewBox="0 0 24 24"><path d="M14.5 6.5a4 4 0 0 0-5.3 5.3L4 17l3 3 5.2-5.2a4 4 0 0 0 5.3-5.3l-2.6 2.6-2.4-.6-.6-2.4z"/></svg>Service</a>
<a href="/settings" data-p="/settings"><svg viewBox="0 0 24 24"><path d="M4 7h10M18 7h2M4 17h4M12 17h8"/><circle cx="16" cy="7" r="2"/><circle cx="10" cy="17" r="2"/></svg>Einstellungen</a>
</div></nav>
<script>document.querySelectorAll('nav.tabs a').forEach(a=>{if(a.dataset.p===location.pathname)a.className='act'})</script>
)rawliteral"

// Steuergeräte-Auswahl für den Fehlerspeicher (laut Autoscan,
// alle über K-Line mit KW1281). Adresse in Hex wie in VCDS.
#define ECU_JS R"rawliteral(
<script>
const ECUS=[['01','Motorelektronik'],['03','Bremse'],['08','Climatronic'],['15','Airbag'],['17','Kombiinstrument'],['19','Gateway']];
let ecu='01';
try{const s=localStorage.getItem('ecu');if(ECUS.some(e=>e[0]===s))ecu=s;}catch(e){}
function ecuName(a){const e=ECUS.find(x=>x[0]===a);return e?e[1]:'Adresse '+a;}
function ecuSelect(onChange){
  const sel=document.getElementById('ecu');
  ECUS.forEach(([a,n])=>{const o=document.createElement('option');o.value=a;o.textContent=a+' · '+n;sel.appendChild(o);});
  sel.value=ecu;
  sel.onchange=()=>{ecu=sel.value;try{localStorage.setItem('ecu',ecu);}catch(e){}onChange();};
}
</script>
)rawliteral"

#define HEAD_HTML(title) R"rawliteral(<!DOCTYPE html>
<html lang="de">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover">
<meta name="theme-color" content="#000000">
<meta name="apple-mobile-web-app-capable" content="yes">
<meta name="mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-status-bar-style" content="black">
<meta name="apple-mobile-web-app-title" content="T4">
<link rel="icon" type="image/png" sizes="192x192" href="/icon.png">
<link rel="apple-touch-icon" href="/icon.png">
<link rel="manifest" href="/manifest.json">
<link rel="stylesheet" href="/app.css?v=)rawliteral" FW_VERSION R"rawliteral(">
<title>)rawliteral" title R"rawliteral(</title>
</head>
)rawliteral"

// =====================================================
// DASHBOARD
// =====================================================
const char INDEX_HTML[] PROGMEM = HEAD_HTML("T4 Live") R"rawliteral(
<body>
<header><div class="hd"><div><h1>Live</h1><div class="sub">Werte aus der OLED-Auswahl</div></div><span class="pill" id="st">…</span></div></header>
<main>
<section class="hero" id="hero" hidden aria-live="polite"><div class="k">Am Gerät</div><div class="n" id="heroN"></div><div class="v" id="heroV"></div></section>
<div class="note warn" id="diag" hidden>Diagnose ist aus – die K-Line ist frei. Zum Einschalten am Gerät im Spannungsbildschirm lange drücken.</div>
<div class="grid" id="grid"><div class="card sk"><div class="lbl">Wert</div><div class="val">00</div><div class="unit">x</div></div><div class="card sk"><div class="lbl">Wert</div><div class="val">00</div><div class="unit">x</div></div><div class="card sk"><div class="lbl">Wert</div><div class="val">00</div><div class="unit">x</div></div><div class="card sk"><div class="lbl">Wert</div><div class="val">00</div><div class="unit">x</div></div></div>
<div class="note warn" id="cbErr" hidden></div>
<p class="hint">Welche Werte hier erscheinen, legst du unter <b>OLED</b> fest. Der blaue Punkt markiert den Wert, der gerade am Gerät angezeigt wird.</p>
</main>
<div class="modal" id="cycle" role="alertdialog" aria-modal="true" aria-labelledby="cycleT" hidden>
  <div class="dlg">
    <h3 id="cycleT">Bitte Zündungswechsel durchführen</h3>
    <p id="cycleP"></p>
    <button class="btn pri" id="cycleOk">Verstanden</button>
  </div>
</div>
)rawliteral" NAV_HTML R"rawliteral(
<script>
const st=document.getElementById('st'),grid=document.getElementById('grid'),diag=document.getElementById('diag');
const $=id=>document.getElementById(id);
const PS={2:'102 PS',3:'138 PS'};
let sig='',coding=0,cbWait=false,cbPosted=0,ackDone=0;

const cbClick=async()=>{
  const to=coding===2?3:2;
  if(!confirm('Auf '+PS[to]+' umschalten?'))return;
  cbWait=true;cbPosted=Infinity;
  $('cbErr').hidden=true;
  document.querySelectorAll('#cb .seg button').forEach(b=>{b.disabled=true;if(!b.classList.contains('act'))b.textContent='Schreibe …';});
  try{
    const r=await fetch('/api/codeblock?to='+to,{method:'POST'});
    const d=await r.json();
    if(!d.ok){cbWait=false;$('cbErr').hidden=false;$('cbErr').textContent=d.msg;}
  }catch(e){cbWait=false;$('cbErr').hidden=false;$('cbErr').textContent='ESP nicht erreichbar';}
  cbPosted=Date.now();
};

$('cycleOk').onclick=()=>{
  ackDone=Infinity;$('cycle').hidden=true;
  fetch('/api/codeblock/ack',{method:'POST'}).catch(()=>{}).finally(()=>{ackDone=Date.now();});
};

function showCb(d,t0){
  // Erst Antworten auswerten, die nach dem Schreibauftrag angefragt wurden
  if(cbWait&&t0>=cbPosted)cbWait=false;
  coding=d.coding;
  const known=coding===2||coding===3;
  const shown=!!$('cb');
  if(shown){
    $('cbPs').hidden=known;
    $('cbPs').textContent=coding?'Unbekannte Codierung ('+coding+')':'Noch nicht gelesen';
    $('cb').classList.toggle('on',d.cb);
    $('cbBadge').hidden=!d.cb;
    document.querySelectorAll('#cb .seg button').forEach(b=>{
      const c=+b.dataset.c,cur=c===coding;
      b.classList.toggle('act',cur);b.setAttribute('aria-pressed',cur);
      b.disabled=cbWait||!known||!d.diag||cur;
      b.textContent=(cbWait&&!cur)?'Schreibe …':PS[c];
    });
  }
  if(!cbWait){$('cbErr').hidden=!shown||!d.cbErr;$('cbErr').textContent=d.cbErr;}
  if(t0>=ackDone){
    $('cycle').hidden=!d.cbCycle;
    if(d.cbCycle)$('cycleP').textContent=(known?PS[coding]:'Codeblock '+coding)+' wurde geschrieben. Zündung aus- und wieder einschalten, damit die Änderung wirksam wird.';
  }
}

function build(items){
  grid.innerHTML='';
  items.forEach(it=>{
    const c=document.createElement('div');
    if(it.id===6){
      c.className='card cbcard';c.id='cb';
      c.innerHTML='<div class="lbl">Codeblock · Leistung</div><span class="badge" id="cbBadge" hidden>OLED</span><div class="seg" role="group" aria-label="Codeblock"><button data-c="2" disabled>102 PS</button><button data-c="3" disabled>138 PS</button></div><div class="unit" id="cbPs" hidden></div>';
      c.querySelectorAll('.seg button').forEach(b=>b.onclick=()=>{if(+b.dataset.c!==coding)cbClick();});
    }else{
      c.className='card';c.id='c'+it.id;
      c.innerHTML='<div class="lbl"></div><div class="val">-</div><div class="unit"></div><span class="badge" hidden>OLED</span>';
      c.querySelector('.lbl').textContent=it.id>=10?'★ '+it.n:it.n;
    }
    grid.appendChild(c);
  });
}

async function upd(){
  try{
    const t0=Date.now();
    const d=await (await fetch('/api/live',{cache:'no-store'})).json();
    const s=d.items.map(i=>i.id+i.n).join('|');
    if(s!==sig){sig=s;build(d.items);}
    showCb(d,t0);

    d.items.forEach(it=>{
      if(it.id===6)return;
      const c=document.getElementById('c'+it.id);
      const ok=!it.k||d.connected;
      const v=c.querySelector('.val');
      v.textContent=ok?it.v:'-';
      v.className='val'+(ok&&it.v!=='-'?'':' dim');
      c.querySelector('.unit').textContent=it.u||' ';
      const on=!d.cb&&it.id===d.cur;
      c.classList.toggle('on',on);
      c.querySelector('.badge').hidden=!on;
    });

    // Großanzeige: was gerade am Gerät angezeigt wird
    const cur=d.items.find(it=>(d.cb?it.id===6:it.id===d.cur));
    const hero=$('hero');
    if(cur){
      hero.hidden=false;
      $('heroN').textContent=cur.id>=10?'★ '+cur.n:cur.n;
      const hv=$('heroV');hv.textContent='';
      if(cur.id===6){hv.textContent=PS[coding]||'-';}
      else{
        const ok=!cur.k||d.connected;
        hv.textContent=ok?cur.v:'-';
        if(cur.u){const u=document.createElement('small');u.textContent=cur.u;hv.appendChild(u);}
      }
    }else hero.hidden=true;

    diag.hidden=d.diag;
    if(!d.diag){st.textContent='Diagnose aus';st.className='pill run';}
    else{st.textContent=d.connected?'MSG verbunden':'MSG getrennt';st.className='pill '+(d.connected?'ok':'err');}
  }catch(e){st.textContent='ESP offline';st.className='pill err';}
  setTimeout(upd,500);
}
upd();
</script>
</body>
</html>
)rawliteral";

// =====================================================
// MESSWERTEBLÖCKE
// =====================================================
const char MWB_HTML[] PROGMEM = HEAD_HTML("Messwerteblöcke") R"rawliteral(
<body>
<header><div class="hd"><div><h1>Messwerte</h1><div class="sub">Wert antippen, um ihn als ★ aufs OLED zu legen</div></div><span class="pill" id="st">…</span></div></header>
<main>
<div class="step">
  <button class="ib" id="prev" aria-label="Vorheriger Block">&minus;</button>
  <input id="grp" type="number" min="1" max="255" inputmode="numeric" aria-label="Blocknummer">
  <button class="ib" id="next" aria-label="Nächster Block">+</button>
</div>
<div class="note" id="msg"></div>
<div class="grid" id="grid"><div class="card sk"><div class="lbl">Wert</div><div class="val">00</div><div class="unit">x</div></div><div class="card sk"><div class="lbl">Wert</div><div class="val">00</div><div class="unit">x</div></div><div class="card sk"><div class="lbl">Wert</div><div class="val">00</div><div class="unit">x</div></div><div class="card sk"><div class="lbl">Wert</div><div class="val">00</div><div class="unit">x</div></div></div>
</main>
<div class="toast" id="toast" role="status" aria-live="polite" hidden></div>
)rawliteral" NAV_HTML R"rawliteral(
<script>
const st=document.getElementById('st'),grp=document.getElementById('grp'),grid=document.getElementById('grid'),msg=document.getElementById('msg');
const SK='<div class="card sk"><div class="lbl">Wert</div><div class="val">00</div><div class="unit">x</div></div>';
let g=1,toastT=0;
try{g=parseInt(localStorage.getItem('mwbGroup'))||1;}catch(e){}
function toast(t,cls){const e=document.getElementById('toast');e.textContent=t;e.className='toast '+(cls||'');e.hidden=false;clearTimeout(toastT);toastT=setTimeout(()=>e.hidden=true,3500);}
grp.value=g;

function setG(v){
  v=Math.max(1,Math.min(255,parseInt(v)||1));
  g=v;grp.value=v;
  try{localStorage.setItem('mwbGroup',v);}catch(e){}
  grid.innerHTML=SK.repeat(4);
  msg.textContent='Lade Block '+v+' …';
}
document.getElementById('prev').onclick=()=>setG(g-1);
document.getElementById('next').onclick=()=>setG(g+1);
grp.onchange=()=>setG(grp.value);

function card(i,f){
  const c=document.createElement('div');
  c.className='card pick';
  const mk=(cls,txt)=>{const e=document.createElement('div');e.className=cls;e.textContent=txt;c.appendChild(e);};
  const named=f.n&&f.n!=='-';
  mk('lbl',named?f.n:'Feld '+(i+1));
  mk('val',f.v);
  mk('unit',f.u||' ');
  mk('raw','Feld '+(i+1)+' · K='+f.k+' a='+f.a+' b='+f.b);
  c.onclick=()=>pick(i,f);
  return c;
}

async function pick(i,f){
  const title=f.n&&f.n!=='-'?f.n:'MWB '+g+' Feld '+(i+1);
  const unit=(f.u||'').substring(0,9);
  if(!confirm('„'+title+'“ als eigenen Messwert aufs OLED legen?'))return;
  try{
    const d=await (await fetch('/api/oled/custom?g='+g+'&f='+(i+1)+'&title='+encodeURIComponent(title)+'&unit='+encodeURIComponent(unit),{method:'POST'})).json();
    toast(d.ok?'★ '+title+' liegt jetzt auf dem OLED':d.msg,d.ok?'ok':'err');
  }catch(e){toast('ESP nicht erreichbar','err');}
}

async function upd(){
  try{
    const d=await (await fetch('/api/mwb?group='+g,{cache:'no-store'})).json();
    st.textContent=d.connected?'MSG verbunden':'MSG getrennt';
    st.className='pill '+(d.connected?'ok':'err');
    if(d.group===g&&d.dataGroup===g&&d.fields.length>0){
      grid.innerHTML='';
      d.fields.forEach((f,i)=>grid.appendChild(card(i,f)));
      msg.textContent='Block '+g+(d.title?' · '+d.title:'')+(d.cond?' ('+d.cond+')':'');
    }else if(d.error&&d.group===g){
      msg.textContent='Block '+g+' konnte nicht gelesen werden.';
    }else if(!d.connected){
      msg.textContent='Warte auf Verbindung zum MSG …';
    }
  }catch(e){st.textContent='ESP offline';st.className='pill err';}
  setTimeout(upd,500);
}
msg.textContent='Lade Block '+g+' …';
upd();
</script>
</body>
</html>
)rawliteral";

// =====================================================
// FEHLERSPEICHER
// =====================================================
const char FAULT_HTML[] PROGMEM = HEAD_HTML("Fehlerspeicher") R"rawliteral(
<body>
<header><div class="hd"><div><h1>Fehler</h1><div class="sub" id="sub">Motorelektronik (Adresse 01)</div></div><span class="pill" id="st">…</span></div></header>
<main>
<select id="ecu" class="ecu" aria-label="Steuergerät"></select>
<div class="btns">
  <button class="btn pri" id="rb">Fehler lesen</button>
  <button class="btn dan" id="cb">Fehler löschen</button>
</div>
<div class="note" id="msg">Noch nicht gelesen</div>
<button class="btn" id="dl" style="margin-top:10px" hidden>Bericht herunterladen (HTML)</button>
<h2>Einträge</h2>
<div id="list"></div>
</main>
)rawliteral" NAV_HTML ECU_JS R"rawliteral(
<script>
const st=document.getElementById('st'),msg=document.getElementById('msg'),list=document.getElementById('list'),rb=document.getElementById('rb'),cb=document.getElementById('cb');
const sub=document.getElementById('sub'),dl=document.getElementById('dl');
const ALL='ALL';
const sleep=ms=>new Promise(r=>setTimeout(r,ms));
let scanning=false,results=[],scanTime=null;
// Letztes Ergebnis bei einem einzelnen Steuergerät (für den Bericht)
let single=null,singleTime=null,wasRunning=false;

ecuSelect(()=>{
  list.innerHTML='';
  if(ecu===ALL)renderAll();
  else{msg.textContent='Noch nicht gelesen';dl.hidden=true;}
});
// Zusätzlicher Eintrag: alle Steuergeräte nacheinander auslesen
(function(){
  const sel=document.getElementById('ecu');
  const o=document.createElement('option');o.value=ALL;o.textContent='Alle Steuergeräte';sel.appendChild(o);
  try{if(localStorage.getItem('ecu')===ALL){ecu=ALL;sel.value=ALL;}}catch(e){}
})();

function btn(dis){rb.disabled=dis;cb.disabled=dis||ecu===ALL;}

async function cmd(a){
  if(ecu===ALL){if(a==='read')scanAll();return;}
  if(a==='clear'&&!confirm('Fehlerspeicher von '+ecuName(ecu)+' wirklich löschen?'))return;
  btn(true);
  msg.textContent=a==='read'?'Lese Fehlerspeicher …':'Lösche Fehlerspeicher …';
  try{await fetch('/api/faults/'+a+'?addr='+ecu,{method:'POST',cache:'no-store'});}
  catch(e){msg.textContent='Anforderung fehlgeschlagen';btn(false);}
}
rb.onclick=()=>cmd('read');
cb.onclick=()=>cmd('clear');

function card(f){
  const c=document.createElement('div');
  c.className='f'+(f.sporadic?' sp':'');
  const top=document.createElement('div');top.className='top';
  const left=document.createElement('div');
  const code=document.createElement('span');code.className='code';code.textContent=f.code;left.appendChild(code);
  if(f.known){const o=document.createElement('span');o.className='obd';o.textContent=f.obd;left.appendChild(o);}
  const tag=document.createElement('div');tag.className='tag';tag.textContent=f.sporadic?'sporadisch':'statisch';
  top.appendChild(left);top.appendChild(tag);c.appendChild(top);
  const add=(cls,txt)=>{const e=document.createElement('div');e.className=cls;e.textContent=txt;c.appendChild(e);};
  const sec=(label,txt)=>{const e=document.createElement('div');e.className='sec';const b=document.createElement('b');b.textContent=label;e.appendChild(b);e.appendChild(document.createTextNode(txt));c.appendChild(e);};
  if(f.known){add('ttl',f.title);if(f.text)add('txt',f.text);sec('Ursache',f.cause);sec('Auswirkung',f.effect);}
  else{if(f.text)add('txt',f.text);add('unk','Fehlercode nicht in der Tabelle hinterlegt');}
  add('raw','Fehlerort 0x'+f.hex+' · Fehlerart 0x'+f.typeHex);
  return c;
}

// ---------- Alle Steuergeräte ----------

// Ein Steuergerät lesen und auf das Ergebnis warten
async function readOne(a){
  for(let t=0;t<20;t++){
    try{const r=await fetch('/api/faults/read?addr='+a,{method:'POST',cache:'no-store'});if(r.status!==409)break;}catch(e){}
    await sleep(700);
  }
  for(let i=0;i<150;i++){
    await sleep(600);
    try{
      const d=await (await fetch('/api/faults?addr='+a,{cache:'no-store'})).json();
      if(!d.running&&d.addr===a)return d;
    }catch(e){}
  }
  return {addr:a,valid:false,error:true,status:'Keine Antwort (Zeitüberschreitung)',faults:[],ident:''};
}

function summary(items){
  const total=items.reduce((s,r)=>s+(r.d.valid?r.d.faults.length:0),0);
  const bad=items.filter(r=>!r.d.valid).length;
  if(items.length===1)return bad?'nicht erreichbar':total+' Fehler';
  return total+' Fehler in '+items.length+' Steuergeräten'+(bad?', '+bad+' nicht erreichbar':'');
}

function renderAll(){
  list.innerHTML='';msg.hidden=false;
  sub.textContent='Alle Steuergeräte ('+ECUS.length+')';
  if(!results.length){
    if(!scanning)msg.textContent='Liest alle '+ECUS.length+' Steuergeräte nacheinander. Das erste Mal kann es einige Minuten dauern.';
    dl.hidden=true;return;
  }
  results.forEach(r=>{
    const g=document.createElement('div');g.className='grp';
    const h=document.createElement('div');h.className='grp-h';
    const b=document.createElement('b');b.textContent=r.a+' · '+r.n;h.appendChild(b);
    const p=document.createElement('span');
    const n=r.d.valid?r.d.faults.length:-1;
    p.className='pill '+(n<0?'err':(n?'run':'ok'));
    p.textContent=n<0?'nicht erreichbar':(n?n+' Fehler':'kein Fehler');
    h.appendChild(p);g.appendChild(h);
    if(r.d.ident){const i=document.createElement('div');i.className='meta';i.style.margin='-4px 2px 8px';i.textContent=r.d.ident;g.appendChild(i);}
    if(n<0){const e=document.createElement('div');e.className='note warn';e.style.marginTop='0';e.textContent=r.d.status;g.appendChild(e);}
    else r.d.faults.forEach(f=>g.appendChild(card(f)));
    list.appendChild(g);
  });
  if(!scanning){msg.textContent='Fertig: '+summary(results);dl.hidden=false;}
}

async function scanAll(){
  scanning=true;results=[];scanTime=null;btn(true);dl.hidden=true;list.innerHTML='';
  st.textContent='läuft …';st.className='pill run';
  for(let i=0;i<ECUS.length;i++){
    const [a,n]=ECUS[i];
    msg.textContent='Lese '+a+' · '+n+' ('+(i+1)+'/'+ECUS.length+') …';
    const d=await readOne(a);
    results.push({a,n,d});
    renderAll();
    msg.textContent=i+1<ECUS.length?'Lese weiter …':msg.textContent;
  }
  scanning=false;scanTime=new Date();
  renderAll();
  st.textContent='Fertig';st.className='pill ok';
  btn(false);
}

// ---------- HTML-Bericht ----------

function esc(s){return String(s==null?'':s).replace(/[&<>"]/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;'}[c]));}

// Bericht als eigenständige HTML-Datei (hell, druckbar)
// items: [{a,n,d}], all: Gesamtauszug oder einzelnes Steuergerät
function report(items,t,all,icon){
  const z=n=>String(n).padStart(2,'0');
  const day=t.toLocaleDateString('de-DE',{weekday:'long',day:'numeric',month:'long',year:'numeric'});
  const time=z(t.getHours())+':'+z(t.getMinutes())+':'+z(t.getSeconds());
  const iso=t.getFullYear()+'-'+z(t.getMonth()+1)+'-'+z(t.getDate())+' '+time;
  const title=all?'Gesamtauszug':items[0].a+' · '+items[0].n;
  const fw=(items.find(r=>r.d.fw)||{d:{}}).d.fw||'';
  const total=items.reduce((s,r)=>s+(r.d.valid?r.d.faults.length:0),0);
  const bad=items.filter(r=>!r.d.valid).length;
  const clean=items.filter(r=>r.d.valid&&!r.d.faults.length).length;

  const badge=r=>!r.d.valid?'<span class="b na">nicht erreichbar</span>'
    :(r.d.faults.length?`<span class="b err">${r.d.faults.length} Fehler</span>`:'<span class="b ok">kein Fehler</span>');

  const fault=f=>`<div class="f${f.sporadic?' sp':''}">
<div class="fh"><span class="code">${esc(f.code)}</span>${f.known&&f.obd?`<span class="obd">${esc(f.obd)}</span>`:''}<span class="b ${f.sporadic?'warn':'err'}">${f.sporadic?'sporadisch':'statisch'}</span></div>
<div class="ft">${esc(f.known?f.title:'Fehlercode nicht in der Tabelle hinterlegt')}</div>
<div class="fa">${f.text?esc(f.text)+' · ':''}Fehlerart ${parseInt(f.typeHex,16)&127} (0x${esc(f.typeHex)}) · Fehlerort 0x${esc(f.hex)}</div>
${f.known?`<div class="ce"><div><span>Ursache</span>${esc(f.cause)}</div><div><span>Auswirkung</span>${esc(f.effect)}</div></div>`:''}
</div>`;

  const ecu=r=>`<section class="ecu">
<div class="eh"><span class="adr">${esc(r.a)}</span><div class="en"><b>${esc(r.n)}</b>${r.d.ident?`<code>${esc(r.d.ident)}</code>`:''}</div>${badge(r)}</div>
${!r.d.valid?`<p class="msg">${esc(r.d.status||'Keine Verbindung')}</p>`
  :(r.d.faults.length?r.d.faults.map(fault).join(''):'<p class="msg ok">Im Fehlerspeicher ist kein Fehler eingetragen.</p>')}
</section>`;

  const overview=all?`<table><thead><tr><th>Adresse</th><th>Steuergerät</th><th>Ergebnis</th></tr></thead><tbody>
${items.map(r=>`<tr><td><span class="adr s">${esc(r.a)}</span></td><td>${esc(r.n)}</td><td>${badge(r)}</td></tr>`).join('')}
</tbody></table>`:'';

  const css=`*{box-sizing:border-box}
body{margin:0;background:#f3f5f8;color:#1b2430;font:15px/1.5 -apple-system,"Segoe UI",Roboto,Helvetica,Arial,sans-serif}
.page{max-width:860px;margin:0 auto;padding:28px 18px 40px}
.top{display:flex;justify-content:space-between;align-items:flex-start;gap:18px;flex-wrap:wrap;background:#0d1520;color:#fff;border-radius:16px;padding:22px 24px}
.brand{display:flex;align-items:center;gap:14px}.brand img{width:52px;height:52px;border-radius:12px}
.app{font-size:12px;letter-spacing:.12em;text-transform:uppercase;color:#8fb8dc}
h1{margin:2px 0 0;font-size:24px;letter-spacing:-.01em}
.stamp{text-align:right;margin-left:auto}.stamp span{display:block;font-size:12px;letter-spacing:.08em;text-transform:uppercase;color:#8fb8dc}
.stamp b{display:block;font-size:16px}.stamp .tm{font-size:22px;font-variant-numeric:tabular-nums}
.tiles{display:grid;grid-template-columns:repeat(4,1fr);gap:10px;margin:16px 0}
.tile{background:#fff;border:1px solid #dfe4ea;border-radius:12px;padding:12px 14px}
.tile span{display:block;font-size:12px;color:#5b6676}.tile b{font-size:24px;font-variant-numeric:tabular-nums}
.tile.err b{color:#c62828}.tile.ok b{color:#1a7f37}.tile.na b{color:#8a5a00}
table{width:100%;border-collapse:collapse;background:#fff;border:1px solid #dfe4ea;border-radius:12px;overflow:hidden;margin-bottom:16px}
th,td{text-align:left;padding:9px 14px;border-bottom:1px solid #edf0f3;font-size:14px}th{font-size:12px;color:#5b6676;text-transform:uppercase;letter-spacing:.06em;background:#f8f9fb}
tr:last-child td{border-bottom:0}
.ecu{background:#fff;border:1px solid #dfe4ea;border-radius:14px;padding:16px 18px;margin-bottom:12px;break-inside:avoid}
.eh{display:flex;align-items:center;gap:12px}.en{flex:1;min-width:0}.en b{display:block;font-size:17px}
.en code{font:12px ui-monospace,Menlo,Consolas,monospace;color:#5b6676}
.adr{display:inline-grid;place-items:center;min-width:42px;height:42px;border-radius:10px;background:#e8f1fb;color:#0b5cad;font:700 16px ui-monospace,Menlo,Consolas,monospace}
.adr.s{min-width:34px;height:28px;font-size:13px;border-radius:7px}
.b{display:inline-block;white-space:nowrap;font-size:12px;font-weight:700;padding:3px 10px;border-radius:999px}
.b.ok{background:#e6f4ea;color:#1a7f37}.b.err{background:#fdecec;color:#c62828}.b.warn{background:#fff4dc;color:#8a5a00}.b.na{background:#eef0f3;color:#5b6676}
.msg{margin:12px 0 0;color:#5b6676}.msg.ok{color:#1a7f37}
.f{margin-top:12px;border:1px solid #f1d3d3;border-left:4px solid #c62828;border-radius:10px;padding:12px 14px;background:#fffafa;break-inside:avoid}
.f.sp{border-color:#f0e0bb;border-left-color:#d49100;background:#fffcf4}
.fh{display:flex;align-items:center;gap:8px}.code{font:700 20px ui-monospace,Menlo,Consolas,monospace}
.obd{font:600 13px ui-monospace,Menlo,Consolas,monospace;color:#0b5cad}.fh .b{margin-left:auto}
.ft{font-weight:650;margin-top:4px}.fa{font-size:13px;color:#5b6676}
.ce{display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-top:10px}.ce div{font-size:14px}
.ce span{display:block;font-size:11px;font-weight:700;letter-spacing:.08em;text-transform:uppercase;color:#5b6676}
footer{margin-top:22px;font-size:12px;color:#7a8594;text-align:center}
@media(max-width:600px){.tiles{grid-template-columns:repeat(2,1fr)}.ce{grid-template-columns:1fr}.stamp{text-align:left;margin-left:0}}
@media print{body{background:#fff}.page{padding:0}.top{-webkit-print-color-adjust:exact;print-color-adjust:exact}}`;

  return `<!DOCTYPE html><html lang="de"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Fehlerspeicher – ${esc(title)} – ${esc(iso)}</title><style>${css}</style></head><body><div class="page">
<div class="top"><div class="brand">${icon?`<img src="${icon}" alt="">`:''}<div><div class="app">CodeBlockSwitchT4 · Fehlerspeicher</div><h1>${esc(title)}</h1></div></div>
<div class="stamp"><span>Ausgelesen am</span><b>${esc(day)}</b><b class="tm">${time} Uhr</b></div></div>
<div class="tiles"><div class="tile"><span>Steuergeräte</span><b>${items.length}</b></div><div class="tile ${total?'err':'ok'}"><span>Fehler</span><b>${total}</b></div><div class="tile ok"><span>ohne Fehler</span><b>${clean}</b></div><div class="tile ${bad?'na':''}"><span>nicht erreichbar</span><b>${bad}</b></div></div>
${overview}
${items.map(ecu).join('')}
<footer>Erstellt mit CodeBlockSwitchT4${fw?' · Firmware '+esc(fw):''} · Zeitstempel ${esc(iso)}</footer>
</div></body></html>`;
}

// App-Icon als Data-URL für den Bericht (fehlt es, ohne Icon)
async function iconData(){
  try{
    const b=await (await fetch('/icon.png')).blob();
    return await new Promise(res=>{const r=new FileReader();r.onload=()=>res(r.result);r.onerror=()=>res('');r.readAsDataURL(b);});
  }catch(e){return '';}
}

dl.onclick=async()=>{
  const all=ecu===ALL;
  if(!all&&!single)return;
  const items=all?results:[single];
  const t=(all?scanTime:singleTime)||new Date(),z=n=>String(n).padStart(2,'0');
  // Dateiname: Gesamtauszug oder Adresse + Steuergerät
  const what=all?'Gesamtauszug':single.a+'_'+single.n.replace(/[^A-Za-z0-9ÄÖÜäöüß-]+/g,'_').replace(/_+$/,'');
  const name='Fehlerspeicher_'+what+'_'+t.getFullYear()+'-'+z(t.getMonth()+1)+'-'+z(t.getDate())+'_'+z(t.getHours())+'-'+z(t.getMinutes())+'.html';
  const html=report(items,t,all,await iconData());
  const u=URL.createObjectURL(new Blob([html],{type:'text/html'}));
  const a=document.createElement('a');a.href=u;a.download=name;document.body.appendChild(a);a.click();a.remove();
  setTimeout(()=>URL.revokeObjectURL(u),10000);
};

// ---------- Einzelnes Steuergerät ----------

async function upd(){
  if(ecu===ALL){
    if(!scanning&&!results.length){st.textContent='Bereit';st.className='pill';btn(false);renderAll();}
    setTimeout(upd,700);return;
  }
  try{
    const a=ecu;
    const d=await (await fetch('/api/faults?addr='+a,{cache:'no-store'})).json();
    if(a!==ecu){setTimeout(upd,50);return;}
    // Ergebnis gehört zum gewählten Steuergerät?
    const mine=d.addr===a;
    sub.textContent=ecuName(a)+' (Adresse '+a+')'+(mine&&d.ident?' · '+d.ident:'');
    msg.textContent=(mine||d.running)?d.status:'Noch nicht gelesen';
    msg.hidden=mine&&!d.running&&d.valid&&d.faults.length===0;
    if(d.running){st.textContent='läuft …';st.className='pill run';btn(true);}
    else{
      const err=mine&&d.error,ok=mine&&d.valid;
      st.textContent=err?'Fehler':(ok?'Bereit':'Nicht gelesen');
      st.className='pill'+(err?' err':(ok?' ok':''));
      btn(false);
    }
    // Bericht für dieses Steuergerät anbieten, sobald ein Ergebnis da ist
    if(mine&&!d.running&&(d.valid||d.error)){
      if(wasRunning||!single||single.a!==a)singleTime=new Date();
      single={a,n:ecuName(a),d};
      dl.hidden=false;
    }else dl.hidden=true;
    wasRunning=d.running;
    list.innerHTML='';
    if(!mine){}
    else if(d.valid&&d.faults.length===0){
      const e=document.createElement('div');e.className='empty';e.textContent='Kein Fehler erkannt';list.appendChild(e);
    }else{d.faults.forEach(f=>list.appendChild(card(f)));}
  }catch(e){st.textContent='ESP offline';st.className='pill err';}
  setTimeout(upd,700);
}
upd();
</script>
</body>
</html>
)rawliteral";

// =====================================================
// OLED-KONFIGURATION
// =====================================================
const char OLED_HTML[] PROGMEM = HEAD_HTML("OLED-Anzeige") R"rawliteral(
<body>
<header><div class="hd"><div><h1>OLED</h1><div class="sub">Bildschirme, Reihenfolge, eigene Werte</div></div><span class="pill" id="st">…</span></div></header>
<main>
<h2>Reihenfolge (Taster)</h2>
<div class="list" id="act"></div>
<p class="hint">Erster Eintrag = Startbildschirm. Diese Werte zeigt auch die Live-Seite.</p>

<h2>Nicht angezeigt</h2>
<div class="list" id="off"></div>

<h2>Eigene Messwerte</h2>
<div class="list" id="cus"></div>
<p class="hint">Hinzufügen: unter <b>Messwerte</b> eine Karte antippen.</p>

<button class="btn pri" id="sv" style="margin-top:22px">Reihenfolge speichern</button>
</main>
)rawliteral" NAV_HTML R"rawliteral(
<script>
const st=document.getElementById('st');
const BASE={0:'Spannung',2:'Ladedruck',3:'Verbrauch',4:'Durchschnitt',6:'Codeblock'};
let list=[],custom=[],units=[];

function cname(c){return c.title||('MWB '+c.g+' Feld '+c.f);}
function name(id){
  if(id>=10){const c=custom[id-10];if(!c||!c.g)return '?';return '★ '+cname(c)+(c.unit?' ['+c.unit+']':'');}
  if(id===6)return BASE[6];
  return (BASE[id]||'?')+' ['+(units[id]||'')+']';
}
function avail(){const a=[0,2,3,4,6];custom.forEach((c,i)=>{if(c.g)a.push(10+i);});return a;}

const IC={edit:'<path d="M4 20h4L19 9l-4-4L4 16z"/><path d="M14 6l4 4"/>',up:'<path d="M6 15l6-6 6 6"/>',down:'<path d="M6 9l6 6 6-6"/>',hide:'<path d="M6 6l12 12M18 6L6 18"/>',add:'<path d="M12 5v14M5 12h14"/>',del:'<path d="M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13"/>'};
function row(txt,btns,sub){
  const r=document.createElement('div');r.className='row';
  const s=document.createElement('span');s.textContent=txt;
  if(sub){const m=document.createElement('small');m.textContent='  '+sub;s.appendChild(m);}
  r.appendChild(s);
  btns.forEach(([t,f,cls,lbl])=>{const b=document.createElement('button');b.className='ib'+(cls?' '+cls:'');b.innerHTML='<svg viewBox="0 0 24 24" aria-hidden="true">'+IC[t]+'</svg>';b.onclick=f;if(lbl)b.setAttribute('aria-label',lbl);r.appendChild(b);});
  return r;
}
function changed(){st.textContent='Nicht gespeichert';st.className='pill run';draw();}
function move(i,d){const j=i+d;if(j<0||j>=list.length)return;[list[i],list[j]]=[list[j],list[i]];changed();}
function hide(i){if(list.length>1){list.splice(i,1);changed();}}

// Der Codeblock hat keine einstellbare Einheit
function editBtn(id){return id===6?[]:[['edit',()=>edit(id),'','Einheit ändern']];}

function draw(){
  const act=document.getElementById('act'),off=document.getElementById('off'),cus=document.getElementById('cus');
  act.innerHTML='';off.innerHTML='';cus.innerHTML='';
  list.forEach((id,i)=>act.appendChild(row((i+1)+'. '+name(id),[
    ...editBtn(id),['up',()=>move(i,-1),'','Nach oben'],['down',()=>move(i,1),'','Nach unten'],['hide',()=>hide(i),'','Ausblenden']])));
  const o=avail().filter(id=>!list.includes(id));
  o.forEach(id=>off.appendChild(row(name(id),[...editBtn(id),['add',()=>{list.push(id);changed();},'add','Anzeigen']])));
  if(!o.length){const h=document.createElement('p');h.className='hint';h.textContent='Alle Bildschirme werden angezeigt.';off.appendChild(h);}
  let any=false;
  custom.forEach((c,i)=>{if(!c.g)return;any=true;
    cus.appendChild(row('★ '+cname(c)+(c.unit?' ['+c.unit+']':''),[['edit',()=>edit(10+i),'','Einheit ändern'],['del',()=>del(i),'del','Löschen']],'MWB '+c.g+' / '+c.f));});
  if(!any){const h=document.createElement('p');h.className='hint';h.textContent='Keine eigenen Messwerte angelegt.';cus.appendChild(h);}
}

async function load(){
  try{
    const d=await (await fetch('/api/oled',{cache:'no-store'})).json();
    list=d.list;custom=d.custom;units=d.units||[];
    st.textContent='Geladen';st.className='pill ok';draw();
  }catch(e){st.textContent='ESP offline';st.className='pill err';}
}

async function edit(id){
  const cur=id>=10?(custom[id-10].unit||''):(units[id]||'');
  const n=prompt('Einheit / Bezeichnung auf dem OLED\n(max. 9 Zeichen, ohne Umlaute, leer = Standard):',cur);
  if(n===null)return;
  try{
    const d=await (await fetch('/api/oled/unit?id='+id+'&n='+encodeURIComponent(n),{method:'POST'})).json();
    if(!d.ok){st.textContent='Fehler';st.className='pill err';return;}
    if(id>=10)custom[id-10].unit=d.n;else units[id]=d.n;
    st.textContent='Einheit gespeichert';st.className='pill ok';draw();
  }catch(e){st.textContent='ESP offline';st.className='pill err';}
}

async function del(i){
  if(!confirm('Eigenen Messwert „'+cname(custom[i])+'“ endgültig löschen?'))return;
  try{
    const d=await (await fetch('/api/oled/delete?slot='+i,{method:'POST'})).json();
    if(!d.ok){st.textContent='Fehler';st.className='pill err';return;}
    custom[i]={g:0,f:0,title:'',unit:''};
    list=list.filter(id=>id!==10+i);if(!list.length)list=[0];
    st.textContent='Gelöscht';st.className='pill ok';draw();
  }catch(e){st.textContent='ESP offline';st.className='pill err';}
}

document.getElementById('sv').onclick=async()=>{
  try{
    const r=await fetch('/api/oled/save?list='+list.join(','),{method:'POST'});
    st.textContent=r.ok?'Gespeichert':'Fehler';st.className='pill '+(r.ok?'ok':'err');
  }catch(e){st.textContent='ESP offline';st.className='pill err';}
};
load();
</script>
</body>
</html>
)rawliteral";

// =====================================================
// EINSTELLUNGEN
// =====================================================
const char SETTINGS_HTML[] PROGMEM = HEAD_HTML("Einstellungen") R"rawliteral(
<body>
<header><div class="hd"><div><h1>Einstellungen</h1><div class="sub">Wird im Gerät gespeichert</div></div><span class="pill" id="st">…</span></div></header>
<main>
<h2>Taster</h2>

<div class="group">
<div class="set">
  <div class="set-h"><label for="lp">Langer Druck</label><button class="info" aria-expanded="false" aria-controls="d-lp" aria-label="Info zu Langer Druck">i</button></div>
  <div class="desc" id="d-lp">So lange musst du den Knopf <b>im Codeblock-Bildschirm</b> halten, damit die Codierung zwischen 2 (102 PS) und 3 (138 PS) umgeschaltet wird. Ein Druck, der kürzer ist, zählt als kurzer Druck und schaltet zum nächsten Bildschirm.<br><br>Länger = weniger Gefahr, versehentlich umzucodieren. Bereich 1,0–10,0 s.</div>
  <div class="ctl"><button class="ib" data-t="lp" data-s="-0.5" aria-label="Weniger">&minus;</button><input id="lp" type="number" step="0.5" min="1" max="10" inputmode="decimal"><button class="ib" data-t="lp" data-s="0.5" aria-label="Mehr">+</button><span class="u">s</span></div>
  <div class="meta">Standard: <b id="df-lp">-</b></div>
</div>

<div class="set">
  <div class="set-h"><label for="dp">Diagnose aus / an</label><button class="info" aria-expanded="false" aria-controls="d-dp" aria-label="Info zu Diagnose aus / an">i</button></div>
  <div class="desc" id="d-dp">So lange musst du den Knopf <b>im Spannungsbildschirm</b> halten, um die Diagnoseverbindung zu trennen. Am OLED steht dann „Diag aus“ und die K-Line ist frei, z.&nbsp;B. für VCDS. Das bleibt auch nach einem Neustart so. Gleich lange halten schaltet die Diagnose wieder ein.<br><br>Muss mindestens 1 s länger sein als der lange Druck. Bereich 2,0–20,0 s.</div>
  <div class="ctl"><button class="ib" data-t="dp" data-s="-0.5" aria-label="Weniger">&minus;</button><input id="dp" type="number" step="0.5" min="2" max="20" inputmode="decimal"><button class="ib" data-t="dp" data-s="0.5" aria-label="Mehr">+</button><span class="u">s</span></div>
  <div class="meta">Standard: <b id="df-dp">-</b></div>
</div>
</div>

<h2>Spannung</h2>

<div class="group">
<div class="set">
  <div class="set-h"><label for="vo">Spannungskorrektur</label><button class="info" aria-expanded="false" aria-controls="d-vo" aria-label="Info zu Spannungskorrektur">i</button></div>
  <div class="desc" id="d-vo">Wird zur gemessenen Bordspannung addiert. So gleichst du Toleranzen von Spannungsteiler und ADC aus.<br><br><b>So geht's:</b> Bordspannung mit einem Multimeter messen (z.&nbsp;B. an der Batterie) und mit dem Wert unten vergleichen. Zeigt das Gerät 0,20 V zu wenig, trägst du <b>+0,20</b> ein, bei zu viel einen negativen Wert. Bereich −3,00 bis +3,00 V.</div>
  <div class="ctl"><button class="ib" data-t="vo" data-s="-0.05" aria-label="Weniger">&minus;</button><input id="vo" type="number" step="0.05" min="-3" max="3" inputmode="decimal"><button class="ib" data-t="vo" data-s="0.05" aria-label="Mehr">+</button><span class="u">V</span></div>
  <div class="meta">Gerät misst gerade: <b id="volt">-</b> (mit gespeicherter Korrektur) · Standard: <b id="df-vo">-</b></div>
</div>
</div>

<h2>Verbrauch</h2>

<div class="group">
<div class="set">
  <div class="set-h"><label for="sp">Geschwindigkeitsabweichung</label><button class="info" aria-expanded="false" aria-controls="d-sp" aria-label="Info zu Geschwindigkeitsabweichung">i</button></div>
  <div class="desc" id="d-sp">Das Steuergerät kennt deine Reifengröße nicht, deshalb weicht seine Geschwindigkeit oft von der echten ab. Mit diesem Wert wird sie für die Berechnung von <b>Verbrauch und Durchschnitt</b> korrigiert. Bei <b>−1,5 %</b> wird mit 1,5 % weniger Geschwindigkeit gerechnet.<br><br><b>So geht's:</b> Bei konstanter Fahrt die Geschwindigkeit vom GPS mit dem Wert in <b>Messwerte → Block 6, Feld 1</b> vergleichen. Abweichung = (GPS ÷ Steuergerät − 1) × 100. Beispiel: Steuergerät 100 km/h, GPS 98,5 km/h ergibt −1,5 %.<br><br>Der angezeigte Wert in Block 6 bleibt unverändert. Bereich −15,0 bis +15,0 %.</div>
  <div class="ctl"><button class="ib" data-t="sp" data-s="-0.1" aria-label="Weniger">&minus;</button><input id="sp" type="number" step="0.1" min="-15" max="15" inputmode="decimal"><button class="ib" data-t="sp" data-s="0.1" aria-label="Mehr">+</button><span class="u">%</span></div>
  <div class="meta">Beispiel: 100 km/h vom Steuergerät → gerechnet <b id="spEx">-</b> · Standard: <b id="df-sp">-</b></div>
</div>
</div>

<h2>Steuergeräte</h2>

<div class="group">
<div class="set">
  <div class="set-h"><label>Gefundene Baudraten</label><button class="info" aria-expanded="false" aria-controls="d-bd" aria-label="Info zu Baudraten">i</button></div>
  <div class="desc" id="d-bd">Jedes Steuergerät spricht mit einer festen Geschwindigkeit (Baudrate). Beim ersten Fehlerspeicher-Lesen probiert das Gerät 9600, 10400, 4800, 2400 und 1200 Baud durch – das kann bis ca. 20 s dauern. Die gefundene Baudrate wird <b>dauerhaft gespeichert</b>, danach geht es sofort.<br><br>Passt eine gespeicherte Baudrate nicht mehr (z. B. nach Tausch eines Steuergeräts), wird sie automatisch verworfen und neu gesucht. Nur zur Info, hier ist nichts einzustellen.</div>
  <div id="bauds" style="margin-top:6px"></div>
</div>
</div>

<div class="btns">
  <button class="btn" id="rs">Standardwerte</button>
  <button class="btn pri" id="sv">Speichern</button>
</div>
<div class="note" id="msg" hidden></div>
</main>
)rawliteral" NAV_HTML ECU_JS R"rawliteral(
<script>
const st=document.getElementById('st'),msg=document.getElementById('msg');
const lp=document.getElementById('lp'),dp=document.getElementById('dp'),vo=document.getElementById('vo'),sp=document.getElementById('sp');
const fmt=(v,d)=>Number(v).toFixed(d).replace('.',',');
let def=null,dirty=false;

document.querySelectorAll('.info').forEach(b=>b.onclick=()=>{
  const d=document.getElementById(b.getAttribute('aria-controls'));
  const o=!d.classList.contains('open');
  d.classList.toggle('open',o);b.setAttribute('aria-expanded',o);
});

function mark(){dirty=true;st.textContent='Nicht gespeichert';st.className='pill run';msg.hidden=true;}
[lp,dp,vo,sp].forEach(i=>i.oninput=()=>{mark();spEx();});
function spEx(){const v=parseFloat(sp.value);document.getElementById('spEx').textContent=isNaN(v)?'-':fmt(100+v,1)+' km/h';}

document.querySelectorAll('.ctl .ib').forEach(b=>b.onclick=()=>{
  const i=document.getElementById(b.dataset.t);
  const s=parseFloat(b.dataset.s),dec=b.dataset.t==='vo'?2:1;
  let v=(parseFloat(i.value)||0)+s;
  v=Math.min(parseFloat(i.max),Math.max(parseFloat(i.min),v));
  i.value=v.toFixed(dec);mark();spEx();
});

function showBauds(b){
  const box=document.getElementById('bauds');box.innerHTML='';
  ECUS.forEach(([a,n])=>{
    const r=document.createElement('div');r.className='kv';
    const l=document.createElement('span');l.textContent=a+' · '+n;
    const v=document.createElement('b');v.textContent=b[a]?b[a]+' Baud':'noch nicht ermittelt';
    if(!b[a])v.className='dim';
    r.appendChild(l);r.appendChild(v);box.appendChild(r);
  });
}

function fill(d){lp.value=(d.lp/1000).toFixed(1);dp.value=(d.dp/1000).toFixed(1);vo.value=Number(d.vo).toFixed(2);sp.value=Number(d.sp).toFixed(1);spEx();}

async function load(){
  try{
    const d=await (await fetch('/api/settings',{cache:'no-store'})).json();
    def=d.def;
    document.getElementById('df-lp').textContent=fmt(def.lp/1000,1)+' s';
    document.getElementById('df-dp').textContent=fmt(def.dp/1000,1)+' s';
    document.getElementById('df-vo').textContent=fmt(def.vo,2)+' V';
    document.getElementById('df-sp').textContent=fmt(def.sp,1)+' %';
    document.getElementById('volt').textContent=fmt(d.volt,2)+' V';
    showBauds(d.bauds||{});
    if(!dirty){fill(d);st.textContent='Gespeichert';st.className='pill ok';}
  }catch(e){st.textContent='ESP offline';st.className='pill err';}
}

// Spannung live nachführen, ohne Eingaben zu überschreiben
async function volt(){
  try{const d=await (await fetch('/api/settings',{cache:'no-store'})).json();document.getElementById('volt').textContent=fmt(d.volt,2)+' V';}catch(e){}
  setTimeout(volt,1500);
}

document.getElementById('rs').onclick=()=>{if(def){fill(def);mark();}};

document.getElementById('sv').onclick=async()=>{
  const q='lp='+Math.round(parseFloat(lp.value)*1000)+'&dp='+Math.round(parseFloat(dp.value)*1000)+'&vo='+parseFloat(vo.value).toFixed(2)+'&sp='+parseFloat(sp.value).toFixed(1);
  try{
    const r=await fetch('/api/settings/save?'+q,{method:'POST'});
    const d=await r.json();
    if(d.ok){dirty=false;st.textContent='Gespeichert';st.className='pill ok';msg.hidden=true;load();}
    else{st.textContent='Fehler';st.className='pill err';msg.hidden=false;msg.textContent=d.msg;}
  }catch(e){st.textContent='ESP offline';st.className='pill err';}
};

load().then(()=>setTimeout(volt,1500));
</script>
</body>
</html>
)rawliteral";


// =====================================================
// SERVICE (Kombiinstrument, Adresse 17)
// =====================================================

const char SERVICE_HTML[] PROGMEM = HEAD_HTML("Service") R"rawliteral(
<body>
<header><div class="hd"><div><h1>Service</h1><div class="sub" id="sub">Kombiinstrument (17)</div></div><span class="pill" id="st">…</span></div></header>
<main>
<div class="btns" style="grid-template-columns:1fr;margin-top:0"><button class="btn pri" id="rd">Service-Daten lesen</button></div>
<div class="note warn" id="msg" hidden></div>

<h2>Service-Anzeige</h2>
<div class="set">
  <div class="svc">
    <div><div class="lbl">Status (Kanal 2)</div><div class="big" id="due">–</div></div>
    <button class="btn dan" id="rst" disabled>Zurücksetzen</button>
  </div>
  <div class="set-h" style="margin-top:10px"><label style="font-size:13px;color:var(--muted);font-weight:500">Was passiert beim Zurücksetzen?</label><button class="info" aria-expanded="false" aria-controls="d-2" aria-label="Info zum Zurücksetzen">i</button></div>
  <div class="desc" id="d-2">Kanal 2 zeigt, ob ein Service fällig ist: <b>1 = fällig</b>, <b>0 = nicht fällig</b>. Zurücksetzen schreibt 0 in Kanal 2 – die Meldung „SERVICE“ bzw. „OEL/INSP“ verschwindet und das Intervall beginnt neu.<br><br>Auch wenn die Vorwarnung „SERVICE in XXXX km“ läuft und Kanal 2 schon 0 zeigt, kannst du zurücksetzen.<br><br>Danach <b>Zündung aus- und wieder einschalten</b>, damit das Kombiinstrument die Änderung anzeigt.</div>
</div>

<h2>Intervall</h2>
<div class="note" style="margin:0 0 10px">Welche Kanäle es gibt, hängt vom Kombiinstrument ab. Nach dem Lesen sind nicht vorhandene Kanäle ausgegraut. Jeder Wert wird erst nach Tippen auf <b>Speichern</b> und einer Rückfrage geschrieben.</div>
<div class="group" id="list"></div>

<h2>Kanal lesen</h2>
<div class="set">
  <div class="set-h"><label for="fc">Beliebigen Kanal anzeigen</label><button class="info" aria-expanded="false" aria-controls="d-fc" aria-label="Info zu Kanal lesen">i</button></div>
  <div class="desc" id="d-fc">Liest einen beliebigen Anpassungskanal (1–99) des Kombiinstruments, nur zur Anzeige. Geschrieben werden können nur die Kanäle oben.</div>
  <div class="ctl"><input id="fc" type="number" min="1" max="99" inputmode="numeric" placeholder="Kanal"><button class="btn sv" id="fr">Lesen</button></div>
  <div class="meta" id="fv"></div>
</div>

<div class="note">Zurücksetzen per Taste am Kombiinstrument geht auch, stellt aber immer das <b>feste Intervall</b> ein. Ein flexibles Intervall (LongLife) lässt sich nur hier bzw. per Diagnose wieder setzen.</div>
</main>

<div class="modal" id="ask" role="alertdialog" aria-modal="true" aria-labelledby="askT" hidden>
  <div class="dlg">
    <h3 id="askT"></h3>
    <p id="askP"></p>
    <div class="btns" style="margin-top:0"><button class="btn" id="askNo">Abbrechen</button><button class="btn pri" id="askYes">Ja</button></div>
  </div>
</div>
<div class="modal" id="done" role="alertdialog" aria-modal="true" aria-labelledby="doneT" hidden>
  <div class="dlg">
    <h3 id="doneT">Bitte Zündungswechsel durchführen</h3>
    <p id="doneP"></p>
    <button class="btn pri" id="doneOk">Verstanden</button>
  </div>
</div>
)rawliteral" NAV_HTML R"rawliteral(
<script>
// Kanal, Name, Einheit, Faktor für die Anzeige, Einheit der Anzeige, min, max, Schritt, Info
const CH=[
 [40,'Strecke seit letztem Service','× 100 km',100,'km',0,400,1,'Wie weit seit dem letzten Service gefahren wurde, in Schritten von 100 km. Wert 50 = 5.000 km. Nach dem Zurücksetzen steht hier 0.'],
 [41,'Zeit seit letztem Service','Tage',1,'Tage',0,730,1,'Wie viele Tage seit dem letzten Service vergangen sind. Nach dem Zurücksetzen steht hier 0.'],
 [42,'Mindeststrecke bis Service','× 1000 km',1000,'km',0,50,1,'Untergrenze der Strecke bis zum nächsten Service, in 1000 km. Wird beim flexiblen Intervall (LongLife) genutzt, z. B. 15 = 15.000 km.'],
 [43,'Höchststrecke bis Service','× 1000 km',1000,'km',0,50,1,'Strecke bis zum nächsten Service, in 1000 km. Beim festen Intervall z. B. 15 = 15.000 km, beim flexiblen Intervall die Obergrenze, z. B. 30 = 30.000 km.'],
 [44,'Höchstzeit bis Service','Tage',1,'Tage',0,730,1,'Zeit bis zum nächsten Service in Tagen, z. B. 365 = 1 Jahr, 730 = 2 Jahre.'],
 [45,'Ölqualität / Intervallart','',0,'',0,9,1,'Legt fest, ob das Kombiinstrument ein festes oder ein flexibles Intervall (LongLife) rechnet. Üblich: <b>1 = festes Intervall</b> (normales Öl), <b>2 = flexibel / LongLife</b>. Flexibel nur mit passendem LongLife-Öl und Motor ab MJ 1999.']
];
const ALL=[2].concat(CH.map(c=>c[0]));
const st=document.getElementById('st'),msg=document.getElementById('msg'),list=document.getElementById('list');
const de=n=>Number(n).toLocaleString('de-DE');
let seq=-1,wait=null,vals={};

function info(b){b.onclick=()=>{const d=document.getElementById(b.getAttribute('aria-controls'));const o=!d.classList.contains('open');d.classList.toggle('open',o);b.setAttribute('aria-expanded',o);};}

CH.forEach(([c,n,u,f,fu,mi,ma,sp,inf])=>{
  const d=document.createElement('div');d.className='set';d.id='s'+c;
  d.innerHTML='<div class="set-h"><label for="i'+c+'">'+n+' <span style="color:var(--faint);font-weight:500">· Kanal '+c+'</span></label><button class="info" aria-expanded="false" aria-controls="d'+c+'" aria-label="Info">i</button></div>'+
   '<div class="desc" id="d'+c+'">'+inf+'</div>'+
   '<div class="ctl"><button class="ib" data-c="'+c+'" data-s="-'+sp+'" aria-label="Weniger">&minus;</button><input id="i'+c+'" type="number" min="'+mi+'" max="'+ma+'" step="'+sp+'" inputmode="numeric" disabled><button class="ib" data-c="'+c+'" data-s="'+sp+'" aria-label="Mehr">+</button><button class="btn sv" id="w'+c+'" disabled>Speichern</button></div>'+
   '<div class="meta" id="m'+c+'">Noch nicht gelesen</div>';
  list.appendChild(d);
});
document.querySelectorAll('.info').forEach(info);

function conv(c,v){const d=CH.find(x=>x[0]==c);if(!d||isNaN(v))return '';
  if(c==45)return v==1?'festes Intervall':v==2?'flexibel (LongLife)':'Wert '+v;
  return d[3]>1?'= '+de(v*d[3])+' '+d[4]:v+' '+d[4];}
function meta(c){const i=document.getElementById('i'+c),v=parseInt(i.value),o=vals[c];
  let t=o===undefined?'Noch nicht gelesen':o===null?'In diesem Kombiinstrument nicht vorhanden':'Gespeichert: <b>'+o+'</b> '+(conv(c,o)?'('+conv(c,o)+')':'');
  if(o!=null&&!isNaN(v)&&v!==o)t+=' · Neu: <b>'+v+'</b> '+(conv(c,v)?'('+conv(c,v)+')':'');
  document.getElementById('m'+c).innerHTML=t;
  document.getElementById('w'+c).disabled=!(o!=null&&!isNaN(v)&&v!==o);}

document.querySelectorAll('.ctl .ib[data-c]').forEach(b=>b.onclick=()=>{const c=b.dataset.c,i=document.getElementById('i'+c);if(i.disabled)return;
  let v=(parseInt(i.value)||0)+parseInt(b.dataset.s);v=Math.min(+i.max,Math.max(+i.min,v));i.value=v;meta(c);});
CH.forEach(([c])=>{document.getElementById('i'+c).oninput=()=>meta(c);
  document.getElementById('w'+c).onclick=()=>{const v=parseInt(document.getElementById('i'+c).value),d=CH.find(x=>x[0]==c);
    ask(d[1]+' speichern?','Kanal '+c+' wird von '+vals[c]+' auf '+v+(conv(c,v)?' ('+conv(c,v)+')':'')+' geändert.',()=>write(c,v));};});

function ask(t,p,yes){document.getElementById('askT').textContent=t;document.getElementById('askP').textContent=p;
  const m=document.getElementById('ask');m.hidden=false;
  document.getElementById('askNo').onclick=()=>m.hidden=true;
  document.getElementById('askYes').onclick=()=>{m.hidden=true;yes();};}
document.getElementById('doneOk').onclick=()=>document.getElementById('done').hidden=true;

function busy(b){document.querySelectorAll('#rd,#fr,#rst,.sv').forEach(x=>{if(b)x.dataset.was=x.disabled,x.disabled=true;});document.getElementById('rd').disabled=b;document.getElementById('fr').disabled=b;}

async function post(u){try{const r=await fetch(u,{method:'POST'});const d=await r.json().catch(()=>({}));
  if(r.status==409){show('Gerät ist gerade beschäftigt, bitte kurz warten.');return false;}
  if(!d.accepted){show(d.error||'Abgelehnt');return false;}return true;}catch(e){show('ESP offline');return false;}}
function show(t){msg.hidden=!t;msg.textContent=t||'';}

async function read(chs,kind){show('');wait=kind;st.textContent='Liest…';st.className='pill run';busy(true);
  if(!await post('/api/adapt/read?ch='+chs.join(','))){wait=null;busy(false);render(last);}}
async function write(c,v){show('');wait='w'+c;st.textContent='Speichert…';st.className='pill run';busy(true);
  if(!await post('/api/adapt/write?ch='+c+'&v='+v)){wait=null;busy(false);render(last);}}

document.getElementById('rd').onclick=()=>read(ALL,'all');
document.getElementById('fr').onclick=()=>{const c=parseInt(document.getElementById('fc').value);if(!(c>=1&&c<=99)){show('Kanal 1–99 eingeben');return;}read([c],'f'+c);};
document.getElementById('rst').onclick=()=>ask('Service zurücksetzen?','Kanal 2 wird auf 0 gesetzt. Die Service-Meldung verschwindet und das Intervall beginnt neu.',()=>write(2,0));

let last=null;
function render(d){if(!d)return;d=Object.assign({},d,{running:d.running||!!wait});
  const sub=document.getElementById('sub');sub.textContent=d.ident?'17 · '+d.ident:'Kombiinstrument (17)';
  (d.ch||[]).forEach(x=>{vals[x.c]=x.ok?x.v:null;});
  const due=document.getElementById('due'),rst=document.getElementById('rst');
  if(vals[2]===undefined){due.textContent='–';due.className='big';}
  else if(vals[2]===null){due.textContent='Kanal 2 nicht vorhanden';due.className='big';}
  else{due.textContent=vals[2]?'Service fällig':'Nicht fällig';due.className='big '+(vals[2]?'due':'okk');}
  rst.disabled=d.running||d.diagOff||vals[2]===undefined||vals[2]===null;
  CH.forEach(([c])=>{const i=document.getElementById('i'+c),o=vals[c];
    document.getElementById('s'+c).classList.toggle('na',o===null);
    i.disabled=d.running||o==null;
    if(o!=null&&(document.activeElement!==i)&&(i.value===''||i.dataset.base!=String(o))){i.value=o;i.dataset.base=o;}
    meta(c);});
  if(d.running){st.textContent='Liest…';st.className='pill run';}
  else if(d.diagOff){st.textContent='Diagnose aus';st.className='pill err';}
  else if(d.err&&d.status){st.textContent='Fehler';st.className='pill err';}
  else if(d.status){st.textContent='Bereit';st.className='pill ok';}
  else{st.textContent='Nicht gelesen';st.className='pill';}
  document.getElementById('rd').disabled=d.running;document.getElementById('fr').disabled=d.running;
}

async function poll(){
  try{const d=await (await fetch('/api/adapt',{cache:'no-store'})).json();last=d;
    if(wait&&!d.running&&d.seq!==seq&&seq>=0){
      const w=wait;wait=null;
      if(d.err)show(d.status);
      else if(w.startsWith('w')){const c=+w.slice(1);document.getElementById('doneP').textContent=d.status+'. Zündung aus- und wieder einschalten, damit das Kombiinstrument die Änderung übernimmt.';document.getElementById('done').hidden=false;const i=document.getElementById('i'+c);if(i)i.dataset.base='';}
      else if(w.startsWith('f')){const c=+w.slice(1),x=(d.ch||[]).find(y=>y.c==c);document.getElementById('fv').innerHTML=x?(x.ok?'Kanal '+c+': <b>'+x.v+'</b>':'Kanal '+c+' gibt es nicht'):'';}
    }
    seq=d.seq;render(d);
  }catch(e){st.textContent='ESP offline';st.className='pill err';}
  setTimeout(poll,wait?400:1500);
}
poll();
</script>
</body>
</html>
)rawliteral";
