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

/** 「商城」設計稿畫面（假資料）。 */
// 商城：月卡、戰令與禮包（價格為示意，付款流程另行設計）。
@Composable
fun ShopMockScreen(nav: Nav) {
    var sta945 by rememberSaveable { mutableStateOf(0) }
    var sch947 by rememberSaveable { mutableStateOf(false) }
    ScreenScaffold(
        topBar = { DTopAppBar("仙玉商城", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        DTabs(listOf("推薦", "月卡", "禮包"), sta945) { sta945 = it }
        DChip("仙玉 2,680", "diamond", checked = sch947) { sch947 = !sch947 }
        DCard("月卡", "立得 300 仙玉 · 每日再領 100 · 共 30 天", "calendar_month", modifier = Modifier.fillMaxWidth(), minHeight = 120.dp, onClick = null)
        DCard("仙途戰令", "解鎖第 3 季進階獎勵", "workspace_premium", modifier = Modifier.fillMaxWidth(), minHeight = 120.dp, onClick = { nav.go("battlePass", Transition.Slide) })
        Column {
            DListItem("新手禮包", "築基丹 ×3 · 限購 1", "redeem", "chevron_right", onClick = null)
            DListItem("每週禮包", "悟道丹 ×5 · 每週重置", "redeem", "chevron_right", onClick = null)
        }
    }
}
