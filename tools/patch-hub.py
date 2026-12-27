# The settings by subject and cards on every page. Applied after patch-m3.py.
# Nothing is written unless every anchor is found exactly once. Usage: python patch-hub.py
import json
from pathlib import Path

SRC = Path(__file__).parent / "src"
MAIN = "TMessagesProj/src/main/"
JAVA = MAIN + "java/"
UI = JAVA + "org/telegram/ui/"
SETTINGS = UI + "SettingsActivity.java"
OLD = JAVA + "it/belloworld/mercurygram/ui/MercurygramSettingsActivity.java"
HUB = "it.belloworld.mercurygram.ui.MgHubActivity"
STR = "it.belloworld.mercurygram.ui.MgForkSettingsActivity.str"

row = ("        items.add(SettingCell.Factory.of(100, 0xFF8F77FF, 0xFF6E5BD9, R.drawable.mg_settings, "
       "getString(R.string.MercurygramSettings), getString(R.string.MercurygramSettingsInfo)));\n")
account = "        items.add(SettingCell.Factory.of(1, IconBackgroundColors.BLUE.top,"
sounds = "        items.add(SettingCell.Factory.of(5, IconBackgroundColors.RED.top,"
devices = "        items.add(SettingCell.Factory.of(8, IconBackgroundColors.CYAN.top,"
gap = "        items.add(UItem.asShadow(null));\n"

edits = [
    # The main settings: ours first, the rest in groups of three.
    (SETTINGS, row, ""),
    (SETTINGS, account, "        items.add(SettingCell.Factory.of(100, 0xFF8F77FF, 0xFF6E5BD9, R.drawable.mg_settings, \"Veilgram\", "
                        f'{STR}("Тема, шрифт, призрак, Tor", "Theme, font, ghost mode, Tor")));\n' + gap + account),
    (SETTINGS, sounds, gap + sounds),
    (SETTINGS, devices, gap + devices),
    (SETTINGS, "presentFragment(new it.belloworld.mercurygram.ui.MercurygramSettingsActivity());", f"presentFragment(new {HUB}());"),

    # Cards on every page of this kind, headers stay outside of them.
    (UI + "Components/UniversalFragment.java",
     "        contentView.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));\n",
     "        listView.setSections(); // fork: cards everywhere\n        listView.adapter.setApplyBackground(false);\n"
     "        contentView.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));\n"),
    (UI + "Components/UniversalRecyclerView.java", "                return !UniversalAdapter.isShadow(viewHolder.getItemViewType());\n",
     "                return !UniversalAdapter.isShadow(viewHolder.getItemViewType())\n"
     "                        && viewHolder.getItemViewType() != UniversalAdapter.VIEW_TYPE_HEADER; // fork\n"),

    # The long list of the upstream fork, one part at a time.
    (OLD, "    protected CharSequence getTitle() {\n        return LocaleController.getString(R.string.MercurygramSettings);\n",
     "    protected CharSequence getTitle() {\n        return LocaleController.getString(part != 0 ? part : R.string.MercurygramSettings);\n"),
    (OLD, "    @Override\n    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {\n",
     "    /** Fork: the header of the only part to show, 0 for all of them. */\n    private final int part;\n\n"
     "    public MercurygramSettingsActivity() {\n        this(0);\n    }\n\n"
     "    public MercurygramSettingsActivity(int part) {\n        super();\n        this.part = part;\n    }\n\n"
     "    @Override\n    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {\n        fillAll(items);\n"
     "        if (part != 0) {\n            MgHubActivity.keepPart(items, part);\n        }\n    }\n\n"
     "    private void fillAll(ArrayList<UItem> items) {\n"),
]

files, problems = {}, []
for path, before, after in edits:
    if path not in files:
        files[path] = (SRC / path).read_bytes().decode("utf-8").replace("\r\n", "\n")
    count = files[path].count(before)
    if count != 1:
        problems.append(f"{count} matches in {path}: {before.strip()[:100]}")
    else:
        files[path] = files[path].replace(before, after)
if problems:
    raise SystemExit("\n".join(problems))
for path, value in files.items():
    (SRC / path).write_bytes(value.encode("utf-8"))

# English: Ukrainian, Belarusian, German, Spanish, French.
WORDS = {
    "Look": ("Оформлення", "Афармленне", "Aussehen", "Aspecto", "Apparence"),
    "Ghost mode, ads, speed": ("Привид, реклама, швидкість", "Прывід, рэклама, хуткасць", "Geistmodus, Werbung, Tempo", "Modo fantasma, anuncios, velocidad", "Mode fantôme, publicités, vitesse"),
    "Messages go through the Tor network": ("Повідомлення йдуть через мережу Tor", "Паведамленні ідуць праз сетку Tor", "Nachrichten laufen über das Tor-Netzwerk", "Los mensajes van por la red Tor", "Les messages passent par le réseau Tor"),
    "What Telegram knows about the phone": ("Що Telegram знає про телефон", "Што Telegram ведае пра тэлефон", "Was Telegram über das Telefon weiß", "Lo que Telegram sabe del teléfono", "Ce que Telegram sait du téléphone"),
    "Links, search and drafts": ("Посилання, пошук і чернетки", "Спасылкі, пошук і чарнавікі", "Links, Suche und Entwürfe", "Enlaces, búsqueda y borradores", "Liens, recherche et brouillons"),
    "Photos, videos and files are loaded directly, not through Tor.": (
        "Фото, відео та файли завантажуються напряму, повз Tor.", "Фота, відэа і файлы загружаюцца наўпрост, міма Tor.",
        "Fotos, Videos und Dateien werden direkt geladen, nicht über Tor.", "Las fotos, los vídeos y los archivos se cargan directamente, no por Tor.",
        "Les photos, vidéos et fichiers sont chargés directement, sans passer par Tor."),
    "Features": ("Функції", "Функцыі", "Funktionen", "Funciones", "Fonctions"),
    "Chats and interface": ("Чати та інтерфейс", "Чаты і інтэрфейс", "Chats und Oberfläche", "Chats e interfaz", "Discussions et interface"),
    "Photo, video and sound": ("Фото, відео та звук", "Фота, відэа і гук", "Foto, Video und Ton", "Foto, vídeo y sonido", "Photo, vidéo et son"),
    "Updates": ("Оновлення", "Абнаўленні", "Updates", "Actualizaciones", "Mises à jour"),
    "Run the first setup again": ("Пройти знайомство ще раз", "Прайсці знаёмства яшчэ раз", "Ersteinrichtung noch einmal starten", "Repetir la configuración inicial", "Refaire la configuration initiale"),
    "Theme, font, ghost mode, Tor": ("Тема, шрифт, привид, Tor", "Тэма, шрыфт, прывід, Tor", "Design, Schrift, Geistmodus, Tor", "Tema, fuente, modo fantasma, Tor", "Thème, police, mode fantôme, Tor"),
}
for i, code in enumerate(("uk", "be", "de", "es", "fr")):
    file = SRC / MAIN / f"assets/veil_lang/{code}.json"
    data = json.loads(file.read_text("utf-8"))
    data |= {en: words[i] for en, words in WORDS.items()}
    file.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", "utf-8", newline="\n")
print(len(edits), "edits,", len(WORDS), "texts")
