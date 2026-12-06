package com.qingyun.wendao.ui.screens.live

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qingyun.wendao.game.BattleSkill
import com.qingyun.wendao.game.WorldCalendar
import com.qingyun.wendao.ui.GameViewModel
import com.qingyun.wendao.ui.components.DButton
import com.qingyun.wendao.ui.components.DCard
import com.qingyun.wendao.ui.components.DDialog
import com.qingyun.wendao.ui.components.DImage
import com.qingyun.wendao.ui.components.DLinearProgress
import com.qingyun.wendao.ui.components.DListItem
import com.qingyun.wendao.ui.components.DSnackbar
import com.qingyun.wendao.ui.components.DText
import com.qingyun.wendao.ui.components.DToolbar
import com.qingyun.wendao.ui.components.DTopAppBar
import com.qingyun.wendao.ui.components.ScreenScaffold
import com.qingyun.wendao.ui.navigation.Nav
import com.qingyun.wendao.ui.navigation.Transition

@Composable
fun RealmScreen(vm: GameViewModel, nav: Nav) {
    val p = vm.player.collectAsStateWithLifecycle().value ?: return
    val now by vm.now.collectAsStateWithLifecycle()
    val g = vm.game
    var error by remember { mutableStateOf<String?>(null) }
    ScreenScaffold(topBar = { DTopAppBar("秘境探索") }, bottomBar = { MainBottomNav(3, nav) }) {
        for (region in g.config.regions.regions) for (d in region.secretRealms) {
            val locked = g.dungeons.locked(p, region, d, now)
            val best = p.dungeonBest[d.id] ?: 0
            val runs = g.dungeons.runsLeft(p, d, now)?.let { "今日剩 $it / ${d.dailyRuns} 次" } ?: "次數不限"
            val entry = region.entry?.let { " · 需${g.config.item(it).name}（剩 ${p.count(it)}）" } ?: ""
            DCard(
                d.name + if (locked != null) "（$locked）" else "",
                "${region.name} · 推薦${d.recommend} · 已通關 $best / ${d.floors} 層 · $runs$entry",
                if (locked != null) "lock" else "landscape",
                onClick = {
                    error = vm.startDungeon(d.id)
                    if (error == null) nav.go("battle")
                },
            )
        }
        error?.let { DText("無法進入：$it", bold = true) }
        Column {
            DListItem("山中奇遇", "遊歷時隨機觸發 · 今日剩 1 次", "explore", "chevron_right", onClick = { nav.go("encounter") })
            DListItem("西漠古修遺跡", "沙下上古宗門遺址 · 結丹期解鎖", "lock")
            // 太古戰場：每 15 天；歸墟太古仙宮：每 25 天歸墟之眼平息時開啟；諸天萬界墟：每 30 天開 1.5 天。
            val timed = listOf("battlefield" to "太古戰場", "guixu_eye" to "歸墟仙宮", "wanjiexu" to "萬界墟").joinToString(" · ") { (id, name) ->
                val s = g.calendar.status(id, now)
                "$name ${if (s.active) "開放中" else WorldCalendar.shortDuration(s.millisLeft)}"
            }
            DListItem("限時秘境", timed, "timer", "chevron_right", onClick = { nav.go("events") })
            DListItem("九州地圖", "三界圖 · 九州四海", "map", "chevron_right", onClick = { nav.go("threeRealms") })
        }
    }
}

