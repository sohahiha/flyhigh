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

/** 「戰鬥結算」設計稿畫面（假資料）。 */
// 勝利結算：評價、修為與掉落，可繼續下一層或返回。
@Composable
fun BattleResultMockScreen(nav: Nav) {
    ScreenScaffold(
        centered = true,
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DText("戰鬥勝利", size = 36, bold = true) }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DText("用時 2 分 14 秒 · 評價 甲", size = 16, bold = false) }
        Column {
            DListItem("修為", "+860", "self_improvement", null, onClick = null)
            DListItem("下品靈石", "+240", "diamond", null, onClick = null)
            DListItem("一階妖丹", "×1 · 稀有掉落", "diamond", null, onClick = null)
            DListItem("靈草", "×3", "eco", null, onClick = null)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(182f)) { DButton("返回秘境", "landscape", "tonal", modifier = Modifier.fillMaxWidth()) { nav.go("realm", Transition.Fade) } }
            Box(Modifier.weight(182f)) { DButton("下一層", "arrow_forward", "filled", modifier = Modifier.fillMaxWidth()) { nav.go("battle", Transition.Fade) } }
        }
    }
}
