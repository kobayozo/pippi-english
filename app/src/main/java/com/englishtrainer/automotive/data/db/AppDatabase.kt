package com.englishtrainer.automotive.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PhraseChunkEntity::class,
        ShadowingItemEntity::class,
        DrillItemEntity::class,
        RoleplayScenarioEntity::class,
        PracticeSessionEntity::class,
        SrsCardEntity::class,
        MetaEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao
    abstract fun sessionDao(): SessionDao
    abstract fun srsDao(): SrsDao
    abstract fun metaDao(): MetaDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "english_trainer.db"
                ).build().also { instance = it }
            }
        }
    }
}
