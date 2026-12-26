# The edits for the fonts, the welcome screens, the short settings menu and the languages.
# Applied after patch-veil.py. Nothing is written unless every anchor is found exactly once.
# Usage: python patch-ui.py
import re
from pathlib import Path

SRC = Path(__file__).parent / "src"
MAIN = "TMessagesProj/src/main/"
JAVA = MAIN + "java/"
MG = JAVA + "it/belloworld/mercurygram/"
UI = JAVA + "org/telegram/ui/"
UTILS = JAVA + "org/telegram/messenger/AndroidUtilities.java"
SETTINGS = UI + "SettingsActivity.java"
FORK = MG + "ui/MgForkSettingsActivity.java"
PACKAGE = "it.belloworld.mercurygram."
SIMPLE = f"{PACKAGE}MgFork.Flag.SIMPLE_MENU.on()"

styles = "\n    <!-- The fonts of the fork, laid over the theme of the activity. -->\n"
for name in ("Onest", "Golos", "Inter", "Rubik"):
    for weight in (400, 500, 600):
        styles += (f'    <style name="VeilFont.{name}{weight}" parent="">\n'
                   f'        <item name="android:fontFamily">@font/veil_{name.lower()}_{weight}</item>\n    </style>\n')
styles += '    <style name="VeilFont.System500" parent="">\n        <item name="android:fontFamily">sans-serif-medium</item>\n    </style>\n'

edits = [
    # Fonts.
    (UTILS, "    public static Typeface getTypeface(String assetPath) {\n",
     "    public static Typeface getTypeface(String assetPath) {\n"
     f"        final Typeface own = {PACKAGE}MgFonts.forAsset(assetPath); // fork\n"
     "        if (own != null) {\n            return own;\n        }\n"),
    (UTILS, "        if (mediumTypeface == null) {\n            if ((SharedConfig",
     "        if (mediumTypeface == null) {\n"
     f"            mediumTypeface = {PACKAGE}MgFonts.forAsset(TYPEFACE_ROBOTO_MEDIUM); // fork\n"
     "        }\n        if (mediumTypeface == null) {\n            if ((SharedConfig"),
    (UI + "LaunchActivity.java", "        setTheme(R.style.Theme_TMessages);\n",
     f"        setTheme(R.style.Theme_TMessages);\n        {PACKAGE}MgFonts.applyTo(this); // fork\n"),

    # The first launch.
    (UI + "MainTabsActivity.java", "        super.onResume();\n        blur3_updateColors();\n",
     f"        super.onResume();\n        {PACKAGE}MgWelcome.openIfNeeded(this); // fork\n        blur3_updateColors();\n"),

    # A short settings menu: no wallet, stars, gifts, business and links to the site of Telegram.
    (SETTINGS, "        if (walletAbove && getMessagesController()", f"        if (!{SIMPLE} && walletAbove && getMessagesController()"),
    (SETTINGS, "        if (!walletAbove && getMessagesController()", f"        if (!{SIMPLE} && !walletAbove && getMessagesController()"),
    (SETTINGS, "        if (getMessagesController().starsPurchaseAvailable()) {\n            StarsController c",
     f"        if (!{SIMPLE} && getMessagesController().starsPurchaseAvailable()) {{\n            StarsController c"),
    (SETTINGS, "        if (tonEarnings.balanceAvailable() && tonBalance.positive()) {\n            items.add(SettingCell.Factory.of(13,",
     f"        if (!{SIMPLE} && tonEarnings.balanceAvailable() && tonBalance.positive()) {{\n            items.add(SettingCell.Factory.of(13,"),
    (SETTINGS, "        items.add(UItem.asHeader(getString(R.string.SettingsHelp)));\n",
     f"        if (!{SIMPLE}) {{ // fork\n        items.add(UItem.asHeader(getString(R.string.SettingsHelp)));\n"),
    (SETTINGS, "R.drawable.settings_policy, getString(R.string.PrivacyPolicy)));\n\n        if (BuildVars",
     "R.drawable.settings_policy, getString(R.string.PrivacyPolicy)));\n        }\n\n        if (BuildVars"),
    (MG + "MgFork.java", "        HIDE_NEWS(false);", "        HIDE_NEWS(true),\n        SIMPLE_MENU(true);"),

    # Languages.
    (FORK, "        final String lang = LocaleController.getInstance().getCurrentLocale().getLanguage();\n"
           '        return "ru".equals(lang) ? ru : en;\n',
     f"        return {PACKAGE}MgLang.pick(ru, en);\n"),

    # The settings of the fork.
    (FORK, "    private static final int ID_ALL_TAB = 42;\n",
     "    private static final int ID_ALL_TAB = 42;\n    private static final int ID_THEME = 43;\n    private static final int ID_SIMPLE = 44;\n"),
    (FORK, '        items.add(UItem.asCheck(ID_FONT, str("Системный шрифт", "System font")).setChecked(SharedConfig.useSystemFont));\n',
     '        items.add(UItem.asButton(ID_THEME, str("Тема", "Theme")));\n'
     '        items.add(UItem.asButton(ID_FONT, str("Шрифт", "Font"), MgFonts.chosenFamily() == MgFonts.Family.SYSTEM'
     ' ? str("Шрифт телефона", "Font of the phone") : MgFonts.chosenFamily().getTitle()));\n'
     '        items.add(UItem.asCheck(ID_SIMPLE, str("Короткое меню настроек", "Short settings menu")).setChecked(Flag.SIMPLE_MENU.on()));\n'),
    (FORK, "            case ID_FONT:\n                SharedConfig.toggleUseSystemFont();\n                break;\n",
     "            case ID_THEME:\n                presentFragment(new MgWelcomeActivity(MgWelcomeActivity.Page.THEME));\n                return;\n"
     "            case ID_FONT:\n                presentFragment(new MgWelcomeActivity(MgWelcomeActivity.Page.FONT));\n                return;\n"
     "            case ID_SIMPLE:\n                toggle(Flag.SIMPLE_MENU);\n                break;\n"),
    (FORK, "import it.belloworld.mercurygram.MgFork;\n", "import it.belloworld.mercurygram.MgFonts;\nimport it.belloworld.mercurygram.MgFork;\n"),
    (MAIN + "res/values/styles.xml", "</resources>", styles + "</resources>"),
]

files, problems = {}, []


def text(path):
    if path not in files:
        files[path] = (SRC / path).read_bytes().decode("utf-8").replace("\r\n", "\n")
    return files[path]


for path, before, after in edits:
    count = text(path).count(before)
    if count != 1:
        problems.append(f"{count} matches in {path}: {before.strip()[:100]}")
    else:
        files[path] = files[path].replace(before, after)

# Everything painted by hand gets the chosen font too. Subclasses with a body stay as they are.
PAINT = re.compile(r"\bnew TextPaint\((?=((?:[^()]|\([^()]*\))*)\)(?!\s*\{))")
painted = 0
for file in (SRC / JAVA / "org/telegram").rglob("*.java"):
    path = file.relative_to(SRC).as_posix()
    data = files.get(path) or file.read_bytes().decode("utf-8", "surrogateescape")
    new, count = PAINT.subn(f"{PACKAGE}MgFonts.paint(", data)
    if count:
        files[path] = new
        painted += count
if problems:
    raise SystemExit("\n".join(problems))
for path, value in files.items():
    (SRC / path).write_bytes(value.encode("utf-8", "surrogateescape"))
print(f"{len(edits)} edits, {painted} paints, {len(files)} files")
