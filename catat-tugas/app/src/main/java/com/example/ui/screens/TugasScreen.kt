package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MataKuliahEntity
import com.example.data.MatkulDenganJumlahTugas
import com.example.data.TugasDenganMatkul
import com.example.data.TugasKuliahEntity
import com.example.ui.FilterStatus
import com.example.ui.TugasUiState
import com.example.ui.theme.CatatTugasTheme
import com.example.ui.theme.MatkulTagColors

@Composable
fun TugasScreen(
  uiState: TugasUiState,
  onSelectStatusFilter: (FilterStatus) -> Unit,
  onSelectMatkulFilter: (Int?) -> Unit,
  onToggleSelesai: (TugasKuliahEntity) -> Unit,
  onEditTugas: (TugasKuliahEntity) -> Unit,
  onDeleteTugas: (TugasKuliahEntity) -> Unit,
  onTambahTugasClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var tugasToDelete by remember { mutableStateOf<TugasKuliahEntity?>(null) }

  tugasToDelete?.let { target ->
    AlertDialog(
      onDismissRequest = { tugasToDelete = null },
      title = { Text("Hapus Tugas?") },
      text = { Text("Tugas \"${target.judulTugas}\" akan dihapus permanen dari database.") },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteTugas(target)
            tugasToDelete = null
          },
          modifier = Modifier.testTag("btn_konfirmasi_hapus_tugas"),
        ) {
          Text("Hapus", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { tugasToDelete = null }) { Text("Batal") }
      },
    )
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        RingkasanProgressCard(
          totalTugas = uiState.totalTugas,
          totalSelesai = uiState.totalSelesai,
        )
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = uiState.filterStatus == FilterStatus.SEMUA,
              onClick = { onSelectStatusFilter(FilterStatus.SEMUA) },
              label = { Text(stringResource(R.string.filter_semua)) },
              modifier = Modifier.testTag("filter_semua"),
            )
            FilterChip(
              selected = uiState.filterStatus == FilterStatus.BELUM,
              onClick = { onSelectStatusFilter(FilterStatus.BELUM) },
              label = { Text(stringResource(R.string.filter_belum)) },
              modifier = Modifier.testTag("filter_belum"),
            )
            FilterChip(
              selected = uiState.filterStatus == FilterStatus.SELESAI,
              onClick = { onSelectStatusFilter(FilterStatus.SELESAI) },
              label = { Text(stringResource(R.string.filter_selesai)) },
              modifier = Modifier.testTag("filter_selesai"),
            )
          }

          if (uiState.daftarMatkul.isNotEmpty()) {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              uiState.daftarMatkul.forEach { item ->
                val matkul = item.mataKuliah
                val selected = uiState.filterMatkulId == matkul.idMatkul
                FilterChip(
                  selected = selected,
                  onClick = { onSelectMatkulFilter(matkul.idMatkul) },
                  label = { Text(matkul.namaMatkul) },
                  modifier = Modifier.testTag("filter_matkul_${matkul.idMatkul}"),
                )
              }
            }
          }
        }
      }

      if (uiState.daftarTugasTampil.isEmpty()) {
        item {
          EmptyTugasState(
            isFiltered = uiState.totalTugas > 0,
            onTambahTugasClick = onTambahTugasClick,
          )
        }
      } else {
        items(
          items = uiState.daftarTugasTampil,
          key = { it.tugas.idTugas },
        ) { item ->
          TugasCard(
            item = item,
            onToggleSelesai = { onToggleSelesai(item.tugas) },
            onEdit = { onEditTugas(item.tugas) },
            onDelete = { tugasToDelete = item.tugas },
          )
        }
      }
    }
  }
}

@Composable
private fun RingkasanProgressCard(totalTugas: Int, totalSelesai: Int) {
  val belum = (totalTugas - totalSelesai).coerceAtLeast(0)
  val progress = if (totalTugas == 0) 0f else totalSelesai.toFloat() / totalTugas.toFloat()

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    shape = RoundedCornerShape(20.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text =
              if (totalTugas == 0) "Siap mencatat tugas"
              else if (belum == 0) "Semua tugas selesai!"
              else "$belum tugas menanti",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Text(
            text = "$totalSelesai dari $totalTugas tugas terselesaikan",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
          )
        }
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
          Text(
            text = "${(progress * 100).toInt()}%",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }

      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f),
        strokeCap = StrokeCap.Round,
      )
    }
  }
}

