package com.example.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mata_kuliah")
data class MataKuliahEntity(
  @PrimaryKey(autoGenerate = true)
  @ColumnInfo(name = "id_matkul")
  val idMatkul: Int = 0,
  @ColumnInfo(name = "kode_matkul") val kodeMatkul: String,
  @ColumnInfo(name = "nama_matkul") val namaMatkul: String,
  @ColumnInfo(name = "dosen") val dosen: String,
  @ColumnInfo(name = "warna_index") val warnaIndex: Int = 0,
)
