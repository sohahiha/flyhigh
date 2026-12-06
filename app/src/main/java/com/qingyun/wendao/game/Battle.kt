package com.qingyun.wendao.game

import kotlin.math.max
import kotlin.math.roundToLong
import kotlin.random.Random

/** 回合制戰鬥的數值計算（氣血、靈力、技能、靈寵）。 */

data class Fighter(
    val name: String,
    val label: String,
    val maxHp: Long,
    val hp: Long,
    val maxMp: Long,
    val mp: Long,
    val atk: Long,
    val def: Long,
    val crit: Double,
    val icon: String = "person",
) {
    val alive get() = hp > 0
}

enum class BattleSkill(val label: String, val icon: String, val mp: Long, val item: String? = null) {
    Slash("御劍斬", "swords", 50),
    SwordQi("劍氣", "bolt", 150),
    FireTalisman("火符", "local_fire_department", 0, "huo_fu"),
    Guard("護體", "shield", 80),
    Heal("療傷", "healing", 120),
    Pet("命令靈寵", "pets", 0),
    Pill("回靈丹", "water_drop", 0, "huiling_dan"),
}

data class BattleState(
    val player: Fighter,
    val enemy: Fighter,
    val turn: Int = 1,
    val log: List<String> = emptyList(),
    /** 護體：下一次受到的傷害減免比例。 */
    val guard: Double = 0.0,
    /** 戰鬥中消耗的物品。 */
    val used: Map<String, Int> = emptyMap(),
    val startedAt: Long,
) {
    val over get() = !player.alive || !enemy.alive
    val victory get() = !enemy.alive && player.alive
    val lastLog get() = log.lastOrNull()
}

class Combat(private val cfg: GameConfig, private val realms: Realms) {

    fun playerFighter(p: PlayerState): Fighter {
        val pw = realms.power(p.realm, p.layer)
        val bodyBonus = 0.05 * ((p.bodyLayer - 1) / 3 + 1)
        val weapon = p.equipped?.let { cfg.itemOrNull(it)?.effectDouble("atk") } ?: 0.0
        val hp = (360 * pw * (1 + bodyBonus)).roundToLong()
        val mp = (240 * pw).roundToLong()
        return Fighter(
            name = p.name, label = realms.label(p),
            maxHp = hp, hp = hp, maxMp = mp, mp = mp,
            atk = (45 * pw * (1 + weapon)).roundToLong(), def = (18 * pw).roundToLong(),
            crit = 0.1 + p.luck / 200.0,
        )
    }

    fun monsterFighter(m: MonsterDef): Fighter {
        val r = cfg.realmIndex(m.realm)
        val pw = realms.power(r, m.layer) * m.mult
        val hp = (150 * pw).roundToLong()
        return Fighter(
            name = m.name, label = "${m.name} · ${realms.list[r].name}${ChineseNumber.of(m.layer)}層",
            maxHp = hp, hp = hp, maxMp = 0, mp = 0,
            atk = (40 * pw).roundToLong(), def = (15 * pw).roundToLong(), crit = 0.05, icon = m.icon,
        )
    }

    fun start(p: PlayerState, m: MonsterDef, now: Long) = BattleState(
        player = playerFighter(p), enemy = monsterFighter(m),
        log = listOf("${m.name}擋住了去路！"), startedAt = now,
    )

    /** 技能是否可用；回傳不可用的原因。 */
    fun blocked(s: BattleState, skill: BattleSkill, inv: Map<String, Int>, hasPet: Boolean): String? {
        if (s.over) return "戰鬥已結束"
        if (s.player.mp < skill.mp) return "靈力不足"
        if (skill.item != null && (inv[skill.item] ?: 0) - (s.used[skill.item] ?: 0) <= 0) {
            return "沒有${cfg.item(skill.item).name}"
        }
        if (skill == BattleSkill.Pet && !hasPet) return "尚未收服靈寵"
        return null
    }

    private fun hit(atk: Long, mult: Double, def: Long, crit: Double, rng: Random, ignoreDef: Boolean = false): Pair<Long, Boolean> {
        val isCrit = rng.nextDouble() < crit
        val roll = 0.9 + rng.nextDouble() * 0.2
        val raw = atk * mult * roll * (if (isCrit) 1.8 else 1.0)
        val reduced = if (ignoreDef) raw else raw * atk / (atk + def.toDouble())
        return max(1L, reduced.roundToLong()) to isCrit
    }

