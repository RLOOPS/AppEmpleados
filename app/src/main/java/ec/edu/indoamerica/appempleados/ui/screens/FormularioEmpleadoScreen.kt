package ec.edu.indoamerica.appempleados.ui.screens

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ec.edu.indoamerica.appempleados.domain.Campo
import ec.edu.indoamerica.appempleados.domain.DatosFormulario
import ec.edu.indoamerica.appempleados.domain.ValidadorEmpleado
import ec.edu.indoamerica.appempleados.model.Departamentos
import ec.edu.indoamerica.appempleados.ui.components.formatear
import ec.edu.indoamerica.appempleados.viewmodel.EmpleadoViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioEmpleadoScreen(
    vm: EmpleadoViewModel,
    empleadoId: Int?,
    onVolver: () -> Unit,
    onGuardado: () -> Unit
) {
    // Si viene un id, se precargan los datos para editar
    val original = remember(empleadoId) { empleadoId?.let { vm.buscarPorId(it) } }
    val esEdicion = original != null

    var nombres by rememberSaveable { mutableStateOf(original?.nombres ?: "") }
    var apellidos by rememberSaveable { mutableStateOf(original?.apellidos ?: "") }
    var cedula by rememberSaveable { mutableStateOf(original?.cedula ?: "") }
    var cargo by rememberSaveable { mutableStateOf(original?.cargo ?: "") }
    var departamento by rememberSaveable { mutableStateOf(original?.departamento ?: "") }
    var correo by rememberSaveable { mutableStateOf(original?.correo ?: "") }
    var telefono by rememberSaveable { mutableStateOf(original?.telefono ?: "") }
    var salario by rememberSaveable { mutableStateOf(original?.salario?.let { String.format(java.util.Locale.US, "%.2f", it) } ?: "") }
    // LocalDate no es "saveable" directamente; se guarda como texto ISO
    var fechaIso by rememberSaveable { mutableStateOf(original?.fechaIngreso?.toString() ?: "") }
    val fechaIngreso: LocalDate? = fechaIso.takeIf { it.isNotEmpty() }?.let(LocalDate::parse)

    // Los errores se muestran desde el primer intento de guardar y luego en tiempo real
    var intentoGuardar by rememberSaveable { mutableStateOf(false) }
    var mostrarCalendario by remember { mutableStateOf(false) }

    val datos = DatosFormulario(nombres, apellidos, cedula, cargo, departamento, correo, telefono, salario, fechaIngreso)
    val errores: Map<Campo, String> = if (!intentoGuardar) emptyMap() else {
        ValidadorEmpleado.validar(datos).toMutableMap().apply {
            if (!containsKey(Campo.CEDULA) && vm.cedulaDuplicada(cedula, empleadoId)) {
                put(Campo.CEDULA, "Ya existe un empleado con esta cédula")
            }
        }
    }

    fun guardar() {
        intentoGuardar = true
        val erroresActuales = ValidadorEmpleado.validar(datos)
        if (erroresActuales.isEmpty() && !vm.cedulaDuplicada(cedula, empleadoId)) {
            vm.guardar(datos, empleadoId)
            onGuardado()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (esEdicion) "Editar empleado" else "Registrar empleado") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (errores.isNotEmpty()) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Text(
                        "Revise ${errores.size} campo(s) marcados en rojo.",
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            Seccion("Datos personales")
            CampoTexto("Nombres *", nombres, { nombres = it }, errores[Campo.NOMBRES], capitalizar = true)
            CampoTexto("Apellidos *", apellidos, { apellidos = it }, errores[Campo.APELLIDOS], capitalizar = true)
            CampoTexto(
                "Cédula *", cedula,
                { nuevo -> cedula = nuevo.filter(Char::isDigit).take(10) },
                errores[Campo.CEDULA],
                teclado = KeyboardType.Number,
                ayuda = "${cedula.length}/10 dígitos"
            )

            Seccion("Datos laborales")
            CampoTexto("Cargo *", cargo, { cargo = it }, errores[Campo.CARGO], capitalizar = true)
            SelectorDepartamento(departamento, { departamento = it }, errores[Campo.DEPARTAMENTO])
            CampoTexto(
                "Salario mensual (USD) *", salario,
                { nuevo -> salario = nuevo.filter { it.isDigit() || it == '.' || it == ',' || it == '-' } },
                errores[Campo.SALARIO],
                teclado = KeyboardType.Decimal
            )
            CampoFecha(
                valor = fechaIngreso?.formatear() ?: "",
                error = errores[Campo.FECHA_INGRESO],
                onAbrir = { mostrarCalendario = true }
            )

            Seccion("Contacto")
            CampoTexto("Correo electrónico *", correo, { correo = it.trim() }, errores[Campo.CORREO], teclado = KeyboardType.Email)
            CampoTexto(
                "Teléfono *", telefono,
                { nuevo -> telefono = nuevo.filter(Char::isDigit).take(10) },
                errores[Campo.TELEFONO],
                teclado = KeyboardType.Phone
            )

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onVolver, modifier = Modifier.weight(1f)) { Text("Cancelar") }
                Button(onClick = { guardar() }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Save, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (esEdicion) "Actualizar" else "Guardar")
                }
            }
            Text("* Campos obligatorios", style = MaterialTheme.typography.bodySmall)
        }
    }

    if (mostrarCalendario) {
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = fechaIngreso?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { ms ->
                        fechaIso = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate().toString()
                    }
                    mostrarCalendario = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { mostrarCalendario = false }) { Text("Cancelar") } }
        ) {
            DatePicker(state = estado)
        }
    }
}

@Composable
private fun Seccion(titulo: String) {
    Text(
        titulo,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 6.dp)
    )
}

@Composable
private fun CampoTexto(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    error: String?,
    teclado: KeyboardType = KeyboardType.Text,
    capitalizar: Boolean = false,
    ayuda: String? = null
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = if (error != null || ayuda != null) {
            { Text(error ?: ayuda.orEmpty()) }
        } else null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = teclado,
            capitalization = if (capitalizar) KeyboardCapitalization.Words else KeyboardCapitalization.None
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorDepartamento(seleccion: String, onSeleccion: (String) -> Unit, error: String?) {
    var abierto by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = abierto, onExpandedChange = { abierto = it }) {
        OutlinedTextField(
            value = seleccion,
            onValueChange = {},
            readOnly = true,
            label = { Text("Departamento *") },
            isError = error != null,
            supportingText = if (error != null) {
                { Text(error) }
            } else null,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = abierto) },
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        ExposedDropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            Departamentos.todos.forEach { dep ->
                DropdownMenuItem(
                    text = { Text(dep) },
                    onClick = {
                        onSeleccion(dep)
                        abierto = false
                    }
                )
            }
        }
    }
}

@Composable
private fun CampoFecha(valor: String, error: String?, onAbrir: () -> Unit) {
    // Un campo readOnly no recibe clics normales; se detecta la pulsación con su interactionSource
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    LaunchedEffect(presionado) { if (presionado) onAbrir() }

    OutlinedTextField(
        value = valor,
        onValueChange = {},
        readOnly = true,
        label = { Text("Fecha de ingreso *") },
        placeholder = { Text("dd/mm/aaaa") },
        isError = error != null,
        supportingText = if (error != null) {
                { Text(error) }
            } else null,
        trailingIcon = {
            IconButton(onClick = onAbrir) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = "Elegir fecha")
            }
        },
        interactionSource = interaccion,
        modifier = Modifier.fillMaxWidth()
    )
}
