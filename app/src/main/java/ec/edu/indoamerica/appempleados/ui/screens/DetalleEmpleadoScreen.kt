package ec.edu.indoamerica.appempleados.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ec.edu.indoamerica.appempleados.ui.components.AvatarIniciales
import ec.edu.indoamerica.appempleados.ui.components.comoDolares
import ec.edu.indoamerica.appempleados.ui.components.formatear
import ec.edu.indoamerica.appempleados.viewmodel.EmpleadoViewModel
import java.time.LocalDate
import java.time.Period

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleEmpleadoScreen(
    vm: EmpleadoViewModel,
    empleadoId: Int,
    onVolver: () -> Unit,
    onEditar: () -> Unit,
    onEliminado: () -> Unit
) {
    val empleado = vm.buscarPorId(empleadoId)
    var confirmar by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del empleado") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        if (empleado == null) {
            // Puede pasar si se eliminó el registro mientras la pantalla seguía en la pila
            Column(
                Modifier.fillMaxSize().padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) { Text("El empleado ya no existe") }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AvatarIniciales(empleado.iniciales, empleado.departamento, tamano = 88.dp)
            Spacer(Modifier.height(12.dp))
            Text(empleado.nombreCompleto, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(empleado.cargo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(16.dp))

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    FilaDato(Icons.Filled.Badge, "Cédula", empleado.cedula)
                    HorizontalDivider()
                    FilaDato(Icons.Filled.Business, "Departamento", empleado.departamento)
                    HorizontalDivider()
                    FilaDato(Icons.Filled.Work, "Cargo", empleado.cargo)
                    HorizontalDivider()
                    FilaDato(Icons.Filled.Email, "Correo", empleado.correo)
                    HorizontalDivider()
                    FilaDato(Icons.Filled.Phone, "Teléfono", empleado.telefono)
                    HorizontalDivider()
                    FilaDato(Icons.Filled.AttachMoney, "Salario mensual", empleado.salario.comoDolares())
                    HorizontalDivider()
                    FilaDato(
                        Icons.Filled.CalendarMonth,
                        "Fecha de ingreso",
                        "${empleado.fechaIngreso.formatear()} (${antiguedad(empleado.fechaIngreso)})"
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { confirmar = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Eliminar")
                }
                Button(onClick = onEditar, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Edit, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Editar")
                }
            }
        }

        if (confirmar) {
            ConfirmarEliminacion(
                nombre = empleado.nombreCompleto,
                onConfirmar = {
                    confirmar = false
                    vm.eliminar(empleado.id)
                    onEliminado()
                },
                onCancelar = { confirmar = false }
            )
        }
    }
}

@Composable
private fun FilaDato(icono: ImageVector, etiqueta: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(14.dp))
        Column {
            Text(etiqueta, style = MaterialTheme.typography.labelMedium)
            Text(valor, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

/** Texto como "2 años y 3 meses" calculado a partir de la fecha de ingreso. */
private fun antiguedad(desde: LocalDate): String {
    val p = Period.between(desde, LocalDate.now())
    val anios = if (p.years == 1) "1 año" else "${p.years} años"
    val meses = if (p.months == 1) "1 mes" else "${p.months} meses"
    return when {
        p.years == 0 && p.months == 0 -> "recién ingresado"
        p.years == 0 -> meses
        p.months == 0 -> anios
        else -> "$anios y $meses"
    }
}
