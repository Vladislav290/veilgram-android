package it.belloworld.mercurygram;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.text.TextUtils;
import android.webkit.WebSettings;

import androidx.webkit.UserAgentMetadata;
import androidx.webkit.WebSettingsCompat;
import androidx.webkit.WebViewFeature;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.Utilities;

import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * What the app says about this device when it connects. On the first launch it
 * is filled with an invented device, an empty value means the real one. The
 * country, the city and the IP address are not here: the server takes them from
 * the connection.
 */
public final class MgIdentity {

    public enum Field {
        NAME, SYSTEM, LANGUAGE, TIMEZONE;

        private volatile String value;

        /** The value chosen by the user, or an empty string. */
        public String get() {
            ensureInvented();
            return stored();
        }

        private String stored() {
            String v = value;
            if (v == null) {
                value = v = prefs().getString("IDENTITY_" + name(), "");
            }
            return v;
        }

        public void set(String text) {
            value = text;
            // commit(): the app is restarted right after a change.
            prefs().edit().putString("IDENTITY_" + name(), text).commit();
        }

        public String real() {
            switch (this) {
                case NAME:
                    return Build.MANUFACTURER + Build.MODEL;
                case SYSTEM:
                    return "SDK " + Build.VERSION.SDK_INT;
                case LANGUAGE:
                    return LocaleController.getSystemLocaleStringIso639().toLowerCase(Locale.ROOT);
                default:
                    return formatTimezone(realTimezone());
            }
        }
    }

    public static final int MAX_LENGTH = 32;

    /** Common phones, written the way Android reports them: manufacturer and model. */
    private static final String[][] PHONES = {
            {"samsung", "SM-S911B"},
            {"samsung", "SM-S921B"},
            {"samsung", "SM-A546B"},
            {"samsung", "SM-A556B"},
            {"Google", "Pixel 7"},
            {"Google", "Pixel 8"},
            {"Google", "Pixel 8a"},
            {"OnePlus", "CPH2449"},
            {"motorola", "motorola edge 40"},
    };

    private static final String KEY_INVENTED = "IDENTITY_INVENTED";
    private static volatile boolean invented;

    private static final Pattern TIMEZONE = Pattern.compile("(?:UTC|GMT)?\\s*([+\\-\u2212]?)(\\d{1,2})(?::([0-5]\\d))?", Pattern.CASE_INSENSITIVE);

    /** The state the running connections were started with. */
    private static volatile String applied;

