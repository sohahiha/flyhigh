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

/** 「更多玩法」設計稿畫面（假資料）。 */
// 功能總目錄：依系統列出所有玩法入口，從洞府左上角選單進入。
@Composable
fun HubMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("更多玩法", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        DText("開局與主線", size = 14, bold = true)
        Column {
            DListItem("主線劇情", "第三章 · 青雲試煉", "menu_book", "chevron_right", onClick = { nav.go("story", Transition.Slide) })
            DListItem("三界圖", "天界、凡界、冥界、空間夾縫", "public", "chevron_right", onClick = { nav.go("threeRealms", Transition.Slide) })
            DListItem("九州地圖", "遊歷東荒洲，觸發奇遇", "map", "chevron_right", onClick = { nav.go("worldMap", Transition.Slide) })
            DListItem("創角（重新開始）", "測靈根、取道號、選出身", "person", "chevron_right", onClick = { nav.go("create", Transition.Slide) })
            DListItem("世界曆", "仙曆 3,286 年 · 靈氣潮汐輪至東荒洲", "event", "chevron_right", onClick = { nav.go("worldCalendar", Transition.Slide) })
        }
        DText("修煉深化", size = 14, bold = true)
        Column {
            DListItem("心魔劫", "道心考驗 · 心魔值 35", "psychology", "chevron_right", onClick = { nav.go("heartDemon", Transition.Slide) })
            DListItem("洞府陣法", "聚靈陣 Lv.3", "blur_on", "chevron_right", onClick = { nav.go("formation", Transition.Slide) })
            DListItem("轉世輪迴", "輪迴點 +120 可兌換天賦", "autorenew", "chevron_right", onClick = { nav.go("rebirth", Transition.Slide) })
        }
        DText("製作", size = 14, bold = true)
        Column {
            DListItem("煉器房", "鍛造、強化、鑲嵌法寶", "construction", "chevron_right", onClick = { nav.go("forge", Transition.Slide) })
            DListItem("繪製符籙", "描繪符文，越準品質越高", "edit", "chevron_right", onClick = { nav.go("talisman", Transition.Slide) })
            DListItem("萬物圖鑑", "收集 46 / 120", "auto_stories", "chevron_right", onClick = { nav.go("codex", Transition.Slide) })
        }
        DText("社交與多人", size = 14, bold = true)
        Column {
            DListItem("師徒", "師尊 · 玄清真人", "school", "chevron_right", onClick = { nav.go("master", Transition.Slide) })
            DListItem("道侶", "情緣 72 / 100", "favorite", "chevron_right", onClick = { nav.go("partner", Transition.Slide) })
            DListItem("仙盟", "週六盟戰 · 對陣天劍盟", "flag", "chevron_right", onClick = { nav.go("alliance", Transition.Slide) })
            DListItem("組隊副本", "西漠古宗遺址（困難）", "groups", "chevron_right", onClick = { nav.go("party", Transition.Slide) })
            DListItem("論劍台", "金丹段 · 1,580 分", "swords", "chevron_right", onClick = { nav.go("arena", Transition.Slide) })
        }
        DText("其他", size = 14, bold = true)
        Column {
            DListItem("飛劍傳書", "4 封未讀", "mail", "chevron_right", onClick = { nav.go("mail", Transition.Slide) })
            DListItem("成就與稱號", "已達成 23 項", "military_tech", "chevron_right", onClick = { nav.go("achievement", Transition.Slide) })
            DListItem("限時活動", "雙倍修為週進行中", "celebration", "chevron_right", onClick = { nav.go("events", Transition.Slide) })
            DListItem("仙玉商城", "月卡、禮包", "storefront", "chevron_right", onClick = { nav.go("shop", Transition.Slide) })
            DListItem("仙途戰令", "第 3 季 · 等級 12", "workspace_premium", "chevron_right", onClick = { nav.go("battlePass", Transition.Slide) })
            DListItem("設定", "音效、通知、帳號", "settings", "chevron_right", onClick = { nav.go("settings", Transition.Slide) })
        }
    }
}
