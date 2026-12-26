package it.belloworld.mercurygram.ui;

import android.view.View;
import android.widget.Toast;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.NotificationsController;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

import it.belloworld.mercurygram.MgAccountConfig;
import it.belloworld.mercurygram.MgFonts;
import it.belloworld.mercurygram.MgFork;
import it.belloworld.mercurygram.MgFork.Flag;

/** Fork settings: ghost mode, hardening, telemetry and bloat, notifications, interface. */
public class MgForkSettingsActivity extends UniversalFragment {

    private static final int ID_GHOST_ALL = 1;
    private static final int ID_GHOST_READ = 2;
    private static final int ID_GHOST_ONLINE = 3;
    private static final int ID_GHOST_TYPING = 4;
    private static final int ID_GHOST_STORIES = 5;
    private static final int ID_SAVE_DELETED = 6;
    private static final int ID_HARDEN = 10;
    private static final int ID_TELEMETRY = 20;
    private static final int ID_ADS = 21;
    private static final int ID_NEWS = 22;
    private static final int ID_STORIES = 23;
    private static final int ID_PREMIUM = 24;
    private static final int ID_AI = 25;
    private static final int ID_MUTE = 30;
    private static final int ID_SOUNDS = 31;
    private static final int ID_AVATARS = 40;
    private static final int ID_FONT = 41;
    private static final int ID_ALL_TAB = 42;
    private static final int ID_THEME = 43;
    private static final int ID_SIMPLE = 44;
    private static final int ID_BOOST = 50;
    private static final int ID_ENERGY = 51;

    public static String str(String ru, String en) {
        return it.belloworld.mercurygram.MgLang.pick(ru, en);
    }

    @Override
    protected CharSequence getTitle() {
        return str("Призрак и чистка", "Ghost & cleanup");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        final MgAccountConfig mg = getUserConfig().mg;

        items.add(UItem.asHeader(str("Режим призрака", "Ghost mode")));
        items.add(UItem.asCheck(ID_GHOST_ALL, str("Включить всё", "Enable everything")).setChecked(MgFork.isGhost()));
        items.add(UItem.asCheck(ID_GHOST_READ, str("Не отмечать прочитанным", "Don't send read receipts")).setChecked(Flag.GHOST_READ.on()));
        items.add(UItem.asCheck(ID_GHOST_ONLINE, str("Скрывать «в сети»", "Don't show online")).setChecked(Flag.GHOST_ONLINE.on()));
        items.add(UItem.asCheck(ID_GHOST_TYPING, str("Скрывать «печатает»", "Don't show typing")).setChecked(Flag.GHOST_TYPING.on()));
        items.add(UItem.asCheck(ID_GHOST_STORIES, str("Смотреть истории незаметно", "View stories silently")).setChecked(Flag.GHOST_STORIES.on()));
        items.add(UItem.asCheck(ID_SAVE_DELETED, str("Хранить удалённые и правки", "Keep deleted and edited messages")).setChecked(mg.savedMessagesHistory));
        items.add(UItem.asShadow(str(
                "На других устройствах чаты останутся непрочитанными. После отправки сообщения «в сети» может мелькнуть на секунду. Исчезающие сообщения отмечаются открытыми как обычно.",
                "Chats stay unread on your other devices. Sending a message may show you online for a second. Self-destructing messages are still reported as opened.")));

        items.add(UItem.asHeader(str("Скорость и батарея", "Speed and battery")));
        items.add(UItem.asButton(ID_BOOST, str("Скорость передачи", "Transfer speed"), boostLabel()));
        items.add(UItem.asButton(ID_ENERGY, str("Экономия энергии", "Energy saving"), energyLabel()));
        items.add(UItem.asShadow(str(
                "Максимальная скорость берёт больше памяти и заряда. Аккаунты без Premium ограничивает ещё и сам Telegram. Частичная экономия убирает лишние анимации, полная убирает все.",
                "Maximum speed uses more memory and battery. Accounts without Premium are also limited by Telegram itself. Partial saving turns off extra animations, full turns off all of them.")));

        items.add(UItem.asHeader(str("Безопасность", "Security")));        items.add(UItem.asButton(ID_HARDEN, str("Включить усиленную защиту", "Apply hardening"),
                hardened(mg) ? str("Включена", "On") : ""));
        items.add(UItem.asShadow(str(
                "Без превью ссылок и облачных черновиков, очистка ссылок от слежки, подтверждение t.me-ссылок, частая смена сетевых ключей. По отдельности всё меняется в настройках Veilgram.",
                "No link previews or cloud drafts, tracking stripped from links, t.me links confirmed, network keys rotated often. Each one can be changed in Veilgram settings.")));

        items.add(UItem.asHeader(str("Телеметрия и лишнее", "Telemetry and bloat")));
        items.add(UItem.asCheck(ID_TELEMETRY, str("Блокировать телеметрию", "Block telemetry")).setChecked(Flag.BLOCK_TELEMETRY.on()));
        items.add(UItem.asCheck(ID_ADS, str("Убрать рекламу", "Remove ads")).setChecked(SharedConfig.removeAdsAndProxySponsor));
        items.add(UItem.asCheck(ID_NEWS, str("Скрыть вкладку «Новости»", "Hide the News tab")).setChecked(Flag.HIDE_NEWS.on()));
        items.add(UItem.asCheck(ID_STORIES, str("Скрыть истории", "Hide stories")).setChecked(mg.hideStories));
        items.add(UItem.asCheck(ID_PREMIUM, str("Скрыть рекламу Premium", "Hide Premium promo")).setChecked(mg.hidePremiumPromo));
        items.add(UItem.asCheck(ID_AI, str("Скрыть ИИ-функции", "Hide AI features")).setChecked(mg.disableAiEditor && mg.disableAiSummary));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(str("Уведомления", "Notifications")));
        items.add(UItem.asCheck(ID_MUTE, str("Отключить все уведомления", "Turn off all notifications")).setChecked(Flag.MUTE_NOTIFICATIONS.on()));
        items.add(UItem.asCheck(ID_SOUNDS, str("Отключить звуки в чате", "Turn off in-chat sounds")).setChecked(Flag.MUTE_IN_CHAT_SOUNDS.on()));
        items.add(UItem.asShadow(str("Входящие звонки продолжают звонить.", "Incoming calls still ring.")));

