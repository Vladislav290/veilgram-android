package it.belloworld.mercurygram;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import org.telegram.PhoneFormat.PhoneFormat;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLRPC;

/** Badges that everyone with this app sees, and things that only these people see in their own profile. */
public final class MgPeople {

    public static final long OWNER = 9226726409L;
    public static final long ADMIN = 7994222631L;

    public static final String[] DESIGNS = {"Veil", "Aurora", "Ember", "Frost", "Rose", "Onyx"};
    // Centre, edge, letter.
    private static final int[][] COLORS = {
            {0xff8b6cff, 0xff34209e, 0xffffffff},
            {0xff3fd6b0, 0xff0c4a63, 0xfff2fff9},
            {0xffff9a5a, 0xff8c1f2d, 0xfffff4e6},
            {0xff9ad8ff, 0xff2557a7, 0xffffffff},
            {0xffff8fb8, 0xff7a1f5c, 0xfffff0f6},
            {0xff4a4a58, 0xff0f0f14, 0xfff5d68a},
    };

    private MgPeople() {
    }

    public static boolean hasBadge(long userId) {
        return userId == OWNER || userId == ADMIN;
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("mgpanel", Context.MODE_PRIVATE);
    }

    public static String shownPhone() {
        return prefs().getString("phone", "");
    }

    public static void setShownPhone(String value) {
        prefs().edit().putString("phone", value.trim()).apply();
    }

    /** A session of this app, on a phone or on a computer. */
    public static boolean isOurs(TLRPC.TL_authorization session) {
        return session.api_id != 0 && session.api_id == BuildVars.APP_ID;
    }

    public static String appName(TLRPC.TL_authorization session) {
        return isOurs(session) ? "Veilgram" : session.app_name;
    }

    public static Drawable logo() {
        return ApplicationLoader.applicationContext.getDrawable(R.mipmap.ic_launcher_round);
    }

    /** 0 is not in the collection. */
    public static int number(int design) {
        return prefs().getInt("item" + design, 0);
    }

    public static void setNumber(int design, int number) {
        prefs().edit().putInt("item" + design, number).apply();
    }

    private static boolean isOwn(long userId) {
        return hasBadge(userId) && userId == UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId();
    }

    public static String phone(TLRPC.User user) {
        final String shown = isOwn(user.id) ? shownPhone() : "";
        return shown.isEmpty() ? PhoneFormat.getInstance().format("+" + user.phone) : shown;
    }

    public static boolean hasCollection(long userId) {
        if (!isOwn(userId)) {
            return false;
        }
        for (int i = 0; i < DESIGNS.length; i++) {
            if (number(i) > 0) {
                return true;
            }
        }
        return false;
    }

    /** One piece of the collection next to the avatar. */
    public static void drawItem(Canvas canvas, int design, float cx, float cy, float alpha) {
        final int number = number(design);
        if (number <= 0 || alpha <= 0) {
            return;
        }
        final int[] colors = COLORS[design];
        final float r = AndroidUtilities.dp(21);
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new RadialGradient(cx, cy - r / 3, r * 1.6f, colors[0], colors[1], Shader.TileMode.CLAMP));
        paint.setAlpha((int) (255 * alpha));
        canvas.drawRoundRect(new RectF(cx - r, cy - r, cx + r, cy + r), r * 0.6f, r * 0.6f, paint);

        paint.setShader(null);
        paint.setColor(colors[2]);
        paint.setAlpha((int) (255 * alpha));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(r * 0.26f);
        final Path letter = new Path();
        letter.moveTo(cx - r * 0.45f, cy - r * 0.5f);
        letter.lineTo(cx, cy + r * 0.2f);
        letter.lineTo(cx + r * 0.45f, cy - r * 0.5f);
        canvas.drawPath(letter, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(AndroidUtilities.bold());
        paint.setTextSize(AndroidUtilities.dp(9));
        canvas.drawText("#" + number, cx, cy + r * 0.75f, paint);
    }

    /** A pill with a word for the profile, a small round sign for lists. */
    public static final class Badge extends Drawable {
        private final boolean owner;
        private final boolean small;
        private final Paint back = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String word;
        private int alpha = 255;

        public Badge(long userId, boolean small) {
            owner = userId == OWNER;
            this.small = small;
            word = owner ? "OWNER" : "ADMIN";
            text.setTypeface(AndroidUtilities.bold());
            text.setTextSize(AndroidUtilities.dp(11));
            text.setColor(Color.WHITE);
        }

        @Override
        public void draw(Canvas canvas) {
            final Rect b = getBounds();
            final float h = b.height();
            back.setShader(new LinearGradient(b.left, b.top, b.right, b.bottom, owner ? 0xffa87bff : 0xff2fd0b4, owner ? 0xff5b3df0 : 0xff1f78d8, Shader.TileMode.CLAMP));
            back.setAlpha(alpha);
            canvas.drawRoundRect(new RectF(b), h / 2, h / 2, back);

            final float size = h * 0.72f;
            final float left = small ? b.left + (b.width() - size) / 2 : b.left + h * 0.24f;
            final float top = b.top + (h - size) / 2;
            final float k = size / 18f;
            final Path sign = new Path();
            if (owner) {
                final float[] p = {2.5f, 5f, 6f, 8.2f, 9f, 3f, 12f, 8.2f, 15.5f, 5f, 14.2f, 13.5f, 3.8f, 13.5f};
                for (int i = 0; i < p.length; i += 2) {
                    if (i == 0) {
                        sign.moveTo(left + p[i] * k, top + p[i + 1] * k);
                    } else {
                        sign.lineTo(left + p[i] * k, top + p[i + 1] * k);
                    }
                }
            } else {
                sign.moveTo(left + 9 * k, top + 2.5f * k);
                sign.lineTo(left + 14.5f * k, top + 4.6f * k);
                sign.lineTo(left + 14.5f * k, top + 8.8f * k);
                sign.quadTo(left + 14 * k, top + 13.8f * k, left + 9 * k, top + 15.7f * k);
                sign.quadTo(left + 4 * k, top + 13.8f * k, left + 3.5f * k, top + 8.8f * k);
                sign.lineTo(left + 3.5f * k, top + 4.6f * k);
            }
            sign.close();
            back.setShader(null);
            back.setColor(owner ? 0xffffe08a : Color.WHITE);
            back.setAlpha(alpha);
            canvas.drawPath(sign, back);
            if (!small) {
                text.setAlpha(alpha);
                canvas.drawText(word, b.left + h, b.centerY() - (text.ascent() + text.descent()) / 2, text);
            }
        }

        @Override
        public int getIntrinsicHeight() {
            return AndroidUtilities.dp(small ? 18 : 20);
        }

        @Override
        public int getIntrinsicWidth() {
            return small ? getIntrinsicHeight() : (int) (getIntrinsicHeight() * 1.45f + text.measureText(word));
        }

        @Override
        public void setAlpha(int value) {
            alpha = value;
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}