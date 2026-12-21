package com.haseebullah.keyboard

/**
 * Decorative text styles applied to the TYPED TEXT itself (v4).
 *
 * Choosing a font only changed the key labels, the
 * typed text stayed plain. Now choosing a style transforms every letter
 * as it is typed — underlines, strikethrough, harakat, tatweel,
 * presentation forms, enclosing shapes, fancy Latin, etc. — exactly like
 * the decorated decorated examples in his screenshot. Style 0 = plain.
 *
 * transform() works on a single key press or a whole suggestion word.
 * [seed] lets harakat styles cycle their marks letter by letter while
 * typing live (the IME keeps a counter, reset on space).
 */
object TextStyles {

    data class Style(val name: String, val sample: String)

    // Combining marks used by the mark styles, by style index.
    private val marks = mapOf(
        1 to "̲",              // combining low line (underline)
        2 to "̳",              // combining double low line
        3 to "̶",              // combining long stroke overlay (strikethrough)
        4 to "̅",              // combining overline
        5 to "̿",              // combining double overline
        6 to "̣",              // combining dot below
        7 to "̇",              // combining dot above
        8 to "⃝",              // combining enclosing circle
        9 to "⃞",              // combining enclosing square
        10 to "⃟",             // combining enclosing diamond
        11 to "̤",             // combining diaeresis below
        12 to "̥",             // combining ring below
        13 to "̴",             // combining tilde overlay
        14 to "̷",             // combining short solidus overlay
        15 to "̸",             // combining long solidus overlay
        16 to "⃒",             // combining long vertical line overlay
        17 to "⃰",             // combining asterisk above
        18 to "ٰ",             // superscript alef
        19 to "ٓ",             // maddah above
        20 to "ٔ",             // hamza above
        21 to "ٕ",             // hamza below
        22 to "۟",             // small high rounded zero
        23 to "۠",             // small high upright rectangular zero
        24 to "ۥ",             // small waw
        25 to "ۦ"              // small yeh
    )

    private const val TATWEEL = 26
    private const val DOUBLE_TATWEEL = 27
    private const val SPACED = 28
    private const val HARAKAT = 29
    private const val SHADDA_FATHA = 30
    private const val TANWEEN = 31
    private const val PRESENTATION = 32
    private const val PRESENTATION_UNDERLINE = 33
    private const val UNDER_OVER = 34
    private const val STRIKE_UNDER = 35
    private const val HARAKAT_UNDERLINE = 36
    private const val TATWEEL_UNDERLINE = 37
    private const val SMALL_CIRCLE_UNDER = 38
    private const val LATIN_BASE = 39   // 39..57 = fancy Latin styles (Fancy 1..19)

    private val harakatCycle = listOf('ُ', 'َ', 'ِ', 'ّ', 'ْ')
    private val tanweenCycle = listOf('ٌ', 'ً', 'ٍ')

