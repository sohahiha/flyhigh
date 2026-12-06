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

/** 「主線劇情」設計稿畫面（假資料）。 */
// 主線章節：顯示目前目標與各章進度，可一鍵前往目標地點。
@Composable
fun StoryMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("主線 · 第一卷 東荒洲", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        DCard("目前目標", "第三章：在青霧山谷擊敗赤焰妖狼（0 / 1）", "flag", modifier = Modifier.fillMaxWidth(), minHeight = 120.dp, onClick = null)
        Column {
            DListItem("第一章 · 凡人少年", "已完成 · 獎勵已領取", "check_circle", null, onClick = null)
            DListItem("第二章 · 測靈入宗", "已完成", "check_circle", null, onClick = null)
            DListItem("第三章 · 青雲試煉", "進行中 · 3 / 5 節", "pending", "chevron_right", onClick = null)
            DListItem("第四章 · 萬妖之亂", "第二卷 南疆 · 需築基五層", "lock", null, onClick = null)
            DListItem("終卷 · 中天聖洲", "敬請期待", "lock", null, onClick = null)
        }
        DButton("前往目標", "navigation", "filled", modifier = Modifier.fillMaxWidth()) { nav.go("battle", Transition.Expand) }
    }
}
