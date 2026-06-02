package com.example.bean.ui.screens.export

import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bean.data.local.PatternStorage
import com.example.bean.data.palette.ArtkalPalette
import com.example.bean.ui.components.CuteGradientButton
import com.example.bean.ui.theme.*
import com.example.bean.util.ExportUtil

/**
 * 导出页面
 */
@Composable
fun ExportScreen(
    patternId: String,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val context = LocalContext.current
    val storage = remember { PatternStorage.getInstance(context) }
    val artkalPalette = remember { ArtkalPalette.palette }
    var showSnackbar by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf("") }
    var showColorId by remember { mutableStateOf(true) }  // 默认显示色号

    val patternEntity = remember { storage.getPatternById(patternId) }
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
                    text = "导出图纸",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextCharcoal,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 成功图标
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(SageGreenLight, SageGreen)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "✅", fontSize = 40.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "图纸已就绪！",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextCharcoal
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "选择导出格式，开始你的拼豆之旅",
                    fontSize = 16.sp,
                    color = TextSlate,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 导出设置
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "导出时显示色号",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextCharcoal
                            )
                            Text(
                                text = "开启后图片上会标注每个豆子的色号",
                                fontSize = 13.sp,
                                color = TextSlate
                            )
                        }

                        Switch(
                            checked = showColorId,
                            onCheckedChange = { showColorId = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = OxfordBlue,
                                checkedTrackColor = OxfordBlueLight
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 导出选项
                ExportOptionCard(
                    emoji = "🖼️",
                    title = "PNG 高清图片",
                    description = if (showColorId) "带网格和色号的完整图纸" else "带网格的完整图纸",
                    onClick = {
                        if (pattern != null) {
                            val success = exportToPng(context, pattern, artkalPalette, showColorId)
                            snackbarMessage = if (success) "已保存到相册" else "导出失败"
                            showSnackbar = true
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                ExportOptionCard(
                    emoji = "📋",
                    title = "复制统计文本",
                    description = "复制颜色用量统计到剪贴板",
                    onClick = {
                        if (pattern != null) {
                            val statsText = ExportUtil.generateStatsText(pattern, artkalPalette)
                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            val clip = android.content.ClipData.newPlainText("拼豆统计", statsText)
                            clipboard.setPrimaryClip(clip)
                            snackbarMessage = "已复制到剪贴板"
                            showSnackbar = true
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 快捷操作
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
                            text = "⚡ 快捷操作",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = OxfordBlue,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            QuickAction(
                                emoji = "🔄",
                                label = "重新生成",
                                onClick = onNavigateBack
                            )

                            QuickAction(
                                emoji = "🏠",
                                label = "返回首页",
                                onClick = onNavigateToHome
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Snackbar
        if (showSnackbar) {
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                action = {
                    Text(
                        text = "确定",
                        color = OxfordBlueLight,
                        modifier = Modifier.clickable { showSnackbar = false }
                    )
                }
            ) {
                Text(text = snackbarMessage)
            }
        }
    }
}

/**
 * 导出选项卡片
 */
@Composable
private fun ExportOptionCard(
    emoji: String,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = emoji,
                fontSize = 32.sp,
                modifier = Modifier.padding(end = 16.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextCharcoal
                )
                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = TextSlate
                )
            }

            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = null,
                tint = OxfordBlue,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * 快捷操作
 */
@Composable
private fun QuickAction(
    emoji: String,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Text(text = emoji, fontSize = 28.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            color = TextCharcoal
        )
    }
}

/**
 * 导出为 PNG
 */
private fun exportToPng(
    context: android.content.Context,
    pattern: com.example.bean.domain.model.Pattern,
    palette: com.example.bean.domain.model.Palette,
    showColorId: Boolean
): Boolean {
    return try {
        val bitmap = ExportUtil.createPatternBitmap(pattern, palette, 30, showColorId)
        saveBitmapToGallery(context, bitmap, "拼豆图纸_${System.currentTimeMillis()}")
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

/**
 * 保存 Bitmap 到相册
 */
private fun saveBitmapToGallery(context: android.content.Context, bitmap: Bitmap, fileName: String) {
    val outputStream: java.io.OutputStream?

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val contentValues = android.content.ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "$fileName.png")
            put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
        }

        val uri = context.contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            contentValues
        )

        outputStream = uri?.let { context.contentResolver.openOutputStream(it) }
    } else {
        val imagesDir = Environment.getExternalStoragePublicDirectory(
            Environment.DIRECTORY_PICTURES
        )
        val image = java.io.File(imagesDir, "$fileName.png")
        outputStream = java.io.FileOutputStream(image)
    }

    outputStream?.use { stream ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
    }
}
