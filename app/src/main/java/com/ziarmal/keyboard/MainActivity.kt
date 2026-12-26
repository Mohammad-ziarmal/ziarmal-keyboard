package com.ziarmal.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

/** Settings + maker page: premium gradient cards, theme/font pickers. */
class MainActivity : Activity() {

    private var onPhotoPicked: (() -> Unit)? = null

    @Deprecated("picker result")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 61 && resultCode == RESULT_OK) {
            val uri = data?.data
            if (uri != null) {
                if (BgPhoto.save(this, uri)) {
                    Toast.makeText(this, "عکس شالید سو 🖼", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "عکس ونه لوستل سو، بل عکس وازمایه", Toast.LENGTH_LONG).show()
                }
                onPhotoPicked?.invoke()
            }
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun c(hex: String) = Color.parseColor(hex)

    private fun gradient(top: String, bottom: String, radius: Int = 24): GradientDrawable =
        GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(c(top), c(bottom))
        ).apply { cornerRadius = dp(radius).toFloat() }

    private fun card(top: String, bottom: String): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradient(top, bottom)
            elevation = dp(10).toFloat()
            setPadding(dp(20), dp(18), dp(20), dp(18))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(16), dp(8), dp(16), dp(8)) }
        }

    private fun title(text: String, size: Float = 20f, color: Int = Color.WHITE): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

    private fun body(text: String, color: Int = c("#E8ECFF")): TextView =
        TextView(this).apply {
            this.text = text
            textSize = 15f
            setTextColor(color)
            gravity = Gravity.CENTER
            setLineSpacing(0f, 1.35f)
        }

    private fun bigButton(text: String, top: String, bottom: String, onClick: () -> Unit): Button =
        Button(this).apply {
            this.text = text
            textSize = 16f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            background = gradient(top, bottom, 16)
            elevation = dp(6).toFloat()
            setPadding(dp(12), dp(14), dp(12), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(8), 0, dp(4)) }
            setOnClickListener { onClick() }
        }

    /** Mini keyboard preview drawn with the theme's own colours. */
    inner class ThemePreview(private val t: KbTheme) : View(this@MainActivity) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onMeasure(w: Int, h: Int) {
            setMeasuredDimension(MeasureSpec.getSize(w), dp(74))
        }
        override fun onDraw(canvas: Canvas) {
            val bg = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(t.bgTop, t.bgBottom)
            ).apply { cornerRadius = dp(14).toFloat() }
            bg.setBounds(0, 0, width, height)
            bg.draw(canvas)
            val pad = dp(8).toFloat(); val gap = dp(4).toFloat()
            val rows = 3; val cols = 8
            val kw = (width - pad * 2 - gap * (cols - 1)) / cols
            val kh = (height - pad * 2 - dp(18) - gap * (rows - 1)) / rows
            for (r in 0 until rows) for (col in 0 until cols) {
                val x = pad + col * (kw + gap); val y = pad + r * (kh + gap)
                p.color = if (r == 2 && col in 2..5) t.accent
                          else if (col == 0 || col == cols - 1) t.specialBg else t.keyBg
                val rad = if (t.furry) kh / 2f else dp(5).toFloat()
                canvas.drawRoundRect(RectF(x, y, x + kw, y + kh), rad, rad, p)
                if (t.furry) {
                    p.style = Paint.Style.STROKE; p.strokeWidth = dp(1).toFloat()
                    p.color = t.accent
                    canvas.drawRoundRect(RectF(x, y, x + kw, y + kh), rad, rad, p)
                    p.style = Paint.Style.FILL
                }
            }
            p.color = t.accent
            p.textAlign = Paint.Align.CENTER
            p.textSize = dp(13).toFloat()
            p.typeface = Typeface.DEFAULT_BOLD
            canvas.drawText("پښتو ABC 123", width / 2f, height - dp(7).toFloat(), p)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Prefs.ensurePlainV5(this)
        Prefs.ensureFurryV9(this)
        Prefs.ensureVelvetV11(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradient("#141E46", "#070B1E", 0)
        }
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)

        // ---------- Header ----------
        val header = card("#1D2A6B", "#0B1026")
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.logo)
            layoutParams = LinearLayout.LayoutParams(dp(120), dp(120)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
            }
        }
        header.addView(logo)
        header.addView(title("زیارمل کیبورډ", 30f, c("#FFD166")))
        header.addView(body("پښتو • دری • English\nمکمل توري • پواینټونه • ډیزاینونه • فونټونه"))
        header.addView(body("جوړوونکی: Mohammad Ziarmal", c("#FFD166")))
        root.addView(header)

        // ---------- Feature cards ----------
        val feat = card("#172554", "#020617")
        feat.addView(title("✦ ځانګړتياوي ✦", 21f, c("#FACC15")))
        feat.addView(body("⌨ مکمل پښتو او دري توري — ټول توري په کیبورډ کي"))
        feat.addView(body("✦ پواینټونه — ډیزاین وټاکه، لیکنه په هغه ډیزاین کي کېږي"))
        feat.addView(body("▲ شکلونه او حرکتونه ( ً ٌ ٍ َ ُ ِ ّ ْ )"))
        feat.addView(body("🎨 ${Themes.all.size} ډیزاینونه • Aa ${Fonts.all.size} فونټونه • ${TextStyles.count} سټایلونه"))
        feat.addView(body("🏷 فونټ چپسونه — د کیبورډ پورته وټاکه، لیکنه سمدستي په هماغه ډیزاین کېږي"))
        feat.addView(body("font سټایلونه — فونټ وټاکه، لیکنه په هماغه ډیزاین کېږي"))
        feat.addView(body("🕌 اسلامي کلمات — په یوه ټک ماشاء الله، سبحان الله، السلام علیکم…"))
        feat.addView(body("📋 کلپ بورډ • 💡 د کلمو وړاندیزونه • 😀 ایموجي"))
        feat.addView(body("🖼 خپل عکس شالید — خپل عکس د تورو شاته راوله"))
        feat.addView(body("🔒 انټرنیټ نه کاروي — لیکنه دي ستا په موبایل کي پاته کېږي", c("#A7F3D0")))
        root.addView(feat)

        // ---------- Enable steps ----------
        val steps = card("#0E3B2E", "#06231B")
        steps.addView(title("کیبورډ چالان کړه", 21f, c("#A7F3D0")))
        steps.addView(body("لومړی ګام: لاندي تڼۍ ووهه او «زیارمل کیبورډ» چالان کړه.\nدوهم ګام: بېرته راشه او کیبورډ وټاکه.\n🕌 اسلامي کلمات: په کیبورډ کي 🕌 ووهه او کلمه وټاکه.\n✦ پواینټونه: په کیبورډ کي ✦ ووهه، یو ډیزاین وټاکه، لیکنه به په هغه ډیزاین کي سي؛ بندولو لپاره بیا ✦ ووهه.\n🌐 ژباړه: English ولیکه، پښتو ژباړه به پورته په 🇦🇫 کرښه کي راسي؛ پر ژباړه ووهه، لیکنه به په ژباړه بدله سي. بیرغ ووهه، لوری بدلېږي 🇺🇸. دا ژباړه آفلاین ده، انټرنیټ نه غواړي؛ عامي کلمې او ورځنۍ جملې ژباړي، بشپړه اوږده ژباړه انټرنیټ غواړي."))
        steps.addView(bigButton("۱ ـ کیبورډ چالان کړه", "#059669", "#065F46") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        steps.addView(bigButton("۲ ـ زیارمل کیبورډ وټاکه", "#0D9488", "#115E59") {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        })
        val test = EditText(this).apply {
            hint = "دلته ولیکه، وازمایه…"
            setHintTextColor(c("#9FB3C8"))
            setTextColor(Color.WHITE)
            textSize = 17f
            background = gradient("#123B2F", "#0A2A21", 14)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(10), 0, 0) }
        }
        steps.addView(test)
        root.addView(steps)


        // ---------- Live preview keyboard ----------
        val previewCard = card("#0C4A6E", "#082F49")
        previewCard.addView(title("دلته یې وازمایه", 21f, c("#BAE6FD")))
        previewCard.addView(body("دا هماغه کیبورډ دی — توري ووهه، ډیزاین او فونټ په پورته کارډونو کي بدل کړه."))
        root.addView(previewCard)
        val preview = KeyboardView(this)
        var previewLang = Prefs.lang(this)
        var previewShift = 0
        var previewMode = 0
        var previewSymbolPage = 0
        var previewEmojiPage = 0
        var previewPanelTab = 0
        var previewPointPage = 0
        var previewActivePoint = -1
        var previewFancy = Prefs.int(this, "text_style", 0).coerceIn(0, TextStyles.count - 1)
        var previewStylePage = 0
        var previewStyleCounter = 0
        var previewLastLen = 0
        var previewTranslateDir = if (previewLang == 2) 0 else 1
        var previewJustInserted = ""
        fun updatePreviewTranslate() {
            preview.translateEnabled = Prefs.bool(this, "translate_on", true)
            preview.translateDir = previewTranslateDir
            val source = test.text.toString().substringAfterLast('\n').trim()
            if (source.isEmpty()) { preview.translateText = ""; preview.translateApprox = false; return }
            if (source == previewJustInserted) { preview.translateText = "✓ واچول سو"; preview.translateApprox = false; return }
            previewTranslateDir = Translator.detectDir(source)
            preview.translateDir = previewTranslateDir
            val r = Translator.translate(source, previewTranslateDir)
            preview.translateText = if (r.known == 0)
                "دا کلمه په آفلاین قاموس کي نسته — بله جمله وازمایه" else r.text
            preview.translateApprox = r.approx
        }
        fun refreshPreview() {
            preview.theme = Themes.all[Prefs.theme(this)]
            preview.bgBitmap = BgPhoto.load(this, Prefs.int(this, "bg_blur", 0).coerceIn(0, 10))
            preview.bgDim = Prefs.int(this, "bg_dim", 45).coerceIn(0, 80)
            preview.bgFit = Prefs.int(this, "bg_fit", 0).coerceIn(0, 2)
            preview.typeface = Fonts.load(this, Prefs.font(this))
            preview.keyHeightDp = when (Prefs.int(this, "key_height", 1)) { 0 -> 50f; 2 -> 64f; else -> 56f }
            preview.cornerDp = when (Prefs.int(this, "key_shape", 1)) { 0 -> 4f; 2 -> 26f; else -> 12f }
            preview.shiftState = previewShift
            preview.topLabel = when {
                previewActivePoint >= 0 -> "✦ پواینټ چالان دی — بندولو لپاره ✦ ووهه"
                previewFancy > 0 -> "font: ${TextStyles.styles[previewFancy].name} — لیکنه په همدې ډیزاین کېږي"
                else -> "زیارمل کیبورډ"
            }
            preview.langLabel = Layouts.langShort[previewLang]
            preview.fontChipsEnabled = Prefs.bool(this, "font_chips", true)
            preview.fontStyle = previewFancy
            preview.suggestionsEnabled = Prefs.bool(this, "suggestions", true)
            preview.translateEnabled = Prefs.bool(this, "translate_on", true)
            preview.translateDir = previewTranslateDir
            val numbers = Prefs.bool(this, "number_row_v4", false)
            preview.rows = when (previewMode) {
                1 -> Layouts.symbols(previewSymbolPage)
                2 -> Layouts.emoji(previewEmojiPage)
                3 -> Layouts.clipboard(Prefs.clips(this))
                4 -> Layouts.panel(previewPanelTab, previewPointPage, previewActivePoint, previewFancy, previewStylePage)
                else -> when (previewLang) {
                    0 -> Layouts.pashto(previewShift > 0, numbers)
                    1 -> Layouts.dari(previewShift > 0, numbers)
                    else -> Layouts.english(previewShift > 0, numbers)
                }
            }
        }
        preview.listener = object : KeyboardView.Listener {
            override fun onKey(key: Key, text: String) {
                when (key.type) {
                    KeyType.CHAR, KeyType.CLIP, KeyType.PHRASE -> {
                        if (key.type == KeyType.CHAR) {
                            val styled = TextStyles.transform(previewFancy, text, previewStyleCounter)
                            test.append(styled)
                            previewLastLen = styled.length
                            previewStyleCounter += text.count { it.isLetterOrDigit() }
                        } else test.append(text)
                        if (previewShift == 1) { previewShift = 0; refreshPreview() }
                        if (key.type != KeyType.CHAR) { previewMode = 0; refreshPreview() }
                    }
                    KeyType.SPACE -> { previewStyleCounter = 0; test.append(" ") }
                    KeyType.ENTER -> test.append(
                        if (previewActivePoint >= 0)
                            "\n" + Layouts.pointDesigns[previewActivePoint].side else "\n"
                    )
                    KeyType.BACKSPACE -> {
                        val t = test.text.toString()
                        if (t.isNotEmpty()) {
                            val len = TextStyles.lastClusterLength(t).coerceAtLeast(1)
                            test.setText(t.dropLast(len.coerceAtMost(t.length)))
                            if (previewStyleCounter > 0) previewStyleCounter--
                        }
                        test.setSelection(test.text.length)
                    }
                    KeyType.SHIFT -> { previewShift = if (previewShift == 0) 1 else 0; refreshPreview() }
                    KeyType.LANG -> { previewLang = (previewLang + 1) % 3; previewMode = 0; refreshPreview() }
                    KeyType.SYMBOLS -> { previewMode = 1; previewSymbolPage = 0; refreshPreview() }
                    KeyType.SYMBOLS_NEXT -> {
                        previewMode = 1
                        previewSymbolPage = (previewSymbolPage + 1) % 2
                        refreshPreview()
                    }
                    KeyType.LETTERS -> { previewMode = 0; refreshPreview() }
                    KeyType.EMOJI -> { previewMode = 2; refreshPreview() }
                    KeyType.EMOJI_NEXT -> {
                        previewMode = 2
                        previewEmojiPage = (previewEmojiPage + 1) % Layouts.emojiPageCount
                        refreshPreview()
                    }
                    KeyType.FONT -> {
                        previewPanelTab = 3
                        previewMode = 4
                        refreshPreview()
                    }
                    KeyType.WORDS -> {
                        Prefs.setBool(
                            this@MainActivity, "suggestions",
                            !Prefs.bool(this@MainActivity, "suggestions", true)
                        )
                        refreshPreview()
                    }
                    KeyType.CLEAR_CLIP -> { Prefs.clearClips(this@MainActivity); refreshPreview() }
                    KeyType.POINTS -> { previewMode = 4; refreshPreview() }
                    KeyType.PANEL_TAB -> { previewPanelTab = text.toIntOrNull() ?: 0; refreshPreview() }
                    KeyType.POINT_PAGE -> {
                        previewPointPage = (previewPointPage + (text.toIntOrNull() ?: 0))
                            .coerceIn(0, Layouts.pointPageCount - 1)
                        refreshPreview()
                    }
                    KeyType.POINT_DESIGN -> {
                        val idx = text.toIntOrNull() ?: -1
                        if (idx in Layouts.pointDesigns.indices) {
                            if (previewActivePoint >= 0) {
                                test.append(Layouts.pointDesigns[previewActivePoint].close + "\n")
                            }
                            previewActivePoint = idx
                            test.append(Layouts.pointDesigns[idx].open)
                            previewMode = 0
                            refreshPreview()
                        }
                    }
                    KeyType.POINT_CLOSE -> {
                        if (previewActivePoint >= 0) {
                            test.append(Layouts.pointDesigns[previewActivePoint].close)
                            previewActivePoint = -1
                        }
                        previewMode = 0
                        refreshPreview()
                    }
                    KeyType.STYLE -> {
                        previewFancy = (text.toIntOrNull() ?: 0).coerceIn(0, TextStyles.count - 1)
                        Prefs.setInt(this@MainActivity, "text_style", previewFancy)
                        previewStyleCounter = 0
                        previewMode = 0
                        refreshPreview()
                    }
                    KeyType.STYLE_PAGE -> {
                        val pages = (TextStyles.count + 5) / 6
                        previewStylePage = (previewStylePage + (text.toIntOrNull() ?: 0))
                            .coerceIn(0, pages - 1)
                        refreshPreview()
                    }
                    KeyType.LANG_SET -> {
                        previewLang = (text.toIntOrNull() ?: 0).coerceIn(0, 2)
                        Prefs.setLang(this@MainActivity, previewLang)
                        previewMode = 0
                        refreshPreview()
                    }
                    KeyType.NONE -> {}
                }
                val cur = TextStyles.strip(test.text.toString().takeLastWhile {
                    TextStyles.isStyledChar(it)
                })
                preview.suggestions =
                    if (Prefs.bool(this@MainActivity, "suggestions", true) && previewMode == 0)
                        Dict.suggest(previewLang, cur, Prefs.learned(this@MainActivity))
                    else emptyList()
                if (key.type == KeyType.CHAR || key.type == KeyType.SPACE ||
                    key.type == KeyType.BACKSPACE) previewJustInserted = ""
                if (key.type == KeyType.LANG || key.type == KeyType.LANG_SET) {
                    previewTranslateDir = if (previewLang == 2) 0 else 1
                    previewJustInserted = ""
                }
                updatePreviewTranslate()
            }
            override fun onTranslateTap() {
                val t = test.text.toString()
                val line = t.substringAfterLast('\n')
                val source = line.trim()
                if (source.isEmpty() || source == previewJustInserted) return
                val r = Translator.translate(source, previewTranslateDir)
                if (r.text.isEmpty()) return
                val lead = line.length - line.trimStart().length
                val prefix = t.dropLast(line.length) + line.take(lead)
                test.setText(prefix + r.text)
                test.setSelection(test.text.length)
                previewJustInserted = r.text
                updatePreviewTranslate()
            }
            override fun onTranslateSwap() {
                previewTranslateDir = 1 - previewTranslateDir
                Prefs.setInt(this@MainActivity, "translate_dir", previewTranslateDir)
                previewJustInserted = ""
                previewLang = if (previewTranslateDir == 0) 2 else 0
                Prefs.setLang(this@MainActivity, previewLang)
                previewShift = 0; previewMode = 0
                refreshPreview(); updatePreviewTranslate()
            }
            override fun onReplaceLast(oldLength: Int, text: String) {
                val t = test.text.toString()
                val del = if (previewLastLen > 0) previewLastLen else oldLength
                val styled = TextStyles.transform(
                    previewFancy, text, (previewStyleCounter - 1).coerceAtLeast(0)
                )
                test.setText(t.dropLast(del.coerceAtMost(t.length)) + styled)
                previewLastLen = styled.length
                test.setSelection(test.text.length)
            }
            override fun onTool(tool: String) {
                when (tool) {
                    "clipboard" -> { previewMode = if (previewMode == 3) 0 else 3; refreshPreview() }
                    "theme" -> Toast.makeText(this@MainActivity, "بخملي ډیزاین ثابت دی — بدلون په لاندي ګالري کي دی", Toast.LENGTH_SHORT).show()
                    "font" -> {
                        previewPanelTab = 3
                        previewMode = if (previewMode == 4) 0 else 4
                        refreshPreview()
                    }
                    "points" -> {
                        if (previewActivePoint >= 0 && previewMode != 4) {
                            test.append(Layouts.pointDesigns[previewActivePoint].close)
                            previewActivePoint = -1
                            refreshPreview()
                        } else {
                            previewMode = if (previewMode == 4) 0 else 4
                            refreshPreview()
                        }
                    }
                    "emoji" -> { previewMode = if (previewMode == 2) 0 else 2; refreshPreview() }
                    "islamic" -> {
                        previewPanelTab = 4
                        previewMode = if (previewMode == 4) 0 else 4
                        refreshPreview()
                    }
                    "translate" -> {
                        Prefs.setBool(this@MainActivity, "translate_on",
                            !Prefs.bool(this@MainActivity, "translate_on", true))
                        refreshPreview(); updatePreviewTranslate()
                    }
                    "lang" -> {
                        previewLang = (previewLang + 1) % 3
                        Prefs.setLang(this@MainActivity, previewLang)
                        previewTranslateDir = if (previewLang == 2) 0 else 1
                        previewJustInserted = ""
                        previewMode = 0
                        refreshPreview(); updatePreviewTranslate()
                    }
                    "settings" -> Toast.makeText(this@MainActivity, "همدلته یې، لاندي سیټینګونه دي", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFontChip(style: Int) {
                previewFancy = style.coerceIn(0, TextStyles.count - 1)
                Prefs.setInt(this@MainActivity, "text_style", previewFancy)
                previewStyleCounter = 0
                refreshPreview()
            }
            override fun onSuggestion(word: String) {
                val t = test.text.toString()
                val cur = t.takeLastWhile { TextStyles.isStyledChar(it) }
                test.setText(
                    t.dropLast(cur.length) +
                        TextStyles.transform(previewFancy, word, 0) + " "
                )
                previewStyleCounter = 0
                test.setSelection(test.text.length)
                preview.suggestions = emptyList()
            }
        }
        refreshPreview()
        updatePreviewTranslate()
        root.addView(preview)

        // ---------- Settings toggles ----------
        val setCard = card("#134E4A", "#042F2E")
        setCard.addView(title("سیټینګونه", 21f, c("#99F6E4")))
        root.addView(setCard)
        fun toggleRow(label: String, key: String, def: Boolean) {
            val btn = bigButton("", "#0F766E", "#0B3B38") {}
            fun labelText() {
                val on = Prefs.bool(this, key, def)
                btn.text = label + if (on) " : چالان ✓" else " : بند ✗"
            }
            labelText()
            btn.setOnClickListener {
                Prefs.setBool(this, key, !Prefs.bool(this, key, def))
                labelText()
                refreshPreview()
            }
            setCard.addView(btn)
        }
        toggleRow("🔊 د تڼۍ ږغ", "sound", true)
        toggleRow("📳 لړزه (وایبریشن)", "vibrate", true)
        toggleRow("💡 د کلمو وړاندیزونه", "suggestions", true)
        toggleRow("📋 کلپ بورډ تاریخچه", "clipboard", true)
        toggleRow("🔢 د شمېرو کرښه", "number_row_v4", false)
        toggleRow("🏷 د فونټ چپسونو کرښه", "font_chips", true)
        toggleRow("🌐 آفلاین ژباړه 🇦🇫 ⇄ 🇺🇸", "translate_on", true)
        fun choiceRow(label: String, key: String, options: List<String>) {
            val btn = bigButton("", "#0369A1", "#0A3A5C") {}
            fun labelText() {
                btn.text = label + " : " + options[Prefs.int(this, key, 1).coerceIn(0, options.size - 1)]
            }
            labelText()
            btn.setOnClickListener {
                Prefs.setInt(this, key, (Prefs.int(this, key, 1) + 1) % options.size)
                labelText()
                refreshPreview()
            }
            setCard.addView(btn)
        }
        choiceRow("↕ د تڼیو لوړوالی", "key_height", listOf("کوچنی", "منځنی", "لوی"))
        choiceRow("⬜ د تڼیو بڼه", "key_shape", listOf("څلورکونجه", "ګردي", "اوږدې ګردي"))


        // ---------- Own photo background (v6) ----------
        val photoCard = card("#123B2F", "#071F18")
        photoCard.addView(title("🖼 خپل عکس شالید", 21f, c("#A7F3D0")))
        photoCard.addView(body("خپل عکس د کیبورډ د تورو شاته راوله.\nعکس یوازي ستا په موبایل کي پاته کېږي، انټرنیټ ته نه ځي."))
        val photoThumb = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            layoutParams = LinearLayout.LayoutParams(dp(150), dp(150)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                setMargins(0, dp(10), 0, dp(4))
            }
        }
        photoCard.addView(photoThumb)
        val photoState = body("")
        photoCard.addView(photoState)
        val dimLabel = body("")
        val blurLabel = body("")
        lateinit var fitBtn: Button
        fun refreshPhotoCard() {
            val bmp = BgPhoto.load(this, 0)
            if (bmp != null) {
                photoThumb.setImageBitmap(bmp)
                photoThumb.visibility = View.VISIBLE
                photoState.text = if (BgPhoto.usingProfile(this)) "✓ ستا پروفایل عکس چالان دی — د تورو شاته دی" else "✓ عکس چالان دی — په پورته کیبورډ کي یې وګوره"
            } else {
                photoThumb.setImageBitmap(null)
                photoThumb.visibility = View.GONE
                photoState.text = "اوس عکس بند دی — پروفایل عکس واچوه یا له ګالري څخه بل وټاکه"
            }
            dimLabel.text = "🌑 تیاره کول: ${Prefs.int(this, "bg_dim", 45)}٪ — ډيره تیاره، توري ښه ښکاري"
            blurLabel.text = "💧 نرمول (بلر): ${Prefs.int(this, "bg_blur", 0)}"
            val fits = listOf("ډک کړه (پرې کوي)", "ټول عکس وښیه", "وغځوه")
            fitBtn.text = "🖼 د عکس بڼه : " + fits[Prefs.int(this, "bg_fit", 0).coerceIn(0, 2)]
        }
        photoCard.addView(bigButton("👤 زما پروفایل عکس واچوه", "#0369A1", "#0A3A5C") {
            BgPhoto.useProfile(this)
            Toast.makeText(this, "پروفایل عکس دي شالید سو 👤", Toast.LENGTH_SHORT).show()
            refreshPhotoCard(); refreshPreview()
        })
        photoCard.addView(bigButton("🖼 له ګالري څخه عکس وټاکه", "#059669", "#065F46") {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "image/*"
                addCategory(Intent.CATEGORY_OPENABLE)
            }
            try {
                @Suppress("DEPRECATION")
                startActivityForResult(Intent.createChooser(intent, "عکس وټاکه"), 61)
            } catch (e: Exception) {
                Toast.makeText(this, "ګالري خلاصه نه سوه", Toast.LENGTH_LONG).show()
            }
        })
        photoCard.addView(dimLabel)
        photoCard.addView(SeekBar(this).apply {
            max = 80
            progress = Prefs.int(this@MainActivity, "bg_dim", 45).coerceIn(0, 80)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, v: Int, fromUser: Boolean) {
                    Prefs.setInt(this@MainActivity, "bg_dim", v)
                    refreshPhotoCard(); refreshPreview()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        })
        photoCard.addView(blurLabel)
        photoCard.addView(SeekBar(this).apply {
            max = 10
            progress = Prefs.int(this@MainActivity, "bg_blur", 0).coerceIn(0, 10)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, v: Int, fromUser: Boolean) {
                    Prefs.setInt(this@MainActivity, "bg_blur", v)
                    refreshPhotoCard(); refreshPreview()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        })
        fitBtn = bigButton("", "#0369A1", "#0A3A5C") {
            Prefs.setInt(this, "bg_fit", (Prefs.int(this, "bg_fit", 0) + 1) % 3)
            refreshPhotoCard(); refreshPreview()
        }
        photoCard.addView(fitBtn)
        photoCard.addView(bigButton("🗑 عکس لرې کړه", "#991B1B", "#5F1414") {
            BgPhoto.remove(this)
            Toast.makeText(this, "عکس لرې سو", Toast.LENGTH_SHORT).show()
            refreshPhotoCard(); refreshPreview()
        })
        onPhotoPicked = { refreshPhotoCard(); refreshPreview() }
        refreshPhotoCard()
        root.addView(photoCard)

        // ---------- Themes gallery (v7 categories) ----------
        val themeCard = card("#3B1D6E", "#1D0B3D")
        themeCard.addView(title("ډیزاینونه (${Themes.all.size})", 21f, c("#DDD6FE")))
        themeCard.addView(body("نوی ډیزاین «تور وړین زرین» لومړی دی — تور وړین شالید، کریمي نرمې تڼۍ او زرین رنګ.\nکوم بل ډیزاین چي دي خوښ سي، پرې ووهه. که عکس شالید چالان وي، ډیزاین د تڼیو رنګونه بدلوي."))
        root.addView(themeCard)
        val themeGrid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        var themeCat = "ټول"
        fun renderThemes() {
            themeGrid.removeAllViews()
            // newest design first so Mohammad finds it at once (v9 furry)
            val shown = Themes.all.withIndex().filter {
                themeCat == "ټول" || it.value.category == themeCat
            }.sortedByDescending { it.index }
            var rowLayout: LinearLayout? = null
            shown.forEachIndexed { pos, (index, t) ->
                if (pos % 2 == 0) {
                    rowLayout = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { setMargins(dp(16), dp(4), dp(16), dp(4)) }
                    }
                    themeGrid.addView(rowLayout)
                }
                val cell = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = gradient("#232F63", "#141E46", 18)
                    elevation = dp(8).toFloat()
                    setPadding(dp(10), dp(10), dp(10), dp(10))
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        .apply { setMargins(dp(4), dp(4), dp(4), dp(4)) }
                    isClickable = true
                    setOnClickListener {
                        Prefs.setTheme(this@MainActivity, index)
                        Toast.makeText(this@MainActivity, "ډیزاین وټاکل سو: ${t.name}", Toast.LENGTH_SHORT).show()
                        refreshPreview()
                        renderThemes()
                    }
                }
                cell.addView(ThemePreview(t))
                cell.addView(title((if (index == Prefs.theme(this)) "✓ " else "") + t.name, 15f))
                cell.addView(body(t.category, c("#C4B5FD")))
                rowLayout?.addView(cell)
            }
            // odd count: keep last row balanced with a spacer
            if (shown.size % 2 == 1) {
                rowLayout?.addView(View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
                })
            }
        }
        val catRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        Themes.categories.forEach { cat ->
            val count = if (cat == "ټول") Themes.all.size
                        else Themes.all.count { it.category == cat }
            val btn = Button(this).apply {
                text = "$cat ($count)"
                textSize = 15f
                setTextColor(Color.WHITE)
                typeface = Typeface.DEFAULT_BOLD
                background = gradient("#512A8F", "#2E1760", 20)
                setPadding(dp(18), dp(10), dp(18), dp(10))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(dp(4), dp(6), dp(4), dp(6)) }
                setOnClickListener {
                    themeCat = cat
                    Toast.makeText(this@MainActivity, cat, Toast.LENGTH_SHORT).show()
                    renderThemes()
                }
            }
            catRow.addView(btn)
        }
        themeCard.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(catRow)
        })
        root.addView(themeGrid)
        renderThemes()

        // ---------- Text styles (apply to typed text) ----------
        val styleCard = card("#0C4A6E", "#082F49")
        styleCard.addView(title("د لیکني سټایلونه (${TextStyles.count})", 21f, c("#BAE6FD")))
        styleCard.addView(body("کوم سټایل چي وټاکې، لیکنه به په هماغه ډیزاین سي.\nپه کیبورډ کي د فونټ چپسونه او font تڼۍ همدا کار کوي."))
        root.addView(styleCard)
        val styleColours = listOf(
            "#0369A1" to "#0A3A5C", "#512A8F" to "#2E1760", "#0F766E" to "#0B3B38",
            "#7E1B42" to "#47102A", "#9A3412" to "#5F2109", "#175C46" to "#0C2E23"
        )
        TextStyles.styles.forEachIndexed { index, st ->
            val (top, bottom) = styleColours[index % styleColours.size]
            val btn = bigButton("", top, bottom) {}
            fun labelText() {
                val mark = if (index == Prefs.int(this, "text_style", 0)) "● " else ""
                btn.text = mark + st.name + "   " + st.sample
            }
            labelText()
            btn.textSize = 15f
            btn.setOnClickListener {
                Prefs.setInt(this, "text_style", index)
                previewFancy = index
                previewStyleCounter = 0
                Toast.makeText(this, "سټایل وټاکل سو: ${st.name}", Toast.LENGTH_SHORT).show()
                refreshPreview()
            }
            styleCard.addView(btn)
        }

        // ---------- Fonts ----------
        val fontCard = card("#5B1230", "#2E0818")
        fontCard.addView(title("فونټونه (${Fonts.all.size})", 21f, c("#FFC2D4")))
        fontCard.addView(body("لومړی فونټ عادي دی — توري عادي ښکاري.\nکوم بل فونټ چي دي خوښ سي، پرې ووهه؛ تڼۍ به په هماغه فونټ سي."))
        root.addView(fontCard)

        val cardColours = listOf(
            "#7E1B42" to "#47102A", "#512A8F" to "#2E1760", "#0369A1" to "#0A3A5C",
            "#0F766E" to "#0B3B38", "#9A3412" to "#5F2109", "#701A75" to "#3B053F",
            "#175C46" to "#0C2E23", "#991B1B" to "#5F1414"
        )
        Fonts.all.forEachIndexed { index, f ->
            val (top, bottom) = cardColours[index % cardColours.size]
            val cell = card(top, bottom)
            val sample = TextView(this).apply {
                text = "پښتو دری ABC 123"
                textSize = 24f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                typeface = Fonts.load(this@MainActivity, index)
            }
            cell.addView(sample)
            cell.addView(body((if (index == Prefs.font(this)) "✓ " else "") + f.name, c("#FFD166")))
            cell.isClickable = true
            cell.setOnClickListener {
                Prefs.setFont(this, index)
                Toast.makeText(this, "فونټ وټاکل سو: ${f.name}", Toast.LENGTH_SHORT).show()
                refreshPreview()
            }
            root.addView(cell)
        }

        // ---------- Maker ----------
        val maker = card("#3A2E12", "#171204")
        val mLogo = ImageView(this).apply {
            setImageResource(R.drawable.logo)
            layoutParams = LinearLayout.LayoutParams(dp(90), dp(90)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
            }
        }
        maker.addView(mLogo)
        maker.addView(title("جوړوونکی", 21f, c("#FFD166")))
        maker.addView(title("Mohammad Ziarmal", 24f))
        maker.addView(body("محمد زیارمل\nهلمند پوهنتون"))
        maker.addView(body("📞 0700979657", c("#FFE9A8")))
        maker.addView(body("✉ ziarmalsahabmohammadullah@gmail.com", c("#FFE9A8")))
        maker.addView(body("دا کیبورډ انټرنیټ نه کاروي.\nستا لیکنه ستا په موبایل کي پاته کېږي.", c("#A7F3D0")))
        maker.addView(body("نسخه 7.0.0", c("#9FB3C8")))
        root.addView(maker)

        val footer = body("✦ زیارمل کیبورډ ✦", c("#FFD166")).apply {
            setPadding(0, dp(14), 0, dp(24))
        }
        root.addView(footer)
    }
}
