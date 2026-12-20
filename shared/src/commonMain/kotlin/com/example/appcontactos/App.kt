package com.example.appcontactos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun App(navegador: Navegador) {
    val gestor = remember { GestorContactos() }
    val avisos = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var pendiente by remember { mutableStateOf<Contacto?>(null) }

    fun avisa(mensaje: String) {
        scope.launch { avisos.showSnackbar(mensaje) }
    }

    MaterialTheme {
        Scaffold(snackbarHost = { SnackbarHost(avisos) }) { margen ->
            Box(Modifier.fillMaxSize().padding(margen).padding(20.dp)) {
                when (val destino = navegador.actual) {
                    Destino.Lista -> ListaContactos(gestor, navegador) { pendiente = it }
                    is Destino.Detalle -> DetalleContacto(
                        gestor.busca(destino.idContacto), { navegador.vuelve() },
                        { navegador.navega(Destino.Edicion(destino.idContacto)) }, { pendiente = it },
                    )
                    is Destino.Edicion -> key(destino) {
                        val id = destino.idContacto
                        val anterior = id?.let(gestor::busca)
                        if (id != null && anterior == null) {
                            DetalleContacto(null, { navegador.vuelve() }, {}, {})
                        } else {
                            Formulario(anterior, { navegador.vuelve() }) { datos ->
                                val guardado = if (id == null) gestor.agrega(datos) else gestor.modifica(id, datos)
                                if (guardado != null) {
                                    gestor.selecciona(guardado.id)
                                    navegador.vuelveAlInicio()
                                    navegador.sustituye(Destino.Detalle(guardado.id))
                                    avisa(if (id == null) "Contacto añadido" else "Cambios guardados")
                                }
                            }
                        }
                    }
                }
            }
        }
        pendiente?.let { contacto ->
            AlertDialog(
                onDismissRequest = { pendiente = null },
                title = { Text("¿Eliminar el contacto?") },
                text = { Text("Se eliminará ${contacto.nombre}. Esta acción no se puede deshacer.") },
                confirmButton = {
                    TextButton(onClick = {
                        pendiente = null
                        if (gestor.elimina(contacto.id)) {
                            navegador.vuelveAlInicio()
                            avisa("Se ha eliminado a ${contacto.nombre}")
                        }
                    }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = { TextButton(onClick = { pendiente = null }) { Text("Cancelar") } },
            )
        }
    }
}

@Composable
private fun ListaContactos(gestor: GestorContactos, navegador: Navegador, onEliminar: (Contacto) -> Unit) {
    val visibles = gestor.visibles
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Contactos", style = MaterialTheme.typography.headlineMedium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(gestor.filtro, gestor::cambiaFiltro, Modifier.weight(1f),
                label = { Text("Buscar por nombre, correo o teléfono") }, singleLine = true)
            Button({ navegador.navega(Destino.Edicion(null)) }) { Text("Nuevo contacto") }
        }
        Text("${visibles.size} de ${gestor.contactos.size} contactos")
        if (visibles.isEmpty()) Text("No hay ningún contacto que coincida con la búsqueda.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(visibles, key = { it.id }) { contacto ->
                FilaContacto(contacto, contacto.id == gestor.seleccionadoId,
                    onSeleccionar = { gestor.selecciona(contacto.id) },
                    onPreferido = { gestor.cambiaPreferido(contacto.id) },
                    onAbrir = { gestor.selecciona(contacto.id); navegador.navega(Destino.Detalle(contacto.id)) },
                    onEditar = { navegador.navega(Destino.Edicion(contacto.id)) },
                    onEliminar = { onEliminar(contacto) })
            }
        }
    }
}

@Composable
private fun FilaContacto(contacto: Contacto, seleccionado: Boolean, onSeleccionar: () -> Unit,
    onPreferido: () -> Unit, onAbrir: () -> Unit, onEditar: () -> Unit, onEliminar: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    val colores = MaterialTheme.colorScheme
    Card(onClick = onSeleccionar, colors = CardDefaults.cardColors(
        containerColor = if (seleccionado) colores.secondaryContainer else colores.surfaceVariant)) {
        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(contacto.nombre, style = MaterialTheme.typography.titleMedium)
                Text("${contacto.email} · ${contacto.telefono}")
            }
            IconButton(onPreferido) { Text(if (contacto.preferido) "★" else "☆") }
            Box {
                IconButton({ menu = true }) { Text("⋮") }
                DropdownMenu(menu, { menu = false }) {
                    DropdownMenuItem({ Text("Abrir") }, { menu = false; onAbrir() })
                    DropdownMenuItem({ Text("Editar") }, { menu = false; onEditar() })
                    HorizontalDivider()
                    DropdownMenuItem({ Text("Eliminar", color = colores.error) }, { menu = false; onEliminar() })
                }
            }
        }
    }
}

@Composable
private fun DetalleContacto(contacto: Contacto?, onVolver: () -> Unit, onEditar: () -> Unit, onEliminar: (Contacto) -> Unit) {
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(contacto?.nombre ?: "Este contacto ya no existe.", style = MaterialTheme.typography.headlineMedium)
        if (contacto != null) {
            DatoContacto("Correo electrónico", contacto.email)
            DatoContacto("Teléfono", contacto.telefono)
            DatoContacto("Preferido", if (contacto.preferido) "Sí" else "No")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onVolver) { Text("Volver") }
            if (contacto != null) {
                Button(onEditar) { Text("Editar") }
                Button({ onEliminar(contacto) }, colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError
                )) { Text("Eliminar") }
            }
        }
    }
}

@Composable
private fun DatoContacto(etiqueta: String, valor: String) {
    Column {
        Text(etiqueta, style = MaterialTheme.typography.labelLarge)
        Text(valor, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun Formulario(contacto: Contacto?, onCancelar: () -> Unit, onGuardar: (DatosContacto) -> Unit) {
    var datos by remember(contacto?.id) { mutableStateOf(
        if (contacto == null) DatosContacto() else DatosContacto(contacto.nombre, contacto.email, contacto.telefono)
    ) }
    var intento by remember { mutableStateOf(false) }
    val errores = ValidadorContacto.errores(datos)
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(if (contacto == null) "Nuevo contacto" else "Editar contacto", style = MaterialTheme.typography.headlineMedium)
        CampoTexto("Nombre", datos.nombre, errores[Campo.Nombre], intento) { datos = datos.copy(nombre = it) }
        CampoTexto("Correo electrónico", datos.email, errores[Campo.Correo], intento) { datos = datos.copy(email = it) }
        CampoTexto("Teléfono", datos.telefono, errores[Campo.Telefono], intento) { datos = datos.copy(telefono = it) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onCancelar) { Text("Cancelar") }
            Button({
                intento = true
                if (errores.isEmpty()) onGuardar(datos)
            }) { Text("Guardar") }
        }
    }
}

@Composable
private fun CampoTexto(etiqueta: String, valor: String, error: String?, intento: Boolean, onCambio: (String) -> Unit) {
    val visible = error != null && (valor.isNotEmpty() || intento)
    OutlinedTextField(valor, { onCambio(it.take(80)) }, Modifier.fillMaxWidth(), singleLine = true,
        label = { Text(etiqueta) }, isError = visible,
        supportingText = if (visible) ({ Text(error.orEmpty()) }) else null)
}
