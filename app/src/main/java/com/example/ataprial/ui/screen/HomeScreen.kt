package com.example.ataprial.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Cloud
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ataprial.ui.viewmodel.ClimaViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    onNavegarAUsuarios: () -> Unit,
    onNavegarAGalpones: () -> Unit,
    onNavegarAHistorial: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Text(
            text = "Sistema Ataprial",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Seleccione una opción para continuar",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
        )

        TarjetaClima()

        Spacer(modifier = Modifier.height(24.dp))

        // OPCIÓN 1: Gestión de Usuarios
        OpcionHomeCard(
            titulo = "Gestión de Usuarios",
            descripcion = "Crear y administrar cuentas con roles",
            icono = Icons.Default.PersonAdd,
            onClick = onNavegarAUsuarios,
            habilitado = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // OPCIÓN 2: Galpones
        OpcionHomeCard(
            titulo = "Control de Galpones",
            descripcion = "Monitorear galpones y estado ambiental",
            icono = Icons.Default.Warehouse,
            onClick = onNavegarAGalpones,
            habilitado = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // OPCIÓN 3: Historial / Monitoreo de Sensores
        OpcionHomeCard(
            titulo = "Historial de Sensores",
            descripcion = "Ver registros y métricas ambientales",
            icono = Icons.Default.Sensors,
            onClick = onNavegarAHistorial, //
            habilitado = true //
        )
    }
}

@Composable
fun OpcionHomeCard(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    onClick: () -> Unit,
    habilitado: Boolean
) {
    Card(
        onClick = onClick,
        enabled = habilitado,
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (habilitado) 4.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = if (habilitado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = titulo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (habilitado) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                )
                Text(
                    text = descripcion,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
fun TarjetaClima(climaViewModel: ClimaViewModel = viewModel()) {
    val clima = climaViewModel.clima

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Condiciones meteorológicas", fontWeight = FontWeight.Bold)
                    Text("Melipilla, Chile · Exterior", style = MaterialTheme.typography.bodySmall)
                }
                IconButton(
                    onClick = { climaViewModel.cargarClima() },
                    enabled = !climaViewModel.cargando
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Actualizar clima")
                }
            }
            if (climaViewModel.cargando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            climaViewModel.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                if (clima != null) Text("Se muestra la última consulta disponible.")
                TextButton(onClick = { climaViewModel.cargarClima() }, enabled = !climaViewModel.cargando) {
                    Text("Reintentar")
                }
            }
            if (clima != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Cloud, contentDescription = null, modifier = Modifier.size(42.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("${clima.temperatura} °C", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text(climaViewModel.describirClima(clima.codigoClima))
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${clima.humedad}%", fontWeight = FontWeight.Bold)
                        Text("Humedad exterior", style = MaterialTheme.typography.bodySmall)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${clima.velocidadViento} km/h", fontWeight = FontWeight.Bold)
                        Text("Viento", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Lectura: ${clima.time.replace('T', ' ')}", style = MaterialTheme.typography.bodySmall)
            }
            Text("Fuente: Open-Meteo", style = MaterialTheme.typography.bodySmall)
        }
    }
}
