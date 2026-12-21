package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sport: String,
    val tournamentTitle: String,
    val venue: String,
    val teamAName: String,
    val teamAShort: String,
    val teamBName: String,
    val teamBShort: String,
    val status: String,
    val summaryText: String,
    val serializedState: String,
    val createdAtMs: Long,
    val updatedAtMs: Long
)

@Entity(tableName = "match_events")
data class MatchEventEntity(
    @PrimaryKey val id: String,
    val matchId: Long,
    val badge: String,
    val title: String,
    val subtitle: String,
    val teamIndex: Int,
    val kind: String,
    val timestampMs: Long
)

@Dao
interface MatchDao {
    @Query("SELECT * FROM matches ORDER BY updatedAtMs DESC")
    fun observeAllMatches(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE id = :matchId LIMIT 1")
    suspend fun getMatchById(matchId: Long): MatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMatch(entity: MatchEntity): Long

    @Query("DELETE FROM matches WHERE id = :matchId")
    suspend fun deleteMatchById(matchId: Long)

    @Query("SELECT * FROM match_events WHERE matchId = :matchId ORDER BY timestampMs DESC")
    fun observeEventsForMatch(matchId: Long): Flow<List<MatchEventEntity>>

    @Query("SELECT * FROM match_events WHERE matchId = :matchId ORDER BY timestampMs DESC")
    suspend fun getEventsForMatch(matchId: Long): List<MatchEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: MatchEventEntity)

    @Query("DELETE FROM match_events WHERE matchId = :matchId")
    suspend fun deleteEventsForMatch(matchId: Long)

    @Query("DELETE FROM match_events WHERE id = :eventId")
    suspend fun deleteEventById(eventId: String)
}

@Database(
    entities = [MatchEntity::class, MatchEventEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "khela_live_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
