package com.qingyun.wendao.ui.screens.live

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qingyun.wendao.game.ComprehensionLabels
import com.qingyun.wendao.game.Creation
import com.qingyun.wendao.game.Cultivation
import com.qingyun.wendao.game.Element
import com.qingyun.wendao.game.Origin
import com.qingyun.wendao.game.SpiritRoot
import com.qingyun.wendao.ui.GameViewModel
import com.qingyun.wendao.ui.components.DButton
import com.qingyun.wendao.ui.components.DCard
import com.qingyun.wendao.ui.components.DChip
import com.qingyun.wendao.ui.components.DImage
import com.qingyun.wendao.ui.components.DLinearProgress
import com.qingyun.wendao.ui.components.DSelect
import com.qingyun.wendao.ui.components.DText
import com.qingyun.wendao.ui.components.DTextField
import com.qingyun.wendao.ui.components.DTopAppBar
import com.qingyun.wendao.ui.components.DialogScreen
import com.qingyun.wendao.ui.components.ScreenScaffold
import com.qingyun.wendao.ui.navigation.Nav

@Composable
fun CreateScreen(vm: GameViewModel, nav: Nav) {
    val d by vm.draft.collectAsStateWithLifecycle()
    val existing = vm.player.collectAsStateWithLifecycle().value
    ScreenScaffold(
        topBar = {
            DTopAppBar("踏上仙途", if (existing != null) "arrow_back" else null, onNav = { nav.back() })
        },
    ) {
        // 觸碰後測靈石依靈根發出對應五色光芒。
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DImage("測靈石", size = 160.dp, icon = "diamond") }
        DText("測得靈根：${SpiritRoot.label(d.roots)}", size = 18, bold = true)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (e in Element.entries) DChip(e.label, checked = e in d.roots)
        }
        DText(
            "資質：${SpiritRoot.quality(d.roots)} · 修煉速度 ${Cultivation.pct(SpiritRoot.bonus(d.roots))}" +
                " · 悟性 ${ComprehensionLabels[d.comprehension]}",
        )
        FaceSection(vm, nav)
        DTextField(
            "道號", d.name, vm::setDraftName, "person", "2～6 個字",
            isError = d.name.isNotEmpty() && !Creation.validName(d.name),
        )
        // 三種出身開場劇情不同，最後都在東荒洲拜入青雲劍派。
        DSelect("出身", Origin.entries.map { it.label }, d.origin.ordinal, "home", "${d.origin.label}：${d.origin.desc}") {
            vm.setDraftOrigin(Origin.entries[it])
        }
        DText("開局於東荒洲 · 最終皆拜入青雲劍派")
        if (existing != null) DCard("將覆蓋目前存檔", "${existing.name}的修行紀錄會被清除。", "warning")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // 每位新角色有 3 次測靈機會。
            DButton("再測一次（${d.rollsLeft}）", "refresh", "tonal", Modifier.weight(1f), enabled = d.rollsLeft > 0) { vm.reroll() }
            DButton("踏上仙途", "arrow_forward", "filled", Modifier.weight(1f), enabled = Creation.validName(d.name)) {
                vm.create()
                nav.reset("tutorial")
            }
        }
    }
}

private val TutorialLines = listOf(
    "歡迎來到東荒洲青雲劍派！我是引路仙子小靈，往後由我帶道友熟悉修仙之路～",
    "道友莫慌！先點洞府裡的「閉關修煉」，吐納靈氣、累積修為吧～",
    "修為圓滿後點「嘗試突破」。成功率不到十成，失敗會修為倒退、心魔滋長，記得備好護脈丹！",
    "心魔過重會拖慢修煉。到心魔劫以道心斬斷執念，或服用清心丹鎮壓。",
    "底部的「秘境」可以斬妖除魔，取得靈石與丹藥。青霧山谷第十層的首領守著築基丹！",
    "閉關時離線也會繼續吐納（最多 8 小時），但壽元也隨之流逝。祝道友早日築基！",
)

@Composable
fun TutorialScreen(vm: GameViewModel, nav: Nav) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    val finish = {
        vm.finishTutorial()
        nav.reset("home")
    }
    DialogScreen {
        DImage("引路仙子 · 小靈", size = 160.dp, icon = "face_3")
        DCard("小靈", TutorialLines[step], "auto_awesome")
        DText("引導 ${step + 1} / ${TutorialLines.size}")
        DLinearProgress((step + 1f) / TutorialLines.size)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DButton("跳過引導", null, "text", Modifier.weight(1f)) { finish() }
            DButton(if (step == TutorialLines.lastIndex) "開始修行" else "下一步", null, "filled", Modifier.weight(1f)) {
                if (step < TutorialLines.lastIndex) step++ else finish()
            }
        }
    }
}
