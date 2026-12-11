package com.example.vaivoltaapp.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.vaivoltaapp.BuildConfig
import com.example.vaivoltaapp.R
import com.example.vaivoltaapp.designsystem.Spacing
import com.example.vaivoltaapp.designsystem.VaiEVoltaTheme
import com.example.vaivoltaapp.designsystem.component.BackButton

@Composable
fun LoginRoute(onRegister: () -> Unit, viewModel: LoginViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LoginScreen(
        state = state,
        demoAvailable = BuildConfig.DEMO_LOGIN,
        onEmail = viewModel::onEmail,
        onPassword = viewModel::onPassword,
        onSignIn = viewModel::signIn,
        onDemo = viewModel::signInDemo,
        onRegister = onRegister,
    )
}

@Composable
fun LoginScreen(
    state: LoginUiState,
    demoAvailable: Boolean,
    onEmail: (String) -> Unit,
    onPassword: (String) -> Unit,
    onSignIn: () -> Unit,
    onDemo: () -> Unit,
    onRegister: () -> Unit,
) {
    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(Spacing.xxl))
            Image(painterResource(R.drawable.brand_boomerang), contentDescription = null, modifier = Modifier.size(96.dp))
            Spacer(Modifier.height(Spacing.lg))
            Text("Vai&Volta", style = MaterialTheme.typography.displaySmall)
            Text(
                "Empreste o que está parado. Pegue emprestado o que você só precisa por uns dias.",
                style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = Spacing.sm).widthIn(max = 360.dp),
            )
            Spacer(Modifier.height(Spacing.xl))
            Column(Modifier.widthIn(max = 480.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                if (demoAvailable) {
                    FilledTonalButton(onClick = onDemo, enabled = !state.loading, modifier = Modifier.fillMaxWidth().height(Spacing.touchTarget + 8.dp)) {
                        Text("Entrar com a Conta Demo")
                    }
                    Text(
                        "Dados de exemplo, guardados só neste aparelho.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = Spacing.sm)) {
                        HorizontalDivider(Modifier.weight(1f))
                        Text("ou entre com e-mail", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = Spacing.md))
                        HorizontalDivider(Modifier.weight(1f))
                    }
                }
                OutlinedTextField(
                    value = state.email, onValueChange = onEmail, label = { Text("E-mail") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth().semantics { contentType = ContentType.EmailAddress },
                )
                PasswordField(
                    value = state.password, onValueChange = onPassword, label = "Senha",
                    imeAction = ImeAction.Done, onDone = onSignIn, contentType = ContentType.Password,
                )
                if (state.error != null) {
                    Text(
                        state.error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
                Button(onClick = onSignIn, enabled = !state.loading, modifier = Modifier.fillMaxWidth().height(Spacing.touchTarget + 8.dp)) {
                    if (state.loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text("Entrar")
                }
                TextButton(onClick = onRegister, modifier = Modifier.fillMaxWidth()) { Text("Não tem conta? Criar Conta") }
            }
            Spacer(Modifier.height(Spacing.xl))
        }
    }
}

@Composable
internal fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    imeAction: ImeAction = ImeAction.Next,
    onDone: () -> Unit = {},
    error: String? = null,
    contentType: ContentType = ContentType.Password,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = value, onValueChange = onValueChange, label = { Text(label) }, singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (visible) "Ocultar senha" else "Mostrar senha",
                )
            }
        },
        modifier = Modifier.fillMaxWidth().semantics { this.contentType = contentType },
    )
}

@Composable
fun RegisterRoute(onBack: () -> Unit, viewModel: RegisterViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    RegisterScreen(state, onBack, viewModel::update, viewModel::submit)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    state: RegisterUiState,
    onBack: () -> Unit,
    onChange: (RegisterUiState.() -> RegisterUiState) -> Unit,
    onSubmit: () -> Unit,
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Criar conta") }, navigationIcon = { BackButton(onBack) }) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screen),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Text(
                "Sua conta fica guardada só neste aparelho.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = Spacing.sm),
            )
            val e = state.showErrors
            Field("Nome completo", state.name, { onChange { copy(name = it) } }, if (e) state.nameError else null, contentType = ContentType.PersonFullName)
            Field("E-mail", state.email, { onChange { copy(email = it) } }, if (e) state.emailError else null, KeyboardType.Email, ContentType.EmailAddress)
            Field("Telefone com DDD", state.phone, { onChange { copy(phone = it) } }, if (e) state.phoneError else null, KeyboardType.Phone, ContentType.PhoneNumber)
            Field("Cidade", state.city, { onChange { copy(city = it) } }, if (e) state.cityError else null, contentType = ContentType.AddressLocality)
            PasswordField(state.password, { onChange { copy(password = it) } }, "Senha", error = if (e) state.passwordError else null, contentType = ContentType.NewPassword)
            PasswordField(
                state.confirm, { onChange { copy(confirm = it) } }, "Repita a senha",
                imeAction = ImeAction.Done, onDone = onSubmit, error = if (e) state.confirmError else null, contentType = ContentType.NewPassword,
            )
            if (state.error != null) {
                Text(state.error, color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            }
            Button(onClick = onSubmit, enabled = !state.loading, modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.lg).height(Spacing.touchTarget + 8.dp)) {
                if (state.loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text("Criar Conta")
            }
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    keyboardType: KeyboardType = KeyboardType.Text,
    contentType: ContentType? = null,
) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, label = { Text(label) }, singleLine = true,
        isError = error != null, supportingText = error?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth().then(
            if (contentType != null) Modifier.semantics { this.contentType = contentType } else Modifier
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun LoginPreview() = VaiEVoltaTheme {
    LoginScreen(LoginUiState(error = "E-mail ou senha não conferem."), true, {}, {}, {}, {}, {})
}
