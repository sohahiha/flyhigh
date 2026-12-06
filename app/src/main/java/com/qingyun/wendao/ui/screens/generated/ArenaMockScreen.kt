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

/** 「論劍台」設計稿畫面（假資料）。 */
// PVP：以段位積分匹配對手，每日有挑戰次數。
@Composable
fun ArenaMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("論劍台", "arrow_back", "leaderboard", onNav = { nav.back() }, onAction = { nav.go("ranking", Transition.Slide) }) },
    ) {
        DCard("金丹段 · 1,580 分", "勝率 62% · 連勝 3 · 仙道大會剩 21 天", "workspace_premium", modifier = Modifier.fillMaxWidth(), minHeight = 120.dp, onClick = null)
        DText("今日剩餘挑戰 3 / 5", size = 14, bold = false)
        Column {
            DListItem("莫無塵", "築基六層 · 戰力 14,200", "person", "swords", onClick = null)
            DListItem("柳青青", "築基四層 · 戰力 11,800", "person", "swords", onClick = null)
            DListItem("鐵手", "築基五層 · 戰力 12,900", "person", "swords", onClick = null)
        }
        DButton("快速匹配", "swords", "filled", modifier = Modifier.fillMaxWidth()) {  }
    }
}
