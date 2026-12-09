package com.applaunch.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * 单个明暗模式下的完整配色。
 * bg* 为背景渐变三段色，card/cardAlt 为卡片主/次色，primary 为主色/强调色。
 */
data class PaletteColors(
    val bgStart: Color,
    val bgMid: Color,
    val bgEnd: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val card: Color,
    val cardAlt: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val outline: Color,
    val outlineVariant: Color
)

/** 一套可切换的配色方案（含浅色与深色两套），category 用于设置子菜单分组 */
data class OceanPalette(
    val id: String,
    val name: String,
    val light: PaletteColors,
    val dark: PaletteColors,
    val category: String = "海洋系列"
)

/**
 * 内置配色方案库。
 * 海洋系列颜色参考 Material 3 色彩系统、Ocean Trench / Deep Ocean / Tropical Waters；
 * 其余系列覆盖自然、暖色与中性色。深色模式统一遵循「极深底 + 亮主色」保证对比度。
 */
object OceanPalettes {

    const val DEFAULT_ID = "deep_sea"

    /** 1. 深海沉静（默认）：极深藏青 + 天蓝 + 青绿点缀，层级完整 */
    private val DeepSea = OceanPalette(
        id = "deep_sea",
        name = "深海沉静",
        light = PaletteColors(
            bgStart = Color(0xFFE8F4F8), bgMid = Color(0xFFDCEEF5), bgEnd = Color(0xFFD6EAF2),
            primary = Color(0xFF0B6E99), onPrimary = Color.White,
            primaryContainer = Color(0xFFC8E6F2), onPrimaryContainer = Color(0xFF083E59),
            card = Color(0xFFFFFFFF), cardAlt = Color(0xFFEAF3F7),
            textPrimary = Color(0xFF0A2536), textSecondary = Color(0xFF54788C),
            outline = Color(0xFFA8CCDD), outlineVariant = Color(0xFFD5E8F0)
        ),
        dark = PaletteColors(
            bgStart = Color(0xFF0D1B2A), bgMid = Color(0xFF10263A), bgEnd = Color(0xFF123049),
            primary = Color(0xFF3FA9D9), onPrimary = Color(0xFF062431),
            primaryContainer = Color(0xFF17435C), onPrimaryContainer = Color(0xFFBFE6F7),
            card = Color(0xFF13273B), cardAlt = Color(0xFF1A354C),
            textPrimary = Color(0xFFDCEBFF), textSecondary = Color(0xFF8FB3CC),
            outline = Color(0xFF1E3A55), outlineVariant = Color(0xFF16314A)
        )
    )

    /** 2. 深渊四色：Navy / Cobalt / Ocean Blue / Ice Blue，层次分明 */
    private val OceanTrench = OceanPalette(
        id = "ocean_trench",
        name = "深渊四色",
        light = PaletteColors(
            bgStart = Color(0xFFEEF8FC), bgMid = Color(0xFFD6F1FF), bgEnd = Color(0xFFCCF5FF),
            primary = Color(0xFF006A92), onPrimary = Color.White,
            primaryContainer = Color(0xFFCCE1FF), onPrimaryContainer = Color(0xFF002A66),
            card = Color(0xFFFFFFFF), cardAlt = Color(0xFFE8F4FC),
            textPrimary = Color(0xFF001B3E), textSecondary = Color(0xFF4A6B8A),
            outline = Color(0xFF99C3FF), outlineVariant = Color(0xFFCCE1FF)
        ),
        dark = PaletteColors(
            bgStart = Color(0xFF0A1A4A), bgMid = Color(0xFF0D2757), bgEnd = Color(0xFF10306B),
            primary = Color(0xFF009DC4), onPrimary = Color(0xFF00141F),
            primaryContainer = Color(0xFF004099), onPrimaryContainer = Color(0xFFCCF5FF),
            card = Color(0xFF0D2A6B), cardAlt = Color(0xFF12357F),
            textPrimary = Color(0xFFD6F1FF), textSecondary = Color(0xFF8FBBD6),
            outline = Color(0xFF004099), outlineVariant = Color(0xFF00336B)
        )
    )

