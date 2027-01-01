package com.rumusic.musicchartpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Accent = Color(0xFF2867C7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MusicChartProApp() }
    }
}

@Composable
private fun MusicChartProApp() {
    var page by remember { mutableStateOf("Inicio") }
    var dark by remember { mutableStateOf(false) }
    val scheme = if (dark) darkColorScheme(primary = Color(0xFF8AB4F8))
                 else lightColorScheme(primary = Accent)
    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    val tabs = listOf(
                        Triple("Inicio", Icons.Default.Home, "Inicio"),
                        Triple("Charts", Icons.Default.MusicNote, "Charts"),
                        Triple("Partituras", Icons.Default.Edit, "Partituras"),
                        Triple("Repertorios", Icons.Default.Folder, "Repertorios")
                    )
                    tabs.forEach { (label, icon, route) ->
                        NavigationBarItem(page == route, { page = route },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) })
                    }
                }
            }
        ) { padding ->
            when (page) {
                "Charts" -> ChordEditor(Modifier.padding(padding))
                "Partituras" -> ModulePlaceholder("Editor de partituras",
                    "Pentagrama, claves, notas, silencios, alteraciones y armaduras.",
                    Modifier.padding(padding))
                "Repertorios" -> ModulePlaceholder("Mis repertorios",
                    "Organiza tus charts para ensayos y presentaciones.",
                    Modifier.padding(padding))
                else -> HomeScreen(Modifier.padding(padding), dark,
                    { dark = !dark }, { page = "Charts" }, { page = "Partituras" })
            }
        }
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier, dark: Boolean, onTheme: () -> Unit,
    onCharts: () -> Unit, onScore: () -> Unit
) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("MUSIC CHART PRO", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Tu espacio de trabajo musical", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onTheme) {
                Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, "Cambiar tema")
            }
        }
        OutlinedTextField("", {}, enabled = false, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Buscar canciones o charts...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            shape = RoundedCornerShape(14.dp))
        Text("Crear nuevo", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HomeTile("Nuevo chart", "Acordes por compás", Icons.Default.MusicNote,
                Modifier.weight(1f), onCharts)
            HomeTile("Partitura", "Notación editable", Icons.Default.Edit,
                Modifier.weight(1f), onScore)
        }
        Text("Biblioteca", fontWeight = FontWeight.SemiBold)
        Card {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LibraryMusic, null, tint = Accent)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Mis canciones", fontWeight = FontWeight.Medium)
                    Text("Charts y partituras guardados", fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Text("Proyecto inicial · módulos en desarrollo",
            color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
    }
}

@Composable
private fun HomeTile(title: String, subtitle: String, icon: ImageVector,
                     modifier: Modifier, onClick: () -> Unit) {
    Card(modifier.clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, null, tint = Accent, modifier = Modifier.size(28.dp))
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ChordEditor(modifier: Modifier = Modifier) {
    var song by remember { mutableStateOf("Nueva canción") }
    var key by remember { mutableStateOf("G") }
    var meter by remember { mutableStateOf("4/4") }
    var selected by remember { mutableIntStateOf(0) }
    val measures = remember { mutableStateListOf("G", "D", "Em", "C") }
    val chords = listOf("C", "Cm", "C7", "Cmaj7", "Dm", "Em", "F", "G", "G7", "Am", "Bdim", "Dsus4")

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Editor de acordes", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(song, { song = it }, label = { Text("Nombre de canción") },
            modifier = Modifier.fillMaxWidth(), singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(key, { key = it }, label = { Text("Tonalidad") },
                modifier = Modifier.weight(1f), singleLine = true)
            var menu by remember { mutableStateOf(false) }
            Box(Modifier.weight(1f)) {
                OutlinedButton({ menu = true }, modifier = Modifier.fillMaxWidth()) { Text("Compás $meter") }
                DropdownMenu(menu, { menu = false }) {
                    listOf("2/4", "3/4", "4/4", "6/8", "9/8", "12/8").forEach {
                        DropdownMenuItem(text = { Text(it) }, onClick = { meter = it; menu = false })
                    }
                }
            }
        }
        Text("Compases · selecciona uno", fontWeight = FontWeight.SemiBold)
        LazyVerticalGrid(GridCells.Fixed(2), modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(measures) { index, chord ->
                Card(Modifier.fillMaxWidth().clickable { selected = index },
                    border = if (selected == index) BorderStroke(2.dp, Accent) else null) {
                    Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("COMPÁS ${index + 1}", fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(chord, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Text(if (selected == index) "Seleccionado" else "Tocar para seleccionar",
                            fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Text("Insertar acorde en compás ${selected + 1}", fontWeight = FontWeight.SemiBold)
        LazyVerticalGrid(GridCells.Fixed(4), modifier = Modifier.height(116.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(chords) { _, chord ->
                FilledTonalButton({ measures[selected] = chord },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)) { Text(chord) }
            }
        }
    }
}

@Composable
private fun ModulePlaceholder(title: String, description: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card { Text("Módulo planificado para la siguiente etapa.", Modifier.padding(16.dp)) }
    }
}
