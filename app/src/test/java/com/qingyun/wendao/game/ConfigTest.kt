package com.qingyun.wendao.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfigTest {
    private val cfg = TestSupport.config

    @Test fun nineRealmsWithNineLayers() {
        assertEquals(listOf("煉氣", "築基", "結丹", "元嬰", "化神", "煉虛", "合體", "大乘", "渡劫"), cfg.realms.realms.map { it.name })
        cfg.realms.realms.forEach { assertEquals(it.name, 9, it.layerExp.size) }
    }

    @Test fun lifespanGrowsWithRealm() {
        val spans = cfg.realms.realms.mapNotNull { it.lifespan }
        assertEquals(spans.sorted(), spans)
        assertEquals(120, spans.first())
    }

    @Test fun everyReferencedItemExists() {
        cfg.realms.realms.forEach { r -> r.majorBreak.items.keys.forEach { assertNotNull(it, cfg.itemOrNull(it)) } }
        cfg.regions.regions.forEach { r ->
            r.entry?.let { assertNotNull(it, cfg.itemOrNull(it)) }
            r.secretRealms.forEach { d ->
                d.drops.forEach { assertNotNull(it.item, cfg.itemOrNull(it.item)) }
                d.monsters.forEach { m -> cfg.realmIndex(m.realm) }
                assertEquals(d.floors, d.monsters.size)
            }
        }
        cfg.recipes.pills.forEach { r -> (r.inputs.keys + r.output).forEach { assertNotNull(it, cfg.itemOrNull(it)) } }
    }

    @Test fun nineProvincesAndFourSeas() {
        val g = cfg.regions.regions.groupBy { it.group }.mapValues { it.value.size }
        assertEquals(9, g.filterKeys { it != "sea" }.values.sum())
        assertEquals(4, g["sea"])
        assertTrue(cfg.regions.tideOrder.all { id -> cfg.regions.regions.any { it.id == id } })
    }

    @Test fun eventCyclesMatchWorldSetting() {
        val days = cfg.events.events.associate { it.id to it.periodDays }
        assertEquals(5.0, days["tide"])
        assertEquals(15.0, days["battlefield"])
        assertEquals(25.0, days["guixu_eye"])
        assertEquals(30.0, days["wanjiexu"])
        assertEquals(50.0, days["daohui"])
        assertEquals(250.0, days["liangjie"])
    }
}