    /** 3. 北欧极简：冷蓝 + 冰白，克制专业，贴近 One UI 原生 */
    private val Nordic = OceanPalette(
        id = "nordic",
        name = "北欧极简",
        light = PaletteColors(
            bgStart = Color(0xFFE1E9F0), bgMid = Color(0xFFEDF2F7), bgEnd = Color(0xFFF8FAFC),
            primary = Color(0xFF04395E), onPrimary = Color.White,
            primaryContainer = Color(0xFFD4E4F0), onPrimaryContainer = Color(0xFF02243D),
            card = Color(0xFFFFFFFF), cardAlt = Color(0xFFEEF3F8),
            textPrimary = Color(0xFF0B2239), textSecondary = Color(0xFF5A7590),
            outline = Color(0xFFB4C9D9), outlineVariant = Color(0xFFDCE7F0)
        ),
        dark = PaletteColors(
            bgStart = Color(0xFF0A1926), bgMid = Color(0xFF0F2333), bgEnd = Color(0xFF142C3F),
            primary = Color(0xFF6BAFD6), onPrimary = Color(0xFF04202F),
            primaryContainer = Color(0xFF1C4A6B), onPrimaryContainer = Color(0xFFD6EAF7),
            card = Color(0xFF12293A), cardAlt = Color(0xFF193448),
            textPrimary = Color(0xFFE1E9F0), textSecondary = Color(0xFF93AEC2),
            outline = Color(0xFF1E3A55), outlineVariant = Color(0xFF162E42)
        )
    )

    /** 4. 热带浅海：明亮通透的青蓝渐变，清新有活力 */
    private val Tropical = OceanPalette(
        id = "tropical",
        name = "热带浅海",
        light = PaletteColors(
            bgStart = Color(0xFFDEF3F6), bgMid = Color(0xFFC4E8EE), bgEnd = Color(0xFFA2EEF2),
            primary = Color(0xFF006992), onPrimary = Color.White,
            primaryContainer = Color(0xFFB8E4EC), onPrimaryContainer = Color(0xFF004558),
            card = Color(0xFFFFFFFF), cardAlt = Color(0xFFE8F6F8),
            textPrimary = Color(0xFF052E38), textSecondary = Color(0xFF4B7C86),
            outline = Color(0xFF8FD3DA), outlineVariant = Color(0xFFC4E8EE)
        ),
        dark = PaletteColors(
            bgStart = Color(0xFF062C3A), bgMid = Color(0xFF083845), bgEnd = Color(0xFF0A4450),
            primary = Color(0xFF51ACC2), onPrimary = Color(0xFF04252E),
            primaryContainer = Color(0xFF1A6276), onPrimaryContainer = Color(0xFFD6F4F8),
            card = Color(0xFF0C3946), cardAlt = Color(0xFF114754),
            textPrimary = Color(0xFFDEF3F6), textSecondary = Color(0xFF8FBDC6),
            outline = Color(0xFF1A6276), outlineVariant = Color(0xFF124A58)
        )
    )

