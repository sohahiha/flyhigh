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

/** 「儲物袋」設計稿畫面（假資料）。 */
// 背包：丹藥、法寶、材料與符籙的格狀陳列，可搜尋與篩選。
@Composable
fun BagMockScreen(nav: Nav) {
    var sse110 by rememberSaveable { mutableStateOf("") }
    var sch112 by rememberSaveable { mutableStateOf(true) }
    var sch113 by rememberSaveable { mutableStateOf(false) }
    var sch114 by rememberSaveable { mutableStateOf(false) }
    var sch115 by rememberSaveable { mutableStateOf(false) }
    var sch116 by rememberSaveable { mutableStateOf(false) }
    ScreenScaffold(
        topBar = { DTopAppBar("儲物袋", null, "sort", onNav = null, onAction = null) },
        bottomBar = { DBottomNav(MainTabs, 2) { when (it) { 0 -> nav.tab("home"); 1 -> nav.tab("skills"); 3 -> nav.tab("realm"); 4 -> nav.tab("sect") } } },
    ) {
        DSearchBar("搜尋寶物", sse110) { sse110 = it }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DChip("全部", null, checked = sch112) { sch112 = !sch112 }
            DChip("丹藥", null, checked = sch113) { sch113 = !sch113 }
            DChip("法寶", null, checked = sch114) { sch114 = !sch114 }
            DChip("材料", null, checked = sch115) { sch115 = !sch115 }
            DChip("符籙", null, checked = sch116) { sch116 = !sch116 }
        }
        DCard("築基丹", "×3 · 突破成功率 +20%", "medication", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DCard("青鋒劍", "法寶 · 上品 · 已裝備", "swords", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DCard("回靈丹", "×12 · 回復靈力 30%", "healing", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DCard("金剛符", "×5 · 抵擋一次重擊", "shield", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DText("容量 46 / 100", size = 14, bold = false)
    }
}
