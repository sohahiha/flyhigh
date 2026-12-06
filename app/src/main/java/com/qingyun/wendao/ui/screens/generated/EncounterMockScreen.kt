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

/** 「奇遇」設計稿畫面（假資料）。 */
// 文字冒險事件：依選擇與屬性判定獲得獎勵或觸發後續劇情。
@Composable
fun EncounterMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("奇遇", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DImage("山洞與白髮老者", size = 240.dp, width = 240.dp) }
        DText("山洞中的白髮老者", size = 20, bold = true)
        DText("老者打量你片刻：「小友骨骼清奇，可願替老夫取回洞外的赤焰果？」", size = 16, bold = false)
        Column {
            DListItem("答應相助", "道心 +3 · 可能獲得功法殘卷", "handshake", "chevron_right", onClick = null)
            DListItem("婉言拒絕", "平安離開，無事發生", "close", "chevron_right", onClick = null)
            DListItem("暗中觀察", "需神識 300 · 或能看破其真身", "visibility", "chevron_right", onClick = null)
        }
    }
}
