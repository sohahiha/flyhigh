package com.qingyun.wendao.game

import java.time.Instant
import kotlin.math.floor

/**
 * 世界曆：以（伺服器）時間換算，現實 1 天 = 世界曆 [EventsConfig.yearsPerDay] 年。
 * 世界曆只用於全服活動排程，與角色壽元分開計算。
 */
class WorldCalendar(private val cfg: EventsConfig, private val tideOrder: List<String>) {
    private val epochMs = Instant.parse(cfg.epoch).toEpochMilli()

    fun days(now: Long): Double = (now - epochMs) / DAY_MS.toDouble()

    /** 世界曆年份（整數年）。 */
    fun year(now: Long): Long = cfg.epochYear + floor(days(now) * cfg.yearsPerDay).toLong()

    /** 每一現實秒等於幾年（壽元換算也用這個比例）。 */
    val yearsPerSecond: Double get() = cfg.yearsPerDay / 86_400.0

    /** 目前靈氣潮汐輪到的州（regions.json 的 id）。 */
    fun tideRegion(now: Long): String {
        val tide = cfg.events.first { it.id == "tide" }
        val idx = floor(days(now) / tide.periodDays).toLong().mod(tideOrder.size)
        return tideOrder[idx]
    }

    data class EventStatus(
        val event: EventDef,
        val active: Boolean,
        /** 進行中：距結束；未開始：距下次開啟。 */
        val millisLeft: Long,
        /** 第幾屆（從 1 起算）。 */
        val cycle: Long,
    )

    fun status(eventId: String, now: Long): EventStatus = status(cfg.events.first { it.id == eventId }, now)

    fun status(e: EventDef, now: Long): EventStatus {
        val d = days(now)
        val cycle = floor(d / e.periodDays).toLong()
        val into = d - cycle * e.periodDays
        val active = into < e.durationDays
        val left = if (active) e.durationDays - into else e.periodDays - into
        return EventStatus(e, active, (left * DAY_MS).toLong(), cycle + 1)
    }

    fun all(now: Long): List<EventStatus> = cfg.events.map { status(it, now) }

    /** 換日用的日序（UTC+8 的日界線）。 */
    fun dayIndex(now: Long): Long = Math.floorDiv(now + 8 * HOUR_MS, DAY_MS)

    companion object {
        const val HOUR_MS = 3_600_000L
        const val DAY_MS = 86_400_000L

        /** 例如「9 天」「5 小時」「12 分」。 */
        fun shortDuration(ms: Long): String = when {
            ms >= DAY_MS -> "${ms / DAY_MS} 天"
            ms >= HOUR_MS -> "${ms / HOUR_MS} 小時"
            else -> "${(ms / 60_000).coerceAtLeast(1)} 分"
        }
    }
}
