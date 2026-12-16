package com.ziarmal.keyboard

enum class KeyType {
    CHAR, SHIFT, BACKSPACE, SPACE, ENTER, LANG, SYMBOLS, SYMBOLS_NEXT,
    LETTERS, EMOJI, EMOJI_NEXT, CLIP, CLEAR_CLIP, NONE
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

    private fun row(vararg keys: Key) = keys.toList()
    private fun k(label: String, vararg lp: String) = Key(label, label, KeyType.CHAR, 1f, lp.toList())

    private val shift = Key("⇧", "", KeyType.SHIFT, 1.4f)
    private val back = Key("⌫", "", KeyType.BACKSPACE, 1.4f)

    private fun numberRow(eastern: Boolean): List<Key> =
        if (eastern) row(
            k("۱", "1"), k("۲", "2"), k("۳", "3"), k("۴", "4"), k("۵", "5"),
            k("۶", "6"), k("۷", "7"), k("۸", "8"), k("۹", "9"), k("۰", "0")
        ) else row(
            k("1"), k("2"), k("3"), k("4"), k("5"),
            k("6"), k("7"), k("8"), k("9"), k("0")
        )

    private fun bottomRow(spaceLabel: String) = row(
        Key("?123", "", KeyType.SYMBOLS, 1.5f),
        Key("😀", "", KeyType.EMOJI, 1.1f),
        Key("🌐", "", KeyType.LANG, 1.1f),
        Key(spaceLabel, " ", KeyType.SPACE, 4.2f),
        k("."), k("،", "؟", "!"),
        Key("⏎", "", KeyType.ENTER, 1.5f)
    )

    fun pashto(shifted: Boolean, numbers: Boolean): List<List<Key>> {
        val rows = mutableListOf<List<Key>>()
        if (numbers) rows.add(numberRow(true))
        if (shifted) {
            rows.add(row(k("ث"), k("ح"), k("ذ"), k("ژ"), k("ص"), k("ض"), k("ط"), k("ظ"), k("ۀ"), k("ې")))
            rows.add(row(k("آ"), k("أ"), k("إ"), k("ؤ"), k("ئ"), k("ی"), k("ة"), k("ء"), k("ٰ"), k("ٖ")))
            rows.add(row(shift, k("َ"), k("ُ"), k("ِ"), k("ّ"), k("ْ"), k("ً"), k("ٌ"), k("ٍ"), back))
        } else {
            rows.add(row(
                k("ق"), k("و", "ؤ"), k("ع"), k("ر"), k("ټ", "ط"), k("ت"),
                k("ي", "ې", "ی", "ئ"), k("پ"), k("ه", "ح", "ۀ"), k("خ"), k("غ")
            ))
            rows.add(row(
                k("ا", "آ", "أ", "إ"), k("س", "ث", "ص"), k("ډ"), k("ږ"), k("ښ", "ش"),
                k("ګ"), k("ڼ"), k("ځ"), k("څ"), k("چ"), k("ج")
            ))
            rows.add(row(
                shift, k("ز", "ژ", "ظ"), k("ړ"), k("د", "ذ", "ض"), k("ب"), k("ن"),
                k("م"), k("ک"), k("ل"), k("ف"), k("ش"), back
            ))
        }
        rows.add(bottomRow("زیارمل کیبورډ"))
        return rows
    }

    fun dari(shifted: Boolean, numbers: Boolean): List<List<Key>> {
        val rows = mutableListOf<List<Key>>()
        if (numbers) rows.add(numberRow(true))
        if (shifted) {
            rows.add(row(k("آ"), k("أ"), k("إ"), k("ؤ"), k("ئ"), k("ة"), k("ء"), k("ۀ"), k("ژ"), k("ظ")))
            rows.add(row(k("َ"), k("ُ"), k("ِ"), k("ّ"), k("ْ"), k("ً"), k("ٌ"), k("ٍ"), k("ٰ"), k("ٖ")))
            rows.add(row(shift, k("«"), k("»"), k("؛"), k("؟"), k("!"), k(":"), k("٪"), k("٬"), back))
        } else {
            rows.add(row(
                k("ض"), k("ص"), k("ث"), k("ق"), k("ف"), k("غ"), k("ع"),
                k("ه", "ة", "ۀ"), k("خ"), k("ح")
            ))
            rows.add(row(
                k("ش"), k("س"), k("ی", "ئ"), k("ب"), k("ل"), k("ا", "آ"),
                k("ت"), k("ن"), k("م"), k("ک")
            ))
            rows.add(row(
                shift, k("گ"), k("چ"), k("ج"), k("پ"), k("د"), k("ذ"), k("ر"),
                k("ز", "ژ"), k("و", "ؤ"), k("ط", "ظ"), back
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
            plain("n"), plain("m"), back
        ))
        rows.add(row(
            Key("?123", "", KeyType.SYMBOLS, 1.5f),
            Key("😀", "", KeyType.EMOJI, 1.1f),
            Key("🌐", "", KeyType.LANG, 1.1f),
            Key("Ziarmal Keyboard", " ", KeyType.SPACE, 4.2f),
            k(","), k("."),
            Key("⏎", "", KeyType.ENTER, 1.5f)
        ))
        return rows
    }

    fun symbols(page: Int): List<List<Key>> {
        val bottom = row(
            Key("ABC", "", KeyType.LETTERS, 1.5f),
            Key(if (page == 0) "=\\<" else "?123", "", KeyType.SYMBOLS_NEXT, 1.3f),
            Key("🌐", "", KeyType.LANG, 1.1f),
            Key("زیارمل کیبورډ", " ", KeyType.SPACE, 4.2f),
            k("."), k("،"),
            Key("⏎", "", KeyType.ENTER, 1.5f)
        )
        return if (page == 0) listOf(
            numberRow(true),
            row(k("@"), k("#"), k("$"), k("%"), k("&"), k("-"), k("+"), k("("), k(")"), k("/")),
            row(k("*"), k("\""), k("'"), k(":"), k(";"), k("!"), k("؟", "?"), k("؛"), k("="), back),
            bottom
        ) else listOf(
            row(k("~"), k("`"), k("|"), k("•"), k("√"), k("π"), k("÷"), k("×"), k("§"), k("°")),
            row(k("€"), k("£"), k("¥"), k("¢"), k("^"), k("{"), k("}"), k("["), k("]"), k("\\")),
            row(k("_"), k("<"), k(">"), k("«"), k("»"), k("©"), k("®"), k("™"), k("✓"), back),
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
                Key("ABC", "", KeyType.LETTERS, 1.5f),
                Key("🗑 پاک کړه", "", KeyType.CLEAR_CLIP, 1.8f),
                Key("🌐", "", KeyType.LANG, 1.1f),
                Key("زیارمل کیبورډ", " ", KeyType.SPACE, 4.2f),
                back,
                Key("⏎", "", KeyType.ENTER, 1.5f)
            )
        )
        return rows
    }
}
