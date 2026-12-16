package com.ziarmal.keyboard

enum class KeyType { CHAR, SHIFT, BACKSPACE, SPACE, ENTER, LANG, SYMBOLS, LETTERS, EMOJI, EMOJI_NEXT }

data class Key(
    val label: String,
    val output: String = label,
    val type: KeyType = KeyType.CHAR,
    val weight: Float = 1f,
    val longPress: List<String> = emptyList()
)

object Layouts {
    val langNames = listOf("پښتو", "دری", "English")

    private fun row(vararg keys: Key) = keys.toList()
    private fun k(label: String, vararg lp: String) = Key(label, label, KeyType.CHAR, 1f, lp.toList())

    private val shift = Key("⇧", "", KeyType.SHIFT, 1.4f)
    private val back = Key("⌫", "", KeyType.BACKSPACE, 1.4f)

    private fun bottomRow(spaceLabel: String) = row(
        Key("?123", "", KeyType.SYMBOLS, 1.5f),
        Key("😀", "", KeyType.EMOJI, 1.1f),
        Key("🌐", "", KeyType.LANG, 1.1f),
        Key(spaceLabel, " ", KeyType.SPACE, 4.2f),
        k("."), k("،", "؟", "!"),
        Key("⏎", "", KeyType.ENTER, 1.5f)
    )

    // ---------------- Pashto ----------------
    fun pashto(shifted: Boolean): List<List<Key>> {
        if (shifted) return listOf(
            row(k("ث"), k("ح"), k("ذ"), k("ژ"), k("ص"), k("ض"), k("ط"), k("ظ"), k("ۀ"), k("ې")),
            row(k("آ"), k("أ"), k("إ"), k("ؤ"), k("ئ"), k("ی"), k("ة"), k("ء"), k("ٰ"), k("ٖ")),
            row(shift, k("َ"), k("ُ"), k("ِ"), k("ّ"), k("ْ"), k("ً"), k("ٌ"), k("ٍ"), back),
            bottomRow("زیارمل کیبورډ")
        )
        return listOf(
            row(k("ق"), k("و", "ؤ"), k("ع"), k("ر"), k("ټ", "ط"), k("ت"), k("ي", "ې", "ی"), k("ئ"), k("پ"), k("ه", "ح", "ۀ"), k("خ")),
            row(k("ا", "آ", "أ", "إ"), k("س", "ث", "ص"), k("ډ"), k("ږ"), k("ښ", "ش"), k("ګ", "غ"), k("ڼ"), k("ځ"), k("څ"), k("چ"), k("ج")),
            row(shift, k("ز", "ژ", "ظ"), k("ړ"), k("د", "ذ", "ض"), k("ب"), k("ن"), k("م"), k("ک"), k("ل"), k("ف"), k("ش"), back),
            bottomRow("زیارمل کیبورډ")
        )
    }

    // ---------------- Dari / Persian ----------------
    fun dari(shifted: Boolean): List<List<Key>> {
        if (shifted) return listOf(
            row(k("آ"), k("أ"), k("إ"), k("ؤ"), k("ئ"), k("ة"), k("ء"), k("ۀ"), k("ژ"), k("ظ")),
            row(k("َ"), k("ُ"), k("ِ"), k("ّ"), k("ْ"), k("ً"), k("ٌ"), k("ٍ"), k("ٰ"), k("ٖ")),
            row(shift, k("«"), k("»"), k("؛"), k("؟"), k("!"), k(":"), k("٪"), k("٬"), back),
            bottomRow("کیبورد زیارمل")
        )
        return listOf(
            row(k("ض"), k("ص"), k("ث"), k("ق"), k("ف"), k("غ"), k("ع"), k("ه", "ة", "ۀ"), k("خ"), k("ح")),
            row(k("ش"), k("س"), k("ی", "ئ", "ې"), k("ب"), k("ل"), k("ا", "آ"), k("ت"), k("ن"), k("م"), k("ک")),
            row(shift, k("گ"), k("چ"), k("ج"), k("پ"), k("د"), k("ذ"), k("ر"), k("ز", "ژ"), k("و", "ؤ"), k("ط", "ظ"), back),
            bottomRow("کیبورد زیارمل")
        )
    }

