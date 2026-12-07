package com.qingyun.wendao.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class FaceTest {
    private val faces = TestSupport.game.faces

    @Test fun everyPartHasThumbnail() {
        val codes = faces.categories.flatMap { c -> c.parts.map { it.code } }
        assertEquals(codes.distinct(), codes)
        for (c in codes) assertTrue("缺縮圖 $c", File("src/main/assets/face/$c.webp").exists())
    }

    @Test fun randomFacesFollowRules() {
        repeat(500) { seed ->
            val g = if (seed % 2 == 0) Gender.Male else Gender.Female
            val f = faces.random(g, Random(seed))
            assertEquals(f, faces.normalize(f))
            for (cat in faces.categories) {
                val n = faces.selected(f, cat).size
                if (cat.required) assertEquals("${cat.name} seed=$seed", 1, n) else assertTrue(n <= cat.max)
            }
            val bald = faces.isBald(f)
            for (code in f.parts) {
                val p = faces.part(code)!!
                if (g == Gender.Female) assertFalse(p.maleOnly)
                if (bald && p.needsHair) assertTrue(faces.categoryOf(code)!!.required)
            }
        }
    }

    @Test fun rareAndCustomOnlyParts() {
        val all = (0 until 2000).flatMap { faces.random(Gender.Male, Random(it)).parts }
        assertFalse("白長眉只能自訂", "D05" in all)
        assertTrue(all.count { it == "F01" } > all.count { it == "F12" } * 5)
    }

    @Test fun selectAndGender() {
        var f = faces.random(Gender.Male, Random(1))
        f = faces.select(f, "J07")
        assertTrue("J07" in f.parts)
        f = faces.setGender(f, Gender.Female)
        assertTrue("女性鬍子回到無鬚", "J01" in f.parts && "J07" !in f.parts)
        assertFalse("女性不能選鬍子", "J09" in faces.select(f, "J09").parts)

        // 多選：最多 2 個，再點擠掉最早的；再點一次取消
        f = faces.select(faces.select(faces.select(f, "L01"), "L02"), "L03")
        assertEquals(listOf("L02", "L03"), f.parts.filter { it.startsWith("L") })
        f = faces.select(f, "L02")
        assertEquals(listOf("L03"), f.parts.filter { it.startsWith("L") })

        // 光頭：髮飾拿掉、髮色保留但不顯示
        f = faces.select(faces.select(faces.select(f, "M01"), "N07"), "O01")
        f = faces.select(f, "M12")
        assertTrue(faces.isBald(f))
        assertFalse("O01" in f.parts)
        assertTrue("N07" in f.parts)
        assertFalse(faces.describe(f).contains("赤紅髮"))
        assertFalse("光頭不能選髮色", faces.select(f, "N01").parts.contains("N01"))
    }

    @Test fun encodeAndPrompt() {
        val f = faces.normalize(FaceSpec(Gender.Female, listOf("M06", "N04", "B03", "O07")))
        assertEquals(f, FaceSpec.decode(f.encode()))
        assertEquals(FaceSpec(), FaceSpec.decode(""))
        val prompt = faces.prompt(f)
        assertTrue(prompt, prompt.startsWith("a young woman, slim V-shaped face"))
        assertTrue(prompt, "silver-white hair in a high ponytail" in prompt)
        assertFalse(prompt, prompt.contains("[color]"))
        assertTrue(faces.describe(f).startsWith("瓜子臉"))
    }
}
