package com.example.bean.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.bean.ui.theme.BackgroundIvory
import com.example.bean.ui.theme.BackgroundMist

/**
 * 英伦风渐变背景
 */
@Composable
fun CuteGradientBackground(
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(BackgroundIvory, BackgroundMist),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(colors = colors)
            ),
        content = content
    )
}

/**
 * 蓝灰渐变背景
 */
@Composable
fun OxfordGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    CuteGradientBackground(
        modifier = modifier,
        colors = listOf(
            Color(0xFFF5F8FC),  // 淡蓝白
            Color(0xFFF8F8F5),  // 米白
            Color(0xFFFFFDF5)   // 奶白
        ),
        content = content
    )
}

/**
 * 绿色渐变背景
 */
@Composable
fun SageGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    CuteGradientBackground(
        modifier = modifier,
        colors = listOf(
            Color(0xFFF5FAF5),  // 淡绿白
            Color(0xFFF8F8F5),  // 米白
            Color(0xFFFFFDF5)   // 奶白
        ),
        content = content
    )
}
