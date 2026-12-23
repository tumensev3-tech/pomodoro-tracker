package com.drklo.pomodoro.data.repository

import androidx.room.withTransaction
import com.drklo.pomodoro.data.db.ActivitySessionEntity
import com.drklo.pomodoro.data.db.AppDatabase
import com.drklo.pomodoro.data.db.PomodoroLogEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn

class HistoryRepository(private val db: AppDatabase) {
    private val activities = db.activitySessionDao()
    private val logs = db.pomodoroLogDao()
    private val days = db.dayStatDao()
    private val projects = db.projectDao()

    fun observeAll() = combine(activities.observeAll(), logs.observeAll()) { actual, focus -> mergeHistory(actual, focus) }
        .flowOn(Dispatchers.Default)

    private suspend fun snapshot() = mergeHistory(activities.getAll(), logs.getAll())

    /** Reject stale and ambiguous edits instead of mutating the wrong historical record. */
    private fun current(items: List<HistoryItem>, expected: HistoryItem): HistoryItem {
        val found = items.singleOrNull { it.key == expected.key }
        check(found == expected && !expected.ambiguous)
        return expected
    }

    suspend fun save(input: SessionInput, original: HistoryItem?) = db.withTransaction {
        require(input.durationSeconds in 1..604800 && input.startMs >= 0 &&
            input.endMs <= System.currentTimeMillis())
        val all = snapshot()
        val previous = original?.let { current(all, it) }
        val project = input.projectId?.let { projects.getById(it) }
        val projectKind = input.kind == HistoryKind.WORK || input.kind == HistoryKind.FOCUS
        require(!projectKind || project != null)
        require(project == null || project.archivedAt == null || project.id == previous?.projectId)
        val name = if (projectKind) requireNotNull(project).name else input.name.trim()
        require(name.isNotEmpty())
        val row = ActivitySessionEntity(
            id = previous?.activity?.id ?: 0,
            name = name,
            kind = when (input.kind) {
                HistoryKind.FOCUS, HistoryKind.WORK -> ActivitySessionKind.WORK.name
                HistoryKind.BREAK -> ActivitySessionKind.BREAK.name
                HistoryKind.FREE -> ActivitySessionKind.FREE.name
            },
            projectId = project?.id,
            startEpochMs = input.startMs,
            endEpochMs = input.endMs,
            durationSeconds = input.durationSeconds,
            dayKey = input.dayKey
        )
        // Exact duplicates would make the legacy matching ambiguous. Other overlapping activities
        // are allowed, for example listening to a lecture while walking.
        check(all.none { it.key != previous?.key && it.startMs == row.startEpochMs &&
            it.endMs == row.endEpochMs && it.seconds == row.durationSeconds &&
            it.dayKey == row.dayKey && it.projectId == row.projectId &&
            ((projectKind && it.kind in listOf(HistoryKind.FOCUS, HistoryKind.WORK)) ||
                (it.kind == input.kind && it.name == row.name)) })
        if (row.id == 0L) activities.insert(row) else activities.update(row)

        val oldLog = previous?.log
        val newLog = if (input.kind == HistoryKind.FOCUS) PomodoroLogEntity(
            id = oldLog?.id ?: 0,
            projectId = requireNotNull(row.projectId),
            startEpochMs = row.startEpochMs,
            endEpochMs = row.endEpochMs,
            durationSeconds = row.durationSeconds,
            dayKey = row.dayKey
        ) else null
        if (oldLog != null && (newLog == null || oldLog.projectId != newLog.projectId ||
                oldLog.dayKey != newLog.dayKey)) {
            days.addCompleted(oldLog.projectId, oldLog.dayKey, -1)
        }
        if (newLog != null && (oldLog == null || oldLog.projectId != newLog.projectId ||
                oldLog.dayKey != newLog.dayKey)) {
            days.addCompleted(newLog.projectId, newLog.dayKey, 1)
        }
        when {
            newLog == null && oldLog != null -> logs.delete(oldLog)
            newLog != null && oldLog == null -> logs.insert(newLog)
            newLog != null -> logs.update(newLog)
            else -> Unit
        }
    }

    suspend fun delete(expected: HistoryItem) = db.withTransaction {
        val item = current(snapshot(), expected)
        item.activity?.let { activities.delete(it) }
        item.log?.let {
            logs.delete(it)
            days.addCompleted(it.projectId, it.dayKey, -1)
        }
    }
}
