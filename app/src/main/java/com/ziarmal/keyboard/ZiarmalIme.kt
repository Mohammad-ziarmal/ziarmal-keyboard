package com.ziarmal.keyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo

/** زیارمل کیبورډ — Pashto / Dari / English keyboard.
 *  No internet permission, no data collection: typing never leaves the phone. */
class ZiarmalIme : InputMethodService(), KeyboardView.Listener {

    private var kb: KeyboardView? = null
    private var lang = 0          // 0 Pashto, 1 Dari, 2 English
    private var shifted = false
    private var mode = 0          // 0 letters, 1 symbols, 2 emoji
    private var emojiPage = 0

    override fun onCreateInputView(): View {
        lang = Prefs.lang(this)
        val view = KeyboardView(this)
        view.listener = this
        kb = view
        refresh()
        return view
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        // Re-read theme/font/language so changes in the app apply at once.
        lang = Prefs.lang(this)
        shifted = false
        mode = 0
        refresh()
    }

    private fun refresh() {
        val view = kb ?: return
        view.theme = Themes.all[Prefs.theme(this)]
        view.typeface = Fonts.load(this, Prefs.font(this))
        view.topLabel = "زیارمل کیبورډ • " + Layouts.langNames[lang]
        view.rows = when (mode) {
            1 -> Layouts.symbols()
            2 -> Layouts.emoji(emojiPage)
            else -> when (lang) {
                0 -> Layouts.pashto(shifted)
                1 -> Layouts.dari(shifted)
                else -> Layouts.english(shifted)
            }
        }
        view.invalidate()
    }

    override fun onKey(key: Key, text: String) {
        val ic = currentInputConnection
        when (key.type) {
            KeyType.CHAR -> {
                if (ic != null && text.isNotEmpty()) ic.commitText(text, 1)
                if (shifted && mode == 0) { shifted = false; refresh() }
            }
            KeyType.SPACE -> ic?.commitText(" ", 1)
            KeyType.BACKSPACE -> {
                if (ic != null) {
                    val selected = ic.getSelectedText(0)
                    if (!selected.isNullOrEmpty()) ic.commitText("", 1)
                    else ic.deleteSurroundingText(1, 0)
                }
            }
            KeyType.ENTER -> {
                val info = currentInputEditorInfo
                val action = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
                val noEnter = (info?.imeOptions?.and(EditorInfo.IME_FLAG_NO_ENTER_ACTION) ?: 0) != 0
                if (ic != null && !noEnter && action != EditorInfo.IME_ACTION_NONE &&
                    action != EditorInfo.IME_ACTION_UNSPECIFIED
                ) {
                    ic.performEditorAction(action)
                } else {
                    ic?.commitText("\n", 1)
                }
            }
            KeyType.SHIFT -> { shifted = !shifted; refresh() }
            KeyType.LANG -> {
                lang = (lang + 1) % 3
                Prefs.setLang(this, lang)
                shifted = false
                if (mode != 0) mode = 0
                refresh()
            }
            KeyType.SYMBOLS -> { mode = 1; refresh() }
            KeyType.LETTERS -> { mode = 0; refresh() }
            KeyType.EMOJI -> { mode = 2; refresh() }
            KeyType.EMOJI_NEXT -> { emojiPage = (emojiPage + 1) % 2; refresh() }
        }
    }
}
