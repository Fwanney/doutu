package com.example.bean.domain.model

import kotlin.math.pow
import kotlin.math.sqrt

/**
 * 拼豆颜色模型
 */
data class BeadColor(
    val id: String,           // 色号，如 "A01"
    val name: String,         // 颜色名称，如 "草莓红"
    val hex: String,          // HEX 色值，如 "#FF4444"
    val brand: String,        // 品牌，如 "Artkal"
    val lab: LabColor         // Lab 色彩空间值
) {
    companion object {
        /**
         * 从 HEX 创建 BeadColor
         */
        fun fromHex(id: String, name: String, hex: String, brand: String = "Artkal"): BeadColor {
            val rgb = hexToRgb(hex)
            val lab = rgbToLab(rgb.first, rgb.second, rgb.third)
            return BeadColor(id, name, hex, brand, lab)
        }

        /**
         * HEX 转 RGB
         */
        fun hexToRgb(hex: String): Triple<Int, Int, Int> {
            val cleanHex = hex.removePrefix("#")
            val r = cleanHex.substring(0, 2).toInt(16)
            val g = cleanHex.substring(2, 4).toInt(16)
            val b = cleanHex.substring(4, 6).toInt(16)
            return Triple(r, g, b)
        }

        /**
         * RGB 转 Lab 色彩空间（精确实现）
         */
        fun rgbToLab(r: Int, g: Int, b: Int): LabColor {
            // 先转 XYZ
            var rNorm = r / 255.0
            var gNorm = g / 255.0
            var bNorm = b / 255.0

            // sRGB 转线性 RGB（gamma 校正）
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
         * 计算两个颜色之间的色差
         */
        fun colorDifference(lab1: LabColor, lab2: LabColor): Double {
            val dl = lab1.l - lab2.l
            val da = lab1.a - lab2.a
            val db = lab1.b - lab2.b
            return sqrt((dl * dl + da * da + db * db).toDouble())
        }
    }
}

/**
 * Lab 色彩空间值
 */
data class LabColor(
    val l: Float,  // 明度 0-100
    val a: Float,  // 绿-红轴
    val b: Float   // 蓝-黄轴
)
