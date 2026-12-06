package com.qingyun.wendao.game

import com.qingyun.wendao.game.TestSupport.T0
import com.qingyun.wendao.game.TestSupport.game
import com.qingyun.wendao.game.TestSupport.player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BattleTest {
    private val combat = game.combat
    private val region = game.config.secretRealm("qingwu").first
    private val valley = game.config.secretRealm("qingwu").second

    private fun fight(p: PlayerState, floor: Int, seed: Int): BattleState {
        val rng = Random(seed)
        var s = combat.start(p, game.dungeons.monster(valley, floor), T0)
        while (!s.over && s.turn < 60) {
            val skill = when {
                s.player.hp < s.player.maxHp * 0.35 && s.player.mp >= BattleSkill.Heal.mp -> BattleSkill.Heal
                s.player.mp >= BattleSkill.Slash.mp -> BattleSkill.Slash
                else -> BattleSkill.Guard.takeIf { s.player.mp >= it.mp } ?: BattleSkill.Slash
            }
            s = if (combat.blocked(s, skill, p.inventory, false) == null) combat.act(s, skill, rng)
            else combat.act(s.copy(player = s.player.copy(mp = s.player.maxMp)), BattleSkill.Slash, rng)
        }
        return s
    }

    @Test fun sameLevelFightIsWinnable() {
        val wins = (1..50).count { fight(player(0, 1), 1, it).victory }
        assertTrue("勝率過低：$wins/50", wins >= 45)
    }

    @Test fun bossIsDangerousForEarlyLayers() {
        val wins = (1..50).count { fight(player(0, 2), 10, it).victory }
        assertTrue("首領太弱：$wins/50", wins <= 10)
    }

    @Test fun talismanNeedsItem() {
        val p = player()
        val s = combat.start(p, game.dungeons.monster(valley, 1), T0)
        assertNotNull(combat.blocked(s, BattleSkill.FireTalisman, p.inventory, false))
        assertNull(combat.blocked(s, BattleSkill.FireTalisman, mapOf("huo_fu" to 1), false))
        val after = combat.act(s, BattleSkill.FireTalisman, Random(1))
        assertEquals(1, after.used["huo_fu"])
        assertNotNull(combat.blocked(after, BattleSkill.FireTalisman, mapOf("huo_fu" to 1), false))
    }

    @Test fun firstClearRewardOnlyOnce() {
        val p = player(0, 9).copy(dungeonBest = mapOf("qingwu" to 9))
        val s = fight(player(0, 9), 10, 3).copy(startedAt = T0)
        val r = game.dungeons.reward(p, valley, 10, s, T0 + 60_000, Random(1))
        assertEquals(1, r.firstClear["zhuji_dan"])
        val after = game.dungeons.apply(p, valley, 10, r)
        assertTrue(after.count("zhuji_dan") >= 1)
        assertEquals(10, after.dungeonBest["qingwu"])
        val again = game.dungeons.reward(after, valley, 10, s, T0, Random(1))
        assertTrue(again.firstClear.isEmpty())
    }

    @Test fun southRequiresFoundationAndAntiMiasmaPill() {
        val (south, forest) = game.config.secretRealm("wanyao")
        assertNotNull(game.dungeons.locked(player(0, 9), south, forest, T0))
        assertNotNull(game.dungeons.locked(player(1, 1), south, forest, T0))
        val ok = player(1, 1).addItems(mapOf("bizhang_dan" to 1))
        assertNull(game.dungeons.locked(ok, south, forest, T0))
        val entered = game.dungeons.enter(ok, south, forest, T0)
        assertEquals(0, entered.count("bizhang_dan"))
        assertEquals(2, game.dungeons.runsLeft(entered, forest, T0))
        assertNull(game.dungeons.locked(player(0, 1), region, valley, T0))
    }
}
