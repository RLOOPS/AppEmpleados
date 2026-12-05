package ec.edu.indoamerica.appempleados.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ec.edu.indoamerica.appempleados.ui.screens.DetalleEmpleadoScreen
import ec.edu.indoamerica.appempleados.ui.screens.FormularioEmpleadoScreen
import ec.edu.indoamerica.appempleados.ui.screens.ListaEmpleadosScreen
import ec.edu.indoamerica.appempleados.viewmodel.EmpleadoViewModel

@Composable
fun AppNavHost(vm: EmpleadoViewModel = viewModel()) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Rutas.LISTA) {

        composable(Rutas.LISTA) {
            ListaEmpleadosScreen(
                vm = vm,
                onNuevo = { navController.navigate(Rutas.formulario()) },
                onVerDetalle = { id -> navController.navigate(Rutas.detalle(id)) },
                onEditar = { id -> navController.navigate(Rutas.formulario(id)) }
            )
        }

        composable(
            route = Rutas.DETALLE,
            arguments = listOf(navArgument(Rutas.ARG_ID) { type = NavType.IntType })
        ) { entrada ->
            val id = entrada.arguments?.getInt(Rutas.ARG_ID) ?: -1
            DetalleEmpleadoScreen(
                vm = vm,
                empleadoId = id,
                onVolver = { navController.popBackStack() },
                onEditar = { navController.navigate(Rutas.formulario(id)) },
                onEliminado = { navController.popBackStack(Rutas.LISTA, inclusive = false) }
            )
        }

        composable(
            route = Rutas.FORMULARIO,
            arguments = listOf(navArgument(Rutas.ARG_ID) {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { entrada ->
            val id = entrada.arguments?.getInt(Rutas.ARG_ID) ?: -1
            FormularioEmpleadoScreen(
                vm = vm,
                empleadoId = id.takeIf { it > 0 },
                onVolver = { navController.popBackStack() },
                onGuardado = { navController.popBackStack(Rutas.LISTA, inclusive = false) }
            )
        }
    }
}
