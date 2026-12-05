package ec.edu.indoamerica.appempleados.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ec.edu.indoamerica.appempleados.model.Departamentos
import ec.edu.indoamerica.appempleados.model.Empleado
import ec.edu.indoamerica.appempleados.ui.components.AvatarIniciales
import ec.edu.indoamerica.appempleados.ui.components.comoDolares
import ec.edu.indoamerica.appempleados.viewmodel.EmpleadoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaEmpleadosScreen(
    vm: EmpleadoViewModel,
    onNuevo: () -> Unit,
    onVerDetalle: (Int) -> Unit,
    onEditar: (Int) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var porEliminar by remember { mutableStateOf<Empleado?>(null) }
    val lista = vm.empleadosFiltrados

    // Muestra el mensaje que deja el ViewModel (guardar, editar o eliminar)
    LaunchedEffect(vm.mensaje) {
        val texto = vm.mensaje ?: return@LaunchedEffect
        val conDeshacer = vm.puedeDeshacer
        val resultado = snackbarHostState.showSnackbar(
            message = texto,
            actionLabel = if (conDeshacer) "Deshacer" else null,
            duration = SnackbarDuration.Short
        )
        if (resultado == SnackbarResult.ActionPerformed) vm.deshacerEliminacion()
        // Se limpia al final: si se limpiara antes, el cambio de clave cancelaría el Snackbar
        vm.mensajeMostrado()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Empleados", fontWeight = FontWeight.Bold)
                        Text(
                            "Paisajes Vivos · Calacalí",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNuevo,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Nuevo") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            OutlinedTextField(
                value = vm.textoBusqueda,
                onValueChange = vm::actualizarBusqueda,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Buscar por nombre, departamento o cédula") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (vm.textoBusqueda.isNotEmpty()) {
                        IconButton(onClick = { vm.actualizarBusqueda("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                singleLine = true
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = vm.departamentoFiltro == null,
                        onClick = { vm.seleccionarDepartamento(null) },
                        label = { Text("Todos") }
                    )
                }
                items(Departamentos.todos) { dep ->
                    FilterChip(
                        selected = vm.departamentoFiltro == dep,
                        onClick = { vm.seleccionarDepartamento(dep) },
                        label = { Text(dep) }
                    )
                }
            }

            ResumenNomina(total = vm.empleados.size, mostrados = lista.size, nomina = vm.nominaMensual)

            if (lista.isEmpty()) {
                ListaVacia()
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(lista, key = { it.id }) { empleado ->
                        TarjetaEmpleado(
                            empleado = empleado,
                            onClick = { onVerDetalle(empleado.id) },
                            onEditar = { onEditar(empleado.id) },
                            onEliminar = { porEliminar = empleado }
                        )
                    }
                }
            }
        }
    }

    porEliminar?.let { empleado ->
        ConfirmarEliminacion(
            nombre = empleado.nombreCompleto,
            onConfirmar = {
                vm.eliminar(empleado.id)
                porEliminar = null
            },
            onCancelar = { porEliminar = null }
        )
    }
}

@Composable
private fun ResumenNomina(total: Int, mostrados: Int, nomina: Double) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Mostrando", style = MaterialTheme.typography.labelMedium)
                Text("$mostrados de $total", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Nómina mensual", style = MaterialTheme.typography.labelMedium)
                Text(nomina.comoDolares(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TarjetaEmpleado(
    empleado: Empleado,
    onClick: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarIniciales(empleado.iniciales, empleado.departamento)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    empleado.nombreCompleto,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(empleado.cargo, style = MaterialTheme.typography.bodyMedium)
                Text(
                    empleado.departamento,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onEditar) {
                Icon(Icons.Filled.Edit, contentDescription = "Editar")
            }
            IconButton(onClick = onEliminar) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Eliminar",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun ListaVacia() {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.PersonSearch, contentDescription = null, modifier = Modifier.padding(8.dp))
        Text("No hay empleados que coincidan", style = MaterialTheme.typography.titleMedium)
        Text("Cambie la búsqueda o el filtro de departamento", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun ConfirmarEliminacion(nombre: String, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancelar,
        icon = { Icon(Icons.Filled.Delete, contentDescription = null) },
        title = { Text("¿Eliminar empleado?") },
        text = { Text("Se eliminará el registro de $nombre.") },
        confirmButton = {
            TextButton(onClick = onConfirmar) {
                Text("Eliminar", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
