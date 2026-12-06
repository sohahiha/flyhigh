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

/** 「天驕榜」設計稿畫面（假資料）。 */
// 排行榜與宗門大比：查看修為、戰力與宗門排名，並報名大比。
@Composable
fun RankingMockScreen(nav: Nav) {
    var sta282 by rememberSaveable { mutableStateOf(0) }
    ScreenScaffold(
        topBar = { DTopAppBar("天驕榜", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        DTabs(listOf("修為榜", "戰力榜", "宗門榜"), sta282) { sta282 = it }
        Column {
            DListItem("1  葉凡塵", "元嬰期 二層 · 天劍宗", "workspace_premium", null, onClick = null)
            DListItem("2  蘇沐雪", "結丹期 九層 · 青雲劍派", "military_tech", null, onClick = null)
            DListItem("3  莫無塵", "結丹期 七層 · 散修", "military_tech", null, onClick = null)
            DListItem("37  李長生（你）", "築基期 三層 · 青雲劍派", "person", null, onClick = null)
        }
        // 賽季頂點為中天聖洲的「仙道大會」：世界曆每 100 年一屆（現實 50 天），與戰令賽季同步。
        DButton("報名宗門大比", "military_tech", "filled", modifier = Modifier.fillMaxWidth()) {  }
    }
}
