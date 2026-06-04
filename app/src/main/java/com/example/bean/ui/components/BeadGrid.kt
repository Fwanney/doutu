package com.example.bean.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.bean.data.palette.ArtkalPalette
import com.example.bean.domain.model.Pattern
import com.example.bean.domain.model.Palette
import kotlin.math.roundToInt

/**
 * 拼豆网格渲染组件 - 完整实现（带四边坐标序号）
 */
@Composable
fun BeadGrid(
    pattern: Pattern,
    palette: Palette,
    modifier: Modifier = Modifier,
    showColorId: Boolean = false,
    cellSize: Dp = 20.dp
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF8F8F8))
            .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.5f, 5f)
                    offset += pan
                }
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
        ) {
            val cellSizePx = cellSize.toPx() * scale
            val coordSize = cellSizePx * 0.8f  // 坐标区域大小
            val gridWidth = pattern.width * cellSizePx
            val gridHeight = pattern.height * cellSizePx

            // 居中偏移（留出四边坐标空间）
            val startX = (size.width - gridWidth - coordSize * 2) / 2 + coordSize
            val startY = (size.height - gridHeight - coordSize * 2) / 2 + coordSize

            // 绘制背景
            drawRect(
                color = Color.White,
                topLeft = Offset(startX, startY),
                size = Size(gridWidth, gridHeight)
            )

            // 绘制坐标数字的画笔
            val coordPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.parseColor("#4A6FA5")  // OxfordBlue
                textSize = coordSize * 0.5f
                textAlign = android.graphics.Paint.Align.CENTER
                isAntiAlias = true
                isFakeBoldText = true
            }

            // 绘制顶部列坐标（1, 2, 3, ...）
            for (x in 0 until pattern.width) {
                val coordX = startX + x * cellSizePx + cellSizePx / 2
                val coordY = startY - coordSize * 0.2f
                drawContext.canvas.nativeCanvas.drawText(
                    "${x + 1}",
                    coordX,
                    coordY,
                    coordPaint
                )
            }

            // 绘制底部列坐标（1, 2, 3, ...）
            for (x in 0 until pattern.width) {
                val coordX = startX + x * cellSizePx + cellSizePx / 2
                val coordY = startY + gridHeight + coordSize * 0.7f
                drawContext.canvas.nativeCanvas.drawText(
                    "${x + 1}",
                    coordX,
                    coordY,
                    coordPaint
                )
            }

            // 绘制左侧行坐标（1, 2, 3, ...）
            for (y in 0 until pattern.height) {
                val coordX = startX - coordSize * 0.3f
                val coordY = startY + y * cellSizePx + cellSizePx / 2 + coordSize * 0.15f
                drawContext.canvas.nativeCanvas.drawText(
                    "${y + 1}",
                    coordX,
                    coordY,
                    coordPaint
                )
            }

            // 绘制右侧行坐标（1, 2, 3, ...）
            for (y in 0 until pattern.height) {
                val coordX = startX + gridWidth + coordSize * 0.3f
                val coordY = startY + y * cellSizePx + cellSizePx / 2 + coordSize * 0.15f
                drawContext.canvas.nativeCanvas.drawText(
                    "${y + 1}",
                    coordX,
                    coordY,
                    coordPaint
                )
            }

            // 绘制每个豆子
            for (y in 0 until pattern.height) {
                for (x in 0 until pattern.width) {
                    val colorId = pattern.grid[y][x]
                    val beadColor = palette.findColorById(colorId)

                    if (beadColor != null) {
                        val cellColor = try {
                            Color(android.graphics.Color.parseColor(beadColor.hex))
                        } catch (e: Exception) {
                            Color.Gray
                        }

                        val cellX = startX + x * cellSizePx
                        val cellY = startY + y * cellSizePx

                        // 绘制豆子颜色
                        drawRect(
                            color = cellColor,
                            topLeft = Offset(cellX + 1, cellY + 1),
                            size = Size(cellSizePx - 2, cellSizePx - 2)
                        )

                        // 绘制色号（如果启用且格子足够大）
                        if (showColorId && cellSizePx > 20) {
                            drawContext.canvas.nativeCanvas.apply {
                                val paint = android.graphics.Paint().apply {
                                    color = if (isLightColor(cellColor)) {
                                        android.graphics.Color.BLACK
                                    } else {
                                        android.graphics.Color.WHITE
                                    }
                                    textSize = cellSizePx * 0.3f
                                    textAlign = android.graphics.Paint.Align.CENTER
                                    isAntiAlias = true
                                }
                                // 格式化色号，去掉前导零
                                val displayId = ArtkalPalette.formatColorId(colorId)
                                drawText(
                                    displayId,
                                    cellX + cellSizePx / 2,
                                    cellY + cellSizePx / 2 + cellSizePx * 0.1f,
                                    paint
                                )
                            }
                        }
                    }
                }
            }

            // 绘制网格线
            val gridPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.parseColor("#E0E0E0")
                strokeWidth = 1f
                style = android.graphics.Paint.Style.STROKE
            }

            drawContext.canvas.nativeCanvas.apply {
                for (x in 0..pattern.width) {
                    val lineX = startX + x * cellSizePx
                    drawLine(lineX, startY, lineX, startY + gridHeight, gridPaint)
                }
                for (y in 0..pattern.height) {
                    val lineY = startY + y * cellSizePx
                    drawLine(startX, lineY, startX + gridWidth, lineY, gridPaint)
                }
            }
        }
    }
}

/**
 * 简化的网格显示（小尺寸预览）
 */
@Composable
fun BeadGridSimple(
    pattern: Pattern,
    palette: Palette,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF8F8F8))
            .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
    ) {
        val cellSizePx = minOf(
            size.width / pattern.width,
            size.height / pattern.height
        )

        val gridWidth = pattern.width * cellSizePx
        val gridHeight = pattern.height * cellSizePx
        val startX = (size.width - gridWidth) / 2
        val startY = (size.height - gridHeight) / 2

        // 绘制背景
        drawRect(
            color = Color.White,
            topLeft = Offset(startX, startY),
            size = Size(gridWidth, gridHeight)
        )

        // 绘制豆子
        for (y in 0 until pattern.height) {
            for (x in 0 until pattern.width) {
                val colorId = pattern.grid[y][x]
                val beadColor = palette.findColorById(colorId)

                if (beadColor != null) {
                    val cellColor = try {
                        Color(android.graphics.Color.parseColor(beadColor.hex))
                    } catch (e: Exception) {
                        Color.Gray
                    }

                    drawRect(
                        color = cellColor,
                        topLeft = Offset(startX + x * cellSizePx, startY + y * cellSizePx),
                        size = Size(cellSizePx, cellSizePx)
                    )
                }
            }
        }
    }
}

/**
 * 判断颜色是否为浅色
 */
private fun isLightColor(color: Color): Boolean {
    val luminance = 0.299 * color.red + 0.587 * color.green + 0.114 * color.blue
    return luminance > 0.5
}
