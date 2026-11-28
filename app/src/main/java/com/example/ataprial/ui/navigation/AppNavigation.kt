package com.example.ataprial.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ataprial.data.model.TipoUsuario
import com.example.ataprial.ui.screen.GalponesScreen
import com.example.ataprial.ui.screen.GranjasScreen
import com.example.ataprial.ui.screen.HistorialSensoresScreen
import com.example.ataprial.ui.screen.HomeScreen
import com.example.ataprial.ui.screen.LoginScreen
import com.example.ataprial.ui.screen.UsuarioScreen
import com.example.ataprial.ui.viewmodel.GalponesViewModel
import com.example.ataprial.ui.viewmodel.GranjasViewModel
import com.example.ataprial.ui.viewmodel.UsuarioViewModel

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val usuarioViewModel: UsuarioViewModel = viewModel()

    val galponesViewModel: GalponesViewModel = viewModel()

    val granjasViewModel: GranjasViewModel = viewModel()

    val usuarioActual =
        usuarioViewModel.usuarioLogueado.collectAsState().value

    val rol = usuarioActual?.rol ?: TipoUsuario.OPERARIO

    NavHost(
        navController = navController,
        startDestination = AppRoutes.LOGIN
    ) {

        // LOGIN

        composable(route = AppRoutes.LOGIN) {

            LoginScreen(
                viewModel = usuarioViewModel,

                onLoginSuccess = {

                    navController.navigate(AppRoutes.HOME) {

                        popUpTo(AppRoutes.LOGIN) {
                            inclusive = true
                        }
                    }
                },

                onNavigateToRegister = {

                    navController.navigate(AppRoutes.USUARIOS)
                }
            )
        }

        // MENU PRINCIPAL

        composable(route = AppRoutes.HOME) {

            HomeScreen(

                onNavegarAUsuarios = {

                    navController.navigate(AppRoutes.USUARIOS)
                },

                onNavegarAGalpones = {

                    navController.navigate(AppRoutes.GRANJAS)
                },

                onNavegarAHistorial = {

                    galponesViewModel.establecerGranjaActiva("")

                    navController.navigate(
                        AppRoutes.HISTORIAL_SENSORES
                    )
                }
            )
        }

        // USUARIOS

        composable(route = AppRoutes.USUARIOS) {

            UsuarioScreen(

                viewModel = usuarioViewModel,

                onCerrarSesion = {

                    navController.navigate(AppRoutes.LOGIN) {

                        popUpTo(AppRoutes.HOME) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // GRANJAS

        composable(route = AppRoutes.GRANJAS) {

            GranjasScreen(

                viewModel = granjasViewModel,

                rolUsuario = rol,

                onGranjaClick = { idGranja ->

                    navController.navigate(
                        "${AppRoutes.GALPONES}/$idGranja"
                    )
                },

                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        // GALPONES

        composable(

            route = "${AppRoutes.GALPONES}/{granjaId}",

            arguments = listOf(

                navArgument("granjaId") {
                    type = NavType.StringType
                }
            )

        ) { backStackEntry ->

            val granjaId =
                backStackEntry.arguments
                    ?.getString("granjaId")
                    ?: "GRANJA-01"

            GalponesScreen(

                viewModel = galponesViewModel,

                rolUsuario = rol,

                granjaId = granjaId,

                onVolver = {

                    navController.popBackStack()
                },

                onNavegarAHistorial = {

                    navController.navigate(
                        AppRoutes.HISTORIAL_SENSORES
                    )
                }
            )
        }

        // HISTORIAL DE MEDICIONES

        composable(
            route = AppRoutes.HISTORIAL_SENSORES
        ) {

            HistorialSensoresScreen(

                viewModel = galponesViewModel,

                onVolver = {

                    navController.popBackStack()
                }
            )
        }
    }
}