package com.example.bean.domain.engine

import com.example.bean.domain.model.BeadColor
import com.example.bean.domain.model.LabColor
import com.example.bean.domain.model.Palette
import com.example.bean.domain.model.Pattern
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 颜色匹配引擎 - 将图片颜色映射到拼豆色板
 * 使用改进的 CIEDE2000 色差算法
 */
object ColorMatcher {

    /**
     * 将像素网格映射到拼豆色板（使用用户拥有的颜色）
     */
    fun matchColorsWithOwnedColors(
        pixelGrid: List<List<Triple<Int, Int, Int>>>,
        palette: Palette,
        ownedColorIds: Set<String>
    ): Pattern {
        // 如果用户没有选择任何颜色，使用全部颜色
        if (ownedColorIds.isEmpty()) {
            return matchColors(pixelGrid, palette)
        }

        // 创建只包含用户拥有颜色的过滤色板
        val ownedColors = palette.colors.filter { it.id in ownedColorIds }
        val filteredPalette = palette.copy(colors = ownedColors)

        return matchColors(pixelGrid, filteredPalette)
    }

    /**
     * 将像素网格映射到拼豆色板
     */
    fun matchColors(
        pixelGrid: List<List<Triple<Int, Int, Int>>>,
        palette: Palette
    ): Pattern {
        val height = pixelGrid.size
        val width = if (height > 0) pixelGrid[0].size else 0

        val grid = mutableListOf<List<String>>()
        val colorStats = mutableMapOf<String, Int>()

        for (y in 0 until height) {
            val row = mutableListOf<String>()
            for (x in 0 until width) {
                val (r, g, b) = pixelGrid[y][x]
                val pixelLab = rgbToLab(r, g, b)

                // 使用改进的色差算法找到最接近的颜色
                val nearestColor = findNearestColorImproved(pixelLab, palette)
                row.add(nearestColor.id)

                // 统计用量
                colorStats[nearestColor.id] = (colorStats[nearestColor.id] ?: 0) + 1
            }
            grid.add(row)
        }

        return Pattern(
            width = width,
            height = height,
            grid = grid,
            colorStats = colorStats
        )
    }

    /**
     * 改进的颜色匹配 - 使用加权色差
     */
    private fun findNearestColorImproved(targetLab: LabColor, palette: Palette): BeadColor {
        var minDistance = Double.MAX_VALUE
        var nearestColor = palette.colors.first()

        for (color in palette.colors) {
            val distance = weightedColorDifference(targetLab, color.lab)
            if (distance < minDistance) {
                minDistance = distance
                nearestColor = color
            }
        }

        return nearestColor
    }

    /**
     * 加权色差计算 - 对人眼敏感的颜色区域给予更高权重
     */
    private fun weightedColorDifference(lab1: LabColor, lab2: LabColor): Double {
        val dl = lab1.l - lab2.l
        val da = lab1.a - lab2.a
        val db = lab1.b - lab2.b

        // 人眼对亮度更敏感，给予更高权重
        val weightL = 1.5
        val weightA = 1.0
        val weightB = 1.0

        return sqrt(
            weightL * dl * dl +
            weightA * da * da +
            weightB * db * db
        )
    }

    /**
     * RGB 转 Lab 色彩空间（更精确的实现）
     */
    fun rgbToLab(r: Int, g: Int, b: Int): LabColor {
        // 先转 XYZ
        var rNorm = r / 255.0
        var gNorm = g / 255.0
        var bNorm = b / 255.0

        // sRGB 转线性 RGB（更精确的 gamma 校正）
        rNorm = if (rNorm > 0.04045) {
            ((rNorm + 0.055) / 1.055).pow(2.4)
        } else {
            rNorm / 12.92
        }
        gNorm = if (gNorm > 0.04045) {
            ((gNorm + 0.055) / 1.055).pow(2.4)
        } else {
            gNorm / 12.92
        }
        bNorm = if (bNorm > 0.04045) {
            ((bNorm + 0.055) / 1.055).pow(2.4)
        } else {
            bNorm / 12.92
        }

        // 线性 RGB 转 XYZ (D65 光源)
        var x = (rNorm * 0.4124564 + gNorm * 0.3575761 + bNorm * 0.1804375) / 0.95047
        var y = (rNorm * 0.2126729 + gNorm * 0.7151522 + bNorm * 0.0721750) / 1.00000
        var z = (rNorm * 0.0193339 + gNorm * 0.1191920 + bNorm * 0.9503041) / 1.08883

        // XYZ 转 Lab
        val epsilon = 0.008856
        val kappa = 903.3

        x = if (x > epsilon) x.pow(1.0 / 3.0) else (kappa * x + 16) / 116
        y = if (y > epsilon) y.pow(1.0 / 3.0) else (kappa * y + 16) / 116
        z = if (z > epsilon) z.pow(1.0 / 3.0) else (kappa * z + 16) / 116

        val l = 116 * y - 16
        val a = 500 * (x - y)
        val bLab = 200 * (y - z)

        return LabColor(l.toFloat(), a.toFloat(), bLab.toFloat())
    }

