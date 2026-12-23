package com.drklo.pomodoro.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drklo.pomodoro.data.db.ActivitySessionEntity
import com.drklo.pomodoro.data.db.AppDatabase
import com.drklo.pomodoro.data.db.DayStatEntity
import com.drklo.pomodoro.data.db.PomodoroLogEntity
import com.drklo.pomodoro.data.db.ProjectEntity
import com.drklo.pomodoro.data.model.GlobalSettings
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.StringReader
import java.io.StringWriter
import java.time.LocalDate
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
class HistoryRepositoryTest {
    private lateinit var db: AppDatabase
    private lateinit var repo: HistoryRepository
    private var work = 0L
    private var study = 0L

    @Before
    fun open() = runTest {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java).build()
        repo = HistoryRepository(db)
        work = db.projectDao().insert(project("Work"))
        study = db.projectDao().insert(project("Study"))
    }

    @After
    fun close() { db.close() }

    private fun project(name: String) = ProjectEntity(
        name = name, focusMinutes = 25, shortBreakMinutes = 5, pomodorosPerSession = 4,
        pomodoroColor = 0xFF123456.toInt(), breakColor = 0xFF345678.toInt(), dailyGoal = 4,
        longBreakEnabled = true, longBreakMinutes = 15, longBreakInterval = 4, orderIndex = 0
    )

    private val firstDay = "2024-12-10"
    private val secondDay = "2024-12-11"
    private val end = 1733846400000L

    private suspend fun all() = mergeHistory(db.activitySessionDao().getAll(), db.pomodoroLogDao().getAll())

    @Test
    fun movingFocusUpdatesBothTablesAndOnlyItsOwnDailyCounts() = runTest {
        db.dayStatDao().insert(DayStatEntity(work, firstDay, 5))
        repo.save(SessionInput(HistoryKind.FOCUS, work, "", end, 1500, firstDay), null)
        assertEquals(6, db.dayStatDao().get(work, firstDay)?.completedPomodoros)
        val old = all().single()
        assertNotNull(old.activity)
        assertNotNull(old.log)
        repo.save(SessionInput(HistoryKind.FOCUS, study, "", end + 86400000L, 1800, secondDay), old)
        val moved = all().single()
        assertEquals(study, moved.projectId)
        assertEquals(1800, moved.log?.durationSeconds)
        assertEquals(1800, moved.activity?.durationSeconds)
        assertEquals(5, db.dayStatDao().get(work, firstDay)?.completedPomodoros)
        assertEquals(1, db.dayStatDao().get(study, secondDay)?.completedPomodoros)
        repo.delete(moved)
        assertTrue(all().isEmpty())
        assertEquals(0, db.dayStatDao().get(study, secondDay)?.completedPomodoros)
        assertEquals(5, db.dayStatDao().get(work, firstDay)?.completedPomodoros)
    }

    @Test
    fun convertingFreeTimeToFocusDoesNotDoubleCount() = runTest {
        repo.save(SessionInput(HistoryKind.FREE, null, "Walk", end, 123, firstDay), null)
        assertTrue(db.pomodoroLogDao().getAll().isEmpty())
        repo.save(SessionInput(HistoryKind.FOCUS, work, "", end, 123, firstDay), all().single())
        assertEquals(1, all().size)
        assertEquals(123, db.activitySessionDao().getAll().single().durationSeconds)
        assertEquals(1, db.dayStatDao().get(work, firstDay)?.completedPomodoros)
        repo.save(SessionInput(HistoryKind.WORK, work, "", end, 124, firstDay), all().single())
        assertTrue(db.pomodoroLogDao().getAll().isEmpty())
        assertEquals(0, db.dayStatDao().get(work, firstDay)?.completedPomodoros)
    }

    @Test
    fun ambiguousAndStaleRowsAreNotMutated() = runTest {
        val log = PomodoroLogEntity(projectId = work, startEpochMs = end - 60000, endEpochMs = end,
            durationSeconds = 60, dayKey = firstDay)
        db.pomodoroLogDao().insert(log)
        val row = ActivitySessionEntity(name = "Work", kind = "WORK", projectId = work,
            startEpochMs = log.startEpochMs, endEpochMs = end, durationSeconds = 60, dayKey = firstDay)
        db.activitySessionDao().insert(row)
        val previous = all().single()
        db.activitySessionDao().insert(row)
        val items = all()
        assertTrue(items.all { it.ambiguous })
        assertTrue(runCatching { repo.delete(previous) }.isFailure)
        assertTrue(runCatching { repo.delete(items.first()) }.isFailure)
        assertEquals(2, db.activitySessionDao().getAll().size)
        assertEquals(1, db.pomodoroLogDao().getAll().size)
    }

    @Test
    fun backupRestoresFreeTimeAndPairsUsingNewProjectIds() = runTest {
        repo.save(SessionInput(HistoryKind.FOCUS, work, "", end, 120, firstDay), null)
        repo.save(SessionInput(HistoryKind.FREE, null, "Walk", end + 600000L, 600, firstDay), null)
        val text = StringWriter()
        BackupRepository(db).export(text, end, LocalDate.parse(firstDay), "1.1")
        BackupRepository(db).import(StringReader(text.toString()))
        val restored = all()
        assertEquals(2, restored.size)
        val focus = restored.single { it.kind == HistoryKind.FOCUS }
        assertNotEquals(work, focus.projectId)
        assertEquals(focus.activity?.projectId, focus.log?.projectId)
        assertEquals(600, restored.single { it.kind == HistoryKind.FREE }.seconds)
        assertNull(restored.single { it.kind == HistoryKind.FREE }.projectId)
    }

    @Test
    fun completedTimerWritesSinglePairAndCount() = runTest {
        val activity = ActivitySessionEntity(name = "Work", kind = "WORK", projectId = work,
            startEpochMs = end - 60000, endEpochMs = end, durationSeconds = 60, dayKey = firstDay)
        StatsRepository(db).recordCompletedActivity(activity, ActivitySessionRepository(db))
        assertEquals(1, all().size)
        assertNotNull(all().single().log)
        assertEquals(1, db.dayStatDao().get(work, firstDay)?.completedPomodoros)
    }

    @Test
    fun logicalDayUsesEndBoundaryAndRejectsBadDatesAndDurations() {
        val settings = GlobalSettings(dayEndHour = 2)
        val zone = ZoneId.of("UTC")
        val item = HistoryTime.parse(HistoryKind.FOCUS, 1, "", "11.12.2024 01:10:00", "0:25:00",
            settings, zone = zone)
        assertEquals(firstDay, item?.dayKey)
        assertEquals(1500, item?.durationSeconds)
        assertNull(HistoryTime.parse(HistoryKind.FREE, null, "Walk", "31.02.2024 01:00:00",
            "1:00:00", settings, zone = zone))
        assertNull(HistoryTime.parse(HistoryKind.FREE, null, "Walk", "11.12.2024 01:00:00",
            "0:00:00", settings, zone = zone))
    }
}
