package com.qingyun.wendao.ui.screens.live

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qingyun.wendao.data.Reminders
import com.qingyun.wendao.game.Cultivation
import com.qingyun.wendao.game.HeartDemonTrial
import com.qingyun.wendao.game.SeclusionPlace
import com.qingyun.wendao.game.SpiritRoot
import com.qingyun.wendao.ui.GameViewModel
import com.qingyun.wendao.ui.components.DButton
import com.qingyun.wendao.ui.components.DCard
import com.qingyun.wendao.ui.components.DCheckbox
import com.qingyun.wendao.ui.components.DChip
import com.qingyun.wendao.ui.components.DCircularProgress
import com.qingyun.wendao.ui.components.DDialog
import com.qingyun.wendao.ui.components.DImage
import com.qingyun.wendao.ui.components.DLinearProgress
import com.qingyun.wendao.ui.components.DListItem
import com.qingyun.wendao.ui.components.DText
import com.qingyun.wendao.ui.components.DTopAppBar
import com.qingyun.wendao.ui.components.DialogScreen
import com.qingyun.wendao.ui.components.ScreenScaffold
import com.qingyun.wendao.ui.navigation.Nav
import com.qingyun.wendao.ui.navigation.Transition
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

/** 數字加千分位。 */
fun fmt(n: Long): String = "%,d".format(n)
fun fmt(n: Double): String = "%,d".format(Math.round(n))

/** 每息修為的顯示：小於 10 時留一位小數。 */
fun rateText(r: Double): String = if (r < 10) "%.1f".format(r) else fmt(r)

@Composable
fun HomeScreen(vm: GameViewModel, nav: Nav) {
    val p = vm.player.collectAsStateWithLifecycle().value ?: return
    val now by vm.now.collectAsStateWithLifecycle()
    val offline by vm.offline.collectAsStateWithLifecycle()
    val g = vm.game
    val need = g.realms.expNeed(p)
    val rate = g.cultivation.rate(p, now)
    val life = g.realms.lifespan(p)
    val dead = g.cultivation.isDead(p)

    // Android 13 以上第一次進洞府時請求通知權限（修為圓滿、丹藥煉成等提醒）
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val perm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 && !Reminders.canNotify(ctx)) perm.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    ScreenScaffold(
        topBar = { DTopAppBar("青雲洞府", "menu", "notifications", onNav = { nav.go("hub") }, onAction = { nav.go("chat") }) },
        bottomBar = { MainBottomNav(0, nav) },
    ) {
        if (dead) {
            DCard("壽元已盡", "${p.name}坐化於洞府。可前往輪迴井轉世，保留宿慧重新修行。", "hourglass_bottom", onClick = { nav.go("rebirth") })
        }
        offline?.let { o ->
            DCard(
                "離線收益",
                "閉關 ${durationText(o.seconds)} · 修為 +${fmt(o.gained)}" + (if (o.capped) " · 已達瓶頸" else "") +
                    (if (o.yearsPassed > 0.01) " · 壽元 −${"%.1f".format(o.yearsPassed)} 年" else ""),
                "nights_stay",
                onClick = { vm.dismissOffline() },
            )
        }
        // 角色概要卡，點擊查看完整屬性。
        DCard(
            "${p.name} · ${g.realms.label(p)}",
            "${SpiritRoot.label(p.roots)} ｜ 壽元 ${p.age.toInt()} / ${life ?: "∞"} ｜ 青雲劍派 · 東荒洲",
            "self_improvement",
            minHeight = 120.dp,
            onClick = { nav.go("character") },
        )
        DText("修為進度", size = 16, bold = true)
        val progress by animateFloatAsState(p.exp.toFloat() / need, label = "exp")
        DLinearProgress(progress, wavy = true)
        DText(
            "${fmt(p.exp)} / ${fmt(need)} · 每息 +${rateText(rate.perSecond)}" +
                when {
                    rate.paused -> "（心魔預警，已暫停）"
                    p.inSeclusion -> "（閉關中）"
                    else -> "（日常吐納）"
                },
        )
        if (p.exp >= need) DChip("修為已達瓶頸，可嘗試突破", "bolt", checked = true) { nav.go("breakthrough", Transition.SlideUp) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DButton(if (p.inSeclusion) "閉關中…" else "閉關修煉", "self_improvement", "filled", Modifier.weight(1f), enabled = !dead) {
                nav.go("cultivate", Transition.Expand)
            }
            DButton("嘗試突破", "bolt", "tonal", Modifier.weight(1f), enabled = !dead) { nav.go("breakthrough", Transition.SlideUp) }
        }
        Column {
            val tide = g.calendar.tideRegion(now)
            DListItem(
                "世界曆", "仙曆 ${fmt(g.calendar.year(now))} 年 · 靈氣潮汐輪至${g.config.region(tide).name}",
                "event", "chevron_right", onClick = { nav.go("worldCalendar") },
            )
            DListItem("每日功課", "已完成 3 / 5 · 連續簽到第 6 天", "task_alt", "chevron_right", onClick = { nav.go("daily") })
            DListItem("煉丹房", "築基丹 煉製中 · 剩餘 12:30", "science", "chevron_right", onClick = { nav.go("alchemy") })
            DListItem("藥園靈田", "百年靈芝 已成熟，可採收", "local_florist", "chevron_right", onClick = { nav.go("field") })
            DListItem("坊市", "今日特價：洗髓丹", "storefront", "chevron_right", onClick = { nav.go("market") })
            DListItem("靈寵", "小白 親密度 64 · 可餵食", "pets", "chevron_right", onClick = { nav.go("pet") })
        }
    }
}

