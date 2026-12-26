package com.ziarmal.keyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

/** Premium custom-drawn keyboard v4.
 *  Fixes vs v1: keys are re-laid-out whenever rows change (shift/language/
 *  symbols/emoji actually switch), keys commit on touch-down (fast),
 *  multi-touch typing works, toolbar + suggestion strip on top. */
class KeyboardView(ctx: Context) : View(ctx) {

    interface Listener {
        fun onKey(key: Key, text: String)
        fun onReplaceLast(oldLength: Int, text: String)
        fun onTool(tool: String)
        fun onSuggestion(word: String)
        fun onFontChip(style: Int)
        fun onTranslateTap()
        fun onTranslateSwap()
    }
    var listener: Listener? = null

    var theme: KbTheme = Themes.all[0]
        set(value) { field = value; invalidate() }
    var typeface: Typeface = Typeface.DEFAULT
        set(value) { field = value; invalidate() }
    var rows: List<List<Key>> = emptyList()
        set(value) { field = value; dirty = true; requestLayout(); invalidate() }
    var topLabel: String = "زیارمل کیبورډ"
        set(value) { field = value; invalidate() }
    /** Language label in the centre pill (پښتو / دري / Eng); tap switches. */
    var langLabel: String = "پښتو"
        set(value) { field = value; invalidate() }
    /** When on, a suggestion strip sits under the toolbar. */
    var suggestionsEnabled: Boolean = true
        set(value) { field = value; dirty = true; requestLayout(); invalidate() }
    var suggestions: List<String> = emptyList()
        set(value) { field = value; invalidate() }
    var keyHeightDp: Float = 56f
        set(value) { field = value; dirty = true; requestLayout(); invalidate() }
    var cornerDp: Float = 12f
        set(value) { field = value; invalidate() }
    var shiftState: Int = 0   // 0 off, 1 shift, 2 caps lock
        set(value) { field = value; invalidate() }
    /** v6: Mohammad's own photo behind the letters (null = theme gradient). */
    var bgBitmap: Bitmap? = null
        set(value) { field = value; invalidate() }
    var bgDim: Int = 45        // 0..80 dark overlay so letters stay readable
        set(value) { field = value; invalidate() }
    var bgFit: Int = 0         // 0 fill (crop), 1 whole photo, 2 stretch
        set(value) { field = value; invalidate() }
    /** v7: font category chips row above the keyboard (scrollable). */
    var fontChipsEnabled: Boolean = true
        set(value) { field = value; dirty = true; requestLayout(); invalidate() }
    var fontStyle: Int = 0     // active TextStyles index, chip highlight
        set(value) { field = value; invalidate() }
    /** v10: offline auto-translator strip (🌐 toolbar toggle). */
    var translateEnabled: Boolean = true
        set(value) { field = value; dirty = true; requestLayout(); invalidate() }
    var translateText: String = ""
        set(value) { field = value; invalidate() }
    var translateDir: Int = 0  // 0 English->Pashto 🇦🇫, 1 Pashto->English 🇺🇸
        set(value) { field = value; invalidate() }
    var translateApprox: Boolean = false
        set(value) { field = value; invalidate() }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val handler = Handler(Looper.getMainLooper())

    private data class Placed(val key: Key, val rect: RectF)
    private var placed: List<Placed> = emptyList()
    private var dirty = true
    private val pressedIds = HashMap<Int, Placed>()
    private var popup: List<String> = emptyList()
    private var popupRects: List<RectF> = emptyList()
    private var popupIndex = -1
    private var popupFor: Placed? = null
    private var repeatRunnable: Runnable? = null
    /** v9: cached procedural black-fur background (furry theme only). */
    private var furryBg: Bitmap? = null
    private var longPressRunnable: Runnable? = null

    private fun dp(v: Float) = v * resources.displayMetrics.density
    private val toolbarH get() = dp(48f)
    private val translateH get() = if (translateEnabled) dp(60f) else 0f
    private val chipH get() = if (fontChipsEnabled) dp(42f) else 0f
    private val stripH get() = if (suggestionsEnabled) dp(44f) else 0f
    private val chipTop get() = toolbarH + translateH
    private val stripTop get() = chipTop + chipH
    private val topH get() = stripTop + stripH
    private fun translateFlagRect() = RectF(dp(6f), toolbarH + dp(6f), dp(92f), toolbarH + translateH - dp(6f))
    private fun translateRect() = RectF(dp(98f), toolbarH + dp(6f), width - dp(6f), toolbarH + translateH - dp(6f))
    private var chipScroll = 0f
    private var chipPointer = -1
    private var chipDownX = 0f
    private var chipDownY = 0f
    private var chipLastX = 0f
    private var chipDragged = false

