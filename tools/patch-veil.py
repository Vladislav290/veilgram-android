# The Veilgram 1.0 edits, applied after patch.ps1: own themes, updates from our releases,
# nothing about the SIM and the phone book. Each anchor must occur exactly once.
# Nothing is written unless all of them are found. Usage: python patch-veil.py <SHA-256 of the signing certificate>
import re
import sys
from pathlib import Path

CERT = sys.argv[1].replace(":", "").upper()
assert re.fullmatch(r"[0-9A-F]{64}", CERT)
SRC = Path(__file__).parent / "src"
JAVA = "TMessagesProj/src/main/java/"
MG = JAVA + "it/belloworld/mercurygram/"
MESSENGER = JAVA + "org/telegram/messenger/"
UI = JAVA + "org/telegram/ui/"
THEME = UI + "ActionBar/Theme.java"
UPDATER = MG + "MgUpdateChecker.java"
MANIFEST = "TMessagesProj/src/main/AndroidManifest.xml"
APP_MANIFEST = "TMessagesProj_App/src/main/AndroidManifest.xml"
PACKAGE = "it.belloworld.mercurygram."
UPSTREAM = "https://api.github.com/repos/Mercurygram/Mercurygram/releases"
OURS = "https://api.github.com/repos/Vladislav290/veilgram-android/releases"
INSTALLER = ("ApplicationLoader.applicationContext.getPackageManager()"
             ".getInstallerPackageName(ApplicationLoader.applicationContext.getPackageName())")

