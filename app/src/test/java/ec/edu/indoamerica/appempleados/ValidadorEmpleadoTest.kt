package ec.edu.indoamerica.appempleados

import ec.edu.indoamerica.appempleados.domain.Campo
import ec.edu.indoamerica.appempleados.domain.DatosFormulario
import ec.edu.indoamerica.appempleados.domain.ValidadorEmpleado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Casos correctos e incorrectos de cada validación del formulario. */
class ValidadorEmpleadoTest {

    private val hoy = LocalDate.of(2026, 12, 3)

    private val valido = DatosFormulario(
        nombres = "Luis Alberto",
        apellidos = "Quishpe Andrango",
        cedula = "1729083012",
        cargo = "Guía nativo",
        departamento = "Guianza turística",
        correo = "luis.quishpe@paisajesvivos.ec",
        telefono = "0987654321",
        salario = "620",
        fechaIngreso = LocalDate.of(2024, 6, 15)
    )

    @Test
    fun formularioCompleto_noTieneErrores() {
        assertTrue(ValidadorEmpleado.validar(valido, hoy).isEmpty())
    }

    @Test
    fun formularioVacio_marcaTodosLosCampos() {
        val errores = ValidadorEmpleado.validar(DatosFormulario(), hoy)
        assertEquals(Campo.entries.toSet(), errores.keys)
    }

    @Test
    fun cedula_conMenosDe10Digitos_esInvalida() {
        assertEquals("La cédula debe tener 10 dígitos", ValidadorEmpleado.validarCedula("17290830"))
    }

    @Test
    fun cedula_conLetras_esInvalida() {
        assertEquals("La cédula debe tener 10 dígitos", ValidadorEmpleado.validarCedula("17290A3012"))
    }

    @Test
    fun cedula_conDigitoVerificadorIncorrecto_esInvalida() {
        assertFalse(ValidadorEmpleado.digitoVerificadorCorrecto("1729083013"))
        assertTrue(ValidadorEmpleado.validarCedula("1729083013")!!.contains("verificador"))
    }

    @Test
    fun cedulas_deEjemplo_sonValidas() {
        listOf("1722601810", "1729083012", "1736131861", "1009139096", "1846030821", "1726281940")
            .forEach { assertNull(it, ValidadorEmpleado.validarCedula(it)) }
    }

    @Test
    fun correo_sinArroba_oSinDominio_esInvalido() {
        assertTrue(ValidadorEmpleado.validarCorreo("luis.quishpe.com") != null)
        assertTrue(ValidadorEmpleado.validarCorreo("luis@paisajes") != null)
        assertNull(ValidadorEmpleado.validarCorreo("luis@paisajesvivos.ec"))
    }

    @Test
    fun salario_debeSerNumericoYMayorACero() {
        assertEquals("El salario debe ser numérico", ValidadorEmpleado.validarSalario("abc"))
        assertEquals("El salario debe ser mayor a 0", ValidadorEmpleado.validarSalario("0"))
        assertEquals("El salario debe ser mayor a 0", ValidadorEmpleado.validarSalario("-5"))
        assertNull(ValidadorEmpleado.validarSalario("850,50"))   // acepta coma decimal
    }

    @Test
    fun telefono_debeEmpezarConCero() {
        assertTrue(ValidadorEmpleado.validarTelefono("9912345678") != null)
        assertNull(ValidadorEmpleado.validarTelefono("0991234567"))
        assertNull(ValidadorEmpleado.validarTelefono("022345678"))  // fijo de 9 dígitos
    }

    @Test
    fun nombres_conNumeros_sonInvalidos() {
        assertTrue(ValidadorEmpleado.validarNombre("Luis2", "nombres") != null)
    }

    @Test
    fun fechaFutura_esInvalida() {
        val errores = ValidadorEmpleado.validar(valido.copy(fechaIngreso = hoy.plusDays(1)), hoy)
        assertEquals("La fecha no puede ser futura", errores[Campo.FECHA_INGRESO])
    }
}
