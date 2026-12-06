package com.qingyun.wendao.game

import com.qingyun.wendao.game.TestSupport.T0
import com.qingyun.wendao.game.TestSupport.game
import com.qingyun.wendao.game.TestSupport.player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CultivationTest {
    private val c = game.cultivation

    /** 三靈根、無功法、非潮汐州時，閉關速率就是境界基礎值。 */
    private fun plainRate(p: PlayerState, now: Long) = c.rate(p, now).perSecond

    @Test fun seclusionGainsRateTimesSeconds() {
        val p = player(realm = 1).copy(inSeclusion = true)
        val now = T0 + 100_000
        val s = c.settle(p, now, offline = false)
        assertEquals((plainRate(p, now) * 100).toLong(), s.gained)
        assertEquals(now, s.state.lastSettle)
    }

    @Test fun idleIsQuarterOfSeclusion() {
        val now = T0 + 10_000
        val on = plainRate(player().copy(inSeclusion = true), now)
        val off = plainRate(player(), now)
        assertEquals(on * 0.25, off, 1e-9)
    }

    @Test fun offlineCappedAtEightHoursWhenAutoTuna() {
        val p = player().copy(inSeclusion = true, realm = 1, exp = 0) // 築基一層需求較大，不會碰到瓶頸
        val now = T0 + 24 * 3_600_000L
        val s = c.settle(p, now, offline = true)
        assertEquals(Cultivation.OFFLINE_CAP_SECONDS, s.seconds)
        assertEquals(now, s.state.lastSettle)
    }

    @Test fun offlineWithoutAutoTunaGivesNothing() {
        val p = player().copy(inSeclusion = true, autoTuna = false)
        val s = c.settle(p, T0 + 3_600_000L, offline = true)
        assertEquals(0, s.gained)
        assertEquals(T0 + 3_600_000L, s.state.lastSettle)
    }

    @Test fun expIsCappedAtBottleneck() {
        val p = player().copy(inSeclusion = true)
        val s = c.settle(p, T0 + 10 * 3_600_000L, offline = false)
        assertEquals(game.realms.expNeed(p), s.state.exp)
        assertTrue(s.capped)
    }

    @Test fun clockTurnedBackGivesNothing() {
        val p = player().copy(inSeclusion = true)
        val s = c.settle(p, T0 - 60_000, offline = false)
        assertEquals(0, s.gained)
    }

    @Test fun lifespanOnlyUsedInSeclusionAtTwoYearsPerDay() {
        val day = 86_400_000L
        val p = player(realm = 1).copy(inSeclusion = true)
        val s = c.settle(p, T0 + day, offline = false)
        assertEquals(2.0, s.yearsPassed, 1e-6)
        assertEquals(0.0, c.settle(player(realm = 1), T0 + day, offline = false).yearsPassed, 0.0)
    }

    @Test fun guixuRiftBurnsLifespan365TimesFaster() {
        val p = player(realm = 1).copy(inSeclusion = true, place = SeclusionPlace.GuixuRift)
        val s = c.settle(p, T0 + 3_600_000L, offline = false)
        assertEquals(2.0 / 24 * 365, s.yearsPassed, 1e-6)
    }

    @Test fun pillBuffExpiresMidSettlement() {
        val p = player(realm = 1).copy(inSeclusion = true, buffUntil = T0 + 50_000)
        val now = T0 + 100_000
        val withBuff = c.rate(p, now, withBuff = true).perSecond
        val noBuff = c.rate(p, now, withBuff = false).perSecond
        val s = c.settle(p, now, offline = false)
        assertEquals((withBuff * 50 + noBuff * 50).toLong(), s.gained)
    }

    @Test fun demonGuardPausesCultivation() {
        val p = player().copy(inSeclusion = true, demonGuard = true, heartDemon = 90)
        assertTrue(c.rate(p, T0).paused)
        assertEquals(0, c.settle(p, T0 + 60_000, offline = false).gained)
    }

    @Test fun singleRootIsFasterThanFiveRoots() {
        val one = player(roots = listOf(Element.Fire)).copy(inSeclusion = true)
        val five = player(roots = Element.entries.toList()).copy(inSeclusion = true)
        assertTrue(plainRate(one, T0) > plainRate(five, T0) * 2)
    }

    @Test fun labelsShowRealmLayerAndStage() {
        assertEquals("築基三層・初期", game.realms.label(1, 3))
        assertEquals("築基四層・中期", game.realms.label(1, 4))
        assertEquals("煉氣九層・後期", game.realms.label(0, 9))
    }
}
