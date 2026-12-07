package com.qingyun.wendao.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.qingyun.wendao.ui.GameViewModel
import com.qingyun.wendao.ui.screens.generated.DesignRoutes
import com.qingyun.wendao.ui.screens.generated.MockScreen
import com.qingyun.wendao.ui.screens.live.LiveScreens

/** 把 [Nav] 介面接到 Navigation Compose，並記住每個畫面是用哪種轉場進來的。 */
class AppNav(private val nc: NavHostController) : Nav {
    var pending = Transition.Slide
    val transitions = mutableMapOf<String, Transition>()

    override fun go(route: String, transition: Transition) {
        if (route == "back") return back()
        pending = transition
        nc.navigate(route) { launchSingleTop = true }
    }

    override fun replace(route: String, transition: Transition) {
        pending = transition
        val current = nc.currentDestination?.route
        nc.navigate(route) {
            if (current != null) popUpTo(current) { inclusive = true }
            launchSingleTop = true
        }
    }

    override fun tab(route: String) {
        pending = Transition.Fade
        if (route == HOME) {
            if (!nc.popBackStack(HOME, inclusive = false)) reset(HOME)
            return
        }
        nc.navigate(route) {
            popUpTo(HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    override fun back() {
        nc.popBackStack()
    }

    override fun reset(route: String, transition: Transition) {
        pending = transition
        nc.navigate(route) {
            popUpTo(nc.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun of(entry: NavBackStackEntry): Transition = transitions.getOrPut(entry.id) { pending }

    companion object {
        const val HOME = "home"
    }
}

private const val MS = 380

private fun enter(t: Transition): EnterTransition = when (t) {
    Transition.Slide -> slideInHorizontally(tween(MS)) { it } + fadeIn(tween(MS))
    Transition.Fade -> fadeIn(tween(MS))
    Transition.Expand -> scaleIn(tween(MS), initialScale = 0.85f) + fadeIn(tween(MS))
    Transition.SlideUp -> slideInVertically(tween(MS)) { it } + fadeIn(tween(MS))
}

private fun exit(t: Transition): ExitTransition = when (t) {
    Transition.Slide -> slideOutHorizontally(tween(MS)) { -it / 4 } + fadeOut(tween(MS))
    else -> fadeOut(tween(MS))
}

private fun popEnter(t: Transition): EnterTransition = when (t) {
    Transition.Slide -> slideInHorizontally(tween(MS)) { -it / 4 } + fadeIn(tween(MS))
    else -> fadeIn(tween(MS))
}

private fun popExit(t: Transition): ExitTransition = when (t) {
    Transition.Slide -> slideOutHorizontally(tween(MS)) { it } + fadeOut(tween(MS))
    Transition.Fade -> fadeOut(tween(MS))
    Transition.Expand -> scaleOut(tween(MS), targetScale = 0.85f) + fadeOut(tween(MS))
    Transition.SlideUp -> slideOutVertically(tween(MS)) { it } + fadeOut(tween(MS))
}

@Composable
fun AppNavHost(vm: GameViewModel) {
    val loaded by vm.loaded.collectAsStateWithLifecycle()
    if (!loaded) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface), contentAlignment = Alignment.Center) {
            LoadingIndicator()
        }
        return
    }
    val nc = rememberNavController()
    val nav = remember(nc) { AppNav(nc) }
    // 只在第一次組合時決定起點：沒有存檔就先創角
    val start = remember { if (vm.player.value == null) "create" else AppNav.HOME }
    val live = remember { LiveScreens(vm) }

    NavHost(
        navController = nc,
        startDestination = start,
        enterTransition = { enter(nav.of(targetState)) },
        exitTransition = { exit(nav.of(targetState)) },
        popEnterTransition = { popEnter(nav.of(initialState)) },
        popExitTransition = { popExit(nav.of(initialState)) },
    ) {
        for (r in DesignRoutes) {
            composable(r.id) {
                // 接上真資料的畫面優先；其他維持設計稿假資料
                if (!live.render(r.id, nav)) MockScreen(r.id, nav)
            }
        }
        // 設計稿沒有、只有真資料版本的畫面（例如自訂容貌）
        for (id in live.routes - DesignRoutes.map { it.id }.toSet()) {
            composable(id) { live.render(id, nav) }
        }
    }
}
