package gg.techinfo.p56.table.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import gg.techinfo.p56.table.data.Profil
import gg.techinfo.p56.table.data.Role

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranProfils(
    viewModel: ProfilViewModel,
    onAjouter: () -> Unit,
    onModifier: (Profil) -> Unit
) {
    val etat by viewModel.ui.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar(title = { Text("Profils enregistrés") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Button(onClick = onAjouter) { Text("Ajouter un profil") }
            if (etat.profils.isEmpty()) {
                Text("Aucun profil. Ajoute le premier.", modifier = Modifier.padding(top = 16.dp))
            } else {
                ListeProfils(etat.profils, onModifier, viewModel::supprimer)
            }
        }
    }
}

@Composable
private fun ColumnScope.ListeProfils(
    profils: List<Profil>,
    onModifier: (Profil) -> Unit,
    onSupprimer: (Profil) -> Unit
) {
    LazyColumn(
        modifier = Modifier.weight(1f).padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(profils, key = { it.id }) { profil ->
            CarteProfil(profil = profil, onClick = { onModifier(profil) }, onSupprimer = { onSupprimer(profil) })
        }
    }
}

@Composable
fun CarteProfil(profil: Profil, onClick: () -> Unit, onSupprimer: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(profil.nom, style = MaterialTheme.typography.titleMedium)
                Text(profil.role.name)
            }
            OutlinedButton(onClick = onSupprimer) { Text("Supprimer") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranEdition(
    viewModel: ProfilViewModel,
    onFerme: () -> Unit
) {
    val etat by viewModel.ui.collectAsStateWithLifecycle()
    val depart = etat.enEdition ?: Profil()
    var nom by remember(depart.id) { mutableStateOf(depart.nom) }
    var photo by remember(depart.id) { mutableStateOf(depart.photo) }
    var role by remember(depart.id) { mutableStateOf(depart.role) }
    var menuOuvert by remember { mutableStateOf(false) }
    val contexte = LocalContext.current

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) photo = encoderPhoto(bitmap)
    }
    val galerie = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        contexte.contentResolver.openInputStream(uri)?.use { flux ->
            BitmapFactory.decodeStream(flux)?.let { photo = encoderPhoto(it) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (depart.id == 0) "Nouveau profil" else "Modifier le profil") },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.fermerEdition()
                        onFerme()
                    }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val apercu = decoderPhoto(photo)
            if (apercu != null) {
                Image(
                    bitmap = apercu.asImageBitmap(),
                    contentDescription = "Photo du profil",
                    modifier = Modifier.size(120.dp).clip(RoundedCornerShape(12.dp))
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { camera.launch(null) }) { Text("Caméra") }
                OutlinedButton(onClick = { galerie.launch("image/*") }) { Text("Galerie") }
            }
            OutlinedTextField(
                value = nom,
                onValueChange = { nom = it },
                label = { Text("Nom") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            ExposedDropdownMenuBox(expanded = menuOuvert, onExpandedChange = { menuOuvert = it }) {
                TextField(
                    value = role.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Rôle") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuOuvert) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = menuOuvert, onDismissRequest = { menuOuvert = false }) {
                    Role.values().forEach { choix ->
                        DropdownMenuItem(
                            text = { Text(choix.name) },
                            onClick = {
                                role = choix
                                menuOuvert = false
                            }
                        )
                    }
                }
            }
            etat.message?.let { Text(it) }
            Button(onClick = {
                if (nom.isBlank()) {
                    viewModel.enregistrer(nom, photo, role)
                } else {
                    viewModel.enregistrer(nom, photo, role)
                    onFerme()
                }
            }) { Text("Enregistrer") }
            if (depart.id != 0) {
                OutlinedButton(onClick = {
                    viewModel.supprimer(depart)
                    onFerme()
                }) { Text("Supprimer") }
            }
        }
    }
}