    // ---------------- English ----------------
    fun english(shifted: Boolean): List<List<Key>> {
        fun ch(c: String, num: String): Key {
            val label = if (shifted) c.uppercase() else c
            return Key(label, label, KeyType.CHAR, 1f, listOf(num))
        }
        fun plain(c: String): Key {
            val label = if (shifted) c.uppercase() else c
            return Key(label, label)
        }
        return listOf(
            row(ch("q", "1"), ch("w", "2"), ch("e", "3"), ch("r", "4"), ch("t", "5"),
                ch("y", "6"), ch("u", "7"), ch("i", "8"), ch("o", "9"), ch("p", "0")),
            row(plain("a"), plain("s"), plain("d"), plain("f"), plain("g"),
                plain("h"), plain("j"), plain("k"), plain("l")),
            row(shift, plain("z"), plain("x"), plain("c"), plain("v"), plain("b"),
                plain("n"), plain("m"), back),
            row(
                Key("?123", "", KeyType.SYMBOLS, 1.5f),
                Key("😀", "", KeyType.EMOJI, 1.1f),
                Key("🌐", "", KeyType.LANG, 1.1f),
                Key("Ziarmal Keyboard", " ", KeyType.SPACE, 4.2f),
                k(","), k("."),
                Key("⏎", "", KeyType.ENTER, 1.5f)
            )
        )
    }

    // ---------------- Symbols ----------------
    fun symbols(): List<List<Key>> = listOf(
        row(k("۱", "1"), k("۲", "2"), k("۳", "3"), k("۴", "4"), k("۵", "5"),
            k("۶", "6"), k("۷", "7"), k("۸", "8"), k("۹", "9"), k("۰", "0")),
        row(k("@"), k("#"), k("$"), k("%"), k("&"), k("-"), k("+"), k("("), k(")"), k("/")),
        row(k("*"), k("\""), k("'"), k(":"), k(";"), k("!"), k("؟", "?"), k("،", ","), k("."), back),
        row(
            Key("ABC", "", KeyType.LETTERS, 1.5f),
            Key("😀", "", KeyType.EMOJI, 1.1f),
            Key("🌐", "", KeyType.LANG, 1.1f),
            Key("زیارمل کیبورډ", " ", KeyType.SPACE, 4.2f),
            k("="), k("_"),
            Key("⏎", "", KeyType.ENTER, 1.5f)
        )
    )

    // ---------------- Emoji ----------------
    private val emojiPages = listOf(
        listOf("😀", "😁", "😂", "🤣", "😊", "😍", "😘", "😎",
               "🤔", "😴", "😢", "😭", "😡", "🥺", "😇", "🤲",
               "👍", "👎", "👏", "🙏", "💪", "🤝", "✌️", "👌",
               "❤️", "💙", "💚", "💛", "🧡", "💜", "🖤", "🤍"),
        listOf("🌹", "🌸", "🌻", "🌙", "⭐", "☀️", "🌧️", "❄️",
               "🍎", "🍇", "🍉", "🍞", "☕", "🍵", "🍰", "🍯",
               "⚽", "🏏", "🎮", "🎵", "📚", "✏️", "📱", "💻",
               "🇦🇫", "🕌", "🏠", "🚗", "✈️", "🎁", "🔥", "💯")
    )

    fun emoji(page: Int): List<List<Key>> {
        val items = emojiPages[page % emojiPages.size]
        val rows = items.chunked(8).map { chunk -> chunk.map { Key(it, it) } }.toMutableList()
        rows.add(
            row(
                Key("ABC", "", KeyType.LETTERS, 1.5f),
                Key("➡", "", KeyType.EMOJI_NEXT, 1.1f),
                Key("🌐", "", KeyType.LANG, 1.1f),
                Key("زیارمل کیبورډ", " ", KeyType.SPACE, 4.2f),
                back,
                Key("⏎", "", KeyType.ENTER, 1.5f)
            )
        )
        return rows
    }
}
