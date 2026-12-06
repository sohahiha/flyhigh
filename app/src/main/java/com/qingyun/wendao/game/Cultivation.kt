package com.qingyun.wendao.game

import kotlin.math.max
import kotlin.math.min

/**
 * 修煉與時間結算。
 *
 * 所有放置收益都用「上次結算時間戳 × 速率」計算：前景時每秒結算一次，
 * 回到前景時用同一條公式補算離線收益，不在背景跑計時器。
 *
 * 每息修為 = 基礎 × 靈根 × 功法 × 陣法 × 丹藥 × 靈氣潮汐 × 閉關地點 × 心魔
 */
class Cultivation(
    private val cfg: GameConfig,
    private val realms: Realms,
    private val calendar: WorldCalendar,
) {
    data class Factor(val label: String, val icon: String, val value: Double)

    data class Rate(
        /** 每秒修為。 */
        val perSecond: Double,
        val factors: List<Factor>,
        /** 心魔預警觸發而暫停。 */
        val paused: Boolean,
    )

    /** 未閉關時只有日常吐納，效率為閉關的四分之一。 */
    val idleFactor = 0.25

    /** 心魔預警門檻。 */
    val demonGuardAt = 80

    fun rate(p: PlayerState, now: Long, withBuff: Boolean = now < p.buffUntil): Rate {
        val realm = realms.def(p)
        val factors = mutableListOf<Factor>()
        var r = realm.baseRate

        val root = SpiritRoot.bonus(p.roots)
        if (root != 0.0) factors += Factor("靈根 ${pct(root)}", "spa", 1 + root)

        val skill = cfg.skills.skills.firstOrNull { it.id == p.mainSkill }?.effect?.get("cultivate") ?: 0.0
        if (skill != 0.0) factors += Factor("功法 ${pct(skill)}", "menu_book", 1 + skill)

        if (withBuff) {
            val buff = cfg.item("wudao_dan").effectDouble("cultivateBuff") ?: 0.0
            factors += Factor("悟道丹 ${pct(buff)}", "medication", 1 + buff)
        }

        val tide = calendar.tideRegion(now)
        if (tide == HOME_REGION) factors += Factor("靈氣潮汐 · ${cfg.region(tide).name} +10%", "waves", 1.1)

        if (p.inSeclusion && p.place != SeclusionPlace.Cave) {
            factors += Factor("${p.place.label} ×${p.place.expFactor.toInt()}", "location_on", p.place.expFactor)
        }
        if (!p.inSeclusion) factors += Factor("未閉關 ×0.25", "self_improvement", idleFactor)

        if (p.daoHeart < 50) factors += Factor("走火入魔 ×0.5", "warning", 0.5)
        else if (p.heartDemon >= 50) factors += Factor("心魔纏身 ×0.8", "psychology", 0.8)

        for (f in factors) r *= f.value
        val paused = p.demonGuard && p.heartDemon >= demonGuardAt
        return Rate(if (paused) 0.0 else r, factors, paused)
    }

    data class Settlement(
        val state: PlayerState,
        val gained: Long,
        /** 實際計入收益的秒數（離線有上限）。 */
        val seconds: Long,
        /** 修為已達本層上限（瓶頸）。 */
        val capped: Boolean,
        val yearsPassed: Double,
    )

    /**
     * 從 [PlayerState.lastSettle] 結算到 [now]。
     * [offline] 為 true 時套用自動吐納規則：關閉則沒有收益，開啟則最多計 8 小時。
     */
    fun settle(p: PlayerState, now: Long, offline: Boolean): Settlement {
        val elapsedMs = max(0L, now - p.lastSettle) // 手機時間被調回時不倒扣
        var seconds = elapsedMs / 1000
        if (offline) seconds = if (p.autoTuna) min(seconds, OFFLINE_CAP_SECONDS) else 0
        // 剩餘的毫秒留到下次，避免每秒結算時遺失小數
        val consumedMs = if (offline) elapsedMs else seconds * 1000
        val base = p.copy(lastSettle = p.lastSettle + consumedMs)
        if (seconds == 0L) return Settlement(base, 0, 0, false, 0.0)

        // 悟道丹可能在這段時間內到期：分段計算
        val start = p.lastSettle
        val buffSeconds = ((p.buffUntil - start) / 1000).coerceIn(0, seconds)
        val withBuff = rate(p, now, withBuff = true).perSecond
        val noBuff = rate(p, now, withBuff = false).perSecond
        val raw = (withBuff * buffSeconds + noBuff * (seconds - buffSeconds)).toLong()

        val need = realms.expNeed(p)
        val newExp = min(need, p.exp + raw)
        val gained = newExp - p.exp

        val years = if (p.inSeclusion) seconds * calendar.yearsPerSecond * p.place.lifeFactor else 0.0
        val state = base.copy(exp = newExp, age = p.age + years)
        return Settlement(state, gained, seconds, newExp >= need, years)
    }

    fun isDead(p: PlayerState): Boolean = realms.lifeLeft(p)?.let { it <= 0 } ?: false

    companion object {
        const val OFFLINE_CAP_SECONDS = 8 * 3600L

        /** 玩家所在的州（第一版固定在東荒洲青雲劍派）。 */
        const val HOME_REGION = "east"

        fun pct(v: Double): String = (if (v >= 0) "+" else "") + "${Math.round(v * 100)}%"
    }
}
