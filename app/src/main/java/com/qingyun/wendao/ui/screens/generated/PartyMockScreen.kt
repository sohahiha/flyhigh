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

/** 「組隊副本」設計稿畫面（假資料）。 */
// 組隊副本：最多 4 人組隊挑戰高難度秘境，可邀請道友或自動匹配。
@Composable
fun PartyMockScreen(nav: Nav) {
    var ssw894 by rememberSaveable { mutableStateOf(true) }
    ScreenScaffold(
        topBar = { DTopAppBar("西漠古宗遺址 · 困難", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        DText("隊伍 2 / 4 · 推薦戰力 12,000", size = 14, bold = false)
        Column {
            DListItem("李長生（隊長）", "築基三層 · 劍修", "person", null, onClick = null)
            DListItem("蘇沐雪", "結丹九層 · 已準備", "person", "check_circle", onClick = null)
            DListItem("空位", "點擊邀請道友", "add", "chevron_right", onClick = null)
            DListItem("空位", "點擊邀請道友", "add", "chevron_right", onClick = null)
        }
        DSwitch("自動匹配隊友", ssw894) { ssw894 = it }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(182f)) { DButton("邀請道友", "person_add", "tonal", modifier = Modifier.fillMaxWidth()) {  } }
            Box(Modifier.weight(182f)) { DButton("開始挑戰", "swords", "filled", modifier = Modifier.fillMaxWidth()) {  } }
        }
    }
}
