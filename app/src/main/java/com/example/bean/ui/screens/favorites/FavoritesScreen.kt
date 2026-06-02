package com.example.bean.ui.screens.favorites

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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
 * 收藏页面
 */
@Composable
fun FavoritesScreen(
    onNavigateToPatternDetail: (String) -> Unit
) {
    val context = LocalContext.current
    val storage = remember { PatternStorage.getInstance(context) }
    var favoritePatterns by remember { mutableStateOf<List<PatternEntity>>(emptyList()) }

    LaunchedEffect(Unit) {
        favoritePatterns = storage.getFavoritePatterns()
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
            // 顶部标题
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "我的收藏",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextCharcoal,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
            }

            if (favoritePatterns.isEmpty()) {
                // 空状态
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = RosePink.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "还没有收藏的图纸",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextCharcoal
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "在首页点击 ❤️ 收藏喜欢的图纸",
                            fontSize = 14.sp,
                            color = TextSlate
                        )
                    }
                }
            } else {
                // 收藏列表
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "共 ${favoritePatterns.size} 个收藏",
                            fontSize = 14.sp,
                            color = TextSlate,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    items(favoritePatterns) { pattern ->
                        FavoriteCard(
                            pattern = pattern,
                            storage = storage,
                            onRemoveFavorite = {
                                storage.toggleFavorite(pattern.id)
                                favoritePatterns = storage.getFavoritePatterns()
                            },
                            onDelete = {
                                storage.deletePattern(pattern.id)
                                favoritePatterns = storage.getFavoritePatterns()
                            },
                            onClick = {
                                onNavigateToPatternDetail(pattern.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * 收藏卡片（显示预览小图）
 */
@Composable
private fun FavoriteCard(
    pattern: PatternEntity,
    storage: PatternStorage,
    onRemoveFavorite: () -> Unit,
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
            // 预览图（显示用户上传的图片或生成的图纸）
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
                    Text(
                        text = "🫘",
                        fontSize = 28.sp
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
                IconButton(onClick = onRemoveFavorite) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "取消收藏",
                        tint = RosePink,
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
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}
