package com.ziarmal.keyboard

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface

/** One keyboard design: gradient background + key colours. */
data class KbTheme(
    val name: String,
    val bgTop: Int, val bgBottom: Int,
    val keyBg: Int, val keyText: Int,
    val specialBg: Int, val specialText: Int,
    val accent: Int,
    val category: String = "رنګین",   // New / Hot / Simple / رنګین (v7 gallery)
    /** v9: procedural black-fur background + cream fluffy keys + gold. */
    val furry: Boolean = false
)

object Themes {
    private fun c(hex: String) = Color.parseColor(hex)
    val all: List<KbTheme> = listOf(
        KbTheme("سپین عادي", c("#F2F3F5"), c("#E4E6EA"), c("#FFFFFF"), c("#111827"), c("#E8EAED"), c("#374151"), c("#2563EB"), "Simple"),
        KbTheme("نیلي شپه", c("#141E46"), c("#0B1026"), c("#232F63"), c("#FFFFFF"), c("#1A2450"), c("#FFD166"), c("#FFD166"), "Hot"),
        KbTheme("زرین تور", c("#1C1C22"), c("#0A0A0E"), c("#2B2B33"), c("#FFE9A8"), c("#3A2E12"), c("#FFD166"), c("#FFD166"), "Hot"),
        KbTheme("شین باغ", c("#0E3B2E"), c("#06231B"), c("#175C46"), c("#FFFFFF"), c("#0C2E23"), c("#A7F3D0"), c("#34D399")),
        KbTheme("سور ګلاب", c("#5B1230"), c("#2E0818"), c("#7E1B42"), c("#FFFFFF"), c("#47102A"), c("#FFC2D4"), c("#FB7185")),
        KbTheme("بنفش خوب", c("#3B1D6E"), c("#1D0B3D"), c("#512A8F"), c("#FFFFFF"), c("#2E1760"), c("#DDD6FE"), c("#A78BFA")),
        KbTheme("نارنجي لمر", c("#7C2D12"), c("#431407"), c("#9A3412"), c("#FFF7ED"), c("#5F2109"), c("#FED7AA"), c("#FB923C")),
        KbTheme("سمندر", c("#0C4A6E"), c("#082F49"), c("#0369A1"), c("#FFFFFF"), c("#0A3A5C"), c("#BAE6FD"), c("#38BDF8")),
        KbTheme("ګلابي", c("#831843"), c("#500724"), c("#9D174D"), c("#FFF1F2"), c("#6D1239"), c("#FBCFE8"), c("#F472B6"), "Hot"),
        KbTheme("تور کاربن", c("#27272A"), c("#09090B"), c("#3F3F46"), c("#FAFAFA"), c("#18181B"), c("#A1A1AA"), c("#E4E4E7"), "Hot"),
        KbTheme("اسماني", c("#E0F2FE"), c("#BAE6FD"), c("#FFFFFF"), c("#075985"), c("#E0F2FE"), c("#0369A1"), c("#0284C7"), "Simple"),
        KbTheme("قهوه يي", c("#3E2723"), c("#211310"), c("#5D4037"), c("#FFF3E0"), c("#2E1B16"), c("#FFCCBC"), c("#FFAB91")),
        KbTheme("فیروزي", c("#134E4A"), c("#042F2E"), c("#0F766E"), c("#FFFFFF"), c("#0B3B38"), c("#99F6E4"), c("#2DD4BF")),
        KbTheme("انګور", c("#4A044E"), c("#2A0230"), c("#701A75"), c("#FDF4FF"), c("#3B053F"), c("#F5D0FE"), c("#E879F9")),
        KbTheme("ژیړ لمر", c("#713F12"), c("#422006"), c("#A16207"), c("#FEFCE8"), c("#57330D"), c("#FDE68A"), c("#FACC15")),
        KbTheme("سور اور", c("#7F1D1D"), c("#450A0A"), c("#991B1B"), c("#FEF2F2"), c("#5F1414"), c("#FECACA"), c("#F87171")),
        KbTheme("شین اسمان", c("#164E63"), c("#083344"), c("#155E75"), c("#ECFEFF"), c("#0E3D4D"), c("#A5F3FC"), c("#22D3EE")),
        KbTheme("خړ سپین", c("#334155"), c("#0F172A"), c("#475569"), c("#F8FAFC"), c("#1E293B"), c("#CBD5E1"), c("#94A3B8")),
        KbTheme("زرین سپین", c("#FFFBEB"), c("#FEF3C7"), c("#FFFFFF"), c("#78350F"), c("#FDE68A"), c("#92400E"), c("#D97706"), "Simple"),
        KbTheme("شین زرین", c("#052E16"), c("#02120A"), c("#14532D"), c("#FEF9C3"), c("#052E16"), c("#FACC15"), c("#FACC15"), "Hot"),
        KbTheme("نیلي زرین", c("#172554"), c("#020617"), c("#1E3A8A"), c("#FFFFFF"), c("#172554"), c("#FACC15"), c("#F59E0B"), "Hot"),
        KbTheme("تور سور", c("#180404"), c("#000000"), c("#450A0A"), c("#FEE2E2"), c("#7F1D1D"), c("#FCA5A5"), c("#EF4444")),
        KbTheme("بنفش زرین", c("#2E1065"), c("#12042E"), c("#4C1D95"), c("#FFFFFF"), c("#2E1065"), c("#FDE68A"), c("#F59E0B"), "Hot"),
        KbTheme("سمندري شین", c("#022C22"), c("#011511"), c("#065F46"), c("#ECFDF5"), c("#022C22"), c("#6EE7B7"), c("#10B981")),
        KbTheme("ګلاب سپین", c("#FFF1F2"), c("#FFE4E6"), c("#FFFFFF"), c("#881337"), c("#FECDD3"), c("#9F1239"), c("#E11D48"), "Simple"),
        KbTheme("اسمان زرین", c("#0C4A6E"), c("#082F49"), c("#075985"), c("#FFFFFF"), c("#0C4A6E"), c("#FDE68A"), c("#FBBF24")),
        KbTheme("قهوه زرین", c("#292524"), c("#0C0A09"), c("#44403C"), c("#FEF3C7"), c("#292524"), c("#FACC15"), c("#EAB308")),
        KbTheme("شین اسمان سپین", c("#ECFEFF"), c("#CFFAFE"), c("#FFFFFF"), c("#164E63"), c("#A5F3FC"), c("#155E75"), c("#0891B2"), "Simple"),
        KbTheme("تور بنفش", c("#1E1B4B"), c("#090716"), c("#312E81"), c("#EEF2FF"), c("#1E1B4B"), c("#C7D2FE"), c("#818CF8")),
        KbTheme("نارنجي تور", c("#1C0A00"), c("#000000"), c("#431407"), c("#FFEDD5"), c("#7C2D12"), c("#FDBA74"), c("#F97316")),
        KbTheme("ګلابي پاسټل", c("#FCE7F3"), c("#F9A8D4"), c("#FFFFFF"), c("#831843"), c("#FBCFE8"), c("#9D174D"), c("#EC4899"), "New"),
        KbTheme("بنفش پاسټل", c("#EDE9FE"), c("#C4B5FD"), c("#FFFFFF"), c("#4C1D95"), c("#DDD6FE"), c("#6D28D9"), c("#8B5CF6"), "New"),
        KbTheme("اسماني پاسټل", c("#E0F2FE"), c("#7DD3FC"), c("#FFFFFF"), c("#075985"), c("#BAE6FD"), c("#0369A1"), c("#0EA5E9"), "New"),
        KbTheme("شین پاسټل", c("#DCFCE7"), c("#86EFAC"), c("#FFFFFF"), c("#14532D"), c("#BBF7D0"), c("#15803D"), c("#22C55E"), "New"),
        KbTheme("ژیړ پاسټل", c("#FEF9C3"), c("#FDE68A"), c("#FFFFFF"), c("#713F12"), c("#FEF08A"), c("#A16207"), c("#EAB308"), "New"),
        KbTheme("نارنجي پاسټل", c("#FFEDD5"), c("#FDBA74"), c("#FFFFFF"), c("#7C2D12"), c("#FED7AA"), c("#C2410C"), c("#F97316"), "New"),
        KbTheme("فیروزي پاسټل", c("#CCFBF1"), c("#5EEAD4"), c("#FFFFFF"), c("#134E4A"), c("#99F6E4"), c("#0F766E"), c("#14B8A6"), "New"),
        KbTheme("ګلاب او بنفش", c("#F5D0FE"), c("#A5B4FC"), c("#FFFFFF"), c("#581C87"), c("#E9D5FF"), c("#7E22CE"), c("#A855F7"), "Hot"),
        KbTheme("لمر خاته", c("#FDE68A"), c("#FDA4AF"), c("#FFF7ED"), c("#7F1D1D"), c("#FECDD3"), c("#BE123C"), c("#F43F5E"), "Hot"),
        KbTheme("سمندر پاسټل", c("#CFFAFE"), c("#67E8F9"), c("#FFFFFF"), c("#164E63"), c("#A5F3FC"), c("#0E7490"), c("#06B6D4"), "New"),
        KbTheme("شنه چمن", c("#ECFCCB"), c("#BEF264"), c("#FFFFFF"), c("#365314"), c("#D9F99D"), c("#4D7C0F"), c("#84CC16"), "New"),
        KbTheme("لیلا پاسټل", c("#FAE8FF"), c("#E879F9"), c("#FFFFFF"), c("#701A75"), c("#F5D0FE"), c("#A21CAF"), c("#D946EF"), "New"),
        KbTheme("نیلي ګلابي", c("#DBEAFE"), c("#FBCFE8"), c("#FFFFFF"), c("#1E3A8A"), c("#BFDBFE"), c("#1D4ED8"), c("#3B82F6"), "Hot"),
        KbTheme("زرین پاسټل", c("#FEF3C7"), c("#FCD34D"), c("#FFFFFF"), c("#78350F"), c("#FDE68A"), c("#B45309"), c("#F59E0B"), "New"),
        KbTheme("سور پاسټل", c("#FEE2E2"), c("#FCA5A5"), c("#FFFFFF"), c("#7F1D1D"), c("#FECACA"), c("#B91C1C"), c("#EF4444"), "New"),
        KbTheme("خړ پاسټل", c("#F1F5F9"), c("#CBD5E1"), c("#FFFFFF"), c("#1E293B"), c("#E2E8F0"), c("#475569"), c("#64748B"), "Simple"),
        KbTheme("کریم", c("#FFFBEB"), c("#FDE68A"), c("#FFFFFF"), c("#78350F"), c("#FEF3C7"), c("#92400E"), c("#D97706"), "Simple"),
        KbTheme("سپین ګلابي", c("#FFF1F2"), c("#FECDD3"), c("#FFFFFF"), c("#881337"), c("#FFE4E6"), c("#E11D48"), c("#FB7185"), "Simple"),
        KbTheme("سپین اسماني", c("#F0F9FF"), c("#BAE6FD"), c("#FFFFFF"), c("#0C4A6E"), c("#E0F2FE"), c("#0284C7"), c("#38BDF8"), "Simple"),
        KbTheme("سپین شین", c("#F0FDF4"), c("#BBF7D0"), c("#FFFFFF"), c("#14532D"), c("#DCFCE7"), c("#16A34A"), c("#4ADE80"), "Simple"),
        KbTheme("رینبو", c("#FBCFE8"), c("#A7F3D0"), c("#FFFFFF"), c("#312E81"), c("#E0E7FF"), c("#4338CA"), c("#6366F1"), "Hot"),
        KbTheme("ماښام پاسټل", c("#E0E7FF"), c("#F9A8D4"), c("#FFFFFF"), c("#3730A3"), c("#C7D2FE"), c("#4F46E5"), c("#818CF8"), "New"),
        KbTheme("شاتو پاسټل", c("#FEF3C7"), c("#FCA5A5"), c("#FFF7ED"), c("#7C2D12"), c("#FED7AA"), c("#EA580C"), c("#FB923C"), "New"),
        KbTheme("یخ پاسټل", c("#ECFEFF"), c("#A5F3FC"), c("#FFFFFF"), c("#155E75"), c("#CFFAFE"), c("#0891B2"), c("#22D3EE"), "New"),
        // v9 (Mohammad's screenshot 2026-12-26): own procedural design —
        // black furry background, cream/beige fluffy rounded keys, gold accents.
        KbTheme("تور وړین زرین", c("#17110D"), c("#050403"), c("#F6E7CC"), c("#160E07"), c("#F6E7CC"), c("#160E07"), c("#C99700"), "New", furry = true)
    )

