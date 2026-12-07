package com.qingyun.wendao.game

import kotlinx.serialization.Serializable
import kotlin.random.Random

/*
 * 容貌：角色外觀拆成零件（臉型、眉、眼、髮……），每個零件一個代碼，例如 "B03"。
 * 零件清單在 assets/config/faces.json，存檔只記代碼；之後有了分層美術圖，同一組代碼就能疊成頭像。
 */

enum class Gender(val label: String) { Male("男"), Female("女") }

/** 角色的容貌：性別與已選零件代碼（依類別順序）。 */
@Serializable
data class FaceSpec(val gender: Gender = Gender.Male, val parts: List<String> = emptyList()) {
    /** 存檔格式，例如 "M:B03,C01,D01"。 */
    fun encode(): String = (if (gender == Gender.Female) "F" else "M") + ":" + parts.joinToString(",")

    companion object {
        fun decode(s: String): FaceSpec {
            if (s.isBlank()) return FaceSpec()
            val gender = if (s.startsWith("F")) Gender.Female else Gender.Male
            return FaceSpec(gender, s.substringAfter(':', "").split(',').filter { it.isNotBlank() })
        }
    }
}

@Serializable
data class FacePartDef(
    val code: String,
    val name: String,
    /** 英文提示詞；髮型裡的 [color] 換成髮色。 */
    val prompt: String,
    val weight: Int = 10,
    val femaleWeight: Int? = null,
    val maleOnly: Boolean = false,
    /** 光頭時不可選（髮色、多數髮飾）。 */
    val needsHair: Boolean = false,
    val bald: Boolean = false,
) {
    fun weightFor(g: Gender): Int = if (g == Gender.Female) femaleWeight ?: weight else weight
    fun allowedFor(g: Gender): Boolean = !(maleOnly && g == Gender.Female)
}

@Serializable
data class FaceCategoryDef(
    val id: String,
    val name: String,
    /** one 必選一個／optional 可不選／multi 可多選。 */
    val kind: String = "one",
    /** 隨機時出現的機率（optional、multi 用）。 */
    val chance: Double = 1.0,
    val max: Int = 1,
    val parts: List<FacePartDef>,
) {
    val required get() = kind == "one"
    val multi get() = kind == "multi"
}

@Serializable
data class FacesConfig(val categories: List<FaceCategoryDef>)

class Faces(private val cfg: FacesConfig) {
    val categories get() = cfg.categories
    private val parts = cfg.categories.flatMap { c -> c.parts.map { it.code to (c to it) } }.toMap()

    fun part(code: String): FacePartDef? = parts[code]?.second
    fun categoryOf(code: String): FaceCategoryDef? = parts[code]?.first

    fun selected(spec: FaceSpec, cat: FaceCategoryDef): List<FacePartDef> =
        spec.parts.mapNotNull { parts[it] }.filter { it.first.id == cat.id }.map { it.second }

    fun isBald(spec: FaceSpec): Boolean = spec.parts.any { part(it)?.bald == true }

    /** 光頭時整類都需要頭髮的類別（髮色）不起作用。 */
    fun isActive(spec: FaceSpec, cat: FaceCategoryDef): Boolean = !(isBald(spec) && cat.parts.all { it.needsHair })

    /** 目前性別與髮型下可選的零件。 */
    fun allowed(spec: FaceSpec, p: FacePartDef): Boolean = p.allowedFor(spec.gender) && !(p.needsHair && isBald(spec))

    // ---- 隨機 ----------------------------------------------------------------

    fun random(gender: Gender, rng: Random): FaceSpec {
        var spec = FaceSpec(gender)
        for (cat in categories) {
            val roll = when (cat.kind) {
                "one" -> listOfNotNull(pick(cat, spec, rng))
                "optional" -> if (rng.nextDouble() < cat.chance) listOfNotNull(pick(cat, spec, rng)) else emptyList()
                else -> {
                    val got = mutableListOf<FacePartDef>()
                    repeat(cat.max) {
                        if (rng.nextDouble() < cat.chance) pick(cat, spec, rng, exclude = got)?.let { got += it }
                    }
                    got
                }
            }
            spec = spec.copy(parts = spec.parts + roll.map { it.code })
        }
        return normalize(spec)
    }

    /** 只重擲某一類。 */
    fun rerollCategory(spec: FaceSpec, cat: FaceCategoryDef, rng: Random): FaceSpec {
        val cleared = clear(spec, cat)
        val p = pick(cat, cleared, rng, exclude = selected(spec, cat).takeIf { cat.parts.size > 1 } ?: emptyList()) ?: return spec
        return normalize(select(cleared, p.code))
    }

