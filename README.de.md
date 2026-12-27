<p align="center"><img src="docs/images/banner.svg" alt="Veilgram" width="100%"></p>

[English](README.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [Беларуская](README.be.md) · **Deutsch** · [Español](README.es.md) · [Français](README.fr.md)

Ein inoffizieller Telegram-Client: ruhig, privat und quelloffen. Es gibt auch eine [Version für Windows](https://github.com/Vladislav290/veilgram-desktop).

| Erster Start | Alle unsere Einstellungen | Designs | Schriften |
| :---: | :---: | :---: | :---: |
| <img src="docs/images/screen-welcome.png" alt="Erster Start" width="200"> | <img src="docs/images/screen-hub.png" alt="Alle unsere Einstellungen" width="200"> | <img src="docs/images/screen-theme.png" alt="Designs" width="200"> | <img src="docs/images/screen-font.png" alt="Schriften" width="200"> |
| **Geistermodus** | **Erfundenes Gerät** | **Privatsphäre** | **Tor** |
| <img src="docs/images/screen-ghost.png" alt="Geistermodus" width="200"> | <img src="docs/images/screen-device.png" alt="Erfundenes Gerät" width="200"> | <img src="docs/images/screen-privacy.png" alt="Privatsphäre" width="200"> | <img src="docs/images/screen-tor.png" alt="Tor" width="200"> |

## Der erste Start

Nach der Anmeldung fragt die App in einer Minute das Wichtigste: Design, Schrift, Privatsphäre, Tempo. Werbung, Storys, der Tab „Neuigkeiten“, Premium-Angebote und KI-Funktionen sind von Anfang an weg. Alles lässt sich wieder einschalten.

## Was sie kann

**Dein Telefon bleibt deins**
- Die SIM-Karte wird nicht gelesen: weder Nummer noch Anbieter noch Anzahl der Karten
- Statt Modell, Systemversion, Sprache und Zeitzone bekommt Telegram ein erfundenes Gerät. Du kannst ein eigenes eintragen: Veilgram → Gerät
- Die App fragt nicht nach Kontakten und Anrufen. In den Konten des Telefons gibt es keinen Eintrag mit deiner ID
- Installationsquelle und Leistungsklasse werden nicht gemeldet, Mini-Apps sehen dasselbe erfundene Gerät
- Keine Telemetrie. Interne Dienste sind für andere Apps geschlossen

**Tor eingebaut**
- Nichts zu installieren: Tor, Snowflake, obfs4 und WebTunnel stecken in der App. Veilgram → Tor
- Anmeldung und Nachrichten laufen darüber. Solange Tor an, aber noch nicht verbunden ist, gehen Nachrichten nicht daran vorbei

**Geistmodus**
- Keine Lesebestätigungen, kein „online“, kein „schreibt“, keine Story-Aufrufe. Jeder Punkt einzeln

**Chats**
- Gelöschte und bearbeitete Nachrichten bleiben erhalten
- Tracking verschwindet aus Links, t.me-Links können vor dem Öffnen nachfragen
- Entwürfe können auf dem Telefon bleiben, Linkvorschauen lassen sich ausschalten
- Ordner ohne die Grenzen von Telegram, mehr angeheftete Chats, Suche mit Operatoren
- Verschlüsselter Tresor für Notizen, Anmeldung per QR-Code, eigene Reihenfolge der Konten

**Aussehen**
- Designs: Lavendel, Veilchen, AMOLED, Mitternacht, Sonnenuntergang und die Farben des Hintergrunds (Material You, Android 12+)
- Schriften Onest, Golos, Inter, Rubik oder die des Telefons, drei Stärken, drei Größen
- Einstellungen in Material 3: Zeilen als eigene Karten, getönte Symbole, neue Schalter
- Drei Tabs: Chats, Einstellungen, Profil. Kurzes Einstellungsmenü, Form der Profilbilder, überflüssige Tabs lassen sich ausblenden

**Tempo und Akku**
- Dateien laden über 4 oder 8 Verbindungen. Ein gewöhnlicher Client ohne Premium nimmt 2
- Energie sparen: teilweise oder voll

**Updates**
- Die App findet neue Versionen selbst und installiert sie nur, wenn sie mit unserem Schlüssel signiert sind

Die Einstellungen stehen unter Einstellungen → Veilgram. Unsere Bildschirme gibt es in sieben Sprachen, sie folgen der Sprache von Telegram.

## Was sie nicht kann

Die Nummer des Kontos und die IP-Adresse sieht Telegram immer, so funktioniert der Dienst. Tor verbirgt die IP für Nachrichten, aber Fotos, Videos und Dateien werden direkt geladen. Für alles zusammen verbirgt sie ein VPN. Selbstzerstörende Nachrichten werden wie üblich als geöffnet gemeldet.

## Installation

[Releases](https://github.com/Vladislav290/veilgram-android/releases/latest), Android 7 oder neuer. `arm64-v8a` passt für fast alle Telefone, `armeabi-v7a` für alte, `x86_64` und `x86` für Emulatoren und Chromebooks, `universal` überall, ist aber größer.

## Woraus sie besteht

[Mercurygram](https://github.com/Mercurygram/Mercurygram) 13.4.6.0.6, das aus [Telegram für Android](https://github.com/DrKLO/Telegram) entstand. Hier liegen nur die Unterschiede. Wie man baut, steht in der [englischen Fassung](README.md#what-it-is-made-of). Schriften unter OFL, Code unter GPL-2.0.

## Wer sie gemacht hat

[Vladislav](https://github.com/Vladislav290): Idee, Designentscheidungen, Tests. Claude (Anthropic): Code, Designs, Texte.