edits = [
    # Themes.
    (THEME, "            return info != null ? info.title : name;",
     f"            final {PACKAGE}MgThemes mg = {PACKAGE}MgThemes.of(name); // fork\n"
     "            if (mg != null) return mg.title();\n"
     "            return info != null ? info.title : name;"),
    (THEME, '            if ("Dark Blue".equals(name) || "Night".equals(name) || "Monet Dark".equals(name)',
     f"            final {PACKAGE}MgThemes mg = {PACKAGE}MgThemes.of(name); // fork\n"
     "            if (mg != null) {\n"
     "                isDark = mg.dark ? DARK : LIGHT;\n"
     '            } else if ("Dark Blue".equals(name) || "Night".equals(name) || "Monet Dark".equals(name)'),
    (THEME, '        themesDict.put("Night", themeInfo);\n',
     '        themesDict.put("Night", themeInfo);\n\n'
     f"        for ({PACKAGE}MgThemes mg : {PACKAGE}MgThemes.values()) {{ // fork\n"
     "            themeInfo = new ThemeInfo();\n"
     "            themeInfo.name = mg.key;\n"
     "            themeInfo.assetName = mg.asset;\n"
     "            themeInfo.previewBackgroundColor = mg.background;\n"
     "            themeInfo.previewInColor = mg.in;\n"
     "            themeInfo.previewOutColor = mg.out;\n"
     "            themeInfo.sortIndex = mg.ordinal() - 10;\n"
     "            themes.add(themeInfo);\n"
     "            themesDict.put(mg.key, themeInfo);\n"
     "        }\n"),
    (THEME, '            String theme = preferences.getString("theme", null);\n',
     f"            {PACKAGE}MgThemes.applyDefaults(preferences, themeConfig); // fork\n"
     '            String theme = preferences.getString("theme", null);\n'),
    (UI + "IntroActivity.java", 'String dayThemeName = "Blue";', f"String dayThemeName = {PACKAGE}MgThemes.LAVENDER.key;"),
    (UI + "IntroActivity.java", 'String nightThemeName = "Night";', f"String nightThemeName = {PACKAGE}MgThemes.VIOLET.key;"),

    # The SIM is not read at all: nothing to report, and the login does not ask for the phone permission.
    (MESSENGER + "simbinding/SimInfoReader.java",
     "        try {\n            return context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_TELEPHONY);\n"
     "        } catch (Exception e) {\n            return false;\n        }\n",
     "        return false; // fork: the SIM is never read\n"),
    (MESSENGER + "AndroidUtilities.java",
     "        TelephonyManager tm = (TelephonyManager) ApplicationLoader.applicationContext.getSystemService(Context.TELEPHONY_SERVICE);\n"
     "        int state = tm.getSimState();\n"
     "        return state != TelephonyManager.SIM_STATE_ABSENT && state != TelephonyManager.SIM_STATE_UNKNOWN"
     " && tm.getPhoneType() != TelephonyManager.PHONE_TYPE_NONE && !isAirplaneModeOn();\n",
     "        return false; // fork: the SIM is never read\n"),
    (MESSENGER + "EmuDetector.java",
     "return ContextCompat.checkSelfPermission(mContext, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED"
     " && this.isTelephony && isSupportTelePhony() && (checkPhoneNumber() || checkDeviceId() || checkImsi() || checkOperatorNameAndroid());",
     "return false; // fork: no phone number, IMEI and IMSI"),

    # The app that installed this one.
    *((file, f"req.source = {INSTALLER};", f"req.source = {PACKAGE}MgIdentity.installer({INSTALLER});")
      for file in (MESSENGER + "FileRefController.java", UI + "Components/BlockingUpdateView.java", UI + "LaunchActivity.java")),

    # No record with the Telegram ID among the accounts of the phone.
    *((MESSENGER + "ContactsController.java",
       f'getClientUserId(), "org.telegram.messenger");\n{" " * indent}am.addAccountExplicitly(systemAccount, "", null);\n',
       'getClientUserId(), "org.telegram.messenger"); // fork: not added to the phone\n') for indent in (24, 28)),

    # Closed for other apps.
    *((MANIFEST, f'            android:name=".{name}"\n            android:exported="true"',
       f'            android:name=".{name}"\n            android:exported="false"')
      for name in ("AuthenticatorService", "ContactsSyncAdapterService", "MusicPlayerService", "MusicBrowserService")),
    *((APP_MANIFEST, f'            android:name="org.telegram.messenger.{name}"\n            android:exported="true"',
       f'            android:name="org.telegram.messenger.{name}"\n            android:exported="false"')
      for name in ("GoogleVoiceClientService", "GoogleVoiceClientActivity")),

    # Not even asked for: the contacts, the accounts and the state of the phone.
    *((MANIFEST, f'    <uses-permission android:name="android.permission.{name}" />\n', "")
      for name in ("GET_ACCOUNTS", "READ_CONTACTS", "WRITE_CONTACTS", "READ_PHONE_STATE")),
    (MANIFEST, '    <uses-permission android:name="android.permission.READ_PROFILE"/>\n', ""),
    ("TMessagesProj/config/release/AndroidManifest_SDK23.xml", '    <uses-permission android:name="android.permission.CALL_PHONE" />\n', ""),

    # Updates from our releases. The Tor plugin keeps its old rules, there is none with this signature.
    (UPDATER, f'"{UPSTREAM}/latest"', f'"{OURS}/latest"'),
    (UPDATER, f'"{UPSTREAM}"', f'"{OURS}"'),
    (UPDATER, f'"{UPSTREAM}/tags/"', f'"{OURS}/tags/"'),
    (UPDATER, "    private static Boolean isFdroidBuildCached = null;\n",
     "    // Fork: the certificate of the Veilgram releases.\n"
     f'    private static final String OUR_CERT_SHA256 = "{CERT}";\n'
     "    private static volatile Boolean selfInstall;\n"
     "    private static Boolean isFdroidBuildCached = null;\n"),
    (UPDATER, "        // Fork: upstream releases carry another signature and package, never offer them.\n        return false;\n    }\n",
     "        // Fork: only a build signed with our key can update itself.\n"
     "        if (selfInstall == null) {\n"
     "            try {\n"
     "                selfInstall = OUR_CERT_SHA256.equalsIgnoreCase(installedCert());\n"
     "            } catch (Exception e) {\n"
     "                FileLog.e(e);\n"
     "                return false;\n"
     "            }\n"
     "        }\n"
     "        return selfInstall;\n"
     "    }\n\n"
     "    /** Fork: there is no Tor plugin that accepts this signature. */\n"
     "    public static boolean canInstallPlugin() {\n"
     "        return false;\n"
     "    }\n"),
    (UPDATER, "return canSelfInstall() || isFdroidBuild();", "return canInstallPlugin() || isFdroidBuild();"),
    (UPDATER, "    private static boolean matchesInstalledMgCert() throws Exception {\n",
     "    private static boolean matchesInstalledMgCert() throws Exception {\n"
     "        return MG_CERT_SHA256.equalsIgnoreCase(installedCert());\n"
     "    }\n\n"
     "    private static String installedCert() throws Exception {\n"),
    (UPDATER, "        return matchesMgCert(sigs);\n",
     '        return sigs == null || sigs.length == 0 ? "" : sha256Hex(sigs[0].toByteArray());\n'),
    (UPDATER, "return MG_CERT_SHA256.equalsIgnoreCase(sha256);", "return OUR_CERT_SHA256.equalsIgnoreCase(sha256);"),
    (UPDATER, "        if (!canSelfInstall()) {\n            isDownloadingPlugin.set(false);",
     "        if (!canInstallPlugin()) {\n            isDownloadingPlugin.set(false);"),
    (UPDATER, "        if (!canSelfInstall()) return false;\n        String installed = ",
     "        if (!canInstallPlugin()) return false;\n        String installed = "),
    (UPDATER, 'String abiApkName = "Mercurygram" + infix', 'String abiApkName = "Veilgram" + infix'),
    (UPDATER, "if (p.length < 4 || p.length > 5) return null;", "if (p.length < 3 || p.length > 5) return null;"),
    (MG + "ui/MgUpdateAlertDialog.java", '"Mercurygram Update"', '"Veilgram"'),
    (MG + "vault/MgVault.java", '"Mercurygram Vault"', '"Veilgram Vault"'),
    (MESSENGER + "BuildVars.java", '"https://github.com/Mercurygram/Mercurygram/releases"',
     '"https://github.com/Vladislav290/veilgram-android/releases"'),

    # The version people see. The upstream one stays inside, the server is told what the code is based on.
    ("TMessagesProj_App/build.gradle", "versionName rootProject.ext.MG_VERSION_NAME", "versionName VEIL_VERSION_NAME"),
    ("gradle.properties", "APP_VERSION_NAME=13.4.6\n", "APP_VERSION_NAME=13.4.6\nVEIL_VERSION_NAME=1.0.0\n"),
]

