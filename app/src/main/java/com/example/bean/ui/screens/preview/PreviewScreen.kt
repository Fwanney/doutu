package com.example.bean.ui.screens.preview

import android.graphics.BitmapFactory
import android.net.Uri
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import com.example.bean.domain.engine.ColorMatcher
import com.example.bean.domain.engine.PixelateEngine
import com.example.bean.domain.model.Pattern
import com.example.bean.domain.model.ScaleMode
import com.example.bean.ui.components.CuteGradientButton
import com.example.bean.ui.theme.*
import com.example.bean.util.PreferenceUtil

/**
 * 图纸预览页面（带编辑功能）
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PreviewScreen(
    imageUri: String,
    width: Int,
    height: Int,
    scaleModeName: String,
    onNavigateBack: () -> Unit,
    onNavigateToExport: (String) -> Unit
) {
    val context = LocalContext.current
    val storage = remember { PatternStorage.getInstance(context) }
    val artkalPalette = remember { ArtkalPalette.palette }
    val allColorIds = remember { artkalPalette.colors.map { it.id } }
    val ownedColorIds = remember { PreferenceUtil.getOwnedColors(context, allColorIds) }

    var pattern by remember { mutableStateOf<Pattern?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showColorId by remember { mutableStateOf(true) }
    var isFavorite by remember { mutableStateOf(false) }
    var isEditMode by remember { mutableStateOf(false) }
    var selectedColorId by remember { mutableStateOf("H07") }
    var showColorPicker by remember { mutableStateOf(false) }
    var redrawTrigger by remember { mutableStateOf(0) }

    var editableGrid by remember { mutableStateOf<List<MutableList<String>>?>(null) }

    val scaleMode = try {
        ScaleMode.valueOf(scaleModeName)
    } catch (e: Exception) {
        ScaleMode.FIT
    }

    // 生成图纸
    LaunchedEffect(imageUri) {
        try {
            val uri = Uri.parse(imageUri)
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)

            if (bitmap != null) {
                val pixelated = PixelateEngine.pixelate(bitmap, width, height, scaleMode)
                val pixelGrid = PixelateEngine.getPixelGrid(pixelated)
                // 使用用户拥有的颜色进行匹配
                val generatedPattern = ColorMatcher.matchColorsWithOwnedColors(pixelGrid, artkalPalette, ownedColorIds)

                val previewBitmap = com.example.bean.util.ExportUtil.createPatternBitmap(
                    generatedPattern, artkalPalette, 10, false
                )

                val patternId = System.currentTimeMillis().toString()
                val savedPattern = generatedPattern.copy(
                    id = patternId,
                    name = "图纸 ${java.text.SimpleDateFormat("MM/dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date())}"
                )
                storage.savePattern(
                    pattern = savedPattern,
                    name = savedPattern.name,
                    imageUri = imageUri,
                    previewBitmap = previewBitmap
                )

                pattern = savedPattern
                editableGrid = savedPattern.grid.map { it.toMutableList() }
            } else {
                errorMessage = "无法加载图片"
            }

            isLoading = false
        } catch (e: Exception) {
            errorMessage = e.message ?: "生成失败"
            isLoading = false
        }
    }

    // 保存编辑后的图纸
    fun saveEditedPattern() {
        val currentGrid = editableGrid ?: return
        val stats = mutableMapOf<String, Int>()
        currentGrid.flatten().groupBy { it }.forEach { (color, list) ->
            stats[color] = list.size
        }

        val editedPattern = pattern?.copy(
            grid = currentGrid,
            colorStats = stats
        ) ?: return

        storage.updatePattern(editedPattern)

        val previewBitmap = com.example.bean.util.ExportUtil.createPatternBitmap(
            editedPattern, artkalPalette, 10, false
        )
        storage.updatePreviewImage(editedPattern.id, previewBitmap)

        pattern = editedPattern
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
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    if (isEditMode) {
                        saveEditedPattern()
                        isEditMode = false
                    } else {
                        onNavigateBack()
                    }
                }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (isEditMode) "保存并返回" else "返回",
                        tint = OxfordBlue
                    )
                }

                Text(
                    text = if (isEditMode) "编辑模式" else "图纸预览",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextCharcoal,
                    modifier = Modifier.weight(1f)
                )

                // 色号开关
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Text(
                        text = "色号",
                        fontSize = 11.sp,
                        color = TextSlate
                    )
                    Switch(
                        checked = showColorId,
                        onCheckedChange = { showColorId = it },
                        modifier = Modifier.scale(0.8f),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OxfordBlue,
                            checkedTrackColor = OxfordBlueLight
                        )
                    )
                }

                IconButton(onClick = {
                    if (isEditMode) {
                        saveEditedPattern()
                        isEditMode = false
                    } else {
                        isEditMode = true
                    }
                }) {
                    Icon(
                        imageVector = if (isEditMode) Icons.Default.Check else Icons.Default.Edit,
                        contentDescription = if (isEditMode) "完成编辑" else "编辑",
                        tint = if (isEditMode) SageGreen else OxfordBlue
                    )
                }

                IconButton(onClick = {
                    pattern?.let {
                        storage.toggleFavorite(it.id)
                        isFavorite = !isFavorite
                    }
                }) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = "收藏",
                        tint = if (isFavorite) RosePink else TextSlate
                    )
                }
            }

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "🎨", fontSize = 64.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "正在生成图纸...",
                                fontSize = 18.sp,
                                color = OxfordBlue
                            )
                        }
                    }
                }

                errorMessage != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "😢", fontSize = 64.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = errorMessage ?: "未知错误",
                                fontSize = 18.sp,
                                color = ErrorCoral
                            )
                        }
                    }
                }

                pattern != null -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // 编辑模式下的颜色选择栏
                        if (isEditMode) {
                            EditColorBar(
                                selectedColorId = selectedColorId,
                                onColorSelectClick = { showColorPicker = true }
                            )
                        }

                        // 图纸网格区域和底部信息放在同一个滚动列中
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            // 图纸网格（固定高度）
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(350.dp)
                                    .shadow(4.dp, RoundedCornerShape(16.dp))
                                    .clip(RoundedCornerShape(16.dp))
                            ) {
                                PatternGridArea(
                                    modifier = Modifier.fillMaxSize(),
                                    pattern = pattern!!,
                                    editableGrid = editableGrid,
                                    artkalPalette = artkalPalette,
                                    showColorId = showColorId,
                                    isEditMode = isEditMode,
                                    selectedColorId = selectedColorId,
                                    redrawTrigger = redrawTrigger,
                                    onCellClick = { x, y ->
                                        editableGrid?.let { grid ->
                                            if (grid[y][x] == selectedColorId) {
                                                grid[y][x] = "H02"
                                            } else {
                                                grid[y][x] = selectedColorId
                                            }
                                            editableGrid = grid.toList().map { it.toMutableList() }
                                            redrawTrigger++
                                        }
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            InfoCard(
                                title = "📋 图纸信息",
                                items = listOf(
                                    "尺寸" to "${pattern!!.width} × ${pattern!!.height}",
                                    "总豆子数" to "${pattern!!.totalBeads()} 颗",
                                    "使用颜色" to "${pattern!!.colorCount()} 种"
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            ColorStatsCard(
                                pattern = pattern!!,
                                palette = artkalPalette
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            CuteGradientButton(
                                text = "导出图纸 📤",
                                onClick = { onNavigateToExport(pattern!!.id) },
                                gradient = GradientOxford
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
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
    }
}

/**
 * 图纸网格区域（独立组件）
 */
