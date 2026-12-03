package com.example.mareaseguraperu.ui.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.ui.common.PhotoHeader
import com.example.mareaseguraperu.ui.common.SeeMoreButton
import com.example.mareaseguraperu.ui.common.asLiveStatus

/**
 * Cuenta opcional: iniciar sesión, crear cuenta o seguir sin cuenta. El pronóstico nunca depende de ingresar.
 */
@Composable
fun AccountScreen(
    onDone: () -> Unit,
    onContinueWithoutAccount: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(state.completed) {
        if (state.completed) onDone()
    }
    val signUp = state.mode == AccountMode.SIGN_UP
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState()),
    ) {
        PhotoHeader(
            photo = R.drawable.photo_header_ocean,
            title = stringResource(R.string.account_title),
            subtitle = stringResource(R.string.account_subtitle),
            eyebrow = stringResource(R.string.app_name),
            height = 220.dp,
        )
        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Primero la salida sin cuenta: quien prueba la app (o la abre en un emulador) entra en un toque.
            Button(
                onClick = onContinueWithoutAccount,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            ) {
                Text(stringResource(R.string.account_continue_without))
            }
            Text(
                stringResource(R.string.account_or_sign_in),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 4.dp),
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                AccountMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = state.mode == mode,
                        onClick = { viewModel.setMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = AccountMode.entries.size),
                        label = {
                            Text(stringResource(if (mode == AccountMode.SIGN_IN) R.string.account_mode_sign_in else R.string.account_mode_sign_up))
                        },
                    )
                }
            }

            if (signUp) {
                AccountField(
                    value = state.name,
                    onValueChange = viewModel::onNameChange,
                    label = stringResource(R.string.account_name),
                    error = state.nameError,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                )
            }
            AccountField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = stringResource(R.string.account_email),
                error = state.emailError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            )
            AccountField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = stringResource(R.string.account_password),
                error = state.passwordError,
                password = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = if (signUp) ImeAction.Next else ImeAction.Done,
                ),
            )
            if (signUp) {
                AccountField(
                    value = state.confirmation,
                    onValueChange = viewModel::onConfirmationChange,
                    label = stringResource(R.string.account_password_confirmation),
                    error = state.confirmationError,
                    password = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                )
            }

            state.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.asLiveStatus())
            }
            state.infoMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.asLiveStatus())
            }

            OutlinedButton(
                onClick = viewModel::submit,
                enabled = !state.isBusy,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (state.isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(if (signUp) R.string.account_submit_sign_up else R.string.account_submit_sign_in))
                }
            }
            if (!signUp) {
                TextButton(onClick = viewModel::sendPasswordReset, enabled = !state.isBusy, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(stringResource(R.string.account_forgot_password))
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            OutlinedButton(
                onClick = { viewModel.signInWithGoogle { GoogleSignIn.requestIdToken(context) } },
                enabled = !state.isBusy,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.account_google))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.account_without_short),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                SeeMoreButton(sheetTitle = stringResource(R.string.account_why_title)) {
                    Text(stringResource(R.string.account_why_body), style = MaterialTheme.typography.bodyLarge)
                    Text(stringResource(R.string.account_without_note), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun AccountField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    keyboardOptions: KeyboardOptions,
    password: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = keyboardOptions,
        modifier = Modifier.fillMaxWidth(),
    )
}
