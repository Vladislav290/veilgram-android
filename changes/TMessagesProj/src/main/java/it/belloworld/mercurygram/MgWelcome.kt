package it.belloworld.mercurygram

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Build
import it.belloworld.mercurygram.ui.MgForkSettingsActivity.str
import it.belloworld.mercurygram.ui.MgWelcomeActivity
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.MessagesController
import org.telegram.messenger.SharedConfig
import org.telegram.messenger.UserConfig
import org.telegram.ui.ActionBar.BaseFragment
import org.telegram.ui.ActionBar.Theme

/** What happens once after the first login: sensible settings, then a few questions. */
object MgWelcome {

    private const val KEY_DONE = "WELCOME_DONE"
    private const val KEY_TUNED = "TUNED_"
    private var opened = false

    private fun prefs() = ApplicationLoader.applicationContext.getSharedPreferences("mgfork", Context.MODE_PRIVATE)

    @JvmStatic
    fun finish() = prefs().edit().putBoolean(KEY_DONE, true).apply()

    /** Called when the main screen comes to the front. */
    @JvmStatic
    fun openIfNeeded(main: BaseFragment) {
        val config = UserConfig.getInstance(main.getCurrentAccount())
        if (!config.isClientActivated) return
        tune(config)
        if (opened || prefs().getBoolean(KEY_DONE, false)) return
        opened = true
        AndroidUtilities.runOnUIThread {
            if (main.getParentActivity() == null || !main.presentFragment(MgWelcomeActivity())) opened = false
        }
    }

    /** Once per account: less noise, less tracking. Everything can be turned back in the settings. */
    private fun tune(config: UserConfig) {
        val key = KEY_TUNED + config.getClientUserId()
        if (prefs().getBoolean(key, false)) return
        config.mg.apply {
            hidePremiumPromo = true
            hideStories = true
            disableAiEditor = true
            disableAiSummary = true
            stripTrackingParams = true
        }
        config.saveConfig(false)
        if (!SharedConfig.removeAdsAndProxySponsor) SharedConfig.toggleRemoveAdsAndProxySponsor()
        prefs().edit().putBoolean(key, true).apply()
    }

    /** A theme to choose: one for the day and one for the night, the same one if it does not follow the phone. */
    class Look(val title: String, val day: String, val night: String) {
        val follows get() = day != night
    }

    fun looks(): List<Look> {
        val result = ArrayList<Look>()
        result += Look(str("Как в телефоне", "As the phone"), MgThemes.LAVENDER.key, MgThemes.VIOLET.key)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            result += Look(str("Цвета обоев", "Wallpaper colours"), "Monet Light", "Monet Dark")
        }
        MgThemes.values().forEach { result += Look(it.title(), it.key, it.key) }
        return result
    }

    fun isCurrent(look: Look): Boolean {
        val follows = Theme.selectedAutoNightType == Theme.AUTO_NIGHT_TYPE_SYSTEM
        val key = Theme.getActiveTheme()?.key
        return if (look.follows) follows && (key == look.day || key == look.night) else !follows && key == look.day
    }

    fun apply(look: Look) {
        val day = Theme.getTheme(look.day) ?: return
        val night = Theme.getTheme(look.night) ?: return
        val config = ApplicationLoader.applicationContext.getSharedPreferences("themeconfig", Activity.MODE_PRIVATE).edit()
        if (!day.isDark()) config.putString("lastDayTheme", day.key)
        if (night.isDark()) config.putString("lastDarkTheme", night.key)
        config.apply()

        Theme.selectedAutoNightType = if (look.follows) Theme.AUTO_NIGHT_TYPE_SYSTEM else Theme.AUTO_NIGHT_TYPE_NONE
        if (night.isDark()) Theme.setCurrentNightTheme(night)
        Theme.saveAutoNightThemeConfig()
        Theme.applyTheme(day)
        if (look.follows) Theme.checkAutoNightThemeConditions(true)
    }

    fun setTextSize(size: Int) {
        SharedConfig.fontSize = size
        SharedConfig.fontSizeIsDefault = false
        MessagesController.getGlobalMainSettings().edit().putInt("fons_size", size).commit()
        Theme.createCommonMessageResources()
    }

    fun restart(activity: Activity) {
        val start = activity.packageManager.getLaunchIntentForPackage(activity.packageName) ?: return
        // A moment for the settings to reach the disk.
        AndroidUtilities.runOnUIThread({
            activity.startActivity(Intent.makeRestartActivityTask(start.component))
            Runtime.getRuntime().exit(0)
        }, 250)
    }
}