@Composable
private fun PatternGridArea(
    modifier: Modifier = Modifier,
    pattern: Pattern,
    editableGrid: List<MutableList<String>>?,
    artkalPalette: com.example.bean.domain.model.Palette,
    showColorId: Boolean,
    isEditMode: Boolean,
    selectedColorId: String,
    redrawTrigger: Int,
    onCellClick: (Int, Int) -> Unit
) {
    val currentGrid = editableGrid ?: pattern.grid
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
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

                        val changes = event.changes

                        if (changes.size > 1) {
                            isZooming = true
                            val zoom = event.calculateZoom()
                            scale = (scale * zoom).coerceIn(0.5f, 3f)

                            for (change in changes) {
                                val delta = change.position - change.previousPosition
                                offsetX += delta.x
                                offsetY += delta.y
                            }
                        } else {
                            val change = changes.firstOrNull()
                            if (change != null) {
                                val delta = change.position - firstDownPos
                                if (!pastTouchSlop) {
                                    pastTouchSlop = delta.getDistance() > touchSlop
                                }
                            }
                        }

                        for (change in changes) {
                            change.consume()
                        }
                    } while (changes.any { it.pressed })

                    // 单击上色（编辑模式）
                    if (isEditMode && !isZooming && !pastTouchSlop) {
                        val maxCellWidth = size.width.toFloat() / pattern.width
                        val maxCellHeight = size.height.toFloat() / pattern.height
                        val baseCellSize = minOf(maxCellWidth, maxCellHeight, 30f)
                        val cellSizePx = baseCellSize * scale

                        val gridWidth = pattern.width * cellSizePx
                        val gridHeight = pattern.height * cellSizePx

                        val startX = (size.width - gridWidth) / 2 + offsetX
                        val startY = (size.height - gridHeight) / 2 + offsetY

                        val x = ((firstDownPos.x - startX) / cellSizePx).toInt()
                        val y = ((firstDownPos.y - startY) / cellSizePx).toInt()

                        if (x in 0 until pattern.width && y in 0 until pattern.height) {
                            onCellClick(x, y)
                        }
                    }
                }
            }
    ) {
        // 使用 redrawTrigger 来触发重绘
        val trigger = redrawTrigger

        Canvas(modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
        ) {
            // 自适应格子大小（留出四边坐标空间）
            val maxCellWidth = size.width / (pattern.width + 2)  // +2 for left and right coordinates
            val maxCellHeight = size.height / (pattern.height + 2)  // +2 for top and bottom coordinates
            val baseCellSize = minOf(maxCellWidth, maxCellHeight, 30f)
            val cellSizePx = baseCellSize * scale

            val gridWidth = pattern.width * cellSizePx
            val gridHeight = pattern.height * cellSizePx

            // 坐标区域大小
            val coordSize = cellSizePx * 0.8f

            // 网格起始位置（留出四边坐标空间）
            val startX = (size.width - gridWidth - coordSize * 2) / 2 + offsetX + coordSize
            val startY = (size.height - gridHeight - coordSize * 2) / 2 + offsetY + coordSize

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

            // 绘制每个格子
            for (y in 0 until pattern.height) {
                for (x in 0 until pattern.width) {
                    val colorId = currentGrid[y][x]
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
                    if (showColorId && cellSizePx > 18) {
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

@Composable
private fun InfoCard(
    title: String,
    items: List<Pair<String, String>>
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = OxfordBlue,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            items.forEach { (label, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = label, fontSize = 14.sp, color = TextSlate)
                    Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextCharcoal)
                }
            }
        }
    }
}

@Composable
private fun ColorStatsCard(
    pattern: Pattern,
    palette: com.example.bean.domain.model.Palette
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "🎨 颜色用量（全部 ${pattern.colorCount()} 种）",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = SageGreen,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            pattern.colorStats.entries
                .sortedByDescending { it.value }
                .forEach { (colorId, count) ->
                    val color = palette.findColorById(colorId)
                    if (color != null) {
                        val displayId = ArtkalPalette.formatColorId(color.id)
                        ColorStatRow(
                            colorName = "$displayId ${color.name}",
                            hex = color.hex,
                            count = count
                        )
                    }
                }
        }
    }
}

