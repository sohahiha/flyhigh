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

/** 「符籙」設計稿畫面（假資料）。 */
// 符籙：手指描繪符文的小遊戲，精準度決定符籙品質。
@Composable
fun TalismanMockScreen(nav: Nav) {
    var sch814 by rememberSaveable { mutableStateOf(true) }
    var sch815 by rememberSaveable { mutableStateOf(false) }
    var sch816 by rememberSaveable { mutableStateOf(false) }
    var sch817 by rememberSaveable { mutableStateOf(false) }
    ScreenScaffold(
        topBar = { DTopAppBar("繪製符籙", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DChip("火雲符", null, checked = sch814) { sch814 = !sch814 }
            DChip("金剛符", null, checked = sch815) { sch815 = !sch815 }
            DChip("遁地符", null, checked = sch816) { sch816 = !sch816 }
            DChip("傳音符", null, checked = sch817) { sch817 = !sch817 }
        }
        // 繪製區：沿淡色筆畫描繪符文，描得越準品質越高；中途抬手即失敗。
        DBox(height = 360.dp)
        DText("精準度", size = 14, bold = false)
        DLinearProgress(0.76f, wavy = false, thickness = 8.dp)
        // 墨料兩級：硃砂（一般，東荒洲）、鮫人淚（高階，滄瀾水澤）。
        DText("硃砂 ×12 · 鮫人淚 ×0 · 符紙 ×30 · 預估：上品", size = 14, bold = false)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(182f)) { DButton("重畫", "refresh", "tonal", modifier = Modifier.fillMaxWidth()) {  } }
            Box(Modifier.weight(182f)) { DButton("封符", "verified", "filled", modifier = Modifier.fillMaxWidth()) {  } }
        }
    }
}
