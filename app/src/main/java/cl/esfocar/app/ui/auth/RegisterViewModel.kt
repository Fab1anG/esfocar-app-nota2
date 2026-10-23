package cl.esfocar.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.esfocar.app.data.repository.AuthRepository
import cl.esfocar.app.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val acceptedTerms: Boolean = false,
    val nombreError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null,
    val termsError: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val strength: Int get() = Validators.passwordStrength(password)
}

class RegisterViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    fun onNombreChange(v: String) = _state.update { it.copy(nombre = v, nombreError = null, error = null) }
    fun onEmailChange(v: String) = _state.update { it.copy(email = v, emailError = null, error = null) }
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, passwordError = null, error = null) }
    fun onConfirmChange(v: String) = _state.update { it.copy(confirmPassword = v, confirmError = null, error = null) }
    fun onTermsChange(v: Boolean) = _state.update { it.copy(acceptedTerms = v, termsError = null) }
    fun togglePasswordVisibility() = _state.update { it.copy(passwordVisible = !it.passwordVisible) }

    fun submit() {
        val s = _state.value
        if (s.isLoading) return

        val nombreError = Validators.nombre(s.nombre)
        val emailError = Validators.email(s.email)
        val passwordError = Validators.password(s.password)
        val confirmError = Validators.confirmPassword(s.password, s.confirmPassword)
        val termsError = if (s.acceptedTerms) null else "Debes aceptar los términos para continuar"

        if (listOf(nombreError, emailError, passwordError, confirmError, termsError).any { it != null }) {
            _state.update {
                it.copy(
                    nombreError = nombreError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmError = confirmError,
                    termsError = termsError
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.register(s.nombre, s.email, s.password)
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "No se pudo crear la cuenta") }
                }
                .onSuccess {
                    _state.update { it.copy(isLoading = false) }
                }
        }
    }
}
