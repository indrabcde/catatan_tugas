package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MataKuliahEntity
import com.example.data.MatkulDenganJumlahTugas
import com.example.data.TugasDatabase
import com.example.data.TugasDenganMatkul
import com.example.data.TugasKuliahEntity
import com.example.data.TugasRepository
import com.example.ui.AppTab
import com.example.ui.FilterStatus
import com.example.ui.TugasUiState
import com.example.ui.TugasViewModel
import com.example.ui.TugasViewModelFactory
import com.example.ui.components.MatkulFormSheet
import com.example.ui.components.TugasFormSheet
import com.example.ui.screens.MatkulScreen
import com.example.ui.screens.TugasScreen
import com.example.ui.theme.CatatTugasTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val database = TugasDatabase.getInstance(applicationContext)
    val repository = TugasRepository(database.mataKuliahDao(), database.tugasKuliahDao())

    setContent {
      CatatTugasTheme {
        val viewModel: TugasViewModel = viewModel(factory = TugasViewModelFactory(repository))
        CatatTugasApp(viewModel = viewModel)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatTugasApp(viewModel: TugasViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var currentTab by remember { mutableStateOf(AppTab.TUGAS) }

  var showTugasSheet by remember { mutableStateOf(false) }
  var editingTugas by remember { mutableStateOf<TugasKuliahEntity?>(null) }

  var showMatkulSheet by remember { mutableStateOf(false) }
  var editingMatkul by remember { mutableStateOf<MataKuliahEntity?>(null) }
  var newlyCreatedMatkulId by remember { mutableStateOf<Int?>(null) }

  BackHandler(enabled = currentTab != AppTab.TUGAS) { currentTab = AppTab.TUGAS }

  if (showTugasSheet) {
    TugasFormSheet(
      initialTugas = editingTugas,
      daftarMatkul = uiState.daftarMatkul.map { it.mataKuliah },
      newlyCreatedMatkulId = newlyCreatedMatkulId,
      onDismiss = {
        showTugasSheet = false
        editingTugas = null
        newlyCreatedMatkulId = null
      },
      onRequestAddMatkul = {
        editingMatkul = null
        showMatkulSheet = true
      },
      onSave = { idMatkul, judul, deskripsi, tenggat, prioritas ->
        viewModel.simpanTugas(
          existing = editingTugas,
          idMatkul = idMatkul,
          judulTugas = judul,
          deskripsi = deskripsi,
          tenggatWaktu = tenggat,
          prioritas = prioritas,
        )
        showTugasSheet = false
        editingTugas = null
        newlyCreatedMatkulId = null
      },
    )
  }

  if (showMatkulSheet) {
    MatkulFormSheet(
      initialMatkul = editingMatkul,
      onDismiss = {
        showMatkulSheet = false
        editingMatkul = null
      },
      onSave = { kode, nama, dosen, warnaIndex ->
        viewModel.simpanMatkul(
          idMatkul = editingMatkul?.idMatkul,
          kodeMatkul = kode,
          namaMatkul = nama,
          dosen = dosen,
          warnaIndex = warnaIndex,
          onSaved = { savedId -> newlyCreatedMatkulId = savedId },
        )
        showMatkulSheet = false
        editingMatkul = null
      },
    )
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = this.maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useNavRail) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          Spacer(modifier = Modifier.weight(0.1f))
          NavigationRailItem(
            selected = currentTab == AppTab.TUGAS,
            onClick = { currentTab = AppTab.TUGAS },
            icon = {
              Icon(
                imageVector =
                  if (currentTab == AppTab.TUGAS) Icons.AutoMirrored.Filled.Assignment
                  else Icons.AutoMirrored.Outlined.Assignment,
                contentDescription = stringResource(R.string.tab_tugas),
              )
            },
            label = { Text(stringResource(R.string.tab_tugas)) },
            modifier = Modifier.testTag("nav_tab_tugas"),
          )
          NavigationRailItem(
            selected = currentTab == AppTab.MATKUL,
            onClick = { currentTab = AppTab.MATKUL },
            icon = {
              Icon(
                imageVector =
                  if (currentTab == AppTab.MATKUL) Icons.Filled.Book else Icons.Outlined.Book,
                contentDescription = stringResource(R.string.tab_matkul),
              )
            },
            label = { Text(stringResource(R.string.tab_matkul)) },
            modifier = Modifier.testTag("nav_tab_matkul"),
          )
          Spacer(modifier = Modifier.weight(1f))
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
          TopAppBar(
            title = {
              Text(
                text =
                  if (currentTab == AppTab.TUGAS) stringResource(R.string.app_name)
                  else stringResource(R.string.tab_matkul),
                style = MaterialTheme.typography.headlineMedium,
              )
            },
            colors =
              TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                titleContentColor = MaterialTheme.colorScheme.onBackground,
              ),
          )
        },
        bottomBar = {
          if (!useNavRail) {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
              NavigationBarItem(
                selected = currentTab == AppTab.TUGAS,
                onClick = { currentTab = AppTab.TUGAS },
                icon = {
                  Icon(
                    imageVector =
                      if (currentTab == AppTab.TUGAS) Icons.AutoMirrored.Filled.Assignment
                      else Icons.AutoMirrored.Outlined.Assignment,
                    contentDescription = stringResource(R.string.tab_tugas),
                  )
                },
                label = { Text(stringResource(R.string.tab_tugas)) },
                modifier = Modifier.testTag("nav_tab_tugas"),
              )
              NavigationBarItem(
                selected = currentTab == AppTab.MATKUL,
                onClick = { currentTab = AppTab.MATKUL },
                icon = {
                  Icon(
                    imageVector =
                      if (currentTab == AppTab.MATKUL) Icons.Filled.Book else Icons.Outlined.Book,
                    contentDescription = stringResource(R.string.tab_matkul),
                  )
                },
                label = { Text(stringResource(R.string.tab_matkul)) },
                modifier = Modifier.testTag("nav_tab_matkul"),
              )
            }
          }
        },
        floatingActionButton = {
          if (currentTab == AppTab.TUGAS) {
            ExtendedFloatingActionButton(
              onClick = {
                editingTugas = null
                showTugasSheet = true
              },
              icon = { Icon(imageVector = Icons.Rounded.Add, contentDescription = null) },
              text = { Text(stringResource(R.string.btn_tambah_tugas)) },
              shape = RoundedCornerShape(16.dp),
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.testTag("fab_tambah_tugas"),
            )
          } else {
            ExtendedFloatingActionButton(
              onClick = {
                editingMatkul = null
                showMatkulSheet = true
              },
              icon = { Icon(imageVector = Icons.Rounded.Add, contentDescription = null) },
              text = { Text("Matkul Baru") },
              shape = RoundedCornerShape(16.dp),
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.testTag("fab_tambah_matkul"),
            )
          }
        },
      ) { innerPadding ->
        when (currentTab) {
          AppTab.TUGAS ->
            TugasScreen(
              uiState = uiState,
              onSelectStatusFilter = viewModel::setFilterStatus,
              onSelectMatkulFilter = viewModel::setFilterMatkul,
              onToggleSelesai = viewModel::toggleStatusSelesai,
              onEditTugas = { tugas ->
                editingTugas = tugas
                showTugasSheet = true
              },
              onDeleteTugas = viewModel::hapusTugas,
              onTambahTugasClick = {
                editingTugas = null
                showTugasSheet = true
              },
              modifier = Modifier.padding(innerPadding),
            )

          AppTab.MATKUL ->
            MatkulScreen(
              daftarMatkul = uiState.daftarMatkul,
              onEditMatkul = { matkul ->
                editingMatkul = matkul
                showMatkulSheet = true
              },
              onDeleteMatkul = viewModel::hapusMatkul,
              onTambahMatkulClick = {
                editingMatkul = null
                showMatkulSheet = true
              },
              modifier = Modifier.padding(innerPadding),
            )
        }
      }
    }
  }
}

@Preview(showBackground = true, name = "App Preview - Phone")
@Preview(showBackground = true, name = "App Preview - Tablet", device = "spec:width=1280dp,height=800dp")
@Composable
private fun CatatTugasAppPreview() {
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
            deskripsi = "Kerjakan modul 3",
            tenggatWaktu = "25 Des 2024",
            prioritas = "Tinggi",
            statusSelesai = false,
          ),
        mataKuliah = sampleMatkul,
      ),
    )
  val uiState =
    TugasUiState(
      daftarTugasTampil = sampleTugas,
      daftarMatkul =
        listOf(MatkulDenganJumlahTugas(sampleMatkul, jumlahTugas = 1, jumlahBelum = 1)),
      totalTugas = 1,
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