    private fun pick(cat: FaceCategoryDef, spec: FaceSpec, rng: Random, exclude: List<FacePartDef> = emptyList()): FacePartDef? {
        val pool = cat.parts.filter { allowed(spec, it) && it !in exclude }
        val weighted = pool.filter { it.weightFor(spec.gender) > 0 }
        val list = weighted.ifEmpty { pool }
        if (list.isEmpty()) return null
        var r = rng.nextInt(list.sumOf { it.weightFor(spec.gender).coerceAtLeast(1) })
        for (p in list) {
            r -= p.weightFor(spec.gender).coerceAtLeast(1)
            if (r < 0) return p
        }
        return list.last()
    }

    // ---- 自訂 ----------------------------------------------------------------

    /** 點選零件：單選類別取代原本的；多選類別切換，超過上限時擠掉排在最前面的。 */
    fun select(spec: FaceSpec, code: String): FaceSpec {
        val cat = categoryOf(code) ?: return spec
        val p = part(code) ?: return spec
        if (!allowed(spec, p)) return spec
        val current = selected(spec, cat).map { it.code }
        val next = when {
            cat.multi && code in current -> current - code
            cat.multi -> (current + code).takeLast(cat.max)
            !cat.required && code in current -> emptyList()
            else -> listOf(code)
        }
        return normalize(withCategory(spec, cat, next))
    }

    fun clear(spec: FaceSpec, cat: FaceCategoryDef): FaceSpec = withCategory(spec, cat, emptyList())

    fun setGender(spec: FaceSpec, g: Gender): FaceSpec = normalize(spec.copy(gender = g))

    private fun withCategory(spec: FaceSpec, cat: FaceCategoryDef, codes: List<String>): FaceSpec {
        val others = spec.parts.filter { categoryOf(it)?.id != cat.id }
        return spec.copy(parts = order(others + codes))
    }

    private fun order(codes: List<String>): List<String> {
        val idx = categories.withIndex().associate { it.value.id to it.index }
        return codes.distinct().filter { part(it) != null }.sortedWith(compareBy({ idx[categoryOf(it)!!.id] }, { it }))
    }

    /**
     * 套用規則：拿掉性別、光頭不允許的零件；必選類別缺了就補第一個可選的。
     * 光頭時保留原本的髮色代碼（換回有髮型時沿用），只是不顯示。
     */
    fun normalize(spec: FaceSpec): FaceSpec {
        val bald = isBald(spec)
        var kept = spec.parts.filter { code ->
            val p = part(code) ?: return@filter false
            val cat = categoryOf(code)!!
            p.allowedFor(spec.gender) && !(bald && p.needsHair && !cat.required)
        }
        for (cat in categories.filter { it.required }) {
            if (kept.none { categoryOf(it)?.id == cat.id }) {
                cat.parts.firstOrNull { it.allowedFor(spec.gender) }?.let { kept = kept + it.code }
            }
        }
        // 單選類別只留一個
        val seen = mutableSetOf<String>()
        kept = kept.filter { code ->
            val cat = categoryOf(code)!!
            cat.multi || seen.add(cat.id)
        }
        return spec.copy(parts = order(kept))
    }

    // ---- 顯示 ----------------------------------------------------------------

    /** 實際顯示的零件（光頭時略過髮色；無鬚不列出）。 */
    fun visible(spec: FaceSpec): List<FacePartDef> =
        categories.filter { isActive(spec, it) }.flatMap { selected(spec, it) }.filter { it.code != "J01" }

    /** 中文描述，例如「瓜子臉、肌膚白皙、劍眉、鳳眼……」。 */
    fun describe(spec: FaceSpec): String = visible(spec).joinToString("、") { it.name }

    /** 英文提示詞，套進 國風Q版角色素材/03_提示詞/00_畫風模板_通用.md 的【角色描述】。 */
    fun prompt(spec: FaceSpec): String {
        val color = categories.firstOrNull { c -> c.parts.any { it.needsHair } && c.required }
            ?.let { selected(spec, it).firstOrNull()?.prompt } ?: "black"
        val who = if (spec.gender == Gender.Female) "a young woman" else "a young man"
        val list = categories.filter { isActive(spec, it) && !(it.required && it.parts.all { p -> p.needsHair }) }
            .flatMap { selected(spec, it) }
            .map { it.prompt.replace("[color]", color) }
        return (listOf(who) + list).joinToString(", ")
    }
}
