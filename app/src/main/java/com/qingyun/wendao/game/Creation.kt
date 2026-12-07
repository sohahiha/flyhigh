package com.qingyun.wendao.game

import kotlin.random.Random

/** 創角：測靈根、悟性與出身帶來的初始資源。 */
object Creation {
    const val MAX_ROLLS = 3

    /** 靈根數量的權重：單靈根最稀有。 */
    private val countWeights = listOf(1 to 5, 2 to 20, 3 to 35, 4 to 25, 5 to 15)
    private val compWeights = listOf(0 to 15, 1 to 35, 2 to 30, 3 to 15, 4 to 5)

    private fun <T> weighted(list: List<Pair<T, Int>>, rng: Random): T {
        var r = rng.nextInt(list.sumOf { it.second })
        for ((v, w) in list) {
            if (r < w) return v
            r -= w
        }
        return list.last().first
    }

    fun rollRoots(rng: Random): List<Element> {
        val n = weighted(countWeights, rng)
        return Element.entries.shuffled(rng).take(n).sortedBy { it.ordinal }
    }

    fun rollComprehension(rng: Random): Int = weighted(compWeights, rng)

    fun validName(name: String): Boolean = name.trim().length in 2..6

    fun create(
        name: String,
        origin: Origin,
        roots: List<Element>,
        comprehension: Int,
        now: Long,
        dayIndex: Long,
        face: FaceSpec = FaceSpec(),
    ): PlayerState {
        val base = mapOf("huiling_dan" to 3, "humai_dan" to 1, "huo_fu" to 2, "qingfeng_jian" to 1, "qingxin_dan" to 1)
        val (stones, extra, comp, luck) = when (origin) {
            Origin.Wanderer -> Quad(300L, emptyMap(), comprehension, 10)
            Origin.Clan -> Quad(1500L, mapOf("huiling_dan" to 3), comprehension, 5)
            Origin.Scholar -> Quad(500L, emptyMap(), (comprehension + 1).coerceAtMost(4), 0)
        }
        return PlayerState(
            name = name.trim(),
            origin = origin,
            roots = roots,
            comprehension = comp,
            luck = luck,
            stones = stones,
            lastSettle = now,
            createdAt = now,
            dayIndex = dayIndex,
            face = face,
        ).addItems(base).addItems(extra)
    }

    private data class Quad(val stones: Long, val items: Map<String, Int>, val comp: Int, val luck: Int)
}
