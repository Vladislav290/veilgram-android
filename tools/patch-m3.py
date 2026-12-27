# Tor inside the app, Material 3 settings, no Contacts tab. Applied after patch-ui.py.
# Nothing is written unless every anchor is found exactly once. Usage: python patch-m3.py
import re
import shutil
import zipfile
from pathlib import Path

ROOT = Path(__file__).parent
SRC = ROOT / "src"
MAIN = "TMessagesProj/src/main/"
JAVA = MAIN + "java/"
MG = JAVA + "it/belloworld/mercurygram/"
UI = JAVA + "org/telegram/ui/"
LIST = UI + "Components/RecyclerListView.java"
SETTINGS = UI + "SettingsActivity.java"
TABS = UI + "MainTabsActivity.java"
FORK = MG + "ui/MgForkSettingsActivity.java"
CLIENT = MG + "tor/MgTorClient.java"
SERVICE = MG + "plugin/tor/MgTorService.java"
MANIFEST = MAIN + "AndroidManifest.xml"
M3 = "it.belloworld.mercurygram.MgMaterial"
PLUGIN = SRC / "TMessagesProj_PluginTor/src/main"

edits = [
    # Tor: the service of the plugin lives in this app, in its own process.
    (CLIENT, "        return PLUGIN_PACKAGE_BASE;\n", "        return ApplicationLoader.applicationContext.getPackageName(); // fork: Tor is inside\n"),
    (CLIENT, "        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S\n                && MgUpdateChecker.isFdroidBuild();\n",
     "        return false; // fork: nothing to bind across signatures\n"),
    (CLIENT, "        byte[][] allowed = allowedCertSha256();\n        try {\n",
     "        if (ctx.getPackageName().equals(pluginPackage())) return true; // fork: it is this app\n"
     "        byte[][] allowed = allowedCertSha256();\n        try {\n"),
    (SERVICE, "            return BuildConfig.VERSION_CODE;\n", "            return Integer.MAX_VALUE; // the same build as the client, always fits\n"),
    (SERVICE, "import androidx.core.app.NotificationCompat;\n", "import androidx.core.app.NotificationCompat;\n\nimport org.telegram.messenger.R;\n"),
    (SERVICE, ".setSmallIcon(android.R.drawable.stat_sys_warning)", ".setSmallIcon(R.drawable.notification)"),
    # The process of Tor starts none of the client, like the one of the widget engine.
    *((JAVA + "org/telegram/messenger/ApplicationLoader.java",
       comment + "\n        if (org.telegram.utils.twidget.WidgetEngineService.isEngineProcess()) {\n",
       comment + "\n        if (org.telegram.utils.twidget.WidgetEngineService.isEngineProcess()"
       " || it.belloworld.mercurygram.tor.MgTorProcess.isCurrent()) { // fork: Tor\n")
      for comment in ("none of the client starts there.", "and so does every callback after it.")),
    (MANIFEST, '    <uses-permission android:name="it.belloworld.mercurygram.plugin.tor.BIND" />\n', ""),
    (MANIFEST, '        <service\n            android:name=".AuthenticatorService"',
     "        <!-- Tor, in a process of its own -->\n"
     '        <service\n            android:name="it.belloworld.mercurygram.plugin.tor.MgTorService"\n'
     '            android:exported="false"\n            android:foregroundServiceType="specialUse"\n            android:process=":tor">\n'
     '            <property\n                android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE"\n'
     '                android:value="tor_anonymity_network_client" />\n'
     '            <intent-filter>\n                <action android:name="it.belloworld.mercurygram.plugin.tor.BIND" />\n'
     "            </intent-filter>\n        </service>\n\n"
     '        <service\n            android:name=".AuthenticatorService"'),

    # Cards of the settings: rounder and cut into rows.
    (LIST, "        setSections(dp(12), dp(16), false);\n", "        setSections(dp(12), dp(24), false);\n"),
    (LIST, "        setSections(dp(12), dp(16), topPadding);\n", "        setSections(dp(12), dp(24), topPadding);\n"),
    (LIST, "    private void installSectionsDecoration() {\n",
     "    private ItemDecoration segmentsDecoration; // fork\n\n    private void installSectionsDecoration() {\n"
     "        if (segmentsDecoration != null) {\n            removeItemDecoration(segmentsDecoration);\n            segmentsDecoration = null;\n        }\n"),
    (LIST, "            sectionsItemDecoration = new ListSectionsDecoration(this, isSectionView, sectionPadding, sectionTopPadding);\n"
           "            addItemDecoration(sectionsItemDecoration);\n        }\n",
     "            sectionsItemDecoration = new ListSectionsDecoration(this, isSectionView, sectionPadding, sectionTopPadding);\n"
     "            addItemDecoration(sectionsItemDecoration);\n        }\n"
     "        if (!ownSectionsBackground) {\n"
     f"            addItemDecoration(segmentsDecoration = new {M3}.Segments(isSectionView, this::getSectionsBackgroundColorForDecoration));\n"
     "        }\n"),
    (LIST, "    public void disableSections() {\n",
     "    public void disableSections() {\n        if (segmentsDecoration != null) {\n            removeItemDecoration(segmentsDecoration);\n"
     "            segmentsDecoration = null;\n        }\n"),

    # Rows of the main settings: round tonal icons, a heavier title, more air.
    (SETTINGS, "            iconBackground.setColor(iconColorTop, iconColorBottom);\n            iconView.setImageResource(icon);\n",
     "            iconTop = iconColorTop;\n            iconBottom = iconColorBottom;\n            iconView.setImageResource(icon);\n"),
    (SETTINGS, "        private boolean twoLines;\n\n        public void set(\n            int iconColorTop,",
     "        private boolean twoLines;\n        private int iconTop, iconBottom; // fork\n\n        public void set(\n            int iconColorTop,"),
    (SETTINGS, "            iconBackground.setDrawBorder(hasBackground && (resourcesProvider != null ? resourcesProvider.isDark() : Theme.isCurrentThemeDark()));\n",
     "            iconBackground.setDrawBorder(false);\n"
     "            if (hasBackground) { // fork: the tones of Material 3\n"
     "                final boolean dark = resourcesProvider != null ? resourcesProvider.isDark() : Theme.isCurrentThemeDark();\n"
     f"                final int container = {M3}.container(iconTop, iconBottom, dark);\n"
     "                iconBackground.setColor(container, container);\n"
     f"                iconView.setColorFilter({M3}.glyph(iconTop, iconBottom, dark));\n"
     "            } else {\n                iconBackground.setColor(0, 0);\n                iconView.clearColorFilter();\n            }\n"
     "            iconLayout.invalidate();\n"),
    (SETTINGS, "                final float r = dp(10);\n                AndroidUtilities.rectTmp.set(getBounds());\n                matrix.reset();\n",
     "                AndroidUtilities.rectTmp.set(getBounds());\n                final float r = AndroidUtilities.rectTmp.height() / 2f;\n                matrix.reset();\n"),
    (SETTINGS, "            titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);\n            textLayout.addView(titleView,",
     "            titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17);\n            titleView.setTypeface(AndroidUtilities.bold());\n            textLayout.addView(titleView,"),
    (SETTINGS, "addView(iconLayout, LayoutHelper.createLinear(28, 28, Gravity.CENTER_VERTICAL | Gravity.RIGHT, 0, 0, mini ? 9 : 18, 0));",
     "addView(iconLayout, LayoutHelper.createLinear(mini ? 28 : 40, mini ? 28 : 40, Gravity.CENTER_VERTICAL | Gravity.RIGHT, 0, 0, mini ? 9 : 16, 0));"),
    (SETTINGS, "addView(iconLayout, LayoutHelper.createLinear(28, 28, Gravity.CENTER_VERTICAL | Gravity.LEFT, mini ? 9 : 18, 0, 0, 0));",
     "addView(iconLayout, LayoutHelper.createLinear(mini ? 28 : 40, mini ? 28 : 40, Gravity.CENTER_VERTICAL | Gravity.LEFT, mini ? 9 : 16, 0, 0, 0));"),
    (SETTINGS, "dp(mini ? 44 : twoLines ? 60 : 50)", "dp(mini ? 44 : twoLines ? 72 : 60)"),

    # The switch.
    (UI + "Components/Switch.java", "        int width = AndroidUtilities.dp(31);\n        int thumb = AndroidUtilities.dp(20);\n",
     "        if (overrideColorProgress == 0 && iconDrawable == null) { // fork: the one of Material 3\n"
     f"            {M3}.drawSwitch(canvas, getMeasuredWidth(), getMeasuredHeight(), progress,\n"
     "                processColor(Theme.getColor(trackColorKey, resourcesProvider)),\n"
     "                processColor(Theme.getColor(trackCheckedColorKey, resourcesProvider)),\n"
     "                processColor(Theme.getColor(thumbCheckedColorKey, resourcesProvider)));\n"
     "            return;\n        }\n\n"
     "        int width = AndroidUtilities.dp(31);\n        int thumb = AndroidUtilities.dp(20);\n"),

    # Three tabs: chats, settings, profile. Contacts open from the button of a new message.
    (TABS, "    public static final int TABS_COUNT = 4;\n", "    public static final int TABS_COUNT = 3; // fork: no Contacts and News\n"),
    (TABS, "        return newsTabShown ? 0 : 1;\n", "        return -1; // fork: there is no such page\n"),
    (TABS, "    private static final int POSITION_CALLS_OR_SETTINGS = 2;\n    private static final int POSITION_PROFILE = 3;\n",
     "    private static final int POSITION_CALLS_OR_SETTINGS = 1;\n    private static final int POSITION_PROFILE = 2;\n"),
    (TABS, "        newsTabShown = getMessagesController().newsFeedAllowed();\n", "        newsTabShown = false; // fork\n"),
    (TABS, "        final boolean news = getMessagesController().newsFeedAllowed();\n", "        final boolean news = false; // fork\n"),
    (TABS, "            tabsView.setViewVisible(tabs[INDEX_CONTACTS], !newsTabShown, animated);\n",
     "            tabsView.setViewVisible(tabs[INDEX_CONTACTS], false, animated); // fork\n"),
    (FORK, '        items.add(UItem.asCheck(ID_NEWS, str("Скрыть вкладку «Новости»", "Hide the News tab")).setChecked(Flag.HIDE_NEWS.on()));\n', ""),
]

