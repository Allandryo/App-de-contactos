package com.example.appcontactos

import androidx.compose.runtime.remember
import androidx.compose.ui.input.key.*
import androidx.compose.ui.window.*

fun main() = application {
    val navegador = remember { Navegador() }
    Window(
        onCloseRequest = ::exitApplication,
        title = "AppContactos",
        onPreviewKeyEvent = { evento ->
            evento.key == Key.Escape && evento.type == KeyEventType.KeyDown &&
                !evento.isCtrlPressed && !evento.isAltPressed && !evento.isShiftPressed &&
                !evento.isMetaPressed && navegador.vuelve()
        },
    ) {
        MenuBar {
            Menu("Archivo", mnemonic = 'A') {
                Item("Nuevo contacto", shortcut = KeyShortcut(Key.N, ctrl = true),
                    onClick = { navegador.navega(Destino.Edicion(null)) })
                Separator()
                Item("Cerrar ventana", shortcut = KeyShortcut(Key.W, ctrl = true), onClick = ::exitApplication)
            }
            Menu("Navegación", mnemonic = 'N') {
                Item("Volver", enabled = navegador.puedeVolver, shortcut = KeyShortcut(Key.Escape),
                    onClick = { navegador.vuelve() })
                Item("Lista de contactos", shortcut = KeyShortcut(Key.L, ctrl = true), onClick = navegador::vuelveAlInicio)
            }
        }
        App(navegador)
    }
}