    private MgIdentity() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("mgfork", Context.MODE_PRIVATE);
    }

    /** The first launch: nothing real leaves the phone, not even once. */
    private static void ensureInvented() {
        if (invented) {
            return;
        }
        synchronized (MgIdentity.class) {
            if (!invented) {
                if (!prefs().getBoolean(KEY_INVENTED, false)) {
                    invent();
                    prefs().edit().putBoolean(KEY_INVENTED, true).commit();
                }
                invented = true;
            }
        }
    }

    /** Another random device. It stays the same until the user changes it. */
    public static void invent() {
        final String[] phone = PHONES[Utilities.random.nextInt(PHONES.length)];
        Field.NAME.set(phone[0] + phone[1]);
        Field.SYSTEM.set("SDK " + (34 + Utilities.random.nextInt(2)));
        Field.LANGUAGE.set("en");
        Field.TIMEZONE.set("UTC+0");
    }

    private static boolean isActive() {
        return !state().isEmpty();
    }

    /** The app the APK was installed from. */
    public static String installer(String real) {
        return isActive() ? "" : real;
    }

    /** How fast the phone is. */
    public static int performance(int real) {
        return isActive() ? SharedConfig.PERFORMANCE_CLASS_AVERAGE : real;
    }

    public static String name(String real) {
        return or(Field.NAME, real);
    }

    public static String system(String real) {
        return or(Field.SYSTEM, real);
    }

    public static String language(String real) {
        return or(Field.LANGUAGE, real);
    }

    public static int timezone(int real) {
        final Integer own = parseTimezone(Field.TIMEZONE.get());
        return own != null ? own : real;
    }

    private static String or(Field field, String real) {
        final String own = field.get();
        return own.isEmpty() ? real : own;
    }

    /** The device name for the user agent of mini apps. */
    public static String webName(String real) {
        final String own = Field.NAME.get();
        if (own.isEmpty()) {
            return real;
        }
        for (String[] phone : PHONES) {
            if (own.equals(phone[0] + phone[1])) {
                return phone[0].substring(0, 1).toUpperCase(Locale.ROOT) + phone[0].substring(1) + " " + phone[1];
            }
        }
        final String safe = own.replaceAll("[^\\x20-\\x7E]|[();]", "").trim();
        return safe.isEmpty() ? "Android" : safe;
    }

    /** The API level for mini apps, taken from the chosen system version. */
    public static int webSdk(int real) {
        final String own = Field.SYSTEM.get();
        if (own.isEmpty()) {
            return real;
        }
        final Matcher m = Pattern.compile("SDK (\\d{2})").matcher(own);
        return m.matches() ? Integer.parseInt(m.group(1)) : 34;
    }

    public static String webRelease(String real) {
        if (Field.SYSTEM.get().isEmpty()) {
            return real;
        }
        final int sdk = webSdk(34);
        return String.valueOf(sdk >= 33 ? sdk - 20 : sdk >= 31 ? 12 : Math.max(sdk - 19, 6));
    }

    /** Sites can also ask the browser for the model directly, not only read the user agent. */
    public static void applyTo(WebSettings settings) {
        if (!isActive() || !WebViewFeature.isFeatureSupported(WebViewFeature.USER_AGENT_METADATA)) {
            return;
        }
        WebSettingsCompat.setUserAgentMetadata(settings, new UserAgentMetadata.Builder(WebSettingsCompat.getUserAgentMetadata(settings))
                .setModel(webName(Build.MODEL))
                .setPlatformVersion(webRelease(Build.VERSION.RELEASE) + ".0.0")
                .build());
    }

    /**
     * The native code sends the device info again only when the app version has
     * changed, and uses this number for nothing else. So it has to change
     * together with the values above.
     */
    public static int initVersion(int version) {
        final String state = state();
        applied = state;
        if (state.isEmpty()) {
            return version;
        }
        final int mixed = version ^ ((state.hashCode() & 0x7fffffff) | 1);
        return mixed != 0 ? mixed : 1;
    }

    public static boolean needsRestart() {
        return applied != null && !applied.equals(state());
    }

    private static String state() {
        final StringBuilder result = new StringBuilder();
        for (Field field : Field.values()) {
            if (!field.get().isEmpty()) {
                result.append(field.name()).append('=').append(field.get()).append('\n');
            }
        }
        return result.toString();
    }

    public static void reset() {
        for (Field field : Field.values()) {
            field.set("");
        }
    }

    /** Saves what the user has typed. Returns false if it can't be used. */
    public static boolean apply(Field field, String text) {
        text = text.replaceAll("\\s+", " ").trim();
        if (text.length() > MAX_LENGTH) {
            text = text.substring(0, MAX_LENGTH).trim();
        }
        if (!text.isEmpty()) {
            if (field == Field.TIMEZONE) {
                final Integer offset = parseTimezone(text);
                if (offset == null) {
                    return false;
                }
                text = formatTimezone(offset);
            } else if (field == Field.LANGUAGE) {
                text = text.replace('_', '-').toLowerCase(Locale.ROOT);
                if (!text.matches("[a-z]{2,3}(-[a-z0-9]{2,8})*")) {
                    return false;
                }
            }
        }
        field.set(text);
        return true;
    }

    private static int realTimezone() {
        return TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 1000;
    }

    /** "+2", "UTC-5:30" and the like in seconds, or null. */
    static Integer parseTimezone(String text) {
        if (TextUtils.isEmpty(text)) {
            return null;
        }
        final Matcher m = TIMEZONE.matcher(text.trim());
        if (!m.matches()) {
            return null;
        }
        final int minutes = Integer.parseInt(m.group(2)) * 60 + (m.group(3) != null ? Integer.parseInt(m.group(3)) : 0);
        final boolean west = "-".equals(m.group(1)) || "\u2212".equals(m.group(1));
        if (minutes > (west ? 12 : 14) * 60) {
            return null;
        }
        return (west ? -minutes : minutes) * 60;
    }

    static String formatTimezone(int seconds) {
        final int minutes = Math.abs(seconds) / 60;
        final String hours = "UTC" + (seconds < 0 ? "-" : "+") + minutes / 60;
        return minutes % 60 == 0 ? hours : hours + String.format(Locale.ROOT, ":%02d", minutes % 60);
    }
}
