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

/** 「功法」設計稿畫面（假資料）。 */
// 功法列表：依分類瀏覽已習得與可參悟的功法，顯示品階與修習層數。
@Composable
fun SkillsMockScreen(nav: Nav) {
    var sta81 by rememberSaveable { mutableStateOf(0) }
    ScreenScaffold(
        topBar = { DTopAppBar("功法", null, "search", onNav = null, onAction = null) },
        bottomBar = { DBottomNav(MainTabs, 1) { when (it) { 0 -> nav.tab("home"); 2 -> nav.tab("bag"); 3 -> nav.tab("realm"); 4 -> nav.tab("sect") } } },
        fab = { DExtendedFab("參悟", "auto_stories") {  } },
    ) {
        DTabs(listOf("心法", "武技", "身法", "煉體", "秘術"), sta81) { sta81 = it }
        // 魔修功法：修煉較快，但心魔值累積也快，並影響正邪聲望（後期）。
        Column {
            DListItem("青木長生訣", "主修 · 地階下品 · 第三重（3 / 9）", "spa", "chevron_right", onClick = { nav.go("skillDetail", Transition.Slide) })
            DListItem("太乙水元功", "輔修 · 黃階上品 · 第七重（7 / 9）", "water_drop", "chevron_right", onClick = null)
            DListItem("九轉玄功", "玄階中品 · 需築基五層方可修習", "shield", "lock", onClick = null)
            DListItem("焚天訣", "殘卷 2 / 5 · 集齊後可參悟", "local_fire_department", "lock", onClick = null)
            DListItem("血煞魔功", "魔道 · 來源：九幽裂谷 · 心魔累積較快", "skull", "lock", onClick = null)
        }
    }
}
