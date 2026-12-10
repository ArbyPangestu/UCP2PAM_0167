package com.example.ucp2.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.R
import com.example.ucp2.uicontroller.route.DestinasiRegister
import com.example.ucp2.viewmodel.DetailRegister
import com.example.ucp2.viewmodel.PenyediaViewModel
import com.example.ucp2.viewmodel.RegisterViewModel
import com.example.ucp2.viewmodel.StatusRegister
import com.example.ucp2.viewmodel.UIStateRegister
import kotlinx.coroutines.launch

// Halaman registrasi
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            HewanTopAppBar(
                title = stringResource(DestinasiRegister.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        RegisterBody(
            uiStateRegister = viewModel.uiStateRegister,
            statusRegister = viewModel.statusRegister,
            onRegisterValueChange = viewModel::updateUiState,
            // Jika berhasil, kembali ke halaman login
            onRegisterClick = {
                coroutineScope.launch {
                    if (viewModel.register()) {
                        navigateBack()
                    }
                }
            },
            onLoginClick = navigateBack,
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

// Isi halaman registrasi
@Composable
fun RegisterBody(
    uiStateRegister: UIStateRegister,
    statusRegister: StatusRegister,
    onRegisterValueChange: (DetailRegister) -> Unit,
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_extra_large)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Judul aplikasi
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        // Deskripsi
        Text(
            text = stringResource(R.string.deskripsi_register),
            style = MaterialTheme.typography.bodyMedium
        )

        // Form username, email dan password
        FormRegister(
            detailRegister = uiStateRegister.detailRegister,
            onValueChange = onRegisterValueChange,
            modifier = Modifier.fillMaxWidth()
        )

        // Pesan error dari backend, contoh: "Password minimal 8 karakter"
        if (statusRegister is StatusRegister.Error) {
            Text(
                text = statusRegister.pesanServer ?: stringResource(statusRegister.pesanRes),
                color = MaterialTheme.colorScheme.error
            )
        }

        // Tombol daftar
        Button(
            onClick = onRegisterClick,
            enabled = uiStateRegister.isEntryValid && statusRegister !is StatusRegister.Loading,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (statusRegister is StatusRegister.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(dimensionResource(id = R.dimen.progress_size)),
                    strokeWidth = dimensionResource(id = R.dimen.progress_stroke)
                )
            } else {
                Text(stringResource(R.string.btn_register))
            }
        }

        // Kembali ke halaman login
        TextButton(onClick = onLoginClick) {
            Text(stringResource(R.string.sudah_punya_akun))
        }
    }
}

// Form input registrasi
@Composable
fun FormRegister(
    detailRegister: DetailRegister,
    modifier: Modifier = Modifier,
    onValueChange: (DetailRegister) -> Unit = {}
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
    ) {
        // Input username
        OutlinedTextField(
            value = detailRegister.username,
            onValueChange = { onValueChange(detailRegister.copy(username = it)) },
            label = { Text(stringResource(R.string.username)) },
            leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Input email
        OutlinedTextField(
            value = detailRegister.email,
            onValueChange = { onValueChange(detailRegister.copy(email = it)) },
            label = { Text(stringResource(R.string.email)) },
            leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Input password
        OutlinedTextField(
            value = detailRegister.password,
            onValueChange = { onValueChange(detailRegister.copy(password = it)) },
            label = { Text(stringResource(R.string.password)) },
            leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}
