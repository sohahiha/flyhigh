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

/** 「煉丹」設計稿畫面（假資料）。 */
// 煉丹玩法：選丹方、備藥材、調整火候，火候越接近最佳值成丹率越高。
@Composable
fun AlchemyMockScreen(nav: Nav) {
    var sse132 by rememberSaveable { mutableStateOf(0) }
    var ssl142 by rememberSaveable { mutableStateOf(0.6f) }
    ScreenScaffold(
        topBar = { DTopAppBar("煉丹房", "arrow_back", "help", onNav = { nav.back() }, onAction = null) },
    ) {
        // 降塵丹：築基突破結丹｜避瘴丹：進入南疆｜暖陽丹：進入北冥（抵禦扣血與靈力凍結）。輔材主要產自南疆。
        DSelect("丹方", listOf("築基丹", "回靈丹", "洗髓丹", "護脈丹", "降塵丹", "避瘴丹", "暖陽丹"), sse132, "science", null) { sse132 = it }
        DText("所需藥材", size = 16, bold = true)
        Column {
            DListItem("百年靈芝", "需要 2 · 擁有 5 · 東荒洲", "eco", "check_circle", onClick = null)
            DListItem("紫靈花", "需要 1 · 擁有 1 · 南疆", "local_florist", "check_circle", onClick = null)
            DListItem("一階妖丹", "需要 1 · 擁有 0 · 南疆／秘境掉落", "diamond", "error", onClick = null)
        }
        DText("火候（上限受異火影響）", size = 16, bold = true)
        // 火候滑桿，最佳區間隨丹方不同；取得離火赤州的地心真火後可提高火候上限。
        DSlider(ssl142, { ssl142 = it })
        DText("成丹率 72% · 預計 30 分鐘 · 有機率煉出極品", size = 14, bold = false)
        // 藥材不足時按鈕停用，並提示到坊市或秘境取得。
        DButton("開爐煉丹", "whatshot", "filled", modifier = Modifier.fillMaxWidth()) {  }
    }
}
