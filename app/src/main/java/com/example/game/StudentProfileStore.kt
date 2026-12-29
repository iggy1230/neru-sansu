package com.example.game

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/** Full persisted progress & Student ID record for a single sibling account (max 3 per device). */
data class StoredStudentProfile(
    val id: String,
    val name: String,
    val studentNumber: String,
    val bestScore: Int = 0,
    val survivalBestQuestions: Int = 0,
    val tableStars: Map<Int, Int> = emptyMap(),
    val weakQuestions: Map<String, Int> = emptyMap(),
    val cellStats: Map<String, CellStat> = emptyMap(),
    val stampLastDate: String? = null,
    val stampStreak: Int = 0,
    val stampTotal: Int = 0,
    val stampHistory: Set<String> = emptySet(),
    val equippedAccessoryId: String = NeruAccessory.NONE.id,
    val equippedTitleId: String = NeruTitle.BEGINNER.id,
) {
    val totalTableStars: Int
        get() = (1..9).sumOf { (tableStars[it] ?: 0).coerceIn(0, 3) }

    fun toSummary(todayKey: String, yesterdayKey: String): StudentProfileSummary {
        val effStreak = if (stampLastDate == todayKey || stampLastDate == yesterdayKey) stampStreak else 0
        val acc = NeruAccessory.fromId(equippedAccessoryId).let {
            if (it.isUnlocked(stampTotal, effStreak, totalTableStars, bestScore, survivalBestQuestions)) it
            else NeruAccessory.NONE
        }
        val title = NeruTitle.fromId(equippedTitleId).let {
            if (it.isUnlocked(stampTotal, effStreak, totalTableStars, bestScore, survivalBestQuestions)) it
            else NeruTitle.BEGINNER
        }
        return StudentProfileSummary(
            id = id,
            name = name,
            studentNumber = studentNumber,
            totalStars = totalTableStars,
            stampTotal = stampTotal,
            equippedAccessory = acc,
            equippedTitle = title,
        )
    }
}

/**
 * Manages up to [MAX_PROFILES] (3) Student ID profiles inside SharedPreferences,
 * migrating single-profile legacy data seamlessly on first run.
 */
object StudentProfileStore {
    const val MAX_PROFILES = 3
    private const val KEY_PROFILES_JSON = "student_profiles_v1"
    private const val KEY_ACTIVE_PROFILE_ID = "active_student_profile_id"

    data class Snapshot(
        val profiles: List<StoredStudentProfile>,
        val activeProfileId: String,
    ) {
        val activeProfile: StoredStudentProfile?
            get() = profiles.firstOrNull { it.id == activeProfileId } ?: profiles.firstOrNull()
    }

    fun load(
        prefs: SharedPreferences,
        legacyLoader: () -> StoredStudentProfile?,
    ): Snapshot {
        val raw = prefs.getString(KEY_PROFILES_JSON, null)
        val parsed = parseProfiles(raw)
        if (parsed.isNotEmpty()) {
            val savedActive = prefs.getString(KEY_ACTIVE_PROFILE_ID, null)
            val resolvedActive = if (parsed.any { it.id == savedActive }) {
                savedActive!!
            } else {
                parsed.first().id
            }
            return Snapshot(profiles = parsed.take(MAX_PROFILES), activeProfileId = resolvedActive)
        }
        val migrated = legacyLoader()
        return if (migrated != null) {
            val snap = Snapshot(profiles = listOf(migrated), activeProfileId = migrated.id)
            save(prefs, snap)
            snap
        } else {
            Snapshot(profiles = emptyList(), activeProfileId = "")
        }
    }

    fun save(prefs: SharedPreferences, snapshot: Snapshot) {
        prefs.edit()
            .putString(KEY_PROFILES_JSON, serializeProfiles(snapshot.profiles.take(MAX_PROFILES)))
            .putString(KEY_ACTIVE_PROFILE_ID, snapshot.activeProfileId)
            .apply()
    }

    fun nextStudentNumber(existing: List<StoredStudentProfile>): String {
        val used = existing.mapNotNull { it.studentNumber.toIntOrNull() }.toSet()
        var candidate = (used.maxOrNull() ?: 0) + 1
        if (candidate <= 0 || candidate > 9999) {
            candidate = (1..9999).firstOrNull { it !in used } ?: 1
        }
        return String.format(Locale.US, "%04d", candidate)
    }

