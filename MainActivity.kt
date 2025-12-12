package com.example.chmielowski

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chmielowski.data.Wiadomosc
import com.example.chmielowski.ui.theme.Theme
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Theme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var textInput by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("") }
    var wiadomoscs by remember { mutableStateOf<List<Wiadomosc>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }

    val database = Firebase.database
    val messagesRef = database.getReference("messages")

    LaunchedEffect(Unit) {
        val valueEventListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val messagesList = mutableListOf<Wiadomosc>()
                for (childSnapshot in snapshot.children) {
                    val wiadomosc = childSnapshot.getValue(Wiadomosc::class.java)
                    wiadomosc?.let { messagesList.add(it) }
                }
                wiadomoscs = messagesList.sortedByDescending { it.timestamp }
                isLoading = false
                errorMessage = ""
            }

            override fun onCancelled(error: DatabaseError) {
                errorMessage = "Błąd: ${error.message}"
                isLoading = false
            }
        }
        messagesRef.addValueEventListener(valueEventListener)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chmielowski") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Nagłówek
            Text(
                text = "Karol Chmielowski",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "275819",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // Wysyłanie
            Text(
                text = "Wyślij wiadomość",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                label = { Text("Wiadomość") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (textInput.isNotBlank()) {
                        val messageId = messagesRef.push().key ?: ""
                        val wiadomosc = Wiadomosc(
                            id = messageId,
                            text = textInput,
                            timestamp = System.currentTimeMillis()
                        )
                        messagesRef.child(messageId).setValue(wiadomosc)
                            .addOnSuccessListener {
                                statusMessage = "Wysłano!"
                                textInput = ""
                            }
                            .addOnFailureListener { e ->
                                statusMessage = "Błąd: ${e.message}"
                            }
                    } else {
                        statusMessage = "Wpisz tekst"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Wyślij")
            }

            if (statusMessage.isNotEmpty()) {
                Text(
                    text = statusMessage,
                    color = if (statusMessage.contains("Błąd"))
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // Lista wiadomości
            Text(
                text = "Wiadomości (${wiadomoscs.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            when {
                isLoading -> {
                    CircularProgressIndicator()
                }
                errorMessage.isNotEmpty() -> {
                    Text(text = errorMessage, color = MaterialTheme.colorScheme.error)
                }
                wiadomoscs.isEmpty() -> {
                    Text(text = "Brak wiadomości")
                }
                else -> {
                    wiadomoscs.take(10).forEach { message ->
                        Text(text = "• ${message.text}")
                        Text(
                            text = "  ${formatTimestamp(message.timestamp)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}


fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}


