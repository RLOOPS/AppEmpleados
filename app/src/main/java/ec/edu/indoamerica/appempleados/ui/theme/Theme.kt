package ec.edu.indoamerica.appempleados.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Verdes del bosque nublado (Chocó Andino), en línea con el PIS Paisajes Vivos
private val VerdeBosque = Color(0xFF2E6B4F)
private val VerdeClaro = Color(0xFFB7E4C7)
private val Musgo = Color(0xFF52796F)
private val Tierra = Color(0xFF8D6E63)

private val ColoresClaros = lightColorScheme(
    primary = VerdeBosque,
    onPrimary = Color.White,
    primaryContainer = VerdeClaro,
    onPrimaryContainer = Color(0xFF0B2E1F),
    secondary = Musgo,
    tertiary = Tierra,
    background = Color(0xFFF7FAF7),
    surface = Color(0xFFF7FAF7)
)

private val ColoresOscuros = darkColorScheme(
    primary = Color(0xFF8FD4AE),
    onPrimary = Color(0xFF003823),
    primaryContainer = Color(0xFF1E5139),
    secondary = Color(0xFFA8C9BE),
    tertiary = Color(0xFFD7B8AC)
)

@Composable
fun AppEmpleadosTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) ColoresOscuros else ColoresClaros,
        content = content
    )
}

/** Color fijo por departamento para el avatar de cada tarjeta. */
fun colorDepartamento(departamento: String): Color = when (departamento) {
    "Administración" -> Color(0xFF2E6B4F)
    "Guianza turística" -> Color(0xFF6A994E)
    "Contenidos y patrimonio" -> Color(0xFF8D6E63)
    "Diseño y multimedia" -> Color(0xFF7B5EA7)
    "Desarrollo tecnológico" -> Color(0xFF1F6F8B)
    else -> Color.Gray
}