    /** 5. 珊瑚海岸：暖沙底 + 海蓝主色，冷暖平衡 */
    private val CoralCoast = OceanPalette(
        id = "coral_coast",
        name = "珊瑚海岸",
        light = PaletteColors(
            bgStart = Color(0xFFFDF3EC), bgMid = Color(0xFFF8E8DC), bgEnd = Color(0xFFF2DFD2),
            primary = Color(0xFF115D81), onPrimary = Color.White,
            primaryContainer = Color(0xFFD6E8F0), onPrimaryContainer = Color(0xFF083B54),
            card = Color(0xFFFFFFFF), cardAlt = Color(0xFFFBF0E8),
            textPrimary = Color(0xFF2C2118), textSecondary = Color(0xFF7A6455),
            outline = Color(0xFFE0C4B0), outlineVariant = Color(0xFFF0DFD2)
        ),
        dark = PaletteColors(
            bgStart = Color(0xFF1A1614), bgMid = Color(0xFF24201C), bgEnd = Color(0xFF2E2824),
            primary = Color(0xFF50B0C8), onPrimary = Color(0xFF062A33),
            primaryContainer = Color(0xFF1A5064), onPrimaryContainer = Color(0xFFDFF3F6),
            card = Color(0xFF2A2420), cardAlt = Color(0xFF342D28),
            textPrimary = Color(0xFFF0EBD8), textSecondary = Color(0xFFB8A898),
            outline = Color(0xFF4A4038), outlineVariant = Color(0xFF3A312A)
        )
    )

    /** 6. 经典海洋：1.0.17 沿用至今的原配色 */
    private val Classic = OceanPalette(
        id = "classic",
        name = "经典海洋",
        light = PaletteColors(
            bgStart = Color(0xFFE0F4FA), bgMid = Color(0xFFE8F3FD), bgEnd = Color(0xFFE6F7F2),
            primary = Color(0xFF0277BD), onPrimary = Color.White,
            primaryContainer = Color(0xFFD1ECF9), onPrimaryContainer = Color(0xFF0277BD),
            card = Color(0xFFFFFFFF), cardAlt = Color(0xFFEAF4FA),
            textPrimary = Color(0xFF0A2A3A), textSecondary = Color(0xFF5A7A8A),
            outline = Color(0xFFB9D5E4), outlineVariant = Color(0xFFDDEEF6)
        ),
        dark = PaletteColors(
            bgStart = Color(0xFF0A1F35), bgMid = Color(0xFF0C2540), bgEnd = Color(0xFF0E2A44),
            primary = Color(0xFF4FC3F7), onPrimary = Color(0xFF191B1F),
            primaryContainer = Color(0xFF2C3A4F), onPrimaryContainer = Color(0xFF4FC3F7),
            card = Color(0xFF16314D), cardAlt = Color(0xFF1C3B5A),
            textPrimary = Color(0xFFE4F1FA), textSecondary = Color(0xFF93B2C9),
            outline = Color(0xFF2E5570), outlineVariant = Color(0xFF24435A)
        )
    )

    /** 7. 樱花物语：柔和樱粉 + 玫红主色 */
    private val Sakura = OceanPalette(
        id = "sakura",
        name = "樱花物语",
        category = "自然物语",
        light = PaletteColors(
            bgStart = Color(0xFFFFF1F5), bgMid = Color(0xFFFDE8EF), bgEnd = Color(0xFFFADCE7),
            primary = Color(0xFFC2185B), onPrimary = Color.White,
            primaryContainer = Color(0xFFF8BBD0), onPrimaryContainer = Color(0xFF4A0E28),
            card = Color(0xFFFFFFFF), cardAlt = Color(0xFFFDEEF3),
            textPrimary = Color(0xFF3B1524), textSecondary = Color(0xFF8A6474),
            outline = Color(0xFFE9B6C9), outlineVariant = Color(0xFFF5D6E2)
        ),
        dark = PaletteColors(
            bgStart = Color(0xFF1E1018), bgMid = Color(0xFF2A1622), bgEnd = Color(0xFF341B2B),
            primary = Color(0xFFF48FB1), onPrimary = Color(0xFF3A0D20),
            primaryContainer = Color(0xFF6B2342), onPrimaryContainer = Color(0xFFFFD9E6),
            card = Color(0xFF301B28), cardAlt = Color(0xFF3D2434),
            textPrimary = Color(0xFFFCE7EF), textSecondary = Color(0xFFC79AAB),
            outline = Color(0xFF5E324A), outlineVariant = Color(0xFF422238)
        )
    )