@Composable
private fun TugasCard(
  item: TugasDenganMatkul,
  onToggleSelesai: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val tugas = item.tugas
  val matkul = item.mataKuliah
  val tagColor = MatkulTagColors[matkul.warnaIndex.mod(MatkulTagColors.size)]
  val checkBg by
    animateColorAsState(
      targetValue =
        if (tugas.statusSelesai) MaterialTheme.colorScheme.primary else Color.Transparent,
      label = "checkBg",
    )

  Card(
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (tugas.statusSelesai) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
          else MaterialTheme.colorScheme.surface
      ),
    shape = RoundedCornerShape(18.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = if (tugas.statusSelesai) 0.dp else 1.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = 1.dp,
          color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
          shape = RoundedCornerShape(18.dp),
        )
        .clickable(onClick = onEdit)
        .testTag("tugas_card_${tugas.idTugas}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clickable(onClick = onToggleSelesai)
            .testTag("checkbox_tugas_${tugas.idTugas}"),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier.size(26.dp)
              .clip(CircleShape)
              .background(checkBg)
              .border(
                width = 2.dp,
                color =
                  if (tugas.statusSelesai) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outline,
                shape = CircleShape,
              ),
          contentAlignment = Alignment.Center,
        ) {
          if (tugas.statusSelesai) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = "Tugas selesai",
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.width(6.dp))

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = tagColor.copy(alpha = 0.14f),
            shape = RoundedCornerShape(8.dp),
          ) {
            val matkulText =
              if (matkul.kodeMatkul.isNotBlank()) "${matkul.kodeMatkul} • ${matkul.namaMatkul}"
              else matkul.namaMatkul
            Text(
              text = matkulText,
              style = MaterialTheme.typography.labelMedium,
              color = tagColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }

          PriorityBadge(prioritas = tugas.prioritas)
        }

        Text(
          text = tugas.judulTugas,
          style = MaterialTheme.typography.titleMedium,
          color =
            if (tugas.statusSelesai) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSurface,
          textDecoration = if (tugas.statusSelesai) TextDecoration.LineThrough else null,
        )

        if (tugas.deskripsi.isNotBlank()) {
          Text(
            text = tugas.deskripsi,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }

        if (tugas.tenggatWaktu.isNotBlank()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Schedule,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = "Tenggat: ${tugas.tenggatWaktu}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
        }
      }

      Column(horizontalAlignment = Alignment.End) {
        IconButton(
          onClick = onEdit,
          modifier = Modifier.testTag("btn_edit_tugas_${tugas.idTugas}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = stringResource(R.string.cd_edit),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onDelete,
          modifier = Modifier.testTag("btn_hapus_tugas_${tugas.idTugas}"),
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
}

@Composable
private fun PriorityBadge(prioritas: String) {
  val (bg, fg) =
    when (prioritas) {
      "Tinggi" ->
        MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
      "Sedang" ->
        MaterialTheme.colorScheme.secondaryContainer to
          MaterialTheme.colorScheme.onSecondaryContainer
      else ->
        MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
    }
  Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
    Text(
      text = prioritas,
      style = MaterialTheme.typography.labelMedium,
      color = fg,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
private fun EmptyTugasState(isFiltered: Boolean, onTambahTugasClick: () -> Unit) {
  Column(
    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_empty_tasks),
      contentDescription = stringResource(R.string.cd_ilustrasi_kosong),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxWidth(0.78f).height(180.dp).clip(RoundedCornerShape(20.dp)),
    )
    Text(
      text =
        if (isFiltered) "Tidak ada tugas pada filter ini"
        else stringResource(R.string.empty_tugas_title),
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
    )
    Text(
      text =
        if (isFiltered) "Coba ubah filter status atau mata kuliah."
        else stringResource(R.string.empty_tugas_subtitle),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (!isFiltered) {
      Button(
        onClick = onTambahTugasClick,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_empty_tambah_tugas"),
      ) {
        Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text(stringResource(R.string.btn_tambah_tugas))
      }
    }
  }
}

@Preview(showBackground = true, name = "Tugas Screen - Ada Data")
@Composable
private fun TugasScreenPreview() {
  val sampleMatkul =
    MataKuliahEntity(
      idMatkul = 1,
      kodeMatkul = "IF301",
      namaMatkul = "Pemrograman Mobile",
      dosen = "Dr. Budi",
      warnaIndex = 0,
    )
  val sampleTugas =
    listOf(
      TugasDenganMatkul(
        tugas =
          TugasKuliahEntity(
            idTugas = 1,
            idMatkul = 1,
            judulTugas = "Laporan Praktikum Modul 3",
            deskripsi = "Kerjakan modul 3 dan buat ringkasan format PDF",
            tenggatWaktu = "25 Des 2024",
            prioritas = "Tinggi",
            statusSelesai = false,
          ),
        mataKuliah = sampleMatkul,
      ),
      TugasDenganMatkul(
        tugas =
          TugasKuliahEntity(
            idTugas = 2,
            idMatkul = 1,
            judulTugas = "Kuis 1 Basis Data",
            deskripsi = "Kuis online di LMS",
            tenggatWaktu = "28 Des 2024",
            prioritas = "Sedang",
            statusSelesai = true,
          ),
        mataKuliah = sampleMatkul,
      ),
    )
  val uiState =
    TugasUiState(
      daftarTugasTampil = sampleTugas,
      daftarMatkul =
        listOf(MatkulDenganJumlahTugas(sampleMatkul, jumlahTugas = 2, jumlahBelum = 1)),
      totalTugas = 2,
      totalSelesai = 1,
      filterStatus = FilterStatus.SEMUA,
    )
  CatatTugasTheme {
    TugasScreen(
      uiState = uiState,
      onSelectStatusFilter = {},
      onSelectMatkulFilter = {},
      onToggleSelesai = {},
      onEditTugas = {},
      onDeleteTugas = {},
      onTambahTugasClick = {},
    )
  }
}

@Preview(showBackground = true, name = "Tugas Screen - Kosong")
@Composable
private fun TugasScreenEmptyPreview() {
  val uiState =
    TugasUiState(
      daftarTugasTampil = emptyList(),
      daftarMatkul = emptyList(),
      totalTugas = 0,
      totalSelesai = 0,
      filterStatus = FilterStatus.SEMUA,
    )
  CatatTugasTheme {
    TugasScreen(
      uiState = uiState,
      onSelectStatusFilter = {},
      onSelectMatkulFilter = {},
      onToggleSelesai = {},
      onEditTugas = {},
      onDeleteTugas = {},
      onTambahTugasClick = {},
    )
  }
}
