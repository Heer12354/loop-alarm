package com.heet.loopalarm

object LoopParser {
    const val EVERY_DAY = 0x7f
    data class Draft(val label: String, val interval: Int, val start: Int, val end: Int, val days: Int)
    private val pattern = Regex("^(.+?)\\s+every\\s+(\\d+)\\s*(hr|hour|min|minute)s?\\s+from\\s+(.+?)\\s+to\\s+(.+?)(?:\\s+(today|this week|weekdays|everyday))?$", RegexOption.IGNORE_CASE)
    fun parse(text: String): Draft? {
        val m = pattern.matchEntire(text.trim()) ?: return null
        val interval = m.groupValues[2].toIntOrNull() ?: return null
        val unit = m.groupValues[3].lowercase(); val minutes = if (unit.startsWith("h")) interval * 60 else interval
        val start = time(m.groupValues[4]) ?: return null; val end = time(m.groupValues[5]) ?: return null
        if (minutes !in 1..(24*60) || end < start) return null
        val days = when (m.groupValues[6].lowercase()) { "weekdays" -> 0b00011111; "today" -> 1 shl ((java.time.LocalDate.now().dayOfWeek.value - 1)); else -> EVERY_DAY }
        return Draft(m.groupValues[1].trim(), minutes, start, end, days)
    }
    private fun time(value: String): Int? {
        val m = Regex("^(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)?$", RegexOption.IGNORE_CASE).matchEntire(value.trim()) ?: return null
        var h = m.groupValues[1].toInt(); val min = m.groupValues[2].ifBlank { "0" }.toInt(); val ap = m.groupValues[3].lowercase()
        if (min !in 0..59 || h !in 0..23 || (ap.isNotEmpty() && h !in 1..12)) return null
        if (ap == "pm" && h != 12) h += 12; if (ap == "am" && h == 12) h = 0
        return h * 60 + min
    }
}
