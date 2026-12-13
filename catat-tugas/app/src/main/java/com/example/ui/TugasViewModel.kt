package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.MataKuliahEntity
import com.example.data.MatkulDenganJumlahTugas
import com.example.data.TugasDenganMatkul
import com.example.data.TugasKuliahEntity
import com.example.data.TugasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
  TUGAS,
  MATKUL,
}

enum class FilterStatus {
  SEMUA,
  BELUM,
  SELESAI,
}

data class TugasUiState(
  val daftarTugas: List<TugasDenganMatkul> = emptyList(),
  val daftarTugasTampil: List<TugasDenganMatkul> = emptyList(),
  val daftarMatkul: List<MatkulDenganJumlahTugas> = emptyList(),
  val filterStatus: FilterStatus = FilterStatus.SEMUA,
  val filterMatkulId: Int? = null,
  val totalTugas: Int = 0,
  val totalSelesai: Int = 0,
  val isLoading: Boolean = true,
)

class TugasViewModel(private val repository: TugasRepository) : ViewModel() {

  private val _filterStatus = MutableStateFlow(FilterStatus.SEMUA)
  private val _filterMatkulId = MutableStateFlow<Int?>(null)

  val uiState: StateFlow<TugasUiState> =
    combine(
        repository.semuaTugas,
        repository.semuaMatkulDenganJumlah,
        _filterStatus,
        _filterMatkulId,
      ) { tugasList, matkulList, statusFilter, matkulIdFilter ->
        val filtered =
          tugasList.filter { item ->
            val matchStatus =
              when (statusFilter) {
                FilterStatus.SEMUA -> true
                FilterStatus.BELUM -> !item.tugas.statusSelesai
                FilterStatus.SELESAI -> item.tugas.statusSelesai
              }
            val matchMatkul = matkulIdFilter == null || item.tugas.idMatkul == matkulIdFilter
            matchStatus && matchMatkul
          }
        TugasUiState(
          daftarTugas = tugasList,
          daftarTugasTampil = filtered,
          daftarMatkul = matkulList,
          filterStatus = statusFilter,
          filterMatkulId = matkulIdFilter,
          totalTugas = tugasList.size,
          totalSelesai = tugasList.count { it.tugas.statusSelesai },
          isLoading = false,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TugasUiState(),
      )

  fun setFilterStatus(status: FilterStatus) {
    _filterStatus.value = status
  }

  fun setFilterMatkul(idMatkul: Int?) {
    _filterMatkulId.value = if (_filterMatkulId.value == idMatkul) null else idMatkul
  }

  fun simpanMatkul(
    idMatkul: Int?,
    kodeMatkul: String,
    namaMatkul: String,
    dosen: String,
    warnaIndex: Int,
    onSaved: ((Int) -> Unit)? = null,
  ) {
    viewModelScope.launch {
      val cleanKode = kodeMatkul.trim()
      val cleanNama = namaMatkul.trim()
      val cleanDosen = dosen.trim()
      if (idMatkul == null) {
        val newId =
          repository.tambahMatkul(
            MataKuliahEntity(
              kodeMatkul = cleanKode,
              namaMatkul = cleanNama,
              dosen = cleanDosen,
              warnaIndex = warnaIndex,
            )
          )
        onSaved?.invoke(newId.toInt())
      } else {
        repository.ubahMatkul(
          MataKuliahEntity(
            idMatkul = idMatkul,
            kodeMatkul = cleanKode,
            namaMatkul = cleanNama,
            dosen = cleanDosen,
            warnaIndex = warnaIndex,
          )
        )
        onSaved?.invoke(idMatkul)
      }
    }
  }

  fun hapusMatkul(matkul: MataKuliahEntity) {
    viewModelScope.launch {
      if (_filterMatkulId.value == matkul.idMatkul) {
        _filterMatkulId.value = null
      }
      repository.hapusMatkul(matkul)
    }
  }

  fun simpanTugas(
    existing: TugasKuliahEntity?,
    idMatkul: Int,
    judulTugas: String,
    deskripsi: String,
    tenggatWaktu: String,
    prioritas: String,
  ) {
    viewModelScope.launch {
      if (existing == null) {
        repository.tambahTugas(
          TugasKuliahEntity(
            idMatkul = idMatkul,
            judulTugas = judulTugas.trim(),
            deskripsi = deskripsi.trim(),
            tenggatWaktu = tenggatWaktu.trim(),
            prioritas = prioritas,
          )
        )
      } else {
        repository.ubahTugas(
          existing.copy(
            idMatkul = idMatkul,
            judulTugas = judulTugas.trim(),
            deskripsi = deskripsi.trim(),
            tenggatWaktu = tenggatWaktu.trim(),
            prioritas = prioritas,
          )
        )
      }
    }
  }

  fun toggleStatusSelesai(tugas: TugasKuliahEntity) {
    viewModelScope.launch {
      repository.ubahStatusSelesai(tugas.idTugas, !tugas.statusSelesai)
    }
  }

  fun hapusTugas(tugas: TugasKuliahEntity) {
    viewModelScope.launch { repository.hapusTugas(tugas) }
  }
}

class TugasViewModelFactory(private val repository: TugasRepository) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    if (modelClass.isAssignableFrom(TugasViewModel::class.java)) {
      return TugasViewModel(repository) as T
    }
    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
  }
}
