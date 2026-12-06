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

/** 「心魔劫」設計稿畫面（假資料）。 */
// 心魔劫：渡劫失敗或心魔值過高時觸發，以問心選擇化解心魔。
@Composable
fun HeartDemonMockScreen(nav: Nav) {
    ScreenScaffold(
        topBar = { DTopAppBar("心魔劫", "arrow_back", null, onNav = { nav.back() }, onAction = null) },
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DImage("心魔幻影", size = 200.dp, width = 200.dp) }
        DText("心魔 · 你的另一個影子", size = 20, bold = true)
        DText("心魔強度", size = 14, bold = false)
        DLinearProgress(0.7f, wavy = true, thickness = 8.dp)
        DText("道心 85 · 低於 50 將走火入魔", size = 14, bold = false)
        // 高階心魔試煉在冥界忘川與奈何橋。
        Column {
            DListItem("斬斷執念", "道心判定 · 成功則心魔 -30", "content_cut", "chevron_right", onClick = null)
            DListItem("以丹鎮壓", "消耗清心丹 ×1 · 必定成功", "medication", "chevron_right", onClick = null)
            DListItem("直面過往", "回憶劇情 · 結果隨機", "psychology", "chevron_right", onClick = null)
            DListItem("以養魂木壓制", "元嬰以上 · 消耗養魂木 ×1 · 心魔 -50", "park", null, onClick = null)
        }
    }
}
