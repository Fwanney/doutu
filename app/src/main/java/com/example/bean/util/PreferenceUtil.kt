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
}
