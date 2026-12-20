package com.example.appcontactos

import androidx.compose.runtime.*
import com.example.appcontactos.comun.validacion.ValidadorDatos
import com.example.appcontactos.comun.validacion.recogeErrores

internal data class DatosContacto(val nombre: String = "", val email: String = "", val telefono: String = "") {
    fun normalizados() = DatosContacto(
        nombre.trim().replace(Regex("""\s+"""), " "),
        email.trim().lowercase(),
        ValidadorDatos.limpiaTelefono(telefono),
    )
}

internal enum class Campo { Nombre, Correo, Telefono }

internal object ValidadorContacto {
    fun errores(datos: DatosContacto): Map<Campo, String> {
        val limpio = datos.normalizados()
        return recogeErrores(Campo.entries) {
            when (it) {
                Campo.Nombre -> ValidadorDatos.nombre(limpio.nombre)
                Campo.Correo -> ValidadorDatos.correo(limpio.email)
                Campo.Telefono -> ValidadorDatos.telefono(limpio.telefono)
            }
        }
    }
}

internal class GestorContactos(iniciales: List<Contacto> = contactosDeEjemplo) {
    var contactos by mutableStateOf(iniciales.toList())
        private set
    var filtro by mutableStateOf("")
        private set
    var seleccionadoId by mutableStateOf<Long?>(null)
        private set
    val visibles get() = contactosVisibles(contactos, filtro)

    fun busca(id: Long) = contactos.find { it.id == id }
    fun selecciona(id: Long?) { seleccionadoId = id?.let(::busca)?.id }
    fun cambiaFiltro(texto: String) { filtro = texto.take(60) }

    fun agrega(datos: DatosContacto): Contacto? {
        if (ValidadorContacto.errores(datos).isNotEmpty()) return null
        val limpio = datos.normalizados()
        val id = (contactos.maxOfOrNull { it.id } ?: 0L) + 1
        val nuevo = Contacto(id, limpio.nombre, limpio.email, limpio.telefono)
        contactos = contactos + nuevo
        return nuevo
    }

    fun modifica(id: Long, datos: DatosContacto): Contacto? {
        val anterior = busca(id) ?: return null
        if (ValidadorContacto.errores(datos).isNotEmpty()) return null
        val limpio = datos.normalizados()
        val nuevo = anterior.copy(nombre = limpio.nombre, email = limpio.email, telefono = limpio.telefono)
        contactos = contactos.map { if (it.id == id) nuevo else it }
        return nuevo
    }

    fun cambiaPreferido(id: Long) {
        contactos = contactos.map { if (it.id == id) it.copy(preferido = !it.preferido) else it }
    }

    fun elimina(id: Long): Boolean {
        if (busca(id) == null) return false
        contactos = contactos.filterNot { it.id == id }
        if (seleccionadoId == id) seleccionadoId = null
        return true
    }
}