    /** 8. 苔原森林：低饱和苔绿 + 松绿主色 */
    private val Forest = OceanPalette(
        id = "forest",
        name = "苔原森林",
        category = "自然物语",
        light = PaletteColors(
            bgStart = Color(0xFFEDF5EC), bgMid = Color(0xFFE4F0E2), bgEnd = Color(0xFFD8EBD5),
            primary = Color(0xFF2E7D32), onPrimary = Color.White,
            primaryContainer = Color(0xFFC8E6C9), onPrimaryContainer = Color(0xFF0E3B12),
            card = Color(0xFFFFFFFF), cardAlt = Color(0xFFE9F4E7),
            textPrimary = Color(0xFF142B16), textSecondary = Color(0xFF58705A),
            outline = Color(0xFFAECFB0), outlineVariant = Color(0xFFD3E7D2)
        ),
        dark = PaletteColors(
            bgStart = Color(0xFF0C1A10), bgMid = Color(0xFF102418), bgEnd = Color(0xFF152E1E),
            primary = Color(0xFF81C784), onPrimary = Color(0xFF0B2A10),
            primaryContainer = Color(0xFF23512A), onPrimaryContainer = Color(0xFFD2EDD4),
            card = Color(0xFF16291A), cardAlt = Color(0xFF1E3722),
            textPrimary = Color(0xFFE4F2E5), textSecondary = Color(0xFF9BBBA0),
            outline = Color(0xFF2E5234), outlineVariant = Color(0xFF233E28)
        )
    )

    /** 9. 琥珀暮光：暖沙渐变 + 琥珀橙主色 */
    private val Sunset = OceanPalette(
        id = "sunset",
        name = "琥珀暮光",
        category = "自然物语",
        light = PaletteColors(
            bgStart = Color(0xFFFFF4E8), bgMid = Color(0xFFFDEAD5), bgEnd = Color(0xFFF9DEC3),
            primary = Color(0xFFB45309), onPrimary = Color.White,
            primaryContainer = Color(0xFFFFE0B2), onPrimaryContainer = Color(0xFF4A2300),
            card = Color(0xFFFFFFFF), cardAlt = Color(0xFFFFF1E2),
            textPrimary = Color(0xFF33210F), textSecondary = Color(0xFF866B4C),
            outline = Color(0xFFE8C79C), outlineVariant = Color(0xFFF4DEC2)
        ),
        dark = PaletteColors(
            bgStart = Color(0xFF1E130A), bgMid = Color(0xFF2A1B0D), bgEnd = Color(0xFF352310),
            primary = Color(0xFFFFB74D), onPrimary = Color(0xFF3A2000),
            primaryContainer = Color(0xFF6B3E08), onPrimaryContainer = Color(0xFFFFE3B8),
            card = Color(0xFF301E0F), cardAlt = Color(0xFF3D2814),
            textPrimary = Color(0xFFFCEEDC), textSecondary = Color(0xFFC7A985),
            outline = Color(0xFF5E3D1C), outlineVariant = Color(0xFF422B14)
        )
    )

    /** 10. 薰衣草田：淡紫渐变 + 紫罗兰主色 */
    private val Lavender = OceanPalette(
        id = "lavender",
        name = "薰衣草田",
        category = "自然物语",
        light = PaletteColors(
            bgStart = Color(0xFFF5F1FC), bgMid = Color(0xFFEDE6F9), bgEnd = Color(0xFFE3D9F5),
            primary = Color(0xFF6A1B9A), onPrimary = Color.White,
            primaryContainer = Color(0xFFE1BEE7), onPrimaryContainer = Color(0xFF32064A),
            card = Color(0xFFFFFFFF), cardAlt = Color(0xFFF0EAFA),
            textPrimary = Color(0xFF271436), textSecondary = Color(0xFF756387),
            outline = Color(0xFFC9B0DC), outlineVariant = Color(0xFFE1D3EF)
        ),
        dark = PaletteColors(
            bgStart = Color(0xFF161026), bgMid = Color(0xFF1E1730), bgEnd = Color(0xFF261E3C),
            primary = Color(0xFFCE93D8), onPrimary = Color(0xFF2C0636),
            primaryContainer = Color(0xFF4A1E63), onPrimaryContainer = Color(0xFFF0D9F5),
            card = Color(0xFF241A38), cardAlt = Color(0xFF302346),
            textPrimary = Color(0xFFEDE3F7), textSecondary = Color(0xFFB29FC5),
            outline = Color(0xFF4A3160), outlineVariant = Color(0xFF352345)
        )
    )

