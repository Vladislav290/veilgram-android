<p align="center"><img src="docs/images/banner.svg" alt="Veilgram" width="100%"></p>

**English** · [Русский](README.ru.md) · [Українська](README.uk.md) · [Беларуская](README.be.md) · [Deutsch](README.de.md) · [Español](README.es.md) · [Français](README.fr.md)

An unofficial Telegram client: quiet, private and open source. There is a [version for Windows](https://github.com/Vladislav290/veilgram-desktop) too.

| First launch | Everything of ours | Themes | Fonts |
| :---: | :---: | :---: | :---: |
| <img src="docs/images/screen-welcome.png" alt="First launch" width="200"> | <img src="docs/images/screen-hub.png" alt="Everything of ours" width="200"> | <img src="docs/images/screen-theme.png" alt="Themes" width="200"> | <img src="docs/images/screen-font.png" alt="Fonts" width="200"> |
| **Ghost mode** | **Invented device** | **Privacy** | **Tor** |
| <img src="docs/images/screen-ghost.png" alt="Ghost mode" width="200"> | <img src="docs/images/screen-device.png" alt="Invented device" width="200"> | <img src="docs/images/screen-privacy.png" alt="Privacy" width="200"> | <img src="docs/images/screen-tor.png" alt="Tor" width="200"> |

## The first launch

After the login the app asks the main things in a minute: theme, font, privacy, speed. Ads, stories, the News tab, offers to buy Premium and AI features are gone from the start. All of it can be turned back on.

## What it does

**Your phone stays yours**
- The SIM card is not read: no number, no carrier, no count of cards
- Telegram gets an invented device instead of the real model, system version, language and time zone. You can type in your own: Veilgram → Device
- The app does not ask for the contacts and calls. There is no record with your ID in the accounts of the phone
- The source of the installation and the speed class of the phone are not reported, mini apps see the same invented device
- No telemetry. Internal services are closed for other apps

**Tor inside**
- Nothing to install: Tor, Snowflake, obfs4 and WebTunnel are in the app. Veilgram → Tor
- Login and messages go through it. While Tor is on and not connected yet, messages do not go around it

**Ghost mode**
- No read receipts, no online, no typing, no story views. Each one separately

**Chats**
- Deleted and edited messages are kept
- Tracking marks are removed from links, t.me links can ask before they open
- Drafts can stay on the phone, link previews can be turned off
- Folders without the limits of Telegram, more pinned chats, search with operators
- An encrypted vault for notes, login by QR code, reordering of accounts

**Look**
- Themes: Lavender, Violet, AMOLED, Midnight, Sunset and the colours of the wallpaper (Material You, Android 12+)
- Fonts Onest, Golos, Inter, Rubik or the font of the phone, three weights, three sizes
- Settings in Material 3: rows as separate cards, tonal icons, new switches, everything of ours sorted by subject
- Three tabs: chats, settings, profile. A short settings menu, avatar shapes, extra tabs can be hidden

**Speed and battery**
- Files load over 4 or 8 connections. A regular client without Premium uses 2
- Energy saving: partial or full

**Updates**
- The app finds a new version by itself and installs it only if it is signed with our key

The settings are in Settings → Veilgram. Our screens are in English, Russian, Ukrainian, Belarusian, German, Spanish and French, they follow the language of Telegram.

## What it can't do

Telegram always sees the number of the account and the IP address, the service works this way. Tor hides the IP while messages go through it, but photos, videos and files are loaded directly. A VPN hides it for everything. Self-destructing messages are reported as opened, as usual.

## Install

[Releases](https://github.com/Vladislav290/veilgram-android/releases/latest), Android 7 or newer.

| File | For |
| --- | --- |
| `arm64-v8a` | almost all phones |
| `armeabi-v7a` | old phones |
| `x86_64`, `x86` | emulators and Chromebooks |
| `universal` | works everywhere, but bigger |

## What it is made of

[Mercurygram](https://github.com/Mercurygram/Mercurygram) 13.4.6.0.6, which is made from [Telegram for Android](https://github.com/DrKLO/Telegram). Only the differences are here: `changes/` goes on top of the sources, `tools/` has the scripts for the edits, themes, fonts and languages.

To build it, take the sources with the tag `13.4.6.0.6`, copy `changes` over them, put your own keys from [my.telegram.org](https://my.telegram.org) in `API_KEYS`, put `libtmessages.49.so` and `libtwidget.so` from the Mercurygram APK and `libmgtor.so`, `libsnowflake.so`, `libobfs4proxy.so` from its Tor plugin in `TMessagesProj_App/src/main/jniLibs/<architecture>`, copy `TMessagesProj_PluginTor/src/main/assets/tor` to `TMessagesProj/src/main/assets/tor` and run `./gradlew :TMessagesProj_App:assembleAfatRelease -PMG_BUILD_TAG=13.4.6.1`.

The fonts are under the OFL, the code is under GPL-2.0.

## Who made it

[Vladislav](https://github.com/Vladislav290): idea, design decisions, testing. Claude (Anthropic): code, themes, texts.
