package com.qingyun.wendao.game

/** 遊戲核心各模組的組合，UI 與存檔層只透過它取用邏輯。 */
class Game(val config: GameConfig) {
    val realms = Realms(config.realms)
    val calendar = WorldCalendar(config.events, config.regions.tideOrder)
    val cultivation = Cultivation(config, realms, calendar)
    val breakthrough = Breakthrough(config, realms)
    val heartDemon = HeartDemonTrial(config)
    val combat = Combat(config, realms)
    val dungeons = Dungeons(config, realms, calendar)
    val faces = Faces(config.faces)
}
