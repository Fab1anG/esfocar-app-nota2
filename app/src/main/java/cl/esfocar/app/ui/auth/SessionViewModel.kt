package cl.esfocar.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.esfocar.app.data.SessionManager
import cl.esfocar.app.data.local.UserEntity
import cl.esfocar.app.data.repository.AuthRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

/** Estado global de sesión: quién está logueado y cómo cerrar sesión. */
class SessionViewModel(
    private val authRepository: AuthRepository,
    session: SessionManager
) : ViewModel() {

    val userId: StateFlow<Long?> = session.userId

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentUser: StateFlow<UserEntity?> = session.userId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else authRepository.observeUser(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun logout() = authRepository.logout()
}
