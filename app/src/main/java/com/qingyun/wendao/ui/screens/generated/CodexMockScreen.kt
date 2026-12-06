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

/** 「圖鑑」設計稿畫面（假資料）。 */
// 圖鑑：收錄遇過的妖獸、靈草、法寶與人物，達成收集數可領獎。
@Composable
fun CodexMockScreen(nav: Nav) {
    var sta832 by rememberSaveable { mutableStateOf(0) }
    ScreenScaffold(
        topBar = { DTopAppBar("萬物圖鑑", "arrow_back", "filter_list", onNav = { nav.back() }, onAction = null) },
    ) {
        DTabs(listOf("妖獸", "靈草", "法寶", "人物"), sta832) { sta832 = it }
        DText("收集進度 46 / 120 · 3 個獎勵待領取", size = 14, bold = false)
        DLinearProgress(0.38f, wavy = false, thickness = 8.dp)
        DCard("赤焰妖狼", "東荒洲 · 煉氣九層 · 擊敗 12 次", "pets", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DCard("九尾靈狐", "南疆 · 已收服為靈寵", "pets", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DCard("玄冰巨蟒", "北冥 · 築基後期 · 已遭遇", "water_drop", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DCard("？？？", "傳聞出沒於萬妖古林（南疆）", "help", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
    }
}
