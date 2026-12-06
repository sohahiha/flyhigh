package com.qingyun.wendao.game

import java.io.File

/** 單元測試直接讀 assets 裡的正式設定檔，確保資料與邏輯一起被驗證。 */
object TestSupport {
    val config: GameConfig by lazy {
        GameConfig.parse { File("src/main/assets/config/$it").readText() }
    }
    val game by lazy { Game(config) }

    const val T0 = 1_780_000_000_000L // 2026-05-28 左右

    fun player(
        realm: Int = 0,
        layer: Int = 1,
        exp: Long = 0,
        roots: List<Element> = listOf(Element.Wood, Element.Water, Element.Metal),
        now: Long = T0,
    ) = PlayerState(
        name = "測試", origin = Origin.Wanderer, roots = roots, comprehension = 0,
        realm = realm, layer = layer, exp = exp, lastSettle = now, createdAt = now, mainSkill = "none",
    )
}
