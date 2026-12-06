package com.qingyun.wendao.game

import com.qingyun.wendao.game.TestSupport.game
import com.qingyun.wendao.game.TestSupport.player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BreakthroughTest {
    private val b = game.breakthrough
    private val always = object : Random() { override fun nextBits(bitCount: Int) = 0 }        // nextDouble() = 0
    private val never = object : Random() { override fun nextBits(bitCount: Int) = -1 ushr (32 - bitCount) } // ≈ 1

    private fun full(realm: Int, layer: Int) = player(realm, layer).let { it.copy(exp = game.realms.expNeed(it), stones = 100_000) }

    @Test fun cannotBreakWithoutFullExp() {
        val plan = b.plan(player().copy(stones = 999), usePill = false)
        assertFalse(plan.canAttempt)
    }

    @Test fun minorSuccessAdvancesLayer() {
        val p = full(0, 1)
        val o = b.attempt(p, b.plan(p, false), always)
        assertTrue(o.success)
        assertEquals(2, o.state.layer)
        assertEquals(0, o.state.exp)
        assertEquals(p.stones - game.realms.list[0].stoneBase, o.state.stones)
    }

    @Test fun crossingStageIsHarder() {
        val within = b.plan(full(0, 1), false).chance
        val cross = b.plan(full(0, 3), false).chance
        assertTrue(cross < within)
    }

    @Test fun failureLosesTenPercentAndAddsHeartDemon() {
        val p = full(0, 2)
        val o = b.attempt(p, b.plan(p, false), never)
        assertFalse(o.success)
        assertTrue(o.heartDemonTrial)
        assertEquals(p.exp - (game.realms.expNeed(p) * 0.1).toLong(), o.state.exp)
        assertEquals(5, o.state.heartDemon)
    }

    @Test fun pillAddsFifteenPercentAndIsConsumed() {
        val p = full(0, 3).addItems(mapOf("humai_dan" to 2)) // 跨階段，避免觸頂 95%
        val with = b.plan(p, true)
        val without = b.plan(p, false)
        assertEquals(0.15, with.chance - without.chance, 1e-9)
        assertEquals(1, b.attempt(p, with, always).state.count("humai_dan"))
    }

    @Test fun majorNeedsFoundationPill() {
        val p = full(0, 9)
        val plan = b.plan(p, false)
        assertTrue(plan.major)
        assertFalse(plan.canAttempt)
        val ok = p.addItems(mapOf("zhuji_dan" to 1))
        val o = b.attempt(ok, b.plan(ok, false), always)
        assertEquals(1, o.state.realm)
        assertEquals(1, o.state.layer)
        assertEquals(0, o.state.count("zhuji_dan"))
        assertEquals(120, o.oldLifespan)
        assertEquals(250, o.newLifespan)
        assertTrue("可御劍飛行" in o.unlocks)
    }

    @Test fun heartDemonLowersChance() {
        val calm = b.plan(full(0, 1), false).chance
        val troubled = b.plan(full(0, 1).copy(heartDemon = 60), false).chance
        assertEquals(0.3, calm - troubled, 1e-9)
    }

    @Test fun heartDemonChoices() {
        val t = game.heartDemon
        val p = player().copy(heartDemon = 40, daoHeart = 85).addItems(mapOf("qingxin_dan" to 1))
        val pill = t.choose(p, HeartDemonTrial.Choice.Pill, always)
        assertEquals(10, pill.state.heartDemon)
        assertEquals(0, pill.state.count("qingxin_dan"))
        val sever = t.choose(p, HeartDemonTrial.Choice.Sever, always)
        assertEquals(10, sever.state.heartDemon)
        val failed = t.choose(p, HeartDemonTrial.Choice.Sever, never)
        assertEquals(75, failed.state.daoHeart)
        // 養魂木需元嬰以上
        assertTrue(t.available(p.addItems(mapOf("yanghun_mu" to 1)), HeartDemonTrial.Choice.SoulWood) != null)
    }
}
