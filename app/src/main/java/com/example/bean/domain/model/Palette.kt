package com.example.bean.domain.model

/**
 * 色板模型
 */
data class Palette(
    val id: String,
    val name: String,
    val brand: String,
    val colors: List<BeadColor>
) {
    /**
     * 查找最接近的颜色
     */
    fun findNearestColor(targetLab: LabColor): BeadColor {
        return colors.minByOrNull { color ->
            BeadColor.colorDifference(targetLab, color.lab)
        } ?: colors.first()
    }

    /**
     * 按 ID 查找颜色
     */
    fun findColorById(id: String): BeadColor? {
        return colors.find { it.id == id }
    }

    /**
     * 搜索颜色
     */
    fun searchColors(query: String): List<BeadColor> {
        return colors.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.id.contains(query, ignoreCase = true)
        }
    }
}
