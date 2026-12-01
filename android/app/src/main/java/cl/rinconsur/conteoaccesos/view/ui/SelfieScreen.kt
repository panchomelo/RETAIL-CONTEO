package cl.rinconsur.conteoaccesos.view.ui

import androidx.camera.core.CameraSelector
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.rinconsur.conteoaccesos.view.utils.CameraCapture

/**
 * Pantalla 3: selfie de registro con cámara frontal y óvalo guía.
 * Al capturar devuelve la ruta local de la foto.
 */
@Composable
fun SelfieScreen(onCaptured: (String) -> Unit, onClose: () -> Unit) {
    CameraCapture(
        carpeta = "usuarios",
        onImageCaptured = { uri -> onCaptured(uri.toString()) },
        onClose = onClose,
        lensFacingInicial = CameraSelector.LENS_FACING_FRONT,
        overlay = {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(200.dp, 240.dp)) {
                    drawOval(
                        color = Color.White,
                        topLeft = Offset.Zero,
                        size = Size(size.width, size.height),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                        )
                    )
                }
                Text(
                    text = "Centra tu rostro en el óvalo",
                    color = Color(0xFFD1D5DB),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = 150.dp)
                )
            }
        }
    )
}
