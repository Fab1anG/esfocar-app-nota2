package cl.esfocar.app.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.esfocar.app.EsfocarApplication
import cl.esfocar.app.ui.auth.LoginViewModel
import cl.esfocar.app.ui.auth.RegisterViewModel
import cl.esfocar.app.ui.auth.SessionViewModel
import cl.esfocar.app.ui.documents.DocumentsViewModel
import cl.esfocar.app.ui.asignaturas.AsignaturasViewModel

private fun CreationExtras.app(): EsfocarApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as EsfocarApplication

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { LoginViewModel(app().container.authRepository) }
        initializer { RegisterViewModel(app().container.authRepository) }
        initializer {
            SessionViewModel(app().container.authRepository, app().container.sessionManager)
        }
        initializer {
            DocumentsViewModel(app().container.documentRepository, app().container.sessionManager)
        }
        initializer {
            AsignaturasViewModel(
                app().container.catalogoRepository,
                app().container.resultadoRepository
            )
        }
    }
}
