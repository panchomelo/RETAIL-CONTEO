package cl.rinconsur.conteoaccesos.view.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.util.Date
import java.util.Locale

/** Formatos y cálculos de fecha/número usados por las pantallas. */
object Formatos {

    private val zona: ZoneId get() = ZoneId.systemDefault()
    private val locale: Locale = Locale.forLanguageTag("es-CL")

    fun formatearFechaHora(millis: Long): String =
        SimpleDateFormat("dd/MM HH:mm", locale).format(Date(millis))

    fun formatearFecha(millis: Long): String =
        SimpleDateFormat("dd/MM", locale).format(Date(millis))

    fun formatearNumero(valor: Int): String =
        NumberFormat.getNumberInstance(locale).format(valor)

    fun inicioDelDia(millis: Long): Long =
        Instant.ofEpochMilli(millis).atZone(zona).toLocalDate()
            .atStartOfDay(zona).toInstant().toEpochMilli()

    fun finDelDia(millis: Long): Long =
        Instant.ofEpochMilli(millis).atZone(zona).toLocalDate()
            .atTime(23, 59, 59, 999_000_000).atZone(zona).toInstant().toEpochMilli()

    fun inicioDeDia(fecha: LocalDate): Long =
        fecha.atStartOfDay(zona).toInstant().toEpochMilli()

    fun finDeDia(fecha: LocalDate): Long =
        fecha.atTime(23, 59, 59, 999_000_000).atZone(zona).toInstant().toEpochMilli()

    fun localDateDe(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(zona).toLocalDate()

    fun inicioSemanaActual(): Long {
        val lunes = LocalDate.now(zona).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return inicioDeDia(lunes)
    }

    fun finSemanaActual(): Long {
        val domingo = LocalDate.now(zona).with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        return finDeDia(domingo)
    }

    fun inicioMesActual(): Long =
        inicioDeDia(LocalDate.now(zona).withDayOfMonth(1))

    fun finMesActual(): Long =
        finDeDia(LocalDate.now(zona).with(TemporalAdjusters.lastDayOfMonth()))

    /** Lunes a domingo de la semana actual. */
    fun diasSemanaActual(): List<LocalDate> {
        val lunes = LocalDate.now(zona).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return (0L..6L).map { lunes.plusDays(it) }
    }

    fun nombreDiaCorto(fecha: LocalDate): String = when (fecha.dayOfWeek) {
        DayOfWeek.MONDAY -> "L"
        DayOfWeek.TUESDAY -> "M"
        DayOfWeek.WEDNESDAY -> "M"
        DayOfWeek.THURSDAY -> "J"
        DayOfWeek.FRIDAY -> "V"
        DayOfWeek.SATURDAY -> "S"
        DayOfWeek.SUNDAY -> "D"
    }

    fun porcentaje(parte: Int, total: Int): Int =
        if (total == 0) 0 else ((parte * 100f) / total).toInt()

    /** "Ana Rojas Pérez" -> "AR" */
    fun iniciales(nombre: String): String =
        nombre.trim().split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "?" }
}
