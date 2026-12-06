package com.qingyun.wendao

import android.app.Application
import com.qingyun.wendao.data.Reminders
import com.qingyun.wendao.game.Game
import com.qingyun.wendao.game.GameConfig

class QingyunApp : Application() {
    /** 設定資料很小（數十 KB），啟動時同步讀入。 */
    val game: Game by lazy {
        Game(GameConfig.parse { name -> assets.open("config/$name").bufferedReader().use { it.readText() } })
    }

    override fun onCreate() {
        super.onCreate()
        Reminders.ensureChannel(this)
    }
}
