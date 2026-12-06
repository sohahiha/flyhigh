package com.qingyun.wendao

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qingyun.wendao.ui.GameViewModel
import com.qingyun.wendao.ui.navigation.AppNavHost
import com.qingyun.wendao.ui.theme.QingyunTheme

class MainActivity : ComponentActivity() {
    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // 回到前景時統一做一次時間結算；進背景時存檔並排程提醒
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) = vm.onForeground()
            override fun onStop(owner: LifecycleOwner) = vm.onBackground()
        })
        setContent {
            val settings by vm.settings.collectAsStateWithLifecycle()
            QingyunTheme(settings.theme) { AppNavHost(vm) }
        }
    }
}
