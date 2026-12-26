package it.belloworld.mercurygram.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.content.res.ColorStateList
import android.os.Build
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewAnimationUtils
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.accessibility.AccessibilityNodeInfo
import android.view.animation.OvershootInterpolator
import android.view.animation.PathInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import it.belloworld.mercurygram.MgFonts
import it.belloworld.mercurygram.MgFork
import it.belloworld.mercurygram.MgWelcome
import it.belloworld.mercurygram.ui.MgForkSettingsActivity.str
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.AndroidUtilities.dp
import org.telegram.messenger.R
import org.telegram.messenger.SharedConfig
import org.telegram.ui.ActionBar.BaseFragment
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.LayoutHelper
import org.telegram.ui.Components.ScaleStateListAnimator
import org.telegram.ui.Components.Switch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

/** A few questions after the first login. With [only] it is one of its pages, opened from the settings. */
class MgWelcomeActivity @JvmOverloads constructor(private val only: Page? = null) : BaseFragment() {

    enum class Page { HELLO, THEME, FONT, PRIVACY, SPEED }

    private val pages = if (only != null) listOf(only) else Page.values().toList()
    private var index = 0

    private lateinit var root: FrameLayout
    private var column: LinearLayout? = null
    private var holder: FrameLayout? = null
    private var progress: Progress? = null
    private var next: TextView? = null
    private var insetTop = 0
    private var insetBottom = 0

    private var family = MgFonts.chosenFamily()
    private var boldness = MgFonts.chosenBoldness()

    private val text get() = Theme.getColor(Theme.key_windowBackgroundWhiteBlackText)
    private val faint get() = ColorUtils.setAlphaComponent(text, 170)
    private val back get() = Theme.getColor(Theme.key_windowBackgroundWhite)
    private val accent get() = Theme.getColor(Theme.key_featuredStickers_addButton)
    private val onAccent get() = Theme.getColor(Theme.key_featuredStickers_buttonText)
    private val card get() = ColorUtils.compositeColors(ColorUtils.setAlphaComponent(accent, 20), back)
    private val chosen get() = ColorUtils.compositeColors(ColorUtils.setAlphaComponent(accent, 56), back)

