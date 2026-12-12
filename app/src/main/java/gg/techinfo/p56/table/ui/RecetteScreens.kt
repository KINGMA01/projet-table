package gg.techinfo.p56.table.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import gg.techinfo.p56.table.data.Recette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranRecettes(
    viewModel: RecetteViewModel,
    grandEcran: Boolean,
    onOuvrirDetail: () -> Unit
) {
    val etat by viewModel.ui.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar(title = { Text("Recettes") }) }) { padding ->
        if (grandEcran) {
            Row(Modifier.fillMaxSize().padding(padding)) {
                ColonneRecherche(
                    etat = etat,
                    viewModel = viewModel,
                    onChoisir = viewModel::choisir,
                    modifier = Modifier.weight(1f)
                )
                ColonneDetail(recette = etat.choisie, onRetour = null, modifier = Modifier.weight(1f))
            }
        } else {
            ColonneRecherche(
                etat = etat,
                viewModel = viewModel,
                onChoisir = { recette ->
                    viewModel.choisir(recette)
                    onOuvrirDetail()
                },
                modifier = Modifier.fillMaxSize().padding(padding)
            )
        }
    }
}

@Composable
private fun ColonneRecherche(
    etat: RecetteUiState,
    viewModel: RecetteViewModel,
    onChoisir: (Recette) -> Unit,
    modifier: Modifier
) {
    Column(modifier.padding(16.dp)) {
        OutlinedTextField(
            value = etat.mot,
            onValueChange = viewModel::onMotChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Plat ou ingrédient") },
            singleLine = true
        )
        Button(onClick = viewModel::chercher, modifier = Modifier.padding(top = 8.dp)) {
            Text("Chercher")
        }
        when {
            etat.chargement -> CircularProgressIndicator(Modifier.padding(top = 16.dp))
            etat.erreur != null -> Text(etat.erreur, modifier = Modifier.padding(top = 16.dp))
            !etat.rechercheFaite -> Text("Cherche un plat, par exemple chicken.", modifier = Modifier.padding(top = 16.dp))
            etat.recettes.isEmpty() -> Text("Aucune recette.", modifier = Modifier.padding(top = 16.dp))
            else -> ListeRecettes(etat.recettes, onChoisir)
        }
    }
}

@Composable
private fun ColumnScope.ListeRecettes(recettes: List<Recette>, onChoisir: (Recette) -> Unit) {
    LazyColumn(
        modifier = Modifier.weight(1f).padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(recettes, key = { it.id }) { recette ->
            CarteRecette(recette = recette, onClick = { onChoisir(recette) })
        }
    }
}

@Composable
fun CarteRecette(recette: Recette, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column {
            if (recette.image.isNotBlank()) {
                AsyncImage(
                    model = recette.image,
                    contentDescription = recette.nom,
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    contentScale = ContentScale.Crop
                )
            }
            Column(Modifier.padding(16.dp)) {
                Text(recette.nom, style = MaterialTheme.typography.titleMedium)
                Text("${recette.categorie} · ${recette.origine}")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranDetailRecette(viewModel: RecetteViewModel, onRetour: () -> Unit) {
    val etat by viewModel.ui.collectAsStateWithLifecycle()
    ColonneDetail(recette = etat.choisie, onRetour = onRetour, modifier = Modifier.fillMaxSize())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColonneDetail(recette: Recette?, onRetour: (() -> Unit)?, modifier: Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(recette?.nom ?: "Détail") },
                navigationIcon = {
                    if (onRetour != null) {
                        IconButton(onClick = onRetour) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Retour")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            if (recette == null) {
                Text("Choisis une recette.")
            } else {
                if (recette.image.isNotBlank()) {
                    AsyncImage(
                        model = recette.image,
                        contentDescription = recette.nom,
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentScale = ContentScale.Crop
                    )
                }
                Text("${recette.categorie} · ${recette.origine}", modifier = Modifier.padding(vertical = 12.dp))
                Text(recette.instructions.ifBlank { "Instructions indisponibles." })
            }
        }
    }
}
