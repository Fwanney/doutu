package com.example.bean.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.bean.data.palette.ArtkalPalette
import com.example.bean.domain.model.Pattern
import com.example.bean.domain.model.Palette
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

/**
 * 导出工具类
 */
object ExportUtil {

    /**
     * 导出 PNG 图片
     */
    fun exportToPng(
        context: Context,
        pattern: Pattern,
        palette: Palette,
        cellSize: Int = 30,
        showColorId: Boolean = true
    ): Boolean {
        return try {
            val bitmap = createPatternBitmap(pattern, palette, cellSize, showColorId)
            saveBitmapToGallery(context, bitmap, "拼豆图纸_${System.currentTimeMillis()}")
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * 创建图纸 Bitmap（支持色号显示和四边坐标序号）
     */
    fun createPatternBitmap(
        pattern: Pattern,
        palette: Palette,
        cellSize: Int = 30,
        showColorId: Boolean = true
    ): Bitmap {
        // 增加边距用于显示标题、统计和四边坐标
        val margin = 40
        val coordSize = (cellSize * 0.8f).toInt()  // 坐标区域大小
        val statsHeight = 200
        val width = pattern.width * cellSize + margin * 2 + coordSize * 2  // 左右两边坐标
        val height = pattern.height * cellSize + margin * 2 + statsHeight + coordSize * 2  // 上下两边坐标
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 背景色
        canvas.drawColor(Color.WHITE)

        // 标题
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2C3E50")
            textSize = 36f
            isFakeBoldText = true
        }
        canvas.drawText("拼豆图纸", margin.toFloat(), 50f, titlePaint)

        // 副标题
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5D6D7E")
            textSize = 24f
        }
        canvas.drawText(
            "${pattern.width} × ${pattern.height} | ${pattern.totalBeads()} 颗豆子",
            margin.toFloat(),
            85f,
            subtitlePaint
        )

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val gridPaint = Paint().apply {
            color = Color.parseColor("#E0E0E0")
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }

        // 色号文字画笔
        val colorIdPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = cellSize * 0.35f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        // 坐标文字画笔
        val coordPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4A6FA5")  // OxfordBlue
            textSize = coordSize * 0.5f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        val gridStartY = margin + 30 + coordSize
        val gridStartX = margin + coordSize

        // 绘制顶部列坐标（1, 2, 3, ...）
        for (x in 0 until pattern.width) {
            val coordX = gridStartX + x * cellSize + cellSize / 2f
            val coordY = gridStartY - coordSize * 0.2f
            canvas.drawText("${x + 1}", coordX, coordY, coordPaint)
        }

        // 绘制底部列坐标（1, 2, 3, ...）
        for (x in 0 until pattern.width) {
            val coordX = gridStartX + x * cellSize + cellSize / 2f
            val coordY = gridStartY + pattern.height * cellSize + coordSize * 0.7f
            canvas.drawText("${x + 1}", coordX, coordY, coordPaint)
        }

        // 绘制左侧行坐标（1, 2, 3, ...）
        for (y in 0 until pattern.height) {
            val coordX = gridStartX - coordSize * 0.3f
            val coordY = gridStartY + y * cellSize + cellSize / 2f + coordSize * 0.15f
            canvas.drawText("${y + 1}", coordX, coordY, coordPaint)
        }

        // 绘制右侧行坐标（1, 2, 3, ...）
        for (y in 0 until pattern.height) {
            val coordX = gridStartX + pattern.width * cellSize + coordSize * 0.3f
            val coordY = gridStartY + y * cellSize + cellSize / 2f + coordSize * 0.15f
            canvas.drawText("${y + 1}", coordX, coordY, coordPaint)
        }

        // 绘制每个豆子
        for (y in 0 until pattern.height) {
            for (x in 0 until pattern.width) {
                val colorId = pattern.grid[y][x]
                val color = palette.findColorById(colorId)

                if (color != null) {
                    val cellColor = android.graphics.Color.parseColor(color.hex)
                    paint.color = cellColor
                    val left = gridStartX + x * cellSize.toFloat()
                    val top = gridStartY + y * cellSize.toFloat()
                    val right = left + cellSize
                    val bottom = top + cellSize

                    // 绘制颜色块
                    canvas.drawRect(left, top, right, bottom, paint)
                    // 绘制网格线
                    canvas.drawRect(left, top, right, bottom, gridPaint)

                    // 绘制色号
                    if (showColorId && cellSize >= 20) {
                        // 判断颜色深浅，决定文字颜色
                        val luminance = 0.299 * Color.red(cellColor) +
                                0.587 * Color.green(cellColor) +
                                0.114 * Color.blue(cellColor)
                        colorIdPaint.color = if (luminance > 128) {
                            Color.BLACK
                        } else {
                            Color.WHITE
                        }

                        // 格式化色号，去掉前导零
                        val displayId = ArtkalPalette.formatColorId(colorId)
                        val textX = left + cellSize / 2f
                        val textY = top + cellSize / 2f + cellSize * 0.12f
                        canvas.drawText(displayId, textX, textY, colorIdPaint)
                    }
                }
            }
        }

        // 绘制颜色统计
        val statsStartY = gridStartY + pattern.height * cellSize + coordSize + 20
        val statsTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2C3E50")
            textSize = 28f
            isFakeBoldText = true
        }
        canvas.drawText("颜色用量统计:", margin.toFloat(), statsStartY.toFloat(), statsTitlePaint)

