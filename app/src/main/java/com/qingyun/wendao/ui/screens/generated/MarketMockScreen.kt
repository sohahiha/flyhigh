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

/** 「坊市」設計稿畫面（假資料）。 */
// 交易玩法：向商鋪購買丹藥材料，或在拍賣行競標稀有寶物。
@Composable
fun MarketMockScreen(nav: Nav) {
    var sta165 by rememberSaveable { mutableStateOf(0) }
    var sch167 by rememberSaveable { mutableStateOf(false) }
    ScreenScaffold(
        topBar = { DTopAppBar("坊市", "arrow_back", "sell", onNav = { nav.back() }, onAction = null) },
    ) {
        // 商鋪：各州城鎮｜拍賣行：萬寶商會（總部滄瀾水澤）｜黑市：後期連往冥界黃泉路的陰陽黑市，以及每 60 年開 3 年的諸天萬
        // 界墟。
        DTabs(listOf("商鋪", "拍賣行", "黑市"), sta165) { sta165 = it }
        DChip("靈石 12,480", "diamond", checked = sch167) { sch167 = !sch167 }
        Column {
            DListItem("洗髓丹", "1,200 靈石 · 每日限購 1", "medication", "shopping_cart", onClick = null)
            DListItem("玄鐵", "80 靈石 / 個", "construction", "shopping_cart", onClick = null)
            DListItem("火雲符", "300 靈石", "local_fire_department", "shopping_cart", onClick = null)
            DListItem("一階妖丹", "650 靈石 · 煉丹材料", "diamond", "shopping_cart", onClick = null)
            DListItem("焚天訣殘卷", "萬寶商會拍賣 · 目前 3,800 · 剩 3 小時", "gavel", "chevron_right", onClick = null)
        }
        DButton("出售物品", "sell", "tonal", modifier = Modifier.fillMaxWidth()) { nav.go("bag", Transition.Slide) }
    }
}
