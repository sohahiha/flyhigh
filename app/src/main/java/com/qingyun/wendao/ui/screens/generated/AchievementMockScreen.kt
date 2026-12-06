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

/** 「成就」設計稿畫面（假資料）。 */
// 成就與稱號：達成里程碑獲得獎勵，稱號可裝備並顯示在名字旁。
@Composable
fun AchievementMockScreen(nav: Nav) {
    var sta922 by rememberSaveable { mutableStateOf(0) }
    var sch931 by rememberSaveable { mutableStateOf(true) }
    var sch932 by rememberSaveable { mutableStateOf(false) }
    var sch933 by rememberSaveable { mutableStateOf(false) }
    ScreenScaffold(
        topBar = { DTopAppBar("成就與稱號", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        DTabs(listOf("修煉", "戰鬥", "收集", "社交"), sta922) { sta922 = it }
        Column {
            DListItem("初入仙途", "踏入煉氣期 · 已達成", "check_circle", null, onClick = null)
            DListItem("築基有成", "踏入築基期 · 已達成", "check_circle", null, onClick = null)
            DListItem("百戰不殆", "擊敗 100 隻妖獸 · 68 / 100", "pending", null, onClick = null)
            DListItem("丹道宗師", "煉出極品丹藥 10 次 · 2 / 10", "pending", null, onClick = null)
        }
        DText("稱號", size = 16, bold = true)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DChip("初入仙途", null, checked = sch931) { sch931 = !sch931 }
            DChip("築基有成", null, checked = sch932) { sch932 = !sch932 }
            DChip("妖狼剋星", null, checked = sch933) { sch933 = !sch933 }
        }
    }
}
