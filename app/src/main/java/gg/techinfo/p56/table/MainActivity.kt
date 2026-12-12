package gg.techinfo.p56.table

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.lifecycle.viewmodel.compose.viewModel
import gg.techinfo.p56.table.data.ReseauRecetteDepot
import gg.techinfo.p56.table.data.RoomProfilDepot
import gg.techinfo.p56.table.data.TableDatabase
import gg.techinfo.p56.table.ui.ProfilViewModel
import gg.techinfo.p56.table.ui.RecetteViewModel
import gg.techinfo.p56.table.ui.TableApp
import gg.techinfo.p56.table.ui.theme.TableTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val profilDepot = RoomProfilDepot(TableDatabase.obtenir(this).profilDao())
        val recetteDepot = ReseauRecetteDepot()
        setContent {
            val grandEcran = calculateWindowSizeClass(this).widthSizeClass != WindowWidthSizeClass.Compact
            TableTheme {
                val recettes: RecetteViewModel = viewModel(factory = RecetteViewModel.fournir(recetteDepot))
                val profils: ProfilViewModel = viewModel(factory = ProfilViewModel.fournir(profilDepot))
                TableApp(grandEcran = grandEcran, recettes = recettes, profils = profils)
            }
        }
    }
}
