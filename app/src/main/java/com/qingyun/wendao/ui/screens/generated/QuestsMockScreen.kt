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

/** 「宗門任務」設計稿畫面（假資料）。 */
// 任務玩法：接取日常、週常任務換取貢獻，貢獻用於兌換與晉升。
@Composable
fun QuestsMockScreen(nav: Nav) {
    var sta267 by rememberSaveable { mutableStateOf(0) }
    ScreenScaffold(
        topBar = { DTopAppBar("宗門任務", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        DTabs(listOf("日常", "週常", "宗門令"), sta267) { sta267 = it }
        DText("本週貢獻 420 / 1,000 · 達標晉升內門", size = 14, bold = false)
        DLinearProgress(0.42f, wavy = false, thickness = 8.dp)
        Column {
            DListItem("採集靈草", "貢獻 +30 · 進行中 2 / 5", "eco", "chevron_right", onClick = null)
            DListItem("斬殺赤焰妖狼", "貢獻 +80 · 推薦築基初期", "swords", "chevron_right", onClick = null)
            DListItem("護送商隊", "貢獻 +150 · 需組隊 3 人", "local_shipping", "chevron_right", onClick = null)
            DListItem("煉製回靈丹", "貢獻 +60 · 已完成", "science", "check_circle", onClick = null)
        }
        DButton("一鍵領取獎勵", "redeem", "filled", modifier = Modifier.fillMaxWidth()) {  }
    }
}
