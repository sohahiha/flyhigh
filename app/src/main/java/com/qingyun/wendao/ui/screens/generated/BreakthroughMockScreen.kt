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

/** 「突破境界」設計稿畫面（假資料）。 */
// 突破前的確認頁：成功率、消耗與失敗懲罰，可選擇服用輔助丹藥。
@Composable
fun BreakthroughMockScreen(nav: Nav) {
    var sch50 by rememberSaveable { mutableStateOf(true) }
    ScreenScaffold(
        topBar = { DTopAppBar("突破境界", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        // 天劫插圖：烏雲與落雷，突破時播放渡劫動畫。
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DImage("雷劫", size = 200.dp, width = 200.dp) }
        DText("築基三層 → 築基四層", size = 24, bold = true)
        // 大境界突破在崑崙仙山「大道碑林」進行可額外提高成功率。
        // 消耗依目標境界：煉氣→築基 築基丹；築基→結丹 降塵丹＋雷劫；結丹→元嬰 必過心魔劫；元嬰→化神 養魂木凝練元神；化神起
        // 需領悟空間之力、法則。
        // 結丹突破元嬰時此列改為「必過心魔劫」。
        Column {
            DListItem("成功率", "62%（悟性 +8%，丹藥 +20%）· 崑崙大道碑林另 +10%", "casino", null, onClick = null)
            DListItem("消耗", "築基丹 ×1 · 下品靈石 ×500", "diamond", null, onClick = null)
            DListItem("失敗懲罰", "修為倒退 10%，心魔 +5", "warning", null, onClick = null)
        }
        DCheckbox("服用護脈丹（成功率 +15%，剩 2 顆）", sch50, { sch50 = it })
        // 播放雷劫動畫後依成功率決定結果：成功進入「突破成功」，失敗進入「突破失敗」。大乘圓滿時可選「九重天劫台」（一次定生死）或
        // 「建木・登天秘境」（逐層攀登，慢但風險可控）。
        DButton("開始渡劫", "bolt", "filled", modifier = Modifier.fillMaxWidth()) { nav.go("result", Transition.Fade) }
    }
}
