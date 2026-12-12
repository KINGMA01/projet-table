package gg.techinfo.p56.table

import gg.techinfo.p56.table.data.Profil
import gg.techinfo.p56.table.data.ProfilDepot
import gg.techinfo.p56.table.data.Recette
import gg.techinfo.p56.table.data.RecetteDepot
import gg.techinfo.p56.table.data.Role
import gg.techinfo.p56.table.ui.ProfilViewModel
import gg.techinfo.p56.table.ui.RecetteViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelTest {
    private val poulet = Recette(
        id = "1",
        nom = "Poulet teriyaki",
        categorie = "Chicken",
        origine = "Japanese",
        instructions = "Cuire.",
        image = "https://exemple.test/poulet.jpg"
    )

    @Before
    fun preparer() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun nettoyer() {
        Dispatchers.resetMain()
    }

    @Test
    fun chercherRemplitLaListe() {
        val viewModel = RecetteViewModel(FauxRecettes(listOf(poulet)))
        viewModel.onMotChange("chicken")
        viewModel.chercher()
        assertEquals("Poulet teriyaki", viewModel.ui.value.recettes.single().nom)
        assertTrue(viewModel.ui.value.rechercheFaite)
        assertNull(viewModel.ui.value.erreur)
    }

    @Test
    fun champVideNeLancePasLaRecherche() {
        val viewModel = RecetteViewModel(FauxRecettes(listOf(poulet)))
        viewModel.onMotChange("   ")
        viewModel.chercher()
        assertTrue(viewModel.ui.value.recettes.isEmpty())
        assertEquals("Écris un ingrédient ou un plat.", viewModel.ui.value.erreur)
    }

    @Test
    fun profilSeCreeSeModifieEtSeSupprime() {
        val depot = FauxProfils()
        val viewModel = ProfilViewModel(depot)
        viewModel.nouveau()
        viewModel.enregistrer("Ada", "", Role.CUISINIER)
        val cree = viewModel.ui.value.profils.single()
        assertEquals("Ada", cree.nom)
        assertEquals(Role.CUISINIER, cree.role)

        viewModel.modifier(cree)
        viewModel.enregistrer("Ada Lovelace", "", Role.HOTE)
        assertEquals("Ada Lovelace", viewModel.ui.value.profils.single().nom)

        viewModel.supprimer(viewModel.ui.value.profils.single())
        assertTrue(viewModel.ui.value.profils.isEmpty())
    }
}

private class FauxRecettes(private val recettes: List<Recette>) : RecetteDepot {
    override suspend fun chercher(mot: String): List<Recette> = recettes
    override suspend fun detail(id: String): Recette? = recettes.find { it.id == id }
}

private class FauxProfils : ProfilDepot {
    private val memoire = mutableListOf<Profil>()
    private var prochain = 1

    override suspend fun tous(): List<Profil> = memoire.toList()

    override suspend fun enregistrer(profil: Profil) {
        if (profil.id == 0) {
            memoire.add(profil.copy(id = prochain++))
        } else {
            val index = memoire.indexOfFirst { it.id == profil.id }
            if (index >= 0) memoire[index] = profil
        }
    }

    override suspend fun supprimer(profil: Profil) {
        memoire.removeAll { it.id == profil.id }
    }
}
