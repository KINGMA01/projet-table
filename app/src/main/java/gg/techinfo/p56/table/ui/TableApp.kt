package gg.techinfo.p56.table.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import gg.techinfo.p56.table.data.Profil

object Route {
    const val RECETTES = "recettes"
    const val DETAIL = "detail"
    const val PROFILS = "profils"
    const val EDITION = "edition"
}

@Composable
fun TableApp(
    grandEcran: Boolean,
    recettes: RecetteViewModel,
    profils: ProfilViewModel,
    navController: NavHostController = rememberNavController()
) {
    val retour by navController.currentBackStackEntryAsState()
    val route = retour?.destination?.route
    val aller: (String) -> Unit = { destination ->
        navController.navigate(destination) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (grandEcran) {
        androidx.compose.foundation.layout.Row {
            NavigationRail {
                NavigationRailItem(
                    selected = route == Route.RECETTES || route == Route.DETAIL,
                    onClick = { aller(Route.RECETTES) },
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Recettes") },
                    label = { Text("Recettes") }
                )
                NavigationRailItem(
                    selected = route == Route.PROFILS || route == Route.EDITION,
                    onClick = { aller(Route.PROFILS) },
                    icon = { Icon(Icons.Filled.Person, contentDescription = "Profils") },
                    label = { Text("Profils") }
                )
            }
            Graphe(navController, grandEcran, recettes, profils, Modifier.weight(1f))
        }
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = route == Route.RECETTES || route == Route.DETAIL,
                        onClick = { aller(Route.RECETTES) },
                        icon = { Icon(Icons.Filled.Home, contentDescription = "Recettes") },
                        label = { Text("Recettes") }
                    )
                    NavigationBarItem(
                        selected = route == Route.PROFILS || route == Route.EDITION,
                        onClick = { aller(Route.PROFILS) },
                        icon = { Icon(Icons.Filled.Person, contentDescription = "Profils") },
                        label = { Text("Profils") }
                    )
                }
            }
        ) { padding ->
            Graphe(navController, grandEcran, recettes, profils, Modifier.padding(padding))
        }
    }
}

@Composable
private fun Graphe(
    navController: NavHostController,
    grandEcran: Boolean,
    recettes: RecetteViewModel,
    profils: ProfilViewModel,
    modifier: Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Route.RECETTES,
        modifier = modifier
    ) {
        composable(Route.RECETTES) {
            EcranRecettes(
                viewModel = recettes,
                grandEcran = grandEcran,
                onOuvrirDetail = { navController.navigate(Route.DETAIL) }
            )
        }
        composable(Route.DETAIL) {
            EcranDetailRecette(
                viewModel = recettes,
                onRetour = { navController.popBackStack() }
            )
        }
        composable(Route.PROFILS) {
            EcranProfils(
                viewModel = profils,
                onAjouter = {
                    profils.nouveau()
                    navController.navigate(Route.EDITION)
                },
                onModifier = { profil: Profil ->
                    profils.modifier(profil)
                    navController.navigate(Route.EDITION)
                }
            )
        }
        composable(Route.EDITION) {
            EcranEdition(
                viewModel = profils,
                onFerme = { navController.popBackStack() }
            )
        }
    }
}
