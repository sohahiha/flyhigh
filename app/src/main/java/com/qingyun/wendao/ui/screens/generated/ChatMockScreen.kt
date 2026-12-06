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

/** 「道友傳音」設計稿畫面（假資料）。 */
// 社交：宗門頻道、世界頻道與私訊。
@Composable
fun ChatMockScreen(nav: Nav) {
    var sta293 by rememberSaveable { mutableStateOf(0) }
    var ste299 by rememberSaveable { mutableStateOf("") }
    ScreenScaffold(
        topBar = { DTopAppBar("道友傳音", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        DTabs(listOf("宗門", "世界", "私訊"), sta293) { sta293 = it }
        Column {
            DListItem("蘇沐雪", "明日一同去萬妖古林？", "person", null, onClick = null)
            DListItem("執事長老", "大比報名將於明晚子時截止", "record_voice_over", null, onClick = null)
            DListItem("王麻子", "收一階妖丹，價高者得", "person", null, onClick = null)
        }
        DTextField("傳音內容…", ste299, { ste299 = it }, "send", null)
    }
}
