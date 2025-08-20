package com.aycompro.controldemateriaprima

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class AuthActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Si ya hay sesión, salta a MainActivity
        Firebase.auth.currentUser?.let {
            startActivity(Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            })
            finish()
            return
        }

        setContent { AuthApp() }
    }
}

@Composable
fun AuthApp() {
    MaterialTheme { LoginScreenStandalone() }
}

@Composable
fun LoginScreenStandalone() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE) }

    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }

    // Cargar preferencia al abrir
    LaunchedEffect(Unit) {
        rememberMe = prefs.getBoolean("remember_me", false)
        if (rememberMe) email = prefs.getString("saved_email", "") ?: ""
    }

    Column(Modifier.padding(16.dp)) {
        Text("Iniciar sesión", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = pass,
            onValueChange = { pass = it },
            label = { Text("Contraseña") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Checkbox(checked = rememberMe, onCheckedChange = { rememberMe = it })
            Text("Recordarme")
        }

        Spacer(Modifier.height(12.dp))
        Button(
            enabled = !loading,
            onClick = {
                if (email.isBlank() || pass.isBlank()) {
                    msg = "Completa correo y contraseña"
                    return@Button
                }
                loading = true
                Firebase.auth.signInWithEmailAndPassword(email, pass)
                    .addOnSuccessListener {
                        // Guardar preferencia
                        prefs.edit().apply {
                            putBoolean("remember_me", rememberMe)
                            if (rememberMe) putString("saved_email", email) else remove("saved_email")
                        }.apply()

                        // Ir a MainActivity
                        ctx.startActivity(Intent(ctx, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                        })
                        (ctx as? Activity)?.finish()
                    }
                    .addOnFailureListener { e -> msg = e.message }
                    .addOnCompleteListener { loading = false }
            }
        ) { Text(if (loading) "Entrando..." else "Entrar") }

        msg?.let { Spacer(Modifier.height(8.dp)); Text(it) }
    }
}

