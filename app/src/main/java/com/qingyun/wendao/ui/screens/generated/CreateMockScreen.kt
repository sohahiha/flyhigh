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

/** 「創角」設計稿畫面（假資料）。 */
// 開局：觸碰測靈石決定靈根，取道號並選擇出身，出身影響初始資源。
@Composable
fun CreateMockScreen(nav: Nav) {
    var sch691 by rememberSaveable { mutableStateOf(true) }
    var sch692 by rememberSaveable { mutableStateOf(true) }
    var sch693 by rememberSaveable { mutableStateOf(false) }
    var sch694 by rememberSaveable { mutableStateOf(false) }
    var sch695 by rememberSaveable { mutableStateOf(false) }
    var ste699 by rememberSaveable { mutableStateOf("") }
    var sse701 by rememberSaveable { mutableStateOf(0) }
    ScreenScaffold(
        topBar = { DTopAppBar("踏上仙途", null, null, onNav = null, onAction = null) },
    ) {
        // 觸碰後測靈石依靈根發出對應五色光芒。
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DImage("測靈石", size = 160.dp, width = 160.dp) }
        DText("測得靈根：木水雙靈根", size = 20, bold = true)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DChip("木", "eco", checked = sch691) { sch691 = !sch691 }
            DChip("水", "water_drop", checked = sch692) { sch692 = !sch692 }
            DChip("金", null, checked = sch693) { sch693 = !sch693 }
            DChip("火", null, checked = sch694) { sch694 = !sch694 }
            DChip("土", null, checked = sch695) { sch695 = !sch695 }
        }
        DText("資質：上等 · 修煉速度 +15%", size = 14, bold = false)
        DTextField("道號", ste699, { ste699 = it }, "person", "2～6 個字")
        // 散修：奇遇機率 +10%、靈石少｜修仙世家：初始靈石多、家族援助｜凡人書生：悟性 +1 階。三種出身開場劇情不同，最後都
        // 在東荒洲拜入青雲劍派。
        DSelect("出身", listOf("散修", "修仙世家", "凡人書生"), sse701, "home", "散修：靈石較少，奇遇 +10% · 開場劇情各異") { sse701 = it }
        DText("開局於東荒洲 · 最終皆拜入青雲劍派", size = 14, bold = false)
        // 每位新角色有 3 次測靈機會。
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(182f)) { DButton("再測一次（2）", "casino", "tonal", modifier = Modifier.fillMaxWidth()) {  } }
            Box(Modifier.weight(182f)) { DButton("踏上仙途", "arrow_forward", "filled", modifier = Modifier.fillMaxWidth()) { nav.go("tutorial", Transition.Fade) } }
        }
    }
}
