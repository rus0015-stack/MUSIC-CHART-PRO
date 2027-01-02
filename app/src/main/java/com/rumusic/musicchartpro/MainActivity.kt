package com.rumusic.musicchartpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MusicChartApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicChartApp() {
    var page by remember { mutableStateOf("Inicio") }
    var dark by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = if (dark) darkColorScheme() else lightColorScheme()
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("MUSIC CHART PRO", fontWeight = FontWeight.Bold)
                            Text("Herramientas para músicos", fontSize = 11.sp)
                        }
                    },
                    actions = {
                        IconButton(onClick = { dark = !dark }) {
                            Icon(
                                if (dark) Icons.Default.LightMode
                                else Icons.Default.DarkMode,
                                contentDescription = "Cambiar tema"
                            )
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    listOf("Inicio", "Charts", "Partituras", "Repertorios").forEach { item ->
                        NavigationBarItem(
                            selected = page == item,
                            onClick = { page = item },
                            icon = {
                                Icon(
                                    when (item) {
                                        "Inicio" -> Icons.Default.Home
                                        "Charts" -> Icons.Default.MusicNote
                                        else -> Icons.Default.LibraryMusic
                                    },
                                    contentDescription = item
                                )
                            },
                            label = { Text(item) }
                        )
                    }
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when (page) {
                    "Inicio" -> HomeScreen { page = it }
                    "Charts" -> ChordChartScreen()
                    "Partituras" -> PlaceholderScreen(
                        "Editor de partituras",
                        "Aquí construiremos el editor de notación musical editable."
                    )
                    else -> PlaceholderScreen(
                        "Mis repertorios",
                        "Organiza tus canciones y presentaciones."
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(onOpen: (String) -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Bienvenido", style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold)
        Text("Crea charts de acordes y partituras en un solo lugar.")

        HomeCard("Editor de charts",
            "Compases individuales con hasta 4 acordes.", "Charts", onOpen)

        HomeCard("Editor de partituras",
            "Escritura musical editable en pentagrama.", "Partituras", onOpen)

        HomeCard("Mis repertorios",
            "Organiza tus canciones y presentaciones.", "Repertorios", onOpen)
    }
}

@Composable
fun HomeCard(
    title: String,
    description: String,
    destination: String,
    onOpen: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onOpen(destination) },
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Abrir →", color = MaterialTheme.colorScheme.primary)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChordChartScreen() {
    var song by remember { mutableStateOf("Nueva canción") }
    var key by remember { mutableStateOf("G") }
    var meter by remember { mutableStateOf("4/4") }
    var selected by remember { mutableIntStateOf(0) }
    var expanded by remember { mutableStateOf(false) }

    val allChords = listOf(
        "C", "Cm", "C7", "Cmaj7", "D", "Dm", "D7",
        "Em", "F", "Fm", "G", "Gm", "G7", "Am", "A7", "Bm", "B7"
    )

    var measures by remember {
        mutableStateOf(listOf("G", "D", "Em", "C", "G", "D", "C", "G"))
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Editor de charts",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold)

        OutlinedTextField(
            song, { song = it },
            label = { Text("Nombre de canción") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                key, { key = it },
                label = { Text("Tonalidad") },
                modifier = Modifier.weight(1f)
            )

            Box(Modifier.weight(1f)) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        meter, {},
                        readOnly = true,
                        label = { Text("Compás") },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        listOf("2/4", "3/4", "4/4", "6/8", "9/8", "12/8").forEach {
                            DropdownMenuItem(
                                text = { Text(it) },
                                onClick = {
                                    meter = it
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Text("Compases", fontWeight = FontWeight.Bold)

        measures.chunked(2).forEachIndexed { rowIndex, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEachIndexed { colIndex, chord ->
                    val index = rowIndex * 2 + colIndex

                    Card(
                        modifier = Modifier.weight(1f).clickable {
                            selected = index
                        },
                        border = BorderStroke(
                            2.dp,
                            if (selected == index)
                                MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("COMPÁS ${index + 1}", fontSize = 10.sp)
                            Text(chord, fontSize = 24.sp,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Text("Selecciona un acorde para el compás ${selected + 1}")

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(allChords) { chord ->
                AssistChip(
                    onClick = {
                        measures = measures.toMutableList().also {
                            it[selected] = chord
                        }
                    },
                    label = { Text(chord) }
                )
            }
        }

        Button(
            onClick = {
                measures = measures + "G"
                selected = measures.lastIndex
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar compás")
        }

        Text(
            "Versión inicial: prepararemos la distribución de hasta cuatro acordes por compás.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun PlaceholderScreen(title: String, description: String) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold)
        Text(description)
        Text("Módulo planificado para la siguiente etapa.",
            color = MaterialTheme.colorScheme.primary)
    }
}
