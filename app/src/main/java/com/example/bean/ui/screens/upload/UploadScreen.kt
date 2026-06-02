package com.example.bean.ui.screens.upload

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.bean.domain.model.BoardSize
import com.example.bean.domain.model.ScaleMode
import com.example.bean.ui.components.CuteGradientButton
import com.example.bean.ui.theme.*

/**
 * 图片上传页面
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UploadScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPreview: (String, Int, Int, String) -> Unit
) {
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedBoardSize by remember { mutableStateOf(BoardSize.MEDIUM) }
    var customWidth by remember { mutableFloatStateOf(29f) }
    var customHeight by remember { mutableFloatStateOf(29f) }
    var selectedScaleMode by remember { mutableStateOf(ScaleMode.FIT) }
    var isCustomSize by remember { mutableStateOf(false) }

    // 相册选择器
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedImageUri = it }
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
                    text = "选择图片",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextCharcoal,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
            ) {
                // 图片预览
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .shadow(4.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(2.dp, OxfordBlueLight, RoundedCornerShape(16.dp))
                        .clickable { galleryLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedImageUri != null) {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = "选择的图片",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "📸",
                                fontSize = 48.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "点击选择图片",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = OxfordBlue
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "支持 JPG、PNG、WEBP 格式",
                                fontSize = 14.sp,
                                color = TextSlate
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 拼豆板尺寸
                CardSection(title = "📏 拼豆板尺寸") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BoardSize.entries.forEach { size ->
                            SizeChip(
                                text = size.displayName,
                                isSelected = size == selectedBoardSize && !isCustomSize,
                                onClick = {
                                    selectedBoardSize = size
                                    isCustomSize = false
                                }
                            )
                        }

                        SizeChip(
                            text = "自定义",
                            isSelected = isCustomSize,
                            onClick = { isCustomSize = true }
                        )
                    }

                    if (isCustomSize) {
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "宽度: ${customWidth.toInt()}",
                            fontSize = 14.sp,
                            color = TextCharcoal
                        )
                        Slider(
                            value = customWidth,
                            onValueChange = { customWidth = it },
                            valueRange = 5f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = OxfordBlue,
                                activeTrackColor = OxfordBlueLight
                            )
                        )

                        Text(
                            text = "高度: ${customHeight.toInt()}",
                            fontSize = 14.sp,
                            color = TextCharcoal
                        )
                        Slider(
                            value = customHeight,
                            onValueChange = { customHeight = it },
                            valueRange = 5f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = SageGreen,
                                activeTrackColor = SageGreenLight
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 缩放模式
                CardSection(title = "🔄 缩放模式") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ScaleMode.entries.forEach { mode ->
                            ScaleModeItem(
                                mode = mode,
                                isSelected = mode == selectedScaleMode,
                                onClick = { selectedScaleMode = mode }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 生成按钮
                CuteGradientButton(
                    text = "生成图纸 ✨",
                    onClick = {
                        selectedImageUri?.let { uri ->
                            val width = if (isCustomSize) customWidth.toInt() else selectedBoardSize.width
                            val height = if (isCustomSize) customHeight.toInt() else selectedBoardSize.height
                            onNavigateToPreview(
                                uri.toString(),
                                width,
                                height,
                                selectedScaleMode.name
                            )
                        }
                    },
                    enabled = selectedImageUri != null,
                    gradient = if (selectedImageUri != null) GradientOxford else listOf(Color.Gray, Color.LightGray)
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/**
 * 卡片区域
 */
@Composable
private fun CardSection(
    title: String,
    content: @Composable () -> Unit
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
            content()
        }
    }
}

/**
 * 尺寸芯片
 */
@Composable
private fun SizeChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) OxfordBlue else Color.White)
            .border(1.dp, if (isSelected) OxfordBlue else Color.LightGray, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color.White else TextCharcoal
        )
    }
}

/**
 * 缩放模式项
 */
@Composable
private fun ScaleModeItem(
    mode: ScaleMode,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val emoji = when (mode) {
        ScaleMode.FIT -> "⬜"
        ScaleMode.FILL -> "🔲"
        ScaleMode.STRETCH -> "↔️"
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) SageGreen.copy(alpha = 0.1f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Text(text = emoji, fontSize = 24.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = mode.displayName,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) SageGreen else TextCharcoal
        )
    }
}
