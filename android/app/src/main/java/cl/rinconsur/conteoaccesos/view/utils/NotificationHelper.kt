package cl.rinconsur.conteoaccesos.view.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import cl.rinconsur.conteoaccesos.R

/**
 * Notificaciones locales de la app.
 * Se usa para avisar cuando se crea una cuenta de personal (figuras 10 y 17).
 */
object NotificationHelper {

    private const val CANAL_CUENTAS = "cuentas_personal"
    private const val ID_NOTIFICACION = 1001

    fun crearCanal(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val canal = NotificationChannel(
            CANAL_CUENTAS,
            "Cuentas de personal",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Avisos cuando se crea una cuenta de personal"
        }
        manager.createNotificationChannel(canal)
    }

    fun permisoNotificacionesConcedido(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

    fun notificacionesHabilitadas(context: Context): Boolean =
        permisoNotificacionesConcedido(context) &&
            NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun notificarCuentaCreada(context: Context, nombre: String, rol: String) {
        if (!notificacionesHabilitadas(context)) return
        crearCanal(context)
        val notificacion = NotificationCompat.Builder(context, CANAL_CUENTAS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Cuenta creada · Bienvenida, $nombre")
            .setContentText("Tu cuenta de personal fue creada correctamente. Rol: $rol.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(ID_NOTIFICACION, notificacion)
        } catch (e: SecurityException) {
            // Sin permiso: la cuenta se crea igualmente.
        }
    }

    fun abrirAjustesNotificaciones(context: Context) {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
