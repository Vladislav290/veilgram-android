package it.belloworld.mercurygram;

import android.content.SharedPreferences;

import it.belloworld.mercurygram.ui.MgForkSettingsActivity;

/** The fork's own themes. The files in assets come from make-themes.py. */
public enum MgThemes {
    LAVENDER("veil_lavender", false, "Лаванда", "Lavender", 0xfffaf7ff, 0xffeee8fb, 0xff653dbe),
    VIOLET("veil_violet", true, "Фиалка", "Violet", 0xff1c1a25, 0xff302e3f, 0xff653dbe),
    AMOLED("veil_amoled", true, "AMOLED", "AMOLED", 0xff000000, 0xff17141f, 0xff653dbe),
    MIDNIGHT("veil_midnight", true, "Полночь", "Midnight", 0xff131c28, 0xff233144, 0xff0f5db0),
    SUNSET("veil_sunset", true, "Закат", "Sunset", 0xff241817, 0xff3e2b2a, 0xffa62a32);

    /** The name the app stores, never shown. */
    public final String key;
    public final String asset;
    public final boolean dark;
    public final int background;
    public final int in;
    public final int out;
    private final String ru;
    private final String en;

    MgThemes(String file, boolean dark, String ru, String en, int background, int in, int out) {
        this.key = "Veil " + en;
        this.asset = file + ".attheme";
        this.dark = dark;
        this.ru = ru;
        this.en = en;
        this.background = background;
        this.in = in;
        this.out = out;
    }

    public String title() {
        return MgForkSettingsActivity.str(ru, en);
    }

    public static MgThemes of(String key) {
        for (MgThemes theme : values()) {
            if (theme.key.equals(key)) {
                return theme;
            }
        }
        return null;
    }

    /** The first launch: our light and dark themes instead of the stock ones. */
    public static void applyDefaults(SharedPreferences main, SharedPreferences config) {
        if (main.contains("theme") || config.contains("lastDayTheme") || config.contains("lastDarkTheme")) {
            return;
        }
        main.edit().putString("theme", LAVENDER.key).putString("nighttheme", VIOLET.key).commit();
        config.edit().putString("lastDayTheme", LAVENDER.key).putString("lastDarkTheme", VIOLET.key).commit();
    }
}
