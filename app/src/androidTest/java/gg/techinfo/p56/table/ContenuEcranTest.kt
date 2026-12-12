package gg.techinfo.p56.table

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import gg.techinfo.p56.table.data.Recette
import gg.techinfo.p56.table.ui.CarteRecette
import gg.techinfo.p56.table.ui.theme.TableTheme
import org.junit.Rule
import org.junit.Test

class ContenuEcranTest {
    @get:Rule
    val regle = createAndroidComposeRule<MainActivity>()

    @Test
    fun lEcranDeRechercheAfficheLeChampEtLeBouton() {
        regle.onNodeWithText("Plat ou ingrédient").assertIsDisplayed()
        regle.onNodeWithText("Chercher").assertIsDisplayed()
    }

    @Test
    fun laCarteAfficheLeNomDuPlat() {
        val recette = Recette(
            id = "1",
            nom = "Poulet teriyaki",
            categorie = "Chicken",
            origine = "Japanese",
            instructions = "Cuire.",
            image = ""
        )
        regle.setContent {
            TableTheme {
                CarteRecette(recette = recette, onClick = {})
            }
        }
        regle.onNodeWithText("Poulet teriyaki").assertIsDisplayed()
        regle.onNodeWithText("Chicken · Japanese").assertIsDisplayed()
    }
}