fun durationText(seconds: Long): String {
    val h = seconds / 3600
    val m = seconds % 3600 / 60
    return when {
        h > 0 -> "$h 小時 $m 分"
        m > 0 -> "$m 分"
        else -> "$seconds 秒"
    }
}

/** 靈氣粒子：從四周緩緩匯聚到修為環中心。 */
@Composable
private fun QiParticles(active: Boolean, modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "qi")
    val phase by t.animateFloat(0f, 1f, infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart), label = "phase")
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier.alpha(if (active) 1f else 0.25f)) {
        val c = Offset(size.width / 2, size.height / 2)
        val maxR = size.minDimension / 2
        repeat(18) { i ->
            val f = (phase + i / 18f) % 1f
            val ang = i * 2.39996f + f * 1.2f
            val r = maxR * (1f - f)
            drawCircle(color.copy(alpha = (f * 0.8f).coerceAtMost(0.7f)), radius = 3.dp.toPx() * (1.2f - f), center = c + Offset(cos(ang) * r, sin(ang) * r))
        }
    }
}

@Composable
fun CultivateScreen(vm: GameViewModel, nav: Nav) {
    val p = vm.player.collectAsStateWithLifecycle().value ?: return
    val now by vm.now.collectAsStateWithLifecycle()
    val g = vm.game
    LaunchedEffect(Unit) { if (!g.cultivation.isDead(p)) vm.enterSeclusion() }
    val need = g.realms.expNeed(p)
    val rate = g.cultivation.rate(p, now)
    val progress by animateFloatAsState(p.exp.toFloat() / need, label = "ring")
    ScreenScaffold(
        topBar = { DTopAppBar("閉關修煉", "arrow_back", "hourglass_top", onNav = { nav.back() }) },
        centered = true,
    ) {
        // 中央的修為環，隨打坐時間緩慢填滿，周圍有靈氣粒子匯聚的動畫。
        Box(contentAlignment = Alignment.Center) {
            QiParticles(p.inSeclusion && !rate.paused, Modifier.size(260.dp))
            DCircularProgress(progress, size = 200.dp, thickness = 16.dp) {
                Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.headlineMedium)
            }
        }
        DText(g.realms.label(p), size = 28, bold = true)
        DText("修為 ${fmt(p.exp)} / ${fmt(need)} · 每息 +${rateText(rate.perSecond)}", size = 16)
        val life = g.realms.lifespan(p)
        if (life != null) {
            DText("壽元 ${"%.1f".format(p.age)} / $life 年 · 閉關每日消耗 ${(2 * p.place.lifeFactor).toInt()} 年", size = 13)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (f in rate.factors) DChip(f.label, f.icon, checked = f.value >= 1.0)
        }
        Column(Modifier.fillMaxWidth()) {
            DListItem(
                "自動吐納", "離線時持續累積修為（上限 8 小時）", "spa",
                switch = true, checked = p.autoTuna, onCheckedChange = vm::setAutoTuna,
            )
            DListItem(
                "心魔預警", "心魔值 ≥ ${g.cultivation.demonGuardAt} 時自動暫停修煉（目前 ${p.heartDemon}）", "psychology",
                switch = true, checked = p.demonGuard, onCheckedChange = vm::setDemonGuard,
            )
            // 小須彌幻境：消耗須彌芥子石；歸墟時間裂隙：壽元同步加速消耗，歸墟之眼平息時可進。
            DListItem(
                "閉關地點",
                "${p.place.label} ×${p.place.expFactor.toInt()} · " +
                    SeclusionPlace.entries.filter { it != p.place }.joinToString(" · ") { "${it.label}（未解鎖）" },
                "location_on",
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DButton("出關", "logout", "tonal", Modifier.weight(1f)) { vm.leaveSeclusion(); nav.back() }
            DButton("衝擊瓶頸", "bolt", "filled", Modifier.weight(1f), enabled = p.exp >= need) {
                nav.go("breakthrough", Transition.SlideUp)
            }
        }
    }
}

