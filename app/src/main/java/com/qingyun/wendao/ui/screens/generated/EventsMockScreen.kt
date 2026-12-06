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

/** 「限時活動」設計稿畫面（假資料）。 */
// 活動中心：限時加成、祈福抽獎與登入獎勵。
@Composable
fun EventsMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("限時活動", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        DCard("雙倍修為週", "所有修煉收益 ×2 · 剩餘 2 天", "self_improvement", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DCard("仙緣祈福", "消耗仙緣符抽取稀有法寶 · 50 次保底", "casino", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        // 另有獸潮與魔災、天降異寶等隨機事件。
        Column {
            DListItem("七日登入", "第 5 天 · 明日可領九尾草", "calendar_month", "chevron_right", onClick = null)
            DListItem("世界事件", "靈氣潮汐 · 東荒洲（剩 3 天）", "public", "chevron_right", onClick = { nav.go("worldCalendar", Transition.Slide) })
            DListItem("太古戰場", "每 15 天開啟 · 9 天後", "swords", null, onClick = null)
            DListItem("獸潮與魔災 · 天降異寶", "隨機世界事件 · 發生時全服通知", "warning", "chevron_right", onClick = { nav.go("worldCalendar", Transition.Slide) })
        }
    }
}
