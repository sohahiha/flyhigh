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

/** 「靈寵」設計稿畫面（假資料）。 */
// 靈寵玩法：餵養提升親密度，出戰協助戰鬥，達條件後可進化。
@Composable
fun PetMockScreen(nav: Nav) {
    var sch187 by rememberSaveable { mutableStateOf(false) }
    var sch188 by rememberSaveable { mutableStateOf(false) }
    var sch189 by rememberSaveable { mutableStateOf(false) }
    var sli192 by rememberSaveable { mutableStateOf(true) }
    ScreenScaffold(
        topBar = { DTopAppBar("靈寵", "arrow_back", "swap_horiz", onNav = { nav.back() }, onAction = null) },
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DImage("九尾靈狐", size = 160.dp, width = 160.dp) }
        DText("小白 · 九尾靈狐（開靈）", size = 20, bold = true)
        DText("親密度 64 / 100", size = 14, bold = false)
        DLinearProgress(0.64f, wavy = true, thickness = 8.dp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DChip("狐火", "local_fire_department", checked = sch187) { sch187 = !sch187 }
            DChip("魅惑", "visibility", checked = sch188) { sch188 = !sch188 }
            DChip("尋寶", "explore", checked = sch189) { sch189 = !sch189 }
        }
        // 妖修境界：開靈 → 啟智 → 凝丹 → 化形 → 妖將 → 妖王 → 妖皇 → 妖聖 → 妖神（對應煉氣至渡劫）。靈獸蛋
        // 產於南疆；後期可收服冥界鬼王、取得崑崙神獸血脈。
        Column {
            DListItem("餵食", "消耗朱果 ×1 · 親密度 +5", "nutrition", "chevron_right", onClick = null)
            DListItem("出戰", "戰鬥中自動施放狐火", "pets", switch = true, checked = sli192, onCheckedChange = { sli192 = it })
            DListItem("進化", "開靈 → 啟智 · 需結丹期與九尾草 ×1", "lock", null, onClick = null)
        }
    }
}
