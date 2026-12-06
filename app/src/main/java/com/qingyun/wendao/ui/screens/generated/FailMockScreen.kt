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

/** 「突破失敗」設計稿畫面（假資料）。 */
// 渡劫失敗的結果對話框：說明懲罰並提供補救方式。
@Composable
fun FailMockScreen(nav: Nav) {
    DialogScreen {
        // 確認後進入心魔劫。
            DDialog("渡劫失敗", "修為倒退 10% · 心魔 +5", "heart_broken", onConfirm = { nav.go("heartDemon", Transition.Fade) })
    }
}
