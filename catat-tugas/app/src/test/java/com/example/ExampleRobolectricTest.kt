package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.MataKuliahEntity
import com.example.data.TugasDatabase
import com.example.data.TugasKuliahEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Catat Tugas", appName)
  }

  @Test
  fun `two tables persist data across database close and reopen`() {
    runBlocking {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val dbName = "test_persist_tugas.db"
      context.deleteDatabase(dbName)

      val dbFirst =
        Room.databaseBuilder(context, TugasDatabase::class.java, dbName)
          .allowMainThreadQueries()
          .build()

      val matkulId =
        dbFirst
          .mataKuliahDao()
          .insertMatkul(
            MataKuliahEntity(
              kodeMatkul = "IF301",
              namaMatkul = "Pemrograman Mobile",
              dosen = "Pak Budi",
              warnaIndex = 0,
            )
          )
          .toInt()

      val tugasId =
        dbFirst
          .tugasKuliahDao()
          .insertTugas(
            TugasKuliahEntity(
              idMatkul = matkulId,
              judulTugas = "Buat Aplikasi Room",
              deskripsi = "Minimal 2 tabel relasi",
              tenggatWaktu = "20 Des 2026",
              prioritas = "Tinggi",
            )
          )
          .toInt()

      dbFirst.tugasKuliahDao().updateStatusSelesai(tugasId, true)
      dbFirst.close()

      val dbReopened =
        Room.databaseBuilder(context, TugasDatabase::class.java, dbName)
          .allowMainThreadQueries()
          .build()

      val matkulList = dbReopened.mataKuliahDao().getAllMatkulWithCount().first()
      val tugasList = dbReopened.tugasKuliahDao().getAllTugasDenganMatkul().first()

      assertEquals(1, matkulList.size)
      assertEquals("Pemrograman Mobile", matkulList.first().mataKuliah.namaMatkul)
      assertEquals(1, matkulList.first().jumlahTugas)
      assertEquals(0, matkulList.first().jumlahBelum)

      assertEquals(1, tugasList.size)
      assertEquals("Buat Aplikasi Room", tugasList.first().tugas.judulTugas)
      assertTrue(tugasList.first().tugas.statusSelesai)
      assertEquals("IF301", tugasList.first().mataKuliah.kodeMatkul)

      dbReopened.close()
      context.deleteDatabase(dbName)
    }
  }
}
