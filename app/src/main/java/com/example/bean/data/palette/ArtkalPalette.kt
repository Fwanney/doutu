package com.example.bean.data.palette

import com.example.bean.domain.model.BeadColor
import com.example.bean.domain.model.Palette

/**
 * MARD 漫漫拼豆通用版色板数据
 * 来源：MARD漫漫拼豆通用色卡.csv
 * 共 110 种颜色
 */
object ArtkalPalette {

    val palette = Palette(
        id = "mard",
        name = "MARD 漫漫通用版色板",
        brand = "MARD",
        colors = createColors()
    )

    /**
     * 格式化色号显示（去掉前导零）
     * 例如：A01 → A1, B02 → B2, H10 → H10
     */
    fun formatColorId(id: String): String {
        val letterPart = id.takeWhile { it.isLetter() }
        val numberPart = id.dropWhile { it.isLetter() }
        val number = numberPart.toIntOrNull() ?: 0
        return "$letterPart$number"
    }

    private fun createColors(): List<BeadColor> {
        return listOf(
            // ===== A 系列：黄色/橙色/肤色系 (16色) =====
            BeadColor.fromHex("A01", "米白", "#FAF4C8"),
            BeadColor.fromHex("A02", "奶黄", "#FFF365"),
            BeadColor.fromHex("A03", "亮黄", "#FFEA00"),
            BeadColor.fromHex("A04", "蛋黄", "#FFDD99"),
            BeadColor.fromHex("A05", "金黄", "#FFC365"),
            BeadColor.fromHex("A06", "橙色", "#FEAC4C"),
            BeadColor.fromHex("A07", "浅肤", "#FFE3B3"),
            BeadColor.fromHex("A08", "中肤", "#F7C89A"),
            BeadColor.fromHex("A09", "深肤", "#E6B380"),
            BeadColor.fromHex("A10", "浅橙", "#FF9F72"),
            BeadColor.fromHex("A11", "暖黄", "#FFE36E"),
            BeadColor.fromHex("A12", "杏色", "#FE9F72"),
            BeadColor.fromHex("A13", "土黄", "#D9A566"),
            BeadColor.fromHex("A14", "橘红", "#FD543D"),
            BeadColor.fromHex("A15", "浅卡其", "#E6D7A0"),
            BeadColor.fromHex("A16", "深卡其", "#C6A660"),

            // ===== B 系列：绿色系 (14色) =====
            BeadColor.fromHex("B01", "浅黄绿", "#E6EE31"),
            BeadColor.fromHex("B02", "亮绿", "#63F347"),
            BeadColor.fromHex("B03", "浅绿", "#9EF780"),
            BeadColor.fromHex("B04", "果绿", "#4CEF3E"),
            BeadColor.fromHex("B05", "中绿", "#34C759"),
            BeadColor.fromHex("B06", "草绿", "#27AE60"),
            BeadColor.fromHex("B07", "深绿", "#1E8449"),
            BeadColor.fromHex("B08", "墨绿", "#0B5345"),
            BeadColor.fromHex("B09", "橄榄绿", "#5E8C31"),
            BeadColor.fromHex("B10", "薄荷绿", "#A3F5C5"),
            BeadColor.fromHex("B11", "青绿", "#4DD0E1"),
            BeadColor.fromHex("B12", "正绿", "#00C853"),
            BeadColor.fromHex("B13", "苔绿", "#616247"),
            BeadColor.fromHex("B14", "松绿", "#266150"),

            // ===== C 系列：蓝色系 (13色) =====
            BeadColor.fromHex("C01", "极浅蓝", "#E0F7FA"),
            BeadColor.fromHex("C02", "浅青", "#A9F9FC"),
            BeadColor.fromHex("C03", "天空蓝", "#A0E2FB"),
            BeadColor.fromHex("C04", "清水蓝", "#41CCFF"),
            BeadColor.fromHex("C05", "宝蓝", "#01ACEB"),
            BeadColor.fromHex("C06", "中蓝", "#50AAF0"),
            BeadColor.fromHex("C07", "深海蓝", "#3677D2"),
            BeadColor.fromHex("C08", "藏青", "#0F54C0"),
            BeadColor.fromHex("C09", "天蓝", "#324BCA"),
            BeadColor.fromHex("C10", "青蓝", "#3EBCE2"),
            BeadColor.fromHex("C11", "湖蓝", "#2979FF"),
            BeadColor.fromHex("C12", "冰蓝", "#81D4FA"),
            BeadColor.fromHex("C13", "雾霾蓝", "#90CAF9"),

            // ===== D 系列：紫色系 (10色) =====
            BeadColor.fromHex("D01", "浅紫", "#F3E5F5"),
            BeadColor.fromHex("D02", "淡紫", "#E0B0FF"),
            BeadColor.fromHex("D03", "薰衣草", "#CE93D8"),
            BeadColor.fromHex("D04", "中紫", "#BA68C8"),
            BeadColor.fromHex("D05", "深紫", "#9C27B0"),
            BeadColor.fromHex("D06", "蓝紫", "#7C4DFF"),
            BeadColor.fromHex("D07", "葡萄紫", "#6A1B9A"),
            BeadColor.fromHex("D08", "紫罗兰", "#9146FF"),
            BeadColor.fromHex("D09", "暗紫", "#4A148C"),
            BeadColor.fromHex("D10", "紫粉", "#E1BEE7"),

            // ===== E 系列：粉色系 (12色) =====
            BeadColor.fromHex("E01", "浅粉", "#FFEBEE"),
            BeadColor.fromHex("E02", "樱花粉", "#FFCDD2"),
            BeadColor.fromHex("E03", "蜜桃粉", "#FFAB91"),
            BeadColor.fromHex("E04", "玫红", "#F06292"),
            BeadColor.fromHex("E05", "深粉", "#EC407A"),
            BeadColor.fromHex("E06", "豆沙粉", "#D4A5A5"),
            BeadColor.fromHex("E07", "蔷薇", "#F48FB1"),
            BeadColor.fromHex("E08", "亮粉", "#FF77A8"),
            BeadColor.fromHex("E09", "藕粉", "#F8BBD0"),
            BeadColor.fromHex("E10", "胭脂", "#FF80AB"),
            BeadColor.fromHex("E11", "玫瑰粉", "#F06292"),
            BeadColor.fromHex("E12", "桃红", "#FF4081"),

            // ===== F 系列：红色系 (11色) =====
            BeadColor.fromHex("F01", "浅红", "#FFCCBC"),
            BeadColor.fromHex("F02", "粉红", "#FF8A80"),
            BeadColor.fromHex("F03", "珊瑚红", "#FF7043"),
            BeadColor.fromHex("F04", "砖红", "#E64A19"),
            BeadColor.fromHex("F05", "正红", "#FF2400"),
            BeadColor.fromHex("F06", "深红", "#C62828"),
            BeadColor.fromHex("F07", "酒红", "#8E244D"),
            BeadColor.fromHex("F08", "朱红", "#FF5252"),
            BeadColor.fromHex("F09", "橙红", "#FF6E40"),
            BeadColor.fromHex("F10", "暗红", "#B71C1C"),
            BeadColor.fromHex("F11", "西瓜红", "#FF7070"),

            // ===== G 系列：棕色系 (10色) =====
            BeadColor.fromHex("G01", "浅棕", "#D7CCC8"),
            BeadColor.fromHex("G02", "中棕", "#A1887F"),
            BeadColor.fromHex("G03", "深棕", "#6D4C41"),
            BeadColor.fromHex("G04", "咖啡", "#8B5A2B"),
            BeadColor.fromHex("G05", "巧克力", "#5D4037"),
            BeadColor.fromHex("G06", "浅咖", "#A98274"),
            BeadColor.fromHex("G07", "深咖", "#5B2C21"),
            BeadColor.fromHex("G08", "栗棕", "#795548"),
            BeadColor.fromHex("G09", "原木色", "#D2B48C"),
            BeadColor.fromHex("G10", "黑棕", "#3E2723"),

            // ===== H 系列：黑白灰/透明系 (12色) =====
            BeadColor.fromHex("H01", "浅灰", "#EEEEEE"),
            BeadColor.fromHex("H02", "纯白", "#FFFFFF"),
            BeadColor.fromHex("H03", "中灰", "#BDBDBD"),
            BeadColor.fromHex("H04", "深灰", "#757575"),
            BeadColor.fromHex("H05", "炭灰", "#424242"),
            BeadColor.fromHex("H06", "银灰", "#9E9E9E"),
            BeadColor.fromHex("H07", "纯黑", "#000000"),
            BeadColor.fromHex("H08", "米灰", "#F5F5F5"),
            BeadColor.fromHex("H09", "雾灰", "#F0F0F0"),
            BeadColor.fromHex("H10", "透明", "#FFFFFF"),
            BeadColor.fromHex("H11", "半透", "#F8F8F8"),
            BeadColor.fromHex("H12", "透白", "#FAFAFA"),

            // ===== M 系列：莫兰迪色系 (10色) =====
            BeadColor.fromHex("M01", "莫兰迪浅粉", "#F0D9DA"),
            BeadColor.fromHex("M02", "莫兰迪灰蓝", "#B9C6D3"),
            BeadColor.fromHex("M03", "莫兰迪灰绿", "#B5C9C3"),
            BeadColor.fromHex("M04", "莫兰迪灰紫", "#C1B7D1"),
            BeadColor.fromHex("M05", "莫兰迪米黄", "#E8DCC8"),
            BeadColor.fromHex("M06", "莫兰迪卡其", "#D4C8B8"),
            BeadColor.fromHex("M07", "莫兰迪灰", "#9E9E9E"),
            BeadColor.fromHex("M08", "莫兰迪棕", "#A68F82"),
            BeadColor.fromHex("M09", "莫兰迪豆沙", "#C5B2BC"),
            BeadColor.fromHex("M10", "莫兰迪青灰", "#A5B1C2")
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

    /**
     * 获取色系数
     */
    fun getSeriesCount(): Int {
        return palette.colors.map { it.id.takeWhile { it.isLetter() } }.distinct().size
    }

    /**
     * 获取指定色系的颜色数量
     */
    fun getSeriesColorCount(seriesPrefix: String): Int {
        return palette.colors.count { it.id.startsWith(seriesPrefix) }
    }
}
