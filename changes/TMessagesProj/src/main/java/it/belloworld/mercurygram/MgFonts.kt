package it.belloworld.mercurygram

import android.app.Activity
import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.FileLog
import org.telegram.messenger.R

/**
 * The font of the whole app. Views take it from the theme of the activity, everything painted by hand from
 * [paint]. A change needs a restart: Telegram creates its paints once.
 */
object MgFonts {

    /** [files] are the weights 400, 500, 600, 700 and 800, [styles] the first three of them as theme overlays. */
    enum class Family(val title: String, private val files: IntArray?, private val styles: IntArray) {
        ONEST(
            "Onest",
            intArrayOf(R.font.veil_onest_400, R.font.veil_onest_500, R.font.veil_onest_600, R.font.veil_onest_700, R.font.veil_onest_800),
            intArrayOf(R.style.VeilFont_Onest400, R.style.VeilFont_Onest500, R.style.VeilFont_Onest600)
        ),
        GOLOS(
            "Golos",
            intArrayOf(R.font.veil_golos_400, R.font.veil_golos_500, R.font.veil_golos_600, R.font.veil_golos_700, R.font.veil_golos_800),
            intArrayOf(R.style.VeilFont_Golos400, R.style.VeilFont_Golos500, R.style.VeilFont_Golos600)
        ),
        INTER(
            "Inter",
            intArrayOf(R.font.veil_inter_400, R.font.veil_inter_500, R.font.veil_inter_600, R.font.veil_inter_700, R.font.veil_inter_800),
            intArrayOf(R.style.VeilFont_Inter400, R.style.VeilFont_Inter500, R.style.VeilFont_Inter600)
        ),
        RUBIK(
            "Rubik",
            intArrayOf(R.font.veil_rubik_400, R.font.veil_rubik_500, R.font.veil_rubik_600, R.font.veil_rubik_700, R.font.veil_rubik_800),
            intArrayOf(R.style.VeilFont_Rubik400, R.style.VeilFont_Rubik500, R.style.VeilFont_Rubik600)
        ),

        /** The font of the phone. */
        SYSTEM("", null, intArrayOf(0, R.style.VeilFont_System500, R.style.VeilFont_System500));

        fun typeface(context: Context, weight: Int): Typeface? {
            if (files == null) {
                return when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> Typeface.create(Typeface.DEFAULT, weight, false)
                    weight >= 600 -> Typeface.DEFAULT_BOLD
                    else -> Typeface.DEFAULT
                }
            }
            return try {
                ResourcesCompat.getFont(context, files[(weight / 100 - 4).coerceIn(0, 4)])
            } catch (e: Exception) {
                FileLog.e(e)
                null
            }
        }

        fun style(boldness: Int) = styles[boldness]
    }

    /** The weights of plain text to choose from. Headings are 200 heavier. */
    val WEIGHTS = intArrayOf(400, 500, 600)

    private const val KEY_FAMILY = "FONT"
    private const val KEY_BOLDNESS = "FONT_BOLDNESS"

    // Read once: the paints of this launch have to stay the same.
    private val family: Family by lazy { chosenFamily() }
    private val boldness: Int by lazy { chosenBoldness() }
    private val regular: Typeface? by lazy {
        if (family == Family.SYSTEM && boldness == 0) null else family.typeface(ApplicationLoader.applicationContext, WEIGHTS[boldness])
    }
    private val heading: Typeface? by lazy { family.typeface(ApplicationLoader.applicationContext, WEIGHTS[boldness] + 200) }
    private val heaviest: Typeface? by lazy { family.typeface(ApplicationLoader.applicationContext, 800) }

    private fun prefs() = ApplicationLoader.applicationContext.getSharedPreferences("mgfork", Context.MODE_PRIVATE)

    @JvmStatic
    fun chosenFamily(): Family {
        val name = prefs().getString(KEY_FAMILY, null)
        return Family.values().firstOrNull { it.name == name } ?: Family.ONEST
    }

    @JvmStatic
    fun chosenBoldness(): Int = prefs().getInt(KEY_BOLDNESS, 1).coerceIn(WEIGHTS.indices)

    @JvmStatic
    fun choose(family: Family, boldness: Int) {
        prefs().edit().putString(KEY_FAMILY, family.name).putInt(KEY_BOLDNESS, boldness.coerceIn(WEIGHTS.indices)).commit()
    }

    @JvmStatic
    fun needsRestart() = chosenFamily() != family || chosenBoldness() != boldness

    /** Our own font instead of the stock one that Telegram asks for, or null. */
    @JvmStatic
    fun forAsset(path: String): Typeface? {
        if (ApplicationLoader.applicationContext == null || family == Family.SYSTEM) return null
        return when (path) {
            AndroidUtilities.TYPEFACE_ROBOTO_MEDIUM -> heading
            AndroidUtilities.TYPEFACE_ROBOTO_EXTRA_BOLD -> heaviest
            else -> null
        }
    }

    /** Call it right after setTheme. */
    @JvmStatic
    fun applyTo(activity: Activity) {
        val style = family.style(boldness)
        if (style != 0) activity.theme.applyStyle(style, true)
    }

    @JvmStatic
    fun paint(): TextPaint = dress(TextPaint())

    @JvmStatic
    fun paint(flags: Int): TextPaint = dress(TextPaint(flags))

    /** A copy keeps the font of its original. */
    @JvmStatic
    fun paint(other: Paint?): TextPaint = if (other == null) paint() else TextPaint(other)

    private fun dress(paint: TextPaint): TextPaint {
        if (ApplicationLoader.applicationContext != null) regular?.let { paint.typeface = it }
        return paint
    }
}
