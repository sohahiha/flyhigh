package com.qingyun.wendao.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qingyun.wendao.QingyunApp
import com.qingyun.wendao.data.Reminders
import com.qingyun.wendao.data.SaveRepository
import com.qingyun.wendao.data.SaveDatabase
import com.qingyun.wendao.data.SettingsRepository
import com.qingyun.wendao.game.BattleSkill
import com.qingyun.wendao.game.BattleState
import com.qingyun.wendao.game.Breakthrough
import com.qingyun.wendao.game.Creation
import com.qingyun.wendao.game.Cultivation
import com.qingyun.wendao.game.Dungeons
import com.qingyun.wendao.game.Element
import com.qingyun.wendao.game.FaceSpec
import com.qingyun.wendao.game.Gender
import com.qingyun.wendao.game.HeartDemonTrial
import com.qingyun.wendao.game.Origin
import com.qingyun.wendao.game.PlayerState
import com.qingyun.wendao.game.SpiritRoot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.math.ceil
import kotlin.random.Random

/**
 * 單一 ViewModel：持有角色狀態，負責時間結算、存檔與各玩法的操作。
 * 遊戲規則都在 game/ 裡，這裡只做「什麼時候呼叫、結果存到哪裡」。
 */
class GameViewModel(app: Application) : AndroidViewModel(app) {
    val game = (app as QingyunApp).game
    private val save = SaveRepository(SaveDatabase.create(app).dao())
    val settingsRepo = SettingsRepository(app)
    val settings = settingsRepo.settings.stateIn(viewModelScope, SharingStarted.Eagerly, com.qingyun.wendao.data.Settings())
    private val rng = Random.Default
    private val saveLock = Mutex()

    private val _player = MutableStateFlow<PlayerState?>(null)
    val player: StateFlow<PlayerState?> = _player.asStateFlow()

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    /** 每秒更新的現在時間，給倒數文字用。 */
    private val _now = MutableStateFlow(System.currentTimeMillis())
    val now: StateFlow<Long> = _now.asStateFlow()

    /** 最近一次離線收益（回到前景時顯示）。 */
    private val _offline = MutableStateFlow<Cultivation.Settlement?>(null)
    val offline: StateFlow<Cultivation.Settlement?> = _offline.asStateFlow()

    private val _outcome = MutableStateFlow<Breakthrough.Outcome?>(null)
    val outcome: StateFlow<Breakthrough.Outcome?> = _outcome.asStateFlow()

    private val _demonMsg = MutableStateFlow<HeartDemonTrial.Result?>(null)
    val demonMsg: StateFlow<HeartDemonTrial.Result?> = _demonMsg.asStateFlow()

    private val _toast = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast.asStateFlow()

    data class BattleSession(
        val dungeonId: String,
        val floor: Int,
        val state: BattleState,
        val reward: Dungeons.Reward? = null,
    )

    private val _battle = MutableStateFlow<BattleSession?>(null)
    val battle: StateFlow<BattleSession?> = _battle.asStateFlow()

    data class Draft(
        val roots: List<Element>,
        val comprehension: Int,
        val rollsLeft: Int,
        val face: FaceSpec,
        val name: String = "",
        val origin: Origin = Origin.Wanderer,
        /** 玩家動過自訂容貌後，切換性別只套規則、不重擲整張臉。 */
        val faceEdited: Boolean = false,
    )

    private val _draft = MutableStateFlow(newDraft())
    val draft: StateFlow<Draft> = _draft.asStateFlow()

    private var foreground = false
    private var ticks = 0

    init {
        viewModelScope.launch {
            _player.value = withContext(Dispatchers.IO) { save.load() }
            // 1.0.0 的舊存檔沒有容貌：依建立時間固定擲一張臉
            _player.value?.takeIf { it.face.parts.isEmpty() }?.let {
                val p = it.copy(face = game.faces.random(Gender.Male, Random(it.createdAt)))
                _player.value = p
                persist(p)
            }
            _loaded.value = true
            if (foreground) settleOffline()
        }
        viewModelScope.launch {
            while (true) {
                delay(1000)
                _now.value = System.currentTimeMillis()
                if (foreground) tick()
            }
        }
    }

    // ---- 生命週期與時間結算 --------------------------------------------------

    /** App 回到前景：統一做一次離線結算，取消已排程的提醒。 */
    fun onForeground() {
        foreground = true
        Reminders.cancel(getApplication(), Reminders.BOTTLENECK)
        if (_loaded.value) settleOffline()
    }

    /** App 進入背景：結算到此刻並存檔，排程「修為圓滿」提醒。 */
    fun onBackground() {
        foreground = false
        val p = _player.value ?: return
        val s = game.cultivation.settle(p, System.currentTimeMillis(), offline = false).state
        _player.value = s
        persist(s)
        scheduleBottleneck(s)
    }

