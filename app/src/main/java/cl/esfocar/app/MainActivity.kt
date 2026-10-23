package cl.esfocar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cl.esfocar.app.ui.EsfocarAppRoot
import cl.esfocar.app.ui.theme.EsfocarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EsfocarTheme {
                EsfocarAppRoot()
            }
        }
    }
}