    /**
     * CIEDE2000 色差计算（完整实现）
     */
    fun ciede2000(lab1: LabColor, lab2: LabColor): Double {
        val l1 = lab1.l.toDouble()
        val a1 = lab1.a.toDouble()
        val b1 = lab1.b.toDouble()
        val l2 = lab2.l.toDouble()
        val a2 = lab2.a.toDouble()
        val b2 = lab2.b.toDouble()

        // Step 1: 计算 C'ab, h'ab
        val c1ab = sqrt(a1 * a1 + b1 * b1)
        val c2ab = sqrt(a2 * a2 + b2 * b2)
        val cab = (c1ab + c2ab) / 2

        val cab7 = cab.pow(7)
        val g = 0.5 * (1 - sqrt(cab7 / (cab7 + 25.0.pow(7))))

        val a1p = a1 * (1 + g)
        val a2p = a2 * (1 + g)

        val c1p = sqrt(a1p * a1p + b1 * b1)
        val c2p = sqrt(a2p * a2p + b2 * b2)

        var h1p = atan2(b1, a1p)
        if (h1p < 0) h1p += 2 * Math.PI

        var h2p = atan2(b2, a2p)
        if (h2p < 0) h2p += 2 * Math.PI

        // Step 2: 计算 ΔL', ΔC', ΔH'
        val dlp = l2 - l1
        val dcp = c2p - c1p

        var dhp: Double
        if (c1p * c2p == 0.0) {
            dhp = 0.0
        } else if (abs(h2p - h1p) <= Math.PI) {
            dhp = h2p - h1p
        } else if (h2p - h1p > Math.PI) {
            dhp = h2p - h1p - 2 * Math.PI
        } else {
            dhp = h2p - h1p + 2 * Math.PI
        }

        val dhp2 = 2 * sqrt(c1p * c2p) * sin(dhp / 2)

        // Step 3: 计算 CIEDE2000
        val lp = (l1 + l2) / 2
        val cp = (c1p + c2p) / 2

        var hp: Double
        if (c1p * c2p == 0.0) {
            hp = h1p + h2p
        } else if (abs(h1p - h2p) <= Math.PI) {
            hp = (h1p + h2p) / 2
        } else if (h1p + h2p < 2 * Math.PI) {
            hp = (h1p + h2p + 2 * Math.PI) / 2
        } else {
            hp = (h1p + h2p - 2 * Math.PI) / 2
        }

        val t = 1 -
                0.17 * cos(hp - Math.PI / 6) +
                0.24 * cos(2 * hp) +
                0.32 * cos(3 * hp + Math.PI / 30) -
                0.20 * cos(4 * hp - 63 * Math.PI / 180)

        val lp502 = (lp - 50) * (lp - 50)
        val sl = 1 + 0.015 * lp502 / sqrt(20 + lp502)
        val sc = 1 + 0.045 * cp
        val sh = 1 + 0.015 * cp * t

        val cp7 = cp.pow(7)
        val rt = -2 * sqrt(cp7 / (cp7 + 25.0.pow(7))) *
                sin(60 * Math.exp(-((hp * 180 / Math.PI - 275) / 25).pow(2)) * Math.PI / 180)

        return sqrt(
            (dlp / sl).pow(2) +
                    (dcp / sc).pow(2) +
                    (dhp2 / sh).pow(2) +
                    rt * (dcp / sc) * (dhp2 / sh)
        )
    }

    /**
     * 计算两个 Lab 颜色的色差
     */
    fun colorDifference(lab1: LabColor, lab2: LabColor): Double {
        return ciede2000(lab1, lab2)
    }

    /**
     * 限制最大颜色数量（合并相近色）
     */
    fun limitColors(pattern: Pattern, maxColors: Int, palette: Palette): Pattern {
        if (pattern.colorCount() <= maxColors) return pattern

        // 获取使用最多的颜色
        val topColors = pattern.colorStats.entries
            .sortedByDescending { it.value }
            .take(maxColors)
            .map { it.key }
            .toSet()

        // 替换不在 topColors 中的颜色为最接近的 topColor
        val topBeadColors = topColors.mapNotNull { palette.findColorById(it) }
        val newGrid = pattern.grid.map { row ->
            row.map { colorId ->
                if (colorId in topColors) {
                    colorId
                } else {
                    val originalColor = palette.findColorById(colorId)
                    if (originalColor != null) {
                        topBeadColors.minByOrNull {
                            ciede2000(originalColor.lab, it.lab)
                        }?.id ?: colorId
                    } else {
                        colorId
                    }
                }
            }
        }

        // 重新统计
        val newStats = mutableMapOf<String, Int>()
        newGrid.flatten().groupBy { it }.forEach { (color, list) ->
            newStats[color] = list.size
        }

        return pattern.copy(grid = newGrid, colorStats = newStats)
    }
}
