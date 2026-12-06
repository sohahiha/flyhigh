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

/** 「宗門」設計稿畫面（假資料）。 */
// 宗門主頁：身分與貢獻，並通往任務、藏經閣、煉丹房、大比與傳音。
@Composable
fun SectMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("青雲劍派", null, "more_vert", onNav = null, onAction = null) },
        bottomBar = { DBottomNav(MainTabs, 4) { when (it) { 0 -> nav.tab("home"); 1 -> nav.tab("skills"); 2 -> nav.tab("bag"); 3 -> nav.tab("realm") } } },
    ) {
        DCard("外門弟子 · 貢獻 1,250", "本週排名 第 37 名 · 月俸 200 靈石", "account_balance", modifier = Modifier.fillMaxWidth(), minHeight = 120.dp, onClick = null)
        Column {
            DListItem("宗門任務", "可接取 4 個", "assignment", "chevron_right", onClick = { nav.go("quests", Transition.Slide) })
            DListItem("藏經閣", "以貢獻兌換功法", "local_library", "chevron_right", onClick = { nav.go("skills", Transition.Slide) })
            DListItem("煉丹房", "租用丹爐 · 每時辰 20 貢獻", "science", "chevron_right", onClick = { nav.go("alchemy", Transition.Slide) })
            DListItem("宗門大比", "三日後開始 · 報名中", "military_tech", "chevron_right", onClick = { nav.go("ranking", Transition.Slide) })
            DListItem("道友傳音", "3 則未讀", "forum", "chevron_right", onClick = { nav.go("chat", Transition.Slide) })
        }
    }
}
