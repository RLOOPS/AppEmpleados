package ec.edu.indoamerica.appempleados.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import ec.edu.indoamerica.appempleados.data.DatosEjemplo
import ec.edu.indoamerica.appempleados.domain.DatosFormulario
import ec.edu.indoamerica.appempleados.domain.ValidadorEmpleado
import ec.edu.indoamerica.appempleados.model.Empleado

/**
 * Mantiene la lista de empleados en memoria y la comparten las tres pantallas.
 * Al estar en un ViewModel, los datos sobreviven a la rotación de pantalla.
 */
class EmpleadoViewModel : ViewModel() {

    private val _empleados = mutableStateListOf<Empleado>().apply { addAll(DatosEjemplo.empleados) }
    val empleados: List<Empleado> get() = _empleados

    private var siguienteId = (DatosEjemplo.empleados.maxOfOrNull { it.id } ?: 0) + 1

    // Filtros de la lista
    var textoBusqueda by mutableStateOf("")
        private set
    var departamentoFiltro by mutableStateOf<String?>(null)
        private set

    // Mensaje para el Snackbar de la lista (registro, edición, eliminación)
    var mensaje by mutableStateOf<String?>(null)
        private set
    var puedeDeshacer by mutableStateOf(false)
        private set
    private var ultimoEliminado: Pair<Int, Empleado>? = null

    val empleadosFiltrados: List<Empleado>
        get() {
            val texto = textoBusqueda.trim().lowercase()
            return _empleados
                .filter { departamentoFiltro == null || it.departamento == departamentoFiltro }
                .filter {
                    texto.isEmpty() ||
                        it.nombreCompleto.lowercase().contains(texto) ||
                        it.departamento.lowercase().contains(texto) ||
                        it.cedula.contains(texto)
                }
                .sortedBy { it.apellidos }
        }

    val nominaMensual: Double get() = _empleados.sumOf { it.salario }

    fun actualizarBusqueda(texto: String) { textoBusqueda = texto }

    fun seleccionarDepartamento(departamento: String?) {
        // Tocar el chip ya seleccionado lo desactiva
        departamentoFiltro = if (departamentoFiltro == departamento) null else departamento
    }

    fun buscarPorId(id: Int): Empleado? = _empleados.find { it.id == id }

    /** true si otra persona (distinta de idActual) ya tiene esa cédula. */
    fun cedulaDuplicada(cedula: String, idActual: Int?): Boolean =
        _empleados.any { it.cedula == cedula && it.id != idActual }

    /**
     * Guarda un empleado nuevo (idActual == null) o actualiza uno existente.
     * Se asume que el formulario ya pasó por ValidadorEmpleado.
     */
    fun guardar(datos: DatosFormulario, idActual: Int?) {
        val empleado = Empleado(
            id = idActual ?: siguienteId++,
            nombres = datos.nombres.trim(),
            apellidos = datos.apellidos.trim(),
            cedula = datos.cedula,
            cargo = datos.cargo.trim(),
            departamento = datos.departamento,
            correo = datos.correo.trim().lowercase(),
            telefono = datos.telefono,
            salario = ValidadorEmpleado.convertirSalario(datos.salario) ?: 0.0,
            fechaIngreso = datos.fechaIngreso!!
        )
        val indice = _empleados.indexOfFirst { it.id == empleado.id }
        if (indice >= 0) {
            _empleados[indice] = empleado
            publicar("Empleado actualizado", deshacer = false)
        } else {
            _empleados.add(empleado)
            publicar("Empleado registrado", deshacer = false)
        }
    }

    fun eliminar(id: Int) {
        val indice = _empleados.indexOfFirst { it.id == id }
        if (indice < 0) return
        val eliminado = _empleados.removeAt(indice)
        ultimoEliminado = indice to eliminado
        publicar("Se eliminó a ${eliminado.nombreCompleto}", deshacer = true)
    }

    fun deshacerEliminacion() {
        ultimoEliminado?.let { (indice, empleado) ->
            _empleados.add(indice.coerceAtMost(_empleados.size), empleado)
        }
        ultimoEliminado = null
    }

    fun mensajeMostrado() {
        mensaje = null
        puedeDeshacer = false
    }

    private fun publicar(texto: String, deshacer: Boolean) {
        mensaje = texto
        puedeDeshacer = deshacer
    }
}