    /** 11. 薄荷冰汽：清凉薄荷青绿 */
    private val Mint = OceanPalette(
        id = "mint",
        name = "薄荷冰汽",
        category = "自然物语",
        light = PaletteColors(
            bgStart = Color(0xFFEAF8F4), bgMid = Color(0xFFDDF3ED), bgEnd = Color(0xFFCDEDE5),
            primary = Color(0xFF00897B), onPrimary = Color.White,
            primaryContainer = Color(0xFFB2DFDB), onPrimaryContainer = Color(0xFF003B34),
            card = Color(0xFFFFFFFF), cardAlt = Color(0xFFE5F6F1),
            textPrimary = Color(0xFF0E2A26), textSecondary = Color(0xFF52766F),
            outline = Color(0xFFA6D5CC), outlineVariant = Color(0xFFCFEAE3)
        ),
        dark = PaletteColors(
            bgStart = Color(0xFF0A1A18), bgMid = Color(0xFF0E2622), bgEnd = Color(0xFF12322C),
            primary = Color(0xFF4DB6AC), onPrimary = Color(0xFF00332D),
            primaryContainer = Color(0xFF1A5049), onPrimaryContainer = Color(0xFFCFF1EB),
            card = Color(0xFF132A26), cardAlt = Color(0xFF1A3832),
            textPrimary = Color(0xFFDFF3EE), textSecondary = Color(0xFF90B8B0),
            outline = Color(0xFF24554D), outlineVariant = Color(0xFF1A3E38)
        )
    )

    /** 12. 勃艮第红：酒红暖调，沉稳雅致 */
    private val Burgundy = OceanPalette(
        id = "burgundy",
        name = "勃艮第红",
        category = "自然物语",
        light = PaletteColors(
            bgStart = Color(0xFFFBF0F1), bgMid = Color(0xFFF6E3E5), bgEnd = Color(0xFFF0D5D8),
            primary = Color(0xFF8E1B2E), onPrimary = Color.White,
            primaryContainer = Color(0xFFF2C6CC), onPrimaryContainer = Color(0xFF420811),
            card = Color(0xFFFFFFFF), cardAlt = Color(0xFFFAEDEF),
            textPrimary = Color(0xFF331318), textSecondary = Color(0xFF836168),
            outline = Color(0xFFDBAFB5), outlineVariant = Color(0xFFEDD2D6)
        ),
        dark = PaletteColors(
            bgStart = Color(0xFF1C0F12), bgMid = Color(0xFF281417), bgEnd = Color(0xFF331A1E),
            primary = Color(0xFFEF9A9A), onPrimary = Color(0xFF3A0C10),
            primaryContainer = Color(0xFF6B1F2B), onPrimaryContainer = Color(0xFFFFD9DD),
            card = Color(0xFF2C161A), cardAlt = Color(0xFF3A1E23),
            textPrimary = Color(0xFFF8E6E8), textSecondary = Color(0xFFC7A0A5),
            outline = Color(0xFF5C2A31), outlineVariant = Color(0xFF421E24)
        )
    )

