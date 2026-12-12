package gg.techinfo.p56.table

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class NavigationTest {
    @get:Rule
    val regle = createAndroidComposeRule<MainActivity>()

    @Test
    fun troisEcransRecettesProfilsEdition() {
        regle.onNodeWithText("Cherche un plat, par exemple chicken.").assertIsDisplayed()
        regle.onNodeWithText("Profils").performClick()
        regle.onNodeWithText("Profils enregistrés").assertIsDisplayed()
        regle.onNodeWithText("Ajouter un profil").performClick()
        regle.onNodeWithText("Enregistrer").assertIsDisplayed()
        regle.onNodeWithText("Nouveau profil").assertIsDisplayed()
    }
}
