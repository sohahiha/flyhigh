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

/** 「道友資料」設計稿畫面（假資料）。 */
// 角色屬性：靈根、各項數值與裝備中的法寶。
@Composable
fun CharacterMockScreen(nav: Nav) {
    var sch66 by rememberSaveable { mutableStateOf(true) }
    var sch67 by rememberSaveable { mutableStateOf(true) }
    var sch68 by rememberSaveable { mutableStateOf(false) }
    var sch69 by rememberSaveable { mutableStateOf(false) }
    var sch70 by rememberSaveable { mutableStateOf(false) }
    ScreenScaffold(
        topBar = { DTopAppBar("道友資料", "arrow_back", "edit", onNav = { nav.back() }, onAction = null) },
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DImage("角色立繪", size = 120.dp, width = 120.dp) }
        DText("李長生", size = 24, bold = true)
        DText("築基三層・初期 · 青雲劍派外門弟子", size = 14, bold = false)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DChip("木", "eco", checked = sch66) { sch66 = !sch66 }
            DChip("水", "water_drop", checked = sch67) { sch67 = !sch67 }
            DChip("金", null, checked = sch68) { sch68 = !sch68 }
            DChip("火", null, checked = sch69) { sch69 = !sch69 }
            DChip("土", null, checked = sch70) { sch70 = !sch70 }
        }
        // 副修體修境界：煉皮、煉肉、煉骨……；之後的正邪聲望也放在此頁。
        Column {
            DListItem("氣血", "2,050（基礎 1,800 · 法寶 +250）", "favorite", null, onClick = null)
            DListItem("靈力", "1,600", "bolt", null, onClick = null)
            DListItem("神識", "320 · 可看破同階幻術", "visibility", null, onClick = null)
            DListItem("道心", "85 / 100 · 穩固", "psychology", null, onClick = null)
            DListItem("悟性", "甲上 · 參悟速度 +8%", "auto_stories", null, onClick = null)
            DListItem("氣運", "中吉 · 奇遇機率 +5%", "casino", null, onClick = null)
            DListItem("體修", "煉皮 三層 · 氣血 +5%", "fitness_center", null, onClick = null)
        }
    }
}
