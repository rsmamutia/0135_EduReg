package com.example.edureg.view

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.edureg.ui.theme.BlueContainer
import com.example.edureg.ui.theme.BluePrimaryDark
import com.example.edureg.ui.theme.TextSecondary
import com.example.edureg.view.route.DestinasiAuth
import com.example.edureg.viewmodel.AuthMode
import com.example.edureg.viewmodel.AuthViewModel
import com.example.edureg.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanAuth(
    navigateBack: () -> Unit,
    navigateToSiswa: () -> Unit,
    navigateToAdmin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state = viewModel.uiState
    val cooldown = viewModel.resendCooldownSeconds
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    fun dismissKeyboard() {
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            EduRegTopAppBar(
                title = stringResource(DestinasiAuth.titleRes),
                canNavigateBack = true,
                navigateUp = {
                    dismissKeyboard()
                    navigateBack()
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .imePadding()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { dismissKeyboard() })
                }
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = state.mode == AuthMode.LOGIN,
                    onClick = {
                        dismissKeyboard()
                        viewModel.setMode(AuthMode.LOGIN)
                    },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) { Text("Masuk") }
                SegmentedButton(
                    selected = state.mode == AuthMode.REGISTER || state.mode == AuthMode.VERIFY_OTP,
                    onClick = {
                        dismissKeyboard()
                        viewModel.setMode(AuthMode.REGISTER)
                    },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) { Text("Daftar Siswa") }
            }

            state.errorMessage?.let { MessageBanner(it, isError = true) }
            state.infoMessage?.let { MessageBanner(it, isError = false) }
            state.otpPreview?.let { otp ->
                Surface(color = BlueContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Preview OTP (Mode Dev): $otp",
                        color = BluePrimaryDark,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            when (state.mode) {
                AuthMode.LOGIN -> {
                    OutlinedTextField(
                        value = state.email,
                        onValueChange = { viewModel.updateForm(email = filterNoSpaces(it)) },
                        label = { Text("Email") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.password,
                        onValueChange = { viewModel.updateForm(password = it) },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            dismissKeyboard()
                            viewModel.login { user ->
                                if (user.role == "calon_siswa") navigateToSiswa() else navigateToAdmin()
                            }
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(if (state.isLoading) "Memproses..." else "Masuk")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = {
                            dismissKeyboard()
                            viewModel.setMode(AuthMode.FORGOT_PASSWORD)
                        }) {
                            Text("Lupa Password?")
                        }
                        TextButton(onClick = {
                            dismissKeyboard()
                            viewModel.setMode(AuthMode.VERIFY_OTP)
                        }) {
                            Text("Verifikasi OTP")
                        }
                    }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Akun Demo Seeder (Password: EduReg2026!)", style = MaterialTheme.typography.titleMedium)
                            Text("• Calon Siswa: siswa@edureg.sch.id", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text("• Admin PPDB: admin@edureg.sch.id", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text("• Kepala Sekolah: kepsek@edureg.sch.id", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text("• Super Admin: superadmin@edureg.sch.id", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    dismissKeyboard()
                                    viewModel.updateForm(email = "siswa@edureg.sch.id", password = "EduReg2026!")
                                }) { Text("Isi Siswa") }
                                OutlinedButton(onClick = {
                                    dismissKeyboard()
                                    viewModel.updateForm(email = "admin@edureg.sch.id", password = "EduReg2026!")
                                }) { Text("Isi Admin") }
                                OutlinedButton(onClick = {
                                    dismissKeyboard()
                                    viewModel.updateForm(email = "superadmin@edureg.sch.id", password = "EduReg2026!")
                                }) { Text("Super") }
                            }
                        }
                    }
                }

                AuthMode.REGISTER -> {
                    OutlinedTextField(
                        value = state.nama,
                        onValueChange = { viewModel.updateForm(nama = filterName(it)) },
                        label = { Text("Nama Lengkap") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.email,
                        onValueChange = { viewModel.updateForm(email = filterNoSpaces(it)) },
                        label = { Text("Email Aktif") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.noHp,
                        onValueChange = { viewModel.updateForm(noHp = filterDigits(it, 15)) },
                        label = { Text("Nomor HP / WhatsApp (hanya angka)") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.password,
                        onValueChange = { viewModel.updateForm(password = it) },
                        label = { Text("Password (min 8 karakter, huruf & angka)") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.konfirmasiPassword,
                        onValueChange = { viewModel.updateForm(konfirmasiPassword = it) },
                        label = { Text("Konfirmasi Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = state.privacyAccepted,
                            onCheckedChange = {
                                dismissKeyboard()
                                viewModel.updateForm(privacyAccepted = it)
                            }
                        )
                        Text(
                            "Saya menyetujui pengolahan data pribadi PPDB sesuai UU PDP No. 27 Tahun 2022.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Button(
                        onClick = {
                            dismissKeyboard()
                            viewModel.register()
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(if (state.isLoading) "Mendaftar..." else "Daftar & Kirim OTP")
                    }
                    state.errorMessage?.let { MessageBanner(it, isError = true) }
                }

                AuthMode.VERIFY_OTP -> {
                    OutlinedTextField(
                        value = state.email,
                        onValueChange = { viewModel.updateForm(email = filterNoSpaces(it)) },
                        label = { Text("Email Terdaftar") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.otpCode,
                        onValueChange = { viewModel.updateForm(otpCode = filterDigits(it, 6)) },
                        label = { Text("Kode OTP (6 digit angka)") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            dismissKeyboard()
                            viewModel.verifyOtp()
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(if (state.isLoading) "Memverifikasi..." else "Verifikasi OTP")
                    }
                    OutlinedButton(
                        onClick = {
                            dismissKeyboard()
                            viewModel.resendOtp()
                        },
                        enabled = !state.isLoading && cooldown == 0,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(if (cooldown > 0) "Kirim Ulang OTP ($cooldown dtk)" else "Kirim Ulang OTP")
                    }
                }

                AuthMode.FORGOT_PASSWORD -> {
                    OutlinedTextField(
                        value = state.email,
                        onValueChange = { viewModel.updateForm(email = it) },
                        label = { Text("Email Akun") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            dismissKeyboard()
                            viewModel.forgotPassword()
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("Kirim Kode Reset Password")
                    }
                    TextButton(onClick = {
                        dismissKeyboard()
                        viewModel.setMode(AuthMode.LOGIN)
                    }) {
                        Text("Kembali ke Login")
                    }
                }

                AuthMode.RESET_PASSWORD -> {
                    OutlinedTextField(
                        value = state.email,
                        onValueChange = { viewModel.updateForm(email = filterNoSpaces(it)) },
                        label = { Text("Email Akun") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.otpCode,
                        onValueChange = { viewModel.updateForm(otpCode = filterDigits(it, 6)) },
                        label = { Text("Kode OTP Reset (6 digit angka)") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.password,
                        onValueChange = { viewModel.updateForm(password = it) },
                        label = { Text("Password Baru") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.konfirmasiPassword,
                        onValueChange = { viewModel.updateForm(konfirmasiPassword = it) },
                        label = { Text("Konfirmasi Password Baru") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            dismissKeyboard()
                            viewModel.resetPassword()
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("Simpan Password Baru")
                    }
                }
            }

            // Spacer ekstra agar tombol bawah selalu bisa digeser ke atas area keyboard/IME
            Spacer(Modifier.height(180.dp))
        }
    }
}
