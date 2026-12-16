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
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/** Settings + maker page: premium gradient cards, theme/font pickers. */
class MainActivity : Activity() {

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
            val kh = (height - pad * 2 - gap * (rows - 1)) / rows
            for (r in 0 until rows) for (col in 0 until cols) {
                val x = pad + col * (kw + gap); val y = pad + r * (kh + gap)
                p.color = if (r == 2 && col in 2..5) t.accent
                          else if (col == 0 || col == cols - 1) t.specialBg else t.keyBg
                canvas.drawRoundRect(RectF(x, y, x + kw, y + kh), dp(5).toFloat(), dp(5).toFloat(), p)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
        header.addView(body("پښتو • دری • English\nډیزاینونه او فونټونه ستا په خوښه"))
        header.addView(body("جوړوونکی: Mohammad Ziarmal", c("#FFD166")))
        root.addView(header)

        // ---------- Enable steps ----------
        val steps = card("#0E3B2E", "#06231B")
        steps.addView(title("کیبورډ چالان کړه", 21f, c("#A7F3D0")))
        steps.addView(body("لومړی ګام: لاندي تڼۍ ووهه او «زیارمل کیبورډ» چالان کړه.\nدوهم ګام: بېرته راشه او کیبورډ وټاکه."))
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

        // ---------- Themes ----------
        val themeCard = card("#3B1D6E", "#1D0B3D")
        themeCard.addView(title("ډیزاینونه (${Themes.all.size})", 21f, c("#DDD6FE")))
        themeCard.addView(body("کوم ډیزاین چي دي خوښ سي، پرې ووهه."))
        root.addView(themeCard)

        var rowLayout: LinearLayout? = null
        Themes.all.forEachIndexed { index, t ->
            if (index % 2 == 0) {
                rowLayout = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { setMargins(dp(16), dp(4), dp(16), dp(4)) }
                }
                root.addView(rowLayout)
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
                }
            }
            cell.addView(ThemePreview(t))
            cell.addView(title(t.name, 15f))
            rowLayout?.addView(cell)
        }

        // ---------- Fonts ----------
        val fontCard = card("#5B1230", "#2E0818")
        fontCard.addView(title("فونټونه (${Fonts.all.size})", 21f, c("#FFC2D4")))
        fontCard.addView(body("کوم فونټ چي دي خوښ سي، پرې ووهه.\nد کیبورډ توري به په هماغه فونټ سي."))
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
            cell.addView(body(f.name, c("#FFD166")))
            cell.isClickable = true
            cell.setOnClickListener {
                Prefs.setFont(this, index)
                Toast.makeText(this, "فونټ وټاکل سو: ${f.name}", Toast.LENGTH_SHORT).show()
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
        maker.addView(body("نسخه 1.0.0", c("#9FB3C8")))
        root.addView(maker)

        val footer = body("✦ زیارمل کیبورډ ✦", c("#FFD166")).apply {
            setPadding(0, dp(14), 0, dp(24))
        }
        root.addView(footer)
    }
}
