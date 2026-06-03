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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bean.data.palette.ArtkalPalette
import com.example.bean.domain.model.BoardSize
import com.example.bean.domain.model.ScaleMode
import com.example.bean.ui.theme.*
import com.example.bean.util.PreferenceUtil

/**
 * 设置页面
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen() {
    val context = LocalContext.current

    var showSizeDialog by remember { mutableStateOf(false) }
    var showScaleModeDialog by remember { mutableStateOf(false) }
    var selectedSize by remember { mutableStateOf(BoardSize.MEDIUM) }
    var selectedScaleMode by remember { mutableStateOf(ScaleMode.FIT) }
    var selectedPalette by remember { mutableStateOf("MARD 漫漫通用版") }
    var selectedSeries by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val artkalPalette = ArtkalPalette.palette
    val allColorIds = remember { artkalPalette.colors.map { it.id } }

    // 自定义颜色选中状态（用户拥有的颜色）
    // 从PreferenceUtil加载，如果没有则默认全选
    val ownedColors = remember {
        val savedColors = PreferenceUtil.getOwnedColors(context, allColorIds)
        mutableStateMapOf<String, Boolean>().apply {
            allColorIds.forEach { id ->
                this[id] = savedColors.contains(id)
            }
        }
    }

    // 色系列表（MARD色板）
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

    // 筛选颜色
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
                    subtitle = "$selectedPalette (${artkalPalette.colors.size}色)",
                    onClick = { }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 我的颜色
            SettingsSection(title = "🎨 我的颜色") {
                Text(
                    text = "勾选你拥有的颜色，生成图纸时只会使用这些颜色",
                    fontSize = 14.sp,
                    color = TextSlate,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = "🔒 基础色（绿色边框）默认选中且不可取消",
                    fontSize = 12.sp,
                    color = SageGreen,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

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

                // 快捷操作
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = {
                            // 全选当前筛选的颜色
                            filteredColors.forEach { ownedColors[it.id] = true }
                            // 保存到PreferenceUtil
                            PreferenceUtil.setOwnedColors(context, ownedColors.filter { it.value }.keys)
                        }
                    ) {
                        Text("全选当前", color = OxfordBlue)
                    }

                    TextButton(
                        onClick = {
                            // 清空非基础色，基础色始终保留
                            ownedColors.forEach { (id, _) ->
                                if (!PreferenceUtil.isBaseColor(id)) {
                                    ownedColors[id] = false
                                }
                            }
                            // 保存到PreferenceUtil
                            PreferenceUtil.setOwnedColors(context, ownedColors.filter { it.value }.keys)
                        }
                    ) {
                        Text("清空", color = TextSlate)
                    }

                    TextButton(
                        onClick = {
                            // 选择常用基础色（MARD色板）
                            // 先清空非基础色
                            ownedColors.forEach { (id, _) ->
                                if (!PreferenceUtil.isBaseColor(id)) {
                                    ownedColors[id] = false
                                }
                            }
                            // 基础色始终选中
                            PreferenceUtil.BASE_COLORS.forEach {
                                ownedColors[it] = true
                            }
                            // 保存到PreferenceUtil
                            PreferenceUtil.setOwnedColors(context, ownedColors.filter { it.value }.keys)
                        }
                    ) {
                        Text("基础色", color = SageGreen)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 色系筛选
                Text(
                    text = "按色系筛选：",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextCharcoal,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // 全部
                    FilterChip(
                        text = "全部 (${artkalPalette.colors.size})",
                        isSelected = selectedSeries == null,
                        onClick = { selectedSeries = null }
                    )

                    // 各色系
                    seriesList.forEach { (prefix, name) ->
                        val count = ArtkalPalette.getSeriesColorCount(prefix)
                        if (count > 0) {
                            FilterChip(
                                text = "$name ($count)",
                                isSelected = selectedSeries == prefix,
                                onClick = {
                                    selectedSeries = if (selectedSeries == prefix) null else prefix
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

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

                        val isOwned = ownedColors[color.id] == true
                        val isBase = PreferenceUtil.isBaseColor(color.id)

                        ColorChip(
                            color = chipColor,
                            colorId = color.id,
                            colorName = color.name,
                            isOwned = isOwned,
                            isBaseColor = isBase,
                            onClick = {
                                // 基础色不能取消选择
                                if (isBase) return@ColorChip

                                if (isOwned) {
                                    ownedColors[color.id] = false
                                } else {
                                    ownedColors[color.id] = true
                                }
                                // 保存到PreferenceUtil
                                PreferenceUtil.setOwnedColors(context, ownedColors.filter { it.value }.keys)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 统计信息
                val ownedCount = ownedColors.count { it.value }
                val baseColorCount = PreferenceUtil.BASE_COLORS.size
                Text(
                    text = "已选择 $ownedCount / ${artkalPalette.colors.size} 种颜色（含 $baseColorCount 种基础色）",
                    fontSize = 14.sp,
                    color = OxfordBlue,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 色板说明
            SettingsSection(title = "📚 MARD 漫漫拼豆色板") {
                Text(
                    text = "国产拼豆标准色卡，包含 ${artkalPalette.colors.size} 种颜色",
                    fontSize = 14.sp,
                    color = TextSlate,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = "色系包含：",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextCharcoal,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                seriesList.forEach { (prefix, name) ->
                    val count = ArtkalPalette.getSeriesColorCount(prefix)
                    if (count > 0) {
                        Text(
                            text = "• $name：$count 色",
                            fontSize = 13.sp,
                            color = TextSlate,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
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
                    title = "色板",
                    subtitle = "MARD 漫漫通用版",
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
            .background(
                if (isSelected) OxfordBlue else Color.White
            )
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
 * 颜色芯片（显示格式化色号）
 */
@Composable
private fun ColorChip(
    color: Color,
    colorId: String,
    colorName: String,
    isOwned: Boolean,
    isBaseColor: Boolean = false,
    onClick: () -> Unit
) {
    // 格式化色号，去掉前导零
    val displayId = ArtkalPalette.formatColorId(colorId)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(52.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color)
                .then(
                    if (isBaseColor) {
                        // 基础色使用特殊边框（SageGreen色）
                        Modifier.border(3.dp, SageGreen, RoundedCornerShape(8.dp))
                    } else if (isOwned) {
                        Modifier.border(3.dp, OxfordBlue, RoundedCornerShape(8.dp))
                    } else {
                        Modifier.border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isOwned) {
                Icon(
                    imageVector = if (isBaseColor) Icons.Default.Lock else Icons.Default.Check,
                    contentDescription = if (isBaseColor) "基础色（不可取消）" else "已拥有",
                    tint = if (isLightColor(color)) Color.Black else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // 显示色号
        Text(
            text = displayId,
            fontSize = 10.sp,
            color = if (isBaseColor) SageGreen else TextSlate,
            fontWeight = if (isBaseColor) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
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
