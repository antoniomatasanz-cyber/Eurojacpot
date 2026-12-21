package com.example.eurojacpot.ui.screens

import android.content.Context
import android.content.ContextWrapper
import android.os.Process
import android.security.KeyStoreException
import android.util.Log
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
import com.example.eurojacpot.data.KeystoreAuth
import com.example.eurojacpot.ui.theme.GoldBright
import com.example.eurojacpot.ui.theme.GoldPrimary
import com.example.eurojacpot.ui.viewmodel.EurojackpotViewModel
import javax.crypto.IllegalBlockSizeException

/**
 * Lock screen protected by biometrics bound to an Android Keystore key.
 * First run configures the key and encrypts the unlock token; afterwards
 * unlocking requires decrypting that token through a BiometricPrompt
 * CryptoObject, which the Keystore only releases after fresh biometrics.
 */
@Composable
fun BiometricLockScreen(viewModel: EurojackpotViewModel) {
    val context = LocalContext.current
    val keystoreAuth = remember { KeystoreAuth(context) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSetup by remember { mutableStateOf(!keystoreAuth.isConfigured()) }

    // Secure Folder and other secondary users restrict biometric-bound Keystore
    // operations, so there we use a plain biometric prompt instead.
    val isSecondaryUser = remember { Process.myUid() / 100000 != 0 }
    var plainMode by remember { mutableStateOf(isSecondaryUser) }

    val canUseBiometric = remember {
        BiometricManager.from(context)
            .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
                BiometricManager.BIOMETRIC_SUCCESS
    }

    val promptInfo = remember {
        BiometricPrompt.PromptInfo.Builder()
            .setTitle("Eurojacpot bloqueado")
            .setSubtitle("Verifica tu identidad con tu huella dactilar")
            .setNegativeButtonText("Cancelar")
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
                    if (plainMode) {
                        Log.i("Eurojacpot", "Desbloqueo biometrico simple exitoso")
                        viewModel.unlockWithBiometric()
                        return
                    }
                    try {
                        val cipher = result.cryptoObject?.cipher
                        when {
                            isSetup && cipher != null -> {
                                keystoreAuth.saveEncryptedToken(cipher)
                                isSetup = false
                                viewModel.unlockWithBiometric()
                            }
                            cipher != null && keystoreAuth.verifyUnlocked(cipher) -> {
                                viewModel.unlockWithBiometric()
                            }
                            else -> errorMessage = "No se pudo verificar la identidad."
                        }
                    } catch (e: Exception) {
                        Log.e("Eurojacpot", "Error en callback biometrico", e)
                        if (e is IllegalBlockSizeException || e is KeyStoreException) {
                            // Keystore rejected the auth-bound operation (e.g. Secure Folder)
                            plainMode = true
                            errorMessage = "Keystore no disponible en este espacio. " +
                                "Verificación biométrica simple activada: pulsa 'Desbloquear con huella' de nuevo."
                        } else {
                            errorMessage = "Error de seguridad: ${e.javaClass.simpleName}: ${e.message ?: "sin mensaje"}"
                        }
                    }
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    errorMessage = errString?.toString() ?: "Error al verificar la huella"
                }

                override fun onAuthenticationFailed() {
                    errorMessage = "Huella no reconocida. Inténtalo de nuevo."
                }
            }
        )
    }

    fun startAuthentication() {
        errorMessage = null
        if (plainMode) {
            try {
                biometricPrompt.authenticate(promptInfo)
            } catch (e: Exception) {
                Log.e("Eurojacpot", "Error al iniciar autenticacion simple", e)
                errorMessage = "No se pudo abrir la verificación de huella: ${e.message ?: "sin mensaje"}"
            }
            return
        }
        try {
            keystoreAuth.ensureKey()
            val cipher = if (isSetup) {
                keystoreAuth.newEncryptCipher()
            } else {
                keystoreAuth.newDecryptCipher()
            }
            if (cipher == null) {
                errorMessage = "La configuración de seguridad no es válida. Reinstala la app."
                return
            }
            biometricPrompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))
        } catch (e: Exception) {
            Log.e("Eurojacpot", "Error al iniciar autenticacion", e)
            if (isSetup) {
                plainMode = true
                errorMessage = "Keystore no disponible en este espacio. " +
                    "Verificación biométrica simple activada: pulsa 'Desbloquear con huella' de nuevo."
            } else {
                val detail = "${e.javaClass.simpleName}: ${e.message ?: "sin mensaje"}"
                errorMessage = "No se pudo iniciar la verificación: $detail"
            }
        }
    }

    LaunchedEffect(canUseBiometric) {
        if (canUseBiometric) {
            startAuthentication()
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
                text = when {
                    plainMode -> "Verificación biométrica simple (modo compatible)"
                    isSetup -> "Configurando protección con Android Keystore"
                    else -> "Aplicación protegida"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF9AA5D1),
                textAlign = TextAlign.Center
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
                    onClick = { startAuthentication() },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (!plainMode && isSetup) "Activar huella segura" else "Desbloquear con huella",
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            } else {
                Text(
                    text = "No hay una huella dactilar configurada en este teléfono. " +
                        "Añade una desde los ajustes del sistema para proteger la app. " +
                        "Si usas Carpeta Segura de Samsung, regístrala también dentro de esa carpeta.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
