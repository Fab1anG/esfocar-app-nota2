package cl.esfocar.app.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.esfocar.app.ui.AppViewModelProvider
import cl.esfocar.app.ui.components.AppTextField
import cl.esfocar.app.ui.theme.StrengthMedium
import cl.esfocar.app.ui.theme.StrengthStrong
import cl.esfocar.app.ui.theme.StrengthWeak

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AuthHeader(
            title = "Crear cuenta",
            subtitle = "Regístrate para guardar tus documentos y tu avance"
        )
        Spacer(Modifier.height(24.dp))

        AppTextField(
            value = state.nombre,
            onValueChange = viewModel::onNombreChange,
            label = "Nombre completo",
            leadingIcon = Icons.Default.Person,
            error = state.nombreError,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        )
        AppTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            label = "Correo electrónico",
            leadingIcon = Icons.Default.Email,
            error = state.emailError,
            keyboardType = KeyboardType.Email,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        )
        AppTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            label = "Contraseña",
            leadingIcon = Icons.Default.Lock,
            error = state.passwordError,
            isPassword = true,
            passwordVisible = state.passwordVisible,
            onTogglePassword = viewModel::togglePasswordVisibility,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        )

        PasswordStrengthIndicator(password = state.password, strength = state.strength)

        AppTextField(
            value = state.confirmPassword,
            onValueChange = viewModel::onConfirmChange,
            label = "Repite la contraseña",
            leadingIcon = Icons.Default.Lock,
            error = state.confirmError,
            isPassword = true,
            passwordVisible = state.passwordVisible,
            onTogglePassword = viewModel::togglePasswordVisibility,
            imeAction = ImeAction.Done,
            onDone = viewModel::submit,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = state.acceptedTerms,
                onCheckedChange = viewModel::onTermsChange,
                enabled = !state.isLoading
            )
            Text(
                text = "Acepto los términos de uso de la aplicación",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        AnimatedVisibility(visible = state.termsError != null) {
            Text(
                text = state.termsError.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 12.dp)
            )
        }

        AnimatedVisibility(visible = state.error != null) {
            Text(
                text = state.error.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = viewModel::submit,
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Crear cuenta")
            }
        }

        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onBack, enabled = !state.isLoading) {
            Text("¿Ya tienes cuenta? Inicia sesión")
        }
    }
}

@Composable
private fun PasswordStrengthIndicator(password: String, strength: Int) {
    AnimatedVisibility(visible = password.isNotEmpty()) {
        val progress by animateFloatAsState(targetValue = strength / 4f, label = "strengthProgress")
        val targetColor = when {
            strength <= 1 -> StrengthWeak
            strength <= 3 -> StrengthMedium
            else -> StrengthStrong
        }
        val color by animateColorAsState(targetValue = targetColor, label = "strengthColor")
        val label = when {
            strength <= 1 -> "Seguridad: débil"
            strength <= 3 -> "Seguridad: media"
            else -> "Seguridad: fuerte"
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            LinearProgressIndicator(
                progress = { progress },
                color = color,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = color
            )
        }
    }
}
