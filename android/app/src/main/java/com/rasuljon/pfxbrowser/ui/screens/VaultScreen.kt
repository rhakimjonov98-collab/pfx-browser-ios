package com.rasuljon.pfxbrowser.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.rasuljon.pfxbrowser.data.CertificateStore
import com.rasuljon.pfxbrowser.data.PfxCertificate
import com.rasuljon.pfxbrowser.ui.navigation.Routes
import com.rasuljon.pfxbrowser.ui.theme.Card
import com.rasuljon.pfxbrowser.ui.theme.Charcoal
import com.rasuljon.pfxbrowser.ui.theme.Gold
import com.rasuljon.pfxbrowser.ui.theme.Gray
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VaultScreen(navController: NavController) {
    val context = LocalContext.current
    val store = remember { CertificateStore.get(context) }
    val certs by remember { mutableStateOf(store.certificates) }
    // force recomposition by tracking selected + list size
    var refreshKey by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    var showPasswordDialog by remember { mutableStateOf(false) }
    var pendingUri by remember { mutableStateOf<Uri?>(null) }
    var password by remember { mutableStateOf("") }
    var importError by remember { mutableStateOf<String?>(null) }
    var showImporting by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pendingUri = uri
            showPasswordDialog = true
        }
    }

    // read current list fresh each recomposition trigger
    val currentCerts = store.certificates
    val selected = store.selected

    Scaffold(
        containerColor = Charcoal,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { launcher.launch(arrayOf("application/x-pkcs12", "application/octet-stream", "*/*")) },
                containerColor = Gold,
                contentColor = Color.Black
            ) { Icon(Icons.Filled.Add, contentDescription = "Import") }
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            Text(
                "Vault",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.padding(20.dp, 16.dp, 20.dp, 8.dp)
            )
            if (currentCerts.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Key, contentDescription = null, tint = Gold, modifier = Modifier.size(56.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("No certificates", color = Color.White, fontSize = 18.sp, fontFamily = FontFamily.Serif)
                        Spacer(Modifier.height(4.dp))
                        Text("Import a .pfx to begin", color = Gray, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(currentCerts, key = { it.id }) { cert ->
                        CertCard(
                            cert = cert,
                            isSelected = selected?.id == cert.id,
                            onClick = { store.select(cert); refreshKey++ },
                            onDetails = { navController.navigate(Routes.certDetail(cert.id)) },
                            onDelete = { store.remove(cert); refreshKey++ }
                        )
                    }
                }
            }
        }
    }

    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false; pendingUri = null; password = "" },
            title = { Text("PFX password", color = Color.White) },
            text = {
                Column {
                    Text("Enter the password for this .pfx file.", color = Gray, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold, unfocusedBorderColor = Gray,
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val uri = pendingUri
                    if (uri != null) {
                        showImporting = true
                        scope.launch {
                            try {
                                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                    ?: throw IllegalStateException("Cannot read file")
                                val res = store.importPfx(bytes, password)
                                res.onFailure { importError = it.message ?: "Import failed" }
                            } catch (t: Throwable) {
                                importError = t.message ?: "Import failed"
                            } finally {
                                showImporting = false
                                showPasswordDialog = false
                                pendingUri = null
                                password = ""
                                refreshKey++
                            }
                        }
                    }
                }) { Text("Import", color = Gold) }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false; pendingUri = null; password = "" }) {
                    Text("Cancel", color = Gray)
                }
            },
            containerColor = Card
        )
    }

    if (importError != null) {
        AlertDialog(
            onDismissRequest = { importError = null },
            title = { Text("Error", color = Color.White) },
            text = { Text(importError ?: "", color = Gray) },
            confirmButton = { TextButton(onClick = { importError = null }) { Text("OK", color = Gold) } },
            containerColor = Card
        )
    }

    if (showImporting) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Importing…", color = Color.White) },
            text = { CircularProgressIndicator(color = Gold) },
            confirmButton = {},
            containerColor = Card
        )
    }
}

@Composable
fun CertCard(
    cert: PfxCertificate,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDetails: () -> Unit,
    onDelete: () -> Unit
) {
    val now = System.currentTimeMillis()
    val expired = cert.isExpired(now)
    val soon = cert.expiresSoon(30, now)
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Card),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) Gold else Color.White.copy(alpha = 0.06f))
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Gold.copy(alpha = 0.3f), Color.Transparent)))
            ) {
                Icon(Icons.Filled.Key, contentDescription = null, tint = Gold, modifier = Modifier.align(Alignment.Center))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(cert.displayName, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif)
                Text(cert.subject, color = Gray, fontSize = 12.sp, maxLines = 1)
                cert.notAfter?.let { na ->
                    val txt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(na))
                    Text(
                        "Expires $txt",
                        color = if (expired) Color(0xFFFF5252) else if (soon) Gold else Gray,
                        fontSize = 11.sp
                    )
                }
                if (expired) Text("Expired", color = Color(0xFFFF5252), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                else if (soon) Text("Expires soon", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            if (isSelected) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Gold)
            }
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = onDetails) {
                Icon(Icons.Filled.Info, contentDescription = "Details", tint = Gray)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color(0xFFFF5252))
            }
        }
    }
}