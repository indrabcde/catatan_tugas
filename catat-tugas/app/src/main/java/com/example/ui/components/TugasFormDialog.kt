package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.data.MataKuliahEntity
import com.example.data.TugasKuliahEntity
import com.example.ui.theme.CatatTugasTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val PRIORITAS_OPTIONS = listOf("Tinggi", "Sedang", "Rendah")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TugasFormSheet(
  initialTugas: TugasKuliahEntity?,
  daftarMatkul: List<MataKuliahEntity>,
  newlyCreatedMatkulId: Int? = null,
  onDismiss: () -> Unit,
  onRequestAddMatkul: () -> Unit,
  onSave: (idMatkul: Int, judul: String, deskripsi: String, tenggat: String, prioritas: String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedMatkulId by
    remember(initialTugas) {
      mutableStateOf(initialTugas?.idMatkul ?: daftarMatkul.firstOrNull()?.idMatkul)
    }
  androidx.compose.runtime.LaunchedEffect(newlyCreatedMatkulId, daftarMatkul) {
    if (newlyCreatedMatkulId != null && daftarMatkul.any { it.idMatkul == newlyCreatedMatkulId }) {
      selectedMatkulId = newlyCreatedMatkulId
    } else if (selectedMatkulId == null || daftarMatkul.none { it.idMatkul == selectedMatkulId }) {
      selectedMatkulId = daftarMatkul.firstOrNull()?.idMatkul
    }
  }
  var judul by remember(initialTugas) { mutableStateOf(initialTugas?.judulTugas ?: "") }
  var deskripsi by remember(initialTugas) { mutableStateOf(initialTugas?.deskripsi ?: "") }
  var tenggat by remember(initialTugas) { mutableStateOf(initialTugas?.tenggatWaktu ?: "") }
  var prioritas by remember(initialTugas) { mutableStateOf(initialTugas?.prioritas ?: "Sedang") }

  var judulError by remember { mutableStateOf(false) }
  var matkulError by remember { mutableStateOf(false) }
  var showDatePicker by remember { mutableStateOf(false) }

  if (showDatePicker) {
    val datePickerState = rememberDatePickerState()
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { millis ->
              val formatter =
                SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).apply {
                  timeZone = TimeZone.getTimeZone("UTC")
                }
              tenggat = formatter.format(Date(millis))
            }
            showDatePicker = false
          }
        ) {
          Text("Pilih")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp)
          .navigationBarsPadding()
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = if (initialTugas == null) "Tambah Tugas Kuliah" else "Edit Tugas Kuliah",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Mata Kuliah *",
            style = MaterialTheme.typography.labelLarge,
            color =
              if (matkulError) MaterialTheme.colorScheme.error
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
          TextButton(
            onClick = onRequestAddMatkul,
            modifier = Modifier.testTag("btn_quick_add_matkul"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Text(" Tambah Matkul", style = MaterialTheme.typography.labelMedium)
          }
        }

        if (daftarMatkul.isEmpty()) {
          OutlinedButton(
            onClick = onRequestAddMatkul,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
          ) {
            Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
            Text(" Buat Mata Kuliah Terlebih Dahulu")
          }
        } else {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            daftarMatkul.forEach { matkul ->
              val isSelected = selectedMatkulId == matkul.idMatkul
              val label =
                if (matkul.kodeMatkul.isNotBlank()) "${matkul.kodeMatkul} • ${matkul.namaMatkul}"
                else matkul.namaMatkul
              FilterChip(
                selected = isSelected,
                onClick = {
                  selectedMatkulId = matkul.idMatkul
                  matkulError = false
                },
                label = { Text(label) },
                modifier = Modifier.testTag("chip_matkul_${matkul.idMatkul}"),
              )
            }
          }
        }
        if (matkulError) {
          Text(
            text = "Pilih mata kuliah terlebih dahulu",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }

      OutlinedTextField(
        value = judul,
        onValueChange = {
          judul = it
          if (it.isNotBlank()) judulError = false
        },
        label = { Text("Judul Tugas *") },
        placeholder = { Text("Contoh: Laporan Praktikum Modul 3") },
        isError = judulError,
        supportingText =
          if (judulError) {
            { Text("Judul tugas wajib diisi") }
          } else null,
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Next,
          ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("input_judul_tugas"),
      )

      OutlinedTextField(
        value = deskripsi,
        onValueChange = { deskripsi = it },
        label = { Text("Catatan / Deskripsi") },
        placeholder = { Text("Detail pengerjaan, format file, atau link pengumpulan") },
        minLines = 2,
        maxLines = 4,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("input_deskripsi_tugas"),
      )

      OutlinedTextField(
        value = tenggat,
        onValueChange = { tenggat = it },
        label = { Text("Tenggat Waktu") },
        placeholder = { Text("Pilih tanggal atau ketik (misal: Senin, 18 Des)") },
        singleLine = true,
        trailingIcon = {
          IconButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.testTag("btn_date_picker"),
          ) {
            Icon(
              imageVector = Icons.Rounded.CalendarToday,
              contentDescription = "Pilih tanggal tenggat",
            )
          }
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("input_tenggat_tugas"),
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Prioritas",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          PRIORITAS_OPTIONS.forEach { option ->
            FilterChip(
              selected = prioritas == option,
              onClick = { prioritas = option },
              label = { Text(option) },
              modifier = Modifier.testTag("chip_prioritas_${option.lowercase()}"),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
      ) {
        TextButton(
          onClick = onDismiss,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_batal_tugas"),
        ) {
          Text("Batal")
        }
        Button(
          onClick = {
            val matkulId = selectedMatkulId
            var valid = true
            if (matkulId == null) {
              matkulError = true
              valid = false
            }
            if (judul.isBlank()) {
              judulError = true
              valid = false
            }
            if (valid && matkulId != null) {
              onSave(matkulId, judul, deskripsi, tenggat, prioritas)
            }
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_simpan_tugas"),
        ) {
          Text("Simpan")
        }
      }
    }
  }
}

@Preview(showBackground = true, name = "Form Sheet Tugas - Tambah")
@Composable
private fun TugasFormSheetPreview() {
  val sampleMatkul =
    listOf(
      MataKuliahEntity(
        idMatkul = 1,
        kodeMatkul = "IF301",
        namaMatkul = "Pemrograman Mobile",
        dosen = "Dr. Budi",
        warnaIndex = 0,
      ),
      MataKuliahEntity(
        idMatkul = 2,
        kodeMatkul = "IF202",
        namaMatkul = "Basis Data",
        dosen = "Prof. Ani",
        warnaIndex = 1,
      ),
    )
  CatatTugasTheme {
    TugasFormSheet(
      initialTugas = null,
      daftarMatkul = sampleMatkul,
      onDismiss = {},
      onRequestAddMatkul = {},
      onSave = { _, _, _, _, _ -> },
    )
  }
}