    override fun createView(context: Context): View {
        actionBar?.setAddToContainer(false)
        root = FrameLayout(context)
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            insetTop = bars.top
            insetBottom = bars.bottom
            placeInsets()
            insets
        }
        build(context, animate = only == null)
        fragmentView = root
        return root
    }

    private fun placeInsets() {
        @Suppress("DEPRECATION")
        column?.setPadding(0, max(insetTop, AndroidUtilities.statusBarHeight), 0, insetBottom)
    }

    /** Also called after a theme is chosen: everything gets its new colours. */
    private fun build(context: Context, animate: Boolean) {
        val fresh = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(back)
        }
        val bar = Progress(context, pages.size, index)
        if (pages.size > 1) fresh.addView(bar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 6, 24f, 16f, 24f, 4f))
        val place = FrameLayout(context)
        fresh.addView(place, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 0, 1f))

        val button = TextView(context).apply {
            gravity = Gravity.CENTER
            textSize = 17f
            typeface = AndroidUtilities.bold()
            setTextColor(onAccent)
            background = shape(accent, 28f, onAccent)
            setOnClickListener { if (index + 1 < pages.size) go(index + 1) else done() }
            ScaleStateListAnimator.apply(this, 0.04f, 1.4f)
        }
        fresh.addView(button, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 56, 20f, 8f, 20f, 20f))

        val old = column
        column = fresh
        holder = place
        progress = bar
        next = button
        root.addView(fresh, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT.toFloat()))
        placeInsets()
        updateButton()
        place.addView(page(context, animate), LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT.toFloat()))
        if (old != null && !animated()) root.removeView(old)
    }

    private fun updateButton() {
        next?.text = when {
            only != null && !MgFonts.needsRestart() -> str("Готово", "Done")
            only != null -> str("Применить", "Apply")
            index == 0 -> str("Начать", "Start")
            index == pages.size - 1 -> str("Открыть чаты", "Open chats")
            else -> str("Дальше", "Next")
        }
    }

    // Moving between the pages.

    private fun animated() = Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ValueAnimator.areAnimatorsEnabled()

    private fun go(to: Int) {
        val place = holder ?: return
        val old = place.getChildAt(place.childCount - 1)
        val forward = to > index
        index = to
        progress?.move(to)
        updateButton()
        val fresh = page(place.context, true)
        place.addView(fresh, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT.toFloat()))
        val shift = dp(if (forward) 56f else -56f).toFloat()
        old?.animate()?.alpha(0f)?.translationX(-shift)?.setDuration(180)?.setInterpolator(LEAVE)?.withEndAction { place.removeView(old) }?.start()
        fresh.translationX = shift
        fresh.animate().translationX(0f).setDuration(420).setInterpolator(ENTER).start()
    }

    private fun done() {
        MgWelcome.finish()
        val activity = parentActivity
        if (activity != null && MgFonts.needsRestart()) {
            next?.isEnabled = false
            next?.text = str("Секунду…", "One moment…")
            MgWelcome.restart(activity)
        } else {
            finishFragment()
        }
    }

    override fun isSwipeBackEnabled(event: MotionEvent?) = only != null

    override fun onBackPressed(invoked: Boolean): Boolean {
        if (only != null) return super.onBackPressed(invoked)
        if (invoked && index > 0) go(index - 1)
        return false
    }

    override fun isLightStatusBar() = ColorUtils.calculateLuminance(back) > 0.7

    // The pages.

    private fun page(context: Context, animate: Boolean): View {
        val list = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20f), dp(16f), dp(20f), dp(16f))
            clipChildren = false
            clipToPadding = false
        }
        when (pages[index]) {
            Page.HELLO -> hello(list)
            Page.THEME -> themes(list)
            Page.FONT -> fonts(list)
            Page.PRIVACY -> privacy(list)
            Page.SPEED -> speed(list)
        }
        if (animate && animated()) {
            // The parts come one after another, each with a light spring.
            for (i in 0 until list.childCount) {
                val child = list.getChildAt(i)
                child.alpha = 0f
                child.translationY = dp(28f).toFloat()
                child.animate().alpha(1f).setDuration(260).setStartDelay(50L * i.coerceAtMost(8)).start()
                ValueAnimator.ofFloat(child.translationY, 0f).apply {
                    duration = 520
                    startDelay = 50L * i.coerceAtMost(8)
                    interpolator = OvershootInterpolator(1.1f)
                    addUpdateListener { child.translationY = it.animatedValue as Float }
                    start()
                }
            }
        }
        return ScrollView(context).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = false
            addView(list, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
    }

    private fun hello(list: LinearLayout) {
        val context = list.context
        val logo = FrameLayout(context)
        logo.addView(Blob(context), LayoutHelper.createFrame(220, 220, Gravity.CENTER))
        logo.addView(ImageView(context).apply {
            setImageResource(R.mipmap.ic_launcher)
            clipToOutline = true
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) = outline.setRoundRect(0, 0, view.width, view.height, dp(30f).toFloat())
            }
        }, LayoutHelper.createFrame(108, 108, Gravity.CENTER))
        list.addView(logo, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 240))
        title(list, str("Добро пожаловать в Veilgram", "Welcome to Veilgram"), str("Тихий и приватный Telegram. Настроим его за минуту.", "A quiet and private Telegram. Setting it up takes a minute."))
        fact(list, str("Телефон не виден", "Your phone is not visible"), str("SIM-карта, контакты и модель телефона никуда не передаются", "The SIM card, the contacts and the model of the phone are not sent anywhere"))
        fact(list, str("Ничего лишнего", "Nothing extra"), str("Реклама, истории и предложения купить Premium уже убраны", "Ads, stories and offers to buy Premium are already gone"))
        fact(list, str("Открытый код", "Open source"), str("Посмотреть, как всё устроено, может каждый", "Anyone can see how it works"))
    }

    private fun themes(list: LinearLayout) {
        title(list, str("Выбери тему", "Pick a theme"), str("Поменяется сразу, посмотри, как тебе", "It changes at once, see how it feels"))
        var row: LinearLayout? = null
        MgWelcome.looks().forEachIndexed { i, look ->
            if (i % 2 == 0) {
                row = LinearLayout(list.context).apply { clipChildren = false }
                list.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0f, 0f, 0f, 12f))
            }
            val view = Sample(list.context, look, MgWelcome.isCurrent(look))
            var x = 0f
            var y = 0f
            view.setOnTouchListener { v, event ->
                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                    val at = IntArray(2)
                    v.getLocationInWindow(at)
                    x = at[0] + event.x
                    y = at[1] + event.y
                }
                false
            }
            view.setOnClickListener { if (!MgWelcome.isCurrent(look)) dye(look, x, y) }
            ScaleStateListAnimator.apply(view, 0.03f, 1.4f)
            row?.addView(view, LayoutHelper.createLinear(0, 132, 1f, if (i % 2 == 0) 0 else 6, 0, if (i % 2 == 0) 6 else 0, 0))
        }
        // An odd card keeps its width.
        row?.let { if (it.childCount == 1) it.addView(View(list.context), LayoutHelper.createLinear(0, 132, 1f, 6, 0, 0, 0)) }
    }

    /** The new colours spread in a circle from the finger. */
    private fun dye(look: MgWelcome.Look, x: Float, y: Float) {
        val old = column
        val offset = (holder?.getChildAt(0) as? ScrollView)?.scrollY ?: 0
        MgWelcome.apply(look)
        build(root.context, animate = false)
        val fresh = column ?: return
        (holder?.getChildAt(0) as? ScrollView)?.let { scroll -> scroll.post { scroll.scrollTo(0, offset) } }
        parentActivity?.let { AndroidUtilities.setLightStatusBar(it, isLightStatusBar()) }
        if (old == null || !animated()) return
        fresh.visibility = View.INVISIBLE
        fresh.post {
            if (!fresh.isAttachedToWindow) return@post
            val at = IntArray(2)
            root.getLocationInWindow(at)
            val cx = (x - at[0]).toInt()
            val cy = (y - at[1]).toInt()
            val radius = hypot(max(cx, root.width - cx).toFloat(), max(cy, root.height - cy).toFloat())
            fresh.visibility = View.VISIBLE
            ViewAnimationUtils.createCircularReveal(fresh, cx, cy, 0f, radius).apply {
                duration = 520
                interpolator = ENTER
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) = root.removeView(old)
                })
                start()
            }
        }
    }

    private fun fonts(list: LinearLayout) {
        val context = list.context
        title(list, str("Шрифт", "Font"), str("Кириллица в нём плотнее, чем обычно, читать легче", "The letters are a little bolder than usual, it is easier to read"))
        val sample = TextView(context).apply {
            setText(str("Привет! Встречаемся в семь у входа, я взял билеты.", "Hi! We meet at seven by the entrance, I have the tickets."))
            setTextColor(Theme.getColor(Theme.key_chat_messageTextOut))
            setPadding(dp(16f), dp(12f), dp(16f), dp(12f))
            background = shape(Theme.getColor(Theme.key_chat_outBubble), 22f)
            setLineSpacing(0f, 1.1f)
        }
        list.addView(sample, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0f, 0f, 0f, 16f))
        val rows = LinkedHashMap<MgFonts.Family, TextView>()
        fun show() {
            sample.typeface = family.typeface(context, MgFonts.WEIGHTS[boldness])
            sample.textSize = SharedConfig.fontSize.toFloat()
            rows.forEach { (key, view) ->
                view.typeface = key.typeface(context, MgFonts.WEIGHTS[boldness] + 100) ?: Typeface.DEFAULT
                view.background = shape(if (key == family) chosen else card, 20f, accent)
                view.isSelected = key == family
            }
            MgFonts.choose(family, boldness)
            updateButton()
        }
        for (key in MgFonts.Family.values()) {
            val view = TextView(context).apply {
                text = key.title.ifEmpty { str("Шрифт телефона", "Font of the phone") }
                textSize = 18f
                gravity = Gravity.CENTER_VERTICAL
                setTextColor(this@MgWelcomeActivity.text)
                setPadding(dp(20f), 0, dp(20f), 0)
                setOnClickListener { family = key; show(); pop(this) }
            }
            rows[key] = view
            list.addView(view, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 54, 0f, 0f, 0f, 8f))
        }
        choice(list, str("Толщина", "Weight"), listOf(str("Обычная", "Regular"), str("Плотнее", "Bolder"), str("Жирная", "Bold")), boldness) { boldness = it; show() }
        val sizes = listOf(14, 16, 18)
        choice(list, str("Размер сообщений", "Message size"), listOf(str("Мелкий", "Small"), str("Средний", "Medium"), str("Крупный", "Large")),
            sizes.indexOfFirst { it >= SharedConfig.fontSize }.let { if (it < 0) 2 else it }) { MgWelcome.setTextSize(sizes[it]); show() }
        show()
    }

    private fun privacy(list: LinearLayout) {
        val mg = userConfig.mg
        title(list, str("Приватность", "Privacy"), str("Главное уже включено. Остальное на твой вкус", "The important parts are already on. The rest is up to you"))
        toggle(list, str("Режим призрака", "Ghost mode"), str("Никто не видит, что ты прочитал, в сети или печатаешь", "Nobody sees that you have read, are online or typing"), MgFork.isGhost()) { MgFork.setGhost(it) }
        toggle(list, str("Хранить удалённые и правки", "Keep deleted and edited messages"), str("Если собеседник удалит сообщение, у тебя оно останется", "If the other side deletes a message, you still have it"), mg.savedMessagesHistory) { mg.savedMessagesHistory = it; save() }
        toggle(list, str("Чистить ссылки", "Clean links"), str("Убирать из ссылок метки слежки", "Remove tracking marks from links"), mg.stripTrackingParams) { mg.stripTrackingParams = it; save() }
        toggle(list, str("Показывать истории", "Show stories"), str("Лента историй над чатами", "The stories row above the chats"), !mg.hideStories) { mg.hideStories = !it; save() }
    }

    private fun speed(list: LinearLayout) {
        title(list, str("Скорость и батарея", "Speed and battery"), str("Подойдёт почти всем: быстрая передача без лишних анимаций", "Good for almost everyone: fast transfers without extra animations"))
        choice(list, str("Скорость передачи", "Transfer speed"), listOf(str("Обычная", "Normal"), str("Быстрая", "Fast"), str("Максимальная", "Maximum")), MgFork.boost()) { MgFork.setBoost(it) }
        choice(list, str("Экономия энергии", "Energy saving"), listOf(str("Выключена", "Off"), str("Частичная", "Partial"), str("Полная", "Full")), MgFork.energy()) { MgFork.setEnergy(it) }
        note(list, str("Всё это можно поменять потом: Настройки, Veilgram", "All of this can be changed later: Settings, Veilgram"))
    }

    private fun save() = userConfig.saveConfig(false)

    // The parts of a page.

    private fun shape(color: Int, radius: Float, ripple: Int = 0) = GradientDrawable().let {
        it.setColor(color)
        it.cornerRadius = dp(radius).toFloat()
        if (ripple == 0) it else RippleDrawable(ColorStateList.valueOf(ColorUtils.setAlphaComponent(ripple, 40)), it, null)
    }

    private fun title(list: LinearLayout, head: String, about: String) {
        list.addView(TextView(list.context).apply {
            text = head
            textSize = 30f
            typeface = family.typeface(context, 700)
            setTextColor(this@MgWelcomeActivity.text)
        }, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0f, 8f, 0f, 6f))
        list.addView(TextView(list.context).apply {
            text = about
            textSize = 16f
            setTextColor(faint)
        }, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0f, 0f, 0f, 20f))
    }

    private fun words(context: Context, head: String, about: String) = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        addView(TextView(context).apply {
            text = head
            textSize = 17f
            typeface = AndroidUtilities.bold()
            setTextColor(this@MgWelcomeActivity.text)
        })
        addView(TextView(context).apply {
            text = about
            textSize = 14f
            setTextColor(faint)
        }, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0f, 3f, 0f, 0f))
    }

    private fun fact(list: LinearLayout, head: String, about: String) {
        list.addView(words(list.context, head, about).apply {
            background = shape(card, 24f)
            setPadding(dp(20f), dp(14f), dp(20f), dp(16f))
        }, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0f, 0f, 0f, 8f))
    }

    private fun note(list: LinearLayout, words: String) {
        list.addView(TextView(list.context).apply {
            text = words
            textSize = 14f
            setTextColor(faint)
        }, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 4f, 4f, 4f, 0f))
    }

    private fun toggle(list: LinearLayout, head: String, about: String, on: Boolean, change: (Boolean) -> Unit) {
        val context = list.context
        val switch = Switch(context).apply {
            setColors(Theme.key_switchTrack, Theme.key_switchTrackChecked, Theme.key_windowBackgroundWhite, Theme.key_windowBackgroundWhite)
            setChecked(on, false)
        }
        val row = object : LinearLayout(context) {
            override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
                super.onInitializeAccessibilityNodeInfo(info)
                info.className = "android.widget.Switch"
                info.isCheckable = true
                info.isChecked = switch.isChecked
            }
        }.apply {
            gravity = Gravity.CENTER_VERTICAL
            background = shape(card, 24f, accent)
            setPadding(dp(20f), dp(14f), dp(16f), dp(16f))
            contentDescription = "$head. $about"
            addView(words(context, head, about), LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 12, 0))
            addView(switch, LayoutHelper.createLinear(37, 20))
            setOnClickListener {
                switch.setChecked(!switch.isChecked, true)
                change(switch.isChecked)
            }
            ScaleStateListAnimator.apply(this, 0.02f, 1.4f)
        }
        list.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0f, 0f, 0f, 8f))
    }

    private fun choice(list: LinearLayout, head: String, names: List<String>, now: Int, change: (Int) -> Unit) {
        val context = list.context
        list.addView(TextView(context).apply {
            text = head
            textSize = 15f
            typeface = AndroidUtilities.bold()
            setTextColor(accent)
        }, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 4f, 12f, 4f, 8f))
        val row = LinearLayout(context)
        val parts = names.mapIndexed { i, name ->
            TextView(context).apply {
                text = name
                textSize = 14f
                maxLines = 1
                gravity = Gravity.CENTER
                typeface = AndroidUtilities.bold()
                setPadding(dp(4f), 0, dp(4f), 0)
                row.addView(this, LayoutHelper.createLinear(0, 48, 1f, if (i == 0) 0 else 3, 0, if (i == names.size - 1) 0 else 3, 0))
            }
        }
        fun show(selected: Int) = parts.forEachIndexed { i, part ->
            part.setTextColor(if (i == selected) onAccent else text)
            // The chosen one is a pill, the others are rounded squares.
            part.background = shape(if (i == selected) accent else card, if (i == selected) 24f else 14f, if (i == selected) onAccent else accent)
            part.isSelected = i == selected
        }
        parts.forEachIndexed { i, part ->
            part.setOnClickListener { show(i); pop(part); change(i) }
        }
        show(now)
        list.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0f, 0f, 0f, 8f))
    }

    private fun pop(view: View) {
        if (!animated()) return
        view.scaleX = 0.94f
        view.scaleY = 0.94f
        view.animate().scaleX(1f).scaleY(1f).setDuration(340).setInterpolator(OvershootInterpolator(2.4f)).start()
    }

    /** A piece of a chat in the colours of a theme. */
    private inner class Sample(context: Context, private val look: MgWelcome.Look, private val current: Boolean) : View(context) {
        private val day = Theme.getTheme(look.day)
        private val night = Theme.getTheme(look.night)
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val label = MgFonts.paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = dp(14f).toFloat(); typeface = AndroidUtilities.bold() }
        private val rect = RectF()
        private val clip = Path()

        init {
            contentDescription = look.title
            isSelected = current
        }

        private fun part(canvas: Canvas, theme: Theme.ThemeInfo?, left: Float, right: Float) {
            if (theme == null) return
            canvas.save()
            canvas.clipRect(left, 0f, right, height.toFloat())
            canvas.drawColor(theme.previewBackgroundColor or 0xff000000.toInt())
            val r = dp(10f).toFloat()
            paint.style = Paint.Style.FILL
            paint.color = theme.previewInColor
            rect.set(dp(12f).toFloat(), dp(14f).toFloat(), width * 0.62f, dp(38f).toFloat())
            canvas.drawRoundRect(rect, r, r, paint)
            paint.color = theme.previewOutColor
            rect.set(width * 0.36f, dp(46f).toFloat(), width - dp(12f).toFloat(), dp(70f).toFloat())
            canvas.drawRoundRect(rect, r, r, paint)
            label.color = if (ColorUtils.calculateLuminance(theme.previewBackgroundColor or 0xff000000.toInt()) > 0.4) Color.BLACK else Color.WHITE
            val shown = android.text.TextUtils.ellipsize(look.title, label, width - dp(24f).toFloat(), android.text.TextUtils.TruncateAt.END)
            canvas.drawText(shown.toString(), dp(12f).toFloat(), height - dp(18f).toFloat(), label)
            canvas.restore()
        }

        override fun onDraw(canvas: Canvas) {
            val r = dp(24f).toFloat()
            clip.rewind()
            rect.set(0f, 0f, width.toFloat(), height.toFloat())
            clip.addRoundRect(rect, r, r, Path.Direction.CW)
            canvas.save()
            canvas.clipPath(clip)
            part(canvas, day, 0f, if (look.follows) width / 2f else width.toFloat())
            if (look.follows) part(canvas, night, width / 2f, width.toFloat())
            canvas.restore()
            val line = dp(if (current) 3f else 1f).toFloat()
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = line
            paint.color = if (current) accent else ColorUtils.setAlphaComponent(text, 40)
            rect.inset(line / 2, line / 2)
            canvas.drawRoundRect(rect, r - line / 2, r - line / 2, paint)
        }
    }

    /** The soft shape behind the logo, slowly turning into other shapes. */
    private inner class Blob(context: Context) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ColorUtils.setAlphaComponent(accent, 60) }
        private val path = Path()
        private var phase = 0f
        private var animator: ValueAnimator? = null

        override fun onAttachedToWindow() {
            super.onAttachedToWindow()
            if (!animated()) return
            animator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 14_000
                repeatCount = ValueAnimator.INFINITE
                interpolator = null
                addUpdateListener { phase = it.animatedValue as Float; invalidate() }
                start()
            }
        }

        override fun onDetachedFromWindow() {
            animator?.cancel()
            animator = null
            super.onDetachedFromWindow()
        }

        override fun onDraw(canvas: Canvas) {
            val turn = phase * 2 * PI
            // Eight petals that grow and shrink, and the whole thing turns by exactly one petal, so the loop has no seam.
            val depth = 0.05 + 0.035 * sin(turn)
            val spin = phase * 2 * PI / 8
            val size = width * 0.44
            path.rewind()
            for (i in 0..180) {
                val angle = i / 180.0 * 2 * PI
                val radius = size * (1 - depth + depth * cos(8 * angle))
                val x = (width / 2 + radius * cos(angle + spin)).toFloat()
                val y = (height / 2 + radius * sin(angle + spin)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            canvas.drawPath(path, paint)
        }
    }

    /** The dots at the top: the one of this page is long, it flows into the next. */
    private inner class Progress(context: Context, private val count: Int, from: Int) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var at = from.toFloat()
        private var animator: ValueAnimator? = null

        fun move(to: Int) {
            animator?.cancel()
            animator = ValueAnimator.ofFloat(at, to.toFloat()).apply {
                duration = 420
                interpolator = ENTER
                addUpdateListener { at = it.animatedValue as Float; invalidate() }
                start()
            }
        }

        override fun onDraw(canvas: Canvas) {
            val gap = dp(6f).toFloat()
            val small = height.toFloat() * 3
            val long = width - (count - 1) * (small + gap)
            var x = 0f
            for (i in 0 until count) {
                val near = (1f - kotlin.math.abs(at - i)).coerceIn(0f, 1f)
                val length = small + (long - small) * near
                paint.color = ColorUtils.blendARGB(ColorUtils.setAlphaComponent(accent, 60), accent, near)
                canvas.drawRoundRect(x, 0f, x + length, height.toFloat(), height / 2f, height / 2f, paint)
                x += length + gap
            }
        }
    }

    private companion object {
        /** The emphasized curves of Material 3. */
        val ENTER = PathInterpolator(0.05f, 0.7f, 0.1f, 1f)
        val LEAVE = PathInterpolator(0.3f, 0f, 0.8f, 0.15f)
    }
}
