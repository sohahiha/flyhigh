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

/** 「三界圖」設計稿畫面（假資料）。 */
// 蒼穹由上到下：天界（仙氣、仙晶）、凡界（靈氣、靈石）、冥界（陰氣、陰魂石與功德），三界之外為空間夾縫與天外魔域，終局為鴻
// 蒙混沌海（大羅金仙解鎖）。建木貫穿三界。
@Composable
fun ThreeRealmsMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("三界圖", "arrow_back", "info", onNav = { nav.back() }, onAction = null) },
    ) {
        // 尚未完成：地圖與畫面不在第一版。
        DCard("天界", "九重仙域 · 渡劫飛升後", "lock", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DCard("凡界・太初靈界", "九州四海 · 目前所在", "landscape", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = { nav.go("worldMap", Transition.Slide) })
        // 尚未完成：地圖與畫面不在第一版。
        DCard("冥界", "幽冥十殿 · 元嬰後元神出竅", "lock", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        // 尚未完成：地圖與畫面不在第一版。
        DCard("空間夾縫", "萬界墟、時間裂隙 · 煉虛後", "lock", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DText("目前：凡界 · 東荒洲 · 築基三層", size = 14, bold = false)
        DButton("進入九州地圖", "map", "filled", modifier = Modifier.fillMaxWidth()) { nav.go("worldMap", Transition.Slide) }
    }
}
