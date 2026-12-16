package com.ziarmal.keyboard

enum class KeyType {
    CHAR, SHIFT, BACKSPACE, SPACE, ENTER, LANG, SYMBOLS, SYMBOLS_NEXT,
    LETTERS, EMOJI, EMOJI_NEXT, CLIP, CLEAR_CLIP, FONT, WORDS, NONE
}

data class Key(
    val label: String,
    val output: String = label,
    val type: KeyType = KeyType.CHAR,
    val weight: Float = 1f,
    val longPress: List<String> = emptyList()
)

object Layouts {
    val langNames = listOf("پښتو", "دری", "English")
    /** Short label shown in the centre pill of the toolbar. */
    val langShort = listOf("پښتو", "دري", "Eng")

    private fun row(vararg keys: Key) = keys.toList()
    private fun k(label: String, vararg lp: String) = Key(label, label, KeyType.CHAR, 1f, lp.toList())

    private val shift = Key("⇧", "", KeyType.SHIFT, 1.4f)
    private val back = Key("⌫", "", KeyType.BACKSPACE, 1.4f)

    private fun numberRow(eastern: Boolean): List<Key> =
        if (eastern) row(
            k("۱", "1"), k("۲", "2"), k("۳", "3"), k("۴", "4"), k("۵", "5"),
            k("۶", "6"), k("۷", "7"), k("۸", "8"), k("۹", "9"), k("۰", "0")
        ) else row(
            k("1", "۱"), k("2", "۲"), k("3", "۳"), k("4", "۴"), k("5", "۵"),
            k("6", "۶"), k("7", "۷"), k("8", "۸"), k("9", "۹"), k("0", "۰")
        )

    /** Bottom row like the reference: ?123 | font | _ | space | . | کلمات | ⏎ */
    private fun bottomRow(spaceLabel: String) = row(
        Key("?123", "", KeyType.SYMBOLS, 1.4f),
        Key("font", "", KeyType.FONT, 1.2f),
        k("_", "-"),
        Key(spaceLabel, " ", KeyType.SPACE, 4.0f),
        k(".", "…"),
        Key("کلمات", "", KeyType.WORDS, 1.4f),
        Key("⏎", "", KeyType.ENTER, 1.4f)
    )

    /**
     * Pashto — COMPLETE letters.
     * Main rows (30): ق و ع ر ټ ت ي پ ه خ غ ف / ا س ډ ږ ښ ګ ڼ ځ څ چ ج /
     *                 ز ړ د ب ن م ک ل ش
     * Shift rows (20): ث ح ذ ژ ص ض ط ظ ې ۍ / آ أ إ ؤ ئ ة ی ى ۀ ء
     * Shift row 3: vowel marks َ ُ ِ ّ ْ ً ٌ ٍ
     * Together: ا ب پ ت ټ ث ج چ ح خ ځ څ د ډ ذ ر ړ ز ژ ږ س ش ښ ص ض ط ظ ع غ ف ق
     *           ک ګ ل م ن ڼ و ه ی ې ۍ ئ ة ؤ أ آ إ ى ي ۀ ء — every letter visible.
     */
    fun pashto(shifted: Boolean, numbers: Boolean): List<List<Key>> {
        val rows = mutableListOf<List<Key>>()
        if (numbers) rows.add(numberRow(true))
        if (shifted) {
            rows.add(row(
                k("ث"), k("ح"), k("ذ"), k("ژ"), k("ص"),
                k("ض"), k("ط"), k("ظ"), k("ې"), k("ۍ")
            ))
            rows.add(row(
                k("آ"), k("أ"), k("إ"), k("ؤ"), k("ئ"),
                k("ة"), k("ی"), k("ى"), k("ۀ"), k("ء")
            ))
            rows.add(row(
                shift, k("َ"), k("ُ"), k("ِ"), k("ّ"),
                k("ْ"), k("ً"), k("ٌ"), k("ٍ"), back
            ))
        } else {
            rows.add(row(
                k("ق"), k("و", "ؤ"), k("ع"), k("ر"), k("ټ", "ط"), k("ت"),
                k("ي", "ې", "ی", "ۍ", "ئ"), k("پ"), k("ه", "ح", "ۀ", "ة"), k("خ"), k("غ"), k("ف")
            ))
            rows.add(row(
                k("ا", "آ", "أ", "إ"), k("س", "ث", "ص"), k("ډ"), k("ږ"), k("ښ", "ش"),
                k("ګ", "گ"), k("ڼ"), k("ځ"), k("څ"), k("چ"), k("ج")
            ))
            rows.add(row(
                shift, k("ز", "ژ", "ظ"), k("ړ"), k("د", "ذ", "ض"), k("ب"),
                k("ن"), k("م"), k("ک"), k("ل"), k("ش"), back
            ))
        }
        rows.add(bottomRow("زیارمل کیبورډ"))
        return rows
    }

