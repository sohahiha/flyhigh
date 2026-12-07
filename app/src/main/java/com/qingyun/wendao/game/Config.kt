package com.qingyun.wendao.game

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/*
 * assets/config 下各 JSON 檔的資料模型。遊戲核心只讀這些模型，不寫死任何數值。
 * 純 Kotlin，不依賴 Android，方便單元測試。
 */

@Serializable
data class StageDef(val name: String, val from: Int, val to: Int)

@Serializable
data class MinorBreakDef(
    val withinStage: Double,
    val crossStage: Double,
    val failExpLoss: Double,
    val failHeartDemon: Int,
)

@Serializable
data class MajorFailDef(val expLoss: Double, val heartDemon: Int)

@Serializable
data class MajorBreakDef(
    val to: String? = null,
    val unlocks: List<String> = emptyList(),
    val items: Map<String, Int> = emptyMap(),
    val stones: Long = 0,
    val baseChance: Double,
    /** none／thunder 雷劫／heartDemon 必過心魔劫／soul 凝練元神／law 法則／ascend 飛升 */
    val trial: String = "none",
    val desc: String = "",
)

@Serializable
data class RealmDef(
    val id: String,
    val name: String,
    /** 壽元上限（年）；null 表示無上限（渡劫）。 */
    val lifespan: Int? = null,
    /** 閉關時每息（每秒）基礎修為。 */
    val baseRate: Double,
    val layerExp: List<Long>,
    val power: Double,
    val stoneBase: Long,
    val abilities: List<String> = emptyList(),
    val regions: List<String> = emptyList(),
    val body: String = "",
    val buddha: String = "",
    val ghost: String = "",
    val demon: String = "",
    val majorBreak: MajorBreakDef,
)

@Serializable
data class ImmortalRealmDef(val id: String, val name: String, val ability: String, val gate: String? = null)

@Serializable
data class RealmsConfig(
    val stages: List<StageDef>,
    val minorBreak: MinorBreakDef,
    val majorFail: MajorFailDef,
    val realms: List<RealmDef>,
    val immortal: List<ImmortalRealmDef> = emptyList(),
    val immortalStages: List<String> = emptyList(),
)

@Serializable
data class ItemDef(
    val id: String,
    val name: String,
    /** pill／treasure／material／talisman */
    val type: String,
    val grade: String,
    val desc: String,
    val price: Long = 0,
    val icon: String = "category",
    val origin: String? = null,
    val effect: Map<String, kotlinx.serialization.json.JsonPrimitive> = emptyMap(),
) {
    fun effectDouble(key: String): Double? = effect[key]?.content?.toDoubleOrNull()
    fun effectString(key: String): String? = effect[key]?.content
}

@Serializable
data class ItemsConfig(val items: List<ItemDef>)

@Serializable
data class MonsterDef(val name: String, val realm: String, val layer: Int, val mult: Double = 1.0, val icon: String = "pets")

@Serializable
data class DropDef(val item: String, val chance: Double, val min: Int = 1, val max: Int = 1, val minFloor: Int = 1)

@Serializable
data class SecretRealmDef(
    val id: String,
    val name: String,
    val recommend: String,
    /** 每日可進入次數；0 表示不限。 */
    val dailyRuns: Int = 0,
    val floors: Int,
    val monsters: List<MonsterDef>,
    val drops: List<DropDef> = emptyList(),
    /** 首次通關某層的獎勵：層數 → 物品 → 數量。 */
    val firstClear: Map<String, Map<String, Int>> = emptyMap(),
    val stonesPerFloor: Long = 0,
    val expPerFloor: Long = 0,
)

@Serializable
data class RegionDef(
    val id: String,
    val name: String,
    val alias: String? = null,
    /** outer 外域／inner 內域／central 中州／sea 四海 */
    val group: String,
    val stars: Int,
    val recommend: String,
    val minRealm: String,
    val entry: String? = null,
    val specialty: List<String> = emptyList(),
    val factions: List<String> = emptyList(),
    val places: List<String> = emptyList(),
    val role: String = "",
    val secretRealms: List<SecretRealmDef> = emptyList(),
)

@Serializable
data class RegionsConfig(val regions: List<RegionDef>, val tideOrder: List<String>)

@Serializable
data class EventDef(
    val id: String,
    val name: String,
    val periodDays: Double,
    val durationDays: Double,
    val desc: String,
    val rotate: String? = null,
)

@Serializable
data class EventsConfig(
    val epoch: String,
    val epochYear: Int,
    val yearsPerDay: Double,
    val events: List<EventDef>,
)

@Serializable
data class SkillDef(
    val id: String,
    val name: String,
    val category: String,
    val grade: String,
    val element: String,
    val maxLevel: Int,
    val effect: Map<String, Double> = emptyMap(),
    val source: String = "",
    val desc: String = "",
)

@Serializable
data class SkillsConfig(val skills: List<SkillDef>)

@Serializable
data class RecipeDef(
    val id: String,
    val output: String,
    val inputs: Map<String, Int>,
    val bestHeat: Int = 50,
    val heatWindow: Int = 20,
    val minutes: Int = 0,
    val baseChance: Double = 1.0,
    val source: String? = null,
    val ink: String? = null,
)

@Serializable
data class RecipesConfig(
    val pills: List<RecipeDef>,
    val forge: List<RecipeDef> = emptyList(),
    val talisman: List<RecipeDef> = emptyList(),
)

@Serializable
data class PetDef(
    val id: String,
    val name: String,
    val species: String,
    val origin: String,
    val element: String,
    val skill: String,
    val desc: String = "",
)

@Serializable
data class PetsConfig(val stages: List<String>, val pets: List<PetDef>)

/** 全部設定資料。由 data 層從 assets 讀檔後以 [GameConfig.parse] 建立。 */
class GameConfig(
    val realms: RealmsConfig,
    val items: ItemsConfig,
    val regions: RegionsConfig,
    val events: EventsConfig,
    val skills: SkillsConfig,
    val recipes: RecipesConfig,
    val pets: PetsConfig,
    val faces: FacesConfig,
) {
    private val itemMap = items.items.associateBy { it.id }
    private val regionMap = regions.regions.associateBy { it.id }

    fun item(id: String): ItemDef = itemMap[id] ?: error("未知物品：$id")
    fun itemOrNull(id: String): ItemDef? = itemMap[id]
    fun region(id: String): RegionDef = regionMap[id] ?: error("未知區域：$id")
    fun realmIndex(id: String): Int = realms.realms.indexOfFirst { it.id == id }.also { require(it >= 0) { "未知境界：$id" } }
    fun secretRealm(id: String): Pair<RegionDef, SecretRealmDef> =
        regions.regions.firstNotNullOf { r -> r.secretRealms.firstOrNull { it.id == id }?.let { r to it } }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        /** [read] 依檔名（例如 "realms.json"）回傳檔案內容。 */
        fun parse(read: (String) -> String) = GameConfig(
            realms = json.decodeFromString(read("realms.json")),
            items = json.decodeFromString(read("items.json")),
            regions = json.decodeFromString(read("regions.json")),
            events = json.decodeFromString(read("events.json")),
            skills = json.decodeFromString(read("skills.json")),
            recipes = json.decodeFromString(read("recipes.json")),
            pets = json.decodeFromString(read("pets.json")),
            faces = json.decodeFromString(read("faces.json")),
        )
    }
}
