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

/** 「世界曆」設計稿畫面（假資料）。 */
// 世界曆年份與世界事件：靈氣潮汐輪替、太古戰場倒數、下一屆仙道大會。
@Composable
fun WorldCalendarMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("世界曆", "arrow_back", "event", onNav = { nav.back() }, onAction = null) },
    ) {
        // 現實 1 天 = 世界曆 2 年；世界曆與角色壽元分開計算。
        DCard("世界曆 3,286 年", "第 66 屆仙道大會 · 21 天後於中天聖洲開幕", "event", modifier = Modifier.fillMaxWidth(), minHeight = 120.dp, onClick = null)
        DText("進行中", size = 16, bold = true)
        // 可「協助防禦」賺聲望，或「趁火打劫」掠奪資源（正邪聲望後期開放）。
        Column {
            DListItem("靈氣潮汐 · 東荒洲", "靈氣 +2 星 · 剩 3 天，下一州：南疆", "waves", null, onClick = null)
            DListItem("獸潮與魔災", "南疆獸群進犯東荒 · 剩 1 天", "pets", null, onClick = null)
        }
        DText("即將到來", size = 16, bold = true)
        Column {
            DListItem("太古戰場", "每 15 天 · 9 天後 · 刷戰功", "swords", null, onClick = null)
            DListItem("天降異寶", "霞光沖天 · 全服限時搶奪 · 時間未知", "auto_awesome", null, onClick = null)
            DListItem("仙道大會", "每 50 天（世界曆百年）· 21 天後", "emoji_events", null, onClick = { nav.go("ranking", Transition.Slide) })
            DListItem("歸墟之眼平息", "每 25 天 · 12 天後 · 太古仙宮開放", "cyclone", null, onClick = null)
            DListItem("量劫", "每 250 天 · 天外魔域入侵 · 三界抗魔", "dangerous", null, onClick = null)
        }
    }
}
