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

/** 「戰令」設計稿畫面（假資料）。 */
// 戰令：完成每日與每週任務升級，領取免費與進階兩條獎勵線。
@Composable
fun BattlePassMockScreen(nav: Nav) {
    var sta962 by rememberSaveable { mutableStateOf(0) }
    ScreenScaffold(
        topBar = { DTopAppBar("仙途戰令 · 第 3 季", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        DText("等級 12 / 50 · 本屆仙道大會賽季剩 21 天", size = 14, bold = false)
        DLinearProgress(0.24f, wavy = false, thickness = 8.dp)
        DTabs(listOf("免費", "進階"), sta962) { sta962 = it }
        Column {
            DListItem("Lv.12 · 下品靈石 ×500", "已領取", "check_circle", null, onClick = null)
            DListItem("Lv.13 · 悟道丹 ×1", "再 120 經驗", "redeem", "chevron_right", onClick = null)
            DListItem("Lv.14 · 回靈丹 ×5", "再 420 經驗", "redeem", null, onClick = null)
            DListItem("Lv.15 · 青雲道袍（外觀）", "進階戰令獎勵", "lock", null, onClick = null)
        }
        DButton("解鎖進階戰令", "workspace_premium", "filled", modifier = Modifier.fillMaxWidth()) { nav.go("shop", Transition.Slide) }
    }
}