    private fun parseProfiles(raw: String?): List<StoredStudentProfile> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").ifBlank { "p_${i + 1}" }
                    val name = obj.optString("name", "").trim()
                    if (name.isEmpty()) continue
                    val studentNo = obj.optString("studentNumber", "")
                        .ifBlank { String.format(Locale.US, "%04d", i + 1) }
                    add(
                        StoredStudentProfile(
                            id = id,
                            name = name,
                            studentNumber = studentNo,
                            bestScore = obj.optInt("bestScore", 0),
                            survivalBestQuestions = obj.optInt("survivalBestQuestions", 0),
                            tableStars = parseTableStars(obj.optString("tableStars", "")),
                            weakQuestions = parseWeakQuestions(obj.optString("weakQuestions", "")),
                            cellStats = parseCellStats(obj.optString("cellStats", "")),
                            stampLastDate = obj.optString("stampLastDate", "").ifBlank { null },
                            stampStreak = obj.optInt("stampStreak", 0),
                            stampTotal = obj.optInt("stampTotal", 0),
                            stampHistory = parseStampHistory(obj.optString("stampHistory", "")),
                            equippedAccessoryId = obj.optString("equippedAccessoryId", NeruAccessory.NONE.id),
                            equippedTitleId = obj.optString("equippedTitleId", NeruTitle.BEGINNER.id),
                        ),
                    )
                }
            }.take(MAX_PROFILES)
        }.getOrDefault(emptyList())
    }

    private fun serializeProfiles(profiles: List<StoredStudentProfile>): String {
        val arr = JSONArray()
        profiles.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("studentNumber", p.studentNumber)
                    put("bestScore", p.bestScore)
                    put("survivalBestQuestions", p.survivalBestQuestions)
                    put("tableStars", serializeTableStars(p.tableStars))
                    put("weakQuestions", serializeWeakQuestions(p.weakQuestions))
                    put("cellStats", serializeCellStats(p.cellStats))
                    put("stampLastDate", p.stampLastDate.orEmpty())
                    put("stampStreak", p.stampStreak)
                    put("stampTotal", p.stampTotal)
                    put("stampHistory", p.stampHistory.sorted().joinToString(","))
                    put("equippedAccessoryId", p.equippedAccessoryId)
                    put("equippedTitleId", p.equippedTitleId)
                },
            )
        }
        return arr.toString()
    }

    fun parseTableStars(raw: String?): Map<Int, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return buildMap {
            raw.split(',').forEach { entry ->
                val parts = entry.split(':')
                val table = parts.getOrNull(0)?.toIntOrNull()
                val stars = parts.getOrNull(1)?.toIntOrNull()
                if (table != null && table in 1..9 && stars != null && stars in 1..3) {
                    put(table, stars)
                }
            }
        }
    }

    fun serializeTableStars(map: Map<Int, Int>): String =
        map.entries
            .filter { it.key in 1..9 && it.value in 1..3 }
            .sortedBy { it.key }
            .joinToString(",") { "${it.key}:${it.value}" }

    fun parseWeakQuestions(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return buildMap {
            raw.split(',').forEach { entry ->
                val parts = entry.split(':')
                val key = parts.getOrNull(0)?.trim().orEmpty()
                val count = parts.getOrNull(1)?.toIntOrNull()
                val kParts = key.split('x')
                val l = kParts.getOrNull(0)?.toIntOrNull()
                val r = kParts.getOrNull(1)?.toIntOrNull()
                if (l != null && r != null && l in 1..9 && r in 1..9 && count != null && count > 0) {
                    put(key, count.coerceAtMost(GameEngine.WEAK_MAX_COUNT))
                }
            }
        }
    }

    fun serializeWeakQuestions(map: Map<String, Int>): String =
        map.entries
            .filter { it.value > 0 }
            .sortedBy { it.key }
            .joinToString(",") { "${it.key}:${it.value.coerceAtMost(GameEngine.WEAK_MAX_COUNT)}" }

    fun parseCellStats(raw: String?): Map<String, CellStat> {
        if (raw.isNullOrBlank()) return emptyMap()
        return buildMap {
            raw.split(',').forEach { entry ->
                val parts = entry.split(':')
                val key = parts.getOrNull(0)?.trim().orEmpty()
                val correct = parts.getOrNull(1)?.toIntOrNull() ?: return@forEach
                val wrong = parts.getOrNull(2)?.toIntOrNull() ?: return@forEach
                val kParts = key.split('x')
                val l = kParts.getOrNull(0)?.toIntOrNull()
                val r = kParts.getOrNull(1)?.toIntOrNull()
                if (l != null && r != null && l in 1..9 && r in 1..9 && correct >= 0 && wrong >= 0) {
                    put(key, CellStat(correct = correct, wrong = wrong))
                }
            }
        }
    }

    fun serializeCellStats(stats: Map<String, CellStat>): String =
        stats.entries
            .filter { it.value.total > 0 }
            .sortedBy { it.key }
            .joinToString(",") { "${it.key}:${it.value.correct}:${it.value.wrong}" }

    fun parseStampHistory(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        return raw.split(',').map { it.trim() }.filter { it.matches(Regex("""\d{4}-\d{2}-\d{2}""")) }.toSet()
    }
}
