package com.arafat.cuddlychat

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    private val notificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent { CuddlyChatApp() }
    }
}

private val Ink = Color(0xFF172554)
private val Brand = Color(0xFF4F46E5)
private val Canvas = Color(0xFFF7F8FC)

@Composable
fun CuddlyChatApp(vm: ChatViewModel = viewModel()) {
    val messages by vm.messages.collectAsState()
    val status by vm.status.collectAsState()
    var draft by remember { mutableStateOf("") }

    MaterialTheme(
        colorScheme = lightColorScheme(primary = Brand, background = Canvas, surface = Color.White)
    ) {
        Scaffold(containerColor = Canvas, topBar = {
            Surface(shadowElevation = 2.dp, color = Color.White) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(42.dp).background(Color(0xFFEDEBFF), CircleShape), Alignment.Center) {
                        Text("CC", color = Brand, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Cuddly Chat", color = Ink, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(status, color = Color(0xFF64748B), style = MaterialTheme.typography.labelSmall)
                    }
                    IconButton(onClick = { }) { Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = Ink) }
                }
            }
        }, bottomBar = {
            Surface(color = Color.White, shadowElevation = 8.dp) {
                Row(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.weight(1f).background(Color(0xFFF1F3F9), RoundedCornerShape(24.dp)).padding(horizontal = 16.dp, vertical = 13.dp)
                    ) {
                        if (draft.isEmpty()) Text("Write a message…", color = Color(0xFF94A3B8))
                        BasicTextField(value = draft, onValueChange = { draft = it }, modifier = Modifier.fillMaxWidth(), maxLines = 4)
                    }
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = { vm.send(draft); draft = "" },
                        enabled = draft.isNotBlank(),
                        modifier = Modifier.size(48.dp).background(Brand, CircleShape)
                    ) { Icon(Icons.Default.Send, contentDescription = "Send message", tint = Color.White) }
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("General conversation", color = Ink, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Surface(color = Color(0xFFE7F8EF), shape = RoundedCornerShape(20.dp)) {
                        Text("● Online", Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = Color(0xFF16834A), style = MaterialTheme.typography.labelSmall)
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("TODAY", Modifier.fillMaxWidth(), color = Color(0xFF94A3B8), style = MaterialTheme.typography.labelSmall)
                    }
                    items(messages, key = { it.id }) { message ->
                        MessageBubble(message)
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.mine) Arrangement.End else Arrangement.Start) {
        Column(
            Modifier.widthIn(max = 300.dp)
                .background(if (message.mine) Brand else Color.White, RoundedCornerShape(
                    topStart = 18.dp, topEnd = 18.dp,
                    bottomStart = if (message.mine) 18.dp else 5.dp,
                    bottomEnd = if (message.mine) 5.dp else 18.dp
                )).padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            if (!message.mine) Text(message.sender, color = Brand, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            Text(message.text, color = if (message.mine) Color.White else Ink, style = MaterialTheme.typography.bodyLarge)
            Text(message.time, Modifier.align(Alignment.End).padding(top = 4.dp), color = if (message.mine) Color.White.copy(alpha = .7f) else Color(0xFF94A3B8), style = MaterialTheme.typography.labelSmall)
        }
    }
}
