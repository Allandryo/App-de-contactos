package com.example.appcontactos

internal data class Contacto(
    val id: Long,
    val nombre: String,
    val email: String,
    val telefono: String,
    val preferido: Boolean = false,
) {
    fun coincideCon(filtro: String): Boolean =
        nombre.contains(filtro, ignoreCase = true) ||
            email.contains(filtro, ignoreCase = true) ||
            telefono.contains(filtro, ignoreCase = true)
}

internal fun contactosVisibles(contactos: List<Contacto>, filtro: String): List<Contacto> =
    contactos
        .filter { it.coincideCon(filtro) }
        .sortedWith(compareByDescending<Contacto> { it.preferido }.thenBy { it.nombre.lowercase() })

internal val contactosDeEjemplo = listOf(
    Contacto(1, "Aina Ferrer Mascaró", "aina.ferrer@example.com", "600000001", preferido = true),
    Contacto(2, "Biel Pons Riera", "biel.pons@example.com", "600000002"),
    Contacto(3, "Margalida Vich Oliver", "margalida.vich@example.com", "971000003"),
    Contacto(4, "Toni Bennàssar Coll", "toni.bennassar@example.com", "600000004"),
    Contacto(5, "Xisca Garau Serra", "xisca.garau@example.com", "600000005", preferido = true),
)
