package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.ActiveSessionDao
import com.example.data.local.dao.DailyChallengeDao
import com.example.data.local.dao.LevelStatusDao
import com.example.data.local.dao.MatchHistoryDao
import com.example.data.local.dao.PlayerProgressDao
import com.example.data.local.entity.ActiveSessionEntity
import com.example.data.local.entity.DailyChallengeEntity
import com.example.data.local.entity.LevelStatusEntity
import com.example.data.local.entity.MatchHistoryEntity
import com.example.data.local.entity.PlayerProgressEntity

@Database(
    entities = [
        PlayerProgressEntity::class,
        LevelStatusEntity::class,
        DailyChallengeEntity::class,
        ActiveSessionEntity::class,
        MatchHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerProgressDao(): PlayerProgressDao
    abstract fun levelStatusDao(): LevelStatusDao
    abstract fun dailyChallengeDao(): DailyChallengeDao
    abstract fun activeSessionDao(): ActiveSessionDao
    abstract fun matchHistoryDao(): MatchHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ramzgosha_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
