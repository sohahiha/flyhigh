package com.qingyun.wendao.data

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert

/** 角色主檔（單機版只有一筆，id = 0）。 */
@Entity(tableName = "player")
data class PlayerEntity(
    @PrimaryKey val id: Int = 0,
    val name: String,
    val origin: String,
    /** 以逗號分隔的五行，例如 "Wood,Water"。 */
    val roots: String,
    val comprehension: Int,
    val luck: Int,
    val realm: Int,
    val layer: Int,
    val exp: Long,
    val age: Double,
    val stones: Long,
    val heartDemon: Int,
    val daoHeart: Int,
    val inSeclusion: Boolean,
    val autoTuna: Boolean,
    val demonGuard: Boolean,
    val place: String,
    val lastSettle: Long,
    val buffUntil: Long,
    val bodyLayer: Int,
    val mainSkill: String,
    val equipped: String?,
    val tutorialDone: Boolean,
    val createdAt: Long,
    val dayIndex: Long,
    /** 容貌，FaceSpec.encode() 的格式，例如 "M:B03,C01"；舊存檔為空字串。 */
    @ColumnInfo(defaultValue = "") val face: String = "",
)

/** 儲物袋。 */
@Entity(tableName = "inventory")
data class InventoryEntity(@PrimaryKey val itemId: String, val count: Int)

/** 秘境進度：最高層、今日次數。 */
@Entity(tableName = "dungeon")
data class DungeonEntity(@PrimaryKey val dungeonId: String, val best: Int, val runsToday: Int)

/** 已領取的首通獎勵（"秘境id:層"）。 */
@Entity(tableName = "first_clear")
data class FirstClearEntity(@PrimaryKey val key: String)

@Dao
interface SaveDao {
    @Query("SELECT * FROM player WHERE id = 0")
    suspend fun player(): PlayerEntity?

    @Query("SELECT * FROM inventory")
    suspend fun inventory(): List<InventoryEntity>

    @Query("SELECT * FROM dungeon")
    suspend fun dungeons(): List<DungeonEntity>

    @Query("SELECT * FROM first_clear")
    suspend fun firstClears(): List<FirstClearEntity>

    @Upsert suspend fun upsertPlayer(p: PlayerEntity)
    @Upsert suspend fun upsertInventory(items: List<InventoryEntity>)
    @Upsert suspend fun upsertDungeons(d: List<DungeonEntity>)
    @Upsert suspend fun upsertFirstClears(f: List<FirstClearEntity>)

    @Query("DELETE FROM player") suspend fun clearPlayer()
    @Query("DELETE FROM inventory") suspend fun clearInventory()
    @Query("DELETE FROM dungeon") suspend fun clearDungeons()
    @Query("DELETE FROM first_clear") suspend fun clearFirstClears()

    /** 整份存檔一次寫入，避免寫到一半被殺掉造成不一致。 */
    @Transaction
    suspend fun replaceAll(
        p: PlayerEntity,
        inv: List<InventoryEntity>,
        dungeons: List<DungeonEntity>,
        firstClears: List<FirstClearEntity>,
    ) {
        upsertPlayer(p)
        clearInventory(); upsertInventory(inv)
        clearDungeons(); upsertDungeons(dungeons)
        clearFirstClears(); upsertFirstClears(firstClears)
    }

    @Transaction
    suspend fun wipe() {
        clearPlayer(); clearInventory(); clearDungeons(); clearFirstClears()
    }
}

@Database(
    entities = [PlayerEntity::class, InventoryEntity::class, DungeonEntity::class, FirstClearEntity::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class SaveDatabase : RoomDatabase() {
    abstract fun dao(): SaveDao

    companion object {
        fun create(context: Context) =
            Room.databaseBuilder(context, SaveDatabase::class.java, "qingyun-save.db").build()
    }
}