    private fun settleOffline() {
        val p = _player.value ?: return
        val r = game.cultivation.settle(p, System.currentTimeMillis(), offline = true)
        _player.value = game.dungeons.normalizeDay(r.state, System.currentTimeMillis())
        if (r.gained > 0 && r.seconds >= 60) _offline.value = r
        persist(_player.value!!)
    }

    private fun tick() {
        val p = _player.value ?: return
        val r = game.cultivation.settle(p, System.currentTimeMillis(), offline = false)
        _player.value = r.state
        if (++ticks % 15 == 0) persist(r.state)
    }

    private fun scheduleBottleneck(p: PlayerState) {
        if (!p.autoTuna || !settings.value.notifications) return
        val rate = game.cultivation.rate(p, System.currentTimeMillis()).perSecond
        val left = game.realms.expNeed(p) - p.exp
        if (rate <= 0 || left <= 0) return
        val seconds = ceil(left / rate).toLong()
        if (seconds > Cultivation.OFFLINE_CAP_SECONDS) return
        Reminders.schedule(
            getApplication(), Reminders.BOTTLENECK, seconds * 1000,
            "修為圓滿", "${p.name}的修為已達${game.realms.label(p)}瓶頸，可嘗試突破。",
        )
    }

    private fun persist(p: PlayerState) {
        viewModelScope.launch(Dispatchers.IO + NonCancellable) { saveLock.withLock { save.save(p) } }
    }

    /** 先結算到此刻再套用變更，避免操作吃掉這一秒的收益。 */
    private fun update(f: (PlayerState) -> PlayerState) {
        val p = _player.value ?: return
        val settled = game.cultivation.settle(p, System.currentTimeMillis(), offline = false).state
        val n = f(settled)
        _player.value = n
        persist(n)
    }

    /** 截圖測試與開發工具用：直接指定角色狀態。 */
    @androidx.annotation.VisibleForTesting
    fun debugSet(p: PlayerState?, offline: Cultivation.Settlement? = null) {
        _player.value = p
        _loaded.value = true
        _offline.value = offline
    }

    fun dismissOffline() { _offline.value = null }
    fun consumeToast() { _toast.value = null }

    // ---- 創角 ----------------------------------------------------------------

    private fun newDraft() = Draft(
        Creation.rollRoots(rng), Creation.rollComprehension(rng), Creation.MAX_ROLLS - 1,
        face = game.faces.random(Gender.Male, rng),
    )

    fun reroll() {
        val d = _draft.value
        if (d.rollsLeft <= 0) return
        _draft.value = d.copy(roots = Creation.rollRoots(rng), comprehension = Creation.rollComprehension(rng), rollsLeft = d.rollsLeft - 1)
    }

    fun setDraftName(n: String) { _draft.value = _draft.value.copy(name = n.take(6)) }
    fun setDraftOrigin(o: Origin) { _draft.value = _draft.value.copy(origin = o) }

    // 容貌：隨機不限次數（純外觀，不影響數值）
    fun randomFace() {
        val d = _draft.value
        _draft.value = d.copy(face = game.faces.random(d.face.gender, rng), faceEdited = false)
    }

    fun setFaceGender(g: Gender) {
        val d = _draft.value
        if (g == d.face.gender) return
        val face = if (d.faceEdited) game.faces.setGender(d.face, g) else game.faces.random(g, rng)
        _draft.value = d.copy(face = face)
    }

    fun pickFacePart(code: String) = editFace { game.faces.select(it, code) }

    fun clearFaceCategory(catId: String) = editFace { f ->
        game.faces.categories.firstOrNull { it.id == catId }?.let { game.faces.clear(f, it) } ?: f
    }

    fun rerollFaceCategory(catId: String) = editFace { f ->
        game.faces.categories.firstOrNull { it.id == catId }?.let { game.faces.rerollCategory(f, it, rng) } ?: f
    }

    private fun editFace(f: (FaceSpec) -> FaceSpec) {
        val d = _draft.value
        _draft.value = d.copy(face = f(d.face), faceEdited = true)
    }

    fun create() {
        val d = _draft.value
        if (!Creation.validName(d.name)) return
        val now = System.currentTimeMillis()
        val p = Creation.create(d.name, d.origin, d.roots, d.comprehension, now, game.calendar.dayIndex(now), d.face)
        _player.value = p
        _outcome.value = null
        _battle.value = null
        _offline.value = null
        _draft.value = newDraft()
        viewModelScope.launch(Dispatchers.IO + NonCancellable) {
            saveLock.withLock { save.wipe(); save.save(p) }
        }
    }

    fun finishTutorial() = update { it.copy(tutorialDone = true) }

    fun rootDesc(p: PlayerState) = "資質：${SpiritRoot.quality(p.roots)} · 修煉速度 ${Cultivation.pct(SpiritRoot.bonus(p.roots))}"

    // ---- 修煉 ----------------------------------------------------------------

