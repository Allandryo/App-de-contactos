package com.example.appcontactos.comun.validacion

sealed interface ResultadoValidacion {
    data object Valido : ResultadoValidacion
    data class Invalido(val mensaje: String) : ResultadoValidacion
}

object ValidadorDatos {
    private val patronNombre = Regex("""\p{L}[\p{L} '’-]*\p{L}""")
    private val patronCorreo = Regex("""[^\s@]+@[^\s@.]+(?:\.[^\s@.]+)+""")
    private val patronTelefono = Regex("""(?:\+34)?[6-9][0-9]{8}""")

    fun nombre(valor: String): ResultadoValidacion = when {
        valor.isBlank() -> ResultadoValidacion.Invalido("El nombre es obligatorio")
        valor.length < 2 -> ResultadoValidacion.Invalido("El nombre debe tener como mínimo 2 caracteres")
        valor.length > 60 -> ResultadoValidacion.Invalido("El nombre no puede superar los 60 caracteres")
        !patronNombre.matches(valor) -> ResultadoValidacion.Invalido("El nombre solo puede contener letras, espacios, guiones y apóstrofos")
        else -> ResultadoValidacion.Valido
    }

    fun correo(valor: String): ResultadoValidacion = when {
        valor.isBlank() -> ResultadoValidacion.Invalido("El correo electrónico es obligatorio")
        valor.length > 254 -> ResultadoValidacion.Invalido("El correo electrónico es demasiado largo")
        !patronCorreo.matches(valor) -> ResultadoValidacion.Invalido("El correo debe tener el formato nombre@dominio.es")
        else -> ResultadoValidacion.Valido
    }

    fun telefono(valor: String): ResultadoValidacion {
        val limpio = limpiaTelefono(valor)
        return when {
            limpio.isEmpty() -> ResultadoValidacion.Invalido("El teléfono es obligatorio")
            !patronTelefono.matches(limpio) -> ResultadoValidacion.Invalido("Teléfono no válido: 9 cifras que empiecen por 6, 7, 8 o 9")
            else -> ResultadoValidacion.Valido
        }
    }

    fun limpiaTelefono(valor: String) = valor.filterNot { it.isWhitespace() || it == '-' || it == '.' }
}

fun <K> recogeErrores(campos: Iterable<K>, valida: (K) -> ResultadoValidacion): Map<K, String> =
    buildMap {
        for (campo in campos) {
            val resultado = valida(campo)
            if (resultado is ResultadoValidacion.Invalido) put(campo, resultado.mensaje)
        }
    }
