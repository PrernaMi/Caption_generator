package com.prernamittal.captiongenerator.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.prernamittal.captiongenerator.data.local.ModelInstallationDao
import com.prernamittal.captiongenerator.data.local.ModelInstallationEntity
import com.prernamittal.captiongenerator.data.local.ProjectDao
import com.prernamittal.captiongenerator.data.local.ProjectEntity

@Database(
    entities = [
        ProjectEntity::class,
        ModelInstallationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun modelInstallationDao(): ModelInstallationDao

    companion object {
        private const val DATABASE_NAME = "offline_caption.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
