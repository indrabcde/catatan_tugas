package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TugasKuliahDao {
  @Transaction
  @Query("SELECT * FROM tugas_kuliah ORDER BY status_selesai ASC, dibuat_pada DESC")
  fun getAllTugasDenganMatkul(): Flow<List<TugasDenganMatkul>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTugas(tugas: TugasKuliahEntity): Long

  @Update suspend fun updateTugas(tugas: TugasKuliahEntity)

  @Query("UPDATE tugas_kuliah SET status_selesai = :selesai WHERE id_tugas = :idTugas")
  suspend fun updateStatusSelesai(idTugas: Int, selesai: Boolean)

  @Delete suspend fun deleteTugas(tugas: TugasKuliahEntity)
}
