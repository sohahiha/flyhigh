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

/** 「師徒」設計稿畫面（假資料）。 */
// 師徒：向師尊請安累積情誼，換取傳功；築基後可收徒。
@Composable
fun MasterMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("師徒", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        DCard("師尊 · 玄清真人", "元嬰期 · 青雲劍派長老 · 師徒情誼 320", "school", modifier = Modifier.fillMaxWidth(), minHeight = 120.dp, onClick = null)
        Column {
            DListItem("每日請安", "情誼 +10 · 今日已完成", "check_circle", null, onClick = null)
            DListItem("求師傳功", "消耗情誼 300 · 傳授第四重心法", "auto_stories", "chevron_right", onClick = null)
            DListItem("師門歷練", "與師尊同遊秘境 · 掉落加倍", "landscape", "chevron_right", onClick = null)
            DListItem("收徒", "築基五層後可收徒 · 0 / 3", "lock", null, onClick = null)
            DListItem("徒弟遠征", "派徒弟往已解鎖的州採集、歷練 · 1 隊進行中", "explore", "chevron_right", onClick = { nav.go("expedition", Transition.Slide) })
        }
        DButton("求師傳功", "auto_stories", "filled", modifier = Modifier.fillMaxWidth()) {  }
    }
}
