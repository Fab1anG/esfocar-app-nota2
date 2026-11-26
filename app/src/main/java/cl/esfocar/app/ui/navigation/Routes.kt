package cl.esfocar.app.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val DOCUMENTS = "documents"
    const val PROFILE = "profile"
    const val LOGOUT = "logout"

    const val ASIGNATURAS = "asignaturas"

    const val VIEWER_ARG = "docId"
    const val VIEWER = "viewer/{$VIEWER_ARG}"

    const val CONTENIDO = "contenido/{unidadId}"

    const val CONTENIDO_ARG = "unidadId"

    const val TRIVIA = "trivia/{unidadId}"

    const val CASO = "caso/{casoId}"

    const val CASO_ARG = "casoId"

    fun caso(casoId: Int) = "caso/$casoId"

    fun trivia(unidadId: Int) = "trivia/$unidadId"

    fun contenido(unidadId: Int) = "contenido/$unidadId"
    fun viewer(documentId: Long) = "viewer/$documentId"
}
