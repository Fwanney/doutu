package com.example.bean.ui.screens.custom

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bean.data.local.PatternEntity
import com.example.bean.data.local.PatternStorage
import com.example.bean.ui.theme.*

/**
 * 自制图纸列表页面
 */
@Composable
fun CustomListScreen(
    onNavigateToCustomDesign: (Int, Int) -> Unit,
    onNavigateToPatternDetail: (String) -> Unit
) {
    val context = LocalContext.current
    val storage = remember { PatternStorage.getInstance(context) }
    var customPatterns by remember { mutableStateOf<List<PatternEntity>>(emptyList()) }
    var showSizeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        customPatterns = storage.getCustomPatterns()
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
            // 标题
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "我的自制",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextCharcoal
                )
            }

            if (customPatterns.isEmpty()) {
                // 空状态
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "✏️", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "还没有自制图纸",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextCharcoal
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "点击 + 按钮开始创作",
                            fontSize = 14.sp,
                            color = TextSlate
                        )
                    }
                }
            } else {
                // 列表
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "共 ${customPatterns.size} 个自制图纸",
                            fontSize = 14.sp,
                            color = TextSlate,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    items(customPatterns) { pattern ->
                        CustomPatternCard(
                            pattern = pattern,
                            storage = storage,
                            onToggleFavorite = {
                                storage.toggleFavorite(pattern.id)
                                customPatterns = storage.getCustomPatterns()
                            },
                            onDelete = {
                                storage.deletePattern(pattern.id)
                                customPatterns = storage.getCustomPatterns()
                            },
                            onClick = {
                                onNavigateToPatternDetail(pattern.id)
                            }
                        )
                    }
                }
            }
        }

        // 浮动按钮（点击后弹出尺寸选择对话框）
        FloatingActionButton(
            onClick = { showSizeDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = OxfordBlue,
            contentColor = Color.White
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "新建图纸"
            )
        }
    }

    // 尺寸选择对话框
    if (showSizeDialog) {
        CustomSizeDialog(
            onConfirm = { width, height ->
                showSizeDialog = false
                onNavigateToCustomDesign(width, height)
            },
            onDismiss = { showSizeDialog = false }
        )
    }
}

/**
 * 自定义尺寸对话框
 */
@Composable
private fun CustomSizeDialog(
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var width by remember { mutableFloatStateOf(29f) }
    var height by remember { mutableFloatStateOf(29f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "设置画布大小",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = OxfordBlue
            )
        },
        text = {
            Column {
                Text(
                    text = "选择自定义图纸的大小",
                    fontSize = 14.sp,
                    color = TextSlate,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Text(
                    text = "宽度: ${width.toInt()} 颗豆子",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextCharcoal
                )
                Slider(
                    value = width,
                    onValueChange = { width = it },
                    valueRange = 5f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = OxfordBlue,
                        activeTrackColor = OxfordBlueLight
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "高度: ${height.toInt()} 颗豆子",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextCharcoal
                )
                Slider(
                    value = height,
                    onValueChange = { height = it },
                    valueRange = 5f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = SageGreen,
                        activeTrackColor = SageGreenLight
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "总计: ${width.toInt() * height.toInt()} 颗豆子",
                    fontSize = 14.sp,
                    color = TextSlate
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(width.toInt(), height.toInt()) }) {
                Text("开始创作", color = OxfordBlue, fontWeight = FontWeight.Bold)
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
 * 自制图纸卡片
 */
@Composable
private fun CustomPatternCard(
    pattern: PatternEntity,
    storage: PatternStorage,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    val previewBitmap = remember(pattern.id) {
        storage.getPreviewBitmap(pattern.id)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 预览图
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BackgroundMist),
                contentAlignment = Alignment.Center
            ) {
                if (previewBitmap != null) {
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "预览图",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(text = "✏️", fontSize = 28.sp)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 信息
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = pattern.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextCharcoal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${pattern.width} × ${pattern.height} 颗豆子",
                    fontSize = 14.sp,
                    color = TextSlate
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "创建于 ${formatDate(pattern.createdAt)}",
                    fontSize = 12.sp,
                    color = TextSlate.copy(alpha = 0.7f)
                )
            }

            // 操作按钮
            Column {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (pattern.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (pattern.isFavorite) "取消收藏" else "收藏",
                        tint = if (pattern.isFavorite) RosePink else TextSlate,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "删除",
                        tint = TextSlate,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

/**
 * 格式化日期
 */
private fun formatDate(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("MM/dd HH:mm", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}
