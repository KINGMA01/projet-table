package gg.techinfo.p56.table.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import gg.techinfo.p56.table.data.Profil
import gg.techinfo.p56.table.data.ProfilDepot
import gg.techinfo.p56.table.data.Recette
import gg.techinfo.p56.table.data.RecetteDepot
import gg.techinfo.p56.table.data.Role
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecetteUiState(
    val mot: String = "chicken",
    val recettes: List<Recette> = emptyList(),
    val choisie: Recette? = null,
    val chargement: Boolean = false,
    val erreur: String? = null,
    val rechercheFaite: Boolean = false
)

class RecetteViewModel(private val depot: RecetteDepot) : ViewModel() {
    private val _ui = MutableStateFlow(RecetteUiState())
    val ui: StateFlow<RecetteUiState> = _ui.asStateFlow()

    fun onMotChange(valeur: String) {
        _ui.update { it.copy(mot = valeur) }
    }

    fun chercher() {
        val mot = _ui.value.mot.trim()
        if (mot.isEmpty()) {
            _ui.update { it.copy(erreur = "Écris un ingrédient ou un plat.", rechercheFaite = false) }
            return
        }
        viewModelScope.launch {
            _ui.update { it.copy(chargement = true, erreur = null) }
            val resultat = runCatching { depot.chercher(mot) }
            _ui.update { etat ->
                resultat.fold(
                    onSuccess = { liste ->
                        etat.copy(chargement = false, recettes = liste, rechercheFaite = true, erreur = null)
                    },
                    onFailure = { erreur ->
                        etat.copy(
                            chargement = false,
                            recettes = emptyList(),
                            rechercheFaite = true,
                            erreur = erreur.message ?: "Erreur réseau"
                        )
                    }
                )
            }
        }
    }

    fun choisir(recette: Recette) {
        _ui.update { it.copy(choisie = recette) }
        viewModelScope.launch {
            val complet = runCatching { depot.detail(recette.id) }.getOrNull()
            if (complet != null) {
                _ui.update { it.copy(choisie = complet) }
            }
        }
    }

    companion object {
        fun fournir(depot: RecetteDepot): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RecetteViewModel(depot) as T
                }
            }
    }
}

data class ProfilUiState(
    val profils: List<Profil> = emptyList(),
    val enEdition: Profil? = null,
    val message: String? = null
)

class ProfilViewModel(private val depot: ProfilDepot) : ViewModel() {
    private val _ui = MutableStateFlow(ProfilUiState())
    val ui: StateFlow<ProfilUiState> = _ui.asStateFlow()

    init {
        recharger()
    }

    fun recharger() {
        viewModelScope.launch {
            _ui.update { it.copy(profils = depot.tous()) }
        }
    }

    fun nouveau() {
        _ui.update { it.copy(enEdition = Profil(), message = null) }
    }

    fun modifier(profil: Profil) {
        _ui.update { it.copy(enEdition = profil, message = null) }
    }

    fun fermerEdition() {
        _ui.update { it.copy(enEdition = null, message = null) }
    }

    fun enregistrer(nom: String, photo: String, role: Role) {
        viewModelScope.launch {
            if (nom.isBlank()) {
                _ui.update { it.copy(message = "Le nom est obligatoire.") }
                return@launch
            }
            val id = _ui.value.enEdition?.id ?: 0
            depot.enregistrer(Profil(id = id, nom = nom.trim(), photo = photo, role = role))
            _ui.update { it.copy(profils = depot.tous(), enEdition = null, message = null) }
        }
    }

    fun supprimer(profil: Profil) {
        viewModelScope.launch {
            depot.supprimer(profil)
            _ui.update { it.copy(profils = depot.tous(), enEdition = null) }
        }
    }

    companion object {
        fun fournir(depot: ProfilDepot): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ProfilViewModel(depot) as T
                }
            }
    }
}
