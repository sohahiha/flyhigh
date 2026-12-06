// 由 tools/gen_screens.py 從 xiuxian-ui-full.json 自動產生，請勿手改。
@file:Suppress("UNUSED_VARIABLE", "UnusedImport")

package com.qingyun.wendao.ui.screens.generated

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.qingyun.wendao.ui.components.*
import com.qingyun.wendao.ui.navigation.Nav
import com.qingyun.wendao.ui.navigation.Transition

data class RouteInfo(val id: String, val name: String, val note: String)

/** 設計稿的全部 49 個畫面。 */
val DesignRoutes = listOf(
    RouteInfo("home", "洞府", "主畫面：洞府位於東荒洲青雲劍派山門內（後期可遷入虛空亂流海的私人洞天）。顯示境界、修為與壽元，是修煉、突破與各項洞府事務的入口。"),
    RouteInfo("cultivate", "閉關修煉", "沉浸式打坐畫面：環形進度顯示本境界修為，可開啟加成與自動吐納。"),
    RouteInfo("breakthrough", "突破境界", "突破前的確認頁：成功率、消耗與失敗懲罰，可選擇服用輔助丹藥。"),
    RouteInfo("result", "突破成功", "突破成功的結果對話框，覆蓋在洞府畫面之上。"),
    RouteInfo("fail", "突破失敗", "渡劫失敗的結果對話框：說明懲罰並提供補救方式。"),
    RouteInfo("character", "道友資料", "角色屬性：靈根、各項數值與裝備中的法寶。"),
    RouteInfo("skills", "功法", "功法列表：依分類瀏覽已習得與可參悟的功法，顯示品階與修習層數。"),
    RouteInfo("skillDetail", "功法詳情", "單一功法的效果與各重境界，可設為主修或修習下一重。"),
    RouteInfo("bag", "儲物袋", "背包：丹藥、法寶、材料與符籙的格狀陳列，可搜尋與篩選。"),
    RouteInfo("alchemy", "煉丹", "煉丹玩法：選丹方、備藥材、調整火候，火候越接近最佳值成丹率越高。"),
    RouteInfo("field", "藥園靈田", "種植玩法：靈田種下靈草，隨時間成熟後採收，可施法加速。"),
    RouteInfo("market", "坊市", "交易玩法：向商鋪購買丹藥材料，或在拍賣行競標稀有寶物。"),
    RouteInfo("pet", "靈寵", "靈寵玩法：餵養提升親密度，出戰協助戰鬥，達條件後可進化。"),
    RouteInfo("realm", "秘境", "秘境列表：依推薦境界選擇副本，另有隨機奇遇與待解鎖的秘境。"),
    RouteInfo("battle", "鬥法", "回合制戰鬥：上方為妖獸與血量，下方為自身氣血、靈力與技能列。"),
    RouteInfo("battleResult", "戰鬥結算", "勝利結算：評價、修為與掉落，可繼續下一層或返回。"),
    RouteInfo("encounter", "奇遇", "文字冒險事件：依選擇與屬性判定獲得獎勵或觸發後續劇情。"),
    RouteInfo("sect", "宗門", "宗門主頁：身分與貢獻，並通往任務、藏經閣、煉丹房、大比與傳音。"),
    RouteInfo("quests", "宗門任務", "任務玩法：接取日常、週常任務換取貢獻，貢獻用於兌換與晉升。"),
    RouteInfo("ranking", "天驕榜", "排行榜與宗門大比：查看修為、戰力與宗門排名，並報名大比。"),
    RouteInfo("chat", "道友傳音", "社交：宗門頻道、世界頻道與私訊。"),
    RouteInfo("daily", "每日功課", "簽到與每日任務：完成活躍度目標可領取寶箱。"),
    RouteInfo("settings", "設定", "遊戲設定：音效、推播通知與帳號。"),
    RouteInfo("hub", "更多玩法", "功能總目錄：依系統列出所有玩法入口，從洞府左上角選單進入。"),
    RouteInfo("create", "創角", "開局：觸碰測靈石決定靈根，取道號並選擇出身，出身影響初始資源。"),
    RouteInfo("tutorial", "新手引導", "新手引導：引路仙子逐步帶玩家熟悉修煉、突破與秘境。"),
    RouteInfo("story", "主線劇情", "主線章節：顯示目前目標與各章進度，可一鍵前往目標地點。"),
    RouteInfo("worldMap", "九州地圖", "凡界・太初靈界的地圖。靈氣由四方流向中央，越往內靈氣越濃、境界要求越高。區域標籤顯示靈氣星級、推薦境界與進入條件；同州內可修復區域傳送陣瞬移，跨州需上古傳送陣，跨海與天塹需靈舟（後期）。遊歷途中隨機觸發奇遇。"),
    RouteInfo("heartDemon", "心魔劫", "心魔劫：渡劫失敗或心魔值過高時觸發，以問心選擇化解心魔。"),
    RouteInfo("formation", "洞府陣法", "陣法：在洞府陣眼佈置陣盤，提供修煉、防禦等常駐加成。"),
    RouteInfo("rebirth", "轉世輪迴", "輪迴：在冥界酆都鬼城的輪迴井轉世，重置境界，保留宿慧（悟性與天賦）、輪迴點與前世記憶；壽元將盡時亦可持招魂幡兵解轉修鬼仙（後期）。"),
    RouteInfo("forge", "煉器", "煉器：依圖紙鍛造法寶，或強化、鑲嵌已有法寶。"),
    RouteInfo("talisman", "符籙", "符籙：手指描繪符文的小遊戲，精準度決定符籙品質。"),
    RouteInfo("codex", "圖鑑", "圖鑑：收錄遇過的妖獸、靈草、法寶與人物，達成收集數可領獎。"),
    RouteInfo("master", "師徒", "師徒：向師尊請安累積情誼，換取傳功；築基後可收徒。"),
    RouteInfo("partner", "道侶", "道侶：贈禮、同遊提升情緣，情緣滿後結為道侶並解鎖雙修。"),
    RouteInfo("alliance", "仙盟", "仙盟：多個宗門結盟，參與每週盟戰爭奪據點。"),
    RouteInfo("party", "組隊副本", "組隊副本：最多 4 人組隊挑戰高難度秘境，可邀請道友或自動匹配。"),
    RouteInfo("arena", "論劍台", "PVP：以段位積分匹配對手，每日有挑戰次數。"),
    RouteInfo("mail", "飛劍傳書", "郵件：系統補償、宗門月俸與活動獎勵的附件領取。"),
    RouteInfo("achievement", "成就", "成就與稱號：達成里程碑獲得獎勵，稱號可裝備並顯示在名字旁。"),
    RouteInfo("events", "限時活動", "活動中心：限時加成、祈福抽獎與登入獎勵。"),
    RouteInfo("shop", "商城", "商城：月卡、戰令與禮包（價格為示意，付款流程另行設計）。"),
    RouteInfo("battlePass", "戰令", "戰令：完成每日與每週任務升級，領取免費與進階兩條獎勵線。"),
    RouteInfo("threeRealms", "三界圖", "蒼穹由上到下：天界（仙氣、仙晶）、凡界（靈氣、靈石）、冥界（陰氣、陰魂石與功德），三界之外為空間夾縫與天外魔域，終局為鴻蒙混沌海（大羅金仙解鎖）。建木貫穿三界。"),
    RouteInfo("regionDetail", "區域詳情", "單一州的介紹（以東荒洲為例）：極東之地，青翠山脈與萬年古林，四季分明。中小宗門與家族林立，沒有元嬰以上大能坐鎮；是開局、主線第一卷、宗門任務、坊市與靈田的起點。"),
    RouteInfo("expedition", "徒弟遠征", "選徒弟 → 選州 → 選時長，按時間回報收益；上方顯示進行中的遠征倒數。"),
    RouteInfo("worldCalendar", "世界曆", "世界曆年份與世界事件：靈氣潮汐輪替、太古戰場倒數、下一屆仙道大會。"),
    RouteInfo("ascension", "飛升", "渡劫成功後的過場：經九重天劫台或建木樹冠進入天界三十三重天闕。靈力轉仙元、壽元上限解除；凡界人際關係保留。天界畫面尚未製作。入口：突破成功（渡劫境界）。"),
)

