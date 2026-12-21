package com.drklo.pomodoro.ui.common

import com.drklo.pomodoro.data.model.ProjectIcon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ActivityIconStyleTest {
    @Test
    fun everySavedIconKeyStillResolvesAndHasDistinctArtwork() {
        val icons = ProjectIcon.entries
        assertEquals(37, icons.size)
        icons.forEach { assertEquals(it, ProjectIcon.fromName(it.name)) }
        assertEquals(icons.size, icons.map { it.activityStyle().image.name }.toSet().size)
        assertNotEquals(ProjectIcon.FOOD.activityStyle(), ProjectIcon.DISHES.activityStyle())
        assertEquals(ProjectIcon.NONE, ProjectIcon.fromName("unknown"))
    }
}
