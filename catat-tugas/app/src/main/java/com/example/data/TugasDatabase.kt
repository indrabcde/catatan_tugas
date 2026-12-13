package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [MataKuliahEntity::class, TugasKuliahEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class TugasDatabase : RoomDatabase() {
  abstract fun mataKuliahDao(): MataKuliahDao

  abstract fun tugasKuliahDao(): TugasKuliahDao

  companion object {
    @Volatile private var INSTANCE: TugasDatabase? = null

    fun getInstance(context: Context): TugasDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                TugasDatabase::class.java,
                "tugas_kuliah.db",
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
