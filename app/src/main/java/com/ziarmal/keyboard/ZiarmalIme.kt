package com.ziarmal.keyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.View
import android.view.inputmethod.EditorInfo

/** زیارمل کیبورډ — Pashto / Dari / English keyboard v7.
 *  No internet permission, no data collection: typing, clipboard history and
 *  learned words never leave the phone. */
class ZiarmalIme : InputMethodService(), KeyboardView.Listener {

    private var kb: KeyboardView? = null
    private var lang = 0          // 0 Pashto, 1 Dari, 2 English
    private var shiftState = 0    // 0 off, 1 one-shot shift, 2 caps lock
    private var lastShiftTap = 0L
    private var mode = 0          // 0 letters, 1 symbols, 2 emoji, 3 clipboard, 4 panel
    private var emojiPage = 0
    private var symbolPage = 0
    private var panelTab = 0      // 0 پواینټونه, 1 شکلونه, 2 حرکتونه, 3 سټایلونه, 4 اسلامي کلمات
    private var pointPage = 0
    private var activePoint = -1  // point frame currently open, -1 = none
    private var fancyStyle = 0    // decorative text style (TextStyles), 0 = plain
    private var stylePage = 0
    private var styleCounter = 0  // letter counter so harakat styles cycle live
    private var lastCommitLength = 0  // styled length of last key, for long-press replace
    private var clipboard: ClipboardManager? = null
    private var translateDir = 0       // 0 EN->PS 🇦🇫, 1 PS->EN 🇺🇸
    private var translateSource = ""   // typed text the preview translates
    private var translateResult = ""
    private var justInserted = ""      // avoid re-translating inserted text
    // v11 SPEED caches: no service lookups / pref reads on the typing path
    private var audioMgr: AudioManager? = null
    private var vibrator: Vibrator? = null
    private var soundOn = true
    private var vibrateOn = true
    private var suggestionsOn = true
    private var translateOn = true
    private var lastThemeIdx = -1
    private var lastFontIdx = -1
    private val uiHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val pendingUpdate = Runnable { updateSuggestions(); updateTranslate() }
    /** Typing commits instantly; suggestions/translation refresh 90ms
     *  after the last key so fast typing never waits for them. */
    private fun scheduleUpdate() {
        uiHandler.removeCallbacks(pendingUpdate)
        uiHandler.postDelayed(pendingUpdate, 90)
    }

    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
        if (Prefs.bool(this, "clipboard", true)) readClip()?.let { Prefs.saveClip(this, it) }
    }

    override fun onCreate() {
        super.onCreate()
        clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.addPrimaryClipChangedListener(clipListener)
        audioMgr = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        // Build the offline dictionary off the typing path.
        Thread { Translator.warmUp() }.start()
    }

    override fun onDestroy() {
        uiHandler.removeCallbacks(pendingUpdate)
        clipboard?.removePrimaryClipChangedListener(clipListener)
        super.onDestroy()
    }

    private fun readClip(): String? = try {
        val clip: ClipData? = clipboard?.primaryClip
        if (clip != null && clip.itemCount > 0) {
            clip.getItemAt(0).coerceToText(this)?.toString()
        } else null
    } catch (e: Exception) {
        null
    }

    override fun onCreateInputView(): View {
        Prefs.ensurePlainV5(this)
        Prefs.ensureFurryV9(this)
        Prefs.ensureVelvetV11(this)
        lang = Prefs.lang(this)
        translateDir = if (lang == 2) 0 else 1
        val view = KeyboardView(this)
        view.listener = this
        kb = view
        refresh()
        return view
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        // Re-read every setting so changes in the app apply at once.
        Prefs.ensurePlainV5(this)
        Prefs.ensureFurryV9(this)
        Prefs.ensureVelvetV11(this)
        lang = Prefs.lang(this)
        fancyStyle = Prefs.int(this, "text_style", 0).coerceIn(0, TextStyles.count - 1)
        soundOn = Prefs.bool(this, "sound", true)
        vibrateOn = Prefs.bool(this, "vibrate", true)
        suggestionsOn = Prefs.bool(this, "suggestions", true)
        translateOn = Prefs.bool(this, "translate_on", true)
        translateDir = Prefs.int(this, "translate_dir", if (lang == 2) 0 else 1).coerceIn(0, 1)
        styleCounter = 0
        shiftState = 0
        mode = 0
        if (Prefs.bool(this, "clipboard", true)) readClip()?.let { Prefs.saveClip(this, it) }
        refresh()
        updateSuggestions()
        updateTranslate()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        kb?.suggestions = emptyList()
        super.onFinishInputView(finishingInput)
    }

    private fun refresh() {
        val view = kb ?: return
        val themeIdx = Prefs.theme(this)
        if (themeIdx != lastThemeIdx) {
            lastThemeIdx = themeIdx
            view.theme = Themes.all[themeIdx]
            // Velvet design has its own black background; never load or
            // draw the photo behind it (colour lock + speed).
            view.bgBitmap = if (view.theme.furry) null
                else BgPhoto.load(this, Prefs.int(this, "bg_blur", 0).coerceIn(0, 10))
        }
        view.bgDim = Prefs.int(this, "bg_dim", 45).coerceIn(0, 80)
        view.bgFit = Prefs.int(this, "bg_fit", 0).coerceIn(0, 2)
        val fontIdx = Prefs.font(this)
        if (fontIdx != lastFontIdx) {
            lastFontIdx = fontIdx
            view.typeface = Fonts.load(this, fontIdx)
        }
        view.keyHeightDp = when (Prefs.int(this, "key_height", 1)) {
            0 -> 50f; 2 -> 64f; else -> 56f
        }
        view.cornerDp = when (Prefs.int(this, "key_shape", 1)) {
            0 -> 4f; 2 -> 26f; else -> 12f
        }
        view.shiftState = shiftState
        view.topLabel = when {
            activePoint >= 0 -> "✦ پواینټ چالان دی — بندولو لپاره ✦ ووهه"
            fancyStyle > 0 -> "font: ${TextStyles.styles[fancyStyle].name} — لیکنه په همدې ډیزاین کېږي"
            else -> "زیارمل کیبورډ"
        }
        view.langLabel = Layouts.langShort[lang]
        view.fontChipsEnabled = Prefs.bool(this, "font_chips", true)
        view.fontStyle = fancyStyle
        view.suggestionsEnabled = suggestionsOn
        view.translateEnabled = translateOn
        view.translateDir = translateDir
        val numbers = Prefs.bool(this, "number_row_v4", false)
        view.rows = when (mode) {
            1 -> Layouts.symbols(symbolPage)
            2 -> Layouts.emoji(emojiPage)
            3 -> Layouts.clipboard(Prefs.clips(this))
            4 -> Layouts.panel(panelTab, pointPage, activePoint, fancyStyle, stylePage)
            else -> when (lang) {
                0 -> Layouts.pashto(shiftState > 0, numbers)
                1 -> Layouts.dari(shiftState > 0, numbers)
                else -> Layouts.english(shiftState > 0, numbers)
            }
        }
        view.invalidate()
    }

    private fun feedback() {
        if (soundOn) {
            try { audioMgr?.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD, 0.35f) }
            catch (e: Exception) { /* ignore */ }
        }
        if (vibrateOn) {
            try {
                if (Build.VERSION.SDK_INT >= 26) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(10, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION") vibrator?.vibrate(10)
                }
            } catch (e: Exception) { /* ignore */ }
        }
    }

    private fun currentWord(): String {
        val ic = currentInputConnection ?: return ""
        val before = ic.getTextBeforeCursor(48, 0)?.toString() ?: return ""
        return before.takeLastWhile { TextStyles.isStyledChar(it) }
    }

    private fun updateSuggestions() {
        val view = kb ?: return
        if (!suggestionsOn || mode != 0) {
            view.suggestions = emptyList()
            return
        }
        view.suggestions = Dict.suggest(lang, TextStyles.strip(currentWord()), Prefs.learned(this))
    }

    private fun updateTranslate() {
        val view = kb ?: return
        if (!translateOn) return
        val ic = currentInputConnection
        val before = ic?.getTextBeforeCursor(240, 0)?.toString() ?: ""
        val source = before.substringAfterLast('\n').trim()
        translateSource = source
        if (source.isEmpty()) {
            translateResult = ""; view.translateText = ""; view.translateApprox = false; return
        }
        if (source == justInserted) {
            view.translateText = "✓ واچول سو"; view.translateApprox = false; return
        }
        // v11: direction follows the typed script itself, so offline
        // translation works whichever language he is typing in.
        val dir = Translator.detectDir(source)
        if (dir != translateDir) {
            translateDir = dir
            Prefs.setInt(this, "translate_dir", dir)
            view.translateDir = dir
        }
        val r = Translator.translate(source, dir)
        translateResult = r.text
        view.translateText = if (r.known == 0)
            "دا کلمه په آفلاین قاموس کي نسته — بله جمله وازمایه" else r.text
        view.translateApprox = r.approx
    }

    override fun onTranslateTap() {
        feedback()
        val ic = currentInputConnection ?: return
        updateTranslate()
        if (translateResult.isEmpty() || translateSource.isEmpty() ||
            translateSource == justInserted) return
        // Replace the typed line with its translation (plain, unstyled).
        val before = ic.getTextBeforeCursor(240, 0)?.toString() ?: return
        val line = before.substringAfterLast('\n')
        val lead = line.length - line.trimStart().length
        ic.deleteSurroundingText(line.length - lead, 0)
        ic.commitText(translateResult, 1)
        justInserted = translateResult
        styleCounter = 0
        updateTranslate(); updateSuggestions()
    }

    override fun onTranslateSwap() {
        feedback()
        translateDir = 1 - translateDir
        Prefs.setInt(this, "translate_dir", translateDir)
        justInserted = ""
        // Switch typing language to match the new source side.
        lang = if (translateDir == 0) 2 else 0
        Prefs.setLang(this, lang)
        shiftState = 0; mode = 0
        refresh(); updateTranslate(); updateSuggestions()
    }

    override fun onSuggestion(word: String) {
        feedback()
        val ic = currentInputConnection ?: return
        val cur = currentWord()
        if (cur.isNotEmpty()) ic.deleteSurroundingText(cur.length, 0)
        ic.commitText(TextStyles.transform(fancyStyle, word, 0) + " ", 1)
        styleCounter = 0
        Prefs.learn(this, word)
        justInserted = ""
        updateSuggestions()
        updateTranslate()
    }

    override fun onReplaceLast(oldLength: Int, text: String) {
        val ic = currentInputConnection ?: return
        // The base key was committed styled (letter + marks), so delete the
        // styled length, then commit the alternate in the same style.
        val del = if (lastCommitLength > 0) lastCommitLength else oldLength
        if (del > 0) ic.deleteSurroundingText(del, 0)
        val styled = TextStyles.transform(fancyStyle, text, (styleCounter - 1).coerceAtLeast(0))
        ic.commitText(styled, 1)
        lastCommitLength = styled.length
        updateSuggestions()
    }

    override fun onFontChip(style: Int) {
        // v7 chips: tapping a category instantly switches the typed-text style.
        feedback()
        fancyStyle = style.coerceIn(0, TextStyles.count - 1)
        Prefs.setInt(this, "text_style", fancyStyle)
        styleCounter = 0
        refresh()
        updateSuggestions()
    }

    override fun onTool(tool: String) {
        feedback()
        when (tool) {
            "clipboard" -> {
                if (Prefs.bool(this, "clipboard", true)) {
                    readClip()?.let { Prefs.saveClip(this, it) }
                }
                mode = if (mode == 3) 0 else 3
                refresh()
            }
            "theme" -> {
                // v11 colour lock: 👕 no longer cycles the whole keyboard
                // to another colour. It opens settings, where the gallery
                // is; the velvet design stays until he chooses there.
                try {
                    startActivity(Intent(this, MainActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (e: Exception) { /* ignore */ }
            }
            "font" -> {
                // Font = text style picker: typed text takes the design.
                panelTab = 3
                mode = if (mode == 4) 0 else 4
                refresh()
            }
            "points" -> {
                if (activePoint >= 0 && mode != 4) {
                    // Tap ✦ while a frame is open: insert closing divider.
                    val d = Layouts.pointDesigns[activePoint]
                    currentInputConnection?.commitText(d.close, 1)
                    activePoint = -1
                    refresh()
                } else {
                    mode = if (mode == 4) 0 else 4
                    refresh()
                }
            }
            "emoji" -> {
                mode = if (mode == 2) 0 else 2
                refresh()
            }
            "islamic" -> {
                // 🕌 Islamic phrases: tap a phrase, it is inserted at once.
                panelTab = 4
                mode = if (mode == 4) 0 else 4
                refresh()
            }
            "translate" -> {
                translateOn = !translateOn
                Prefs.setBool(this, "translate_on", translateOn)
                refresh()
            }
            "lang" -> {
                lang = (lang + 1) % 3
                Prefs.setLang(this, lang)
                translateDir = if (lang == 2) 0 else 1
                Prefs.setInt(this, "translate_dir", translateDir)
                justInserted = ""
                shiftState = 0
                mode = 0
                refresh()
            }
            "settings" -> {
                try {
                    val intent = Intent(this, MainActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                } catch (e: Exception) { /* ignore */ }
            }
        }
        scheduleUpdate()
    }

    override fun onKey(key: Key, text: String) {
        feedback()
        val ic = currentInputConnection
        when (key.type) {
            KeyType.CHAR -> {
                if (ic != null && text.isNotEmpty()) {
                    val styled = TextStyles.transform(fancyStyle, text, styleCounter)
                    ic.commitText(styled, 1)
                    lastCommitLength = styled.length
                    styleCounter += text.count { it.isLetterOrDigit() }
                }
                if (shiftState == 1 && mode == 0) {
                    shiftState = 0
                    refresh()
                }
            }
            KeyType.CLIP, KeyType.PHRASE -> {
                // Phrases insert plain (never decorated by a text style).
                if (ic != null && text.isNotEmpty()) ic.commitText(text, 1)
                mode = 0
                refresh()
            }
            KeyType.CLEAR_CLIP -> {
                Prefs.clearClips(this)
                refresh()
            }
            KeyType.SPACE -> {
                val word = TextStyles.strip(currentWord())
                if (word.length >= 2) Prefs.learn(this, word)
                styleCounter = 0
                ic?.commitText(" ", 1)
            }
            KeyType.BACKSPACE -> {
                if (ic != null) {
                    val selected = ic.getSelectedText(0)
                    if (!selected.isNullOrEmpty()) ic.commitText("", 1)
                    else {
                        // One backspace removes the whole decorated letter.
                        val before = ic.getTextBeforeCursor(24, 0)?.toString() ?: ""
                        val len = TextStyles.lastClusterLength(before).coerceAtLeast(1)
                        ic.deleteSurroundingText(len, 0)
                        if (styleCounter > 0) styleCounter--
                    }
                }
            }
            KeyType.ENTER -> {
                if (activePoint >= 0 && ic != null) {
                    // Inside a point frame: new line keeps the side decoration.
                    ic.commitText("\n" + Layouts.pointDesigns[activePoint].side, 1)
                    updateSuggestions()
                    return
                }
                val info = currentInputEditorInfo
                val action = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
                    ?: EditorInfo.IME_ACTION_NONE
                val noEnter =
                    (info?.imeOptions?.and(EditorInfo.IME_FLAG_NO_ENTER_ACTION) ?: 0) != 0
                if (ic != null && !noEnter && action != EditorInfo.IME_ACTION_NONE &&
                    action != EditorInfo.IME_ACTION_UNSPECIFIED
                ) {
                    ic.performEditorAction(action)
                } else {
                    ic?.commitText("\n", 1)
                }
            }
            KeyType.SHIFT -> {
                val now = System.currentTimeMillis()
                shiftState = when {
                    shiftState == 2 -> 0
                    shiftState == 1 && now - lastShiftTap < 450 -> 2  // double-tap = caps lock
                    shiftState == 1 -> 0
                    else -> 1
                }
                lastShiftTap = now
                refresh()
            }
            KeyType.LANG -> {
                lang = (lang + 1) % 3
                Prefs.setLang(this, lang)
                translateDir = if (lang == 2) 0 else 1
                Prefs.setInt(this, "translate_dir", translateDir)
                justInserted = ""
                shiftState = 0
                mode = 0
                refresh()
            }
            KeyType.SYMBOLS -> { mode = 1; symbolPage = 0; refresh() }
            KeyType.SYMBOLS_NEXT -> { symbolPage = (symbolPage + 1) % 2; refresh() }
            KeyType.LETTERS -> { mode = 0; refresh() }
            KeyType.EMOJI -> { mode = 2; refresh() }
            KeyType.EMOJI_NEXT -> {
                emojiPage = (emojiPage + 1) % Layouts.emojiPageCount
                refresh()
            }
            KeyType.FONT -> {
                panelTab = 3
                mode = 4
                refresh()
            }
            KeyType.WORDS -> {
                // «کلمات» key: turn word suggestions on/off.
                suggestionsOn = !suggestionsOn
                Prefs.setBool(this, "suggestions", suggestionsOn)
                refresh()
            }
            KeyType.POINTS -> { mode = 4; refresh() }
            KeyType.PANEL_TAB -> {
                panelTab = text.toIntOrNull() ?: 0
                refresh()
            }
            KeyType.POINT_PAGE -> {
                val delta = text.toIntOrNull() ?: 0
                pointPage = (pointPage + delta).coerceIn(0, Layouts.pointPageCount - 1)
                refresh()
            }
            KeyType.POINT_DESIGN -> {
                val idx = text.toIntOrNull() ?: -1
                if (idx in Layouts.pointDesigns.indices) {
                    // Close any frame already open, then open the chosen design:
                    // typing now happens inside this point style.
                    if (activePoint >= 0) {
                        ic?.commitText(Layouts.pointDesigns[activePoint].close + "\n", 1)
                    }
                    activePoint = idx
                    ic?.commitText(Layouts.pointDesigns[idx].open, 1)
                    mode = 0
                    refresh()
                }
            }
            KeyType.POINT_CLOSE -> {
                if (activePoint >= 0) {
                    ic?.commitText(Layouts.pointDesigns[activePoint].close, 1)
                    activePoint = -1
                }
                mode = 0
                refresh()
            }
            KeyType.STYLE -> {
                fancyStyle = (text.toIntOrNull() ?: 0).coerceIn(0, TextStyles.count - 1)
                Prefs.setInt(this, "text_style", fancyStyle)
                styleCounter = 0
                mode = 0
                refresh()
            }
            KeyType.STYLE_PAGE -> {
                val pages = (TextStyles.count + 5) / 6
                stylePage = (stylePage + (text.toIntOrNull() ?: 0)).coerceIn(0, pages - 1)
                refresh()
            }
            KeyType.LANG_SET -> {
                lang = (text.toIntOrNull() ?: 0).coerceIn(0, 2)
                Prefs.setLang(this, lang)
                translateDir = if (lang == 2) 0 else 1
                Prefs.setInt(this, "translate_dir", translateDir)
                justInserted = ""
                shiftState = 0
                mode = 0
                refresh()
            }
            KeyType.NONE -> { /* empty clipboard message */ }
        }
        if (key.type != KeyType.NONE) justInserted = if (key.type == KeyType.CHAR || key.type == KeyType.SPACE || key.type == KeyType.BACKSPACE) "" else justInserted
        scheduleUpdate()
    }
}