    val styles: List<Style> = listOf(
        Style("عادي", "حسیب الله همدرد"),
        Style("لاندي کرښه", previewOf(1)),
        Style("دوه کرښي", previewOf(2)),
        Style("منځ کرښه", previewOf(3)),
        Style("پورته کرښه", previewOf(4)),
        Style("دوه پورته کرښي", previewOf(5)),
        Style("ټکی لاندي", previewOf(6)),
        Style("ټکی پورته", previewOf(7)),
        Style("کړۍ", previewOf(8)),
        Style("څلورکونج", previewOf(9)),
        Style("الماس", previewOf(10)),
        Style("دوه ټکي لاندي", previewOf(11)),
        Style("کړۍ لاندي", previewOf(12)),
        Style("څپه", previewOf(13)),
        Style("کاږه کرښه", previewOf(14)),
        Style("اوږده کاږه", previewOf(15)),
        Style("عمودي کرښه", previewOf(16)),
        Style("ستوری پورته", previewOf(17)),
        Style("واړه الف", previewOf(18)),
        Style("مده", previewOf(19)),
        Style("همزه پورته", previewOf(20)),
        Style("همزه لاندي", previewOf(21)),
        Style("ګرده نښه", previewOf(22)),
        Style("مستطیل نښه", previewOf(23)),
        Style("واړه واو", previewOf(24)),
        Style("واړه یا", previewOf(25)),
        Style("اوږده لیکنه ـ", previewOf(TATWEEL)),
        Style("ډېره اوږده ــ", previewOf(DOUBLE_TATWEEL)),
        Style("جلا توري", previewOf(SPACED)),
        Style("حرکتونه", previewOf(HARAKAT)),
        Style("شده او زبر", previewOf(SHADDA_FATHA)),
        Style("تنوین", previewOf(TANWEEN)),
        Style("زاړه توري", previewOf(PRESENTATION)),
        Style("زاړه + کرښه", previewOf(PRESENTATION_UNDERLINE)),
        Style("پورته او لاندي", previewOf(UNDER_OVER)),
        Style("منځ او لاندي", previewOf(STRIKE_UNDER)),
        Style("حرکت + کرښه", previewOf(HARAKAT_UNDERLINE)),
        Style("اوږده + کرښه", previewOf(TATWEEL_UNDERLINE)),
        Style("کرښه او کړۍ", previewOf(SMALL_CIRCLE_UNDER)),
        // Fancy Latin (transformed by Fancy, indices 1..7 there)
        Style("English ډبل", previewOf(39)),
        Style("English کوږ", previewOf(40)),
        Style("English ډبل کوږ", previewOf(41)),
        Style("English ټایپ", previewOf(42)),
        Style("English ګرد", previewOf(43)),
        Style("English پراخ", previewOf(44)),
        Style("English ښکلی", previewOf(45)),
        Style("English کلاسیک ډبل", previewOf(46)),
        Style("English کلاسیک کوږ", previewOf(47)),
        Style("Romantic", previewOf(48)),
        Style("English Double", previewOf(49)),
        Style("English Gothic", previewOf(50)),
        Style("ART", previewOf(51)),
        Style("English Sans", previewOf(52)),
        Style("English قوسونه", previewOf(53)),
        Style("English Bubble", previewOf(54)),
        Style("English Square", previewOf(55)),
        Style("English Square ډک", previewOf(56)),
        Style("English واړه توري", previewOf(57)),
        Style("زرین ستوری", previewOf(58)),
        Style("ګل ډیزاین", previewOf(59)),
        Style("تاج ډیزاین", previewOf(60)),
        Style("زړه کرښه", previewOf(61)),
        Style("الماس ډبل", previewOf(62)),
        Style("څپه زرین", previewOf(63)),
        Style("حرکت زرین", previewOf(64)),
        Style("اوږده ستوری", previewOf(65))
    )

    /** v7 font category chips row above the keyboard: tap a chip and the
     *  typed text instantly takes that style (scrollable row). */
    data class Chip(val label: String, val style: Int)
    val chips: List<Chip> = listOf(
        Chip("عادي", 0),
        Chip("ښکلی", 32),
        Chip("Romantic", 45),
        Chip("ART", 51),
        Chip("Typewriter", 42),
        Chip("کلاسیک", 46),
        Chip("ډبل", 39),
        Chip("کوږ", 40),
        Chip("ګرد", 43),
        Chip("پراخ", 44),
        Chip("کرښه", 1),
        Chip("حرکتونه", 29),
        Chip("اوږده", 26),
        Chip("Double", 49),
        Chip("Gothic", 50),
        Chip("Bubble", 54),
        Chip("Square", 56),
        Chip("واړه", 57),
        Chip("Sans", 52),
        Chip("Serif", 47),
        Chip("زرین", 58),
        Chip("ګل", 59),
        Chip("تاج", 60),
        Chip("زړه", 61)
    )

    val count get() = styles.size

    private fun previewOf(style: Int): String = transform(style, "حسیب الله همدرد", 0)

    /** Is this char a letter/digit that styles should decorate? */
    private fun decoratable(c: Char): Boolean =
        c.isLetterOrDigit() && c != 'ـ'

