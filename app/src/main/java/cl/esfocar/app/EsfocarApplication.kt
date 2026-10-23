package cl.esfocar.app

import android.app.Application
import cl.esfocar.app.data.AppContainer

class EsfocarApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
