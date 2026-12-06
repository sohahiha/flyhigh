package com.qingyun.wendao.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CreationTest {
    @Test fun rootsAreDistinctAndSorted() {
        repeat(200) {
            val r = Creation.rollRoots(Random(it))
            assertTrue(r.size in 1..5)
            assertEquals(r.distinct(), r)
            assertEquals(r.sortedBy { e -> e.ordinal }, r)
        }
    }

    @Test fun originsChangeStartingResources() {
        val roots = listOf(Element.Wood, Element.Water)
        val w = Creation.create("李長生", Origin.Wanderer, roots, 2, 0, 0)
        val c = Creation.create("李長生", Origin.Clan, roots, 2, 0, 0)
        val s = Creation.create("李長生", Origin.Scholar, roots, 2, 0, 0)
        assertTrue(c.stones > w.stones)
        assertEquals(10, w.luck)
        assertEquals(3, s.comprehension)
        assertEquals(6, c.count("huiling_dan"))
        assertEquals("木水雙靈根", SpiritRoot.label(roots))
    }

    @Test fun nameLength() {
        assertTrue(Creation.validName("李長生"))
        assertFalse(Creation.validName("李"))
        assertFalse(Creation.validName("一二三四五六七"))
    }
}
