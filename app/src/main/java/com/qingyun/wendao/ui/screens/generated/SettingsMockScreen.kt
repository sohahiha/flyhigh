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

/** 「設定」設計稿畫面（假資料）。 */
// 遊戲設定：音效、推播通知與帳號。
@Composable
fun SettingsMockScreen(nav: Nav) {
    var sli319 by rememberSaveable { mutableStateOf(true) }
    var sli320 by rememberSaveable { mutableStateOf(true) }
    var sli321 by rememberSaveable { mutableStateOf(true) }
    ScreenScaffold(
        topBar = { DTopAppBar("設定", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        Column {
            DListItem("背景音樂", "古琴 · 竹林", "music_note", switch = true, checked = sli319, onCheckedChange = { sli319 = it })
            DListItem("音效", null, "volume_up", switch = true, checked = sli320, onCheckedChange = { sli320 = it })
            DListItem("推播通知", "丹藥煉成、作物成熟時提醒", "notifications_active", switch = true, checked = sli321, onCheckedChange = { sli321 = it })
            DListItem("語言", "繁體中文", "translate", "chevron_right", onClick = null)
            DListItem("帳號綁定", "未綁定", "link", "chevron_right", onClick = null)
            DListItem("客服", "回報問題或建議", "support_agent", "chevron_right", onClick = null)
        }
    }
}
