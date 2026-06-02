package com.example.bean.ui.screens.home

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
 * 首页
 */
@Composable
fun HomeScreen(
    onNavigateToUpload: () -> Unit,
    onNavigateToCustomDesign: (Int, Int) -> Unit,
    onNavigateToPatternDetail: (String) -> Unit
) {
    val context = LocalContext.current
    val storage = remember { PatternStorage.getInstance(context) }
    var recentPatterns by remember { mutableStateOf<List<PatternEntity>>(emptyList()) }
    var showCustomSizeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        recentPatterns = storage.getAllPatterns().take(10)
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
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 顶部欢迎区域
            item {
                WelcomeSection()
            }

            // 快速操作
            item {
                QuickActionsSection(
                    onNavigateToUpload = onNavigateToUpload,
                    onNavigateToCustomDesign = { showCustomSizeDialog = true }
                )
            }

            // 最近作品
            item {
                Text(
                    text = "最近作品",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextCharcoal,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            if (recentPatterns.isEmpty()) {
                item {
                    EmptyStateCard()
                }
            } else {
                items(recentPatterns) { pattern ->
                    PatternCard(
                        pattern = pattern,
                        storage = storage,
                        onToggleFavorite = {
                            storage.toggleFavorite(pattern.id)
                            recentPatterns = storage.getAllPatterns().take(10)
                        },
                        onDelete = {
                            storage.deletePattern(pattern.id)
                            recentPatterns = storage.getAllPatterns().take(10)
                        },
                        onClick = {
                            onNavigateToPatternDetail(pattern.id)
                        }
                    )
                }
            }
        }

        // 浮动按钮
        FloatingActionButton(
            onClick = onNavigateToUpload,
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

    // 自定义尺寸对话框
    if (showCustomSizeDialog) {
        CustomSizeDialog(
            onConfirm = { width, height ->
                showCustomSizeDialog = false
                onNavigateToCustomDesign(width, height)
            },
            onDismiss = { showCustomSizeDialog = false }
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
 * 欢迎区域
 */
@Composable
private fun WelcomeSection() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = OxfordBlue)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "欢迎使用",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "拼豆图纸生成器",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "将你的照片变成精美的拼豆艺术品",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

/**
 * 快速操作区域
 */
@Composable
private fun QuickActionsSection(
    onNavigateToUpload: () -> Unit,
    onNavigateToCustomDesign: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        QuickActionCard(
            emoji = "📸",
            title = "从相册选择",
            subtitle = "上传照片制作",
            color = SageGreen,
            modifier = Modifier.weight(1f),
            onClick = onNavigateToUpload
        )

        QuickActionCard(
            emoji = "✏️",
            title = "开始创作",
            subtitle = "自定义设计图纸",
            color = RosePink,
            modifier = Modifier.weight(1f),
            onClick = onNavigateToCustomDesign
        )
    }
}

/**
 * 快速操作卡片
 */
@Composable
private fun QuickActionCard(
    emoji: String,
    title: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = emoji,
                fontSize = 32.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

/**
 * 图纸卡片
 */
@Composable
private fun PatternCard(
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
            .shadow(2.dp, RoundedCornerShape(12.dp))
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
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BackgroundMist),
                contentAlignment = Alignment.Center
            ) {
                if (previewBitmap != null) {
                    androidx.compose.foundation.Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "预览图",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                } else {
                    Text(
                        text = "🫘",
                        fontSize = 24.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 信息
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = pattern.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextCharcoal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${pattern.width} × ${pattern.height}",
                    fontSize = 14.sp,
                    color = TextSlate
                )
            }

            // 操作按钮
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (pattern.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = if (pattern.isFavorite) "取消收藏" else "收藏",
                    tint = if (pattern.isFavorite) RosePink else TextSlate
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "删除",
                    tint = TextSlate
                )
            }
        }
    }
}

/**
 * 空状态卡片
 */
@Composable
private fun EmptyStateCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "📭",
                fontSize = 48.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "还没有作品",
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
}
