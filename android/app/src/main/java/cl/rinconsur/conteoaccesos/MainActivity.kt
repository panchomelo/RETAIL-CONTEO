package cl.rinconsur.conteoaccesos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import cl.rinconsur.conteoaccesos.navegations.AppNavigation
import cl.rinconsur.conteoaccesos.view.theme.AppTheme
import cl.rinconsur.conteoaccesos.viewmodels.DashboardViewModel
import cl.rinconsur.conteoaccesos.viewmodels.DetalleAccesoViewModel
import cl.rinconsur.conteoaccesos.viewmodels.HistorialViewModel
import cl.rinconsur.conteoaccesos.viewmodels.IngresoViewModel
import cl.rinconsur.conteoaccesos.viewmodels.LoginViewModel
import cl.rinconsur.conteoaccesos.viewmodels.UserViewModel

class MainActivity : ComponentActivity() {

    private val loginViewModel: LoginViewModel by viewModels()
    private val userViewModel: UserViewModel by viewModels()
    private val ingresoViewModel: IngresoViewModel by viewModels()
    private val historialViewModel: HistorialViewModel by viewModels()
    private val dashboardViewModel: DashboardViewModel by viewModels()
    private val detalleAccesoViewModel: DetalleAccesoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                AppNavigation(
                    loginViewModel = loginViewModel,
                    userViewModel = userViewModel,
                    ingresoViewModel = ingresoViewModel,
                    historialViewModel = historialViewModel,
                    dashboardViewModel = dashboardViewModel,
                    detalleAccesoViewModel = detalleAccesoViewModel
                )
            }
        }
    }
}
