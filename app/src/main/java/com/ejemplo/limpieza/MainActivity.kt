package com.ejemplo.limpieza

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LimpiezaTheme {
                LimpiezaApp()
            }
        }
    }
}

// Tema: colores dinámicos de Android 12+ y modo claro/oscuro según el sistema.
@Composable
fun LimpiezaTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val oscuro = isSystemInDarkTheme()
    val colores = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (oscuro) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (oscuro) darkColorScheme() else lightColorScheme()
    }
    MaterialTheme(colorScheme = colores, content = content)
}

enum class Pantalla { INICIO, FOTOS, APPS }

// Datos de ejemplo. La versión real leerá MediaStore (fotos) y PackageManager (apps).
data class FotoDemo(val id: Int)
data class AppDemo(val nombre: String, val detalle: String, val protegida: Boolean)

@Composable
fun LimpiezaApp() {
    var pantalla by remember { mutableStateOf(Pantalla.INICIO) }
    BackHandler(enabled = pantalla != Pantalla.INICIO) { pantalla = Pantalla.INICIO }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        when (pantalla) {
            Pantalla.INICIO -> InicioScreen(
                onFotos = { pantalla = Pantalla.FOTOS },
                onApps = { pantalla = Pantalla.APPS }
            )
            Pantalla.FOTOS -> FotosScreen(onVolver = { pantalla = Pantalla.INICIO })
            Pantalla.APPS -> AppsScreen(onVolver = { pantalla = Pantalla.INICIO })
        }
    }
}

@Composable
fun InicioScreen(onFotos: () -> Unit, onApps: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Limpieza", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("Almacenamiento", style = MaterialTheme.typography.labelLarge)
                Text("Vista previa con datos de ejemplo", style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(16.dp))
        OpcionCard("Fotos por fecha", onFotos)
        Spacer(Modifier.height(8.dp))
        OpcionCard("Apps sin usar", onApps)
    }
}

@Composable
fun OpcionCard(texto: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Text(texto, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(20.dp))
    }
}

@Composable
fun Encabezado(titulo: String, onVolver: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onVolver) { Text("Atrás") }
        Text(titulo, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun FotosScreen(onVolver: () -> Unit) {
    val dias = remember {
        listOf(
            "Hoy, 23 dic" to (1..12).map { FotoDemo(it) },
            "Ayer, 22 dic" to (13..20).map { FotoDemo(it) }
        )
    }
    var seleccionadas by remember { mutableStateOf(setOf<Int>()) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Encabezado("Fotos por fecha", onVolver)
        LazyColumn(Modifier.weight(1f)) {
            items(dias) { (titulo, fotos) ->
                val ids = fotos.map { it.id }
                Column {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(titulo, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        TextButton(onClick = {
                            seleccionadas = if (ids.all { it in seleccionadas }) {
                                seleccionadas - ids.toSet()
                            } else {
                                seleccionadas + ids
                            }
                        }) { Text("Marcar el día") }
                    }
                    ids.chunked(4).forEach { fila ->
                        Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            fila.forEach { id ->
                                val marcada = id in seleccionadas
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (marcada) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .clickable {
                                            seleccionadas = if (marcada) seleccionadas - id else seleccionadas + id
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${seleccionadas.size} seleccionadas", modifier = Modifier.weight(1f))
            Button(
                onClick = { /* TODO: MediaStore.createDeleteRequest con las fotos seleccionadas */ },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Text("Eliminar") }
        }
    }
}

@Composable
fun AppsScreen(onVolver: () -> Unit) {
    val apps = remember {
        listOf(
            AppDemo("Juego de ejemplo", "1,2 GB · hace 8 meses", false),
            AppDemo("App de viajes", "340 MB · hace 7 meses", false),
            AppDemo("Banco", "Protegida", true)
        )
    }
    var marcadas by remember { mutableStateOf(setOf<String>()) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Encabezado("Apps sin usar", onVolver)
        Text(
            "Las protegidas nunca se marcan solas.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(12.dp))
        LazyColumn(Modifier.weight(1f)) {
            items(apps) { app ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(app.nombre, style = MaterialTheme.typography.titleMedium)
                        Text(app.detalle, style = MaterialTheme.typography.bodySmall)
                    }
                    Checkbox(
                        checked = app.nombre in marcadas,
                        enabled = !app.protegida,
                        onCheckedChange = { marcar ->
                            marcadas = if (marcar) marcadas + app.nombre else marcadas - app.nombre
                        }
                    )
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${marcadas.size} seleccionadas", modifier = Modifier.weight(1f))
            Button(
                onClick = { /* TODO: pedir la desinstalación de cada app con ACTION_DELETE */ },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Text("Desinstalar") }
        }
    }
}
