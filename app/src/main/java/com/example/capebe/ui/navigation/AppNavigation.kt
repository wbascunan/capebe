package com.example.capebe.ui.navigation

import androidx.compose.runtime.Composable
import com.example.capebe.ui.screen.InvitadoScreen
import com.example.capebe.ui.screen.ClimaScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.capebe.ui.screen.ConsentimientoScreen
import com.example.capebe.ui.screen.InicioScreen
import com.example.capebe.ui.screen.LoginScreen
import com.example.capebe.ui.screen.OperadorScreen
import com.example.capebe.ui.screen.PasajerosScreen
import com.example.capebe.ui.screen.RegisterScreen
import com.example.capebe.ui.screen.RegistroPasajeroScreen
import com.example.capebe.ui.screen.RegistroVueloScreen
import com.example.capebe.ui.screen.VuelosScreen
import com.example.capebe.ui.screen.AsignacionScreen
import com.example.capebe.ui.screen.CamaraScreen
import com.example.capebe.ui.screen.EditarPasajeroScreen
import com.example.capebe.ui.screen.PasajerosListaScreen
import com.example.capebe.ui.screen.VuelosListaScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.capebe.model.RolUsuario
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable

object Routes {
    const val INICIO = "inicio"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val OPERADOR = "operador"
    const val PASAJEROS = "pasajeros"
    const val REGISTRO_PASAJERO = "registro_pasajero"
    const val VUELOS = "vuelos"
    const val REGISTRO_VUELO = "registro_vuelo"
    const val CONSENTIMIENTO = "consentimiento"
    const val ASIGNACION = "asignacion"
    const val CAMARA = "camara"
    const val PASAJEROS_LISTA = "pasajeros_lista"
    const val EDITAR_PASAJERO = "editar_pasajero"
    const val VUELOS_LISTA = "vuelos_lista"
    const val CLIMA = "clima"
    const val INVITADO = "invitado"
}

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    // Nombre del usuario que inicio sesion.
    var nombreUsuario by rememberSaveable {
        mutableStateOf("")
    }

    NavHost(
        navController = navController,
        startDestination = Routes.INICIO
    ) {

        composable(Routes.INICIO) {
            InicioScreen(
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN)
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                },
                onLoginSuccess = { nombre, rol ->

                    // El rol determina que panel se abre.
                    val destino = when (rol) {
                        RolUsuario.INVITADO.name -> Routes.INVITADO
                        RolUsuario.COLABORADOR.name -> Routes.OPERADOR
                        else -> null
                    }

                    if (destino != null) {
                        nombreUsuario = nombre

                        navController.navigate(destino) {
                            popUpTo(Routes.LOGIN) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN)
                },
                onNavigateToInicio = {
                    navController.navigate(Routes.INICIO) {
                        popUpTo(Routes.INICIO) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }


        composable(Routes.OPERADOR) {
            OperadorScreen(
                nombreUsuario = nombreUsuario,
                onNavigateToPasajeros = {
                    navController.navigate(Routes.PASAJEROS)
                },
                onNavigateToVuelos = {
                    navController.navigate(Routes.VUELOS)
                },
                onCerrarSesion = {
                    nombreUsuario = ""
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.INICIO) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ---------- Pasajeros ----------

        composable(Routes.PASAJEROS) {
            PasajerosScreen(
                onNavigateToListaPasajeros = {
                    navController.navigate(Routes.PASAJEROS_LISTA)
                },
                onNavigateToRegistroPasajero = {
                    navController.navigate(Routes.REGISTRO_PASAJERO)
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.PASAJEROS_LISTA) {
            PasajerosListaScreen(
                onEditar = { id ->
                    navController.navigate("${Routes.EDITAR_PASAJERO}/$id")
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = "${Routes.EDITAR_PASAJERO}/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entrada ->
            EditarPasajeroScreen(
                pasajeroId = entrada.arguments?.getLong("id") ?: 0L,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.REGISTRO_PASAJERO) {
            RegistroPasajeroScreen(
                onNavigateToConsentimiento = {
                    navController.navigate(Routes.CONSENTIMIENTO)
                },
                onNavigateToPasajeros = { navController.popBackStack() }
            )
        }

        composable(Routes.CONSENTIMIENTO) {
            ConsentimientoScreen(
                onNavigateToPasajeros = {
                    // Tras firmar, mostrar el listado (sin volver al formulario).
                    navController.navigate(Routes.PASAJEROS_LISTA) {
                        popUpTo(Routes.PASAJEROS)
                        launchSingleTop = true
                    }
                },
                onVolver = { navController.popBackStack() }
            )
        }

        // ---------- Vuelos ----------

        composable(Routes.VUELOS) {
            VuelosScreen(
                onNavigateToListaVuelos = {
                    navController.navigate(Routes.VUELOS_LISTA)
                },
                onNavigateToRegistroVuelo = {
                    navController.navigate(Routes.REGISTRO_VUELO)
                },
                onNavigateToAsignacion = {
                    navController.navigate(Routes.ASIGNACION)
                },
                onNavigateToCamara = {
                    navController.navigate(Routes.CAMARA)
                },
                onNavigateToClima = {
                    navController.navigate(Routes.CLIMA)
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.VUELOS_LISTA) {
            VuelosListaScreen(
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.REGISTRO_VUELO) {
            RegistroVueloScreen(
                onNavigateToVuelos = {
                    // Tras registrar, mostrar el listado de vuelos.
                    navController.navigate(Routes.VUELOS_LISTA) {
                        popUpTo(Routes.VUELOS)
                        launchSingleTop = true
                    }
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.ASIGNACION) {
            AsignacionScreen(
                onNavigateToVuelos = { navController.popBackStack() }
            )
        }

        composable(Routes.CAMARA) {
            CamaraScreen(
                onNavigateToVuelos = { navController.popBackStack() }
            )
        }

        composable(Routes.CLIMA) {
            ClimaScreen(
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.INVITADO) {
            InvitadoScreen(
                nombreUsuario = nombreUsuario,
                onCerrarSesion = {
                    nombreUsuario = ""

                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.INICIO) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }


    }
}