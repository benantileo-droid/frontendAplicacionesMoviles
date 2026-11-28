package com.example.ataprial.ui.screen

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ataprial.data.model.Granja
import com.example.ataprial.data.model.TipoUsuario
import com.example.ataprial.ui.viewmodel.GranjasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GranjasScreen(
    viewModel: GranjasViewModel,
    rolUsuario: TipoUsuario,
    onGranjaClick: (String) -> Unit,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val listaGranjas by viewModel.granjas.collectAsState()
    var nombreGranja by remember { mutableStateOf("") }
    var ubicacion by remember { mutableStateOf("") }
    var idEditando by remember { mutableStateOf<String?>(null) }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    var granjaAEliminar by remember { mutableStateOf<Granja?>(null) }
    val esJefatura = rolUsuario == TipoUsuario.JEFATURA

    LaunchedEffect(rolUsuario) { viewModel.cargarGranjas() }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Gestión de Granjas") },
            navigationIcon = {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        )
    }) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (esJefatura) {
                item {
                    Text(if (idEditando == null) "Registrar Nueva Granja (Jefatura)" else "Editar Granja", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = nombreGranja,
                        onValueChange = { nombreGranja = it; mensajeError = null },
                        label = { Text("Nombre de la Granja") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        enabled = !viewModel.cargando
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = ubicacion,
                        onValueChange = { ubicacion = it; mensajeError = null },
                        label = { Text("Ubicación (Opcional)") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        enabled = !viewModel.cargando
                    )
                    mensajeError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            viewModel.guardarGranja(idEditando, nombreGranja, ubicacion) { exito, mensaje ->
                                if (exito) {
                                    nombreGranja = ""; ubicacion = ""; idEditando = null; mensajeError = null
                                    Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                                } else mensajeError = mensaje
                            }
                        },
                        enabled = !viewModel.cargando,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (idEditando == null) "Guardar Granja" else "Guardar Cambios") }
                    if (idEditando != null) {
                        TextButton(onClick = { idEditando = null; nombreGranja = ""; ubicacion = ""; mensajeError = null }, enabled = !viewModel.cargando) { Text("Cancelar edición") }
                    }
                    HorizontalDivider(Modifier.padding(vertical = 16.dp))
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Granjas Disponibles (${listaGranjas.size})", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { viewModel.cargarGranjas() }, enabled = !viewModel.cargando) { Text("Actualizar") }
                }
                if (viewModel.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
                viewModel.mensajeError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (!viewModel.cargando && viewModel.mensajeError == null && listaGranjas.isEmpty()) Text("No hay granjas registradas")
            }
            items(items = listaGranjas, key = { it.id }) { granja ->
                Box(modifier = Modifier.animateItem()) {
                    GranjaItemCard(
                        granja = granja,
                        mostrarEliminar = esJefatura,
                        onClick = { onGranjaClick(granja.id) },
                        onEliminar = { granjaAEliminar = granja },
                        onEditar = { idEditando = granja.id; nombreGranja = granja.nombreGranja; ubicacion = granja.ubicacion; mensajeError = null },
                        habilitado = !viewModel.cargando
                    )
                }
            }
        }
    }
    granjaAEliminar?.let { granja ->
        AlertDialog(
            onDismissRequest = { granjaAEliminar = null },
            title = { Text("Eliminar granja") },
            text = { Text("¿Eliminar ${granja.nombreGranja}? Hazlo solo si no tiene galpones asociados.") },
            confirmButton = {
                TextButton(enabled = !viewModel.cargando, onClick = {
                    granjaAEliminar = null
                    viewModel.eliminarGranja(granja.id) { exito, mensaje ->
                        if (exito && idEditando == granja.id) { idEditando = null; nombreGranja = ""; ubicacion = "" }
                        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { granjaAEliminar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun GranjaItemCard(
    granja: Granja,
    mostrarEliminar: Boolean,
    onClick: () -> Unit,
    onEliminar: () -> Unit,
    onEditar: () -> Unit = {},
    habilitado: Boolean = true
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(enabled = habilitado, onClick = onClick),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(granja.nombreGranja, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                if (granja.ubicacion.isNotBlank()) Text(granja.ubicacion, color = Color.Gray, fontSize = 13.sp)
            }
            if (mostrarEliminar) {
                IconButton(enabled = habilitado, onClick = onEditar) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar granja")
                }
                IconButton(enabled = habilitado, onClick = onEliminar) {
                    Icon(Icons.Default.Delete, contentDescription = "Borrar", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