@Composable
fun BreakthroughScreen(vm: GameViewModel, nav: Nav) {
    val p = vm.player.collectAsStateWithLifecycle().value ?: return
    var usePill by rememberSaveable { mutableStateOf(true) }
    var casting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val plan = vm.game.breakthrough.plan(p, usePill)
    val pills = p.count("humai_dan")
    val g = vm.game

    // 渡劫動畫：閃電般的明暗閃爍
    val flash = rememberInfiniteTransition(label = "flash")
    val glow by flash.animateFloat(1f, 0.35f, infiniteRepeatable(tween(140), RepeatMode.Reverse), label = "glow")

    ScreenScaffold(topBar = { DTopAppBar("突破境界", "arrow_back", onNav = { if (!casting) nav.back() }) }) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            DImage(
                if (plan.major) "雷劫" else "瓶頸", size = 200.dp,
                icon = if (plan.major) "thunderstorm" else "bolt",
                modifier = Modifier.graphicsLayer { alpha = if (casting) glow else 1f },
            )
        }
        DText("${plan.fromLabel} → ${plan.toLabel}", size = 24, bold = true)
        if (plan.desc.isNotEmpty()) DText(plan.desc)
        Column {
            val parts = plan.parts.filter { it.label != "基礎" }
                .joinToString("，") { "${it.label} ${Cultivation.pct(it.value)}" }
            DListItem("成功率", "${Math.round(plan.chance * 100)}%" + if (parts.isNotEmpty()) "（$parts）" else "", "casino")
            val cost = plan.items.map { (id, n) -> "${g.config.item(id).name} ×$n" } + "下品靈石 ×${fmt(plan.stones)}"
            DListItem("消耗", cost.joinToString(" · "), "diamond")
            DListItem(
                "失敗懲罰",
                when (plan.trial) {
                    "heartDemon" -> "必過心魔劫"
                    else -> "修為倒退 ${Math.round(plan.failExpLoss * 100)}%，心魔 +${plan.failHeartDemon}"
                },
                "warning",
            )
            for (b in plan.blockers) DListItem(b, null, "block")
        }
        DCheckbox("服用護脈丹（成功率 +15%，剩 $pills 顆）", usePill && pills > 0, { usePill = it }, enabled = pills > 0)
        DButton("開始渡劫", "bolt", "filled", Modifier.fillMaxWidth(), enabled = plan.canAttempt && !casting) {
            casting = true
            scope.launch {
                delay(1400)
                val ok = vm.attemptBreakthrough(usePill)
                casting = false
                when (ok) {
                    true -> nav.replace("result")
                    false -> nav.replace("fail")
                    null -> Unit
                }
            }
        }
    }
}

