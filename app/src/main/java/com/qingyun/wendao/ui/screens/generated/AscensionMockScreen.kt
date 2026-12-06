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

/** 「飛升」設計稿畫面（假資料）。 */
// 渡劫成功後的過場：經九重天劫台或建木樹冠進入天界三十三重天闕。靈力轉仙元、壽元上限解除；凡界人際關係保留。天界畫面尚未製
// 作。入口：突破成功（渡劫境界）。
@Composable
fun AscensionMockScreen(nav: Nav) {
    ScreenScaffold(
        centered = true,
    ) {
        // 天門開啟、仙光接引的過場動畫。
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DImage("天門", size = 200.dp, width = 200.dp) }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DText("渡劫圓滿 · 飛升天界", size = 28, bold = true) }
        Column {
            DListItem("境界", "渡劫九層 → 真仙・初期", "trending_up", null, onClick = null)
            DListItem("靈力 → 仙元", "全部轉化 · 法術威力提升", "bolt", null, onClick = null)
            DListItem("壽元", "上限解除 · 改為每大境界一次天人五衰", "all_inclusive", null, onClick = null)
            DListItem("貨幣", "仙晶、先天紫氣、法則碎片", "diamond", null, onClick = null)
            DListItem("凡界因緣", "師門、徒弟、道侶保留 · 可以仙晶下賜仙寶", "diversity_3", null, onClick = null)
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DButton("踏入天門", "flight_takeoff", "filled", modifier = Modifier.fillMaxWidth()) { nav.go("home", Transition.Fade) } }
    }
}
