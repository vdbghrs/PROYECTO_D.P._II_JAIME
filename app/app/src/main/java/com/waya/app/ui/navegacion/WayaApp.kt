package com.waya.app.ui.navegacion

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.waya.app.ui.admin.AdminUsuariosScreen
import com.waya.app.ui.bienvenida.BienvenidaScreen
import com.waya.app.ui.detalle.DetalleScreen
import com.waya.app.ui.itinerarios.ItinerarioDetalleScreen
import com.waya.app.ui.itinerarios.ItinerariosScreen
import com.waya.app.ui.itinerarios.RutaItinerarioScreen
import com.waya.app.ui.lugares.LugaresScreen
import com.waya.app.ui.mapa.MapaScreen
import com.waya.app.ui.perfil.PerfilScreen

// Estructura principal de la app: barra inferior + pantalla actual.
@Composable
fun WayaApp() {
    // El navController recuerda en qué pantalla estamos y el historial para "atrás".
    val navController = rememberNavController()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = { BarraInferior(navController) }
    ) { innerPadding ->
        WayaNavHost(navController, Modifier.padding(innerPadding))
    }
}

// La barra inferior con las 4 pestañas.
@Composable
fun BarraInferior(navController: NavHostController) {
    // Ruta de la pantalla que se ve ahora (se actualiza sola al navegar).
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    NavigationBar {
        pestanas.forEach { pestana ->
            NavigationBarItem(
                selected = pestanaDeRuta(rutaActual) == pestana.ruta,
                onClick = {
                    navController.navigate(pestana.ruta) {
                        // Al cambiar de pestaña no se acumulan pantallas en el historial.
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true  // no abrir dos veces la misma pantalla
                        restoreState = true     // volver a donde se quedó en esa pestaña
                    }
                },
                icon = { Icon(pestana.icono, contentDescription = pestana.titulo) },
                label = { Text(pestana.titulo) }
            )
        }
    }
}

// La lista y el detalle se abren desde Inicio, así que marcan la pestaña Inicio.
// El detalle de un itinerario marca la pestaña Itinerarios.
private fun pestanaDeRuta(ruta: String?): String? = when (ruta) {
    Rutas.LUGARES, Rutas.DETALLE -> Rutas.INICIO
    Rutas.ITINERARIO_DETALLE, Rutas.ITINERARIO_RUTA -> Rutas.ITINERARIOS
    Rutas.ADMIN_USUARIOS -> Rutas.PERFIL
    else -> ruta
}

// Cambia de pestaña igual que al tocar la barra inferior
private fun NavHostController.irAPestana(ruta: String) = navigate(ruta) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

// El mapa de la app: qué pantalla se dibuja para cada ruta.
@Composable
fun WayaNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = Rutas.INICIO,
        modifier = modifier
    ) {
        composable(Rutas.INICIO) {
            BienvenidaScreen(
                onExplorar = { navController.navigate(Rutas.LUGARES) },
                onLugarClick = { id -> navController.navigate(Rutas.detalle(id)) }
            )
        }

        composable(Rutas.LUGARES) {
            LugaresScreen(onLugarClick = { id -> navController.navigate(Rutas.detalle(id)) })
        }

        // El detalle recibe el id del lugar dentro de la ruta: "detalle/3"
        composable(
            route = Rutas.DETALLE,
            arguments = listOf(navArgument("lugarId") { type = NavType.IntType })
        ) { entrada ->
            val lugarId = entrada.arguments?.getInt("lugarId") ?: 0
            DetalleScreen(
                lugarId = lugarId,
                onVolver = { navController.popBackStack() }
            )
        }

        // Módulo 4 (RF-05): mapa con los lugares. Al tocar uno se abre su detalle.
        composable(Rutas.MAPA) {
            MapaScreen(onLugarClick = { id -> navController.navigate(Rutas.detalle(id)) })
        }

        // Módulo 5 (RF-07, RF-08): itinerarios del usuario
        composable(Rutas.ITINERARIOS) {
            ItinerariosScreen(
                onItinerarioClick = { id -> navController.navigate(Rutas.itinerario(id)) },
                onIrAPerfil = { navController.irAPestana(Rutas.PERFIL) }
            )
        }

        composable(
            route = Rutas.ITINERARIO_DETALLE,
            arguments = listOf(navArgument("itinerarioId") { type = NavType.IntType })
        ) { entrada ->
            ItinerarioDetalleScreen(
                itinerarioId = entrada.arguments?.getInt("itinerarioId") ?: 0,
                onLugarClick = { id -> navController.navigate(Rutas.detalle(id)) },
                onRutaOptima = { id -> navController.navigate(Rutas.rutaItinerario(id)) },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = Rutas.ITINERARIO_RUTA,
            arguments = listOf(navArgument("itinerarioId") { type = NavType.IntType })
        ) { entrada ->
            RutaItinerarioScreen(
                itinerarioId = entrada.arguments?.getInt("itinerarioId") ?: 0,
                onVolver = { navController.popBackStack() }
            )
        }

        // Módulo 1 (RF-01) y favoritos (RF-09)
        composable(Rutas.PERFIL) {
            PerfilScreen(
                onLugarClick = { id -> navController.navigate(Rutas.detalle(id)) },
                onAdministrar = { navController.navigate(Rutas.ADMIN_USUARIOS) }
            )
        }

        // RF-14: gestión de usuarios y roles (el backend exige rol administrador)
        composable(Rutas.ADMIN_USUARIOS) {
            AdminUsuariosScreen(onVolver = { navController.popBackStack() })
        }
    }
}
