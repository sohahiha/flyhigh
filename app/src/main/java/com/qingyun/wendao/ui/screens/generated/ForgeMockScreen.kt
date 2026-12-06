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

/** 「煉器」設計稿畫面（假資料）。 */
// 煉器：依圖紙鍛造法寶，或強化、鑲嵌已有法寶。
@Composable
fun ForgeMockScreen(nav: Nav) {
    var sta794 by rememberSaveable { mutableStateOf(0) }
    var sse796 by rememberSaveable { mutableStateOf(0) }
    var ssl806 by rememberSaveable { mutableStateOf(0.5f) }
    ScreenScaffold(
        topBar = { DTopAppBar("煉器房", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        DTabs(listOf("鍛造", "強化", "鑲嵌"), sta794) { sta794 = it }
        // 圖紙來源：西漠。
        DSelect("圖紙", listOf("青鋒劍", "玄鐵盾", "追風梭"), sse796, "description", null) { sse796 = it }
        DText("所需材料", size = 16, bold = true)
        Column {
            DListItem("玄鐵", "需要 5 · 擁有 8 · 東荒洲", "construction", "check_circle", onClick = null)
            DListItem("赤銅精", "需要 2 · 擁有 2 · 離火赤州", "diamond", "check_circle", onClick = null)
            DListItem("一階妖丹", "需要 1 · 擁有 0", "diamond", "error", onClick = null)
        }
        DText("器火（上限 70 · 取得地心真火後提高）", size = 16, bold = true)
        DSlider(ssl806, { ssl806 = it })
        DText("成功率 80% · 有機率出現靈紋（隨機詞條）", size = 14, bold = false)
        DButton("開始鍛造", "construction", "filled", modifier = Modifier.fillMaxWidth()) {  }
    }
}
