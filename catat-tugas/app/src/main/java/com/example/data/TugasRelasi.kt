package com.example.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Relation

data class TugasDenganMatkul(
  @Embedded val tugas: TugasKuliahEntity,
  @Relation(parentColumn = "id_matkul", entityColumn = "id_matkul")
  val mataKuliah: MataKuliahEntity,
)

data class MatkulDenganJumlahTugas(
  @Embedded val mataKuliah: MataKuliahEntity,
  @ColumnInfo(name = "jumlah_tugas") val jumlahTugas: Int,
  @ColumnInfo(name = "jumlah_belum") val jumlahBelum: Int,
)
