package com.qingyun.wendao.game

import com.qingyun.wendao.game.TestSupport.game
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class WorldCalendarTest {
    private val cal = game.calendar
    private val epoch = Instant.parse("2026-01-01T00:00:00Z").toEpochMilli()
    private val day = 86_400_000L

    @Test fun oneDayIsTwoYears() {
        assertEquals(3200, cal.year(epoch))
        assertEquals(3202, cal.year(epoch + day))
        assertEquals(3220, cal.year(epoch + 10 * day))
    }

    @Test fun tideRotatesEveryFiveDays() {
        assertEquals("east", cal.tideRegion(epoch))
        assertEquals("east", cal.tideRegion(epoch + 4 * day))
        assertEquals("south", cal.tideRegion(epoch + 5 * day))
        assertEquals("east", cal.tideRegion(epoch + 45 * day)) // 九州輪一圈
    }

    @Test fun battlefieldOpensTwoDaysEveryFifteen() {
        val open = cal.status("battlefield", epoch + day)
        assertTrue(open.active)
        assertEquals(day, open.millisLeft)
        val closed = cal.status("battlefield", epoch + 5 * day)
        assertFalse(closed.active)
        assertEquals(10 * day, closed.millisLeft)
        assertEquals(2, cal.status("battlefield", epoch + 16 * day).cycle)
    }
}
