package com.example.eurojacpot.ui.screens

import android.content.Context
import android.content.ContextWrapper
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.eurojacpot.R
import com.example.eurojacpot.ui.theme.GoldBright
import com.example.eurojacpot.ui.theme.GoldPrimary
import com.example.eurojacpot.ui.viewmodel.EurojackpotViewModel

/**
 * Lock screen that protects the app with the device's fingerprint
 * (or face) biometrics instead of a custom PIN.
 */
@Composable
fun BiometricLockScreen(viewModel: EurojackpotViewModel) {
    val context = LocalContext.current
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val canUseBiometric = remember {
        BiometricManager.from(context)
            .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
                BiometricManager.BIOMETRIC_SUCCESS
    }

    val promptInfo = remember {
        BiometricPrompt.PromptInfo.Builder()
            .setTitle("Eurojacpot bloqueado")
            .setSubtitle("Verifica tu identidad con tu huella dactilar")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build()
    }

    val biometricPrompt = remember {
        val activity = generateSequence(context as Context) { (it as? ContextWrapper)?.baseContext }
            .filterIsInstance<FragmentActivity>()
            .first()
        BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(context),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    viewModel.unlockWithBiometric()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    errorMessage = errString.toString()
                }

                override fun onAuthenticationFailed() {
                    errorMessage = "Huella no reconocida. Inténtalo de nuevo."
                }
            }
        )
    }

    LaunchedEffect(canUseBiometric) {
        if (canUseBiometric) {
            biometricPrompt.authenticate(promptInfo)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF1B2456), Color(0xFF070B1E)),
                    radius = 1400f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_eurojackpot_logo),
                contentDescription = "Eurojacpot",
                modifier = Modifier.size(110.dp)
            )
            Text(
                text = "EUROJACKPOT",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                    brush = Brush.linearGradient(listOf(GoldBright, GoldPrimary))
                )
            )
            Text(
                text = "Aplicación protegida",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF9AA5D1)
            )

            if (canUseBiometric) {
                errorMessage?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
                Button(
                    onClick = { biometricPrompt.authenticate(promptInfo) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Desbloquear con huella", fontWeight = FontWeight.ExtraBold)
                }
            } else {
                Text(
                    text = "No hay una huella dactilar configurada en este teléfono. " +
                        "Añade una desde los ajustes del sistema para proteger la app.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
