package ec.edu.indoamerica.appempleados.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ec.edu.indoamerica.appempleados.ui.theme.colorDepartamento
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Círculo con las iniciales del empleado. */
@Composable
fun AvatarIniciales(iniciales: String, departamento: String, tamano: Dp = 48.dp) {
    Box(
        modifier = Modifier
            .size(tamano)
            .background(colorDepartamento(departamento), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = iniciales,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = if (tamano > 60.dp) MaterialTheme.typography.headlineMedium
            else MaterialTheme.typography.titleMedium
        )
    }
}

private val formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy")

fun LocalDate.formatear(): String = format(formatoFecha)

fun Double.comoDolares(): String = String.format(Locale.US, "$%,.2f", this)
