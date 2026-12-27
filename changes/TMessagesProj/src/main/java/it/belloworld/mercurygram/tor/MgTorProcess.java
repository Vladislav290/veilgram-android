package it.belloworld.mercurygram.tor;

import android.app.Application;
import android.os.Build;

import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Tells the process of Tor from the one of the client. */
public final class MgTorProcess {

    private MgTorProcess() {
    }

    public static boolean isCurrent() {
        return name().endsWith(":tor");
    }

    private static String name() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return Application.getProcessName();
        }
        try (InputStream input = new FileInputStream("/proc/self/cmdline")) {
            final byte[] buffer = new byte[256];
            final int length = Math.max(0, input.read(buffer));
            int end = 0;
            while (end < length && buffer[end] != 0) {
                end++;
            }
            return new String(buffer, 0, end, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "";
        }
    }
}
