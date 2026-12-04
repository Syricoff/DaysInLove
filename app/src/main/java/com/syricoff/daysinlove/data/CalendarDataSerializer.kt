package com.syricoff.daysinlove.data

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.syricoff.daysinlove.domain.models.CustomEvent
import com.syricoff.daysinlove.domain.models.EventCustomization
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.io.OutputStream

/**
 * Serialization for the typed calendar DataStore.
 *
 * The on-disk format is still human-readable JSON, but only this file knows
 * about it. The repository works exclusively with [CalendarData].
 */
object CalendarDataSerializer : Serializer<CalendarData> {

    override val defaultValue: CalendarData = CalendarData()

    override suspend fun readFrom(input: InputStream): CalendarData {
        val text = input.bufferedReader().use { it.readText() }
        if (text.isBlank()) return defaultValue
        return try {
            CalendarJsonCodec.decode(text)
        } catch (e: Exception) {
            throw CorruptionException("Unable to read calendar data", e)
        }
    }

    override suspend fun writeTo(t: CalendarData, output: OutputStream) {
        output.bufferedWriter().use { it.write(CalendarJsonCodec.encode(t)) }
    }
}

internal object CalendarJsonCodec {

    fun encode(data: CalendarData): String {
        val root = JSONObject()
        root.put("customizations", encodeCustomizations(data.customizations))
        root.put("customEvents", encodeCustomEvents(data.customEvents))
        return root.toString()
    }

    fun decode(raw: String): CalendarData {
        val root = JSONObject(raw)
        return CalendarData(
            customizations = root.optJSONObject("customizations")
                ?.let(::decodeCustomizations)
                ?: emptyMap(),
            customEvents = root.optJSONArray("customEvents")
                ?.let(::decodeCustomEvents)
                ?: emptyList()
        )
    }

    /** Legacy Preferences value: a JSON object keyed by eventKey. */
    fun decodeLegacyCustomizations(raw: String): Map<String, EventCustomization> =
        decodeCustomizations(JSONObject(raw))

    /** Legacy Preferences value: a JSON array of custom events. */
    fun decodeLegacyCustomEvents(raw: String): List<CustomEvent> =
        decodeCustomEvents(JSONArray(raw))

    private fun encodeCustomizations(
        customizations: Map<String, EventCustomization>
    ): JSONObject {
        val json = JSONObject()
        customizations.forEach { (key, value) ->
            json.put(
                key,
                JSONObject().apply {
                    value.customTitle?.let { put("customTitle", it) }
                    value.note?.let { put("note", it) }
                    value.googleCalendarEventId?.let { put("googleCalendarEventId", it) }
                    value.exportedAt?.let { put("exportedAt", it) }
                }
            )
        }
        return json
    }

    private fun decodeCustomizations(json: JSONObject): Map<String, EventCustomization> {
        return buildMap {
            json.keys().forEach { key ->
                val obj = json.optJSONObject(key) ?: return@forEach
                put(
                    key,
                    EventCustomization(
                        eventKey = key,
                        customTitle = obj.optString("customTitle").takeIf { it.isNotEmpty() },
                        note = obj.optString("note").takeIf { it.isNotEmpty() },
                        googleCalendarEventId = obj.optString("googleCalendarEventId")
                            .takeIf { it.isNotEmpty() },
                        exportedAt = obj.optLong("exportedAt", 0L).takeIf { it > 0L }
                    )
                )
            }
        }
    }

    private fun encodeCustomEvents(events: List<CustomEvent>): JSONArray {
        return JSONArray().apply {
            events.forEach { event ->
                put(
                    JSONObject().apply {
                        put("id", event.id)
                        event.widgetId?.let { put("widgetId", it) }
                        put("dateMillis", event.dateMillis)
                        put("title", event.title)
                        event.note?.let { put("note", it) }
                        event.googleCalendarEventId?.let { put("googleCalendarEventId", it) }
                        event.exportedAt?.let { put("exportedAt", it) }
                    }
                )
            }
        }
    }

    private fun decodeCustomEvents(json: JSONArray): List<CustomEvent> {
        return (0 until json.length()).mapNotNull { index ->
            val obj = json.optJSONObject(index) ?: return@mapNotNull null
            CustomEvent(
                id = obj.optString("id").takeIf { it.isNotEmpty() } ?: return@mapNotNull null,
                widgetId = obj.optInt("widgetId", -1).takeIf { it != -1 },
                dateMillis = obj.optLong("dateMillis", 0L),
                title = obj.optString("title"),
                note = obj.optString("note").takeIf { it.isNotEmpty() },
                googleCalendarEventId = obj.optString("googleCalendarEventId")
                    .takeIf { it.isNotEmpty() },
                exportedAt = obj.optLong("exportedAt", 0L).takeIf { it > 0L }
            )
        }
    }
}
