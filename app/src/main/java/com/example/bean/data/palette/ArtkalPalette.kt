package com.example.bean.data.palette

import com.example.bean.domain.model.BeadColor
import com.example.bean.domain.model.Palette

/**
 * Artkal 品牌色板数据
 * 包含常用 Artkal 拼豆颜色
 */
object ArtkalPalette {

    val palette = Palette(
        id = "artkal",
        name = "Artkal 标准色板",
        brand = "Artkal",
        colors = createColors()
    )

    private fun createColors(): List<BeadColor> {
        return listOf(
            // ===== 红色系 =====
            BeadColor.fromHex("A01", "正红", "#FF0000"),
            BeadColor.fromHex("A02", "深红", "#CC0000"),
            BeadColor.fromHex("A03", "酒红", "#8B0000"),
            BeadColor.fromHex("A04", "粉红", "#FF69B4"),
            BeadColor.fromHex("A05", "浅粉", "#FFB6C1"),
            BeadColor.fromHex("A06", "玫红", "#FF1493"),
            BeadColor.fromHex("A07", "珊瑚红", "#FF7F50"),

            // ===== 橙色系 =====
            BeadColor.fromHex("B01", "正橙", "#FF8C00"),
            BeadColor.fromHex("B02", "深橙", "#FF6600"),
            BeadColor.fromHex("B03", "浅橙", "#FFA07A"),
            BeadColor.fromHex("B04", "蜜桃色", "#FFDAB9"),
            BeadColor.fromHex("B05", "三文鱼色", "#FA8072"),

            // ===== 黄色系 =====
            BeadColor.fromHex("C01", "正黄", "#FFD700"),
            BeadColor.fromHex("C02", "柠檬黄", "#FFF44F"),
            BeadColor.fromHex("C03", "深黄", "#FFCC00"),
            BeadColor.fromHex("C04", "米黄", "#F5DEB3"),
            BeadColor.fromHex("C05", "奶油色", "#FFFDD0"),

            // ===== 绿色系 =====
            BeadColor.fromHex("D01", "正绿", "#008000"),
            BeadColor.fromHex("D02", "草绿", "#7CFC00"),
            BeadColor.fromHex("D03", "深绿", "#006400"),
            BeadColor.fromHex("D04", "薄荷绿", "#98FF98"),
            BeadColor.fromHex("D05", "橄榄绿", "#808000"),
            BeadColor.fromHex("D06", "翠绿", "#00FF7F"),
            BeadColor.fromHex("D07", "墨绿", "#004D40"),

            // ===== 蓝色系 =====
            BeadColor.fromHex("E01", "正蓝", "#0000FF"),
            BeadColor.fromHex("E02", "天蓝", "#87CEEB"),
            BeadColor.fromHex("E03", "深蓝", "#00008B"),
            BeadColor.fromHex("E04", "宝蓝", "#4169E1"),
            BeadColor.fromHex("E05", "浅蓝", "#ADD8E6"),
            BeadColor.fromHex("E06", "湖蓝", "#00CED1"),
            BeadColor.fromHex("E07", "藏蓝", "#003153"),

            // ===== 紫色系 =====
            BeadColor.fromHex("F01", "正紫", "#800080"),
            BeadColor.fromHex("F02", "浅紫", "#DDA0DD"),
            BeadColor.fromHex("F03", "深紫", "#4B0082"),
            BeadColor.fromHex("F04", "薰衣草", "#E6E6FA"),
            BeadColor.fromHex("F05", "紫罗兰", "#EE82EE"),

            // ===== 粉色系 =====
            BeadColor.fromHex("G01", "桃粉", "#FFB7C5"),
            BeadColor.fromHex("G02", "玫瑰粉", "#FF007F"),
            BeadColor.fromHex("G03", "裸粉", "#FFC0CB"),
            BeadColor.fromHex("G04", "荧光粉", "#FF6EC7"),

            // ===== 棕色系 =====
            BeadColor.fromHex("H01", "正棕", "#8B4513"),
            BeadColor.fromHex("H02", "深棕", "#654321"),
            BeadColor.fromHex("H03", "浅棕", "#D2691E"),
            BeadColor.fromHex("H04", "咖啡色", "#6F4E37"),
            BeadColor.fromHex("H05", "驼色", "#C19A6B"),

            // ===== 黑白灰 =====
            BeadColor.fromHex("I01", "纯黑", "#000000"),
            BeadColor.fromHex("I02", "纯白", "#FFFFFF"),
            BeadColor.fromHex("I03", "浅灰", "#C0C0C0"),
            BeadColor.fromHex("I04", "深灰", "#808080"),
            BeadColor.fromHex("I05", "米白", "#FFFFF0"),

            // ===== 特殊色 =====
            BeadColor.fromHex("J01", "荧光绿", "#39FF14"),
            BeadColor.fromHex("J02", "荧光橙", "#FF5F1F"),
            BeadColor.fromHex("J03", "荧光黄", "#CCFF00"),
            BeadColor.fromHex("J04", "金色", "#FFD700"),
            BeadColor.fromHex("J05", "银色", "#C0C0C0"),
        )
    }

    /**
     * 获取所有颜色
     */
    fun getAllColors(): List<BeadColor> = palette.colors

    /**
     * 按色系获取颜色
     */
    fun getColorsBySeries(seriesPrefix: String): List<BeadColor> {
        return palette.colors.filter { it.id.startsWith(seriesPrefix) }
    }

    /**
     * 搜索颜色
     */
    fun searchColors(query: String): List<BeadColor> {
        return palette.searchColors(query)
    }
}
