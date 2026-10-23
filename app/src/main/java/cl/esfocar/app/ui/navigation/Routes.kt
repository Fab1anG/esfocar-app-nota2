package cl.esfocar.app.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val DOCUMENTS = "documents"
    const val PROFILE = "profile"
    const val LOGOUT = "logout"

    const val VIEWER_ARG = "docId"
    const val VIEWER = "viewer/{$VIEWER_ARG}"
    fun viewer(documentId: Long) = "viewer/$documentId"
}
