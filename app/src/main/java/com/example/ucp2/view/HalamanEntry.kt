package com.example.ucp2.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.R
import com.example.ucp2.modeldata.DataStatus
import com.example.ucp2.uicontroller.route.DestinasiEntry
import com.example.ucp2.viewmodel.DetailHewan
import com.example.ucp2.viewmodel.EntryViewModel
import com.example.ucp2.viewmodel.PenyediaViewModel
import com.example.ucp2.viewmodel.UIStateHewan
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Halaman tambah hewan
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryHewanScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            HewanTopAppBar(
                title = stringResource(DestinasiEntry.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        EntryHewanBody(
            uiStateHewan = viewModel.uiStateHewan,
            onHewanValueChange = viewModel::updateUiState,
            onSaveClick = {
                coroutineScope.launch {
                    viewModel.addHewan()
                    navigateBack()
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

// Isi halaman form (dipakai juga oleh halaman edit)
@Composable
fun EntryHewanBody(
    uiStateHewan: UIStateHewan,
    onHewanValueChange: (DetailHewan) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_large)),
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_medium))
    ) {
        FormTambahHewan(
            detailHewan = uiStateHewan.detailHewan,
            onValueChange = onHewanValueChange,
            modifier = Modifier.fillMaxWidth(),
            namaSalah = uiStateHewan.namaSalah,
            jenisSalah = uiStateHewan.jenisSalah,
            statusTerkunci = uiStateHewan.statusTerkunci
        )

        // Tombol simpan, aktif jika semua input valid
        Button(
            onClick = onSaveClick,
            enabled = uiStateHewan.isEntryValid,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_submit))
        }
    }
}

// Form input data hewan
@Composable
fun FormTambahHewan(
    detailHewan: DetailHewan,
    modifier: Modifier = Modifier,
    onValueChange: (DetailHewan) -> Unit = {},
    enabled: Boolean = true,
    namaSalah: Boolean = false,
    jenisSalah: Boolean = false,
    statusTerkunci: Boolean = false
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
    ) {
        // Input nama, hanya huruf dan spasi
        OutlinedTextField(
            value = detailHewan.nama,
            onValueChange = { onValueChange(detailHewan.copy(nama = it)) },
            label = { Text(stringResource(R.string.nama)) },
            isError = namaSalah,
            supportingText = if (namaSalah) {
                { Text(stringResource(R.string.hanya_huruf)) }
            } else null,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        // Input jenis, hanya huruf dan spasi
        OutlinedTextField(
            value = detailHewan.jenis,
            onValueChange = { onValueChange(detailHewan.copy(jenis = it)) },
            label = { Text(stringResource(R.string.jenis)) },
            isError = jenisSalah,
            supportingText = if (jenisSalah) {
                { Text(stringResource(R.string.hanya_huruf)) }
            } else null,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        // Input tanggal lahir
        TanggalLahirField(
            value = detailHewan.tanggalLahir,
            onDateSelected = { onValueChange(detailHewan.copy(tanggalLahir = it)) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        // Input harga, hanya menerima angka
        OutlinedTextField(
            value = detailHewan.harga,
            onValueChange = { onValueChange(detailHewan.copy(harga = it.filter { c -> c.isDigit() })) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            label = { Text(stringResource(R.string.harga)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        // Pilihan status, tersedia dikunci jika hewan sudah terjual
        Text(text = stringResource(R.string.status))
        Row {
            DataStatus.pilihanStatus.forEach { item ->
                val bisaDipilih = enabled && !(statusTerkunci && item == DataStatus.TERSEDIA)
                Row(
                    modifier = Modifier.selectable(
                        selected = detailHewan.status == item,
                        enabled = bisaDipilih,
                        onClick = { onValueChange(detailHewan.copy(status = item)) }
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = detailHewan.status == item,
                        enabled = bisaDipilih,
                        onClick = { onValueChange(detailHewan.copy(status = item)) }
                    )
                    Text(item)
                }
            }
        }
        if (statusTerkunci) {
            Text(
                text = stringResource(R.string.status_terkunci),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (enabled) {
            Text(
                text = stringResource(R.string.required_field),
                modifier = Modifier.padding(start = dimensionResource(id = R.dimen.padding_medium))
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_medium)),
            thickness = dimensionResource(R.dimen.padding_small),
            color = DividerDefaults.color
        )
    }
}

// Kolom tanggal lahir dengan kalender
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TanggalLahirField(
    value: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var tampilDialog by rememberSaveable { mutableStateOf(false) }

    // Format tanggal diambil dari strings.xml
    val formatTanggal = stringResource(R.string.format_tanggal)
    val zonaWaktu = stringResource(R.string.zona_waktu)

    // Batas tanggal = hari ini (menurut zona waktu HP) dalam format UTC milik DatePicker
    val batasHariIni = remember(zonaWaktu) {
        val hariIni = Calendar.getInstance()
        Calendar.getInstance(TimeZone.getTimeZone(zonaWaktu)).apply {
            clear()
            set(
                hariIni.get(Calendar.YEAR),
                hariIni.get(Calendar.MONTH),
                hariIni.get(Calendar.DAY_OF_MONTH)
            )
        }.timeInMillis
    }

    // Kolom tanggal (diklik untuk membuka kalender)
    Box(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.tanggal_lahir)) },
            trailingIcon = { Icon(imageVector = Icons.Default.DateRange, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(enabled = enabled) { tampilDialog = true }
        )
    }

    // Dialog kalender
    if (tampilDialog) {
        val pickerState = rememberDatePickerState(
            // Hari ini boleh dipilih, tanggal setelahnya tidak
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= batasHariIni
            }
        )

        DatePickerDialog(
            onDismissRequest = { tampilDialog = false },
            confirmButton = {
                TextButton(
                    enabled = pickerState.selectedDateMillis != null,
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val formatter = SimpleDateFormat(formatTanggal, Locale.US).apply {
                                timeZone = TimeZone.getTimeZone(zonaWaktu)
                            }
                            onDateSelected(formatter.format(Date(millis)))
                        }
                        tampilDialog = false
                    }
                ) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilDialog = false }) {
                    Text(stringResource(R.string.batal))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
