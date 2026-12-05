package ec.edu.indoamerica.appempleados

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ec.edu.indoamerica.appempleados.navigation.AppNavHost
import ec.edu.indoamerica.appempleados.ui.theme.AppEmpleadosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppEmpleadosTheme {
                AppNavHost()
            }
        }
    }
}
