package com.qingyun.wendao.ui.screens.live

import androidx.compose.runtime.Composable
import com.qingyun.wendao.ui.GameViewModel
import com.qingyun.wendao.ui.navigation.Nav

/**
 * 第一個可玩版本（垂直切片）接上真資料的畫面：
 *   創角 → 新手引導 → 洞府 → 閉關修煉 → 突破境界 → 突破成功／失敗 → 心魔劫
 *   洞府 → 秘境 → 鬥法 → 戰鬥結算 → 下一層／返回
 * 其他路由回傳 false，由設計稿的假資料畫面顯示。
 */
class LiveScreens(private val vm: GameViewModel) {
    val routes = setOf(
        "create", "tutorial", "home", "cultivate", "breakthrough", "result", "fail", "heartDemon",
        "realm", "battle", "battleResult", "character", "bag", "face",
    )

    @Composable
    fun render(route: String, nav: Nav): Boolean {
        when (route) {
            "create" -> CreateScreen(vm, nav)
            "tutorial" -> TutorialScreen(vm, nav)
            "home" -> HomeScreen(vm, nav)
            "cultivate" -> CultivateScreen(vm, nav)
            "breakthrough" -> BreakthroughScreen(vm, nav)
            "result" -> ResultScreen(vm, nav)
            "fail" -> FailScreen(vm, nav)
            "heartDemon" -> HeartDemonScreen(vm, nav)
            "realm" -> RealmScreen(vm, nav)
            "battle" -> BattleScreen(vm, nav)
            "battleResult" -> BattleResultScreen(vm, nav)
            "character" -> CharacterScreen(vm, nav)
            "bag" -> BagScreen(vm, nav)
            "face" -> FaceScreen(vm, nav)
            else -> return false
        }
        return true
    }
}
