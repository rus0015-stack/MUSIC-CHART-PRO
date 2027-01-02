
package com.rumusic.musicchartpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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

data class ChartSlot(
    val chord: String = "",
    val figure: String = "♩"
)

data class ChartMeasure(
    val section: String = "INTRO",
    val slots: List<ChartSlot> = List(4) { ChartSlot() },
    val repeatStart: Boolean = false,
    val repeatEnd: Boolean = false,
    val repeatCount: Int = 2
)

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
                    listOf("Inicio", "Charts", "Partituras", "Repertorios").forEach {
                        NavigationBarItem(
                            selected = page == it,
                            onClick = { page = it },
                            icon = {
                                Icon(
                                    when (it) {
                                        "Inicio" -> Icons.Default.Home
                                        "Charts" -> Icons.Default.MusicNote
                                        else -> Icons.Default.LibraryMusic
                                    },
                                    contentDescription = it
                                )
                            },
                            label = { Text(it) }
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
                        "Aquí construiremos el editor completo de notación musical."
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
        Text("Crea charts de acordes y partituras.")

        HomeCard("Editor de charts",
            "Compases, acordes, ritmo y estructura.", "Charts", onOpen)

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
    var song by remember { mutableStateOf("") }
    var singer by remember { mutableStateOf("") }
    var bpm by remember { mutableStateOf("120") }
    var key by remember { mutableStateOf("C") }
    var meter by remember { mutableStateOf("4/4") }
    var currentSection by remember { mutableStateOf("INTRO") }

    var meterExpanded by remember { mutableStateOf(false) }
    var sectionExpanded by remember { mutableStateOf(false) }

    var measures by remember {
        mutableStateOf(List(4) { ChartMeasure() })
    }

    var editingSlot by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var dialogChord by remember { mutableStateOf("") }
    var dialogFigure by remember { mutableStateOf("♩") }

    val sections = listOf(
        "INTRO", "VERSO", "PRE-CORO", "CORO",
        "PUENTE", "INTERLUDIO", "SOLO", "FINAL"
    )

    val roots = listOf(
        "C", "C#", "Db", "D", "D#", "Eb", "E",
        "F", "F#", "Gb", "G", "G#", "Ab",
        "A", "A#", "Bb", "B"
    )

    val qualities = listOf(
        "", "m", "7", "maj7", "m7",
        "sus2", "sus4", "7sus4",
        "add9", "6", "m6", "6/9",
        "9", "maj9", "m9", "m7b5",
        "11", "m11", "13", "maj13",
        "dim", "dim7", "aug", "7b9", "7#9"
    )

    val allChords = roots.flatMap { root ->
        qualities.map { quality -> root + quality }
    } + listOf(
        "C/E", "G/B", "D/F#", "F/A", "Am/G",
        "Cmaj7/G", "G7/B", "Dsus4/A"
    )

    val figures = listOf(
        "♩" to "Negra",
        "♪" to "Corchea",
        "𝅗𝅥" to "Blanca",
        "𝅝" to "Redonda",
        "♬" to "Dos corcheas",
        "𝅘𝅥𝅯" to "Semicorchea",
        "𝄽" to "Silencio de negra",
        "𝄾" to "Silencio de corchea",
        "𝄼" to "Silencio de blanca",
        "𝄻" to "Silencio de redonda"
    )

    Column(
        Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Nuevo chart",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = song,
            onValueChange = { song = it },
            label = { Text("Nombre de la canción") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = singer,
            onValueChange = { singer = it },
            label = { Text("Cantante o grupo") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = bpm,
                onValueChange = { bpm = it.filter(Char::isDigit) },
                label = { Text("BPM") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            OutlinedTextField(
                value = key,
                onValueChange = { key = it },
                label = { Text("Tonalidad") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        ExposedDropdownMenuBox(
            expanded = meterExpanded,
            onExpandedChange = { meterExpanded = it }
        ) {
            OutlinedTextField(
                value = meter,
                onValueChange = {},
                readOnly = true,
                label = { Text("Compás musical") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(meterExpanded)
                },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = meterExpanded,
                onDismissRequest = { meterExpanded = false }
            ) {
                listOf("2/4", "3/4", "4/4", "5/4", "6/8", "9/8", "12/8").forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = {
                            meter = it
                            meterExpanded = false
                        }
                    )
                }
            }
        }

        HorizontalDivider()

        Text("Estructura de la canción", fontWeight = FontWeight.Bold)

        ExposedDropdownMenuBox(
            expanded = sectionExpanded,
            onExpandedChange = { sectionExpanded = it }
        ) {
            OutlinedTextField(
                value = currentSection,
                onValueChange = {},
                readOnly = true,
                label = { Text("Sección que vas a agregar") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(sectionExpanded)
                },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = sectionExpanded,
                onDismissRequest = { sectionExpanded = false }
            ) {
                sections.forEach { section ->
                    DropdownMenuItem(
                        text = { Text(section) },
                        onClick = {
                            currentSection = section
                            sectionExpanded = false
                        }
                    )
                }
            }
        }

        Button(
            onClick = {
                measures = measures + ChartMeasure(section = currentSection)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar compás de $currentSection")
        }

        HorizontalDivider()

        Text("Vista del chart", fontWeight = FontWeight.Bold)
        Text(
            "${song.ifBlank { "Nueva canción" }}  •  ${bpm.ifBlank { "—" }} BPM  •  $key  •  $meter",
            style = MaterialTheme.typography.bodySmall
        )

        measures.forEachIndexed { measureIndex, measure ->
            if (measureIndex == 0 ||
                measures[measureIndex - 1].section != measure.section
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        measure.section,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(
                    Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "COMPÁS ${measureIndex + 1}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row {
                            TextButton(onClick = {
                                measures = measures.toMutableList().also {
                                    it[measureIndex] = measure.copy(
                                        repeatStart = !measure.repeatStart
                                    )
                                }
                            }) {
                                Text(if (measure.repeatStart) "Inicio ✓" else "Inicio |:")
                            }

                            TextButton(onClick = {
                                measures = measures.toMutableList().also {
                                    it[measureIndex] = measure.copy(
                                        repeatEnd = !measure.repeatEnd
                                    )
                                }
                            }) {
                                Text(if (measure.repeatEnd) "Final ✓" else ":| Final")
                            }
                        }
                    }

                    if (measure.repeatStart || measure.repeatEnd) {
                        Text(
                            buildString {
                                if (measure.repeatStart) append("|:")
                                if (measure.repeatEnd) append("  :| ×${measure.repeatCount}")
                            },
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        measure.slots.forEachIndexed { slotIndex, slot ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        editingSlot = measureIndex to slotIndex
                                        dialogChord = slot.chord
                                        dialogFigure = slot.figure
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor =
                                        if (slot.chord.isNotBlank())
                                            MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        slot.chord.ifBlank { "—" },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(slot.figure, fontSize = 23.sp)
                                    Text("${slotIndex + 1}", fontSize = 9.sp)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Toca una posición para editar",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = {
                                measures = measures.toMutableList().also {
                                    it.removeAt(measureIndex)
                                }
                            }
                        ) {
                            Text("Eliminar compás")
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                measures = measures + ChartMeasure(section = currentSection)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("＋ Agregar otro compás")
        }

        Text(
            "Los acordes se muestran escritos. No se utilizan diagramas de guitarra.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    editingSlot?.let { position ->
        AlertDialog(
            onDismissRequest = { editingSlot = null },
            title = { Text("Editar posición del compás") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = dialogChord,
                        onValueChange = { dialogChord = it },
                        label = { Text("Nombre del acorde") },
                        placeholder = { Text("Ej. Cmaj9, Dsus4, F#m7") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("Acordes disponibles", fontWeight = FontWeight.Bold)

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        items(allChords) { chord ->
                            AssistChip(
                                onClick = { dialogChord = chord },
                                label = { Text(chord) }
                            )
                        }
                    }

                    Text("Figura o ritmo", fontWeight = FontWeight.Bold)

                    figures.forEach { (symbol, name) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { dialogFigure = symbol }
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = dialogFigure == symbol,
                                onClick = { dialogFigure = symbol }
                            )
                            Text("$symbol  $name")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val measureIndex = position.first
                    val slotIndex = position.second
                    measures = measures.toMutableList().also { list ->
                        val measure = list[measureIndex]
                        val slots = measure.slots.toMutableList()
                        slots[slotIndex] = ChartSlot(dialogChord.trim(), dialogFigure)
                        list[measureIndex] = measure.copy(slots = slots)
                    }
                    editingSlot = null
                }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSlot = null }) {
                    Text("Cancelar")
                }
            }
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
        Text(
            "Módulo planificado para la siguiente etapa.",
            color = MaterialTheme.colorScheme.primary
        )
    }
}
