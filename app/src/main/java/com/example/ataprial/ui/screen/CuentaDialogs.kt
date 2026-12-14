package com.example.ataprial.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ataprial.data.model.Usuario
import com.example.ataprial.ui.viewmodel.CuentaViewModel
import com.example.ataprial.ui.viewmodel.NotaViewModel

@Composable
private fun CampoCuenta(valor: String, cambio: (String) -> Unit, etiqueta: String, secreto: Boolean = false, habilitado: Boolean = true) {
    OutlinedTextField(value = valor, onValueChange = cambio, label = { Text(etiqueta) }, singleLine = true,
        modifier = Modifier.fillMaxWidth(), enabled = habilitado,
        visualTransformation = if (secreto) PasswordVisualTransformation() else VisualTransformation.None)
}
@Composable
fun PerfilDialog(usuario: Usuario, cerrar: () -> Unit, cerrarSesion: () -> Unit, vm: CuentaViewModel = viewModel(key = "perfil")) {
    var nombre by remember { mutableStateOf(usuario.nombre) }
    var correo by remember { mutableStateOf(usuario.correo) }
    var clave by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { vm.limpiar() }
    AlertDialog(onDismissRequest = { if (!vm.ocupado) cerrar() }, title = { Text("Editar mi perfil") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CampoCuenta(nombre, { nombre = it }, "Nombre", habilitado = !vm.ocupado)
            CampoCuenta(correo, { correo = it }, "Correo", habilitado = !vm.ocupado)
            CampoCuenta(clave, { clave = it }, "Contraseña actual", true, !vm.ocupado)
            Text("Después de guardar deberás iniciar sesión nuevamente.")
            vm.mensaje?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }, confirmButton = { Button(enabled = !vm.ocupado, onClick = { vm.editar(nombre, correo, clave) { cerrar(); cerrarSesion() } }) { Text("Guardar") } },
        dismissButton = { TextButton(enabled = !vm.ocupado, onClick = cerrar) { Text("Cancelar") } })
}
@Composable
fun GenerarCodigoDialog(cerrar: () -> Unit, vm: CuentaViewModel = viewModel(key = "generar")) {
    var correo by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { vm.limpiar() }
    AlertDialog(onDismissRequest = { if (!vm.ocupado) { vm.limpiar(); cerrar() } }, title = { Text("Recuperación asistida") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Verifica la identidad de la persona antes de generar y entregarle el código. Vence en 15 minutos y solo puede usarse una vez.")
            CampoCuenta(correo, { correo = it }, "Correo del usuario", habilitado = !vm.ocupado)
            vm.mensaje?.let { Text(it) }
            vm.codigoGenerado?.let { codigo -> androidx.compose.foundation.text.selection.SelectionContainer { Text(codigo) } }
        }
    }, confirmButton = { Button(enabled = !vm.ocupado, onClick = { vm.generar(correo) }) { Text("Generar código") } },
        dismissButton = { TextButton(enabled = !vm.ocupado, onClick = { vm.limpiar(); cerrar() }) { Text("Cerrar") } })
}
@Composable
fun RecuperarDialog(cerrar: () -> Unit, vm: CuentaViewModel = viewModel(key = "recuperar")) {
    var correo by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var repetir by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { vm.limpiar() }
    AlertDialog(onDismissRequest = { if (!vm.ocupado) cerrar() }, title = { Text("Recuperar contraseña") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Solicita un código privado a Jefatura.")
            CampoCuenta(correo, { correo = it }, "Correo", habilitado = !vm.ocupado)
            CampoCuenta(codigo, { codigo = it }, "Código de recuperación", habilitado = !vm.ocupado)
            CampoCuenta(clave, { clave = it }, "Nueva contraseña", true, !vm.ocupado)
            CampoCuenta(repetir, { repetir = it }, "Repite contraseña", true, !vm.ocupado)
            vm.mensaje?.let { Text(it) }
        }
    }, confirmButton = { Button(enabled = !vm.ocupado, onClick = { vm.recuperar(correo, codigo, clave, repetir) }) { Text("Restablecer") } },
        dismissButton = { TextButton(enabled = !vm.ocupado, onClick = cerrar) { Text("Cerrar") } })
}
@Composable
fun NotaDialog(usuario: Usuario, cerrar: () -> Unit, vm: NotaViewModel = viewModel(key = "nota-${usuario.id}")) {
    LaunchedEffect(usuario.id) { vm.cargar(usuario.id) }
    AlertDialog(onDismissRequest = { if (!vm.ocupado) cerrar() }, title = { Text("Mi nota local") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Se guarda solo en este dispositivo y no se envía al servidor. No guardes contraseñas ni información sensible.")
            OutlinedTextField(value = vm.texto, onValueChange = vm::cambiar, label = { Text("Nota") }, modifier = Modifier.fillMaxWidth(), enabled = !vm.ocupado, minLines = 3, maxLines = 5)
            vm.mensaje?.let { Text(it) }
            TextButton(enabled = !vm.ocupado, onClick = { vm.eliminar(usuario.id) }) { Text("Eliminar nota") }
        }
    }, confirmButton = { Button(enabled = !vm.ocupado, onClick = { vm.guardar(usuario.id) }) { Text("Guardar") } },
        dismissButton = { TextButton(enabled = !vm.ocupado, onClick = cerrar) { Text("Cerrar") } })
}
