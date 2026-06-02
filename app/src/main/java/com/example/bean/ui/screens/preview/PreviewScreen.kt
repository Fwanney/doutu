package com.example.bean.ui.screens.preview

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.bean.ui.components.BeadGrid
import com.example.bean.ui.components.CuteGradientButton
import com.example.bean.ui.theme.*

/**
 * 图纸预览页面
 */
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

    var pattern by remember { mutableStateOf<Pattern?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showColorId by remember { mutableStateOf(true) }  // 默认显示色号
    var isFavorite by remember { mutableStateOf(false) }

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
                // 像素化
                val pixelated = PixelateEngine.pixelate(bitmap, width, height, scaleMode)

                // 获取像素数据
                val pixelGrid = PixelateEngine.getPixelGrid(pixelated)

                // 颜色匹配（使用改进的算法）
                val generatedPattern = ColorMatcher.matchColors(pixelGrid, artkalPalette)

                // 生成预览图片
                val previewBitmap = com.example.bean.util.ExportUtil.createPatternBitmap(
                    generatedPattern, artkalPalette, 10, false
                )

                // 保存到本地（包含预览图片）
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
            } else {
                errorMessage = "无法加载图片"
            }

            isLoading = false
        } catch (e: Exception) {
            errorMessage = e.message ?: "生成失败"
            isLoading = false
        }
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
                    text = "图纸预览",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextCharcoal,
                    modifier = Modifier.weight(1f)
                )

                // 显示色号开关
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = "色号",
                        fontSize = 14.sp,
                        color = TextSlate
                    )
                    Switch(
                        checked = showColorId,
                        onCheckedChange = { showColorId = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OxfordBlue,
                            checkedTrackColor = OxfordBlueLight
                        )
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
                    // 加载中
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
                    // 错误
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
                    // 显示图纸
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        // 图纸网格（带色号显示）
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(350.dp)
                                .shadow(4.dp, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            BeadGrid(
                                pattern = pattern!!,
                                palette = artkalPalette,
                                modifier = Modifier.fillMaxSize(),
                                showColorId = showColorId,
                                cellSize = 20.dp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // 图纸信息
                        InfoCard(
                            title = "📋 图纸信息",
                            items = listOf(
                                "尺寸" to "${pattern!!.width} × ${pattern!!.height}",
                                "总豆子数" to "${pattern!!.totalBeads()} 颗",
                                "使用颜色" to "${pattern!!.colorCount()} 种"
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // 颜色统计（显示全部）
                        ColorStatsCard(
                            pattern = pattern!!,
                            palette = artkalPalette
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // 导出按钮
                        CuteGradientButton(
                            text = "导出图纸 📤",
                            onClick = {
                                onNavigateToExport(pattern!!.id)
                            },
                            gradient = GradientOxford
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

/**
 * 信息卡片
 */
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
                    Text(
                        text = label,
                        fontSize = 14.sp,
                        color = TextSlate
                    )
                    Text(
                        text = value,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextCharcoal
                    )
                }
            }
        }
    }
}

/**
 * 颜色统计卡片（显示全部颜色）
 */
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

            // 显示所有颜色（格式化色号，去掉前导零）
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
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
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        )

        Text(
            text = "×$count",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = OxfordBlue
        )
    }
}
