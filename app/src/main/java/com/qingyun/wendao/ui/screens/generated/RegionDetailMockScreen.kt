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

/** 「區域詳情」設計稿畫面（假資料）。 */
// 單一州的介紹（以東荒洲為例）：極東之地，青翠山脈與萬年古林，四季分明。中小宗門與家族林立，沒有元嬰以上大能坐鎮；是開局、
// 主線第一卷、宗門任務、坊市與靈田的起點。
@Composable
fun RegionDetailMockScreen(nav: Nav) {
    var sch4007 by rememberSaveable { mutableStateOf(false) }
    var sch4008 by rememberSaveable { mutableStateOf(false) }
    var sch4009 by rememberSaveable { mutableStateOf(false) }
    var sch4010 by rememberSaveable { mutableStateOf(false) }
    var sch4011 by rememberSaveable { mutableStateOf(false) }
    ScreenScaffold(
        topBar = { DTopAppBar("東荒洲", "arrow_back", "star_border", onNav = { nav.back() }, onAction = null) },
    ) {
        DCard("外域 · 靈氣 ★☆☆☆☆", "青木靈域 · 推薦煉氣～築基 · 無進入條件", "landscape", modifier = Modifier.fillMaxWidth(), minHeight = 120.dp, onClick = null)
        DText("特產", size = 16, bold = true)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DChip("凝氣草", "eco", checked = sch4007) { sch4007 = !sch4007 }
            DChip("百年靈芝", null, checked = sch4008) { sch4008 = !sch4008 }
            DChip("朱果", null, checked = sch4009) { sch4009 = !sch4009 }
            DChip("玄鐵", null, checked = sch4010) { sch4010 = !sch4010 }
            DChip("硃砂", null, checked = sch4011) { sch4011 = !sch4011 }
        }
        DText("勢力：青雲劍派 · 百草谷 · 修真家族", size = 14, bold = false)
        DText("地點與傳送陣", size = 16, bold = true)
        Column {
            DListItem("青雲山", "青雲劍派山門 · 傳送陣已修復", "temple_buddhist", "near_me", onClick = null)
            DListItem("落霞城", "萬寶商會分號 · 傳送陣待修復", "storefront", "build", onClick = null)
            DListItem("青霧山谷", "秘境 · 推薦煉氣後期", "landscape", "chevron_right", onClick = { nav.go("realm", Transition.Slide) })
        }
        // 同州內瞬移至已修復的傳送陣；修復需投入靈石。
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(182f)) { DButton("傳送", "near_me", "tonal", modifier = Modifier.fillMaxWidth()) {  } }
            Box(Modifier.weight(182f)) { DButton("開始遊歷", "hiking", "filled", modifier = Modifier.fillMaxWidth()) { nav.go("encounter", Transition.Slide) } }
        }
    }
}
