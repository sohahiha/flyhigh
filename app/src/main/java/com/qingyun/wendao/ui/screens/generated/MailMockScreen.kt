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

/** 「飛劍傳書」設計稿畫面（假資料）。 */
// 郵件：系統補償、宗門月俸與活動獎勵的附件領取。
@Composable
fun MailMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("飛劍傳書", "arrow_back", "done_all", onNav = { nav.back() }, onAction = null) },
    ) {
        Column {
            DListItem("系統補償", "築基丹 ×2 · 3 天後過期", "redeem", "chevron_right", onClick = null)
            DListItem("宗門月俸", "下品靈石 ×200", "account_balance", "chevron_right", onClick = null)
            DListItem("活動獎勵", "雙倍修為週 · 悟道丹 ×1", "celebration", "chevron_right", onClick = null)
            DListItem("蘇沐雪", "明日一同去萬妖古林？", "person", "chevron_right", onClick = null)
        }
        DButton("一鍵領取附件", "redeem", "filled", modifier = Modifier.fillMaxWidth()) {  }
    }
}
