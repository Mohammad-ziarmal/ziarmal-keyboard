package com.ziarmal.keyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View

/** Premium custom-drawn keyboard: gradient themes, rounded keys with
 *  shadows, press bubble, long-press alternates popup. */
class KeyboardView(ctx: Context) : View(ctx) {

    interface Listener { fun onKey(key: Key, text: String) }
    var listener: Listener? = null

    var theme: KbTheme = Themes.all[0]
    var typeface: Typeface = Typeface.DEFAULT
    var rows: List<List<Key>> = emptyList()
        set(value) { field = value; requestLayout(); invalidate() }
    var topLabel: String = "زیارمل کیبورډ"

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val handler = Handler(Looper.getMainLooper())

    private data class Placed(val key: Key, val rect: RectF)
    private var placed: List<Placed> = emptyList()
    private var pressed: Placed? = null
    private var longPressFired = false
    private var popup: List<String> = emptyList()
    private var popupRects: List<RectF> = emptyList()
    private var popupIndex = -1
    private var repeatRunnable: Runnable? = null

    private fun dp(v: Float) = v * resources.displayMetrics.density

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val w = MeasureSpec.getSize(widthSpec)
        val rowH = dp(56f)
        val h = (dp(30f) + rows.size * rowH + dp(10f)).toInt()
        setMeasuredDimension(w, h)
    }

    private fun layoutKeys() {
        val list = ArrayList<Placed>()
        val pad = dp(5f)
        val gap = dp(5f)
        val top = dp(30f)
        val rowH = dp(56f)
        rows.forEachIndexed { r, row ->
            val totalWeight = row.sumOf { it.weight.toDouble() }.toFloat()
            val avail = width - pad * 2 - gap * (row.size - 1)
            var x = pad
            val y = top + r * rowH
            for (key in row) {
                val kw = avail * key.weight / totalWeight
                list.add(Placed(key, RectF(x, y + gap / 2, x + kw, y + rowH - gap / 2)))
                x += kw + gap
            }
        }
        placed = list
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        layoutKeys()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (placed.isEmpty() && width > 0) layoutKeys()
        // gradient background
        paint.shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            theme.bgTop, theme.bgBottom, Shader.TileMode.CLAMP
        )
        paint.style = Paint.Style.FILL
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null

        // top bar: brand + language
        textPaint.typeface = typeface
        textPaint.color = theme.accent
        textPaint.textSize = dp(15f)
        textPaint.isFakeBoldText = true
        canvas.drawText("✦  $topLabel  ✦", width / 2f, dp(21f), textPaint)
        textPaint.isFakeBoldText = false

        val radius = dp(12f)
        for (p in placed) {
            val isSpecial = p.key.type != KeyType.CHAR
            val isPressed = pressed === p
            val r = RectF(p.rect)
            if (isPressed) r.inset(dp(1.5f), dp(1.5f))
            // shadow
            paint.color = Color.argb(70, 0, 0, 0)
            canvas.drawRoundRect(RectF(r.left, r.top + dp(2.5f), r.right, r.bottom + dp(2.5f)), radius, radius, paint)
            // key body (subtle vertical gradient)
            val base = if (isSpecial) theme.specialBg else theme.keyBg
            paint.shader = LinearGradient(
                0f, r.top, 0f, r.bottom,
                lighten(base, if (isPressed) 0.85f else 1.12f),
                darken(base, if (isPressed) 1.0f else 0.92f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(r, radius, radius, paint)
            paint.shader = null
            // accent underline for space key
            if (p.key.type == KeyType.SPACE) {
                paint.color = theme.accent
                val uw = r.width() * 0.35f
                canvas.drawRoundRect(
                    RectF(r.centerX() - uw / 2, r.bottom - dp(7f), r.centerX() + uw / 2, r.bottom - dp(4.5f)),
                    dp(2f), dp(2f), paint
                )
            }
            // label
            textPaint.color = if (isSpecial) theme.specialText else theme.keyText
            textPaint.textSize = when {
                p.key.type == KeyType.SPACE -> dp(14f)
                p.key.label.length > 2 -> dp(15f)
                else -> dp(21f)
            }
            val ty = r.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(p.key.label, r.centerX(), ty, textPaint)
        }

        // press preview bubble
        pressed?.let { p ->
            if (popup.isEmpty() && p.key.type == KeyType.CHAR && p.key.label.length == 1) {
                val bw = dp(54f); val bh = dp(58f)
                var left = p.rect.centerX() - bw / 2
                left = left.coerceIn(dp(4f), width - bw - dp(4f))
                val topB = (p.rect.top - bh - dp(6f)).coerceAtLeast(dp(32f))
                val rect = RectF(left, topB, left + bw, topB + bh)
                paint.color = Color.argb(90, 0, 0, 0)
                canvas.drawRoundRect(RectF(rect.left, rect.top + dp(3f), rect.right, rect.bottom + dp(3f)), dp(14f), dp(14f), paint)
                paint.shader = LinearGradient(0f, rect.top, 0f, rect.bottom, theme.accent, darken(theme.accent, 0.8f), Shader.TileMode.CLAMP)
                canvas.drawRoundRect(rect, dp(14f), dp(14f), paint)
                paint.shader = null
                textPaint.color = Color.WHITE
                textPaint.textSize = dp(30f)
                textPaint.isFakeBoldText = true
                val ty = rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
                canvas.drawText(p.key.label, rect.centerX(), ty, textPaint)
                textPaint.isFakeBoldText = false
            }
        }

        // long-press alternates popup
        if (popup.isNotEmpty()) {
            popupRects.forEachIndexed { i, rect ->
                paint.color = Color.argb(90, 0, 0, 0)
                canvas.drawRoundRect(RectF(rect.left, rect.top + dp(3f), rect.right, rect.bottom + dp(3f)), dp(12f), dp(12f), paint)
                paint.color = if (i == popupIndex) theme.accent else theme.keyBg
                canvas.drawRoundRect(rect, dp(12f), dp(12f), paint)
                textPaint.color = if (i == popupIndex) Color.WHITE else theme.keyText
                textPaint.textSize = dp(22f)
                val ty = rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
                canvas.drawText(popup[i], rect.centerX(), ty, textPaint)
            }
        }
    }

    private fun lighten(color: Int, f: Float): Int {
        val r = (Color.red(color) * f).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * f).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * f).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }
    private fun darken(color: Int, f: Float) = lighten(color, f)

    private fun keyAt(x: Float, y: Float): Placed? =
        placed.firstOrNull { it.rect.contains(x, y) }
            ?: placed.minByOrNull { p ->
                val dx = x - p.rect.centerX(); val dy = y - p.rect.centerY()
                dx * dx + dy * dy
            }?.takeIf { y > dp(28f) }

    private val longPressRunnable = Runnable {
        val p = pressed ?: return@Runnable
        if (p.key.type == KeyType.BACKSPACE) {
            longPressFired = true
            startRepeat(p)
        } else if (p.key.longPress.isNotEmpty()) {
            longPressFired = true
            showPopup(p)
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            invalidate()
        }
    }

    private fun startRepeat(p: Placed) {
        val r = object : Runnable {
            override fun run() {
                listener?.onKey(p.key, "")
                handler.postDelayed(this, 60)
            }
        }
        repeatRunnable = r
        handler.post(r)
    }

    private fun showPopup(p: Placed) {
        popup = p.key.longPress
        val w = dp(48f); val h = dp(54f); val gap = dp(4f)
        val total = popup.size * w + (popup.size - 1) * gap
        var left = p.rect.centerX() - total / 2
        left = left.coerceIn(dp(4f), (width - total - dp(4f)).coerceAtLeast(dp(4f)))
        val top = (p.rect.top - h - dp(8f)).coerceAtLeast(dp(32f))
        popupRects = popup.indices.map { i ->
            RectF(left + i * (w + gap), top, left + i * (w + gap) + w, top + h)
        }
        popupIndex = 0
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val p = keyAt(event.x, event.y) ?: return true
                pressed = p
                longPressFired = false
                popup = emptyList(); popupRects = emptyList(); popupIndex = -1
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                handler.postDelayed(longPressRunnable, 380)
                invalidate()
            }
            MotionEvent.ACTION_MOVE -> {
                if (popup.isNotEmpty()) {
                    val idx = popupRects.indexOfFirst { event.x >= it.left - dp(6f) && event.x <= it.right + dp(6f) }
                    if (idx >= 0 && idx != popupIndex) { popupIndex = idx; invalidate() }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                handler.removeCallbacks(longPressRunnable)
                repeatRunnable?.let { handler.removeCallbacks(it) }
                repeatRunnable = null
                val p = pressed
                if (event.actionMasked == MotionEvent.ACTION_UP && p != null) {
                    when {
                        popup.isNotEmpty() && popupIndex in popup.indices ->
                            listener?.onKey(p.key, popup[popupIndex])
                        longPressFired && p.key.type == KeyType.BACKSPACE -> { /* already repeated */ }
                        else -> listener?.onKey(p.key, p.key.output)
                    }
                }
                pressed = null
                popup = emptyList(); popupRects = emptyList(); popupIndex = -1
                invalidate()
            }
        }
        return true
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacksAndMessages(null)
        super.onDetachedFromWindow()
    }
}
