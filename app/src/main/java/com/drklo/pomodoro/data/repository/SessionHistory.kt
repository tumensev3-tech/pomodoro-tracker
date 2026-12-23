package com.drklo.pomodoro.data.repository

import com.drklo.pomodoro.data.LogicalDay
import com.drklo.pomodoro.data.db.ActivitySessionEntity
import com.drklo.pomodoro.data.db.PomodoroLogEntity
import com.drklo.pomodoro.data.model.GlobalSettings
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

enum class HistoryKind { FOCUS, WORK, BREAK, FREE }

data class HistoryItem(
    val activity: ActivitySessionEntity?,
    val log: PomodoroLogEntity?,
    val ambiguous: Boolean = false
) {
    val key: String get() = activity?.let { "a" + it.id } ?: "p" + requireNotNull(log).id
    val kind: HistoryKind get() = when {
        log != null -> HistoryKind.FOCUS
        activity?.kind == ActivitySessionKind.WORK.name -> HistoryKind.WORK
        activity?.kind == ActivitySessionKind.BREAK.name -> HistoryKind.BREAK
        else -> HistoryKind.FREE
    }
    val projectId: Long? get() = activity?.projectId ?: log?.projectId
    val name: String? get() = activity?.name
    val startMs: Long get() = activity?.startEpochMs ?: requireNotNull(log).startEpochMs
    val endMs: Long get() = activity?.endEpochMs ?: requireNotNull(log).endEpochMs
    val seconds: Int get() = activity?.durationSeconds ?: requireNotNull(log).durationSeconds
    val dayKey: String get() = activity?.dayKey ?: requireNotNull(log).dayKey
}

/** Old versions did not store a foreign key. Only an exact, unique match may be edited as a pair. */
internal data class SessionMatch(
    val projectId: Long?, val start: Long, val end: Long, val seconds: Int, val day: String
)

internal fun ActivitySessionEntity.matchKey() =
    SessionMatch(projectId, startEpochMs, endEpochMs, durationSeconds, dayKey)

internal fun PomodoroLogEntity.matchKey() =
    SessionMatch(projectId, startEpochMs, endEpochMs, durationSeconds, dayKey)

internal fun mergeHistory(
    activities: List<ActivitySessionEntity>,
    logs: List<PomodoroLogEntity>
): List<HistoryItem> {
    val work = activities.filter { it.kind == ActivitySessionKind.WORK.name }.groupBy { it.matchKey() }
    val byKey = logs.groupBy { it.matchKey() }
    val matched = mutableSetOf<Long>()
    val items = activities.map { row ->
        if (row.kind != ActivitySessionKind.WORK.name) {
            HistoryItem(row, null)
        } else {
            val candidates = byKey[row.matchKey()].orEmpty()
            val ambiguous = candidates.isNotEmpty() &&
                (candidates.size != 1 || work[row.matchKey()].orEmpty().size != 1)
            val log = candidates.singleOrNull()?.takeUnless { ambiguous }
            if (log != null) matched += log.id
            HistoryItem(row, log, ambiguous)
        }
    }
    return (items + logs.filter { it.id !in matched }.map {
        HistoryItem(null, it, ambiguous = work[it.matchKey()].orEmpty().isNotEmpty())
    }).sortedByDescending { it.endMs }
}

data class SessionInput(
    val kind: HistoryKind,
    val projectId: Long?,
    val name: String,
    val endMs: Long,
    val durationSeconds: Int,
    val dayKey: String
) {
    val startMs: Long get() = endMs - durationSeconds * 1000L
}

/** End time and elapsed duration are explicit; the logical day is the same one used by the timer. */
object HistoryTime {
    val endFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm:ss")
        .withResolverStyle(ResolverStyle.STRICT)

    fun formatEnd(epochMs: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        Instant.ofEpochMilli(epochMs).atZone(zone).format(endFormat)

    fun formatDuration(seconds: Int): String =
        "%d:%02d:%02d".format(java.util.Locale.ROOT, seconds / 3600, seconds / 60 % 60, seconds % 60)

    fun parse(
        kind: HistoryKind,
        projectId: Long?,
        name: String,
        end: String,
        duration: String,
        settings: GlobalSettings,
        original: HistoryItem? = null,
        nowMs: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault()
    ): SessionInput? = runCatching {
        val dt = LocalDateTime.parse(end.trim(), endFormat)
        val unchanged = original != null && end.trim() == formatEnd(original.endMs, zone)
        val offsets = zone.rules.getValidOffsets(dt)
        require(unchanged || offsets.isNotEmpty())
        val endMs = if (unchanged) requireNotNull(original).endMs else dt.toInstant(offsets.first()).toEpochMilli()
        val parts = duration.trim().split(":")
        require(parts.size == 3)
        val h = parts[0].toInt()
        val m = parts[1].toInt()
        val s = parts[2].toInt()
        require(h in 0..168 && m in 0..59 && s in 0..59)
        val seconds = h * 3600 + m * 60 + s
        require(seconds in 1..604800 && endMs - seconds * 1000L >= 0 && endMs <= nowMs)
        require(kind !in listOf(HistoryKind.FOCUS, HistoryKind.WORK) || projectId != null)
        require(name.trim().length <= 120 && (kind in listOf(HistoryKind.FOCUS, HistoryKind.WORK) || name.isNotBlank()))
        SessionInput(kind, projectId, name.trim(), endMs, seconds,
            if (unchanged) requireNotNull(original).dayKey
            else LogicalDay.keyFor(dt, settings.dayEndHour, settings.dayEndMinute))
    }.getOrNull()
}