        val statsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5D6D7E")
            textSize = 20f
        }

        var statsY = statsStartY + 35
        val colorBoxSize = 20f

        pattern.colorStats.entries
            .sortedByDescending { it.value }
            .forEach { (colorId, count) ->
                val color = palette.findColorById(colorId)
                if (color != null && statsY < height - 20) {
                    val cellColor = android.graphics.Color.parseColor(color.hex)

                    // 颜色方块
                    paint.color = cellColor
                    canvas.drawRect(
                        margin.toFloat(),
                        (statsY - colorBoxSize + 5).toFloat(),
                        (margin + colorBoxSize).toFloat(),
                        (statsY + 5).toFloat(),
                        paint
                    )

                    // 颜色信息（格式化色号，去掉前导零）
                    val displayId = ArtkalPalette.formatColorId(color.id)
                    canvas.drawText(
                        "$displayId ${color.name}: $count 颗",
                        (margin + colorBoxSize + 10).toFloat(),
                        statsY.toFloat(),
                        statsPaint
                    )

                    statsY += 28
                }
            }

        return bitmap
    }

    /**
     * 保存 Bitmap 到相册
     */
    private fun saveBitmapToGallery(context: Context, bitmap: Bitmap, fileName: String) {
        val outputStream: OutputStream?

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "$fileName.png")
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
            }

            val uri = context.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
            )

            outputStream = uri?.let { context.contentResolver.openOutputStream(it) }
        } else {
            val imagesDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES
            )
            val image = File(imagesDir, "$fileName.png")
            outputStream = FileOutputStream(image)
        }

        outputStream?.use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
    }

    /**
     * 生成统计文本
     */
    fun generateStatsText(pattern: Pattern, palette: Palette): String {
        val sb = StringBuilder()
        sb.appendLine("拼豆图纸统计")
        sb.appendLine("====================")
        sb.appendLine("尺寸: ${pattern.width} × ${pattern.height}")
        sb.appendLine("总豆子数: ${pattern.totalBeads()}")
        sb.appendLine("使用颜色: ${pattern.colorCount()} 种")
        sb.appendLine()
        sb.appendLine("颜色用量明细:")
        sb.appendLine("--------------------")

        pattern.colorStats.entries
            .sortedByDescending { it.value }
            .forEach { (colorId, count) ->
                val color = palette.findColorById(colorId)
                if (color != null) {
                    val displayId = ArtkalPalette.formatColorId(color.id)
                    sb.appendLine("$displayId ${color.name}: $count 颗")
                }
            }

        return sb.toString()
    }
}