    /**
     * Transform typed text into the chosen style. Spaces and punctuation
     * pass through untouched; emoji/symbols are never decorated.
     */
    fun transform(style: Int, text: String, seed: Int = 0): String {
        if (style <= 0 || text.isEmpty()) return text
        if (style in 58..65) {
            val sb2 = StringBuilder()
            var li = seed
            val chs = text.toCharArray()
            for (i in chs.indices) {
                val c = chs[i]
                if (!decoratable(c)) { sb2.append(c); continue }
                val hasNext = chs.drop(i + 1).takeWhile { it != ' ' }.any { decoratable(it) }
                when (style) {
                    58 -> sb2.append(c).append("\u0670\u0332")
                    59 -> sb2.append(presentationForm(c)).append("\u06DF")
                    60 -> sb2.append(c).append("\u0653\u0305")
                    61 -> sb2.append(c).append("\u0332\u0307")
                    62 -> sb2.append(c).append("\u20DF\u0332")
                    63 -> sb2.append(c).append("\u0334\u0332")
                    64 -> sb2.append(c).append(harakatCycle[li % harakatCycle.size]).append("\u0670")
                    else -> { sb2.append(c).append("\u0670"); if (hasNext) sb2.append('ـ') }
                }
                li++
            }
            return sb2.toString()
        }
        if (style >= LATIN_BASE) {
            // Fancy Latin styles: map each Latin letter/digit. Arabic/Pashto
            // letters MUST also change visibly (bug 2026-12-20: tapping
            // Romantic/ART/Typewriter chips looked like nothing applied
            // because Pashto text passed through unchanged). Each Latin
            // style therefore has a matching Arabic decoration.
            val latin = style - LATIN_BASE + 1
            val sb = StringBuilder()
            var idx = seed
            for (c in text) {
                when {
                    c in 'A'..'Z' || c in 'a'..'z' || c in '0'..'9' ->
                        sb.append(Fancy.transform(latin, c.toString()))
                    decoratable(c) -> { sb.append(arabicDecor(latin, c, idx)); idx++ }
                    else -> sb.append(c)
                }
            }
            return sb.toString()
        }
        val sb = StringBuilder()
        var letterIndex = seed
        val chars = text.toCharArray()
        for (i in chars.indices) {
            val c = chars[i]
            if (!decoratable(c)) {
                sb.append(c)
                continue
            }
            val hasNextLetter = chars.drop(i + 1).any { decoratable(it) } &&
                chars.drop(i + 1).takeWhile { it != ' ' }.any { decoratable(it) }
            when (style) {
                TATWEEL -> {
                    sb.append(c)
                    if (hasNextLetter) sb.append('ـ')
                }
                DOUBLE_TATWEEL -> {
                    sb.append(c)
                    if (hasNextLetter) sb.append("ــ")
                }
                SPACED -> {
                    sb.append(c)
                    if (hasNextLetter) sb.append(' ')   // thin space
                }
                HARAKAT -> {
                    sb.append(c)
                    sb.append(harakatCycle[letterIndex % harakatCycle.size])
                }
                SHADDA_FATHA -> sb.append(c).append("َّ")
                TANWEEN -> {
                    sb.append(c)
                    sb.append(tanweenCycle[letterIndex % tanweenCycle.size])
                }
                PRESENTATION -> sb.append(presentationForm(c))
                PRESENTATION_UNDERLINE -> sb.append(presentationForm(c)).append("̲")
                UNDER_OVER -> sb.append(c).append("̲̅")
                STRIKE_UNDER -> sb.append(c).append("̶̲")
                HARAKAT_UNDERLINE -> {
                    sb.append(c)
                    sb.append(harakatCycle[letterIndex % harakatCycle.size])
                    sb.append("̲")
                }
                TATWEEL_UNDERLINE -> {
                    sb.append(c).append("̲")
                    if (hasNextLetter) sb.append('ـ')
                }
                SMALL_CIRCLE_UNDER -> sb.append(c).append("̲̥")
                else -> {
                    val mark = marks[style]
                    sb.append(c)
                    if (mark != null) sb.append(mark)
                }
            }
            letterIndex++
        }
        return sb.toString()
    }


    /** Arabic/Pashto decoration matching each fancy-Latin style (1..19),
     *  so every font chip visibly changes Pashto typed text too. */
    private fun arabicDecor(latin: Int, c: Char, idx: Int): String = when (latin) {
        1 -> c.toString() + "̲"                       // ډبل: underline
        2 -> c.toString() + "̶"                       // کوږ: strikethrough
        3 -> c.toString() + "̶̲"                      // ډبل کوږ
        4 -> presentationForm(c).toString() + "̲"     // Typewriter
        5 -> c.toString() + "⃝"                       // ګرد: enclosing circle
        6 -> c.toString() + "ـ"                       // پراخ: tatweel
        7 -> presentationForm(c).toString() + "ٰ"  // ښکلی/Romantic-ish
        8 -> c.toString() + "̳"                       // کلاسیک ډبل: double underline
        9 -> c.toString() + "̅"                       // کلاسیک کوږ: overline
        10 -> c.toString() + "ٓ"                      // Romantic: maddah
        11 -> c.toString() + "̿"                      // Double: double overline
        12 -> c.toString() + "⃟"                      // Gothic: diamond
        13 -> presentationForm(c).toString() + "̅"    // ART
        14 -> c.toString() + "̇"                       // Sans: dot above
        15 -> c.toString() + "⃞"                      // قوسونه: square
        16 -> c.toString() + "⃝̲"                     // Bubble: circle + underline
        17 -> c.toString() + "⃞̲"                     // Square
        18 -> c.toString() + "⃞̅"                     // Square ډک
        19 -> c.toString() + harakatCycle[idx % harakatCycle.size] // واړه: harakat
        else -> c.toString()
    }

