package com.example.bean.ui.screens.detail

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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.bean.domain.model.Pattern
import com.example.bean.ui.components.BeadGrid
import com.example.bean.ui.components.CuteGradientButton
import com.example.bean.ui.theme.*

/**
 * 图纸详情页面（从历史记录打开）
 */
@Composable
fun PatternDetailScreen(
    patternId: String,
    onNavigateBack: () -> Unit,
    onNavigateToExport: (String) -> Unit
) {
    val context = LocalContext.current
    val storage = remember { PatternStorage.getInstance(context) }
    val artkalPalette = remember { ArtkalPalette.palette }

    val patternEntity = remember { storage.getPatternById(patternId) }
    var isFavorite by remember { mutableStateOf(patternEntity?.isFavorite ?: false) }

    val pattern = remember(patternEntity) {
        patternEntity?.let { storage.toPattern(it) }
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
                    text = patternEntity?.name ?: "图纸详情",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextCharcoal,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = {
                    storage.toggleFavorite(patternId)
                    isFavorite = !isFavorite
                }) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isFavorite) "取消收藏" else "收藏",
                        tint = if (isFavorite) RosePink else TextSlate
                    )
                }

                IconButton(onClick = {
                    storage.deletePattern(patternId)
                    onNavigateBack()
                }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "删除",
                        tint = TextSlate
                    )
                }
            }

            if (pattern != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    // 图纸网格
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(350.dp)
                            .shadow(4.dp, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        BeadGrid(
                            pattern = pattern,
                            palette = artkalPalette,
                            modifier = Modifier.fillMaxSize(),
                            showColorId = true,
                            cellSize = 20.dp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 图纸信息
                    InfoCard(
                        title = "📋 图纸信息",
                        items = listOf(
                            "尺寸" to "${pattern.width} × ${pattern.height}",
                            "总豆子数" to "${pattern.totalBeads()} 颗",
                            "使用颜色" to "${pattern.colorCount()} 种",
                            "创建时间" to formatDate(pattern.createdAt)
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // 颜色统计（显示全部）
                    ColorStatsCard(
                        pattern = pattern,
                        palette = artkalPalette
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // 操作按钮
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            CuteGradientButton(
                                text = "导出图纸 📤",
                                onClick = { onNavigateToExport(patternId) },
                                gradient = GradientOxford
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            } else {
                // 图纸不存在
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "😢", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "图纸不存在",
                            fontSize = 18.sp,
                            color = TextSlate
                        )
                    }
                }
            }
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

private fun formatDate(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}
