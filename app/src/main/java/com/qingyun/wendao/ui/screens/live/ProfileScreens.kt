package com.qingyun.wendao.ui.screens.live

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qingyun.wendao.game.ComprehensionLabels
import com.qingyun.wendao.game.Element
import com.qingyun.wendao.game.SpiritRoot
import com.qingyun.wendao.ui.GameViewModel
import com.qingyun.wendao.ui.components.DCard
import com.qingyun.wendao.ui.components.DChip
import com.qingyun.wendao.ui.components.DImage
import com.qingyun.wendao.ui.components.DListItem
import com.qingyun.wendao.ui.components.DSearchBar
import com.qingyun.wendao.ui.components.DText
import com.qingyun.wendao.ui.components.DTopAppBar
import com.qingyun.wendao.ui.components.ScreenScaffold
import com.qingyun.wendao.ui.navigation.Nav

@Composable
fun CharacterScreen(vm: GameViewModel, nav: Nav) {
    val p = vm.player.collectAsStateWithLifecycle().value ?: return
    val g = vm.game
    val f = g.combat.playerFighter(p)
    val base = g.combat.playerFighter(p.copy(equipped = null))
    ScreenScaffold(topBar = { DTopAppBar("道友資料", "arrow_back", onNav = { nav.back() }) }) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DImage("角色立繪", size = 120.dp, icon = "person") }
        DText(p.name, size = 24, bold = true)
        DText("${g.realms.label(p)} · 青雲劍派外門弟子 · ${p.origin.label}出身")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (e in Element.entries) DChip(e.label, checked = e in p.roots)
        }
        DText(vm.rootDesc(p))
        FaceStrip(g.faces, p.face)
        Column {
            val weapon = p.equipped?.let { g.config.itemOrNull(it) }
            DListItem("氣血", "${fmt(f.maxHp)}（基礎 ${fmt(base.maxHp)}）", "favorite")
            DListItem("靈力", fmt(f.maxMp), "water_drop")
            DListItem("攻擊", "${fmt(f.atk)}" + (weapon?.let { "（${it.name} ${it.desc.substringAfter("· ")}）" } ?: ""), "swords")
            DListItem("防禦", fmt(f.def), "shield")
            DListItem("壽元", "${"%.1f".format(p.age)} / ${g.realms.lifespan(p) ?: "∞"} 年", "hourglass_top")
            DListItem("道心", "${p.daoHeart} / 100 · ${if (p.daoHeart >= 70) "穩固" else if (p.daoHeart >= 50) "動搖" else "走火入魔"}", "self_improvement")
            DListItem("心魔", "${p.heartDemon} / 100", "psychology", "chevron_right", onClick = { nav.go("heartDemon") })
            DListItem("悟性", "${ComprehensionLabels[p.comprehension]} · 突破成功率 +${p.comprehension * 2}%", "lightbulb")
            DListItem("氣運", "奇遇機率 +${p.luck}% · 暴擊率 ${Math.round(f.crit * 100)}%", "auto_awesome")
            // 副修體修境界：煉皮、煉肉、煉骨……；之後的正邪聲望也放在此頁。
            DListItem("體修", "${g.realms.bodyLabel(p.bodyLayer)} · 氣血 +${5 * ((p.bodyLayer - 1) / 3 + 1)}%", "fitness_center")
            DListItem("宗門", "青雲劍派 · 東荒洲", "temple_buddhist")
            DListItem("靈根", "${SpiritRoot.label(p.roots)}（${SpiritRoot.quality(p.roots)}）", "spa")
            DListItem("容貌", "${p.face.gender.label} · ${g.faces.describe(p.face)}", "face")
        }
    }
}

private val BagFilters = listOf("全部" to null, "丹藥" to "pill", "法寶" to "treasure", "材料" to "material", "符籙" to "talisman")

@Composable
fun BagScreen(vm: GameViewModel, nav: Nav) {
    val p = vm.player.collectAsStateWithLifecycle().value ?: return
    val toast by vm.toast.collectAsStateWithLifecycle()
    val g = vm.game
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    val host = remember { SnackbarHostState() }
    LaunchedEffect(toast, error) {
        val m = toast ?: error ?: return@LaunchedEffect
        vm.consumeToast(); error = null
        host.showSnackbar(m)
    }
    val items = p.inventory.entries
        .mapNotNull { (id, n) -> g.config.itemOrNull(id)?.let { it to n } }
        .filter { (it, _) -> BagFilters[filter].second.let { t -> t == null || it.type == t } }
        .filter { (it, _) -> query.isBlank() || query in it.name || query in it.desc }
        .sortedBy { (it, _) -> listOf("pill", "treasure", "talisman", "material").indexOf(it.type) }
    Box {
        ScreenScaffold(topBar = { DTopAppBar("儲物袋") }, bottomBar = { MainBottomNav(2, nav) }) {
            DSearchBar("搜尋寶物", query) { query = it }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BagFilters.forEachIndexed { i, (label, _) -> DChip(label, checked = i == filter) { filter = i } }
            }
            DText("下品靈石 ${fmt(p.stones)}", size = 16, bold = true)
            if (items.isEmpty()) DText("空空如也。")
            for ((item, n) in items) {
                val equipped = item.id == p.equipped
                DCard(
                    item.name,
                    "×$n · ${item.grade} · ${item.desc}" + (if (equipped) " · 已裝備" else "") +
                        (item.origin?.let { " · 產地 ${g.config.region(it).name}" } ?: ""),
                    item.icon,
                    onClick = { error = vm.useItem(item.id) },
                )
            }
            DText("容量 ${p.inventory.size} / 100")
        }
        SnackbarHost(host, Modifier.align(Alignment.BottomCenter))
    }
}
