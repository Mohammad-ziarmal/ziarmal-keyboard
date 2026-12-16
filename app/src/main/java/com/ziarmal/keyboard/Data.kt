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
    val accent: Int
)

object Themes {
    private fun c(hex: String) = Color.parseColor(hex)
    val all: List<KbTheme> = listOf(
        KbTheme("نیلي شپه", c("#141E46"), c("#0B1026"), c("#232F63"), c("#FFFFFF"), c("#1A2450"), c("#FFD166"), c("#FFD166")),
        KbTheme("زرین تور", c("#1C1C22"), c("#0A0A0E"), c("#2B2B33"), c("#FFE9A8"), c("#3A2E12"), c("#FFD166"), c("#FFD166")),
        KbTheme("شین باغ", c("#0E3B2E"), c("#06231B"), c("#175C46"), c("#FFFFFF"), c("#0C2E23"), c("#A7F3D0"), c("#34D399")),
        KbTheme("سور ګلاب", c("#5B1230"), c("#2E0818"), c("#7E1B42"), c("#FFFFFF"), c("#47102A"), c("#FFC2D4"), c("#FB7185")),
        KbTheme("بنفش خوب", c("#3B1D6E"), c("#1D0B3D"), c("#512A8F"), c("#FFFFFF"), c("#2E1760"), c("#DDD6FE"), c("#A78BFA")),
        KbTheme("نارنجي لمر", c("#7C2D12"), c("#431407"), c("#9A3412"), c("#FFF7ED"), c("#5F2109"), c("#FED7AA"), c("#FB923C")),
        KbTheme("سمندر", c("#0C4A6E"), c("#082F49"), c("#0369A1"), c("#FFFFFF"), c("#0A3A5C"), c("#BAE6FD"), c("#38BDF8")),
        KbTheme("ګلابي", c("#831843"), c("#500724"), c("#9D174D"), c("#FFF1F2"), c("#6D1239"), c("#FBCFE8"), c("#F472B6")),
        KbTheme("تور کاربن", c("#27272A"), c("#09090B"), c("#3F3F46"), c("#FAFAFA"), c("#18181B"), c("#A1A1AA"), c("#E4E4E7")),
        KbTheme("سپین ورځ", c("#F8FAFC"), c("#E2E8F0"), c("#FFFFFF"), c("#0F172A"), c("#E2E8F0"), c("#334155"), c("#2563EB")),
        KbTheme("اسماني", c("#E0F2FE"), c("#BAE6FD"), c("#FFFFFF"), c("#075985"), c("#E0F2FE"), c("#0369A1"), c("#0284C7")),
        KbTheme("قهوه يي", c("#3E2723"), c("#211310"), c("#5D4037"), c("#FFF3E0"), c("#2E1B16"), c("#FFCCBC"), c("#FFAB91")),
        KbTheme("فیروزي", c("#134E4A"), c("#042F2E"), c("#0F766E"), c("#FFFFFF"), c("#0B3B38"), c("#99F6E4"), c("#2DD4BF")),
        KbTheme("انګور", c("#4A044E"), c("#2A0230"), c("#701A75"), c("#FDF4FF"), c("#3B053F"), c("#F5D0FE"), c("#E879F9")),
        KbTheme("ژیړ لمر", c("#713F12"), c("#422006"), c("#A16207"), c("#FEFCE8"), c("#57330D"), c("#FDE68A"), c("#FACC15")),
        KbTheme("سور اور", c("#7F1D1D"), c("#450A0A"), c("#991B1B"), c("#FEF2F2"), c("#5F1414"), c("#FECACA"), c("#F87171")),
        KbTheme("شین اسمان", c("#164E63"), c("#083344"), c("#155E75"), c("#ECFEFF"), c("#0E3D4D"), c("#A5F3FC"), c("#22D3EE")),
        KbTheme("خړ سپین", c("#334155"), c("#0F172A"), c("#475569"), c("#F8FAFC"), c("#1E293B"), c("#CBD5E1"), c("#94A3B8"))
    )
}

/** One bundled free-license font (Google Fonts, OFL/Apache). */
data class KbFont(val name: String, val file: String)

object Fonts {
    val all: List<KbFont> = listOf(
        KbFont("Noto Naskh Arabic", "noto_naskh_arabic.ttf"),
        KbFont("Noto Nastaliq Urdu", "noto_nastaliq_urdu.ttf"),
        KbFont("Noto Sans Arabic", "noto_sans_arabic.ttf"),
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
        KbFont("Playfair", "playfair.ttf")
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
}
