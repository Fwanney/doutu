package com.example.bean.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.bean.domain.model.Pattern
import org.json.JSONArray
import org.json.JSONObject

/**
 * 图纸本地存储
 */
class PatternStorage(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        "pattern_storage",
        Context.MODE_PRIVATE
    )

    /**
     * 保存图纸
     */
    fun savePattern(pattern: Pattern, name: String, imageUri: String? = null) {
        val patterns = getAllPatterns().toMutableList()

        val entity = PatternEntity(
            id = pattern.id.ifEmpty { System.currentTimeMillis().toString() },
            name = name,
            width = pattern.width,
            height = pattern.height,
            gridJson = gridToJson(pattern.grid),
            colorStatsJson = statsToJson(pattern.colorStats),
            imageUri = imageUri,
            createdAt = System.currentTimeMillis()
        )

        patterns.add(0, entity) // 添加到列表开头

        savePatternsList(patterns)
    }

    /**
     * 获取所有图纸
     */
    fun getAllPatterns(): List<PatternEntity> {
        val json = prefs.getString(KEY_PATTERNS, null) ?: return emptyList()
        return parsePatternsJson(json)
    }

    /**
     * 获取收藏的图纸
     */
    fun getFavoritePatterns(): List<PatternEntity> {
        return getAllPatterns().filter { it.isFavorite }
    }

    /**
     * 切换收藏状态
     */
    fun toggleFavorite(patternId: String) {
        val patterns = getAllPatterns().toMutableList()
        val index = patterns.indexOfFirst { it.id == patternId }

        if (index != -1) {
            patterns[index] = patterns[index].copy(
                isFavorite = !patterns[index].isFavorite
            )
            savePatternsList(patterns)
        }
    }

    /**
     * 删除图纸
     */
    fun deletePattern(patternId: String) {
        val patterns = getAllPatterns().toMutableList()
        patterns.removeAll { it.id == patternId }
        savePatternsList(patterns)
    }

    /**
     * 根据 ID 获取图纸
     */
    fun getPatternById(patternId: String): PatternEntity? {
        return getAllPatterns().find { it.id == patternId }
    }

    /**
     * 将 PatternEntity 转换为 Pattern
     */
    fun toPattern(entity: PatternEntity): Pattern {
        return Pattern(
            id = entity.id,
            name = entity.name,
            width = entity.width,
            height = entity.height,
            grid = parseGridJson(entity.gridJson),
            colorStats = parseStatsJson(entity.colorStatsJson),
            createdAt = entity.createdAt
        )
    }

    private fun savePatternsList(patterns: List<PatternEntity>) {
        val jsonArray = JSONArray()
        patterns.forEach { entity ->
            val obj = JSONObject().apply {
                put("id", entity.id)
                put("name", entity.name)
                put("width", entity.width)
                put("height", entity.height)
                put("gridJson", entity.gridJson)
                put("colorStatsJson", entity.colorStatsJson)
                put("imageUri", entity.imageUri ?: "")
                put("isFavorite", entity.isFavorite)
                put("createdAt", entity.createdAt)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString(KEY_PATTERNS, jsonArray.toString()).apply()
    }

    private fun parsePatternsJson(json: String): List<PatternEntity> {
        val patterns = mutableListOf<PatternEntity>()
        val jsonArray = JSONArray(json)

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            patterns.add(
                PatternEntity(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    width = obj.getInt("width"),
                    height = obj.getInt("height"),
                    gridJson = obj.getString("gridJson"),
                    colorStatsJson = obj.getString("colorStatsJson"),
                    imageUri = obj.getString("imageUri").ifEmpty { null },
                    isFavorite = obj.getBoolean("isFavorite"),
                    createdAt = obj.getLong("createdAt")
                )
            )
        }

        return patterns
    }

    private fun gridToJson(grid: List<List<String>>): String {
        val jsonArray = JSONArray()
        grid.forEach { row ->
            val rowArray = JSONArray()
            row.forEach { colorId ->
                rowArray.put(colorId)
            }
            jsonArray.put(rowArray)
        }
        return jsonArray.toString()
    }

    private fun parseGridJson(json: String): List<List<String>> {
        val grid = mutableListOf<List<String>>()
        val jsonArray = JSONArray(json)

        for (i in 0 until jsonArray.length()) {
            val rowArray = jsonArray.getJSONArray(i)
            val row = mutableListOf<String>()
            for (j in 0 until rowArray.length()) {
                row.add(rowArray.getString(j))
            }
            grid.add(row)
        }

        return grid
    }

    private fun statsToJson(stats: Map<String, Int>): String {
        val obj = JSONObject()
        stats.forEach { (colorId, count) ->
            obj.put(colorId, count)
        }
        return obj.toString()
    }

    private fun parseStatsJson(json: String): Map<String, Int> {
        val stats = mutableMapOf<String, Int>()
        val obj = JSONObject(json)

        obj.keys().forEach { key ->
            stats[key] = obj.getInt(key)
        }

        return stats
    }

    companion object {
        private const val KEY_PATTERNS = "patterns_list"

        @Volatile
        private var instance: PatternStorage? = null

        fun getInstance(context: Context): PatternStorage {
            return instance ?: synchronized(this) {
                instance ?: PatternStorage(context).also { instance = it }
            }
        }
    }
}
