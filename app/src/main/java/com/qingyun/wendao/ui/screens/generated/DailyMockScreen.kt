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

/** 「每日功課」設計稿畫面（假資料）。 */
// 簽到與每日任務：完成活躍度目標可領取寶箱。
@Composable
fun DailyMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("每日功課", "arrow_back", "calendar_month", onNav = { nav.back() }, onAction = null) },
    ) {
        DCard("連續簽到 第 6 天", "明日簽到可得 築基丹 ×1", "celebration", modifier = Modifier.fillMaxWidth(), minHeight = 120.dp, onClick = null)
        DButton("今日簽到", "redeem", "filled", modifier = Modifier.fillMaxWidth()) {  }
        DText("活躍度 60 / 100", size = 16, bold = true)
        DLinearProgress(0.6f, wavy = true, thickness = 8.dp)
        Column {
            DListItem("打坐 1 小時", "活躍 +20", "self_improvement", "check_circle", onClick = null)
            DListItem("完成一次秘境", "活躍 +20", "landscape", "check_circle", onClick = null)
            DListItem("煉丹 1 次", "活躍 +20", "science", "check_circle", onClick = null)
            DListItem("餵養靈寵", "活躍 +20", "pets", "radio_button_unchecked", onClick = null)
            DListItem("宗門傳音互動", "活躍 +20", "forum", "radio_button_unchecked", onClick = null)
        }
    }
}
