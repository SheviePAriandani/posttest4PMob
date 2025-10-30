package com.shevie232.posttest4

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [KTP::class], version = 1, exportSchema = false)
abstract class KTPDatabase : RoomDatabase() {

    abstract fun ktpDao(): KTPDao

    companion object {
        @Volatile
        private var INSTANCE: KTPDatabase? = null

        fun getDatabase(context: Context): KTPDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KTPDatabase::class.java,
                    "db_ktp_lengkap"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
