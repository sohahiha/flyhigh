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

/** 「轉世輪迴」設計稿畫面（假資料）。 */
// 輪迴：在冥界酆都鬼城的輪迴井轉世，重置境界，保留宿慧（悟性與天賦）、輪迴點與前世記憶；壽元將盡時亦可持招魂幡兵解轉修鬼仙
// （後期）。
@Composable
fun RebirthMockScreen(nav: Nav) {
    var sch788 by rememberSaveable { mutableStateOf(false) }
    ScreenScaffold(
        topBar = { DTopAppBar("輪迴井", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DImage("輪迴井", size = 200.dp, width = 200.dp) }
        DText("第 1 世 → 第 2 世", size = 24, bold = true)
        Column {
            DListItem("輪迴點", "+120 · 可兌換永久天賦", "autorenew", null, onClick = null)
            DListItem("保留宿慧", "悟性與天賦統稱宿慧 · 天生悟性提升一階", "auto_stories", null, onClick = null)
            DListItem("前世記憶", "擇一功法保留至第三重 · 記憶碎片可解鎖前世劇情", "menu_book", "chevron_right", onClick = null)
            DListItem("兵解轉修", "需招魂幡 · 不轉世，神魂入冥界轉修鬼仙", "nightlight", "lock", onClick = null)
        }
        DText("境界、裝備與靈石將全部重置", size = 14, bold = false)
        DCheckbox("我已了解輪迴的代價", sch788, { sch788 = it })
        // 未勾選確認前按鈕停用。
        DButton("踏入輪迴", "autorenew", "filled", modifier = Modifier.fillMaxWidth()) {  }
    }
}
