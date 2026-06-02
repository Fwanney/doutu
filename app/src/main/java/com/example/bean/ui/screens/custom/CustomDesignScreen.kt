package com.example.bean.ui.screens.custom

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bean.data.local.PatternStorage
import com.example.bean.data.palette.ArtkalPalette
import com.example.bean.domain.model.Pattern
import com.example.bean.ui.components.CuteGradientButton
import com.example.bean.ui.theme.*

/**
 * 自定义设计页面
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomDesignScreen(
    width: Int,
    height: Int,
    onNavigateBack: () -> Unit,
    onNavigateToPreview: (String) -> Unit
) {
    val context = LocalContext.current
    val storage = remember { PatternStorage.getInstance(context) }
    val artkalPalette = remember { ArtkalPalette.palette }

    // 网格数据
    val grid = remember {
        Array(height) { Array(width) { "H02" } }.map { it.toMutableList() }.toMutableList()
    }

    var selectedColorId by remember { mutableStateOf("H07") }
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var showColorPicker by remember { mutableStateOf(false) }
    var patternName by remember { mutableStateOf("我的拼豆图") }
    var showNameDialog by remember { mutableStateOf(false) }
    var redrawTrigger by remember { mutableStateOf(0) }

    val selectedColor = remember(selectedColorId) {
        artkalPalette.findColorById(selectedColorId)
    }

    // 保存图纸
    fun savePattern() {
        val stats = mutableMapOf<String, Int>()
        grid.flatten().groupBy { it }.forEach { (color, list) ->
            stats[color] = list.size
        }

        val pattern = Pattern(
            width = width,
            height = height,
            grid = grid.map { it.toList() },
            colorStats = stats
        )

        val previewBitmap = com.example.bean.util.ExportUtil.createPatternBitmap(
            pattern, artkalPalette, 10, false
        )

        val patternId = storage.savePattern(
            pattern = pattern,
            name = patternName,
            previewBitmap = previewBitmap,
            isCustom = true
        )

        onNavigateToPreview(patternId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BackgroundIvory, BackgroundMist)
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 顶部栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "返回",
                        tint = OxfordBlue
                    )
                }

                Text(
                    text = patternName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextCharcoal,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showNameDialog = true }
                )

                // 当前选中颜色
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .clickable { showColorPicker = true }
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                try {
                                    Color(android.graphics.Color.parseColor(selectedColor?.hex ?: "#000000"))
                                } catch (e: Exception) {
                                    Color.Black
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = ArtkalPalette.formatColorId(selectedColorId),
                        fontSize = 14.sp,
                        color = TextCharcoal
                    )
                }
            }

            // 颜色选择栏
            EditColorBar(
                selectedColorId = selectedColorId,
                onColorSelectClick = { showColorPicker = true }
            )

            // 画布区域
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFFF5F5F5))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val firstDown = awaitFirstDown()
                            val firstDownPos = firstDown.position

                            var isZooming = false
                            var pastTouchSlop = false
                            val touchSlop = viewConfiguration.touchSlop

                            do {
                                val event = awaitPointerEvent()

                                if (event.changes.size > 1) {
                                    isZooming = true
                                    val zoom = event.calculateZoom()
                                    scale = (scale * zoom).coerceIn(0.5f, 3f)

                                    event.changes.forEach { change ->
                                        val delta = change.position - change.previousPosition
                                        offsetX += delta.x
                                        offsetY += delta.y
                                    }
                                } else {
                                    val change = event.changes.firstOrNull()
                                    if (change != null) {
                                        val delta = change.position - firstDownPos
                                        if (!pastTouchSlop) {
                                            pastTouchSlop = delta.getDistance() > touchSlop
                                        }
                                    }
                                }

                                event.changes.forEach { it.consume() }
                            } while (event.changes.any { it.pressed })

                            // 单击上色
                            if (!isZooming && !pastTouchSlop) {
                                val maxCellWidth = size.width.toFloat() / width
                                val maxCellHeight = size.height.toFloat() / height
                                val baseCellSize = minOf(maxCellWidth, maxCellHeight, 30f)
                                val cellSizePx = baseCellSize * scale

                                val gridWidth = width * cellSizePx
                                val gridHeight = height * cellSizePx

                                val startX = (size.width - gridWidth) / 2 + offsetX
                                val startY = (size.height - gridHeight) / 2 + offsetY

                                val x = ((firstDownPos.x - startX) / cellSizePx).toInt()
                                val y = ((firstDownPos.y - startY) / cellSizePx).toInt()

                                if (x in 0 until width && y in 0 until height) {
                                    if (grid[y][x] == selectedColorId) {
                                        grid[y][x] = "H02"
                                    } else {
                                        grid[y][x] = selectedColorId
                                    }
                                    redrawTrigger++
                                }
                            }
                        }
                    }
            ) {
                val currentTrigger = redrawTrigger

                Canvas(modifier = Modifier.fillMaxSize()) {
                    // 自适应格子大小
                    val maxCellWidth = size.width / width
                    val maxCellHeight = size.height / height
                    val baseCellSize = minOf(maxCellWidth, maxCellHeight, 30f)
                    val cellSizePx = baseCellSize * scale

                    val gridWidth = width * cellSizePx
                    val gridHeight = height * cellSizePx

                    val startX = (size.width - gridWidth) / 2 + offsetX
                    val startY = (size.height - gridHeight) / 2 + offsetY

                    // 绘制背景
                    drawRect(
                        color = Color.White,
                        topLeft = Offset(startX, startY),
                        size = Size(gridWidth, gridHeight)
                    )

                    // 绘制每个格子
                    for (y in 0 until height) {
                        for (x in 0 until width) {
                            val colorId = grid[y][x]
                            val beadColor = artkalPalette.findColorById(colorId)
                            val cellColor = try {
                                Color(android.graphics.Color.parseColor(beadColor?.hex ?: "#FFFFFF"))
                            } catch (e: Exception) {
                                Color.White
                            }

                            val cellX = startX + x * cellSizePx
                            val cellY = startY + y * cellSizePx

                            drawRect(
                                color = cellColor,
                                topLeft = Offset(cellX + 0.5f, cellY + 0.5f),
                                size = Size(cellSizePx - 1, cellSizePx - 1)
                            )

                            // 绘制色号
                            if (cellSizePx > 18) {
                                val displayId = ArtkalPalette.formatColorId(colorId)
                                drawContext.canvas.nativeCanvas.apply {
                                    val paint = android.graphics.Paint().apply {
                                        color = if (isLightColor(cellColor)) {
                                            android.graphics.Color.BLACK
                                        } else {
                                            android.graphics.Color.WHITE
                                        }
                                        textSize = cellSizePx * 0.35f
                                        textAlign = android.graphics.Paint.Align.CENTER
                                        isAntiAlias = true
                                    }
                                    drawText(
                                        displayId,
                                        cellX + cellSizePx / 2,
                                        cellY + cellSizePx / 2 + cellSizePx * 0.12f,
                                        paint
                                    )
                                }
                            }
                        }
                    }

                    // 绘制网格线
                    val gridPaint = android.graphics.Paint().apply {
                        color = android.graphics.Color.parseColor("#E0E0E0")
                        strokeWidth = 0.5f
                        style = android.graphics.Paint.Style.STROKE
                    }

                    drawContext.canvas.nativeCanvas.apply {
                        for (x in 0..width) {
                            val lineX = startX + x * cellSizePx
                            drawLine(lineX, startY, lineX, startY + gridHeight, gridPaint)
                        }
                        for (y in 0..height) {
                            val lineY = startY + y * cellSizePx
                            drawLine(startX, lineY, startX + gridWidth, lineY, gridPaint)
                        }
                    }
                }
            }

            // 底部操作栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    CuteGradientButton(
                        text = "选择颜色 🎨",
                        onClick = { showColorPicker = true },
                        gradient = GradientSage
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    CuteGradientButton(
                        text = "保存图纸 ✅",
                        onClick = { savePattern() },
                        gradient = GradientOxford
                    )
                }
            }
        }

        // 颜色选择器对话框
        if (showColorPicker) {
            PersistentColorPickerDialog(
                artkalPalette = artkalPalette,
                selectedColorId = selectedColorId,
                onColorSelected = { colorId ->
                    selectedColorId = colorId
                },
                onDismiss = { showColorPicker = false }
            )
        }

        // 名称编辑对话框
        if (showNameDialog) {
            NameEditDialog(
                currentName = patternName,
                onNameChanged = { patternName = it },
                onDismiss = { showNameDialog = false }
            )
        }
    }
}

/**
 * 编辑模式下的颜色选择栏
 */