    fun enterSeclusion() = update { if (it.inSeclusion) it else it.copy(inSeclusion = true) }
    fun leaveSeclusion() = update { it.copy(inSeclusion = false) }
    fun setAutoTuna(v: Boolean) = update { it.copy(autoTuna = v) }
    fun setDemonGuard(v: Boolean) = update { it.copy(demonGuard = v) }

    // ---- 突破與心魔 ----------------------------------------------------------

    fun plan(usePill: Boolean): Breakthrough.Plan? = _player.value?.let { game.breakthrough.plan(it, usePill) }

    /** 回傳是否成功；結果存在 [outcome] 給結果畫面使用。 */
    fun attemptBreakthrough(usePill: Boolean): Boolean? {
        val p = _player.value ?: return null
        val settled = game.cultivation.settle(p, System.currentTimeMillis(), offline = false).state
        val plan = game.breakthrough.plan(settled, usePill)
        if (!plan.canAttempt) return null
        val o = game.breakthrough.attempt(settled, plan, rng)
        _outcome.value = o
        _player.value = o.state
        persist(o.state)
        return o.success
    }

    fun heartDemon(choice: HeartDemonTrial.Choice) {
        val p = _player.value ?: return
        val r = game.heartDemon.choose(p, choice, rng)
        _demonMsg.value = r
        if (r.state != p) {
            _player.value = r.state
            persist(r.state)
        }
    }

    fun clearDemonMsg() { _demonMsg.value = null }

    // ---- 秘境與戰鬥 ----------------------------------------------------------

    /** 進入秘境下一層；回傳不能進入的原因。 */
    fun startDungeon(id: String, floor: Int? = null): String? {
        val p = _player.value ?: return "尚未創角"
        val now = System.currentTimeMillis()
        val (region, d) = game.config.secretRealm(id)
        val continuing = floor != null
        if (!continuing) game.dungeons.locked(p, region, d, now)?.let { return it }
        val f = floor ?: game.dungeons.nextFloor(p, d)
        if (!continuing) update { game.dungeons.enter(it, region, d, now) } else update { it.copy(inSeclusion = false) }
        _battle.value = BattleSession(id, f, game.combat.start(_player.value!!, game.dungeons.monster(d, f), now))
        return null
    }

    fun blocked(skill: BattleSkill): String? {
        val b = _battle.value ?: return "沒有戰鬥"
        val p = _player.value ?: return "尚未創角"
        return game.combat.blocked(b.state, skill, p.inventory, hasPet = false)
    }

    fun act(skill: BattleSkill) {
        val b = _battle.value ?: return
        if (blocked(skill) != null) return
        val s = game.combat.act(b.state, skill, rng)
        var session = b.copy(state = s)
        if (s.over) {
            val (_, d) = game.config.secretRealm(b.dungeonId)
            // 戰鬥中用掉的符籙、丹藥從儲物袋扣除
            update { it.removeItems(s.used) }
            if (s.victory) {
                val p = _player.value!!
                val reward = game.dungeons.reward(p, d, b.floor, s, System.currentTimeMillis(), rng)
                update { game.dungeons.apply(it, d, b.floor, reward) }
                session = session.copy(reward = reward)
            }
        }
        _battle.value = session
    }

    fun flee() {
        val b = _battle.value ?: return
        if (b.state.used.isNotEmpty() && !b.state.over) update { it.removeItems(b.state.used) }
        _battle.value = null
    }

    // ---- 儲物袋 --------------------------------------------------------------

    /** 可以直接服用的物品；回傳不能使用的原因。 */
    fun useItem(id: String): String? {
        val p = _player.value ?: return "尚未創角"
        if (p.count(id) <= 0) return "沒有這個物品"
        val now = System.currentTimeMillis()
        val msg: String
        when (id) {
            "wudao_dan" -> {
                val secs = game.config.item(id).effectDouble("buffSeconds")?.toLong() ?: 3600
                update { it.removeItems(mapOf(id to 1)).copy(buffUntil = maxOf(it.buffUntil, now) + secs * 1000) }
                msg = "服下悟道丹，一個時辰內修煉速度 +15%"
            }
            "qingxin_dan" -> {
                update { it.removeItems(mapOf(id to 1)).copy(heartDemon = (it.heartDemon - 30).coerceAtLeast(0)) }
                msg = "服下清心丹，心魔 -30"
            }
            "xisui_dan" -> {
                if (p.roots.size <= 1) return "已是天靈根"
                update { s -> s.removeItems(mapOf(id to 1)).copy(roots = s.roots.dropLast(1)) }
                msg = "洗髓伐脈，靈根資質提升一階"
            }
            else -> return when (game.config.item(id).type) {
                "pill" -> if (id == "humai_dan") "突破時服用" else if (id == "huiling_dan") "戰鬥中服用" else "目前無法服用"
                "talisman" -> "戰鬥中使用"
                else -> "無法直接使用"
            }
        }
        _toast.value = msg
        return null
    }
}
