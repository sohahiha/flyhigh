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

/** 「道侶」設計稿畫面（假資料）。 */
// 道侶：贈禮、同遊提升情緣，情緣滿後結為道侶並解鎖雙修。
@Composable
fun PartnerMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("道侶", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DImage("蘇沐雪", size = 160.dp, width = 160.dp) }
        DText("蘇沐雪 · 結丹期 九層", size = 20, bold = true)
        DText("情緣 72 / 100", size = 14, bold = false)
        DLinearProgress(0.72f, wavy = true, thickness = 8.dp)
        Column {
            DListItem("贈禮", "贈送靈花可提升情緣", "redeem", "chevron_right", onClick = null)
            DListItem("同遊秘境", "情緣 +5 · 每日 1 次", "landscape", "chevron_right", onClick = null)
            DListItem("雙修", "結為道侶後解鎖 · 修煉速度 +30%", "lock", null, onClick = null)
        }
        // 情緣達 100 後可舉行結緣大典。
        DButton("結為道侶", "favorite", "filled", modifier = Modifier.fillMaxWidth()) {  }
    }
}
