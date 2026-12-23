package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject

data class InAppNotificationItem(
    val id: String,
    val category: String, // Pengumuman / Jadwal / Kajian / Quotes / Tagihan / Penilaian / Kiriman
    val title: String,
    val body: String,
    val targetAudience: String,
    val routeName: String,
    val dateLabel: String,
    val timestampMs: Long,
    val isRead: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("category", category)
        put("title", title)
        put("body", body)
        put("targetAudience", targetAudience)
        put("routeName", routeName)
        put("dateLabel", dateLabel)
        put("timestampMs", timestampMs)
        put("isRead", isRead)
    }

    companion object {
        val categories: List<String> = listOf(
            "Semua",
            "Pengumuman",
            "Jadwal",
            "Kajian",
            "Quotes",
            "Tagihan",
            "Penilaian",
            "Kiriman"
        )

        fun encodeList(items: List<InAppNotificationItem>): String {
            val arr = JSONArray()
            items.take(80).forEach { arr.put(it.toJson()) }
            return arr.toString()
        }

        fun decodeList(raw: String): List<InAppNotificationItem> {
            if (raw.isBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val id = obj.optString("id")
                        if (id.isBlank()) continue
                        add(
                            InAppNotificationItem(
                                id = id,
                                category = obj.optString("category", "Pengumuman"),
                                title = obj.optString("title"),
                                body = obj.optString("body"),
                                targetAudience = obj.optString("targetAudience", "Semua Pengguna"),
                                routeName = obj.optString("routeName", AppRoute.PENGUMUMAN.name),
                                dateLabel = obj.optString("dateLabel"),
                                timestampMs = obj.optLong("timestampMs", 0L),
                                isRead = obj.optBoolean("isRead", false)
                            )
                        )
                    }
                }.sortedByDescending { it.timestampMs }
            }.getOrDefault(emptyList())
        }
    }
}
