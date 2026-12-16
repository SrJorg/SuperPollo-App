package com.example.superpollo.domain.validation
object Validadores {

    const val MAX_COMENTARIO = 200
    const val TEMP_MIN = 0.0
    const val TEMP_MAX = 50.0

    private val REGEX_CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val REGEX_TELEFONO = Regex("^(\\+?56)?9\\d{8}$")
    private val REGEX_CODIGO = Regex("^\\d{6}$")
    const val EDAD_MIN = 1
    const val EDAD_MAX = 42

    fun parsearDecimal(texto: String): Double? =
        texto.trim().replace(',', '.').toDoubleOrNull()

    fun nombre(valor: String): String? {
        val t = valor.trim()
        return when {
            t.isEmpty() -> "El nombre es obligatorio"
            t.length < 3 -> "Debe tener al menos 3 caracteres"
            t.length > 40 -> "Máximo 40 caracteres"
            !t.all { it.isLetter() || it == ' ' } -> "Solo se permiten letras y espacios"
            else -> null
        }
    }

    fun correo(valor: String): String? {
        val t = valor.trim()
        return when {
            t.isEmpty() -> "El correo es obligatorio"
            !REGEX_CORREO.matches(t) -> "Ingresa un correo válido (ej: nombre@empresa.cl)"
            else -> null
        }
    }

    fun telefono(valor: String): String? {
        val t = valor.filter { it != ' ' && it != '-' }
        return when {
            t.isEmpty() -> "El teléfono es obligatorio"
            !REGEX_TELEFONO.matches(t) -> "Formato válido: +56 9 1234 5678"
            else -> null
        }
    }

    fun turno(valor: String): String? =
        if (valor.isBlank()) "Selecciona un turno" else null

    fun temperatura(valor: String): String? {
        if (valor.isBlank()) return "La temperatura es obligatoria"
        val n = parsearDecimal(valor) ?: return "Ingresa un número válido"
        return if (n < TEMP_MIN || n > TEMP_MAX) "Debe estar entre ${TEMP_MIN.toInt()} y ${TEMP_MAX.toInt()} °C" else null
    }

    fun humedad(valor: String): String? {
        if (valor.isBlank()) return "La humedad es obligatoria"
        val n = parsearDecimal(valor) ?: return "Ingresa un número válido"
        if (n < 0.0 || n > 100.0) return "Debe estar entre 0 y 100 %"
        return if (n % 1.0 != 0.0) "Solo se permiten números enteros" else null
    }

    fun tipoSeleccionado(seleccionado: Boolean): String? =
        if (seleccionado) null else "Selecciona una acción"

    /** El comentario es opcional salvo cuando la acción es "Otra acción". */
    fun comentario(valor: String, obligatorio: Boolean): String? {
        val t = valor.trim()
        return when {
            obligatorio && t.isEmpty() -> "Describe la acción realizada"
            obligatorio && t.length < 5 -> "Escribe al menos 5 caracteres"
            t.length > MAX_COMENTARIO -> "Máximo $MAX_COMENTARIO caracteres"
            else -> null
        }
    }

    /** Misma regla que usuarios-service: mínimo 8 caracteres, con letras y números. */
    fun password(valor: String): String? = when {
        valor.isEmpty() -> "La contraseña es obligatoria"
        valor.length < 8 -> "Mínimo 8 caracteres"
        !valor.any { it.isLetter() } || !valor.any { it.isDigit() } -> "Debe tener letras y números"
        else -> null
    }

    /** En el login solo se exige que no esté vacía (la regla completa la revisa el servidor). */
    fun passwordObligatoria(valor: String): String? =
        if (valor.isEmpty()) "La contraseña es obligatoria" else null

    fun confirmacion(password: String, confirmacion: String): String? = when {
        confirmacion.isEmpty() -> "Repite la contraseña"
        confirmacion != password -> "Las contraseñas no coinciden"
        else -> null
    }

    fun codigo(valor: String): String? {
        val t = valor.trim()
        return when {
            t.isEmpty() -> "El código es obligatorio"
            !REGEX_CODIGO.matches(t) -> "El código tiene 6 dígitos"
            else -> null
        }
    }

    fun nombreGalpon(valor: String): String? {
        val t = valor.trim()
        return when {
            t.isEmpty() -> "El nombre es obligatorio"
            t.length < 3 -> "Debe tener al menos 3 caracteres"
            t.length > 40 -> "Máximo 40 caracteres"
            else -> null
        }
    }

    fun sector(valor: String): String? {
        val t = valor.trim()
        return when {
            t.isEmpty() -> "El sector es obligatorio"
            t.length > 10 -> "Máximo 10 caracteres"
            else -> null
        }
    }

    fun edadAve(valor: String): String? {
        if (valor.isBlank()) return "La edad es obligatoria"
        val n = valor.trim().toIntOrNull() ?: return "Ingresa un número entero"
        return if (n < EDAD_MIN || n > EDAD_MAX) "Debe estar entre $EDAD_MIN y $EDAD_MAX días" else null
    }
}
