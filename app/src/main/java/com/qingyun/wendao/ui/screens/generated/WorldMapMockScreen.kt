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

/** 「九州地圖」設計稿畫面（假資料）。 */
// 凡界・太初靈界的地圖。靈氣由四方流向中央，越往內靈氣越濃、境界要求越高。區域標籤顯示靈氣星級、推薦境界與進入條件；同州內
// 可修復區域傳送陣瞬移，跨州需上古傳送陣，跨海與天塹需靈舟（後期）。遊歷途中隨機觸發奇遇。
@Composable
fun WorldMapMockScreen(nav: Nav) {
    var sta2001 by rememberSaveable { mutableStateOf(0) }
    var sch4001 by rememberSaveable { mutableStateOf(true) }
    var sch4002 by rememberSaveable { mutableStateOf(false) }
    var sch4003 by rememberSaveable { mutableStateOf(false) }
    var sch4004 by rememberSaveable { mutableStateOf(false) }
    var sch4005 by rememberSaveable { mutableStateOf(false) }
    var sch4006 by rememberSaveable { mutableStateOf(false) }
    ScreenScaffold(
        topBar = { DTopAppBar("九州 · 東荒洲", "arrow_back", "explore", onNav = { nav.back() }, onAction = null) },
    ) {
        // 外域：東荒洲、南疆十萬大山、西漠佛土、北冥冰原、離火赤州、九幽裂谷｜內域：滄瀾水澤、崑崙仙山｜中州：中天聖洲（天塹靈淵環
        // 繞）｜四海：無盡星海、歸墟死海、焚天熔海、天塹靈淵。未達境界的區域上鎖。
        DTabs(listOf("外域", "內域", "中州", "四海"), sta2001) { sta2001 = it }
        // 水墨風地圖，可拖曳縮放，標示宗門、城鎮、秘境與目前位置。
        DMap(height = 260.dp)
        // ★☆☆☆☆ · 煉氣～築基
        // ★★☆☆☆ · 築基 · 需避瘴丹
        // ★★☆☆☆ · 築基後期～結丹
        // ★★★☆☆ · 結丹 · 需暖陽丹
        // ★★★☆☆ · 結丹
        // ★★★★☆ · 元嬰 · 鬼門關裂隙通冥界
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DChip("東荒", null, checked = sch4001) { sch4001 = !sch4001 }
            DChip("南疆", null, checked = sch4002) { sch4002 = !sch4002 }
            DChip("西漠", null, checked = sch4003) { sch4003 = !sch4003 }
            DChip("北冥", "lock", checked = sch4004) { sch4004 = !sch4004 }
            DChip("離火", "lock", checked = sch4005) { sch4005 = !sch4005 }
            DChip("九幽", "lock", checked = sch4006) { sch4006 = !sch4006 }
        }
        Column {
            DListItem("青雲山", "青雲劍派山門 · 傳送陣已修復", "account_balance", null, onClick = null)
            DListItem("落霞城", "萬寶商會分號 · 傳送陣待修復（靈石 500）", "storefront", "chevron_right", onClick = { nav.go("market", Transition.Slide) })
            DListItem("百草谷", "丹道小宗 · 產凝氣草、百年黃精", "pets", "chevron_right", onClick = { nav.go("realm", Transition.Slide) })
        }
        // 消耗體力遊歷，途中有機率觸發奇遇事件。
        DButton("開始遊歷", "hiking", "filled", modifier = Modifier.fillMaxWidth()) { nav.go("encounter", Transition.Fade) }
    }
}
