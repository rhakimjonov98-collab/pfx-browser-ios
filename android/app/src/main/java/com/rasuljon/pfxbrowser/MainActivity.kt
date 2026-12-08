package com.rasuljon.pfxbrowser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.rasuljon.pfxbrowser.data.SettingsStore
import com.rasuljon.pfxbrowser.ui.navigation.MainScreen
import com.rasuljon.pfxbrowser.ui.theme.Gold
import com.rasuljon.pfxbrowser.ui.theme.Charcoal

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PFXBrowserTheme {
                val settings = remember { SettingsStore(this@MainActivity) }
                var unlocked by remember { mutableStateOf(!settings.appLockEnabled) }
                if (unlocked) {
                    MainScreen()
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Gold)
                    }
                    LaunchedEffect(Unit) {
                        val executor = ContextCompat.getMainExecutor(this@MainActivity)
                        val prompt = BiometricPrompt(this@MainActivity, executor, object : BiometricPrompt.AuthenticationCallback() {
                            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                unlocked = true
                            }
                            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                                // allow retry; if canceled, keep locked
                            }
                            override fun onAuthenticationFailed() { }
                        })
                        val info = BiometricPrompt.PromptInfo.Builder()
                            .setTitle("Unlock PFX Browser")
                            .setSubtitle("Authenticate to continue")
                            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                            .build()
                        prompt.authenticate(info)
                    }
                }
            }
        }
    }
}

@Composable
fun PFXBrowserTheme(content: @Composable () -> Unit) {
    val darkScheme = darkColorScheme(
        primary = Gold,
        onPrimary = Color.Black,
        secondary = Gold,
        background = Charcoal,
        onBackground = Color.White,
        surface = Color(0xFF1C1C1E),
        onSurface = Color.White,
        error = Color(0xFFFF5252)
    )
    MaterialTheme(colorScheme = darkScheme, content = content)
}