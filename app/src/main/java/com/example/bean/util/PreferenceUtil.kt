package com.example.bean.util

import android.content.Context
import android.content.SharedPreferences

/**
 * 偏好设置工具类
 */
object PreferenceUtil {

    private const val PREF_NAME = "bean_preferences"
    private const val KEY_RECENT_PROJECTS = "recent_projects"
    private const val KEY_DEFAULT_BOARD_SIZE = "default_board_size"
    private const val KEY_DEFAULT_SCALE_MODE = "default_scale_mode"
    private const val KEY_DEFAULT_PALETTE = "default_palette"
    private const val KEY_OWNED_COLORS = "owned_colors"
    private const val KEY_BASE_COLORS_SELECTED = "base_colors_selected"

    // 基础色列表（用户不可取消）
    val BASE_COLORS = listOf(
        "A01", "A02", "A03", "A06", "B02", "B05", "B06", "B07",
        "C05", "C06", "C07", "D04", "D05", "E02", "E04", "E05",
        "F05", "F06", "G02", "G03", "H02", "H03", "H04", "H07"
    )

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    /**
     * 获取默认拼豆板尺寸
     */
    fun getDefaultBoardSize(context: Context): String {
        return getPreferences(context).getString(KEY_DEFAULT_BOARD_SIZE, "MEDIUM") ?: "MEDIUM"
    }

    /**
     * 设置默认拼豆板尺寸
     */
    fun setDefaultBoardSize(context: Context, size: String) {
        getPreferences(context).edit().putString(KEY_DEFAULT_BOARD_SIZE, size).apply()
    }

    /**
     * 获取默认缩放模式
     */
    fun getDefaultScaleMode(context: Context): String {
        return getPreferences(context).getString(KEY_DEFAULT_SCALE_MODE, "FIT") ?: "FIT"
    }

    /**
     * 设置默认缩放模式
     */
    fun setDefaultScaleMode(context: Context, mode: String) {
        getPreferences(context).edit().putString(KEY_DEFAULT_SCALE_MODE, mode).apply()
    }

    /**
     * 获取默认色板
     */
    fun getDefaultPalette(context: Context): String {
        return getPreferences(context).getString(KEY_DEFAULT_PALETTE, "artkal") ?: "artkal"
    }

    /**
     * 设置默认色板
     */
    fun setDefaultPalette(context: Context, palette: String) {
        getPreferences(context).edit().putString(KEY_DEFAULT_PALETTE, palette).apply()
    }

    /**
     * 保存最近项目
     */
    fun saveRecentProject(context: Context, projectId: String) {
        val projects = getRecentProjects(context).toMutableList()
        projects.remove(projectId)
        projects.add(0, projectId)

        // 只保留最近 10 个
        val recentProjects = projects.take(10)

        getPreferences(context).edit()
            .putStringSet(KEY_RECENT_PROJECTS, recentProjects.toSet())
            .apply()
    }

    /**
     * 获取最近项目列表
     */
    fun getRecentProjects(context: Context): List<String> {
        return getPreferences(context)
            .getStringSet(KEY_RECENT_PROJECTS, emptySet())
            ?.toList() ?: emptyList()
    }

    /**
     * 清除所有偏好设置
     */
    fun clearAll(context: Context) {
        getPreferences(context).edit().clear().apply()
    }

    /**
     * 获取用户拥有的颜色列表
     * 如果未设置过，返回默认全选（所有颜色）
     */
    fun getOwnedColors(context: Context, allColorIds: List<String>): Set<String> {
        val prefs = getPreferences(context)
        return if (prefs.contains(KEY_OWNED_COLORS)) {
            prefs.getStringSet(KEY_OWNED_COLORS, emptySet()) ?: emptySet()
        } else {
            // 默认全选所有颜色
            allColorIds.toSet()
        }
    }

    /**
     * 保存用户拥有的颜色列表
     */
    fun setOwnedColors(context: Context, colorIds: Set<String>) {
        getPreferences(context).edit()
            .putStringSet(KEY_OWNED_COLORS, colorIds)
            .apply()
    }

    /**
     * 检查是否已初始化颜色配置
     */
    fun isColorsInitialized(context: Context): Boolean {
        return getPreferences(context).contains(KEY_OWNED_COLORS)
    }

    /**
     * 初始化默认颜色配置（全选所有颜色）
     */
    fun initializeDefaultColors(context: Context, allColorIds: List<String>) {
        if (!isColorsInitialized(context)) {
            setOwnedColors(context, allColorIds.toSet())
        }
    }

    /**
     * 检查颜色是否为基础色
     */
    fun isBaseColor(colorId: String): Boolean {
        return BASE_COLORS.contains(colorId)
    }
}
