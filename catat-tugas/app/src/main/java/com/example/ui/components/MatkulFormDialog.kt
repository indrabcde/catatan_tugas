package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.data.MataKuliahEntity
import com.example.ui.theme.CatatTugasTheme
import com.example.ui.theme.MatkulTagColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatkulFormSheet(
  initialMatkul: MataKuliahEntity?,
  onDismiss: () -> Unit,
  onSave: (kode: String, nama: String, dosen: String, warnaIndex: Int) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var kode by remember(initialMatkul) { mutableStateOf(initialMatkul?.kodeMatkul ?: "") }
  var nama by remember(initialMatkul) { mutableStateOf(initialMatkul?.namaMatkul ?: "") }
  var dosen by remember(initialMatkul) { mutableStateOf(initialMatkul?.dosen ?: "") }
  var warnaIndex by remember(initialMatkul) { mutableIntStateOf(initialMatkul?.warnaIndex ?: 0) }
  var namaError by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth().padding(horizontal = 24.dp).navigationBarsPadding().padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = if (initialMatkul == null) "Tambah Mata Kuliah" else "Edit Mata Kuliah",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )

      OutlinedTextField(
        value = nama,
        onValueChange = {
          nama = it
          if (it.isNotBlank()) namaError = false
        },
        label = { Text("Nama Mata Kuliah *") },
        placeholder = { Text("Contoh: Pemrograman Mobile") },
        isError = namaError,
        supportingText =
          if (namaError) {
            { Text("Nama mata kuliah wajib diisi") }
          } else null,
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Next,
          ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("input_nama_matkul"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = kode,
          onValueChange = { kode = it },
          label = { Text("Kode") },
          placeholder = { Text("IF301") },
          singleLine = true,
          keyboardOptions =
            KeyboardOptions(
              capitalization = KeyboardCapitalization.Characters,
              imeAction = ImeAction.Next,
            ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(0.4f).testTag("input_kode_matkul"),
        )

        OutlinedTextField(
          value = dosen,
          onValueChange = { dosen = it },
          label = { Text("Dosen Pengampu") },
          placeholder = { Text("Opsional") },
          singleLine = true,
          keyboardOptions =
            KeyboardOptions(
              capitalization = KeyboardCapitalization.Words,
              imeAction = ImeAction.Done,
            ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(0.6f).testTag("input_dosen_matkul"),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Warna Label",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          MatkulTagColors.forEachIndexed { index, color ->
            val selected = warnaIndex == index
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(color)
                  .then(
                    if (selected) {
                      Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                    } else {
                      Modifier
                    }
                  )
                  .clickable { warnaIndex = index }
                  .testTag("pilih_warna_$index"),
              contentAlignment = Alignment.Center,
            ) {
              if (selected) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = "Warna dipilih",
                  tint = Color.White,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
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
          modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_batal_matkul"),
        ) {
          Text("Batal")
        }
        Button(
          onClick = {
            if (nama.isBlank()) {
              namaError = true
            } else {
              onSave(kode, nama, dosen, warnaIndex)
            }
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_simpan_matkul"),
        ) {
          Text("Simpan")
        }
      }
    }
  }
}

@Preview(showBackground = true, name = "Form Sheet Matkul - Tambah")
@Composable
private fun MatkulFormSheetPreview() {
  CatatTugasTheme {
    MatkulFormSheet(
      initialMatkul = null,
      onDismiss = {},
      onSave = { _, _, _, _ -> },
    )
  }
}
