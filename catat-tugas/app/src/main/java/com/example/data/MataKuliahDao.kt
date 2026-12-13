package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MataKuliahDao {
  @Query(
    """
    SELECT m.*, 
           COUNT(t.id_tugas) AS jumlah_tugas,
           COALESCE(SUM(CASE WHEN t.status_selesai = 0 THEN 1 ELSE 0 END), 0) AS jumlah_belum
    FROM mata_kuliah m
    LEFT JOIN tugas_kuliah t ON m.id_matkul = t.id_matkul
    GROUP BY m.id_matkul
    ORDER BY m.nama_matkul ASC
    """
  )
  fun getAllMatkulWithCount(): Flow<List<MatkulDenganJumlahTugas>>

  @Query("SELECT * FROM mata_kuliah ORDER BY nama_matkul ASC")
  fun getAllMatkul(): Flow<List<MataKuliahEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertMatkul(matkul: MataKuliahEntity): Long

  @Update suspend fun updateMatkul(matkul: MataKuliahEntity)

  @Delete suspend fun deleteMatkul(matkul: MataKuliahEntity)
}