@Composable
fun BattleScreen(vm: GameViewModel, nav: Nav) {
    val b = vm.battle.collectAsStateWithLifecycle().value
    vm.player.collectAsStateWithLifecycle().value ?: return
    if (b == null) {
        LaunchedEffect(Unit) { nav.back() }
        return
    }
    val g = vm.game
    val d = g.config.secretRealm(b.dungeonId).second
    val s = b.state
    LaunchedEffect(s.victory) { if (s.victory) nav.replace("battleResult") }

    val enemyHp by animateFloatAsState(s.enemy.hp.toFloat() / s.enemy.maxHp, label = "ehp")
    val hp by animateFloatAsState(s.player.hp.toFloat() / s.player.maxHp, label = "hp")
    val mp by animateFloatAsState(s.player.mp.toFloat() / s.player.maxMp.coerceAtLeast(1), label = "mp")
    val skills = listOf(BattleSkill.SwordQi, BattleSkill.FireTalisman, BattleSkill.Guard, BattleSkill.Heal, BattleSkill.Pill, BattleSkill.Pet)

    ScreenScaffold(topBar = { DTopAppBar("${d.name} · 第 ${b.floor} 層", "arrow_back", onNav = { vm.flee(); nav.back() }) }) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DImage(s.enemy.name, size = 150.dp, icon = s.enemy.icon) }
        DText(s.enemy.label, size = 16, bold = true)
        DLinearProgress(enemyHp)
        DText("氣血 ${fmt(s.player.hp)} / ${fmt(s.player.maxHp)}")
        DLinearProgress(hp)
        DText("靈力 ${fmt(s.player.mp)} / ${fmt(s.player.maxMp)}")
        DLinearProgress(mp)
        // 技能列：劍氣、火符、護體、療傷、回靈丹、命令靈寵。
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            DToolbar(skills.map { it.icon }, enabled = { vm.blocked(skills[it]) == null }) { vm.act(skills[it]) }
        }
        DText(skills.joinToString(" ") { "${it.label}${if (it.mp > 0) " ${it.mp}" else ""}" }, size = 12)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DButton("御劍斬", "swords", "filled", Modifier.weight(1f), enabled = vm.blocked(BattleSkill.Slash) == null) { vm.act(BattleSkill.Slash) }
            DButton("遁走", "directions_run", "outlined", Modifier.weight(1f)) { vm.flee(); nav.back() }
        }
        s.lastLog?.let { DSnackbar(it) }
        if (s.over && !s.victory) {
            DialogScreenInline {
                DDialog("敗退", "${s.enemy.name}太過強悍，你負傷退出秘境。修煉精進後再來！", "personal_injury") {
                    vm.flee(); nav.back()
                }
            }
        }
        Column(Modifier.fillMaxWidth()) {
            s.log.dropLast(1).takeLast(5).reversed().forEach {
                DText(it, size = 12)
            }
        }
    }
}

@Composable
private fun DialogScreenInline(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { content() }
}

@Composable
fun BattleResultScreen(vm: GameViewModel, nav: Nav) {
    val b = vm.battle.collectAsStateWithLifecycle().value
    val r = b?.reward
    val g = vm.game
    if (b == null || r == null) {
        LaunchedEffect(Unit) { nav.back() }
        return
    }
    val d = g.config.secretRealm(b.dungeonId).second
    var error by remember { mutableStateOf<String?>(null) }
    ScreenScaffold(centered = true) {
        DText("戰鬥勝利", size = 28, bold = true)
        DText("${d.name} 第 ${b.floor} 層 · 用時 ${r.seconds / 60} 分 ${r.seconds % 60} 秒 · 評價 ${r.rating}", size = 16)
        Column(Modifier.fillMaxWidth()) {
            DListItem("修為", null, "self_improvement", trailingText = "+${fmt(r.exp)}")
            DListItem("下品靈石", null, "diamond", trailingText = "+${fmt(r.stones)}")
            for ((id, n) in r.items) {
                val item = g.config.item(id)
                DListItem(item.name, item.desc, item.icon, trailingText = "×$n")
            }
            for ((id, n) in r.firstClear) {
                val item = g.config.item(id)
                DListItem("首通獎勵 · ${item.name}", item.desc, "military_tech", trailingText = "×$n")
            }
        }
        error?.let { DText(it, bold = true) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DButton("返回秘境", "landscape", "tonal", Modifier.weight(1f)) { nav.back() }
            val last = b.floor >= d.floors
            DButton(if (last) "已通關" else "下一層", "arrow_upward", "filled", Modifier.weight(1f), enabled = !last) {
                error = vm.startDungeon(b.dungeonId, b.floor + 1)
                if (error == null) nav.replace("battle", Transition.Fade)
            }
        }
        DText("修為上限為本層瓶頸，滿了記得回洞府突破。", size = 12)
    }
}
