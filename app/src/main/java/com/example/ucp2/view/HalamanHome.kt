package com.example.ucp2.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.R
import com.example.ucp2.modeldata.DataHewan
import com.example.ucp2.modeldata.DataStatus
import com.example.ucp2.uicontroller.route.DestinasiHome
import com.example.ucp2.viewmodel.HomeViewModel
import com.example.ucp2.viewmodel.PenyediaViewModel
import com.example.ucp2.viewmodel.StatusUiHewan
import java.text.NumberFormat
import java.util.Locale

// Halaman home (daftar hewan)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navigateToItemEntry: () -> Unit,
    navigateToItemUpdate: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            HewanTopAppBar(
                title = stringResource(DestinasiHome.titleRes),
                canNavigateBack = false,
                scrollBehavior = scrollBehavior
            )
        },
        // Tombol tambah hewan
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large))
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.entry_hewan)
                )
            }
        }
    ) { innerPadding ->
        HomeBody(
            statusUiHewan = viewModel.listHewan,
            daftarHewan = viewModel.hasilPencarian,
            kataCari = viewModel.kataCari,
            onKataCariChange = viewModel::updateKataCari,
            onHewanClick = navigateToItemUpdate,
            retryAction = viewModel::loadHewan,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )
    }
}

// Isi halaman home sesuai status data
@Composable
fun HomeBody(
    statusUiHewan: StatusUiHewan,
    daftarHewan: List<DataHewan>,
    kataCari: String,
    onKataCariChange: (String) -> Unit,
    onHewanClick: (Int) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        when (statusUiHewan) {
            is StatusUiHewan.Loading -> LoadingScreen()

            is StatusUiHewan.Success -> {
                // Kolom pencarian
                OutlinedTextField(
                    value = kataCari,
                    onValueChange = onKataCariChange,
                    label = { Text(stringResource(R.string.cari_hewan)) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(id = R.dimen.padding_medium))
                )

                if (daftarHewan.isEmpty()) {
                    // Teks jika data kosong
                    Text(
                        text = stringResource(R.string.deskripsi_no_item),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))
                    )
                } else {
                    DaftarHewan(
                        itemHewan = daftarHewan,
                        onHewanClick = { onHewanClick(it.id) }
                    )
                }
            }

            is StatusUiHewan.Error -> ErrorScreen(
                retryAction = retryAction,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// Tampilan saat data sedang dimuat
@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Image(
        modifier = modifier.size(dimensionResource(id = R.dimen.loading_img_size)),
        painter = painterResource(R.drawable.loading_img),
        contentDescription = stringResource(R.string.loading)
    )
}

// Tampilan saat data gagal dimuat
@Composable
fun ErrorScreen(retryAction: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.gagal),
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))
        )
        Button(onClick = retryAction) {
            Text(stringResource(R.string.retry))
        }
    }
}

// Daftar hewan
@Composable
fun DaftarHewan(
    itemHewan: List<DataHewan>,
    onHewanClick: (DataHewan) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(items = itemHewan, key = { it.id }) { hewan ->
            ItemHewan(
                hewan = hewan,
                modifier = Modifier
                    .padding(dimensionResource(id = R.dimen.padding_small))
                    .clickable { onHewanClick(hewan) }
            )
        }
    }
}

// Card satu hewan
@Composable
fun ItemHewan(
    hewan: DataHewan,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(id = R.dimen.card_elevation)
        )
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
        ) {
            // Nama dan status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = hewan.status,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (hewan.status == DataStatus.TERSEDIA) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }

            // Jenis
            Text(
                text = hewan.jenis,
                style = MaterialTheme.typography.titleMedium
            )

            // Harga
            Text(
                text = formatRupiah(hewan.harga),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Mengubah angka harga menjadi format rupiah, contoh: Rp 15.000.000
@Composable
fun formatRupiah(harga: Int): String {
    val locale = Locale.forLanguageTag(stringResource(R.string.locale_harga))
    val angka = NumberFormat.getNumberInstance(locale).format(harga)
    return stringResource(R.string.format_harga, angka)
}