    /** 13. 石墨极简：无彩黑白灰，最接近系统原生 */
    private val Graphite = OceanPalette(
        id = "graphite",
        name = "石墨极简",
        category = "中性极简",
        light = PaletteColors(
            bgStart = Color(0xFFF5F6F8), bgMid = Color(0xFFECEEF1), bgEnd = Color(0xFFE3E6EA),
            primary = Color(0xFF2B3038), onPrimary = Color.White,
            primaryContainer = Color(0xFFDDE1E7), onPrimaryContainer = Color(0xFF151A20),
            card = Color(0xFFFFFFFF), cardAlt = Color(0xFFEFF1F4),
            textPrimary = Color(0xFF16191E), textSecondary = Color(0xFF5C6470),
            outline = Color(0xFFBFC6CF), outlineVariant = Color(0xFFDCE1E7)
        ),
        dark = PaletteColors(
            bgStart = Color(0xFF101215), bgMid = Color(0xFF171A1E), bgEnd = Color(0xFF1F2328),
            primary = Color(0xFFC9D1DB), onPrimary = Color(0xFF14181E),
            primaryContainer = Color(0xFF333A44), onPrimaryContainer = Color(0xFFE4EAF2),
            card = Color(0xFF1D2126), cardAlt = Color(0xFF272C33),
            textPrimary = Color(0xFFE8EBF0), textSecondary = Color(0xFF98A2AF),
            outline = Color(0xFF3A424C), outlineVariant = Color(0xFF2B323A)
        )
    )

    /** 14. 莫兰迪灰：低饱和灰调，柔和高级 */
    private val Morandi = OceanPalette(
        id = "morandi",
        name = "莫兰迪灰",
        category = "中性极简",
        light = PaletteColors(
            bgStart = Color(0xFFF2F0ED), bgMid = Color(0xFFE9E6E1), bgEnd = Color(0xFFDFDAD3),
            primary = Color(0xFF6B705C), onPrimary = Color.White,
            primaryContainer = Color(0xFFDCD9CE), onPrimaryContainer = Color(0xFF2E2C25),
            card = Color(0xFFFBFAF8), cardAlt = Color(0xFFEDEAE5),
            textPrimary = Color(0xFF2C2A26), textSecondary = Color(0xFF736F67),
            outline = Color(0xFFC4BFB4), outlineVariant = Color(0xFFDDD8CF)
        ),
        dark = PaletteColors(
            bgStart = Color(0xFF191713), bgMid = Color(0xFF221F1A), bgEnd = Color(0xFF2B2721),
            primary = Color(0xFFB9B29C), onPrimary = Color(0xFF23211A),
            primaryContainer = Color(0xFF454035), onPrimaryContainer = Color(0xFFE8E2D3),
            card = Color(0xFF2A2721), cardAlt = Color(0xFF353129),
            textPrimary = Color(0xFFE9E5DC), textSecondary = Color(0xFFA9A397),
            outline = Color(0xFF4A453A), outlineVariant = Color(0xFF363229)
        )
    )

    /** 全部方案，按系列顺序排列（设置子菜单里依此分组展示） */
    val all: List<OceanPalette> = listOf(
        // 海洋系列
        DeepSea, OceanTrench, Nordic, Tropical, CoralCoast, Classic,
        // 自然物语
        Sakura, Forest, Sunset, Lavender, Mint, Burgundy,
        // 中性极简
        Graphite, Morandi
    )

    /** 按系列分组，保持 all 中的顺序 */
    val grouped: List<Pair<String, List<OceanPalette>>> =
        all.groupBy { it.category }.toList()

    fun byId(id: String): OceanPalette = all.firstOrNull { it.id == id } ?: DeepSea
}

/** 当前选中的配色方案 */
val LocalOceanPalette = compositionLocalOf<OceanPalette> { OceanPalettes.all.first() }

/** 当前明暗模式下的具体配色 */
val LocalPaletteColors = compositionLocalOf<PaletteColors> { OceanPalettes.all.first().light }
