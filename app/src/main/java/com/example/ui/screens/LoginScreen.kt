package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.I18n
import com.example.ui.LoginStep
import com.example.ui.MainUiState
import com.example.ui.components.GlassCard
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.UchqunTheme

@Composable
fun LoginScreen(
    state: MainUiState,
    strings: I18n.Strings,
    onLangChange: (String) -> Unit,
    onThemeToggle: () -> Unit,
    onServerUrlSave: (String) -> Unit,
    onSendCode: (String) -> Unit,
    onSubmitCode: (String) -> Unit,
    onSubmitPassword: (String) -> Unit,
    onResetStep: () -> Unit,
    onOpenAppearance: () -> Unit,
) {
    val ext = UchqunTheme.colors
    var phone by remember { mutableStateOf("+998") }
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showServerBox by remember { mutableStateOf(false) }
    var serverInput by remember(state.prefs.serverUrl) { mutableStateOf(state.prefs.serverUrl) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top utility bar: language pills + theme toggle + appearance
        Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("uz" to "UZ", "ru" to "RU", "en" to "EN").forEach { (key, label) ->
                    val selected = state.prefs.lang == key
                    Surface(
                        onClick = { onLangChange(key) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) ext.accent else ext.glassSurface,
                        border = BorderStroke(1.dp, if (selected) ext.accent else ext.glassBorder),
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("lang_pill_$key")
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            Row {
                IconButton(
                    onClick = onOpenAppearance,
                    modifier = Modifier.testTag("login_appearance_btn")
                ) {
                    Icon(Icons.Default.Palette, contentDescription = strings.appearance)
                }
                IconButton(
                    onClick = onThemeToggle,
                    modifier = Modifier.testTag("login_theme_toggle")
                ) {
                    Icon(
                        if (ext.isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = strings.theme
                    )
                }
            }
        }

        Spacer(Modifier.height(44.dp))

        // Glowing Uchqun emblem
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(listOf(ext.accent, Color(0xFF06B6D4)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = strings.appName,
                tint = Color.White,
                modifier = Modifier.size(54.dp)
            )
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = strings.appName,
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = strings.tagline,
            style = MaterialTheme.typography.bodyMedium,
            color = ext.subtleText,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp)
        )

        Spacer(Modifier.height(30.dp))

        GlassCard(
            modifier = Modifier.fillMaxWidth().widthIn(max = 440.dp),
            cornerRadius = 28.dp,
            strong = true
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                AnimatedContent(targetState = state.loginStep, label = "loginStep") { step ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        when (step) {
                            LoginStep.PHONE -> {
                                Text(
                                    text = strings.signIn,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(14.dp))
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text(strings.phoneHint) },
                                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Phone,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(onDone = {
                                        if (!state.authLoading) onSendCode(phone)
                                    }),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("phone_input")
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = { onSendCode(phone) },
                                    enabled = !state.authLoading && phone.replace(Regex("\\D"), "").length >= 7,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("send_code_btn")
                                ) {
                                    if (state.authLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp,
                                            color = Color.White
                                        )
                                    } else {
                                        Text(strings.sendCode, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.width(8.dp))
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                                    }
                                }
                            }
                            LoginStep.CODE -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = onResetStep) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                                    }
                                    Text(strings.codeLabel, style = MaterialTheme.typography.titleLarge)
                                }
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = code,
                                    onValueChange = { code = it },
                                    label = { Text(strings.codeHint) },
                                    leadingIcon = { Icon(Icons.Default.Sms, contentDescription = null) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(onDone = {
                                        if (!state.authLoading) onSubmitCode(code)
                                    }),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("code_input")
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = { onSubmitCode(code) },
                                    enabled = !state.authLoading && code.trim().length >= 4,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_code_btn")
                                ) {
                                    if (state.authLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                                    } else {
                                        Text(strings.signIn, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            LoginStep.PASSWORD -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = onResetStep) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                                    }
                                    Text(strings.passwordLabel, style = MaterialTheme.typography.titleLarge)
                                }
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    label = { Text(strings.passwordHint) },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = {
                                        if (!state.authLoading) onSubmitPassword(password)
                                    }),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("password_input")
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = { onSubmitPassword(password) },
                                    enabled = !state.authLoading && password.isNotEmpty(),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_password_btn")
                                ) {
                                    if (state.authLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                                    } else {
                                        Text(strings.signIn, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = !state.authError.isNullOrBlank()) {
                    Surface(
                        color = StatusDanger.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                    ) {
                        Text(
                            text = state.authError.orEmpty(),
                            color = StatusDanger,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                TextButton(
                    onClick = { showServerBox = !showServerBox },
                    modifier = Modifier.align(Alignment.CenterHorizontally).testTag("server_toggle_btn")
                ) {
                    Icon(Icons.Default.Dns, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.serverUrl, style = MaterialTheme.typography.labelMedium)
                }

                AnimatedVisibility(visible = showServerBox) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        OutlinedTextField(
                            value = serverInput,
                            onValueChange = { serverInput = it },
                            label = { Text("https://...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("server_url_input")
                        )
                        Spacer(Modifier.height(8.dp))
                        FilledTonalButton(
                            onClick = {
                                onServerUrlSave(serverInput)
                                showServerBox = false
                            },
                            modifier = Modifier.align(Alignment.End).testTag("server_url_save")
                        ) {
                            Text(strings.save)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
