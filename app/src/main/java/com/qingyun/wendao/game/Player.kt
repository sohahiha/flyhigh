package com.qingyun.wendao.game

import kotlinx.serialization.Serializable

/** 五行靈根。 */
enum class Element(val label: String) { Wood("木"), Water("水"), Metal("金"), Fire("火"), Earth("土") }

/** 出身：影響初始資源與屬性。 */
enum class Origin(val label: String, val desc: String) {
    Wanderer("散修", "奇遇機率 +10%、初始靈石少"),
    Clan("修仙世家", "初始靈石多、家族援助（回靈丹 ×3）"),
    Scholar("凡人書生", "悟性 +1 階"),
}

/** 閉關地點：修為倍率與壽元消耗倍率。 */
enum class SeclusionPlace(val label: String, val expFactor: Double, val lifeFactor: Double) {
    Cave("洞府", 1.0, 1.0),
    Sumeru("小須彌幻境", 10.0, 1.0),
    GuixuRift("歸墟時間裂隙", 365.0, 365.0),
}

/** 悟性五階：丁、丙、乙、甲、甲上。 */
val ComprehensionLabels = listOf("丁", "丙", "乙", "甲", "甲上")

/**
 * 角色存檔的完整狀態（不可變）。所有遊戲邏輯都是 PlayerState → PlayerState 的純函式。
 * 時間一律用 epoch 毫秒。
 */
@Serializable
data class PlayerState(
    val name: String,
    val origin: Origin,
    val roots: List<Element>,
    /** 悟性階數 0..4。 */
    val comprehension: Int,
    /** 氣運：奇遇機率加成（百分點）。 */
    val luck: Int = 0,
    /** 境界索引（realms.json 的 realms 陣列）。 */
    val realm: Int = 0,
    /** 層數 1..9。 */
    val layer: Int = 1,
    val exp: Long = 0,
    /** 目前年歲（年）。壽元剩餘 = 上限 − 年歲。 */
    val age: Double = 16.0,
    val stones: Long = 0,
    /** 心魔 0..100。 */
    val heartDemon: Int = 0,
    /** 道心 0..100，低於 50 走火入魔。 */
    val daoHeart: Int = 85,
    val inSeclusion: Boolean = false,
    val autoTuna: Boolean = true,
    val demonGuard: Boolean = false,
    val place: SeclusionPlace = SeclusionPlace.Cave,
    /** 上次時間結算的時間戳。 */
    val lastSettle: Long,
    /** 悟道丹效果結束時間。 */
    val buffUntil: Long = 0,
    val inventory: Map<String, Int> = emptyMap(),
    /** 秘境 id → 已通關最高層。 */
    val dungeonBest: Map<String, Int> = emptyMap(),
    /** 已領取的首通獎勵，格式 "秘境id:層"。 */
    val firstClears: Set<String> = emptySet(),
    /** 每日次數：秘境 id → 已用次數；dayIndex 換日歸零。 */
    val dailyRuns: Map<String, Int> = emptyMap(),
    val dayIndex: Long = 0,
    /** 體修副修層數（煉皮一層起算的總層數）。 */
    val bodyLayer: Int = 1,
    val mainSkill: String = "qingyun_tuna",
    val equipped: String? = "qingfeng_jian",
    val tutorialDone: Boolean = false,
    val createdAt: Long,
    /** 容貌零件（faces.json）。 */
    val face: FaceSpec = FaceSpec(),
) {
    fun count(itemId: String): Int = inventory[itemId] ?: 0

    fun addItems(items: Map<String, Int>): PlayerState {
        if (items.isEmpty()) return this
        val inv = inventory.toMutableMap()
        for ((id, n) in items) {
            val v = (inv[id] ?: 0) + n
            if (v > 0) inv[id] = v else inv.remove(id)
        }
        return copy(inventory = inv)
    }

    fun removeItems(items: Map<String, Int>): PlayerState = addItems(items.mapValues { -it.value })

    fun hasItems(items: Map<String, Int>): Boolean = items.all { (id, n) -> count(id) >= n }
}

/** 境界相關的查詢與顯示文字。 */
class Realms(private val cfg: RealmsConfig) {
    val list get() = cfg.realms

    fun def(p: PlayerState): RealmDef = cfg.realms[p.realm]

    fun stageName(layer: Int): String = cfg.stages.first { layer in it.from..it.to }.name

    /** 例如「築基三層・初期」。 */
    fun label(realm: Int, layer: Int): String = "${cfg.realms[realm].name}${ChineseNumber.of(layer)}層・${stageName(layer)}"

    fun label(p: PlayerState) = label(p.realm, p.layer)

    fun expNeed(p: PlayerState): Long = cfg.realms[p.realm].layerExp[p.layer - 1]

    fun lifespan(p: PlayerState): Int? = cfg.realms[p.realm].lifespan

    /** 剩餘壽元（年）；無上限時回傳 null。 */
    fun lifeLeft(p: PlayerState): Double? = lifespan(p)?.let { it - p.age }

    /** 戰力倍率：境界基準 × 層數成長。 */
    fun power(realm: Int, layer: Int): Double = cfg.realms[realm].power * (1 + 0.12 * (layer - 1))

    /** 體修境界文字，例如「煉皮 三層」。 */
    fun bodyLabel(bodyLayer: Int): String {
        val r = ((bodyLayer - 1) / 9).coerceIn(0, cfg.realms.lastIndex)
        val l = (bodyLayer - 1) % 9 + 1
        return "${cfg.realms[r].body} ${ChineseNumber.of(l)}層"
    }
}

object ChineseNumber {
    private val digits = listOf("零", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十")
    fun of(n: Int): String = digits.getOrElse(n) { n.toString() }
}

/** 靈根資質：靈根越少越純。 */
object SpiritRoot {
    fun quality(roots: List<Element>): String = when (roots.size) {
        1 -> "天靈根"
        2 -> "上等"
        3 -> "中等"
        4 -> "下等"
        else -> "偽靈根"
    }

    /** 修煉速度加成。 */
    fun bonus(roots: List<Element>): Double = when (roots.size) {
        1 -> 0.6
        2 -> 0.15
        3 -> 0.0
        4 -> -0.15
        else -> -0.3
    }

    fun label(roots: List<Element>): String {
        val names = roots.joinToString("") { it.label }
        return when (roots.size) {
            1 -> "${names}天靈根"
            2 -> "${names}雙靈根"
            3 -> "${names}三靈根"
            4 -> "${names}四靈根"
            else -> "五行偽靈根"
        }
    }
}