    /** Chip rects in view coordinates, shifted by the scroll offset. */
    private fun chipRects(): List<RectF> {
        if (!fontChipsEnabled) return emptyList()
        textPaint.typeface = Typeface.DEFAULT_BOLD
        textPaint.textSize = dp(14.5f)
        val gap = dp(7f); val padX = dp(15f)
        var x = dp(7f) - chipScroll
        val top = chipTop + dp(4f); val bottom = chipTop + chipH - dp(5f)
        return TextStyles.chips.map { chip ->
            val w = textPaint.measureText(chip.label) + padX * 2
            val r = RectF(x, top, x + w, bottom)
            x += w + gap
            r
        }
    }
    private fun chipMaxScroll(): Float {
        val rects = chipRects()
        if (rects.isEmpty()) return 0f
        val total = rects.last().right + chipScroll + dp(7f)
        return (total - width).coerceAtLeast(0f)
    }

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val w = MeasureSpec.getSize(widthSpec)
        val h = (topH + rows.size * dp(keyHeightDp) + dp(8f)).toInt()
        setMeasuredDimension(w, h)
    }

    private fun layoutKeys() {
        if (width == 0) return
        val list = ArrayList<Placed>()
        val pad = dp(5f)
        val gap = dp(5f)
        val rowH = dp(keyHeightDp)
        rows.forEachIndexed { r, row ->
            val totalWeight = row.sumOf { it.weight.toDouble() }.toFloat()
            val avail = width - pad * 2 - gap * (row.size - 1)
            var x = pad
            val y = topH + r * rowH
            for (key in row) {
                val kw = avail * key.weight / totalWeight
                list.add(Placed(key, RectF(x, y + gap / 2, x + kw, y + rowH - gap / 2)))
                x += kw + gap
            }
        }
        placed = list
        dirty = false
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        dirty = true
        furryBg = null
    }

    /** v9 «تور وړین زرین»: black fur made in our own code — thousands of
     *  short dark strands + a few gold sparkles, cached as one bitmap so
     *  typing stays fast. No other app's assets are used. */
    private fun furryBackground(): Bitmap? {
        if (width <= 0 || height <= 0) return null
        furryBg?.let { if (it.width == width && it.height == height) return it }
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val fp = Paint(Paint.ANTI_ALIAS_FLAG)
        fp.shader = LinearGradient(0f, 0f, 0f, height.toFloat(),
            theme.bgTop, theme.bgBottom, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, width.toFloat(), height.toFloat(), fp)
        fp.shader = null
        // velvet sheen: soft diagonal light bands over the black pile
        for (band in 0..3) {
            val bx = width * (0.08f + band * 0.27f)
            fp.shader = LinearGradient(bx - width * 0.16f, 0f, bx + width * 0.16f, height.toFloat(),
                intArrayOf(Color.argb(0, 120, 92, 64), Color.argb(34, 150, 116, 78), Color.argb(0, 120, 92, 64)),
                floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
            c.drawRect(0f, 0f, width.toFloat(), height.toFloat(), fp)
        }
        fp.shader = null
        fp.style = Paint.Style.STROKE
        fp.strokeCap = Paint.Cap.ROUND
        val rnd = Random(20261226)
        val strandCols = intArrayOf(
            Color.argb(90, 62, 48, 38), Color.argb(80, 38, 30, 24),
            Color.argb(70, 88, 70, 52), Color.argb(60, 20, 16, 13),
            Color.argb(55, 110, 88, 64))
        val count = (width * height / 130).coerceIn(6000, 26000)
        for (i in 0 until count) {
            val x = rnd.nextFloat() * width
            val y = rnd.nextFloat() * height
            val len = dp(4f) + rnd.nextFloat() * dp(9f)
            val dx = (rnd.nextFloat() - 0.5f) * dp(5f)
            fp.color = strandCols[rnd.nextInt(strandCols.size)]
            fp.strokeWidth = dp(0.8f) + rnd.nextFloat() * dp(1.1f)
            c.drawLine(x, y, x + dx, y + len, fp)
        }
        // gold stars + sparkles on the black velvet, like the screenshot
        fp.style = Paint.Style.FILL
        for (i in 0 until 90) {
            val x = rnd.nextFloat() * width
            val y = rnd.nextFloat() * height
            val r = dp(1.0f) + rnd.nextFloat() * dp(1.7f)
            fp.color = Color.argb(80 + rnd.nextInt(110), 226, 178, 60)
            c.drawCircle(x, y, r, fp)
        }
        // four-point gold stars ✦ scattered in the pile
        for (i in 0 until 42) {
            val cx = rnd.nextFloat() * width
            val cy = rnd.nextFloat() * height
            val r = dp(4f) + rnd.nextFloat() * dp(7f)
            val w = r * 0.22f
            val path = android.graphics.Path()
            path.moveTo(cx, cy - r); path.lineTo(cx + w, cy - w); path.lineTo(cx + r, cy)
            path.lineTo(cx + w, cy + w); path.lineTo(cx, cy + r); path.lineTo(cx - w, cy + w)
            path.lineTo(cx - r, cy); path.lineTo(cx - w, cy - w); path.close()
            fp.color = Color.argb(110 + rnd.nextInt(110), 232, 190, 80)
            c.drawPath(path, fp)
        }
        furryBg = bmp
        return bmp
    }

    /** Cream fluffy key face: soft layered edge, warm gradient, gold rim
     *  and tiny fur speckles. Used for keys/toolbar/chips in v9 theme. */
    private fun drawFluffy(canvas: Canvas, r: RectF, radius: Float,
                           top: Int, bottom: Int, goldRim: Boolean) {
        // fuzzy halo: expanding translucent outlines (strong plush edge)
        for (i in 5 downTo 1) {
            paint.style = Paint.Style.FILL
            paint.shader = null
            paint.color = Color.argb(18 + i * 16, 246, 231, 204)
            val e = dp(i * 1.25f)
            canvas.drawRoundRect(RectF(r.left - e, r.top - e, r.right + e, r.bottom + e),
                radius + e, radius + e, paint)
        }
        if (goldRim) { // soft gold glow around space/enter/flag
            for (i in 3 downTo 1) {
                paint.style = Paint.Style.FILL; paint.shader = null
                paint.color = Color.argb(16 + i * 12, 242, 201, 76)
                val e = dp(i * 2.2f)
                canvas.drawRoundRect(RectF(r.left - e, r.top - e, r.right + e, r.bottom + e),
                    radius + e, radius + e, paint)
            }
        }
        paint.color = Color.argb(165, 0, 0, 0)
        canvas.drawRoundRect(RectF(r.left, r.top + dp(4f), r.right, r.bottom + dp(4f)),
            radius, radius, paint)
        paint.shader = LinearGradient(0f, r.top, 0f, r.bottom, top, bottom,
            Shader.TileMode.CLAMP)
        canvas.drawRoundRect(r, radius, radius, paint)
        paint.shader = null
        // fur speckles inside the cream face (deterministic per rect)
        val rnd = Random((r.left * 31 + r.top * 17).toInt())
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = dp(0.8f)
        // top velvet sheen
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(0f, r.top, 0f, r.top + r.height() * 0.55f,
            Color.argb(90, 255, 252, 240), Color.argb(0, 255, 252, 240), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(r, radius, radius, paint)
        paint.shader = null
        repeat(150) {
            val x = r.left + dp(4f) + rnd.nextFloat() * (r.width() - dp(8f)).coerceAtLeast(1f)
            val y = r.top + dp(3f) + rnd.nextFloat() * (r.height() - dp(6f)).coerceAtLeast(1f)
            paint.color = when (rnd.nextInt(3)) {
                0 -> Color.argb(88, 146, 110, 72)
                1 -> Color.argb(80, 255, 252, 240)
                else -> Color.argb(64, 196, 158, 104)
            }
            paint.strokeWidth = dp(0.9f) + rnd.nextFloat() * dp(0.9f)
            canvas.drawLine(x, y, x + (rnd.nextFloat() - 0.5f) * dp(4.5f),
                y + dp(4f) + rnd.nextFloat() * dp(4f), paint)
        }
        // plush cushion shading: bright crown, soft dark base
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(0f, r.top, 0f, r.bottom,
            intArrayOf(Color.argb(110, 255, 255, 248), Color.argb(0, 255, 255, 248),
                Color.argb(0, 120, 84, 48), Color.argb(96, 120, 84, 48)),
            floatArrayOf(0f, 0.38f, 0.72f, 1f), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(r, radius, radius, paint)
        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(1.4f)
        paint.color = if (goldRim) Color.argb(235, 212, 160, 23)
                      else Color.argb(120, 190, 152, 96)
        canvas.drawRoundRect(RectF(r.left + dp(0.7f), r.top + dp(0.7f),
            r.right - dp(0.7f), r.bottom - dp(0.7f)), radius, radius, paint)
        paint.style = Paint.Style.FILL
    }

    // Toolbar like the reference: 😀 emoji | 👕 theme | [پښتو/دري/Eng] | 📋 clipboard | ⚙ settings
    private data class ToolBtn(val id: String, val label: String, val rect: RectF)
    private fun toolButtons(): List<ToolBtn> {
        val size = dp(36f); val gap = dp(4f); val y = dp(6f)
        val left = listOf("emoji" to "😀", "theme" to "👕", "points" to "✦", "islamic" to "🕌", "translate" to "🌐")
        val right = listOf("clipboard" to "📋", "settings" to "⚙")
        val out = ArrayList<ToolBtn>()
        left.forEachIndexed { i, (id, label) ->
            val x = dp(6f) + i * (size + gap)
            out.add(ToolBtn(id, label, RectF(x, y, x + size, y + size)))
        }
        right.forEachIndexed { i, (id, label) ->
            val x = width - dp(6f) - (right.size - i) * size - (right.size - i - 1) * gap
            out.add(ToolBtn(id, label, RectF(x, y, x + size, y + size)))
        }
        return out
    }

    /** Centre language pill; tapping it switches Pashto -> Dari -> English. */
    private fun langPillRect(): RectF {
        val leftEnd = dp(6f) + 5 * (dp(36f) + dp(4f)) + dp(2f)
        val rightStart = width - dp(6f) - 2 * (dp(36f) + dp(4f))
        val w = (rightStart - leftEnd).coerceAtLeast(dp(56f))
        return RectF(leftEnd, dp(6f), leftEnd + w, dp(42f))
    }

    private fun suggestionRects(): List<RectF> {
        if (!suggestionsEnabled || suggestions.isEmpty()) return emptyList()
        val left = dp(6f); val right = width - dp(6f)
        val w = (right - left) / suggestions.size
        val top = stripTop + dp(3f); val bottom = stripTop + stripH - dp(5f)
        return suggestions.indices.map { i ->
            RectF(left + i * w + dp(3f), top, left + (i + 1) * w - dp(3f), bottom)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (dirty) layoutKeys()
        if (theme.furry) {
            // v9 design replaces the photo background so the black fur shows
            furryBackground()?.let { canvas.drawBitmap(it, 0f, 0f, paint) }
        } else {
        paint.shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(), theme.bgTop, theme.bgBottom, Shader.TileMode.CLAMP
        )
        paint.style = Paint.Style.FILL
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null
        }
        // ---- own photo background, behind the letters ----
        (if (theme.furry) null else bgBitmap)?.let { bmp ->
            val bw = bmp.width.toFloat(); val bh = bmp.height.toFloat()
            val dst = when (bgFit) {
                1 -> { // whole photo, centred
                    val scale = minOf(width / bw, height / bh)
                    val dw = bw * scale; val dh = bh * scale
                    RectF((width - dw) / 2, (height - dh) / 2, (width + dw) / 2, (height + dh) / 2)
                }
                2 -> RectF(0f, 0f, width.toFloat(), height.toFloat())
                else -> { // fill: centre-crop like a wallpaper
                    val scale = maxOf(width / bw, height / bh)
                    val dw = bw * scale; val dh = bh * scale
                    RectF((width - dw) / 2, (height - dh) / 2, (width + dw) / 2, (height + dh) / 2)
                }
            }
            paint.alpha = 255
            canvas.drawBitmap(bmp, null, dst, paint)
            // dim overlay so the letters stay clear over any photo
            paint.color = Color.argb((bgDim.coerceIn(0, 80) * 255 / 100), 0, 0, 0)
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
            paint.alpha = 255
        }

        // ---- toolbar: 😀 👕 [language] 📋 ⚙ ----
        for (btn in toolButtons()) {
            if (theme.furry) {
                drawFluffy(canvas, btn.rect, dp(20f),
                    lighten(theme.specialBg, 1.12f), darken(theme.specialBg, 0.92f), true)
            } else {
            paint.color = translucent(theme.specialBg, 175)
            canvas.drawRoundRect(btn.rect, dp(12f), dp(12f), paint)
            }
            textPaint.typeface = Typeface.DEFAULT_BOLD
            textPaint.color = theme.specialText
            textPaint.textSize = dp(19f)
            val ty = btn.rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(btn.label, btn.rect.centerX(), ty, textPaint)
        }
        // centre language pill
        val pill = langPillRect()
        paint.shader = LinearGradient(
            0f, pill.top, 0f, pill.bottom,
            lighten(theme.accent, 1.1f), darken(theme.accent, 0.85f), Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(pill, dp(18f), dp(18f), paint)
        paint.shader = null
        textPaint.typeface = typeface
        textPaint.color = if (theme.furry) Color.parseColor("#241A12") else Color.WHITE
        textPaint.textSize = dp(18f)
        textPaint.isFakeBoldText = true
        val pillTy = pill.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(langLabel, pill.centerX(), pillTy, textPaint)
        textPaint.isFakeBoldText = false

        // ---- v10 auto-translator strip: flag = direction, tap text = insert ----
        if (translateEnabled) {
            val fr = translateFlagRect(); val tr = translateRect()
            if (theme.furry) {
                drawFluffy(canvas, fr, dp(20f), lighten(theme.accent, 1.05f), darken(theme.accent, 0.9f), true)
                drawFluffy(canvas, tr, dp(20f), lighten(theme.keyBg, 1.08f), darken(theme.keyBg, 0.94f), true)
            } else {
                paint.color = theme.accent
                canvas.drawRoundRect(fr, dp(16f), dp(16f), paint)
                paint.color = translucent(theme.keyBg, 200)
                canvas.drawRoundRect(tr, dp(16f), dp(16f), paint)
            }
            textPaint.typeface = Typeface.DEFAULT_BOLD
            textPaint.color = if (theme.furry) Color.parseColor("#241A12") else Color.WHITE
            textPaint.textSize = dp(17f)
            val flag = if (translateDir == 0) "🇦🇫 ⇄" else "🇺🇸 ⇄"
            canvas.drawText(flag, fr.centerX(),
                fr.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f, textPaint)
            val shown = when {
                translateText.isEmpty() && translateDir == 0 -> "English ولیکه، پښتو ژباړه دلته راځي…"
                translateText.isEmpty() -> "پښتو ولیکه، English ژباړه دلته راځي…"
                translateApprox -> "≈ $translateText"
                else -> translateText
            }
            textPaint.typeface = typeface
            textPaint.color = theme.keyText
            textPaint.textSize = dp(16.5f)
            textPaint.textAlign = Paint.Align.LEFT
            val ell = android.text.TextUtils.ellipsize(shown, android.text.TextPaint(textPaint),
                (tr.width() - dp(58f)).coerceAtLeast(dp(40f)),
                android.text.TextUtils.TruncateAt.END).toString()
            canvas.drawText(ell, tr.left + dp(13f),
                tr.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f, textPaint)
            textPaint.textAlign = Paint.Align.CENTER
            // gold digital send circle
            paint.style = Paint.Style.FILL
            paint.shader = LinearGradient(0f, tr.top, 0f, tr.bottom,
                Color.parseColor("#F2C94C"), Color.parseColor("#C99700"), Shader.TileMode.CLAMP)
            canvas.drawCircle(tr.right - dp(24f), tr.centerY(), dp(17f), paint)
            paint.shader = null
            textPaint.typeface = Typeface.DEFAULT_BOLD
            textPaint.color = Color.parseColor("#241A12")
            textPaint.textSize = dp(18f)
            canvas.drawText("↵", tr.right - dp(24f),
                tr.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f, textPaint)
            // tiny organised label, top corner of the strip
            textPaint.textSize = dp(9.5f)
            textPaint.color = if (theme.furry) Color.parseColor("#9A6B00") else theme.accent
            canvas.drawText("🌐 ژباړه • OFFLINE", tr.left + dp(52f), tr.top + dp(12f), textPaint)
        }

        // ---- font category chips (v7): tap = typed text takes that style ----
        if (fontChipsEnabled) {
            val rects = chipRects()
            canvas.save()
            canvas.clipRect(0f, chipTop, width.toFloat(), chipTop + chipH)
            rects.forEachIndexed { i, rect ->
                val chip = TextStyles.chips[i]
                val selected = chip.style == fontStyle
                if (selected) {
                    paint.shader = LinearGradient(
                        0f, rect.top, 0f, rect.bottom,
                        lighten(theme.accent, 1.12f), darken(theme.accent, 0.85f),
                        Shader.TileMode.CLAMP
                    )
                } else {
                    paint.shader = null
                    paint.color = translucent(theme.specialBg, 185)
                }
                if (theme.furry && !selected) {
                    paint.shader = null
                    drawFluffy(canvas, rect, dp(17f),
                        lighten(theme.specialBg, 1.12f), darken(theme.specialBg, 0.92f), false)
                } else {
                    canvas.drawRoundRect(rect, dp(17f), dp(17f), paint)
                }
                paint.shader = null
                textPaint.typeface = Typeface.DEFAULT_BOLD
                textPaint.color = if (selected && theme.furry) Color.parseColor("#241A12")
                    else if (selected) Color.WHITE else theme.specialText
                textPaint.textSize = dp(14.5f)
                val ty = rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
                canvas.drawText(
                    (if (selected) "✓ " else "") + chip.label, rect.centerX(), ty, textPaint
                )
            }
            canvas.restore()
        }

        // ---- suggestion strip (کلمات) ----
        if (suggestionsEnabled) {
            if (suggestions.isEmpty()) {
                textPaint.typeface = typeface
                textPaint.color = theme.accent
                textPaint.textSize = dp(15f)
                textPaint.isFakeBoldText = true
                canvas.drawText("✦ $topLabel ✦", width / 2f, stripTop + dp(28f), textPaint)
                textPaint.isFakeBoldText = false
            } else {
                val rects = suggestionRects()
                rects.forEachIndexed { i, rect ->
                    if (theme.furry) {
                        drawFluffy(canvas, rect, dp(18f),
                            lighten(theme.keyBg, 1.08f), darken(theme.keyBg, 0.94f), false)
                    } else {
                    paint.color = translucent(theme.keyBg, 165)
                    canvas.drawRoundRect(rect, dp(12f), dp(12f), paint)
                    }
                    textPaint.typeface = typeface
                    textPaint.color = theme.keyText
                    textPaint.textSize = dp(17f)
                    val ty = rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
                    canvas.drawText(suggestions[i], rect.centerX(), ty, textPaint)
                }
            }
        }

        // ---- keys ----
        val radius = if (theme.furry) dp(maxOf(cornerDp, 22f)) else dp(cornerDp)
        val pressedSet = pressedIds.values.toSet()
        for (p in placed) {
            val isSpecial = p.key.type != KeyType.CHAR
            val isPressed = pressedSet.contains(p)
            val r = RectF(p.rect)
            if (isPressed) r.inset(dp(1.5f), dp(1.5f))
            val base = when {
                p.key.type == KeyType.SHIFT && shiftState > 0 -> theme.accent
                isSpecial -> theme.specialBg
                else -> theme.keyBg
            }
            if (theme.furry) {
                drawFluffy(canvas, r, radius,
                    lighten(base, if (isPressed) 0.92f else 1.10f),
                    darken(base, if (isPressed) 1.02f else 0.90f),
                    p.key.type == KeyType.SPACE || p.key.type == KeyType.ENTER ||
                        (p.key.type == KeyType.SHIFT && shiftState > 0))
            } else {
            paint.color = Color.argb(70, 0, 0, 0)
            canvas.drawRoundRect(
                RectF(r.left, r.top + dp(2.5f), r.right, r.bottom + dp(2.5f)), radius, radius, paint
            )
            val keyAlpha = if (bgBitmap != null && !isPressed) 158 else 255
            paint.shader = LinearGradient(
                0f, r.top, 0f, r.bottom,
                translucent(lighten(base, if (isPressed) 0.8f else 1.14f), keyAlpha),
                translucent(darken(base, if (isPressed) 1.0f else 0.9f), keyAlpha),
                Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(r, radius, radius, paint)
            paint.shader = null
            }
            if (p.key.type == KeyType.SPACE) {
                paint.color = theme.accent
                val uw = r.width() * 0.35f
                canvas.drawRoundRect(
                    RectF(r.centerX() - uw / 2, r.bottom - dp(7f), r.centerX() + uw / 2, r.bottom - dp(4.5f)),
                    dp(2f), dp(2f), paint
                )
            }
            // Small alternate letter in the key corner (like the reference
            // screenshot): long-press the key to type it.
            if (p.key.longPress.isNotEmpty()) {
                textPaint.typeface = typeface
                textPaint.color = if (theme.furry) Color.parseColor("#9A6B00") else theme.accent
                textPaint.textSize = dp(11f)
                textPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(p.key.longPress[0], r.left + dp(6f), r.top + dp(15f), textPaint)
                textPaint.textAlign = Paint.Align.CENTER
            }
            textPaint.typeface = typeface
            textPaint.color =
                if (p.key.type == KeyType.SHIFT && shiftState > 0)
                    (if (theme.furry) Color.parseColor("#241A12") else Color.WHITE)
                else if (isSpecial) theme.specialText else theme.keyText
            val label = when {
                p.key.type == KeyType.SHIFT && shiftState == 2 -> "⇪"
                theme.furry && p.key.type == KeyType.SPACE -> "✦ زیارمل کیبورډ ✦"
                else -> p.key.label
            }
            textPaint.textSize = when {
                p.key.type == KeyType.POINT_DESIGN && label.length > 14 -> dp(13f)
                p.key.type == KeyType.STYLE -> if (label.length > 22) dp(14f) else dp(16f)
                p.key.type == KeyType.PHRASE -> when {
                    label.length > 30 -> dp(13f)
                    label.length > 18 -> dp(14f)
                    else -> dp(15.5f)
                }
                p.key.type == KeyType.CLIP || p.key.type == KeyType.NONE -> dp(15f)
                p.key.type == KeyType.SPACE -> dp(14f)
                label.length > 2 -> dp(16f)
                label.codePointCount(0, label.length) == 1 && label[0].code > 0xFFFF -> dp(24f)
                else -> dp(21f)
            }
            if (p.key.type == KeyType.CLIP || p.key.type == KeyType.NONE) {
                textPaint.textAlign = Paint.Align.LEFT
                val ty = r.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
                canvas.drawText(label, r.left + dp(14f), ty, textPaint)
                textPaint.textAlign = Paint.Align.CENTER
            } else {
                val ty = r.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
                canvas.drawText(label, r.centerX(), ty, textPaint)
            }
        }

        // ---- press preview bubble ----
        val lastPressed = pressedIds.values.lastOrNull()
        if (lastPressed != null && popup.isEmpty() &&
            lastPressed.key.type == KeyType.CHAR && lastPressed.key.label.length == 1
        ) {
            val bw = dp(56f); val bh = dp(60f)
            var left = lastPressed.rect.centerX() - bw / 2
            left = left.coerceIn(dp(4f), (width - bw - dp(4f)).coerceAtLeast(dp(4f)))
            val topB = (lastPressed.rect.top - bh - dp(6f)).coerceAtLeast(dp(2f))
            val rect = RectF(left, topB, left + bw, topB + bh)
            paint.color = Color.argb(90, 0, 0, 0)
            canvas.drawRoundRect(
                RectF(rect.left, rect.top + dp(3f), rect.right, rect.bottom + dp(3f)), dp(14f), dp(14f), paint
            )
            paint.shader = LinearGradient(
                0f, rect.top, 0f, rect.bottom, theme.accent, darken(theme.accent, 0.8f), Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(rect, dp(14f), dp(14f), paint)
            paint.shader = null
            textPaint.typeface = typeface
            textPaint.color = if (theme.furry) Color.parseColor("#241A12") else Color.WHITE
            textPaint.textSize = dp(32f)
            textPaint.isFakeBoldText = true
            val ty = rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(lastPressed.key.label, rect.centerX(), ty, textPaint)
            textPaint.isFakeBoldText = false
        }

        // ---- long-press alternates popup ----
        if (popup.isNotEmpty()) {
            popupRects.forEachIndexed { i, rect ->
                paint.color = Color.argb(90, 0, 0, 0)
                canvas.drawRoundRect(
                    RectF(rect.left, rect.top + dp(3f), rect.right, rect.bottom + dp(3f)), dp(12f), dp(12f), paint
                )
                paint.color = if (i == popupIndex) theme.accent else theme.keyBg
                canvas.drawRoundRect(rect, dp(12f), dp(12f), paint)
                textPaint.typeface = typeface
                textPaint.color = if (i == popupIndex)
                    (if (theme.furry) Color.parseColor("#241A12") else Color.WHITE)
                    else theme.keyText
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
        return Color.argb(Color.alpha(color), r, g, b)
    }
    /** With a photo background, key faces go translucent so the photo
     *  shows through behind the letters; text itself stays solid. */
    private fun translucent(color: Int, alpha: Int): Int =
        if (bgBitmap == null || theme.furry) color
        else Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    private fun darken(color: Int, f: Float) = lighten(color, f)

    private fun keyAt(x: Float, y: Float): Placed? {
        if (dirty) layoutKeys()
        return placed.firstOrNull { it.rect.contains(x, y) }
            ?: if (y > topH) placed.minByOrNull { p ->
                val dx = x - p.rect.centerX(); val dy = y - p.rect.centerY()
                dx * dx + dy * dy
            } else null
    }

    private fun showPopup(p: Placed) {
        popup = p.key.longPress
        popupFor = p
        val w = dp(50f); val h = dp(56f); val gap = dp(4f)
        val total = popup.size * w + (popup.size - 1) * gap
        var left = p.rect.centerX() - total / 2
        left = left.coerceIn(dp(4f), (width - total - dp(4f)).coerceAtLeast(dp(4f)))
        val top = (p.rect.top - h - dp(8f)).coerceAtLeast(dp(2f))
        popupRects = popup.indices.map { i ->
            RectF(left + i * (w + gap), top, left + i * (w + gap) + w, top + h)
        }
        popupIndex = 0
    }

    private fun cancelTimers() {
        longPressRunnable?.let { handler.removeCallbacks(it) }
        longPressRunnable = null
        repeatRunnable?.let { handler.removeCallbacks(it) }
        repeatRunnable = null
    }

    private fun pressDown(pointerId: Int, x: Float, y: Float) {
        // toolbar / suggestions first
        if (y < topH) {
            if (translateEnabled && y >= toolbarH && y < toolbarH + translateH) {
                if (translateFlagRect().contains(x, y)) listener?.onTranslateSwap()
                else if (translateRect().contains(x, y)) listener?.onTranslateTap()
                return
            }
            if (fontChipsEnabled && y >= chipTop && y < chipTop + chipH) {
                chipPointer = pointerId
                chipDownX = x; chipDownY = y; chipLastX = x; chipDragged = false
                // Apply on touch-down (like the keys): a tap must never be
                // lost because the finger slid before lifting (bug report
                // 2026-12-20, chips did not apply).
                val idx = chipRects().indexOfFirst { it.contains(x, y) }
                if (idx >= 0) listener?.onFontChip(TextStyles.chips[idx].style)
                return
            }
            if (y < toolbarH) {
                toolButtons().firstOrNull { it.rect.contains(x, y) }?.let {
                    listener?.onTool(it.id); return
                }
                if (langPillRect().contains(x, y)) {
                    listener?.onTool("lang"); return
                }
            } else {
                val rects = suggestionRects()
                val idx = rects.indexOfFirst { it.contains(x, y) }
                if (idx >= 0 && idx < suggestions.size) {
                    listener?.onSuggestion(suggestions[idx]); return
                }
            }
            return
        }
        val p = keyAt(x, y) ?: return
        if (p.key.type == KeyType.NONE) return
        pressedIds[pointerId] = p
        // Commit immediately on touch-down: fast, responsive typing.
        listener?.onKey(p.key, p.key.output)
        if (p.key.type == KeyType.BACKSPACE) {
            val r = object : Runnable {
                override fun run() {
                    listener?.onKey(p.key, "")
                    handler.postDelayed(this, 55)
                }
            }
            repeatRunnable = r
            handler.postDelayed(r, 380)
        } else if (p.key.longPress.isNotEmpty()) {
            val r = Runnable {
                if (pressedIds[pointerId] == p) {
                    showPopup(p)
                    invalidate()
                }
            }
            longPressRunnable = r
            handler.postDelayed(r, 350)
        }
        invalidate()
    }

    private fun chipUp(x: Float, y: Float) {
        // Chip already applied on touch-down; lifting only ends scrolling.
        chipPointer = -1; chipDragged = false
        invalidate()
    }

    private fun pressUp(pointerId: Int) {
        val p = pressedIds.remove(pointerId)
        if (popup.isNotEmpty() && p != null && p == popupFor) {
            if (popupIndex in popup.indices) {
                // The base char was already committed on touch-down; replace it.
                listener?.onReplaceLast(p.key.output.length, popup[popupIndex])
            }
            popup = emptyList(); popupRects = emptyList(); popupIndex = -1; popupFor = null
        }
        if (pressedIds.isEmpty()) cancelTimers()
        invalidate()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> pressDown(event.getPointerId(0), event.x, event.y)
            MotionEvent.ACTION_POINTER_DOWN -> {
                val i = event.actionIndex
                pressDown(event.getPointerId(i), event.getX(i), event.getY(i))
            }
            MotionEvent.ACTION_MOVE -> {
                if (chipPointer >= 0) {
                    val dx = event.x - chipLastX
                    chipLastX = event.x
                    if (kotlin.math.abs(event.x - chipDownX) > dp(18f)) chipDragged = true
                    if (chipDragged) {
                        chipScroll = (chipScroll - dx).coerceIn(0f, chipMaxScroll())
                        invalidate()
                    }
                }
                if (popup.isNotEmpty()) {
                    val idx = popupRects.indexOfFirst {
                        event.x >= it.left - dp(8f) && event.x <= it.right + dp(8f)
                    }
                    if (idx >= 0 && idx != popupIndex) { popupIndex = idx; invalidate() }
                }
            }
            MotionEvent.ACTION_POINTER_UP -> {
                if (event.getPointerId(event.actionIndex) == chipPointer) chipUp(event.x, event.y)
                else pressUp(event.getPointerId(event.actionIndex))
            }
            MotionEvent.ACTION_UP -> {
                if (chipPointer >= 0) chipUp(event.x, event.y)
                else pressUp(event.getPointerId(0))
            }
            MotionEvent.ACTION_CANCEL -> {
                chipPointer = -1; chipDragged = false
                pressedIds.clear()
                popup = emptyList(); popupRects = emptyList(); popupIndex = -1; popupFor = null
                cancelTimers()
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
