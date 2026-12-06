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

/** 「鬥法」設計稿畫面（假資料）。 */
// 回合制戰鬥：上方為妖獸與血量，下方為自身氣血、靈力與技能列。
@Composable
fun BattleMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("青霧山谷 · 第 3 層", "arrow_back", "pause", onNav = { nav.back() }, onAction = null) },
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DImage("赤焰妖狼", size = 200.dp, width = 200.dp) }
        DText("赤焰妖狼 · 煉氣九層", size = 20, bold = true)
        // 妖獸血量。
        DLinearProgress(0.45f, wavy = false, thickness = 8.dp)
        DText("氣血 1,640 / 2,050", size = 14, bold = false)
        DLinearProgress(0.8f, wavy = false, thickness = 8.dp)
        DText("靈力 880 / 1,600", size = 14, bold = false)
        DLinearProgress(0.55f, wavy = false, thickness = 8.dp)
        // 技能列：劍氣、火符、護體、療傷、命令靈寵。
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DToolbar(listOf("bolt", "local_fire_department", "shield", "healing", "pets")) }
        // 普通攻擊，消耗 50 靈力；擊敗妖獸後進入戰鬥結算。
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(182f)) { DButton("御劍斬", "swords", "filled", modifier = Modifier.fillMaxWidth()) { nav.go("battleResult", Transition.Fade) } }
            Box(Modifier.weight(182f)) { DButton("遁走", "directions_run", "outlined", modifier = Modifier.fillMaxWidth()) { nav.back() } }
        }
        DSnackbar("造成 1,280 點傷害，觸發暴擊！", "詳情")
    }
}