@Composable
private fun ColorStatRow(
    colorName: String,
    hex: String,
    count: Int
) {
    val chipColor = try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        Color.Gray
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(chipColor)
        )
        Text(
            text = colorName,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
        )
        Text(
            text = "×$count",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = OxfordBlue
        )
    }
}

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
        "A" to "黄橙肤", "B" to "绿色系", "C" to "蓝色系", "D" to "紫色系",
        "E" to "粉色系", "F" to "红色系", "G" to "棕色系", "H" to "黑白灰", "M" to "莫兰迪"
    )

    val filteredColors = remember(selectedSeries, searchQuery) {
        var colors = artkalPalette.colors
        if (selectedSeries != null) colors = colors.filter { it.id.startsWith(selectedSeries!!) }
        if (searchQuery.isNotEmpty()) {
            colors = colors.filter {
                it.name.contains(searchQuery, ignoreCase = true) || it.id.contains(searchQuery, ignoreCase = true)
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
                Text("选择颜色", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = OxfordBlue)
                TextButton(onClick = onDismiss) {
                    Text("完成", color = OxfordBlue, fontWeight = FontWeight.Bold)
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("搜索颜色...") },
                    leadingIcon = { Icon(Icons.Default.Search, "搜索", tint = TextSlate) },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    FilterChip("全部", selectedSeries == null) { selectedSeries = null }
                    seriesList.forEach { (prefix, name) ->
                        FilterChip(name, selectedSeries == prefix) {
                            selectedSeries = if (selectedSeries == prefix) null else prefix
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filteredColors.forEach { color ->
                        val chipColor = try {
                            Color(android.graphics.Color.parseColor(color.hex))
                        } catch (e: Exception) { Color.Gray }
                        val isSelected = color.id == selectedColorId

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(52.dp).clickable { onColorSelected(color.id) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(chipColor)
                                    .then(
                                        if (isSelected) Modifier.border(3.dp, OxfordBlue, RoundedCornerShape(8.dp))
                                        else Modifier.border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.Check, "已选择",
                                        tint = if (isLightColor(chipColor)) Color.Black else Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(ArtkalPalette.formatColorId(color.id), fontSize = 10.sp, color = TextSlate, maxLines = 1)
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

@Composable
private fun FilterChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) OxfordBlue else Color.White)
            .border(1.dp, if (isSelected) OxfordBlue else Color.LightGray, RoundedCornerShape(16.dp))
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

private fun isLightColor(color: Color): Boolean {
    val luminance = 0.299 * color.red + 0.587 * color.green + 0.114 * color.blue
    return luminance > 0.5
}
