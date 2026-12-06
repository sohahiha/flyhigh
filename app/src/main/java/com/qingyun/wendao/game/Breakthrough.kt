package com.qingyun.wendao.game

import kotlin.math.roundToLong
import kotlin.random.Random

/** 突破：成功率計算、消耗、失敗懲罰（修為倒退、心魔值）與心魔劫觸發。 */
class Breakthrough(private val cfg: GameConfig, private val realms: Realms) {

    data class Part(val label: String, val value: Double)

    data class Plan(
        val major: Boolean,
        val fromLabel: String,
        val toLabel: String,
        val chance: Double,
        val parts: List<Part>,
        val items: Map<String, Int>,
        val stones: Long,
        val failExpLoss: Double,
        val failHeartDemon: Int,
        val trial: String,
        val usePill: Boolean,
        /** 無法嘗試的原因；空的才可以突破。 */
        val blockers: List<String>,
        val desc: String,
    ) {
        val canAttempt get() = blockers.isEmpty()
    }

    data class Outcome(
        val success: Boolean,
        val state: PlayerState,
        val plan: Plan,
        val oldLifespan: Int?,
        val newLifespan: Int?,
        val unlocks: List<String>,
        /** 失敗後要進入心魔劫。 */
        val heartDemonTrial: Boolean,
        val expLost: Long,
    )

    private val pillId = "humai_dan"

    fun plan(p: PlayerState, usePill: Boolean): Plan {
        val realm = realms.def(p)
        val need = realms.expNeed(p)
        val major = p.layer == 9
        val mb = realm.majorBreak
        val blockers = mutableListOf<String>()
        if (p.exp < need) blockers += "修為未滿（${p.exp} / $need）"

        val parts = mutableListOf<Part>()
        val base: Double
        val items: Map<String, Int>
        val stones: Long
        val toLabel: String
        if (major) {
            base = mb.baseChance
            items = mb.items
            stones = mb.stones
            if (mb.to == null || mb.trial == "ascend") blockers += "需前往九重天劫台或建木（尚未開放）"
            toLabel = mb.to?.let { realms.label(cfg.realmIndex(it), 1) } ?: "飛升"
        } else {
            val cross = realms.stageName(p.layer) != realms.stageName(p.layer + 1)
            base = if (cross) cfg.realms.minorBreak.crossStage else cfg.realms.minorBreak.withinStage
            items = emptyMap()
            stones = realm.stoneBase * p.layer
            toLabel = realms.label(p.realm, p.layer + 1)
        }
        parts += Part("基礎", base)
        val comp = p.comprehension * 0.02
        if (comp > 0) parts += Part("悟性", comp)
        val pill = usePill && p.count(pillId) > 0
        if (pill) parts += Part("丹藥", cfg.item(pillId).effectDouble("breakthroughBonus") ?: 0.0)
        if (p.heartDemon > 0) parts += Part("心魔", -p.heartDemon / 200.0)

        for ((id, n) in items) if (p.count(id) < n) blockers += "缺少${cfg.item(id).name} ×${n - p.count(id)}"
        if (p.stones < stones) blockers += "靈石不足（需 $stones）"

        val chance = parts.sumOf { it.value }.coerceIn(0.05, 0.95)
        return Plan(
            major = major,
            fromLabel = realms.label(p),
            toLabel = toLabel,
            chance = chance,
            parts = parts,
            items = items,
            stones = stones,
            failExpLoss = if (major) cfg.realms.majorFail.expLoss else cfg.realms.minorBreak.failExpLoss,
            failHeartDemon = if (major) cfg.realms.majorFail.heartDemon else cfg.realms.minorBreak.failHeartDemon,
            trial = if (major) mb.trial else "none",
            usePill = pill,
            blockers = blockers,
            desc = if (major) mb.desc else "",
        )
    }

    fun attempt(p: PlayerState, plan: Plan, rng: Random): Outcome {
        require(plan.canAttempt) { plan.blockers.joinToString() }
        var s = p.removeItems(plan.items).copy(stones = p.stones - plan.stones)
        if (plan.usePill) s = s.removeItems(mapOf(pillId to 1))
        val oldLife = realms.lifespan(p)
        val success = rng.nextDouble() < plan.chance
        return if (success) {
            s = if (plan.major) s.copy(realm = p.realm + 1, layer = 1, exp = 0) else s.copy(layer = p.layer + 1, exp = 0)
            val newLife = realms.lifespan(s)
            val unlocks = if (plan.major) realms.def(p).majorBreak.unlocks else emptyList()
            Outcome(true, s, plan, oldLife, newLife, unlocks, false, 0)
        } else {
            val lost = (realms.expNeed(p) * plan.failExpLoss).roundToLong().coerceAtMost(p.exp)
            s = s.copy(exp = p.exp - lost, heartDemon = (p.heartDemon + plan.failHeartDemon).coerceAtMost(100))
            Outcome(false, s, plan, oldLife, oldLife, emptyList(), true, lost)
        }
    }
}

/** 心魔劫：以問心選擇化解心魔。 */
class HeartDemonTrial(private val cfg: GameConfig) {
    enum class Choice(val label: String) { Sever("斬斷執念"), Pill("以丹鎮壓"), Face("直面過往"), SoulWood("以養魂木壓制") }

    data class Result(val state: PlayerState, val success: Boolean, val message: String)

    fun available(p: PlayerState, c: Choice): String? = when (c) {
        Choice.Pill -> if (p.count("qingxin_dan") == 0) "沒有清心丹" else null
        Choice.SoulWood -> when {
            p.realm < cfg.realmIndex("yuanying") -> "需元嬰以上"
            p.count("yanghun_mu") == 0 -> "沒有養魂木"
            else -> null
        }
        else -> null
    }

    /** 斬斷執念的成功率：取決於道心。 */
    fun severChance(p: PlayerState) = (p.daoHeart / 100.0).coerceIn(0.1, 0.95)

    fun choose(p: PlayerState, c: Choice, rng: Random): Result {
        available(p, c)?.let { return Result(p, false, it) }
        fun hd(v: Int) = v.coerceIn(0, 100)
        return when (c) {
            Choice.Sever -> if (rng.nextDouble() < severChance(p)) {
                Result(p.copy(heartDemon = hd(p.heartDemon - 30)), true, "一劍斬斷執念，心魔 -30")
            } else {
                Result(p.copy(daoHeart = hd(p.daoHeart - 10), heartDemon = hd(p.heartDemon + 5)), false, "執念反噬，道心 -10、心魔 +5")
            }
            Choice.Pill -> Result(
                p.removeItems(mapOf("qingxin_dan" to 1)).copy(heartDemon = hd(p.heartDemon - 30)),
                true, "清心丹入腹，心魔 -30",
            )
            Choice.Face -> if (rng.nextBoolean()) {
                Result(p.copy(heartDemon = hd(p.heartDemon - 40), daoHeart = hd(p.daoHeart + 5)), true, "看破前塵，心魔 -40、道心 +5")
            } else {
                Result(p.copy(heartDemon = hd(p.heartDemon + 10), daoHeart = hd(p.daoHeart - 5)), false, "深陷往事，心魔 +10、道心 -5")
            }
            Choice.SoulWood -> Result(
                p.removeItems(mapOf("yanghun_mu" to 1)).copy(heartDemon = hd(p.heartDemon - 50)),
                true, "養魂木鎮魂，心魔 -50",
            )
        }
    }
}
