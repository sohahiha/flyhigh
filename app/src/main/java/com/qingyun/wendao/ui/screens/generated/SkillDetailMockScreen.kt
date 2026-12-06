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

/** 「功法詳情」設計稿畫面（假資料）。 */
// 單一功法的效果與各重境界，可設為主修或修習下一重。
@Composable
fun SkillDetailMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("青木長生訣", "arrow_back", "share", onNav = { nav.back() }, onAction = null) },
    ) {
        DCard("地階下品 · 木屬性心法", "修煉速度 +25% · 木系法術威力 +15%", "spa", modifier = Modifier.fillMaxWidth(), minHeight = 120.dp, onClick = null)
        DText("修習進度 第三重（3 / 9）", size = 16, bold = true)
        DLinearProgress(0.33f, wavy = false, thickness = 8.dp)
        Column {
            DListItem("第一重 · 引氣入體", "已圓滿 · 靈力上限 +100", "check_circle", null, onClick = null)
            DListItem("第二重 · 木靈護體", "已圓滿 · 解鎖法術「青藤縛」", "check_circle", null, onClick = null)
            DListItem("第三重 · 長生之息", "修習中 · 需悟道點 120", "pending", null, onClick = null)
            DListItem("第四重 · 枯木逢春", "需築基四層 · 解鎖自動回血", "lock", null, onClick = null)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(182f)) { DButton("設為主修", "star", "tonal", modifier = Modifier.fillMaxWidth()) {  } }
            Box(Modifier.weight(182f)) { DButton("修習下一重", "trending_up", "filled", modifier = Modifier.fillMaxWidth()) {  } }
        }
    }
}
