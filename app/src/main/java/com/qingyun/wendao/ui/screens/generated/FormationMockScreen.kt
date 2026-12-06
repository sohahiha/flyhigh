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

/** 「洞府陣法」設計稿畫面（假資料）。 */
// 陣法：在洞府陣眼佈置陣盤，提供修煉、防禦等常駐加成。
@Composable
fun FormationMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("洞府陣法", "arrow_back", "help", onNav = { nav.back() }, onAction = null) },
    ) {
        DCard("聚靈陣", "Lv.3 · 修煉速度 +20%", "blur_on", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DCard("護山陣", "Lv.1 · 洞府防禦 +500", "shield", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DCard("迷蹤陣", "未佈置 · 需陣盤 ×1", "visibility", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DCard("空陣眼", "點擊佈置陣盤", "add", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DText("維持：每時辰 50 靈石 · 高階陣盤核心：極光石（北冥）", size = 14, bold = false)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(182f)) { DButton("更換陣盤", "swap_horiz", "tonal", modifier = Modifier.fillMaxWidth()) {  } }
            Box(Modifier.weight(182f)) { DButton("升級陣法", "trending_up", "filled", modifier = Modifier.fillMaxWidth()) {  } }
        }
    }
}
