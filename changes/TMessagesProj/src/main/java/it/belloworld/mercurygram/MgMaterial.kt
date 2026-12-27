package it.belloworld.mercurygram

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
import android.view.ViewOutlineProvider
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.RecyclerView
import org.telegram.messenger.AndroidUtilities.dp
import org.telegram.messenger.AndroidUtilities.dpf2
import org.telegram.messenger.Utilities
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Cells.HeaderCell
import java.util.function.IntSupplier
import kotlin.math.abs
import kotlin.math.min

/** The Material 3 look of the settings: rows as separate segments, tonal icons, the wide switch. */
object MgMaterial {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val rect = RectF()

    private fun base(top: Int, bottom: Int) = ColorUtils.blendARGB(top, bottom, 0.5f) or Color.BLACK

    /** The circle behind an icon: a soft tone of the colour Telegram gives to the row. */
    @JvmStatic
    fun container(top: Int, bottom: Int, dark: Boolean): Int =
        if (dark) ColorUtils.blendARGB(base(top, bottom), Color.BLACK, 0.55f) else ColorUtils.blendARGB(base(top, bottom), Color.WHITE, 0.74f)

    /** The icon itself, always readable on its circle. */
    @JvmStatic
    fun glyph(top: Int, bottom: Int, dark: Boolean): Int {
        val on = container(top, bottom, dark)
        var part = 0.4f
        var color: Int
        do {
            color = ColorUtils.blendARGB(base(top, bottom), if (dark) Color.WHITE else Color.BLACK, part)
            part += 0.1f
        } while (part <= 1f && ColorUtils.calculateContrast(color, on) < 4.5)
        return color
    }

    /** [progress] goes from 0 (off) to 1 (on). The thumb grows on the way. */
    @JvmStatic
    fun drawSwitch(canvas: Canvas, width: Int, height: Int, progress: Float, off: Int, on: Int, thumb: Int) {
        val h = min(height.toFloat(), dpf2(20f))
        val w = h * 1.7f
        val left = (width - w) / 2f
        val top = (height - h) / 2f
        rect.set(left, top, left + w, top + h)
        fill.color = ColorUtils.blendARGB(ColorUtils.setAlphaComponent(off, 40), on, progress)
        canvas.drawRoundRect(rect, h / 2, h / 2, fill)
        if (progress < 1f) {
            val stroke = dpf2(1.5f)
            line.strokeWidth = stroke
            line.color = off
            line.alpha = (Color.alpha(off) * (1f - progress)).toInt()
            rect.inset(stroke / 2, stroke / 2)
            canvas.drawRoundRect(rect, rect.height() / 2, rect.height() / 2, line)
        }
        fill.color = ColorUtils.blendARGB(off, thumb, progress)
        val radius = h * (0.25f + 0.125f * progress)
        canvas.drawCircle(left + h / 2 + (w - h) * progress, top + h / 2, radius, fill)
    }

    /** The main button is a rounded square. */
    @JvmField
    val BUTTON_OUTLINE = object : ViewOutlineProvider() {
        override fun getOutline(view: View, outline: Outline) =
            outline.setRoundRect(0, 0, view.width, view.height, dpf2(18f))
    }

    /** The card under a chat in the list. An unread one stands out as a whole, not only by its counter. */
    @JvmStatic
    fun drawChat(canvas: Canvas, width: Int, height: Int, shift: Float, unread: Boolean, pinned: Boolean, provider: Theme.ResourcesProvider?) {
        val back = Theme.getColor(Theme.key_windowBackgroundWhite, provider)
        val accent = Theme.getColor(Theme.key_featuredStickers_addButton, provider)
        val part = if (unread) 0.2f else if (pinned) 0.1f else 0.05f
        fill.color = ColorUtils.blendARGB(back, accent, part) or Color.BLACK
        rect.set(dpf2(5f), dpf2(1.5f) + shift, width - dpf2(5f), height - dpf2(1.5f) + shift)
        val r = dpf2(if (unread) 26f else 18f)
        canvas.drawRoundRect(rect, r, r, fill)
    }

    /** Cuts a card into rows: a thin gap with slightly rounded corners between every two of them. */
    class Segments(
        private val isRow: Utilities.CallbackReturn<View, Boolean>,
        private val background: IntSupplier
    ) : RecyclerView.ItemDecoration() {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val path = Path()
        private var pathWidth = -1f

        private fun shape(width: Float) {
            if (width == pathWidth) return
            pathWidth = width
            val half = dpf2(1.25f)
            val r = dpf2(5f)
            path.rewind()
            path.fillType = Path.FillType.EVEN_ODD
            path.addRect(0f, -half - r, width, half + r, Path.Direction.CW)
            path.addRoundRect(RectF(0f, -half - r, width, -half), floatArrayOf(0f, 0f, 0f, 0f, r, r, r, r), Path.Direction.CW)
            path.addRoundRect(RectF(0f, half, width, half + r), floatArrayOf(r, r, r, r, 0f, 0f, 0f, 0f), Path.Direction.CW)
        }

        override fun onDrawOver(canvas: Canvas, parent: RecyclerView, state: RecyclerView.State) {
            var above: View? = null
            for (i in 0 until parent.childCount) {
                val below = parent.getChildAt(i)
                val upper = above
                above = below
                if (upper == null || upper is HeaderCell || upper.visibility != View.VISIBLE || below.visibility != View.VISIBLE) continue
                val end = upper.y + upper.height
                // Rows that are moving apart are not one card at the moment.
                if (abs(below.y - end) > dp(1f) || upper.width != below.width || upper.height < dp(24f) || below.height < dp(24f)) continue
                if (!isRow.run(upper) || !isRow.run(below)) continue
                shape(upper.width.toFloat())
                paint.color = background.asInt
                paint.alpha = (255 * min(upper.alpha, below.alpha)).toInt()
                canvas.save()
                canvas.translate(upper.x, end)
                canvas.drawPath(path, paint)
                canvas.restore()
            }
        }
    }
}
