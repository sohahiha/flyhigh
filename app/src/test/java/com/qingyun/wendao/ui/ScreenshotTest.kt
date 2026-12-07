package com.qingyun.wendao.ui

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import com.qingyun.wendao.game.BattleSkill
import com.qingyun.wendao.game.Creation
import com.qingyun.wendao.game.Element
import com.qingyun.wendao.game.Gender
import com.qingyun.wendao.game.Origin
import com.qingyun.wendao.game.PlayerState
import com.qingyun.wendao.ui.navigation.Nav
import com.qingyun.wendao.ui.navigation.Transition
import com.qingyun.wendao.ui.screens.generated.DesignRoutes
import com.qingyun.wendao.ui.screens.generated.MockScreen
import com.qingyun.wendao.ui.screens.live.BagScreen
import com.qingyun.wendao.ui.screens.live.BattleResultScreen
import com.qingyun.wendao.ui.screens.live.BattleScreen
import com.qingyun.wendao.ui.screens.live.BreakthroughScreen
import com.qingyun.wendao.ui.screens.live.CharacterScreen
import com.qingyun.wendao.ui.screens.live.CreateScreen
import com.qingyun.wendao.ui.screens.live.CultivateScreen
import com.qingyun.wendao.ui.screens.live.FaceScreen
import com.qingyun.wendao.ui.screens.live.FailScreen
import com.qingyun.wendao.ui.screens.live.HeartDemonScreen
import com.qingyun.wendao.ui.screens.live.HomeScreen
import com.qingyun.wendao.ui.screens.live.RealmScreen
import com.qingyun.wendao.ui.screens.live.ResultScreen
import com.qingyun.wendao.ui.screens.live.TutorialScreen
import com.qingyun.wendao.ui.theme.QingyunTheme
import com.qingyun.wendao.ui.theme.ThemeMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 不開模擬器，在 JVM 上把畫面渲染成 PNG（輸出到專案的 screenshots/）。
 *   ./gradlew testDebugUnitTest --tests "*ScreenshotTest*"
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xhdpi")
class ScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val nav = object : Nav {
        override fun go(route: String, transition: Transition) {}
        override fun replace(route: String, transition: Transition) {}
        override fun tab(route: String) {}
        override fun back() {}
        override fun reset(route: String, transition: Transition) {}
    }

    private val out = "../screenshots"

    // 測試規則只允許 setContent 一次：用可變狀態切換要拍的畫面
    private var current by mutableStateOf<(@Composable () -> Unit)?>(null)
    private var mode by mutableStateOf(ThemeMode.Dark)
    private var started = false

    private fun shot(name: String, theme: ThemeMode = ThemeMode.Dark, content: @Composable () -> Unit) {
        if (!started) {
            compose.setContent {
                val c = current
                QingyunTheme(mode) { androidx.compose.runtime.key(c) { c?.invoke() } }
            }
            started = true
        }
        mode = theme
        current = content
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("$out/$name.png")
    }

    private fun vm(): GameViewModel = GameViewModel(ApplicationProvider.getApplicationContext<Application>())

    private val now = System.currentTimeMillis()

    private fun hero(realm: Int = 1, layer: Int = 3, expRatio: Double = 0.68): PlayerState {
        val face = com.qingyun.wendao.game.TestSupport.game.faces.random(Gender.Male, kotlin.random.Random(7))
        val base = Creation.create("李長生", Origin.Wanderer, listOf(Element.Wood, Element.Water), 3, now, 0, face)
            .copy(realm = realm, layer = layer, age = 186.0, heartDemon = 12, inSeclusion = true, stones = 2480)
            .addItems(mapOf("humai_dan" to 1, "wudao_dan" to 2, "zhuji_dan" to 1, "lingcao" to 7, "yao_dan_1" to 2))
        return base
    }

    private fun GameViewModel.withHero(realm: Int = 1, layer: Int = 3, expRatio: Double = 0.68): GameViewModel {
        val h = hero(realm, layer)
        val need = game.realms.expNeed(h)
        debugSet(h.copy(exp = (need * expRatio).toLong()))
        return this
    }

    @Test fun liveScreens() {
        val v = vm()
        shot("01_創角") { CreateScreen(v, nav) }
        shot("01b_自訂容貌") { FaceScreen(v, nav) }
        v.setFaceGender(Gender.Female)
        shot("01c_創角_女") { CreateScreen(v, nav) }
        shot("01d_自訂容貌_髮型") { FaceScreen(v, nav, startCategory = "M") }
        v.pickFacePart("M12")
        shot("01e_自訂容貌_光頭髮色") { FaceScreen(v, nav, startCategory = "N") }
        shot("02_新手引導") { TutorialScreen(v, nav) }
        v.withHero()
        shot("03_洞府") { HomeScreen(v, nav) }
        shot("03b_洞府_淺色", ThemeMode.Light) { HomeScreen(v, nav) }
        shot("04_閉關修煉") { CultivateScreen(v, nav) }
        v.withHero(expRatio = 1.0)
        shot("05_突破境界") { BreakthroughScreen(v, nav) }
        // 反覆嘗試直到得到成功與失敗各一次
        var gotWin = false
        var gotLose = false
        repeat(200) {
            if (gotWin && gotLose) return@repeat
            v.withHero(expRatio = 1.0)
            val ok = v.attemptBreakthrough(usePill = false) ?: return@repeat
            if (ok && !gotWin) { shot("06_突破成功") { ResultScreen(v, nav) }; gotWin = true }
            if (!ok && !gotLose) { shot("07_突破失敗") { FailScreen(v, nav) }; gotLose = true }
        }
        v.withHero().also { v.debugSet(v.player.value!!.copy(heartDemon = 35)) }
        shot("08_心魔劫") { HeartDemonScreen(v, nav) }
        v.withHero(realm = 0, layer = 9)
        shot("09_秘境") { RealmScreen(v, nav) }
        v.startDungeon("qingwu")
        v.act(BattleSkill.Slash)
        shot("10_鬥法") { BattleScreen(v, nav) }
        repeat(30) { if (v.battle.value?.state?.over != true) v.act(BattleSkill.Slash) }
        shot("11_戰鬥結算") { BattleResultScreen(v, nav) }
        v.withHero()
        shot("12_道友資料") { CharacterScreen(v, nav) }
        shot("13_儲物袋") { BagScreen(v, nav) }
    }

    @Test fun designScreens() {
        for ((i, r) in DesignRoutes.withIndex()) {
            shot("design/%02d_%s_%s".format(i + 1, r.id, r.name)) { MockScreen(r.id, nav) }
        }
    }
}
