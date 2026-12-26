package it.belloworld.mercurygram.ui;

import android.app.Activity;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;

import java.util.ArrayList;

/**
 * Card with what Telegram itself sends this account about a profile. Reads
 * only data already loaded for the open profile: no lookups, no other sources.
 */
public final class MgPeerInfo {

    private MgPeerInfo() {
    }

    public static boolean show(BaseFragment fragment, int account, long userId, long chatId, long shownId) {
        final Activity activity = fragment.getParentActivity();
        if (activity == null) {
            return false;
        }
        final String text = describe(account, userId, chatId, shownId);
        fragment.showDialog(new AlertDialog.Builder(activity)
                .setTitle(MgForkSettingsActivity.str("Данные профиля", "Profile data"))
                .setMessage(text)
                .setNegativeButton(LocaleController.getString(R.string.Close), null)
                .setPositiveButton(LocaleController.getString(R.string.Copy), (d, w) -> AndroidUtilities.addToClipboard(text))
                .create());
        return true;
    }

    private static String describe(int account, long userId, long chatId, long shownId) {
        final MessagesController controller = MessagesController.getInstance(account);
        final StringBuilder out = new StringBuilder();
        line(out, "ID", Long.toString(shownId));
        if (userId != 0) {
            final TLRPC.User user = controller.getUser(userId);
            if (user == null) {
                return out.toString().trim();
            }
            usernames(out, user.username, user.usernames);
            if (user.photo != null && user.photo.dc_id != 0) {
                line(out, MgForkSettingsActivity.str("Дата-центр (по фото)", "Data center (from photo)"), "DC" + user.photo.dc_id);
            }
            line(out, MgForkSettingsActivity.str("Бот", "Bot"), yes(user.bot));
            line(out, "Premium", yes(user.premium));
            line(out, MgForkSettingsActivity.str("Верифицирован", "Verified"), yes(user.verified));
            line(out, MgForkSettingsActivity.str("Метка «скам»", "Marked as scam"), yes(user.scam));
            line(out, MgForkSettingsActivity.str("Метка «фейк»", "Marked as fake"), yes(user.fake));
            final TLRPC.PeerSettings settings = controller.getPeerSettings(userId);
            if (settings != null) {
                line(out, MgForkSettingsActivity.str("Регистрация", "Registered"), settings.registration_month);
                date(out, MgForkSettingsActivity.str("Имя изменено", "Name changed"), settings.name_change_date);
                date(out, MgForkSettingsActivity.str("Фото изменено", "Photo changed"), settings.photo_change_date);
            }
        } else {
            final TLRPC.Chat chat = controller.getChat(chatId);
            if (chat == null) {
                return out.toString().trim();
            }
            usernames(out, chat.username, chat.usernames);
            if (chat.photo != null && chat.photo.dc_id != 0) {
                line(out, MgForkSettingsActivity.str("Дата-центр (по фото)", "Data center (from photo)"), "DC" + chat.photo.dc_id);
            }
            date(out, chat.creator
                    ? MgForkSettingsActivity.str("Создан", "Created")
                    : MgForkSettingsActivity.str("Создан или дата вступления", "Created, or the date you joined"), chat.date);
            line(out, MgForkSettingsActivity.str("Верифицирован", "Verified"), yes(chat.verified));
            line(out, MgForkSettingsActivity.str("Метка «скам»", "Marked as scam"), yes(chat.scam));
            line(out, MgForkSettingsActivity.str("Метка «фейк»", "Marked as fake"), yes(chat.fake));
            final TLRPC.ChatFull full = controller.getChatFull(chatId);
            if (full != null) {
                if (full.participants_count > 0) {
                    line(out, MgForkSettingsActivity.str("Участники", "Members"), Integer.toString(full.participants_count));
                }
                if (full.linked_chat_id != 0) {
                    line(out, MgForkSettingsActivity.str("Связанный чат", "Linked chat"), Long.toString(full.linked_chat_id));
                }
            }
        }
        return out.toString().trim();
    }

    private static void usernames(StringBuilder out, String main, ArrayList<TLRPC.TL_username> all) {
        final ArrayList<String> names = new ArrayList<>();
        if (!TextUtils.isEmpty(main)) {
            names.add("@" + main);
        }
        if (all != null) {
            for (TLRPC.TL_username name : all) {
                final String value = "@" + name.username;
                if (!TextUtils.isEmpty(name.username) && !names.contains(value)) {
                    names.add(value);
                }
            }
        }
        line(out, MgForkSettingsActivity.str("Юзернеймы", "Usernames"), TextUtils.join(", ", names));
    }

    private static String yes(boolean value) {
        return value ? MgForkSettingsActivity.str("да", "yes") : null;
    }

    private static void date(StringBuilder out, String name, int date) {
        if (date > 0) {
            line(out, name, LocaleController.formatDateTime(date, true));
        }
    }

    private static void line(StringBuilder out, String name, String value) {
        if (!TextUtils.isEmpty(value)) {
            out.append(name).append(": ").append(value).append('\n');
        }
    }
}
