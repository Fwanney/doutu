package com.example.bean.domain.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import com.example.bean.domain.model.ScaleMode

/**
 * 像素化引擎 - 将图片转换为拼豆图纸
 */
object PixelateEngine {

    /**
     * 将图片像素化
     * @param source 源图片
     * @param targetWidth 目标宽度（豆子数）
     * @param targetHeight 目标高度（豆子数）
     * @param scaleMode 缩放模式
     * @return 像素化后的 Bitmap
     */
    fun pixelate(
        source: Bitmap,
        targetWidth: Int,
        targetHeight: Int,
        scaleMode: ScaleMode = ScaleMode.FIT
    ): Bitmap {
        // 先缩放到目标尺寸
        val scaled = scaleBitmap(source, targetWidth, targetHeight, scaleMode)

        // 创建目标尺寸的 Bitmap（每个像素 = 1颗豆子）
        val result = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)

        // 绘制缩放后的图片（自动采样平均色）
        canvas.drawBitmap(scaled, 0f, 0f, paint)

        return result
    }

    /**
     * 缩放 Bitmap
     */
    private fun scaleBitmap(
        source: Bitmap,
        targetWidth: Int,
        targetHeight: Int,
        scaleMode: ScaleMode
    ): Bitmap {
        val sourceWidth = source.width
        val sourceHeight = source.height

        val scaleX = targetWidth.toFloat() / sourceWidth
        val scaleY = targetHeight.toFloat() / sourceHeight

        val scale = when (scaleMode) {
            ScaleMode.FIT -> minOf(scaleX, scaleY)
            ScaleMode.FILL -> maxOf(scaleX, scaleY)
            ScaleMode.STRETCH -> 1f // 直接拉伸
        }

        val matrix = Matrix()
        if (scaleMode == ScaleMode.STRETCH) {
            matrix.postScale(scaleX, scaleY)
        } else {
            matrix.postScale(scale, scale)
        }

        return Bitmap.createBitmap(
            source, 0, 0, sourceWidth, sourceHeight, matrix, true
        )
    }

    /**
     * 获取 Bitmap 的平均颜色（用于某个区域）
     */
    fun getAverageColor(bitmap: Bitmap, x: Int, y: Int): Triple<Int, Int, Int> {
        val pixel = bitmap.getPixel(x, y)
        val r = (pixel shr 16) and 0xFF
        val g = (pixel shr 8) and 0xFF
        val b = pixel and 0xFF
        return Triple(r, g, b)
    }

    /**
     * 获取整个 Bitmap 的像素数据
     */
    fun getPixelGrid(bitmap: Bitmap): List<List<Triple<Int, Int, Int>>> {
        val grid = mutableListOf<List<Triple<Int, Int, Int>>>()
        for (y in 0 until bitmap.height) {
            val row = mutableListOf<Triple<Int, Int, Int>>()
            for (x in 0 until bitmap.width) {
                row.add(getAverageColor(bitmap, x, y))
            }
            grid.add(row)
        }
        return grid
    }
}
