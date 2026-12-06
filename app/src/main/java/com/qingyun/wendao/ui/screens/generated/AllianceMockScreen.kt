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

/** 「仙盟」設計稿畫面（假資料）。 */
// 仙盟：多個宗門結盟，參與每週盟戰爭奪據點。
@Composable
fun AllianceMockScreen(nav: Nav) {
    var sta877 by rememberSaveable { mutableStateOf(1) }
    ScreenScaffold(
        topBar = { DTopAppBar("青雲仙盟", "arrow_back", "more_vert", onNav = { nav.back() }, onAction = null) },
    ) {
        DCard("盟主 · 玄清真人", "3 宗 · 128 人 · 仙盟等級 4 · 本季第 5 名", "flag", modifier = Modifier.fillMaxWidth(), minHeight = 120.dp, onClick = null)
        DTabs(listOf("成員", "盟戰", "盟庫"), sta877) { sta877 = it }
        // 據點為無盡星海（東方外海）上的海外仙島，龍宮本宮亦在此海。
        Column {
            DListItem("本週盟戰", "週六 20:00 · 對陣天劍盟", "swords", "chevron_right", onClick = null)
            DListItem("據點 · 無盡星海・海外仙島", "已佔領 · 每日產出靈石 ×2,000", "flag", null, onClick = null)
            DListItem("盟庫", "以盟貢兌換上品法寶", "inventory_2", "chevron_right", onClick = null)
        }
        DButton("報名盟戰", "swords", "filled", modifier = Modifier.fillMaxWidth()) {  }
    }
}
