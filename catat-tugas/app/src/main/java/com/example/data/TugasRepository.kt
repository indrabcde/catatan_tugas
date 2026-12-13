package com.example.data

import kotlinx.coroutines.flow.Flow

class TugasRepository(
  private val mataKuliahDao: MataKuliahDao,
  private val tugasKuliahDao: TugasKuliahDao,
) {
  val semuaMatkulDenganJumlah: Flow<List<MatkulDenganJumlahTugas>> =
    mataKuliahDao.getAllMatkulWithCount()

  val semuaMatkul: Flow<List<MataKuliahEntity>> = mataKuliahDao.getAllMatkul()

  val semuaTugas: Flow<List<TugasDenganMatkul>> = tugasKuliahDao.getAllTugasDenganMatkul()

  suspend fun tambahMatkul(matkul: MataKuliahEntity): Long = mataKuliahDao.insertMatkul(matkul)

  suspend fun ubahMatkul(matkul: MataKuliahEntity) = mataKuliahDao.updateMatkul(matkul)

  suspend fun hapusMatkul(matkul: MataKuliahEntity) = mataKuliahDao.deleteMatkul(matkul)

  suspend fun tambahTugas(tugas: TugasKuliahEntity): Long = tugasKuliahDao.insertTugas(tugas)

  suspend fun ubahTugas(tugas: TugasKuliahEntity) = tugasKuliahDao.updateTugas(tugas)

  suspend fun ubahStatusSelesai(idTugas: Int, selesai: Boolean) =
    tugasKuliahDao.updateStatusSelesai(idTugas, selesai)

  suspend fun hapusTugas(tugas: TugasKuliahEntity) = tugasKuliahDao.deleteTugas(tugas)
}
