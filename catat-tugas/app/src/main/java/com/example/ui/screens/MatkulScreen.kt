package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MataKuliahEntity
import com.example.data.MatkulDenganJumlahTugas
import com.example.ui.theme.CatatTugasTheme
import com.example.ui.theme.MatkulTagColors

@Composable
fun MatkulScreen(
  daftarMatkul: List<MatkulDenganJumlahTugas>,
  onEditMatkul: (MataKuliahEntity) -> Unit,
  onDeleteMatkul: (MataKuliahEntity) -> Unit,
  onTambahMatkulClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var matkulToDelete by remember { mutableStateOf<MatkulDenganJumlahTugas?>(null) }

  matkulToDelete?.let { target ->
    val warningExtra =
      if (target.jumlahTugas > 0) {
        " Semua ${target.jumlahTugas} tugas yang terhubung juga akan ikut terhapus."
      } else ""
    AlertDialog(
      onDismissRequest = { matkulToDelete = null },
      title = { Text("Hapus Mata Kuliah?") },
      text = { Text("Mata kuliah \"${target.mataKuliah.namaMatkul}\" akan dihapus.$warningExtra") },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteMatkul(target.mataKuliah)
            matkulToDelete = null
          },
          modifier = Modifier.testTag("btn_konfirmasi_hapus_matkul"),
        ) {
          Text("Hapus", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { matkulToDelete = null }) { Text("Batal") }
      },
    )
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (daftarMatkul.isEmpty()) {
        item {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(24.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
              modifier = Modifier.size(72.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Outlined.Book,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(34.dp),
                )
              }
            }
            Text(
              text = stringResource(R.string.empty_matkul_title),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = stringResource(R.string.empty_matkul_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
              onClick = onTambahMatkulClick,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_empty_tambah_matkul"),
            ) {
              Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text(stringResource(R.string.btn_tambah_matkul))
            }
          }
        }
      } else {
        items(
          items = daftarMatkul,
          key = { it.mataKuliah.idMatkul },
        ) { item ->
          MatkulCard(
            item = item,
            onEdit = { onEditMatkul(item.mataKuliah) },
            onDelete = { matkulToDelete = item },
          )
        }
      }
    }
  }
}

@Composable
private fun MatkulCard(
  item: MatkulDenganJumlahTugas,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val matkul = item.mataKuliah
  val tagColor = MatkulTagColors[matkul.warnaIndex.mod(MatkulTagColors.size)]

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(18.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = 1.dp,
          color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
          shape = RoundedCornerShape(18.dp),
        )
        .clickable(onClick = onEdit)
        .testTag("matkul_card_${matkul.idMatkul}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.width(6.dp).height(52.dp).clip(RoundedCornerShape(3.dp)).background(tagColor),
      )

      Spacer(modifier = Modifier.width(14.dp))

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (matkul.kodeMatkul.isNotBlank()) {
            Surface(
              color = tagColor.copy(alpha = 0.14f),
              shape = RoundedCornerShape(6.dp),
            ) {
              Text(
                text = matkul.kodeMatkul,
                style = MaterialTheme.typography.labelMedium,
                color = tagColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
          }
          Text(
            text = "${item.jumlahTugas} tugas (${item.jumlahBelum} belum)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Text(
          text = matkul.namaMatkul,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )

        if (matkul.dosen.isNotBlank()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.PersonOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = matkul.dosen,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      IconButton(
        onClick = onEdit,
        modifier = Modifier.testTag("btn_edit_matkul_${matkul.idMatkul}"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Edit,
          contentDescription = stringResource(R.string.cd_edit),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      IconButton(
        onClick = onDelete,
        modifier = Modifier.testTag("btn_hapus_matkul_${matkul.idMatkul}"),
      ) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = stringResource(R.string.cd_hapus),
          tint = MaterialTheme.colorScheme.error,
        )
      }
    }
  }
}

@Preview(showBackground = true, name = "Matkul Screen - Ada Data")
@Composable
private fun MatkulScreenPreview() {
  val sampleList =
    listOf(
      MatkulDenganJumlahTugas(
        mataKuliah =
          MataKuliahEntity(
            idMatkul = 1,
            kodeMatkul = "IF301",
            namaMatkul = "Pemrograman Mobile",
            dosen = "Dr. Budi",
            warnaIndex = 0,
          ),
        jumlahTugas = 3,
        jumlahBelum = 1,
      ),
      MatkulDenganJumlahTugas(
        mataKuliah =
          MataKuliahEntity(
            idMatkul = 2,
            kodeMatkul = "IF202",
            namaMatkul = "Basis Data",
            dosen = "Prof. Ani",
            warnaIndex = 1,
          ),
        jumlahTugas = 2,
        jumlahBelum = 0,
      ),
    )
  CatatTugasTheme {
    MatkulScreen(
      daftarMatkul = sampleList,
      onEditMatkul = {},
      onDeleteMatkul = {},
      onTambahMatkulClick = {},
    )
  }
}

@Preview(showBackground = true, name = "Matkul Screen - Kosong")
@Composable
private fun MatkulScreenEmptyPreview() {
  CatatTugasTheme {
    MatkulScreen(
      daftarMatkul = emptyList(),
      onEditMatkul = {},
      onDeleteMatkul = {},
      onTambahMatkulClick = {},
    )
  }
}