    /**
     * Dari — COMPLETE letters.
     * Main rows: ض ص ث ق ف غ ع ه خ ح ج / ش س ی ب ل ا ت ن م ک چ /
     *            گ ژ پ د ذ ر ز و ط ظ  (چ ژ گ پ all on main rows)
     * Shift rows: آ أ إ ؤ ئ ة ء ۀ ى ي / vowel marks / « » ؛ ؟ ! : ٪ ٬
     * Together: ا ب پ ت ث ج چ ح خ د ذ ر ز ژ س ش ص ض ط ظ ع غ ف ق ک گ ل م ن و ه
     *           ی ئ ؤ ة آ أ إ ء ۀ ى ي — every letter visible.
     */
    fun dari(shifted: Boolean, numbers: Boolean): List<List<Key>> {
        val rows = mutableListOf<List<Key>>()
        if (numbers) rows.add(numberRow(true))
        if (shifted) {
            rows.add(row(
                k("آ"), k("أ"), k("إ"), k("ؤ"), k("ئ"),
                k("ة"), k("ء"), k("ۀ"), k("ى"), k("ي")
            ))
            rows.add(row(
                k("َ"), k("ُ"), k("ِ"), k("ّ"), k("ْ"),
                k("ً"), k("ٌ"), k("ٍ"), k("ٰ"), k("ٖ")
            ))
            rows.add(row(
                shift, k("«"), k("»"), k("؛"), k("؟"),
                k("!"), k(":"), k("٪"), k("٬"), back
            ))
        } else {
            rows.add(row(
                k("ض"), k("ص"), k("ث"), k("ق"), k("ف"), k("غ"),
                k("ع"), k("ه", "ة", "ۀ"), k("خ"), k("ح"), k("ج")
            ))
            rows.add(row(
                k("ش"), k("س"), k("ی", "ئ", "ي"), k("ب"), k("ل"), k("ا", "آ", "أ", "إ"),
                k("ت"), k("ن"), k("م"), k("ک"), k("چ")
            ))
            rows.add(row(
                shift, k("گ", "ګ"), k("ژ"), k("پ"), k("د"), k("ذ"),
                k("ر"), k("ز"), k("و", "ؤ"), k("ط"), k("ظ"), back
            ))
        }
        rows.add(bottomRow("کیبورد زیارمل"))
        return rows
    }

    fun english(shifted: Boolean, numbers: Boolean): List<List<Key>> {
        fun ch(c: String, num: String): Key {
            val label = if (shifted) c.uppercase() else c
            return Key(label, label, KeyType.CHAR, 1f, listOf(num))
        }
        fun plain(c: String): Key {
            val label = if (shifted) c.uppercase() else c
            return Key(label, label)
        }
        val rows = mutableListOf<List<Key>>()
        if (numbers) rows.add(numberRow(false))
        rows.add(row(
            ch("q", "1"), ch("w", "2"), ch("e", "3"), ch("r", "4"), ch("t", "5"),
            ch("y", "6"), ch("u", "7"), ch("i", "8"), ch("o", "9"), ch("p", "0")
        ))
        rows.add(row(
            plain("a"), plain("s"), plain("d"), plain("f"), plain("g"),
            plain("h"), plain("j"), plain("k"), plain("l"), k("'")
        ))
        rows.add(row(
            shift, plain("z"), plain("x"), plain("c"), plain("v"), plain("b"),
            plain("n"), plain("m"), k(","), back
        ))
        rows.add(row(
            Key("?123", "", KeyType.SYMBOLS, 1.4f),
            Key("font", "", KeyType.FONT, 1.2f),
            k("_", "-"),
            Key("Ziarmal Keyboard", " ", KeyType.SPACE, 4.0f),
            k(".", "…"),
            Key("کلمات", "", KeyType.WORDS, 1.4f),
            Key("⏎", "", KeyType.ENTER, 1.4f)
        ))
        return rows
    }

