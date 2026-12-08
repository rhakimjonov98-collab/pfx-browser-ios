package com.rasuljon.pfxbrowser.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.rasuljon.pfxbrowser.data.HistoryStore
import com.rasuljon.pfxbrowser.ui.theme.Card
import com.rasuljon.pfxbrowser.ui.theme.Charcoal
import com.rasuljon.pfxbrowser.ui.theme.Gold
import com.rasuljon.pfxbrowser.ui.theme.Gray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(navController: NavController) {
    val context = LocalContext.current
    val store = remember { HistoryStore(context) }
    var items by remember { mutableStateOf(store.all()) }

    Scaffold(containerColor = Charcoal, topBar = {
        TopAppBar(
            title = { Text("History", color = Color.White, fontFamily = FontFamily.Serif) },
            actions = {
                TextButton(onClick = { store.clear(); items = emptyList() }) {
                    Text("Clear", color = Gold)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Charcoal)
        )
    }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            if (items.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text("No history", color = Gray)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items, key = { it.id }) { h ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Card),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().clickable {
                                com.rasuljon.pfxbrowser.util.NavBus.pendingUrl = h.url
                                navController.navigate(com.rasuljon.pfxbrowser.ui.navigation.Routes.BROWSER)
                            }
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Text(h.title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text(h.url, color = Gray, fontSize = 12.sp, maxLines = 1)
                                Text(SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(h.visitedAt)), color = Gray, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}