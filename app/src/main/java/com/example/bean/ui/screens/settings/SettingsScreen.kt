package com.example.bean.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bean.data.palette.ArtkalPalette
import com.example.bean.domain.model.BoardSize
import com.example.bean.domain.model.ScaleMode
import com.example.bean.ui.theme.*

/**
 * 设置页面
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen() {
    var selectedColorId by remember { mutableStateOf<String?>(null) }
    var showSizeDialog by remember { mutableStateOf(false) }
    var showScaleModeDialog by remember { mutableStateOf(false) }
    var selectedSize by remember { mutableStateOf(BoardSize.MEDIUM) }
    var selectedScaleMode by remember { mutableStateOf(ScaleMode.FIT) }
    var selectedPalette by remember { mutableStateOf("Artkal 标准色板") }

    // 自定义颜色选中状态（用户拥有的颜色）
    val ownedColors = remember { mutableStateMapOf<String, Boolean>() }

    val artkalPalette = ArtkalPalette.palette

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BackgroundIvory, BackgroundMist)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // 标题
            Text(
                text = "设置",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextCharcoal,
                modifier = Modifier.padding(vertical = 16.dp)
            )

            // 默认设置
            SettingsSection(title = "⚙️ 默认设置") {
                SettingsItem(
                    icon = Icons.Default.Settings,
                    title = "默认尺寸",
                    subtitle = selectedSize.displayName,
                    onClick = { showSizeDialog = true }
                )

                SettingsItem(
                    icon = Icons.Default.Settings,
                    title = "默认缩放模式",
                    subtitle = selectedScaleMode.displayName,
                    onClick = { showScaleModeDialog = true }
                )

                SettingsItem(
                    icon = Icons.Default.Settings,
                    title = "色板品牌",
                    subtitle = selectedPalette,
                    onClick = { /* 切换色板品牌 */ }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 我的颜色（自定义颜色）
            SettingsSection(title = "🎨 我的颜色") {
                Text(
                    text = "勾选你拥有的颜色，生成图纸时只会使用这些颜色",
                    fontSize = 14.sp,
                    color = TextSlate,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // 快捷操作
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = {
                            artkalPalette.colors.forEach { ownedColors[it.id] = true }
                        }
                    ) {
                        Text("全选", color = OxfordBlue)
                    }

                    TextButton(
                        onClick = {
                            ownedColors.clear()
                        }
                    ) {
                        Text("清空", color = TextSlate)
                    }

                    TextButton(
                        onClick = {
                            // 选择常用颜色
                            ownedColors.clear()
                            listOf("A01", "A02", "A03", "A04", "A05", "B01", "B02", "B03",
                                "C01", "C02", "C03", "D01", "D02", "D03", "E01", "E02",
                                "E03", "F01", "F02", "G01", "H01", "I01", "I02", "I03").forEach {
                                ownedColors[it] = true
                            }
                        }
                    ) {
                        Text("常用色", color = SageGreen)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 颜色网格
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    artkalPalette.colors.forEach { color ->
                        val chipColor = try {
                            Color(android.graphics.Color.parseColor(color.hex))
                        } catch (e: Exception) {
                            Color.Gray
                        }

                        val isOwned = ownedColors[color.id] == true

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(chipColor)
                                .then(
                                    if (isOwned) {
                                        Modifier.border(3.dp, OxfordBlue, RoundedCornerShape(8.dp))
                                    } else {
                                        Modifier.border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                                    }
                                )
                                .clickable {
                                    if (isOwned) {
                                        ownedColors.remove(color.id)
                                    } else {
                                        ownedColors[color.id] = true
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isOwned) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "已拥有",
                                    tint = if (isLightColor(chipColor)) Color.Black else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 统计信息
                val ownedCount = ownedColors.count { it.value }
                Text(
                    text = "已选择 $ownedCount 种颜色",
                    fontSize = 14.sp,
                    color = OxfordBlue,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 色板说明
            SettingsSection(title = "📚 色板说明") {
                Text(
                    text = "不同品牌的拼豆颜色不同，选择你使用的品牌：",
                    fontSize = 14.sp,
                    color = TextSlate,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                PaletteInfoItem(
                    brand = "Artkal",
                    description = "国内主流品牌，颜色丰富（90+色），性价比高",
                    isSelected = selectedPalette == "Artkal 标准色板",
                    onClick = { selectedPalette = "Artkal 标准色板" }
                )

                PaletteInfoItem(
                    brand = "Perler",
                    description = "北美主流品牌，经典款式（60+色）",
                    isSelected = selectedPalette == "Perler Beads",
                    onClick = { selectedPalette = "Perler Beads" }
                )

                PaletteInfoItem(
                    brand = "Hama",
                    description = "欧洲主流品牌，品质优良（50+色）",
                    isSelected = selectedPalette == "Hama Beads",
                    onClick = { selectedPalette = "Hama Beads" }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 关于
            SettingsSection(title = "ℹ️ 关于") {
                SettingsItem(
                    icon = Icons.Default.Info,
                    title = "版本",
                    subtitle = "1.0.0",
                    onClick = { }
                )

                SettingsItem(
                    icon = Icons.Default.Info,
                    title = "开发者",
                    subtitle = "Bean Studio",
                    onClick = { }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 底部说明
            Text(
                text = "拼豆图纸生成器 v1.0.0\n用心制作每一个图案 🎨",
                fontSize = 13.sp,
                color = TextSlate,
                lineHeight = 20.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }

    // 尺寸选择对话框
    if (showSizeDialog) {
        SizeSelectionDialog(
            currentSize = selectedSize,
            onSizeSelected = {
                selectedSize = it
                showSizeDialog = false
            },
            onDismiss = { showSizeDialog = false }
        )
    }

    // 缩放模式选择对话框
    if (showScaleModeDialog) {
        ScaleModeSelectionDialog(
            currentMode = selectedScaleMode,
            onModeSelected = {
                selectedScaleMode = it
                showScaleModeDialog = false
            },
            onDismiss = { showScaleModeDialog = false }
        )
    }
}

/**
 * 色板信息项
 */
@Composable
private fun PaletteInfoItem(
    brand: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isSelected) OxfordBlue.copy(alpha = 0.1f) else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (isSelected) OxfordBlue else Color.LightGray)
                .then(
                    if (isSelected) Modifier.border(2.dp, OxfordBlueDark, CircleShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "已选择",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = brand,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextCharcoal
            )
            Text(
                text = description,
                fontSize = 13.sp,
                color = TextSlate
            )
        }
    }
}

/**
 * 尺寸选择对话框
 */
@Composable
private fun SizeSelectionDialog(
    currentSize: BoardSize,
    onSizeSelected: (BoardSize) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "选择默认尺寸",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = OxfordBlue
            )
        },
        text = {
            Column {
                BoardSize.entries.forEach { size ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (size == currentSize) OxfordBlue.copy(alpha = 0.1f) else Color.Transparent
                            )
                            .clickable { onSizeSelected(size) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(
                                    if (size == currentSize) OxfordBlue else Color.LightGray
                                )
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = size.displayName,
                            fontSize = 16.sp,
                            color = TextCharcoal
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = TextSlate)
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}

/**
 * 缩放模式选择对话框
 */
@Composable
private fun ScaleModeSelectionDialog(
    currentMode: ScaleMode,
    onModeSelected: (ScaleMode) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "选择缩放模式",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = OxfordBlue
            )
        },
        text = {
            Column {
                ScaleMode.entries.forEach { mode ->
                    val emoji = when (mode) {
                        ScaleMode.FIT -> "⬜"
                        ScaleMode.FILL -> "🔲"
                        ScaleMode.STRETCH -> "↔️"
                    }
                    val description = when (mode) {
                        ScaleMode.FIT -> "保持比例，可能留白"
                        ScaleMode.FILL -> "保持比例，可能裁边"
                        ScaleMode.STRETCH -> "强制拉伸，可能变形"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (mode == currentMode) SageGreen.copy(alpha = 0.1f) else Color.Transparent
                            )
                            .clickable { onModeSelected(mode) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = emoji, fontSize = 24.sp)

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = mode.displayName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextCharcoal
                            )
                            Text(
                                text = description,
                                fontSize = 13.sp,
                                color = TextSlate
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = TextSlate)
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}

/**
 * 设置区域
 */
@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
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
                .padding(16.dp)
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = OxfordBlue,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}

/**
 * 设置项
 */
@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SageGreen,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextCharcoal
            )
            Text(
                text = subtitle,
                fontSize = 14.sp,
                color = TextSlate
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = TextSlate.copy(alpha = 0.5f),
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * 判断颜色是否为浅色
 */
private fun isLightColor(color: Color): Boolean {
    val luminance = 0.299 * color.red + 0.587 * color.green + 0.114 * color.blue
    return luminance > 0.5
}
