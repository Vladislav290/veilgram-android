package it.belloworld.mercurygram.ui

import android.view.View
import it.belloworld.mercurygram.MgFonts
import it.belloworld.mercurygram.MgFork
import it.belloworld.mercurygram.MgThemes
import it.belloworld.mercurygram.MgUpdateChecker
import it.belloworld.mercurygram.ui.MgForkSettingsActivity.str
import org.telegram.messenger.LocaleController
import org.telegram.messenger.R
import org.telegram.messenger.SharedConfig
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import org.telegram.ui.Components.UniversalFragment
import org.telegram.ui.SettingsActivity.SettingCell

/** Everything the fork adds, by subject. Each row opens a short page instead of one endless list. */
class MgHubActivity : UniversalFragment() {

    private enum class Row { THEME, FONT, GHOST, TOR, DEVICE, LINKS, CHATS, MEDIA, PUSH, UPDATES, AGAIN, PANEL }

    override fun getTitle(): CharSequence = "Veilgram"

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        if (it.belloworld.mercurygram.MgPeople.hasBadge(userConfig.getClientUserId())) {
            items.add(row(Row.PANEL, VIOLET, R.drawable.msg_settings, str("Панель", "Panel"), str("Номер и коллекция в профиле", "Number and collection in the profile")))
            items.add(UItem.asShadow(null))
        }
        items.add(UItem.asHeader(str("Оформление", "Look")))
        items.add(row(Row.THEME, VIOLET, R.drawable.msg_theme, str("Тема", "Theme"), themeName()))
        val font = MgFonts.chosenFamily().let { if (it == MgFonts.Family.SYSTEM) str("Шрифт телефона", "Font of the phone") else it.title }
        items.add(row(Row.FONT, BLUE, R.drawable.msg_photo_text_regular, str("Шрифт", "Font"), font))
        items.add(UItem.asShadow(null))

        items.add(UItem.asHeader(str("Приватность", "Privacy")))
        items.add(row(Row.GHOST, GREEN, R.drawable.msg2_secret, str("Призрак и чистка", "Ghost & cleanup"), str("Призрак, реклама, скорость", "Ghost mode, ads, speed"), state(MgFork.isGhost())))
        items.add(row(Row.TOR, PURPLE, R.drawable.veil_tor, "Tor", str("Сообщения идут через сеть Tor", "Messages go through the Tor network"), state(SharedConfig.mg_useTor)))
        items.add(row(Row.DEVICE, CYAN, R.drawable.msg2_devices, str("Устройство", "Device"), str("Что Telegram знает о телефоне", "What Telegram knows about the phone")))
        items.add(row(Row.LINKS, TEAL, R.drawable.msg2_policy, str("Ссылки, поиск и черновики", "Links, search and drafts")))
        items.add(UItem.asShadow(str("Фото, видео и файлы загружаются напрямую, минуя Tor.", "Photos, videos and files are loaded directly, not through Tor.")))

        items.add(UItem.asHeader(str("Функции", "Features")))
        items.add(row(Row.CHATS, ORANGE, R.drawable.msg2_discussion, str("Чаты и интерфейс", "Chats and interface")))
        items.add(row(Row.MEDIA, RED, R.drawable.msg_media, str("Фото, видео и звук", "Photo, video and sound")))
        items.add(row(Row.PUSH, YELLOW, R.drawable.msg2_notifications, str("Уведомления", "Notifications")))
        if (MgUpdateChecker.canSelfInstall()) {
            items.add(row(Row.UPDATES, BLUE, R.drawable.msg2_data, str("Обновления", "Updates"), MgUpdateChecker.currentInstallVersion()))
        }
        items.add(UItem.asShadow(null))
        items.add(row(Row.AGAIN, VIOLET, R.drawable.msg2_help, str("Пройти знакомство ещё раз", "Run the first setup again")))
        items.add(UItem.asShadow(null))
    }

    private fun row(row: Row, colour: Int, icon: Int, title: String, about: String? = null, value: String? = null): UItem =
        SettingCell.Factory.of(row.ordinal + 1, colour, colour, icon, title, about, value)

    private fun state(on: Boolean) = LocaleController.getString(if (on) R.string.NotificationsOn else R.string.NotificationsOff)

    private fun themeName(): String {
        if (Theme.selectedAutoNightType == Theme.AUTO_NIGHT_TYPE_SYSTEM) return str("Как в телефоне", "As the phone")
        val theme = Theme.getActiveTheme() ?: return ""
        return MgThemes.of(theme.key)?.title() ?: theme.name
    }

    override fun onClick(item: UItem, view: View?, position: Int, x: Float, y: Float) {
        val row = Row.values().getOrNull(item.id - 1) ?: return
        presentFragment(
            when (row) {
                Row.THEME -> MgWelcomeActivity(MgWelcomeActivity.Page.THEME)
                Row.FONT -> MgWelcomeActivity(MgWelcomeActivity.Page.FONT)
                Row.GHOST -> MgForkSettingsActivity()
                Row.TOR -> MgTorSettingsActivity()
                Row.DEVICE -> MgIdentityActivity()
                Row.LINKS -> MercurygramSettingsActivity(R.string.MercurygramSettingsPrivacy)
                Row.CHATS -> MercurygramSettingsActivity(R.string.MercurygramSettingsGeneral)
                Row.MEDIA -> MercurygramSettingsActivity(R.string.MercurygramSettingsMedia)
                Row.PUSH -> MercurygramSettingsActivity(R.string.MercurygramSettingsNotifications)
                Row.UPDATES -> MercurygramSettingsActivity(R.string.MercurygramSettingsUpdates)
                Row.AGAIN -> MgWelcomeActivity()
                Row.PANEL -> MgPanelActivity()
            }
        )
    }

    override fun onLongClick(item: UItem, view: View?, position: Int, x: Float, y: Float) = false

    override fun onResume() {
        super.onResume()
        listView?.adapter?.update(false)
    }

    companion object {
        private const val VIOLET = 0xFF6B4EFF.toInt()
        private const val PURPLE = 0xFF9C4DCC.toInt()
        private const val BLUE = 0xFF2F7DF6.toInt()
        private const val CYAN = 0xFF1E9FC4.toInt()
        private const val TEAL = 0xFF12A08A.toInt()
        private const val GREEN = 0xFF3BA55D.toInt()
        private const val YELLOW = 0xFFD9A514.toInt()
        private const val ORANGE = 0xFFE9792B.toInt()
        private const val RED = 0xFFDD4B5E.toInt()

        /** Leaves only the part of the old long list that begins with the given header. */
        @JvmStatic
        fun keepPart(items: ArrayList<UItem>, header: Int) {
            val name = LocaleController.getString(header)
            val from = items.indexOfFirst { it.viewType == UniversalAdapter.VIEW_TYPE_HEADER && it.text?.toString() == name }
            if (from < 0) return
            val to = (from + 1 until items.size).firstOrNull { items[it].viewType == UniversalAdapter.VIEW_TYPE_HEADER } ?: items.size
            // The rows above the first header belong to the general part, but the first three are in the hub.
            val head = if (header == R.string.MercurygramSettingsGeneral) items.subList(3, from).toList() else emptyList()
            val part = head + items.subList(from + 1, to).toList()
            items.clear()
            items.addAll(part)
        }
    }
}
