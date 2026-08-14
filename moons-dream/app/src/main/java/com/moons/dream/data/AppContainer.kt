package com.moons.dream.data

import android.content.Context
import com.moons.dream.data.dao.DreamDao
import com.moons.dream.data.entity.DreamEntity
import com.moons.dream.data.model.LineItem
import com.moons.dream.domain.TojeongCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("moons_dream", Context.MODE_PRIVATE)

    val database: AppDatabase = AppDatabase.create(appContext)
    val dreamDao: DreamDao = database.dreamDao()

    val dreamRepository = DreamRepository(appContext, dreamDao, prefs)
    val lineRepository = LineRepository(appContext)
    val tojeongRepository = TojeongRepository(appContext)
}

class DreamRepository(
    private val context: Context,
    private val dreamDao: DreamDao,
    private val prefs: android.content.SharedPreferences,
) {
    private val seededKey = "dreams_seeded"

    suspend fun ensureSeeded() {
        if (prefs.getBoolean(seededKey, false) && dreamDao.count() > 0) return
        withContext(Dispatchers.IO) {
            dreamDao.insertAll(loadDreamsFromAssets())
            prefs.edit().putBoolean(seededKey, true).apply()
        }
    }

    fun search(query: String): Flow<List<DreamEntity>> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return kotlinx.coroutines.flow.flowOf(emptyList())
        }
        // Legacy app used indexOf partial match; LIKE preserves that behavior for Korean text.
        return dreamDao.searchLike(trimmed)
    }

    private fun loadDreamsFromAssets(): List<DreamEntity> {
        val json = context.assets.open("dreams.json").bufferedReader().use { it.readText() }
        val array = JSONArray(json)
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    DreamEntity(
                        keyword = obj.getString("keyword"),
                        interpretation = obj.getString("interpretation"),
                        fullText = obj.getString("fullText"),
                    ),
                )
            }
        }
    }
}

class LineRepository(private val context: Context) {
    private var cache: List<LineItem>? = null

    fun getLines(): List<LineItem> {
        cache?.let { return it }
        val json = context.assets.open("lines.json").bufferedReader().use { it.readText() }
        val array = JSONArray(json)
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    LineItem(
                        id = obj.getInt("id"),
                        title = obj.getString("title"),
                        body = obj.getString("body").replace("\\n", "\n"),
                        imageRes = if (obj.isNull("imageRes")) null else obj.getString("imageRes"),
                    ),
                )
            }
        }.also { cache = it }
    }

    fun getLine(id: Int): LineItem? = getLines().find { it.id == id }
}

class TojeongRepository(context: Context) {
    private val fortunes: Map<String, String>
    private val calculator: TojeongCalculator

    init {
        val tablesJson = context.assets.open("tojeong_tables.json").bufferedReader().use { it.readText() }
        val tables = JSONObject(tablesJson)
        val monthMap = tables.getJSONObject("month").let { obj ->
            obj.keys().asSequence().associate { key -> key.toInt() to obj.getInt(key) }
        }
        val dayMap = tables.getJSONObject("day").let { monthObj ->
            monthObj.keys().asSequence().associate { monthKey ->
                val dayObj = monthObj.getJSONObject(monthKey)
                monthKey.toInt() to dayObj.keys().asSequence().associate { dayKey ->
                    dayKey.toInt() to dayObj.getInt(dayKey)
                }
            }
        }
        calculator = TojeongCalculator(monthMap, dayMap)

        val fortunesJson = context.assets.open("tojeong_fortunes.json").bufferedReader().use { it.readText() }
        val fortunesObj = JSONObject(fortunesJson)
        fortunes = fortunesObj.keys().asSequence().associateWith { fortunesObj.getString(it) }
    }

    fun calculate(birthYear: Int, month: Int, day: Int): String? =
        calculator.calculate(birthYear, month, day)

    fun getFortune(code: String): String? = fortunes[code]
}
