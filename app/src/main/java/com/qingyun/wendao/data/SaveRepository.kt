package com.qingyun.wendao.data

import com.qingyun.wendao.game.Element
import com.qingyun.wendao.game.FaceSpec
import com.qingyun.wendao.game.Origin
import com.qingyun.wendao.game.PlayerState
import com.qingyun.wendao.game.SeclusionPlace

/** PlayerState ↔ Room 資料表的轉換與讀寫。 */
class SaveRepository(private val dao: SaveDao) {

    suspend fun load(): PlayerState? {
        val p = dao.player() ?: return null
        val dungeons = dao.dungeons()
        return PlayerState(
            name = p.name,
            origin = Origin.valueOf(p.origin),
            roots = p.roots.split(',').filter { it.isNotBlank() }.map { Element.valueOf(it) },
            comprehension = p.comprehension,
            luck = p.luck,
            realm = p.realm,
            layer = p.layer,
            exp = p.exp,
            age = p.age,
            stones = p.stones,
            heartDemon = p.heartDemon,
            daoHeart = p.daoHeart,
            inSeclusion = p.inSeclusion,
            autoTuna = p.autoTuna,
            demonGuard = p.demonGuard,
            place = SeclusionPlace.valueOf(p.place),
            lastSettle = p.lastSettle,
            buffUntil = p.buffUntil,
            inventory = dao.inventory().associate { it.itemId to it.count },
            dungeonBest = dungeons.filter { it.best > 0 }.associate { it.dungeonId to it.best },
            firstClears = dao.firstClears().map { it.key }.toSet(),
            dailyRuns = dungeons.filter { it.runsToday > 0 }.associate { it.dungeonId to it.runsToday },
            dayIndex = p.dayIndex,
            bodyLayer = p.bodyLayer,
            mainSkill = p.mainSkill,
            equipped = p.equipped,
            tutorialDone = p.tutorialDone,
            createdAt = p.createdAt,
            face = FaceSpec.decode(p.face),
        )
    }

    suspend fun save(s: PlayerState) {
        val entity = PlayerEntity(
            name = s.name, origin = s.origin.name, roots = s.roots.joinToString(",") { it.name },
            comprehension = s.comprehension, luck = s.luck, realm = s.realm, layer = s.layer, exp = s.exp,
            age = s.age, stones = s.stones, heartDemon = s.heartDemon, daoHeart = s.daoHeart,
            inSeclusion = s.inSeclusion, autoTuna = s.autoTuna, demonGuard = s.demonGuard, place = s.place.name,
            lastSettle = s.lastSettle, buffUntil = s.buffUntil, bodyLayer = s.bodyLayer, mainSkill = s.mainSkill,
            equipped = s.equipped, tutorialDone = s.tutorialDone, createdAt = s.createdAt, dayIndex = s.dayIndex,
            face = s.face.encode(),
        )
        val ids = s.dungeonBest.keys + s.dailyRuns.keys
        dao.replaceAll(
            entity,
            s.inventory.map { InventoryEntity(it.key, it.value) },
            ids.map { DungeonEntity(it, s.dungeonBest[it] ?: 0, s.dailyRuns[it] ?: 0) },
            s.firstClears.map { FirstClearEntity(it) },
        )
    }

    suspend fun wipe() = dao.wipe()
}
