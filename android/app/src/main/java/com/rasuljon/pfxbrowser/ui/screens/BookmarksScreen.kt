package com.rasuljon.pfxbrowser.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.rasuljon.pfxbrowser.data.BookmarksStore
import com.rasuljon.pfxbrowser.ui.theme.Card
import com.rasuljon.pfxbrowser.ui.theme.Charcoal
import com.rasuljon.pfxbrowser.ui.theme.Gold
import com.rasuljon.pfxbrowser.ui.theme.Gray

@Composable
fun BookmarksScreen(navController: NavController) {
    val context = LocalContext.current
    val store = remember { BookmarksStore(context) }
    var items by remember { mutableStateOf(store.all()) }

    Scaffold(containerColor = Charcoal) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            Text("Bookmarks", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, modifier = Modifier.padding(20.dp, 16.dp, 20.dp, 8.dp))
            if (items.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text("No bookmarks yet", color = Gray)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items, key = { it.id }) { b ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Card),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().clickable {
                                com.rasuljon.pfxbrowser.util.NavBus.pendingUrl = b.url
                                navController.navigate(com.rasuljon.pfxbrowser.ui.navigation.Routes.BROWSER)
                            }
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(b.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Text(b.url, color = Gray, fontSize = 12.sp, maxLines = 1)
                                }
                                IconButton(onClick = { store.remove(b.id); items = store.all() }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color(0xFFFF5252))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}