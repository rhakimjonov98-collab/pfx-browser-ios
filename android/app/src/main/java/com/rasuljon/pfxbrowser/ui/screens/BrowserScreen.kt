package com.rasuljon.pfxbrowser.ui.screens

import android.webkit.ClientCertRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.rasuljon.pfxbrowser.data.BookmarksStore
import com.rasuljon.pfxbrowser.data.CertificateStore
import com.rasuljon.pfxbrowser.data.HistoryStore
import com.rasuljon.pfxbrowser.data.SettingsStore
import com.rasuljon.pfxbrowser.ui.theme.Card
import com.rasuljon.pfxbrowser.ui.theme.Charcoal
import com.rasuljon.pfxbrowser.ui.theme.Gold
import com.rasuljon.pfxbrowser.ui.theme.Gray
import kotlinx.coroutines.launch

@Composable
fun BrowserScreen(navController: androidx.navigation.NavController) {
    val context = LocalContext.current
    val certStore = remember { CertificateStore.get(context) }
    val bookmarks = remember { BookmarksStore(context) }
    val history = remember { HistoryStore(context) }
    val settings = remember { SettingsStore(context) }

    var urlText by remember { mutableStateOf("") }
    var currentUrl by remember { mutableStateOf<String?>(null) }
    var pageTitle by remember { mutableStateOf("") }
    var progress by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var isHttps by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var bookmarked by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        com.rasuljon.pfxbrowser.util.NavBus.pendingUrl?.let { u ->
            currentUrl = u
            urlText = u
            com.rasuljon.pfxbrowser.util.NavBus.pendingUrl = null
        }
    }

    // sync bookmarked state when url changes
    LaunchedEffect(currentUrl) {
        currentUrl?.let { u -> bookmarked = bookmarks.all().any { it.url == u } }
    }

    Scaffold(containerColor = Charcoal) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            // URL bar
            Row(
                Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    singleLine = true,
                    placeholder = { Text("Enter URL", color = Gray) },
                    leadingIcon = {
                        Icon(
                            if (isHttps) Icons.Filled.Lock else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = if (isHttps) Color(0xFF4CAF50) else Gray
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = Gray,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        cursorColor = Gold
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                        onGo = {
                            var c = urlText.trim()
                            if (c.isNotEmpty() && !c.lowercase().startsWith("http")) c = "https://$c"
                            if (c.isNotEmpty()) { currentUrl = c; urlText = c }
                        }
                    )
                )
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = {
                    var c = urlText.trim()
                    if (c.isNotEmpty() && !c.lowercase().startsWith("http")) c = "https://$c"
                    if (c.isNotEmpty()) { currentUrl = c; urlText = c }
                }) {
                    Icon(Icons.Filled.ArrowForward, contentDescription = "Go", tint = Gold)
                }
            }

            // nav controls
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { webViewRef?.goBack() }, enabled = canGoBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = if (canGoBack) Color.White else Gray)
                }
                IconButton(onClick = { webViewRef?.goForward() }, enabled = canGoForward) {
                    Icon(Icons.Filled.ArrowForward, contentDescription = "Forward", tint = if (canGoForward) Color.White else Gray)
                }
                IconButton(onClick = { webViewRef?.reload() }) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = Color.White)
                }
                IconButton(onClick = { currentUrl = settings.homeUrl; urlText = settings.homeUrl }) {
                    Icon(Icons.Filled.Home, contentDescription = "Home", tint = Color.White)
                }
                IconButton(onClick = {
                    currentUrl?.let { u ->
                        if (bookmarked) {
                            bookmarks.all().firstOrNull { it.url == u }?.let { bookmarks.remove(it.id) }
                        } else {
                            bookmarks.add(pageTitle.ifBlank { u }, u)
                        }
                        bookmarked = !bookmarked
                    }
                }) {
                    Icon(if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, contentDescription = "Bookmark", tint = Gold)
                }
            }

            if (isLoading) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier.fillMaxWidth(),
                    color = Gold,
                    trackColor = Card
                )
            }

            if (certStore.selected == null) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = Gold)
                    Spacer(Modifier.width(8.dp))
                    Text("Select a certificate in Vault first.", color = Gray, fontSize = 13.sp)
                }
            }

            // WebView
            Box(Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 8.dp)) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            this.settings.javaScriptEnabled = true
                            this.settings.domStorageEnabled = true
                            this.settings.loadWithOverviewMode = true
                            this.settings.useWideViewPort = true
                            if (settings.desktopUserAgent) {
                                this.settings.userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                            }
                            webViewClient = object : WebViewClient() {
                                override fun onReceivedClientCertRequest(view: WebView, request: ClientCertRequest) {
                                    val cert = certStore.selected
                                    if (cert != null && cert.privateKey != null && cert.chain != null) {
                                        try {
                                            request.proceed(cert.privateKey, cert.chain)
                                            return
                                        } catch (_: Throwable) { }
                                    }
                                    request.cancel()
                                }

                                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                    isLoading = true
                                    progress = 0
                                    url?.let { isHttps = it.startsWith("https", ignoreCase = true) }
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                    progress = 100
                                    canGoBack = view?.canGoBack() == true
                                    canGoForward = view?.canGoForward() == true
                                    url?.let {
                                        currentUrl = it
                                        urlText = it
                                        isHttps = it.startsWith("https", ignoreCase = true)
                                        val title = view?.title ?: ""
                                        pageTitle = title
                                        history.record(title, it)
                                        bookmarked = bookmarks.all().any { b -> b.url == it }
                                    }
                                }

                                override fun onReceivedError(view: WebView?, request: android.webkit.WebResourceRequest?, error: android.webkit.WebResourceError?) {
                                    if (request?.isForMainFrame == true) {
                                        showError = error?.description?.toString() ?: "Failed to load page"
                                    }
                                }
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    progress = newProgress
                                    isLoading = newProgress < 100
                                }
                                override fun onReceivedTitle(view: WebView?, title: String?) {
                                    title?.let { pageTitle = it }
                                }
                            }
                            webViewRef = this
                        }
                    },
                    update = { wv ->
                        // keep reference
                        webViewRef = wv
                        if (currentUrl != null && wv.url != currentUrl) {
                            wv.loadUrl(currentUrl!!)
                        }
                    },
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))
                )

                if (showError != null) {
                    Column(
                        Modifier.fillMaxSize().background(Card),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(showError ?: "", color = Color(0xFFFF5252))
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { showError = null; webViewRef?.reload() }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black)) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }
}