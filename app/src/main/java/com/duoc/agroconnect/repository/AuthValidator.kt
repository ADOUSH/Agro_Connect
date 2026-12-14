package com.duoc.agroconnect.repository

data class ResultadoValidacion(
    val esValido: Boolean,
    val mensajeError: String = ""
)

object AuthValidator {

    private val REGEX_EMAIL = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validarRegistro(
        nombre: String,
        email: String,
        clave: String,
        confirmarClave: String
    ): ResultadoValidacion {
        if (nombre.trim().length < 3) {
            return ResultadoValidacion(false, "El nombre debe tener al menos 3 caracteres")
        }
        if (!REGEX_EMAIL.matches(email.trim())) {
            return ResultadoValidacion(false, "Ingresa un correo electrónico válido")
        }
        if (clave.length < 6) {
            return ResultadoValidacion(false, "La contraseña debe tener al menos 6 caracteres")
        }
        if (clave != confirmarClave) {
            return ResultadoValidacion(false, "Las contraseñas no coinciden")
        }
        return ResultadoValidacion(true)
    }
}