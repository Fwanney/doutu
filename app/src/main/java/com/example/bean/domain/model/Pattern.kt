package com.example.bean.domain.model

/**
 * 拼豆图纸模型
 */
data class Pattern(
    val id: String = "",
    val name: String = "",
    val width: Int,
    val height: Int,
    val grid: List<List<String>>,      // 每格的色号 ID
    val colorStats: Map<String, Int>,  // 每种颜色的用量统计
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * 获取总豆子数
     */
    fun totalBeads(): Int {
        return colorStats.values.sum()
    }

    /**
     * 获取使用的颜色数量
     */
    fun colorCount(): Int {
        return colorStats.size
    }

    /**
     * 获取指定位置的颜色 ID
     */
    fun getColorAt(x: Int, y: Int): String? {
        return if (x in 0 until width && y in 0 until height) {
            grid[y][x]
        } else null
    }

    /**
     * 替换指定颜色
     */
    fun replaceColor(oldColorId: String, newColorId: String): Pattern {
        val newGrid = grid.map { row ->
            row.map { if (it == oldColorId) newColorId else it }
        }
        val newStats = mutableMapOf<String, Int>()
        newGrid.flatten().groupBy { it }.forEach { (color, list) ->
            newStats[color] = list.size
        }
        return copy(grid = newGrid, colorStats = newStats)
    }
}

/**
 * 拼豆板预设尺寸
 */
enum class BoardSize(val width: Int, val height: Int, val displayName: String) {
    SMALL(18, 18, "小号 18×18"),
    MEDIUM(29, 29, "中号 29×29"),
    LARGE(58, 29, "大号 58×29"),
    XLARGE(58, 58, "特大 58×58");

    companion object {
        fun fromDisplayName(name: String): BoardSize {
            return entries.find { it.displayName == name } ?: MEDIUM
        }
    }
}

/**
 * 图片缩放模式
 */
enum class ScaleMode(val displayName: String) {
    FIT("适应"),      // 保持比例，可能留白
    FILL("填充"),     // 保持比例，可能裁边
    STRETCH("拉伸");  // 强制拉伸到目标尺寸

    companion object {
        fun fromDisplayName(name: String): ScaleMode {
            return entries.find { it.displayName == name } ?: FIT
        }
    }
}
