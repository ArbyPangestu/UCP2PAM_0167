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
import com.example.ucp2.uicontroller.route.DestinasiLogin
import com.example.ucp2.viewmodel.DetailLogin
import com.example.ucp2.viewmodel.LoginViewModel
import com.example.ucp2.viewmodel.PenyediaViewModel
import com.example.ucp2.viewmodel.StatusLogin
import com.example.ucp2.viewmodel.UIStateLogin
import kotlinx.coroutines.launch

// Halaman login
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    navigateToHome: () -> Unit,
    navigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            HewanTopAppBar(
                title = stringResource(DestinasiLogin.titleRes),
                canNavigateBack = false
            )
        }
    ) { innerPadding ->
        LoginBody(
            uiStateLogin = viewModel.uiStateLogin,
            statusLogin = viewModel.statusLogin,
            onLoginValueChange = viewModel::updateUiState,
            onLoginClick = {
                coroutineScope.launch {
                    if (viewModel.login()) {
                        navigateToHome()
                    }
                }
            },
            onRegisterClick = navigateToRegister,
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

// Isi halaman login
@Composable
fun LoginBody(
    uiStateLogin: UIStateLogin,
    statusLogin: StatusLogin,
    onLoginValueChange: (DetailLogin) -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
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
            text = stringResource(R.string.deskripsi_login),
            style = MaterialTheme.typography.bodyMedium
        )

        // Form email dan password
        FormLogin(
            detailLogin = uiStateLogin.detailLogin,
            onValueChange = onLoginValueChange,
            modifier = Modifier.fillMaxWidth()
        )

        // Pesan error jika login gagal
        if (statusLogin is StatusLogin.Error) {
            Text(
                text = statusLogin.pesanServer ?: stringResource(statusLogin.pesanRes),
                color = MaterialTheme.colorScheme.error
            )
        }

        // Tombol masuk
        Button(
            onClick = onLoginClick,
            enabled = uiStateLogin.isEntryValid && statusLogin !is StatusLogin.Loading,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (statusLogin is StatusLogin.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(dimensionResource(id = R.dimen.progress_size)),
                    strokeWidth = dimensionResource(id = R.dimen.progress_stroke)
                )
            } else {
                Text(stringResource(R.string.btn_login))
            }
        }

        // Pindah ke halaman registrasi
        TextButton(onClick = onRegisterClick) {
            Text(stringResource(R.string.belum_punya_akun))
        }
    }
}

// Form input login
@Composable
fun FormLogin(
    detailLogin: DetailLogin,
    modifier: Modifier = Modifier,
    onValueChange: (DetailLogin) -> Unit = {}
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
    ) {
        // Input email
        OutlinedTextField(
            value = detailLogin.email,
            onValueChange = { onValueChange(detailLogin.copy(email = it)) },
            label = { Text(stringResource(R.string.email)) },
            leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Input password
        OutlinedTextField(
            value = detailLogin.password,
            onValueChange = { onValueChange(detailLogin.copy(password = it)) },
            label = { Text(stringResource(R.string.password)) },
            leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}
