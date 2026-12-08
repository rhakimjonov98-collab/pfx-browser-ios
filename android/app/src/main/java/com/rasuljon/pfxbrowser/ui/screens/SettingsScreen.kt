package com.rasuljon.pfxbrowser.ui.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.rasuljon.pfxbrowser.data.SettingsStore
import com.rasuljon.pfxbrowser.ui.theme.Card
import com.rasuljon.pfxbrowser.ui.theme.Charcoal
import com.rasuljon.pfxbrowser.ui.theme.Gold
import com.rasuljon.pfxbrowser.ui.theme.Gray

@Composable
fun SettingsScreen(navController: androidx.navigation.NavController) {
    val context = LocalContext.current
    val settings = remember { SettingsStore(context) }
    var homeUrl by remember { mutableStateOf(settings.homeUrl) }
    var desktopUa by remember { mutableStateOf(settings.desktopUserAgent) }
    var appLock by remember { mutableStateOf(settings.appLockEnabled) }
    var lockMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(containerColor = Charcoal) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Settings", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            Card(colors = CardDefaults.cardColors(containerColor = Card), shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Home URL", color = Gold, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = homeUrl,
                        onValueChange = { homeUrl = it },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Gold, unfocusedBorderColor = Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                    Button(onClick = { settings.homeUrl = homeUrl }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black)) {
                        Text("Save")
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.06f))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Desktop user agent", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Request desktop sites", color = Gray, fontSize = 12.sp)
                        }
                        Switch(checked = desktopUa, onCheckedChange = { desktopUa = it; settings.desktopUserAgent = it }, colors = SwitchDefaults.colors(checkedThumbColor = Gold, checkedTrackColor = Gold.copy(alpha = 0.4f)))
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.06f))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("App lock (biometric)", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Require biometric on launch", color = Gray, fontSize = 12.sp)
                        }
                        Switch(checked = appLock, onCheckedChange = { newValue ->
                            if (newValue) {
                                // verify biometric available
                                val bm = BiometricManager.from(context)
                                val can = bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                                if (can == BiometricManager.BIOMETRIC_SUCCESS) {
                                    appLock = true; settings.appLockEnabled = true
                                } else {
                                    lockMsg = "Biometric not available"
                                }
                            } else {
                                appLock = false; settings.appLockEnabled = false
                            }
                        }, colors = SwitchDefaults.colors(checkedThumbColor = Gold, checkedTrackColor = Gold.copy(alpha = 0.4f)))
                    }

                    if (lockMsg != null) Text(lockMsg!!, color = Color(0xFFFF5252), fontSize = 12.sp)

                    HorizontalDivider(color = Color.White.copy(alpha = 0.06f))

                    Text("About", color = Gold, fontWeight = FontWeight.SemiBold)
                    Text("PFX Browser v1.0.0", color = Color.White)
                    Text("mTLS client certificate browser", color = Gray, fontSize = 12.sp)
                }
            }
        }
    }
}