files, problems = {}, []


def text(path):
    if path not in files:
        files[path] = (SRC / path).read_bytes().decode("utf-8").replace("\r\n", "\n")
    return files[path]


for file in (PLUGIN / "java/it/belloworld/mercurygram/plugin/tor").glob("*.java"):
    files[MG + "plugin/tor/" + file.name] = file.read_bytes().decode("utf-8").replace("\r\n", "\n")
for path, before, after in edits:
    count = text(path).count(before)
    if count != 1:
        problems.append(f"{count} matches in {path}: {before.strip()[:100]}")
    else:
        files[path] = files[path].replace(before, after)

NAMES = ("Channel", "Title", "Bootstrap", "Ready")
NOTES = {
    "values": ("Tor", "Tor", "Connecting…", "Messages go through Tor"),
    "values-ru": ("Tor", "Tor", "Подключаюсь…", "Сообщения идут через Tor"),
    "values-uk": ("Tor", "Tor", "Підключаюся…", "Повідомлення йдуть через Tor"),
    "values-be": ("Tor", "Tor", "Падключаюся…", "Паведамленні ідуць праз Tor"),
    "values-de": ("Tor", "Tor", "Verbinde…", "Nachrichten laufen über Tor"),
    "values-es": ("Tor", "Tor", "Conectando…", "Los mensajes van por Tor"),
    "values-fr": ("Tor", "Tor", "Connexion…", "Les messages passent par Tor"),
}
for folder, words in NOTES.items():
    rows = "".join(f'    <string name="MercurygramTorPluginNotification{n}">{w}</string>\n' for n, w in zip(NAMES, words))
    files[f"{MAIN}res/{folder}/veil_tor.xml"] = f'<?xml version="1.0" encoding="utf-8"?>\n<resources>\n{rows}</resources>\n'

rules = "TMessagesProj/proguard-rules.pro"
if "MgTorNative" not in text(rules):
    files[rules] = files[rules].rstrip() + "\n\n" + (SRC / "TMessagesProj_PluginTor/proguard-rules.pro").read_text("utf-8").replace("\r\n", "\n")

if problems:
    raise SystemExit("\n".join(problems))
for path, value in files.items():
    (SRC / path).parent.mkdir(parents=True, exist_ok=True)
    (SRC / path).write_bytes(value.encode("utf-8"))

# The daemon, its transports and the table of countries.
shutil.copytree(PLUGIN / "assets/tor", SRC / MAIN / "assets/tor", dirs_exist_ok=True)
for apk in sorted((ROOT / "dl/tor").glob("*.apk")):
    with zipfile.ZipFile(apk) as archive:
        for name in archive.namelist():
            found = re.fullmatch(r"lib/([\w-]+)/(lib(?:mgtor|snowflake|obfs4proxy)\.so)", name)
            if found:
                target = SRC / "TMessagesProj_App/src/main/jniLibs" / found[1] / found[2]
                target.write_bytes(archive.read(name))
print(len(edits), "edits,", len(files), "files")
