# MOBILE-DESIGN.md

Design-Grundlage der WebApp (`WebPages.h`). Vor jeder Änderung an der Oberfläche lesen.

## App Read

Diagnose- und Anzeige-Tool für einen Fahrer im VW T4, als Web-App vom ESP32-Hotspot.
Wird oft kurz und einhändig im Auto benutzt, Werte müssen auf einen Blick lesbar sein.

- Plattform: Handy-Browser (iOS Safari, Android Chrome), auch als Startbildschirm-App
- Stil: einheitlich (unified-brand), nur dunkel, keine externen Bibliotheken
- Modus: Overhaul (10.12.2026), Funktionen und Navigation unverändert
- Offline: entfällt (es gibt nur das lokale Gerät); „ESP offline“ wird im Status angezeigt

## Android-App (12.12.2026)

- Die App (`android/`) übernimmt die Seiten beim Bauen aus `WebPages.h`. Änderungen nur dort machen.
- `android/app/src/main/assets/bridge.js` leitet `fetch('/api/…')` über Bluetooth um und zeigt Kopplung und Verbindung mit `.modal` und `.toast`.
- Android Auto (`…/car/`) nutzt Googles Vorlagen. Titel und Zeilentitel bleiben fest, weil jede Änderung als einer von 5 erlaubten Schritten zählt. `CarScreensTest` prüft das.
- Medien-Ansicht (`T4MediaService`, `Art`): geht ohne Google Play. Werte als Bild in den Farben aus `APP_CSS`, Schreibbefehle nur hinter einem Bestätigungsordner. `MediaServiceTest` legt die Bilder in `android/app/build/media-art` ab.
- Keine Fahrsperre, Entscheidung vom 12.12.2026.

## Regler

| Regler | Wert | Grund |
|---|---|---|
| DESIGN_EXPRESSION | 4 | eigene Farben/Typo, Navigation bleibt schlicht |
| MOTION_INTENSITY | 2 | nur Druck-Feedback und Lade-Skelett, `prefers-reduced-motion` wird beachtet |
| VISUAL_DENSITY | 5 | Werkzeug: viele Werte, aber im Auto lesbar |

## Nav Read (aktuell)

```
tabs (6): Live · Messwerte · Fehler · OLED · Service · Einstellungen
/            Live          Werte aus der OLED-Auswahl, Codeblock-Karte
/mwb         Messwerte     Block 1–255, Karte antippen = eigener Messwert
/faults      Fehler        Steuergerät wählen oder alle, Bericht als HTML
/oled        OLED          Reihenfolge, Einheiten, eigene Werte
/service     Service       Kombiinstrument (17), Anpassung
/settings    Einstellungen Taster, Spannung, Verbrauch, Baudraten
modals: Zündungswechsel, Rückfrage Service (eigene); Rückfragen sonst nativ (confirm)
```

Entscheidung (10.12.2026): Es bleiben bewusst 6 Tabs, OLED und Einstellungen
jeweils als eigener Tab. Nicht wieder vorschlagen.

## Design-System (Overhaul 10.12.2026)

SAFE: Systemschrift, nur dunkel, eine Akzentfarbe (Blau), 4/8er Abstände, Radien 10/12/16.

RISKS:
- Echtes Schwarz (`#000`) als Hintergrund, passend zum OLED am Gerät. Gewinn: ruhig, wirkt wie das Gerät selbst. Preis: Flächen trennen sich nur über Tonwerte, nicht über Schatten.
- Großanzeige „Am Gerät“ auf Live (das Signatur-Element): zeigt groß den Wert, der gerade am OLED steht. Gewinn: auf einen Blick lesbar. Preis: der Wert erscheint doppelt (groß und in der Kachel).
- Große Seitentitel (30 px) statt schmaler Kopfzeile. Gewinn: klare Orientierung. Preis: etwas weniger Platz oben.
- Codeblock als Umschalter (102 PS | 138 PS) statt Karte mit Knopf. Gewinn: aktueller Zustand und Aktion in einem Element. Preis: Umschalten weiterhin mit Rückfrage.

Typo-Skala: Display 60 (nur Großanzeige), Titel 30, Wert 28, Text 15, Beschriftung 12/13.

## Tokens (in `APP_CSS`, `:root`)

- Flächen: `--bg` (#000), `--surface`, `--surface2`, `--surface3`, Linien `--line`, `--line2`
- Text: `--text`, `--text2` (Fließtext in Karten), `--muted`, `--faint`
- Eine Akzentfarbe: `--accent` (Text darauf `--on-accent`)
- Status: `--green`, `--amber`, `--red` mit `*-bg`
- Radien nach Rolle: Flächen/Gruppen `--r` 16, Tasten/Hinweise `--r-md` 12, kleine Icon-Tasten `--r-sm` 10

Keine Farbwerte direkt in den Seiten. Ausnahme: der herunterladbare HTML-Bericht (eigenes, helles Dokument).

## Regeln

- Tippflächen mindestens 44 px (`.ib` 44 px, `.info` mit vergrößerter Trefferfläche)
- Druck-Feedback: `.btn`, `.ib`, `.card.pick`, `.seg button` skalieren auf 0,97
- Rückfragen der App als Sheet von unten (`.modal`/`.dlg`)
- HTML-Seiten werden mit `no-cache` ausgeliefert, das CSS über `?v=FW_VERSION`; neue Version = neues CSS
- Gruppieren statt Karten-Stapel: `.group` (Einstellungen, Service), `.list` (OLED)
- Karten nur für einzelne Werte (Live, Messwerte) und Fehlereinträge
- Icons: eine Familie, Strich-SVG 24er Raster (Navigation und `IC` auf der OLED-Seite), keine Emoji
- Laden: Skelett-Karten (`.card.sk`) auf Live und Messwerte
- Rückmeldungen: Toast (`.toast`) oder Status-Pill, `alert()` nicht verwenden; `confirm()` nur für Rückfragen
- Trenner in Bezeichnungen: „ · “