    val categories = listOf("ټول", "New", "Hot", "Simple", "رنګین")
}

/** One bundled free-license font (Google Fonts, OFL/Apache). */
data class KbFont(val name: String, val file: String)

object Fonts {
    val all: List<KbFont> = listOf(
        KbFont("عادي — Noto Sans Arabic", "noto_sans_arabic.ttf"),
        KbFont("Noto Naskh Arabic", "noto_naskh_arabic.ttf"),
        KbFont("Noto Nastaliq Urdu", "noto_nastaliq_urdu.ttf"),
        KbFont("Noto Kufi Arabic", "noto_kufi_arabic.ttf"),
        KbFont("Amiri", "amiri.ttf"),
        KbFont("Amiri Bold", "amiri_bold.ttf"),
        KbFont("Scheherazade", "scheherazade.ttf"),
        KbFont("Vazirmatn", "vazirmatn.ttf"),
        KbFont("Cairo", "cairo.ttf"),
        KbFont("Tajawal", "tajawal.ttf"),
        KbFont("Tajawal Bold", "tajawal_bold.ttf"),
        KbFont("Almarai", "almarai.ttf"),
        KbFont("Almarai Bold", "almarai_bold.ttf"),
        KbFont("El Messiri", "el_messiri.ttf"),
        KbFont("Markazi", "markazi.ttf"),
        KbFont("Harmattan", "harmattan.ttf"),
        KbFont("Gulzar Nastaliq", "gulzar.ttf"),
        KbFont("Mada", "mada.ttf"),
        KbFont("Changa", "changa.ttf"),
        KbFont("Lemonada", "lemonada.ttf"),
        KbFont("Mirza", "mirza.ttf"),
        KbFont("Rakkas", "rakkas.ttf"),
        KbFont("Reem Kufi", "reem_kufi.ttf"),
        KbFont("Aref Ruqaa", "aref_ruqaa.ttf"),
        KbFont("Lalezar", "lalezar.ttf"),
        KbFont("Jomhuria", "jomhuria.ttf"),
        KbFont("Lateef", "lateef.ttf"),
        KbFont("Rubik", "rubik.ttf"),
        KbFont("Poppins", "poppins.ttf"),
        KbFont("Poppins SemiBold", "poppins_semibold.ttf"),
        KbFont("Montserrat", "montserrat.ttf"),
        KbFont("Nunito", "nunito.ttf"),
        KbFont("Quicksand", "quicksand.ttf"),
        KbFont("Comfortaa", "comfortaa.ttf"),
        KbFont("Oswald", "oswald.ttf"),
        KbFont("Lato", "lato.ttf"),
        KbFont("Pacifico", "pacifico.ttf"),
        KbFont("Lobster", "lobster.ttf"),
        KbFont("Dancing Script", "dancing_script.ttf"),
        KbFont("Playfair", "playfair.ttf"),
        KbFont("Katibeh", "katibeh.ttf"),
        KbFont("IBM Plex Sans Arabic", "ibm_plex_sans_arabic.ttf"),
        KbFont("IBM Plex Sans Arabic 700", "ibm_plex_sans_arabic_700.ttf"),
        KbFont("Noto Naskh Arabic 700", "noto_naskh_arabic_700.ttf"),
        KbFont("Amiri Quran", "amiri_quran.ttf"),
        KbFont("Scheherazade New 700", "scheherazade_new_700.ttf"),
        KbFont("Cairo 700", "cairo_700.ttf"),
        KbFont("Cairo 900", "cairo_900.ttf"),
        KbFont("Almarai 800", "almarai_800.ttf"),
        KbFont("Tajawal 500", "tajawal_500.ttf"),
        KbFont("Tajawal 900", "tajawal_900.ttf"),
        KbFont("Vazirmatn 700", "vazirmatn_700.ttf"),
        KbFont("Vazirmatn 900", "vazirmatn_900.ttf"),
        KbFont("Changa 700", "changa_700.ttf"),
        KbFont("El Messiri 700", "el_messiri_700.ttf"),
        KbFont("Mirza 700", "mirza_700.ttf"),
        KbFont("Markazi Text 700", "markazi_text_700.ttf"),
        KbFont("Harmattan 700", "harmattan_700.ttf"),
        KbFont("Lateef 700", "lateef_700.ttf"),
        KbFont("Aref Ruqaa 700", "aref_ruqaa_700.ttf"),
        KbFont("Reem Kufi 700", "reem_kufi_700.ttf"),
        KbFont("Mada 700", "mada_700.ttf"),
        KbFont("Lemonada 700", "lemonada_700.ttf"),
        KbFont("Noto Kufi Arabic 700", "noto_kufi_arabic_700.ttf"),
        KbFont("Noto Sans Arabic 700", "noto_sans_arabic_700.ttf"),
        KbFont("Rubik 700", "rubik_700.ttf"),
        KbFont("Inter", "inter.ttf"),
        KbFont("Inter 700", "inter_700.ttf"),
        KbFont("Roboto", "roboto.ttf"),
        KbFont("Roboto 700", "roboto_700.ttf"),
        KbFont("Open Sans", "open_sans.ttf"),
        KbFont("Raleway 700", "raleway_700.ttf"),
        KbFont("Work Sans 600", "work_sans_600.ttf"),
        KbFont("Manrope 700", "manrope_700.ttf"),
        KbFont("DM Sans 700", "dm_sans_700.ttf"),
        KbFont("Outfit 700", "outfit_700.ttf"),
        KbFont("Sora 700", "sora_700.ttf"),
        KbFont("Space Grotesk 700", "space_grotesk_700.ttf"),
        KbFont("Bebas Neue", "bebas_neue.ttf"),
        KbFont("Anton", "anton.ttf"),
        KbFont("Archivo 700", "archivo_700.ttf"),
        KbFont("Mulish 700", "mulish_700.ttf"),
        KbFont("Fira Sans 600", "fira_sans_600.ttf"),
        KbFont("Ubuntu 700", "ubuntu_700.ttf"),
        KbFont("Exo 2 700", "exo_2_700.ttf"),
        KbFont("Cabin 700", "cabin_700.ttf"),
        KbFont("Heebo 700", "heebo_700.ttf"),
        KbFont("Jost 600", "jost_600.ttf"),
        KbFont("Lexend 600", "lexend_600.ttf"),
        KbFont("Bitter 700", "bitter_700.ttf"),
        KbFont("Merriweather 700", "merriweather_700.ttf"),
        KbFont("Lora 600", "lora_600.ttf"),
        KbFont("Abril Fatface", "abril_fatface.ttf"),
        KbFont("Righteous", "righteous.ttf"),
        KbFont("Orbitron 700", "orbitron_700.ttf"),
        KbFont("Audiowide", "audiowide.ttf"),
        KbFont("Caveat 700", "caveat_700.ttf"),
        KbFont("Amatic SC 700", "amatic_sc_700.ttf"),
        KbFont("Great Vibes", "great_vibes.ttf"),
        KbFont("Satisfy", "satisfy.ttf"),
        KbFont("Kaushan Script", "kaushan_script.ttf"),
        KbFont("Permanent Marker", "permanent_marker.ttf"),
        KbFont("Indie Flower", "indie_flower.ttf")
    )