files, problems = {}, []


def text(path):
    if path not in files:
        files[path] = (SRC / path).read_bytes().decode("utf-8").replace("\r\n", "\n")
    return files[path]


for path, before, after in edits:
    count = text(path).count(before)
    if count != 1:
        problems.append(f"{count} matches in {path}: {before.strip()[:90]}")
    else:
        files[path] = files[path].replace(before, after)

# The calls about the Tor plugin.
for path in (MG + "tor/MgTorClient.java", MG + "ui/MgTorSettingsActivity.java"):
    files[path] = text(path).replace("MgUpdateChecker.canSelfInstall()", "MgUpdateChecker.canInstallPlugin()")
# The name in all the languages. The upstream project is credited in README.md.
for path in [MG + "ui/MgForkSettingsActivity.java"]:
    files[path] = text(path).replace("в настройках Mercurygram", "в настройках Veilgram").replace("in Mercurygram settings", "in Veilgram settings")
for file in (SRC / "TMessagesProj/src/main/res").glob("values*/*strings.xml"):
    path = file.relative_to(SRC).as_posix()
    new = re.sub(r">[^<]*Mercurygram[^<]*<", lambda m: m[0].replace("Mercurygram", "Veilgram"), text(path))
    files[path] = re.sub(r'(<string name="Page1Title">)[^<]*', r"\1Veilgram", new)

if problems:
    raise SystemExit("\n".join(problems))
for path, value in files.items():
    (SRC / path).write_bytes(value.encode("utf-8"))
print(f"{len(edits)} edits, {len(files)} files")
