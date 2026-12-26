package it.belloworld.mercurygram;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LiteMode;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;
import org.telegram.tgnet.tl.TL_phone;
import org.telegram.tgnet.tl.TL_stories;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Fork-only settings (device-wide) and the single point where ghost mode and
 * the telemetry block act on outgoing requests, see {@link #intercept}.
 */
public final class MgFork {

    public enum Flag {
        GHOST_READ(false),
        GHOST_ONLINE(false),
        GHOST_TYPING(false),
        GHOST_STORIES(false),
        BLOCK_TELEMETRY(true),
        MUTE_NOTIFICATIONS(false),
        MUTE_IN_CHAT_SOUNDS(false),
        HIDE_NEWS(true),
        SIMPLE_MENU(true);

        private final boolean def;
        private volatile Boolean value;

        Flag(boolean def) {
            this.def = def;
        }

        public boolean on() {
            Boolean v = value;
            if (v == null) {
                value = v = prefs().getBoolean(name(), def);
            }
            return v;
        }

        public void set(boolean on) {
            value = on;
            // commit(): a crash must not silently revert a privacy switch.
            prefs().edit().putBoolean(name(), on).commit();
        }
    }

    public static final int AVATAR_ROUND = 0;
    public static final int AVATAR_ROUNDED = 1;
    public static final int AVATAR_SQUARE = 2;

    private static final String KEY_AVATAR_SHAPE = "AVATAR_SHAPE";
    private static volatile int avatarShape = -1;

    /** Requests that pass even in ghost mode; an entry is consumed when the request goes out. */
    private static final Set<TLObject> allowed = Collections.synchronizedSet(
            Collections.newSetFromMap(new IdentityHashMap<>()));

    private MgFork() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("mgfork", Context.MODE_PRIVATE);
    }

    public static int avatarShape() {
        if (avatarShape < 0) {
            avatarShape = prefs().getInt(KEY_AVATAR_SHAPE, AVATAR_ROUND);
        }
        return avatarShape;
    }

    public static void setAvatarShape(int shape) {
        avatarShape = shape;
        prefs().edit().putInt(KEY_AVATAR_SHAPE, shape).apply();
    }

    public static final int BOOST_OFF = 0;
    public static final int BOOST_FAST = 1;
    public static final int BOOST_MAX = 2;

    private static final String KEY_BOOST = "TRANSFER_BOOST";
    private static volatile int boost = -1;

    /** How many connections and how much data in flight a file starts with. */
    public static int boost() {
        if (boost < 0) {
            boost = prefs().getInt(KEY_BOOST, BOOST_FAST);
        }
        return boost;
    }

    public static void setBoost(int value) {
        boost = value;
        prefs().edit().putInt(KEY_BOOST, value).apply();
    }

    /** Has to stay a power of two, connections are picked by a mask. */
    public static int downloadConnections(int def) {
        switch (boost()) {
            case BOOST_FAST:
                return Math.max(def, 4);
            case BOOST_MAX:
                return Math.max(def, ConnectionsManager.DownloadConnectionsCount);
            default:
                return def;
        }
    }

    public static int downloadBudget(int def) {
        switch (boost()) {
            case BOOST_FAST:
                return Math.max(def, 6 * 1024 * 1024);
            case BOOST_MAX:
                return Math.max(def, 16 * 1024 * 1024);
            default:
                return def;
        }
    }

    public static final int ENERGY_OFF = 0;
    public static final int ENERGY_PARTIAL = 1;
    public static final int ENERGY_FULL = 2;

    /** The energy mode is Telegram's own power saving page set in one tap. */
    public static int energy() {
        final int flags = LiteMode.getValue(true);
        return flags == 0 ? ENERGY_FULL : flags == LiteMode.PRESET_LOW ? ENERGY_PARTIAL : ENERGY_OFF;
    }

    public static void setEnergy(int mode) {
        LiteMode.setAllFlags(mode == ENERGY_FULL ? 0 : mode == ENERGY_PARTIAL ? LiteMode.PRESET_LOW : LiteMode.PRESET_HIGH);
    }

    /** Chat list avatar radius in px; {@code def} is the stock one. */
    public static int avatarRadius(int def) {
        switch (avatarShape()) {
            case AVATAR_ROUNDED:
                return Math.min(def, AndroidUtilities.dp(14));
            case AVATAR_SQUARE:
                return Math.min(def, AndroidUtilities.dp(4));
            default:
                return def;
        }
    }

    public static boolean isGhost() {
        return Flag.GHOST_READ.on() && Flag.GHOST_ONLINE.on() && Flag.GHOST_TYPING.on() && Flag.GHOST_STORIES.on();
    }

    public static void setGhost(boolean on) {
        Flag.GHOST_READ.set(on);
        Flag.GHOST_TYPING.set(on);
        Flag.GHOST_STORIES.set(on);
        setGhostOnline(on);
    }

    public static void setGhostOnline(boolean on) {
        Flag.GHOST_ONLINE.set(on);
        if (on) {
            for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                if (UserConfig.getInstance(a).isClientActivated()) {
                    sendOffline(a);
                }
            }
        }
    }

    /**
     * Lets one read request through. Used for self-destructing content: its
     * timer runs on the sender's side too and must start when it is opened.
     */
    public static void allow(TLObject request) {
        allowed.add(request);
    }

    private static void sendOffline(int account) {
        TL_account.updateStatus req = new TL_account.updateStatus();
        req.offline = true;
        ConnectionsManager.getInstance(account).sendRequest(req, (response, error) -> {
        });
    }

    /**
     * Called for every outgoing request. Returns whether the request must not
     * be sent; its callback then gets an error, so no caller waits forever and
     * pending read tasks are not replayed on the next launch.
     */
    public static boolean intercept(int account, TLObject request, RequestDelegate callback) {
        if (allowed.remove(request)) {
            return false;
        }
        if (request instanceof TL_account.updateStatus) {
            // Rewritten instead of dropped: the caller's state machine keeps running.
            if (Flag.GHOST_ONLINE.on()) {
                ((TL_account.updateStatus) request).offline = true;
            }
            return false;
        }
        if (request instanceof TLRPC.TL_messages_getMessagesViews) {
            if (Flag.GHOST_READ.on()) {
                ((TLRPC.TL_messages_getMessagesViews) request).increment = false;
            }
            return false;
        }
        if (Flag.GHOST_ONLINE.on() && isSend(request)) {
            // The server marks the account online on every send.
            AndroidUtilities.runOnUIThread(() -> {
                if (Flag.GHOST_ONLINE.on()) {
                    sendOffline(account);
                }
            }, 1500);
            return false;
        }
        if (Flag.GHOST_READ.on() && isRead(request)
                || Flag.GHOST_TYPING.on() && isTyping(request)
                || Flag.GHOST_STORIES.on() && isStoryView(request)
                || Flag.BLOCK_TELEMETRY.on() && isTelemetry(request)) {
            if (callback != null) {
                TLRPC.TL_error error = new TLRPC.TL_error();
                error.code = 400;
                error.text = "MG_BLOCKED";
                callback.run(null, error);
            }
            return true;
        }
        return false;
    }

    private static boolean isSend(TLObject r) {
        return r instanceof TLRPC.TL_messages_sendMessage
                || r instanceof TLRPC.TL_messages_sendMedia
                || r instanceof TLRPC.TL_messages_sendMultiMedia
                || r instanceof TLRPC.TL_messages_forwardMessages
                || r instanceof TLRPC.TL_messages_sendInlineBotResult
                || r instanceof TLRPC.TL_messages_sendReaction;
    }

    private static boolean isRead(TLObject r) {
        return r instanceof TLRPC.TL_messages_readHistory
                || r instanceof TLRPC.TL_channels_readHistory
                || r instanceof TLRPC.TL_messages_readDiscussion
                || r instanceof TLRPC.TL_messages_readSavedHistory
                || r instanceof TLRPC.TL_messages_readEncryptedHistory
                || r instanceof TLRPC.TL_messages_readMessageContents
                || r instanceof TLRPC.TL_channels_readMessageContents;
    }

    private static boolean isTyping(TLObject r) {
        return r instanceof TLRPC.TL_messages_setTyping
                || r instanceof TLRPC.TL_messages_setEncryptedTyping;
    }

    private static boolean isStoryView(TLObject r) {
        return r instanceof TL_stories.TL_stories_readStories
                || r instanceof TL_stories.TL_stories_incrementStoryViews;
    }

    private static boolean isTelemetry(TLObject r) {
        return r instanceof TLRPC.TL_help_saveAppLog
                || r instanceof TLRPC.TL_messages_reportReadMetrics
                || r instanceof TLRPC.TL_messages_reportFeedEvents
                || r instanceof TLRPC.TL_messages_reportMusicListen
                || r instanceof TL_phone.saveCallDebug
                || r instanceof TL_phone.saveCallLog
                || r instanceof TL_account.reportSimBindDiagnostics;
    }
}
