package io.github.veilgram.shots;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Method;
import java.util.List;

/** Opens the screens of the real release build, without an account, and takes pictures for the README. */
public class Shots extends Instrumentation {
    private static final String UI = "it.belloworld.mercurygram.ui.";
    private Activity activity;
    private File folder;
    private int good;

    @Override
    public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        start();
    }

    @Override
    public void onStart() {
        folder = new File(getTargetContext().getExternalFilesDir(null), "shots");
        folder.mkdirs();
        ActivityMonitor monitor = addMonitor("org.telegram.ui.LaunchActivity", null, false);
        Intent intent = new Intent(Intent.ACTION_MAIN).setClassName(getTargetContext(), "org.telegram.ui.LaunchActivity");
        getTargetContext().startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        activity = monitor.waitForActivityWithTimeout(60000);
        pause(9000);
        save("intro");

        for (String look : new String[]{"Lavender", "Violet", "AMOLED", "Midnight", "Sunset"}) {
            theme(look);
            String end = "-" + look.toLowerCase();
            take("hub" + end, () -> make("MgHubActivity"));
            take("theme" + end, () -> page("THEME"));
            take("ghost" + end, () -> make("MgForkSettingsActivity"));
            if (look.equals("Lavender") || look.equals("Violet")) {
                take("welcome" + end, () -> make("MgWelcomeActivity"));
                take("font" + end, () -> page("FONT"));
                take("privacy" + end, () -> page("PRIVACY"));
                take("speed" + end, () -> page("SPEED"));
                take("tor" + end, () -> make("MgTorSettingsActivity"));
                take("device" + end, () -> make("MgIdentityActivity"));
            }
        }
        // Last: it draws sample messages and may not live without an account.
        take("chat", () -> type("org.telegram.ui.ThemeActivity").getConstructor(int.class).newInstance(0));
        Bundle result = new Bundle();
        result.putInt("pictures", good);
        finish(Activity.RESULT_OK, result);
    }

    private interface Maker {
        Object make() throws Exception;
    }

    private Class<?> type(String name) throws Exception {
        return Class.forName(name, true, getTargetContext().getClassLoader());
    }

    private Object make(String name) throws Exception {
        return type(UI + name).getConstructor().newInstance();
    }

    private Object page(String name) throws Exception {
        Class<?> pages = type(UI + "MgWelcomeActivity$Page");
        for (Object page : pages.getEnumConstants()) {
            if (((Enum<?>) page).name().equals(name)) return type(UI + "MgWelcomeActivity").getConstructor(pages).newInstance(page);
        }
        throw new IllegalStateException(name);
    }

    private void theme(String title) {
        onUi("theme " + title, () -> {
            Class<?> welcome = type("it.belloworld.mercurygram.MgWelcome");
            Object object = welcome.getField("INSTANCE").get(null);
            for (Object look : (List<?>) welcome.getMethod("looks").invoke(object)) {
                if (look.getClass().getMethod("getTitle").invoke(look).equals(title)) {
                    welcome.getMethod("apply", look.getClass()).invoke(object, look);
                    return null;
                }
            }
            throw new IllegalStateException("no theme " + title);
        });
        pause(1500);
    }

    /** The names in LaunchActivity are shortened by R8, so the method is found by its parameters. */
    private void take(String name, Maker maker) {
        boolean shown = onUi(name, () -> {
            Object screen = maker.make();
            Class<?> base = screen.getClass();
            while (base.getSuperclass() != Object.class) base = base.getSuperclass();
            for (Method method : activity.getClass().getDeclaredMethods()) {
                Class<?>[] p = method.getParameterTypes();
                if (method.getReturnType() == boolean.class && p.length == 3 && p[0] == base && p[1] == boolean.class && p[2] == boolean.class) {
                    method.setAccessible(true);
                    method.invoke(activity, screen, false, true);
                    return null;
                }
            }
            throw new NoSuchMethodException("presentFragment");
        });
        if (!shown) return;
        pause(2200);
        save(name);
    }

    private boolean onUi(String what, Maker work) {
        Throwable[] error = {null};
        runOnMainSync(() -> {
            try {
                work.make();
            } catch (Throwable e) {
                error[0] = e;
            }
        });
        if (error[0] != null) Log.e("VeilShots", what, error[0]);
        return error[0] == null;
    }

    private void save(String name) {
        Bitmap picture = getUiAutomation().takeScreenshot();
        if (picture == null) return;
        try (FileOutputStream out = new FileOutputStream(new File(folder, name + ".png"))) {
            picture.compress(Bitmap.CompressFormat.PNG, 100, out);
            good++;
            Log.i("VeilShots", "saved " + name);
        } catch (Exception e) {
            Log.e("VeilShots", name, e);
        }
    }

    private static void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
        }
    }
}
