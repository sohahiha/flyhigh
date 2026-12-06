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

/** 「徒弟遠征」設計稿畫面（假資料）。 */
// 選徒弟 → 選州 → 選時長，按時間回報收益；上方顯示進行中的遠征倒數。
@Composable
fun ExpeditionMockScreen(nav: Nav) {
    var sse2065 by rememberSaveable { mutableStateOf(0) }
    var sse2067 by rememberSaveable { mutableStateOf(0) }
    var sse2069 by rememberSaveable { mutableStateOf(1) }
    ScreenScaffold(
        topBar = { DTopAppBar("徒弟遠征", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        DText("進行中 1 / 2", size = 16, bold = true)
        DListItem("林小凡 · 南疆", "採集靈草 · 剩 3:20:00", "hiking", "timer", onClick = null)
        DText("派遣新遠征", size = 16, bold = true)
        DSelect("徒弟", listOf("趙清風", "林小凡（遠征中）"), sse2065, "person", null) { sse2065 = it }
        DSelect("目的地", listOf("東荒洲", "南疆（需避瘴丹）"), sse2067, "map", "僅可選已解鎖的州") { sse2067 = it }
        DSelect("時長", listOf("2 小時", "4 小時", "8 小時"), sse2069, "schedule", null) { sse2069 = it }
        DText("預計收益：凝氣草 ×3～5 · 玄鐵 ×3 · 徒弟歷練 +40", size = 14, bold = false)
        DButton("派遣出發", "send", "filled", modifier = Modifier.fillMaxWidth()) {  }
    }
}
