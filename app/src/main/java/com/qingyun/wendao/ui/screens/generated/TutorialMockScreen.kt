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

/** 「新手引導」設計稿畫面（假資料）。 */
// 新手引導：引路仙子逐步帶玩家熟悉修煉、突破與秘境。
@Composable
fun TutorialMockScreen(nav: Nav) {
    DialogScreen {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DImage("引路仙子 · 小靈", size = 160.dp, width = 160.dp) }
            DCard("小靈", "道友莫慌！先點洞府裡的「閉關修煉」，吐納靈氣、累積修為吧～", "auto_stories", modifier = Modifier.fillMaxWidth(), minHeight = 140.dp, onClick = null)
            DText("引導 2 / 6", size = 14, bold = false)
            DLinearProgress(0.33f, wavy = false, thickness = 8.dp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(182f)) { DButton("跳過引導", null, "text", modifier = Modifier.fillMaxWidth()) { nav.go("story", Transition.Fade) } }
                Box(Modifier.weight(182f)) { DButton("下一步", "arrow_forward", "filled", modifier = Modifier.fillMaxWidth()) { nav.go("home", Transition.Fade) } }
            }
    }
}