    /** 玩家出招，接著妖獸反擊（若還活著）。 */
    fun act(s: BattleState, skill: BattleSkill, rng: Random): BattleState {
        var player = s.player.copy(mp = s.player.mp - skill.mp)
        var enemy = s.enemy
        var guard = s.guard
        val used = s.used.toMutableMap()
        skill.item?.let { used[it] = (used[it] ?: 0) + 1 }
        val log = s.log.toMutableList()

        when (skill) {
            BattleSkill.Slash, BattleSkill.SwordQi, BattleSkill.FireTalisman, BattleSkill.Pet -> {
                val (mult, ignore) = when (skill) {
                    BattleSkill.Slash -> 1.0 to false
                    BattleSkill.SwordQi -> 1.6 to false
                    BattleSkill.FireTalisman -> (cfg.item("huo_fu").effectDouble("fireDamage") ?: 2.0) to true
                    else -> 0.8 to false
                }
                val (dmg, crit) = hit(player.atk, mult, enemy.def, player.crit, rng, ignore)
                enemy = enemy.copy(hp = max(0, enemy.hp - dmg))
                log += "${skill.label}造成 ${"%,d".format(dmg)} 點傷害" + if (crit) "，觸發暴擊！" else ""
            }
            BattleSkill.Guard -> {
                guard = 0.6
                log += "護體靈光升起，下一擊傷害減少 60%"
            }
            BattleSkill.Heal -> {
                val heal = (player.maxHp * 0.3).roundToLong()
                player = player.copy(hp = minOf(player.maxHp, player.hp + heal))
                log += "運功療傷，回復 ${"%,d".format(heal)} 點氣血"
            }
            BattleSkill.Pill -> {
                val mp = (player.maxMp * (cfg.item("huiling_dan").effectDouble("restoreMp") ?: 0.3)).roundToLong()
                player = player.copy(mp = minOf(player.maxMp, player.mp + mp))
                log += "服下回靈丹，回復 ${"%,d".format(mp)} 點靈力"
            }
        }

        if (enemy.alive) {
            val (dmg0, crit) = hit(enemy.atk, 1.0, player.def, enemy.crit, rng)
            val dmg = (dmg0 * (1 - guard)).roundToLong().coerceAtLeast(1)
            guard = 0.0
            player = player.copy(hp = max(0, player.hp - dmg))
            log += "${enemy.name}反擊，造成 ${"%,d".format(dmg)} 點傷害" + if (crit) "（暴擊）" else ""
            if (!player.alive) log += "你力竭倒下……"
        } else {
            log += "${enemy.name}倒下了！"
        }
        // 每回合自然回復 5% 靈力
        if (player.alive) player = player.copy(mp = minOf(player.maxMp, player.mp + player.maxMp / 20))
        return s.copy(player = player, enemy = enemy, turn = s.turn + 1, log = log.takeLast(30), guard = guard, used = used)
    }
}

/** 秘境：進入條件、每日次數、層數與結算掉落。 */
class Dungeons(private val cfg: GameConfig, private val realms: Realms, private val calendar: WorldCalendar) {

    data class Reward(
        val exp: Long,
        val stones: Long,
        val items: Map<String, Int>,
        val firstClear: Map<String, Int>,
        val rating: String,
        val seconds: Long,
    )

    fun normalizeDay(p: PlayerState, now: Long): PlayerState {
        val day = calendar.dayIndex(now)
        return if (day != p.dayIndex) p.copy(dayIndex = day, dailyRuns = emptyMap()) else p
    }

    fun runsLeft(p: PlayerState, d: SecretRealmDef, now: Long): Int? {
        if (d.dailyRuns <= 0) return null
        val used = if (calendar.dayIndex(now) == p.dayIndex) p.dailyRuns[d.id] ?: 0 else 0
        return (d.dailyRuns - used).coerceAtLeast(0)
    }

    /** 不能進入的原因；null 表示可以進入。 */
    fun locked(p: PlayerState, region: RegionDef, d: SecretRealmDef, now: Long): String? {
        val min = cfg.realmIndex(region.minRealm)
        if (p.realm < min) return "${realms.list[min].name}期解鎖"
        if (region.entry != null && p.count(region.entry) == 0) return "需${cfg.item(region.entry).name}"
        if (runsLeft(p, d, now) == 0) return "今日次數已用完"
        return null
    }

    /** 下一個要挑戰的層數。 */
    fun nextFloor(p: PlayerState, d: SecretRealmDef): Int = ((p.dungeonBest[d.id] ?: 0) + 1).coerceAtMost(d.floors)

    /** 進入秘境：扣每日次數與進入道具，出關。 */
    fun enter(p: PlayerState, region: RegionDef, d: SecretRealmDef, now: Long): PlayerState {
        var s = normalizeDay(p, now).copy(inSeclusion = false)
        if (d.dailyRuns > 0) s = s.copy(dailyRuns = s.dailyRuns + (d.id to (s.dailyRuns[d.id] ?: 0) + 1))
        if (region.entry != null) s = s.removeItems(mapOf(region.entry to 1))
        return s
    }

    fun monster(d: SecretRealmDef, floor: Int): MonsterDef = d.monsters[(floor - 1).coerceIn(0, d.monsters.lastIndex)]

    fun reward(p: PlayerState, d: SecretRealmDef, floor: Int, battle: BattleState, now: Long, rng: Random): Reward {
        val items = mutableMapOf<String, Int>()
        for (drop in d.drops) {
            if (floor < drop.minFloor) continue
            if (rng.nextDouble() < drop.chance) {
                items[drop.item] = (items[drop.item] ?: 0) + rng.nextInt(drop.min, drop.max + 1)
            }
        }
        val first = if ("${d.id}:$floor" !in p.firstClears) d.firstClear[floor.toString()].orEmpty() else emptyMap()
        val hpLeft = battle.player.hp.toDouble() / battle.player.maxHp
        val rating = when {
            hpLeft > 0.7 && battle.turn <= 6 -> "甲"
            hpLeft > 0.4 -> "乙"
            else -> "丙"
        }
        val stones = (d.stonesPerFloor * floor * (0.8 + rng.nextDouble() * 0.4)).roundToLong()
        return Reward(d.expPerFloor * floor, stones, items, first, rating, (now - battle.startedAt) / 1000)
    }

    /** 把勝利獎勵加到角色身上（修為不超過本層上限）。 */
    fun apply(p: PlayerState, d: SecretRealmDef, floor: Int, r: Reward): PlayerState {
        val need = realms.expNeed(p)
        return p.addItems(r.items).addItems(r.firstClear).copy(
            exp = minOf(need, p.exp + r.exp),
            stones = p.stones + r.stones,
            dungeonBest = p.dungeonBest + (d.id to maxOf(floor, p.dungeonBest[d.id] ?: 0)),
            firstClears = if (r.firstClear.isNotEmpty()) p.firstClears + "${d.id}:$floor" else p.firstClears,
        )
    }
}