/** 依路由顯示設計稿畫面（假資料版）。 */
@Composable
fun MockScreen(route: String, nav: Nav) {
    when (route) {
        "home" -> HomeMockScreen(nav)
        "cultivate" -> CultivateMockScreen(nav)
        "breakthrough" -> BreakthroughMockScreen(nav)
        "result" -> ResultMockScreen(nav)
        "fail" -> FailMockScreen(nav)
        "character" -> CharacterMockScreen(nav)
        "skills" -> SkillsMockScreen(nav)
        "skillDetail" -> SkillDetailMockScreen(nav)
        "bag" -> BagMockScreen(nav)
        "alchemy" -> AlchemyMockScreen(nav)
        "field" -> FieldMockScreen(nav)
        "market" -> MarketMockScreen(nav)
        "pet" -> PetMockScreen(nav)
        "realm" -> RealmMockScreen(nav)
        "battle" -> BattleMockScreen(nav)
        "battleResult" -> BattleResultMockScreen(nav)
        "encounter" -> EncounterMockScreen(nav)
        "sect" -> SectMockScreen(nav)
        "quests" -> QuestsMockScreen(nav)
        "ranking" -> RankingMockScreen(nav)
        "chat" -> ChatMockScreen(nav)
        "daily" -> DailyMockScreen(nav)
        "settings" -> SettingsMockScreen(nav)
        "hub" -> HubMockScreen(nav)
        "create" -> CreateMockScreen(nav)
        "tutorial" -> TutorialMockScreen(nav)
        "story" -> StoryMockScreen(nav)
        "worldMap" -> WorldMapMockScreen(nav)
        "heartDemon" -> HeartDemonMockScreen(nav)
        "formation" -> FormationMockScreen(nav)
        "rebirth" -> RebirthMockScreen(nav)
        "forge" -> ForgeMockScreen(nav)
        "talisman" -> TalismanMockScreen(nav)
        "codex" -> CodexMockScreen(nav)
        "master" -> MasterMockScreen(nav)
        "partner" -> PartnerMockScreen(nav)
        "alliance" -> AllianceMockScreen(nav)
        "party" -> PartyMockScreen(nav)
        "arena" -> ArenaMockScreen(nav)
        "mail" -> MailMockScreen(nav)
        "achievement" -> AchievementMockScreen(nav)
        "events" -> EventsMockScreen(nav)
        "shop" -> ShopMockScreen(nav)
        "battlePass" -> BattlePassMockScreen(nav)
        "threeRealms" -> ThreeRealmsMockScreen(nav)
        "regionDetail" -> RegionDetailMockScreen(nav)
        "expedition" -> ExpeditionMockScreen(nav)
        "worldCalendar" -> WorldCalendarMockScreen(nav)
        "ascension" -> AscensionMockScreen(nav)
        else -> ScreenScaffold(topBar = { DTopAppBar("找不到畫面", "arrow_back", onNav = { nav.back() }) }) { DText(route) }
    }
}
