package cl.rinconsur.conteoaccesos.viewmodels

import android.util.Patterns

/**
 * Reglas de validación compartidas por los ViewModels y las pantallas.
 */
object Validaciones {

    private const val LETRA = "[A-Za-zÁÉÍÓÚáéíóúÜüÑñ]"

    /**
     * Solo letras mayúsculas y minúsculas (incluye ñ, Ñ y vocales con tilde o diéresis),
     * con UN espacio entre palabras. Ej. válidos: "Juan Pérez", "Ana Rojas Pérez".
     * Inválidos: " Juan", "Juan ", "Juan  Pérez", "Juan3", "Jefe-Ventas".
     */
    private val SOLO_LETRAS_Y_ESPACIOS = Regex("^$LETRA+( $LETRA+)*$")

    private val TIENE_MAYUSCULA = Regex("[A-ZÁÉÍÓÚÜÑ]")
    private val TIENE_NUMERO = Regex("[0-9]")

    fun esSoloLetras(valor: String): Boolean = SOLO_LETRAS_Y_ESPACIOS.matches(valor)

    fun emailValido(valor: String): Boolean =
        Patterns.EMAIL_ADDRESS.matcher(valor.trim()).matches()

    /** Mínimo 8 caracteres, al menos una mayúscula y al menos un número. */
    fun passwordValida(valor: String): Boolean =
        valor.length >= 8 && TIENE_MAYUSCULA.containsMatchIn(valor) && TIENE_NUMERO.containsMatchIn(valor)

    fun passwordsCoinciden(password: String, confirmacion: String): Boolean = password == confirmacion
}