    /** Arabic presentation-form (isolated) letter, or the letter itself. */
    private fun presentationForm(c: Char): Char = when (c) {
        'ء' -> 'ﺀ'; 'آ' -> 'ﺁ'; 'أ' -> 'ﺃ'; 'ؤ' -> 'ﺅ'; 'إ' -> 'ﺇ'
        'ئ' -> 'ﺉ'; 'ا' -> 'ﺍ'; 'ب' -> 'ﺏ'; 'ة' -> 'ﺓ'; 'ت' -> 'ﺕ'
        'ث' -> 'ﺙ'; 'ج' -> 'ﺝ'; 'ح' -> 'ﺡ'; 'خ' -> 'ﺥ'; 'د' -> 'ﺩ'
        'ذ' -> 'ﺫ'; 'ر' -> 'ﺭ'; 'ز' -> 'ﺯ'; 'س' -> 'ﺱ'; 'ش' -> 'ﺵ'
        'ص' -> 'ﺹ'; 'ض' -> 'ﺽ'; 'ط' -> 'ﻁ'; 'ظ' -> 'ﻅ'; 'ع' -> 'ﻉ'
        'غ' -> 'ﻍ'; 'ف' -> 'ﻑ'; 'ق' -> 'ﻕ'; 'ك' -> 'ﻙ'; 'ل' -> 'ﻝ'
        'م' -> 'ﻡ'; 'ن' -> 'ﻥ'; 'ه' -> 'ﻩ'; 'و' -> 'ﻭ'; 'ى' -> 'ﻯ'
        'ي' -> 'ﻱ'; 'پ' -> 'ﭖ'; 'چ' -> 'ﭺ'; 'ژ' -> 'ﮊ'; 'گ' -> 'ﮒ'
        'ټ' -> 'ﭦ'; 'ډ' -> 'ﮂ'; 'ړ' -> 'ﮌ'; 'ڼ' -> 'ﮞ'; 'ۀ' -> 'ﮤ'
        'ې' -> 'ﮮ'; 'ۍ' -> 'ﮰ'; 'ی' -> 'ﯼ'; 'ک' -> 'ﮎ'
        else -> c
    }

    private val presentationReverse: Map<Char, Char> by lazy {
        val letters = "ءآأؤإئابةتثجحخدذرزسشصضطظعغفقكلمنهوىيپچژگټډړڼۀېۍیک"
        letters.associate { presentationForm(it) to it }
    }

    /**
     * Strip decoration back to plain letters (for dictionary suggestions
     * and learned words): drop combining marks, tatweel and thin spaces,
     * map presentation forms back to normal letters.
     */
    /** Every fancy-Latin codepoint -> its plain letter/digit, built from
     *  Fancy itself so suggestions/learning see plain words again. */
    private val fancyReverse: Map<Int, Char> by lazy {
        val m = HashMap<Int, Char>()
        for (style in 1..19) {
            for (c in ('A'..'Z') + ('a'..'z') + ('0'..'9')) {
                val t = Fancy.transform(style, c.toString())
                if (t.codePointCount(0, t.length) == 1) {
                    m.putIfAbsent(t.codePointAt(0), c)
                }
            }
        }
        m
    }

    /** Is this char part of styled typed text (for current-word scans)? */
    fun isStyledChar(c: Char): Boolean =
        c.isLetterOrDigit() || c == '‌' || c == 'ـ' || c == ' ' ||
            c.isHighSurrogate() || c.isLowSurrogate() ||
            Character.getType(c) == Character.NON_SPACING_MARK.toInt() ||
            c.code in 0x2460..0x24E9 || c.code in 0x1D00..0x1D7F ||
            c.code in 0xA730..0xA7FF

    fun strip(text: String): String {
        val sb = StringBuilder()
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val c = text[i]
            val plain = fancyReverse[cp]
            when {
                plain != null -> sb.append(plain)
                c == 'ـ' || c == ' ' -> { /* drop */ }
                Character.getType(c) == Character.NON_SPACING_MARK.toInt() -> { /* drop */ }
                c in 'ً'..'ٟ' -> { /* harakat / Quranic marks: drop */ }
                cp > 0xFFFF -> sb.append(String(Character.toChars(cp)))
                else -> sb.append(presentationReverse[c] ?: c)
            }
            i += Character.charCount(cp)
        }
        return sb.toString()
    }

    /** Length of the last typed cluster (letter + its combining marks),
     *  so one backspace removes the whole decorated letter. */
    fun lastClusterLength(text: String): Int {
        if (text.isEmpty()) return 0
        var i = text.length
        // Skip trailing combining marks, then the base char (surrogate-safe).
        while (i > 0 && Character.getType(text[i - 1]) ==
            Character.NON_SPACING_MARK.toInt()
        ) i--
        if (i == 0) return text.length
        i--
        if (i > 0 && Character.isHighSurrogate(text[i - 1]) &&
            Character.isLowSurrogate(text[i])
        ) i--
        // Tatweel/thin-space glued to the letter goes with it.
        var len = text.length - i
        if (i > 0 && (text[i - 1] == 'ـ' || text[i - 1] == ' ')) len++
        return len
    }
}
