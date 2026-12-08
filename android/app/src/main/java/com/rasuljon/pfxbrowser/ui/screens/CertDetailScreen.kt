package com.rasuljon.pfxbrowser.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.rasuljon.pfxbrowser.data.CertificateStore
import com.rasuljon.pfxbrowser.ui.theme.Card
import com.rasuljon.pfxbrowser.ui.theme.Charcoal
import com.rasuljon.pfxbrowser.ui.theme.Gold
import com.rasuljon.pfxbrowser.ui.theme.Gray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CertDetailScreen(navController: NavController, id: String) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val store = remember { CertificateStore.get(context) }
    val cert = store.certificates.firstOrNull { it.id == id }

    Scaffold(containerColor = Charcoal, topBar = {
        TopAppBar(
            title = { Text("Certificate", color = Color.White, fontFamily = FontFamily.Serif) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Gold)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Charcoal)
        )
    }) { pad ->
        if (cert == null) {
            Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("Certificate not found", color = Gray)
            }
        } else {
            Column(
                Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetailRow("Name", cert.displayName)
                DetailRow("Subject", cert.subject)
                DetailRow("Issuer", cert.issuer)
                DetailRow("Serial", cert.serial)
                DetailRow("Fingerprint (SHA-256)", cert.fingerprintSha256)
                cert.notBefore?.let { DetailRow("Valid from", SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(it))) }
                cert.notAfter?.let { DetailRow("Valid until", SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(it))) }
                DetailRow("Key algorithm", cert.keyAlgorithm)
                cert.keySize?.let { DetailRow("Key size", "$it bits") }
                if (cert.isExpired()) Text("Expired", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                else if (cert.expiresSoon()) Text("Expires soon", color = Gold, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Column {
        Text(label, color = Gray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(2.dp))
        Text(value, color = Color.White, fontSize = 14.sp, fontFamily = FontFamily.Monospace)
        HorizontalDivider(color = Color.White.copy(alpha = 0.06f), modifier = Modifier.padding(top = 8.dp))
    }
}