<p align="center"><img src="docs/images/banner.svg" alt="Veilgram" width="100%"></p>

[English](README.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [Беларуская](README.be.md) · [Deutsch](README.de.md) · [Español](README.es.md) · **Français**

Un client Telegram non officiel : calme, privé et à code ouvert. Il existe aussi une [version pour Windows](https://github.com/Vladislav290/veilgram-desktop).

| Premier lancement | Tous nos réglages | Thèmes | Polices |
| :---: | :---: | :---: | :---: |
| <img src="docs/images/screen-welcome.png" alt="Premier lancement" width="200"> | <img src="docs/images/screen-hub.png" alt="Tous nos réglages" width="200"> | <img src="docs/images/screen-theme.png" alt="Thèmes" width="200"> | <img src="docs/images/screen-font.png" alt="Polices" width="200"> |
| **Mode fantôme** | **Appareil inventé** | **Confidentialité** | **Tor** |
| <img src="docs/images/screen-ghost.png" alt="Mode fantôme" width="200"> | <img src="docs/images/screen-device.png" alt="Appareil inventé" width="200"> | <img src="docs/images/screen-privacy.png" alt="Confidentialité" width="200"> | <img src="docs/images/screen-tor.png" alt="Tor" width="200"> |

## Le premier lancement

Après la connexion, l'application demande l'essentiel en une minute : thème, police, confidentialité, vitesse. Les publicités, les stories, l'onglet Actualités, les offres Premium et les fonctions d'IA ont disparu dès le départ. Tout peut être réactivé.

## Ce qu'elle fait

**Ton téléphone reste le tien**
- La carte SIM n'est pas lue : ni le numéro, ni l'opérateur, ni le nombre de cartes
- Au lieu du modèle, de la version du système, de la langue et du fuseau horaire, Telegram reçoit un appareil inventé. Tu peux saisir le tien : Veilgram → Appareil
- L'application ne demande pas l'accès aux contacts ni aux appels. Aucune entrée avec ton identifiant dans les comptes du téléphone
- La source d'installation et la puissance du téléphone ne sont pas communiquées, les mini-applications voient le même appareil inventé
- Pas de télémétrie. Les services internes sont fermés aux autres applications

**Tor intégré**
- Rien à installer : Tor, Snowflake, obfs4 et WebTunnel sont dans l'application. Veilgram → Tor
- La connexion et les messages passent par lui. Tant que Tor est activé mais pas encore connecté, les messages ne le contournent pas

**Mode fantôme**
- Pas de confirmation de lecture, pas d'« en ligne », pas d'« écrit », pas de vues de stories. Chaque point séparément

**Discussions**
- Les messages supprimés et modifiés sont conservés
- Les marques de pistage sont retirées des liens, les liens t.me peuvent demander avant de s'ouvrir
- Les brouillons peuvent rester sur le téléphone, l'aperçu des liens se désactive
- Dossiers sans les limites de Telegram, plus de discussions épinglées, recherche avec opérateurs
- Coffre chiffré pour les notes, connexion par QR code, ordre des comptes

**Apparence**
- Thèmes : Lavande, Violette, AMOLED, Minuit, Coucher de soleil et les couleurs du fond d'écran (Material You, Android 12+)
- Polices Onest, Golos, Inter, Rubik ou celle du téléphone, trois épaisseurs, trois tailles
- Réglages en Material 3 : lignes en cartes séparées, icônes aux tons doux, nouveaux interrupteurs
- Trois onglets : discussions, réglages, profil. Menu de réglages court, forme des avatars, onglets superflus masqués

**Vitesse et batterie**
- Les fichiers passent par 4 ou 8 connexions. Un client ordinaire sans Premium en utilise 2
- Économie d'énergie : partielle ou complète

**Mises à jour**
- L'application trouve elle-même la nouvelle version et ne l'installe que si elle est signée avec notre clé

Les réglages sont dans Paramètres → Veilgram. Nos écrans existent en sept langues et suivent la langue de Telegram.

## Ce qu'elle ne peut pas faire

Telegram voit toujours le numéro du compte et l'adresse IP, le service fonctionne ainsi. Tor cache l'IP pour les messages, mais les photos, vidéos et fichiers sont chargés directement. Un VPN la cache pour tout. Les messages éphémères sont signalés comme ouverts, comme d'habitude.

## Installation

[Releases](https://github.com/Vladislav290/veilgram-android/releases/latest), Android 7 ou plus récent. `arm64-v8a` convient à presque tous les téléphones, `armeabi-v7a` aux anciens, `x86_64` et `x86` aux émulateurs et Chromebook, `universal` partout, mais il est plus gros.

## De quoi elle est faite

[Mercurygram](https://github.com/Mercurygram/Mercurygram) 13.4.6.0.6, lui-même tiré de [Telegram pour Android](https://github.com/DrKLO/Telegram). Seules les différences sont ici. La compilation est décrite dans la [version anglaise](README.md#what-it-is-made-of). Polices sous OFL, code sous GPL-2.0.

## Qui l'a faite

[Vladislav](https://github.com/Vladislav290) : idée, choix de design, essais. Claude (Anthropic) : code, thèmes, textes.
