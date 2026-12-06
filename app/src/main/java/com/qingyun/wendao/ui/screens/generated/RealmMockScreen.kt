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

/** 「秘境」設計稿畫面（假資料）。 */
// 秘境列表：依推薦境界選擇副本，另有隨機奇遇與待解鎖的秘境。
@Composable
fun RealmMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("秘境探索", null, "public", onNav = null, onAction = { nav.go("threeRealms", Transition.Slide) }) },
        bottomBar = { DBottomNav(MainTabs, 3) { when (it) { 0 -> nav.tab("home"); 1 -> nav.tab("skills"); 2 -> nav.tab("bag"); 4 -> nav.tab("sect") } } },
    ) {
        DCard("青霧山谷", "東荒洲 · 推薦煉氣後期 · 掉落靈草、妖丹", "landscape", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = { nav.go("battle", Transition.Expand) })
        DCard("萬妖古林", "南疆 · 推薦築基中期 · 今日剩 2 / 3 次", "pets", modifier = Modifier.fillMaxWidth(), minHeight = 200.dp, onClick = { nav.go("battle", Transition.Expand) })
        // 太古戰場：每 15 天（世界曆 30 年），刷戰功換上古神通｜歸墟太古仙宮：每 25 天歸墟之眼平息時開啟（組隊）｜諸天
        // 萬界墟：每 30 天開 1.5 天，三界黑市與奇遇。
        Column {
            DListItem("山中奇遇", "遊歷時隨機觸發 · 今日剩 1 次", "explore", "chevron_right", onClick = { nav.go("encounter", Transition.Slide) })
            DListItem("西漠古修遺跡", "沙下上古宗門遺址 · 結丹期解鎖", "lock", "lock", onClick = null)
            DListItem("限時秘境", "太古戰場 9 天 · 歸墟仙宮 12 天 · 萬界墟 20 天", "timer", "chevron_right", onClick = null)
        }
    }
}