@Composable
private fun EditColorBar(
    selectedColorId: String,
    onColorSelectClick: () -> Unit
) {
    val selectedColor = ArtkalPalette.palette.findColorById(selectedColorId)
    val chipColor = try {
        Color(android.graphics.Color.parseColor(selectedColor?.hex ?: "#000000"))
    } catch (e: Exception) {
        Color.Black
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "当前颜色：",
            fontSize = 14.sp,
            color = TextCharcoal
        )

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(chipColor)
                .border(2.dp, OxfordBlue, RoundedCornerShape(6.dp))
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "${ArtkalPalette.formatColorId(selectedColorId)} ${selectedColor?.name ?: ""}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextCharcoal
        )

        Spacer(modifier = Modifier.weight(1f))

        TextButton(onClick = onColorSelectClick) {
            Text("更换颜色", color = OxfordBlue)
        }
    }
}

/**
 * 持续显示的颜色选择器对话框
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersistentColorPickerDialog(
    artkalPalette: com.example.bean.domain.model.Palette,
    selectedColorId: String,
    onColorSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedSeries by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val seriesList = listOf(
        "A" to "黄橙肤",
        "B" to "绿色系",
        "C" to "蓝色系",
        "D" to "紫色系",
        "E" to "粉色系",
        "F" to "红色系",
        "G" to "棕色系",
        "H" to "黑白灰",
        "M" to "莫兰迪"
    )

    val filteredColors = remember(selectedSeries, searchQuery) {
        var colors = artkalPalette.colors
        if (selectedSeries != null) {
            colors = colors.filter { it.id.startsWith(selectedSeries!!) }
        }
        if (searchQuery.isNotEmpty()) {
            colors = colors.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.id.contains(searchQuery, ignoreCase = true)
            }
        }
        colors
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "选择颜色",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = OxfordBlue
                )

                TextButton(onClick = onDismiss) {
                    Text("完成", color = OxfordBlue, fontWeight = FontWeight.Bold)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // 搜索框
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("搜索颜色...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "搜索",
                            tint = TextSlate
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // 色系筛选
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    FilterChip(
                        text = "全部",
                        isSelected = selectedSeries == null,
                        onClick = { selectedSeries = null }
                    )

                    seriesList.forEach { (prefix, name) ->
                        FilterChip(
                            text = name,
                            isSelected = selectedSeries == prefix,
                            onClick = { selectedSeries = if (selectedSeries == prefix) null else prefix }
                        )
                    }
                }

                // 颜色网格
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filteredColors.forEach { color ->
                        val chipColor = try {
                            Color(android.graphics.Color.parseColor(color.hex))
                        } catch (e: Exception) {
                            Color.Gray
                        }

                        val isSelected = color.id == selectedColorId

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(52.dp)
                                .clickable {
                                    onColorSelected(color.id)
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(chipColor)
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(3.dp, OxfordBlue, RoundedCornerShape(8.dp))
                                        } else {
                                            Modifier.border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "已选择",
                                        tint = if (isLightColor(chipColor)) Color.Black else Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Text(
                                text = ArtkalPalette.formatColorId(color.id),
                                fontSize = 10.sp,
                                color = TextSlate,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}

/**
 * 色系筛选芯片
 */
@Composable
private fun FilterChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) OxfordBlue else Color.White)
            .border(
                1.dp,
                if (isSelected) OxfordBlue else Color.LightGray,
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color.White else TextCharcoal
        )
    }
}

/**
 * 名称编辑对话框
 */
@Composable
private fun NameEditDialog(
    currentName: String,
    onNameChanged: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "修改图纸名称",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = OxfordBlue
            )
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("图纸名称") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = {
                onNameChanged(name)
                onDismiss()
            }) {
                Text("确定", color = OxfordBlue)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = TextSlate)
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}

/**
 * 判断颜色是否为浅色
 */
private fun isLightColor(color: Color): Boolean {
    val luminance = 0.299 * color.red + 0.587 * color.green + 0.114 * color.blue
    return luminance > 0.5
}