@Composable
fun ResultScreen(vm: GameViewModel, nav: Nav) {
    val o = vm.outcome.collectAsStateWithLifecycle().value
    val g = vm.game
    DialogScreen {
        if (o == null || !o.success) {
            DDialog("沒有突破紀錄", "", "info") { nav.tab("home") }
            return@DialogScreen
        }
        val lines = buildList {
            add("晉升${g.realms.label(o.state)}")
            if (o.oldLifespan != o.newLifespan) add("壽元上限 ${o.oldLifespan} → ${o.newLifespan ?: "∞"}")
            else {
                val next = g.realms.list.getOrNull(o.state.realm + 1)
                add("壽元上限 ${o.newLifespan}" + (next?.lifespan?.let { "（入${next.name} → $it）" } ?: ""))
            }
            o.unlocks.forEach { add(it) }
        }
        DDialog("突破成功！", lines.joinToString("\n"), "verified") { nav.tab("home") }
    }
}

@Composable
fun FailScreen(vm: GameViewModel, nav: Nav) {
    val o = vm.outcome.collectAsStateWithLifecycle().value
    DialogScreen {
        val text = if (o != null) "修為倒退 ${fmt(o.expLost)}（${Math.round(o.plan.failExpLoss * 100)}%）· 心魔 +${o.plan.failHeartDemon}"
        else "修為倒退 10% · 心魔 +5"
        DDialog(
            if (o?.plan?.major == true) "渡劫失敗" else "突破失敗", text, "heart_broken",
            confirmLabel = "直面心魔", dismissLabel = "暫且調息",
            onDismiss = { nav.tab("home") },
        ) { nav.replace("heartDemon") }
    }
}

@Composable
fun HeartDemonScreen(vm: GameViewModel, nav: Nav) {
    val p = vm.player.collectAsStateWithLifecycle().value ?: return
    val msg by vm.demonMsg.collectAsStateWithLifecycle()
    val t = vm.game.heartDemon
    LaunchedEffect(Unit) { vm.clearDemonMsg() }
    ScreenScaffold(topBar = { DTopAppBar("心魔劫", "arrow_back", onNav = { nav.back() }) }) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DImage("心魔幻影", size = 160.dp, icon = "psychology") }
        DText("心魔 · 你的另一個影子", size = 20, bold = true)
        DText("心魔強度 ${p.heartDemon} / 100", size = 14, bold = true)
        val hd by animateFloatAsState(p.heartDemon / 100f, label = "hd")
        DLinearProgress(hd)
        DText("道心 ${p.daoHeart} · " + if (p.daoHeart < 50) "已走火入魔，修煉減半" else "低於 50 將走火入魔")
        msg?.let { DCard(if (it.success) "心魔退散" else "心魔反撲", it.message, if (it.success) "sentiment_satisfied" else "sentiment_dissatisfied") }
        Column {
            val options = listOf(
                Triple(HeartDemonTrial.Choice.Sever, "道心判定（成功率 ${Math.round(t.severChance(p) * 100)}%）· 成功則心魔 -30", "content_cut"),
                Triple(HeartDemonTrial.Choice.Pill, "消耗清心丹 ×1（剩 ${p.count("qingxin_dan")}）· 必定成功", "medication"),
                Triple(HeartDemonTrial.Choice.Face, "回憶劇情 · 結果隨機", "history"),
                Triple(HeartDemonTrial.Choice.SoulWood, "元嬰以上 · 消耗養魂木 ×1 · 心魔 -50", "forest"),
            )
            for ((c, sup, icon) in options) {
                val why = t.available(p, c)
                DListItem(
                    c.label, if (why != null) "$sup（$why）" else sup, icon,
                    trailingIcon = if (why == null) "chevron_right" else "lock",
                    onClick = if (why == null && p.heartDemon > 0) ({ vm.heartDemon(c) }) else null,
                )
            }
        }
        if (p.heartDemon == 0) {
            DText("心魔已散，道心澄明。", bold = true)
            DButton("回到洞府", "temple_buddhist", "filled", Modifier.fillMaxWidth()) { nav.tab("home") }
        }
    }
}

/** 底部導航：洞府、功法、儲物袋、秘境、宗門。 */
@Composable
fun MainBottomNav(selected: Int, nav: Nav) {
    com.qingyun.wendao.ui.components.DBottomNav(com.qingyun.wendao.ui.components.MainTabs, selected) {
        nav.tab(listOf("home", "skills", "bag", "realm", "sect")[it])
    }
}
