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

/** 「閉關修煉」設計稿畫面（假資料）。 */
// 沉浸式打坐畫面：環形進度顯示本境界修為，可開啟加成與自動吐納。
@Composable
fun CultivateMockScreen(nav: Nav) {
    var sch30 by rememberSaveable { mutableStateOf(true) }
    var sch31 by rememberSaveable { mutableStateOf(true) }
    var sch32 by rememberSaveable { mutableStateOf(true) }
    var sli34 by rememberSaveable { mutableStateOf(true) }
    var sli35 by rememberSaveable { mutableStateOf(false) }
    ScreenScaffold(
        topBar = { DTopAppBar("閉關修煉", "arrow_back", "hourglass_top", onNav = { nav.back() }, onAction = null) },
        centered = true,
    ) {
        // 中央的修為環，隨打坐時間緩慢填滿，周圍有靈氣粒子匯聚的動畫。
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DCircularProgress(0.68f, size = 200.dp, thickness = 16.dp, wavy = true) }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DText("築基三層・初期", size = 28, bold = true) }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DText("修為 6,820 / 10,000 · 每息 +12", size = 16, bold = false) }
        // 靈氣潮汐每世界曆 10 年（現實 5 天）輪到一州，該州靈氣暫升 2 星：修煉加速、靈草生長加倍。
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DChip("聚靈陣 +20%", "blur_on", checked = sch30) { sch30 = !sch30 }
            DChip("悟道丹 +15%", "medication", checked = sch31) { sch31 = !sch31 }
            DChip("靈氣潮汐 · 東荒洲 +10%", "waves", checked = sch32) { sch32 = !sch32 }
        }
        // 小須彌幻境：消耗須彌芥子石，外界一日洞中十日，不額外消耗壽元。歸墟時間裂隙：外界一日裂隙一年，壽元同步加速消耗，每 50
        //  年（現實 25 天）歸墟之眼平息時可進。
        Column {
            DListItem("自動吐納", "離線時持續累積修為（上限 8 小時）", "spa", switch = true, checked = sli34, onCheckedChange = { sli34 = it })
            DListItem("心魔預警", "心魔值過高時自動暫停修煉", "psychology", switch = true, checked = sli35, onCheckedChange = { sli35 = it })
            DListItem("閉關地點", "洞府 ×1 · 小須彌幻境 ×10 · 歸墟時間裂隙 ×365", "location_on", "chevron_right", onClick = null)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(182f)) { DButton("出關", "logout", "tonal", modifier = Modifier.fillMaxWidth()) { nav.back() } }
            Box(Modifier.weight(182f)) { DButton("衝擊瓶頸", "bolt", "filled", modifier = Modifier.fillMaxWidth()) { nav.go("breakthrough", Transition.SlideUp) } }
        }
    }
}
