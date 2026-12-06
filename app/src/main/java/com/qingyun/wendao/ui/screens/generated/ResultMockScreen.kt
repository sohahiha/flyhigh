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

/** 「突破成功」設計稿畫面（假資料）。 */
// 突破成功的結果對話框，覆蓋在洞府畫面之上。
@Composable
fun ResultMockScreen(nav: Nav) {
    DialogScreen {
        // 點擊確認返回洞府。同一大境界內壽元上限不變；跨大境界時顯示「舊上限 → 新上限」與新能力，例如築基「可御劍飛行」、元嬰「
            // 可元神出竅入冥界」、化神「可渡天塹靈淵」、煉虛「可入空間夾縫」。渡劫成功改進入「飛升」。
            DDialog("突破成功！", "晉升築基四層・中期 · 壽元上限 250（入結丹 → 500）", "verified", onConfirm = { nav.go("home", Transition.Fade) })
    }
}