    private val cache = HashMap<String, Typeface>()
    fun load(ctx: Context, index: Int): Typeface {
        val f = all.getOrElse(index) { all[0] }
        cache[f.file]?.let { return it }
        val tf = try {
            Typeface.createFromAsset(ctx.assets, "fonts/" + f.file)
        } catch (e: Exception) {
            Typeface.DEFAULT
        }
        cache[f.file] = tf
        return tf
    }
}

object Prefs {
    private const val NAME = "ziarmal_kb"
    fun theme(ctx: Context): Int =
        ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE).getInt("theme", 0)
            .coerceIn(0, Themes.all.size - 1)
    fun font(ctx: Context): Int =
        ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE).getInt("font", 0)
            .coerceIn(0, Fonts.all.size - 1)
    fun lang(ctx: Context): Int =
        ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE).getInt("lang", 0).coerceIn(0, 2)
    fun setTheme(ctx: Context, v: Int) =
        ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE).edit().putInt("theme", v).apply()
    fun setFont(ctx: Context, v: Int) =
        ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE).edit().putInt("font", v).apply()
    fun setLang(ctx: Context, v: Int) =
        ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE).edit().putInt("lang", v).apply()

    /** v5: letters must look normal/plain (Mohammad's screenshot).
     *  One-time reset to the clean white theme + plain font + plain text
     *  style; fancy themes/fonts/styles stay available in settings and
     *  this never overrides a later choice again. */
    fun ensurePlainV5(ctx: Context) {
        val sp = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)
        if (!sp.getBoolean("plain_v5", false)) {
            sp.edit().putInt("theme", 0).putInt("font", 0)
                .putInt("text_style", 0).putBoolean("plain_v5", true).apply()
        }
    }

    /** v9: Mohammad asked for the black furry / cream / gold design, so
     *  select it once on upgrade; later choices are never overridden. */
    fun ensureFurryV9(ctx: Context) {
        val sp = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)
        if (!sp.getBoolean("furry_v9", false)) {
            val idx = Themes.all.indexOfFirst { it.furry }.coerceAtLeast(0)
            sp.edit().putInt("theme", idx).putBoolean("furry_v9", true).apply()
        }
    }

    /** v11 (Mohammad: slow, colour keeps changing, offline translation
     *  not working): lock the velvet design on once, translator on,
     *  clear bold letter font, plain text style. Later choices in
     *  settings are never overridden again. */
    fun ensureVelvetV11(ctx: Context) {
        val sp = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)
        if (!sp.getBoolean("velvet_v11", false)) {
            val idx = Themes.all.indexOfFirst { it.furry }.coerceAtLeast(0)
            val bold = Fonts.all.indexOfFirst { it.file == "noto_sans_arabic_700.ttf" }
                .coerceAtLeast(0)
            sp.edit().putInt("theme", idx).putInt("font", bold)
                .putInt("text_style", 0).putBoolean("translate_on", true)
                .putBoolean("velvet_v11", true).apply()
        }
    }

    private fun sp(ctx: Context) = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)
    fun bool(ctx: Context, key: String, def: Boolean) = sp(ctx).getBoolean(key, def)
    fun setBool(ctx: Context, key: String, v: Boolean) = sp(ctx).edit().putBoolean(key, v).apply()
    fun int(ctx: Context, key: String, def: Int) = sp(ctx).getInt(key, def)
    fun setInt(ctx: Context, key: String, v: Int) = sp(ctx).edit().putInt(key, v).apply()
    // Clipboard history + learned words: stored only on this phone.
    fun clips(ctx: Context): List<String> =
        sp(ctx).getString("clips", "")!!.split("\u0001").filter { it.isNotEmpty() }
    fun saveClip(ctx: Context, text: String) {
        val t = text.trim()
        if (t.isEmpty() || t.length > 2000) return
        val list = (listOf(t) + clips(ctx).filter { it != t }).take(20)
        sp(ctx).edit().putString("clips", list.joinToString("\u0001")).apply()
    }
    fun clearClips(ctx: Context) = sp(ctx).edit().remove("clips").apply()
    fun learned(ctx: Context): Map<String, Int> =
        sp(ctx).getString("learned", "")!!.split("\n").filter { it.contains("|") }
            .associate { it.substringBeforeLast("|") to (it.substringAfterLast("|").toIntOrNull() ?: 1) }
    fun learn(ctx: Context, word: String) {
        if (word.length < 2) return
        val m = learned(ctx).toMutableMap()
        m[word] = (m[word] ?: 0) + 1
        val top = m.entries.sortedByDescending { it.value }.take(200)
        sp(ctx).edit().putString("learned", top.joinToString("\n") { it.key + "|" + it.value }).apply()
    }
}