    /**
     * Symbols — two pages like the reference screenshots, but every label is
     * the real character and inserts that character (< & " etc., never
     * broken HTML-entity text).
     * Page 1/2: 1-0 / + × ÷ = % _ € £ ¥ ₩ / ! @ # $ / ^ & * ( ) /
     *           1/2 - ' " : ; ، ؟ ¿ ⌫
     * Page 2/2: 1-0 / ` ~ \ | < > { } [ ] / ° • ○ ● □ ■ ♠ ♥ ♦ ♣ /
     *           2/2 ☆ ★ ¤ « » ¡ ✓ ؛ ⌫
     * Long-press extras: ¢ ٪ ≠ ≈ – — … ؛ © ® ™ √ π ¤ etc.
     */
    fun symbols(page: Int): List<List<Key>> {
        val bottom = row(
            Key("پښتو", "", KeyType.LETTERS, 1.4f),
            Key("abc", "", KeyType.LETTERS, 1.1f),
            k("_", "-"),
            Key("زیارمل کیبورډ", " ", KeyType.SPACE, 4.0f),
            k(".", "…"),
            Key("کلمات", "", KeyType.WORDS, 1.4f),
            Key("⏎", "", KeyType.ENTER, 1.4f)
        )
        return if (page == 0) listOf(
            numberRow(false),
            row(
                k("+"), k("×"), k("÷"), k("=", "≠", "≈"), k("%", "٪"),
                k("_"), k("€", "¢"), k("£"), k("¥"), k("₩")
            ),
            row(
                k("!"), k("@"), k("#"), k("$"), k("/"),
                k("^"), k("&"), k("*"), k("("), k(")")
            ),
            row(
                Key("1/2", "", KeyType.SYMBOLS_NEXT, 1.4f),
                k("-", "–", "—"), k("'"), k("\""), k(":"),
                k(";", "؛"), k("،"), k("؟", "?"), k("¿"), back
            ),
            bottom
        ) else listOf(
            numberRow(false),
            row(
                k("`"), k("~"), k("\\"), k("|"), k("<"),
                k(">"), k("{"), k("}"), k("["), k("]")
            ),
            row(
                k("°", "§"), k("•", "√", "π"), k("○"), k("●"), k("□"),
                k("■"), k("♠"), k("♥"), k("♦"), k("♣")
            ),
            row(
                Key("2/2", "", KeyType.SYMBOLS_NEXT, 1.4f),
                k("☆"), k("★"), k("¤", "©", "®", "™"), k("«"),
                k("»"), k("¡"), k("✓"), k("؛"), back
            ),
            bottom
        )
    }

    private val emojiPages = listOf(
        listOf(
            "😀", "😁", "😂", "🤣", "😊", "😍", "😘", "😎",
            "🤔", "😴", "😢", "😭", "😡", "🥺", "😇", "🤲",
            "👍", "👎", "👏", "🙏", "💪", "🤝", "✌️", "👌",
            "❤️", "💙", "💚", "💛", "🧡", "💜", "🖤", "🤍"
        ),
        listOf(
            "🌹", "🌸", "🌻", "🌙", "⭐", "☀️", "🌧️", "❄️",
            "🍎", "🍇", "🍉", "🍞", "☕", "🍵", "🍰", "🍯",
            "⚽", "🏏", "🎮", "🎵", "📚", "✏️", "📱", "💻",
            "🇦🇫", "🕌", "🏠", "🚗", "✈️", "🎁", "🔥", "💯"
        ),
        listOf(
            "🥰", "😋", "😜", "🤪", "😌", "😔", "😷", "🤒",
            "🥳", "🤩", "😤", "🙄", "😬", "🤫", "🫡", "🥹",
            "👋", "🖐️", "🤙", "👆", "👇", "👈", "👉", "🫶",
            "💔", "💕", "💖", "✨", "🎉", "🎊", "🏆", "🥇"
        ),
        listOf(
            "🐎", "🐑", "🐐", "🐄", "🐓", "🦅", "🐝", "🦋",
            "🌳", "🌴", "🍀", "🌾", "🍑", "🍒", "🥭", "🍓",
            "🚙", "🏍️", "🚌", "🚲", "🏡", "🏫", "🏥", "🛒",
            "⏰", "📅", "💡", "🔑", "💰", "📦", "✂️", "📌"
        )
    )
    val emojiPageCount get() = emojiPages.size

    fun emoji(page: Int): List<List<Key>> {
        val items = emojiPages[page % emojiPages.size]
        val rows = items.chunked(8).map { chunk -> chunk.map { Key(it, it) } }.toMutableList()
        rows.add(
            row(
                Key("پښتو", "", KeyType.LETTERS, 1.4f),
                Key("➡", "", KeyType.EMOJI_NEXT, 1.1f),
                Key("font", "", KeyType.FONT, 1.2f),
                Key("زیارمل کیبورډ", " ", KeyType.SPACE, 4.0f),
                Key("کلمات", "", KeyType.WORDS, 1.4f),
                back,
                Key("⏎", "", KeyType.ENTER, 1.4f)
            )
        )
        return rows
    }

    fun clipboard(clips: List<String>): List<List<Key>> {
        val rows = mutableListOf<List<Key>>()
        if (clips.isEmpty()) {
            rows.add(row(Key("کلپ بورډ خالي دی — یو څه کاپي کړه", "", KeyType.NONE, 1f)))
        } else {
            clips.take(6).forEach { clip ->
                val label = clip.replace("\n", " ").take(34)
                rows.add(row(Key("📋  $label", clip, KeyType.CLIP, 1f)))
            }
        }
        rows.add(
            row(
                Key("پښتو", "", KeyType.LETTERS, 1.4f),
                Key("🗑 پاک کړه", "", KeyType.CLEAR_CLIP, 1.8f),
                Key("font", "", KeyType.FONT, 1.2f),
                Key("زیارمل کیبورډ", " ", KeyType.SPACE, 4.0f),
                Key("کلمات", "", KeyType.WORDS, 1.4f),
                back,
                Key("⏎", "", KeyType.ENTER, 1.4f)
            )
        )
        return rows
    }
}
