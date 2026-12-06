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

/** 「洞府」設計稿畫面（假資料）。 */
// 主畫面：洞府位於東荒洲青雲劍派山門內（後期可遷入虛空亂流海的私人洞天）。顯示境界、修為與壽元，是修煉、突破與各項洞府事務
// 的入口。
@Composable
fun HomeMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("青雲洞府", "menu", "notifications", onNav = { nav.go("hub", Transition.Slide) }, onAction = { nav.go("chat", Transition.Slide) }) },
        bottomBar = { DBottomNav(MainTabs, 0) { when (it) { 1 -> nav.tab("skills"); 2 -> nav.tab("bag"); 3 -> nav.tab("realm"); 4 -> nav.tab("sect") } } },
    ) {
        // 角色概要卡，點擊查看完整屬性。
        DCard("李長生 · 築基三層・初期", "木水雙靈根 ｜ 壽元 186 / 250 ｜ 青雲劍派 · 東荒洲", "self_improvement", modifier = Modifier.fillMaxWidth(), minHeight = 120.dp, onClick = { nav.go("character", Transition.Slide) })
        DText("修為進度", size = 16, bold = true)
        // 修為進度條，填滿後即可嘗試突破。
        DLinearProgress(0.68f, wavy = true, thickness = 8.dp)
        DText("6,820 / 10,000 · 每息 +12", size = 14, bold = false)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(182f)) { DButton("閉關修煉", "self_improvement", "filled", modifier = Modifier.fillMaxWidth()) { nav.go("cultivate", Transition.Expand) } }
            Box(Modifier.weight(182f)) { DButton("嘗試突破", "bolt", "tonal", modifier = Modifier.fillMaxWidth()) { nav.go("breakthrough", Transition.SlideUp) } }
        }
        Column {
            DListItem("每日功課", "已完成 3 / 5 · 連續簽到第 6 天", "task_alt", "chevron_right", onClick = { nav.go("daily", Transition.Slide) })
            DListItem("煉丹房", "築基丹 煉製中 · 剩餘 12:30", "science", "chevron_right", onClick = { nav.go("alchemy", Transition.Slide) })
            DListItem("藥園靈田", "百年靈芝 已成熟，可採收", "local_florist", "chevron_right", onClick = { nav.go("field", Transition.Slide) })
            DListItem("坊市", "今日特價：洗髓丹", "storefront", "chevron_right", onClick = { nav.go("market", Transition.Slide) })
            DListItem("靈寵", "小白 親密度 64 · 可餵食", "pets", "chevron_right", onClick = { nav.go("pet", Transition.Slide) })
        }
    }
}
