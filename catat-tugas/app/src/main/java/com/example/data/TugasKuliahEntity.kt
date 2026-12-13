package com.example.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "tugas_kuliah",
  foreignKeys =
    [
      ForeignKey(
        entity = MataKuliahEntity::class,
        parentColumns = ["id_matkul"],
        childColumns = ["id_matkul"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index(value = ["id_matkul"])],
)
data class TugasKuliahEntity(
  @PrimaryKey(autoGenerate = true)
  @ColumnInfo(name = "id_tugas")
  val idTugas: Int = 0,
  @ColumnInfo(name = "id_matkul") val idMatkul: Int,
  @ColumnInfo(name = "judul_tugas") val judulTugas: String,
  @ColumnInfo(name = "deskripsi") val deskripsi: String,
  @ColumnInfo(name = "tenggat_waktu") val tenggatWaktu: String,
  @ColumnInfo(name = "prioritas") val prioritas: String,
  @ColumnInfo(name = "status_selesai") val statusSelesai: Boolean = false,
  @ColumnInfo(name = "dibuat_pada") val dibuatPada: Long = System.currentTimeMillis(),
)
