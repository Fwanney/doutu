package com.example.bean.data.local

/**
 * 图纸实体 - 用于本地存储
 */
data class PatternEntity(
    val id: String,
    val name: String,
    val width: Int,
    val height: Int,
    val gridJson: String,          // 网格数据的 JSON 字符串
    val colorStatsJson: String,    // 颜色统计的 JSON 字符串
    val imageUri: String?,         // 原始图片 URI
    val previewImagePath: String?, // 预览图片路径（用于收藏显示）
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false, // 是否为自定义图纸
    val createdAt: Long = System.currentTimeMillis()
)
