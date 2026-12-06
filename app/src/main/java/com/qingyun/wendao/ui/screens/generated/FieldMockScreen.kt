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

/** 「藥園靈田」設計稿畫面（假資料）。 */
// 種植玩法：靈田種下靈草，隨時間成熟後採收，可施法加速。
@Composable
fun FieldMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("藥園靈田", "arrow_back", "add", onNav = { nav.back() }, onAction = null) },
    ) {
        DCard("百年靈芝", "已成熟 · 可採收", "eco", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DCard("紫靈花", "生長中 · 剩 2:14:00", "local_florist", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DCard("朱果", "生長中 · 剩 5:40:00", "spa", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DCard("空地", "點擊播種", "add", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = null)
        DText("靈田等級 2 · 每塊田產量 +10%", size = 14, bold = false)
        DListItem("靈脈泉眼", "未安置 · 滄瀾水澤取得 · 全田成熟加速", "water", "lock", onClick = null)
        // 消耗 200 靈力，所有作物縮短 1 小時。
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(182f)) { DButton("一鍵採收", "grass", "filled", modifier = Modifier.fillMaxWidth()) {  } }
            Box(Modifier.weight(182f)) { DButton("施展春雨訣", "water_drop", "tonal", modifier = Modifier.fillMaxWidth()) {  } }
        }
    }
}
