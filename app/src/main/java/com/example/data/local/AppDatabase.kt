package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorite_matches")
data class FavoriteMatchEntity(
  @PrimaryKey val eventId: String,
  val leagueSlug: String,
  val leagueNameAr: String,
  val homeTeam: String,
  val awayTeam: String,
  val homeScore: String,
  val awayScore: String,
  val homeLogoUrl: String?,
  val awayLogoUrl: String?,
  val statusName: String,
  val clockDisplay: String,
  val kickoffIso: String,
  val kickoffTimeDisplay: String,
  val savedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "stream_channels")
data class StreamChannelEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val streamUrl: String,
  val category: String,
  val isFavorite: Boolean = false,
  val isDemo: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Dao
interface FavoriteMatchDao {
  @Query("SELECT * FROM favorite_matches ORDER BY savedAtMillis DESC")
  fun observeAll(): Flow<List<FavoriteMatchEntity>>

  @Query("SELECT eventId FROM favorite_matches")
  fun observeIds(): Flow<List<String>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(match: FavoriteMatchEntity)

  @Query("DELETE FROM favorite_matches WHERE eventId = :eventId")
  suspend fun deleteById(eventId: String)
}

@Dao
interface StreamChannelDao {
  @Query("SELECT * FROM stream_channels ORDER BY isFavorite DESC, isDemo ASC, createdAtMillis DESC")
  fun observeAll(): Flow<List<StreamChannelEntity>>

  @Query("SELECT * FROM stream_channels WHERE isFavorite = 1 ORDER BY createdAtMillis DESC")
  fun observeFavorites(): Flow<List<StreamChannelEntity>>

  @Query("SELECT COUNT(*) FROM stream_channels")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(channel: StreamChannelEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(channels: List<StreamChannelEntity>)

  @Query("UPDATE stream_channels SET isFavorite = :isFavorite WHERE id = :id")
  suspend fun setFavorite(id: Long, isFavorite: Boolean)

  @Query("SELECT * FROM stream_channels WHERE streamUrl = :url LIMIT 1")
  suspend fun findByUrl(url: String): StreamChannelEntity?

  @Query("DELETE FROM stream_channels WHERE streamUrl = :url")
  suspend fun deleteByUrl(url: String)

  @Query("DELETE FROM stream_channels WHERE id = :id")
  suspend fun deleteById(id: Long)
}

@Database(
  entities = [FavoriteMatchEntity::class, StreamChannelEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun favoriteMatchDao(): FavoriteMatchDao
  abstract fun streamChannelDao(): StreamChannelDao
}