        items.add(UItem.asHeader(str("Интерфейс", "Interface")));
        items.add(UItem.asButton(ID_AVATARS, str("Аватарки в списке чатов", "Chat list avatars"), avatarLabel()));
        items.add(UItem.asButton(ID_THEME, str("Тема", "Theme")));
        items.add(UItem.asButton(ID_FONT, str("Шрифт", "Font"), MgFonts.chosenFamily() == MgFonts.Family.SYSTEM ? str("Шрифт телефона", "Font of the phone") : MgFonts.chosenFamily().getTitle()));
        items.add(UItem.asCheck(ID_SIMPLE, str("Короткое меню настроек", "Short settings menu")).setChecked(Flag.SIMPLE_MENU.on()));
        items.add(UItem.asCheck(ID_ALL_TAB, str("Скрыть папку «Все чаты»", "Hide the All Chats tab")).setChecked(mg.hideAllTab));
        items.add(UItem.asShadow(str("Часть изменений видна после перезапуска.", "Some changes show after a restart.")));
    }

    private static boolean hardened(MgAccountConfig mg) {
        return mg.disableLinkPreviews && mg.disableCloudDrafts && mg.stripTrackingParams
                && mg.confirmInternalLinks && SharedConfig.reduceTrackingFingerprint;
    }

    private static String boostLabel() {
        switch (MgFork.boost()) {
            case MgFork.BOOST_FAST:
                return str("Быстрая", "Fast");
            case MgFork.BOOST_MAX:
                return str("Максимальная", "Maximum");
            default:
                return str("Обычная", "Normal");
        }
    }

    private static String energyLabel() {
        switch (MgFork.energy()) {
            case MgFork.ENERGY_PARTIAL:
                return str("Частичная", "Partial");
            case MgFork.ENERGY_FULL:
                return str("Полная", "Full");
            default:
                return str("Выключена", "Off");
        }
    }

    private static String avatarLabel() {        switch (MgFork.avatarShape()) {
            case MgFork.AVATAR_ROUNDED:
                return str("Скруглённые", "Rounded");
            case MgFork.AVATAR_SQUARE:
                return str("Квадратные", "Square");
            default:
                return str("Круглые", "Round");
        }
    }

    private static void toggle(Flag flag) {
        flag.set(!flag.on());
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        final MgAccountConfig mg = getUserConfig().mg;
        switch (item.id) {
            case ID_GHOST_ALL:
                MgFork.setGhost(!MgFork.isGhost());
                break;
            case ID_GHOST_READ:
                toggle(Flag.GHOST_READ);
                break;
            case ID_GHOST_ONLINE:
                MgFork.setGhostOnline(!Flag.GHOST_ONLINE.on());
                break;
            case ID_GHOST_TYPING:
                toggle(Flag.GHOST_TYPING);
                break;
            case ID_GHOST_STORIES:
                toggle(Flag.GHOST_STORIES);
                break;
            case ID_SAVE_DELETED:
                mg.savedMessagesHistory = !mg.savedMessagesHistory;
                getUserConfig().saveConfig(false);
                break;
            case ID_HARDEN:
                mg.disableLinkPreviews = true;
                mg.disableCloudDrafts = true;
                mg.stripTrackingParams = true;
                mg.confirmInternalLinks = true;
                getUserConfig().saveConfig(false);
                if (!SharedConfig.reduceTrackingFingerprint) {
                    SharedConfig.toggleReduceTrackingFingerprint();
                }
                if (getParentActivity() != null) {
                    Toast.makeText(getParentActivity(), str("Защита включена", "Hardening applied"), Toast.LENGTH_SHORT).show();
                }
                break;
            case ID_TELEMETRY:
                toggle(Flag.BLOCK_TELEMETRY);
                break;
            case ID_ADS:
                SharedConfig.toggleRemoveAdsAndProxySponsor();
                break;
            case ID_NEWS:
                toggle(Flag.HIDE_NEWS);
                getNotificationCenter().postNotificationName(NotificationCenter.appConfigUpdated);
                break;
            case ID_STORIES:
                mg.hideStories = !mg.hideStories;
                getUserConfig().saveConfig(false);
                break;
            case ID_PREMIUM:
                mg.hidePremiumPromo = !mg.hidePremiumPromo;
                getUserConfig().saveConfig(false);
                break;
            case ID_AI: {
                final boolean hide = !(mg.disableAiEditor && mg.disableAiSummary);
                mg.disableAiEditor = hide;
                mg.disableAiSummary = hide;
                getUserConfig().saveConfig(false);
                break;
            }
            case ID_MUTE:
                toggle(Flag.MUTE_NOTIFICATIONS);
                for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                    if (UserConfig.getInstance(a).isClientActivated()) {
                        NotificationsController.getInstance(a).showNotifications();
                    }
                }
                break;
            case ID_SOUNDS:
                toggle(Flag.MUTE_IN_CHAT_SOUNDS);
                break;
            case ID_AVATARS:
                MgFork.setAvatarShape((MgFork.avatarShape() + 1) % 3);
                getNotificationCenter().postNotificationName(NotificationCenter.dialogsNeedReload);
                break;
            case ID_BOOST:
                MgFork.setBoost((MgFork.boost() + 1) % 3);
                break;
            case ID_ENERGY:
                MgFork.setEnergy((MgFork.energy() + 1) % 3);
                break;
            case ID_THEME:
                presentFragment(new MgWelcomeActivity(MgWelcomeActivity.Page.THEME));
                return;
            case ID_FONT:
                presentFragment(new MgWelcomeActivity(MgWelcomeActivity.Page.FONT));
                return;
            case ID_SIMPLE:
                toggle(Flag.SIMPLE_MENU);
                break;
            case ID_ALL_TAB:
                mg.hideAllTab = !mg.hideAllTab;
                getUserConfig().saveConfig(false);
                break;
            default:
                return;
        }
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
