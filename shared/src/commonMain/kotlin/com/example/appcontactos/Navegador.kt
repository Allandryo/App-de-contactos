package com.example.appcontactos

import androidx.compose.runtime.mutableStateListOf

sealed interface Destino {
    data object Lista : Destino
    data class Detalle(val idContacto: Long) : Destino
    data class Edicion(val idContacto: Long?) : Destino
}

class Navegador {
    private val pila = mutableStateListOf<Destino>(Destino.Lista)
    val actual get() = pila.last()
    val puedeVolver get() = pila.size > 1

    fun navega(destino: Destino) {
        if (destino != actual) pila.add(destino)
    }

    fun vuelve(): Boolean {
        if (!puedeVolver) return false
        pila.removeAt(pila.lastIndex)
        return true
    }

    fun sustituye(destino: Destino) {
        if (puedeVolver) pila[pila.lastIndex] = destino else navega(destino)
    }

    fun vuelveAlInicio() {
        while (puedeVolver) vuelve()
    }
}
