package com.exhas.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun ExField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboard: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
    revealed: Boolean = false,
    onToggleReveal: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        leadingIcon = { Icon(icon, null, tint = Lilac) },
        trailingIcon = {
            if (password && onToggleReveal != null) {
                IconButton(onClick = onToggleReveal) {
                    Icon(if (revealed) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null, tint = Lilac)
                }
            }
        },
        visualTransformation = if (password && !revealed) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Fuchsia,
            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
            focusedLabelColor = Lilac,
            unfocusedLabelColor = Lilac.copy(alpha = 0.7f),
            cursorColor = Fuchsia,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun LoginScreen(vm: AppViewModel) {
    var server by rememberSaveable { mutableStateOf("") }
    var user by rememberSaveable { mutableStateOf("") }
    var pass by rememberSaveable { mutableStateOf("") }
    var reveal by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier
                .size(92.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(Violet, Fuchsia))),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(56.dp)) }
        Spacer(Modifier.height(18.dp))
        Logo(40.sp)
        Spacer(Modifier.height(4.dp))
        Text("Stream everything. Anywhere.", color = Lilac, fontSize = 14.sp)
        Spacer(Modifier.height(32.dp))

        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(CardColor).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Sign in with Xtream Codes", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            ExField(server, { server = it }, "Server URL (http://host:port)", Icons.Filled.Dns, KeyboardType.Uri)
            ExField(user, { user = it }, "Username", Icons.Filled.Person)
            ExField(
                pass, { pass = it }, "Password", Icons.Filled.Lock, KeyboardType.Password,
                password = true, revealed = reveal, onToggleReveal = { reveal = !reveal }
            )
            val err = vm.loginError
            if (err != null) Text(err, color = Color(0xFFFCA5A5), fontSize = 13.sp)
            GradientButton(
                "Sign In", { vm.login(server, user, pass) },
                Modifier.fillMaxWidth(), loading = vm.loginLoading
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Use the details from your IPTV provider.",
            color = Lilac.copy(alpha = 0.7f), fontSize = 12.sp
        )
    }
}
