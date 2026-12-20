package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.components.GlassSurface
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.UchqunTheme

@Composable
fun LoginScreen(
    state: MainUiState,
    strings: I18n.Strings,
    onLangChange: (String) -> Unit,
    onThemeToggle: () -> Unit,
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minimal top controls
        Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("uz" to "UZ", "ru" to "RU", "en" to "EN").forEach { (key, label) ->
                    val selected = state.prefs.lang == key
                    Surface(
                        onClick = { onLangChange(key) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) ext.accentSoft else Color.Transparent,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("lang_pill_$key")
                    ) {
                        Text(
                            text = label,
                            color = if (selected) ext.accent else ext.subtleText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            IconButton(onClick = onThemeToggle, modifier = Modifier.testTag("login_theme_toggle")) {
                Icon(
                    if (ext.isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = strings.theme,
                    tint = ext.subtleText
                )
            }
        }

        Spacer(Modifier.height(52.dp))

        // Luminous glossy messenger emblem
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(ext.accentGradient)
                .border(1.5.dp, Color.White.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ChatBubble,
                contentDescription = strings.appName,
                tint = Color.White,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = strings.appName,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Tez, sodda va qulay messenjer",
            style = MaterialTheme.typography.bodyMedium,
            color = ext.subtleText,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        GlassCard(
            cornerRadius = 28.dp,
            strong = true,
            glow = true,
            modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                AnimatedContent(targetState = state.loginStep, label = "loginStep") { step ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        when (step) {
                            LoginStep.PHONE -> {
                                Text(strings.signIn, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text("Davom etish uchun telefon raqamingizni kiriting", style = MaterialTheme.typography.bodySmall, color = ext.subtleText)
                                Spacer(Modifier.height(18.dp))
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text(strings.phoneHint) },
                                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { if (!state.authLoading) onSendCode(phone) }),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("phone_input")
                                )
                                Spacer(Modifier.height(18.dp))
                                Button(
                                    onClick = { onSendCode(phone) },
                                    enabled = !state.authLoading && phone.replace(Regex("\\D"), "").length >= 7,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("send_code_btn")
                                ) {
                                    if (state.authLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                                    } else {
                                        Text(strings.sendCode, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            LoginStep.CODE -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = onResetStep) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                                    }
                                    Text(strings.codeLabel, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = code,
                                    onValueChange = { code = it },
                                    label = { Text(strings.codeHint) },
                                    leadingIcon = { Icon(Icons.Default.Sms, contentDescription = null) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { if (!state.authLoading) onSubmitCode(code) }),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("code_input")
                                )
                                Spacer(Modifier.height(18.dp))
                                Button(
                                    onClick = { onSubmitCode(code) },
                                    enabled = !state.authLoading && code.trim().length >= 4,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_code_btn")
                                ) {
                                    if (state.authLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                                    } else {
                                        Text(strings.signIn, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            LoginStep.PASSWORD -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = onResetStep) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                                    }
                                    Text(strings.passwordLabel, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    label = { Text(strings.passwordHint) },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { if (!state.authLoading) onSubmitPassword(password) }),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("password_input")
                                )
                                Spacer(Modifier.height(18.dp))
                                Button(
                                    onClick = { onSubmitPassword(password) },
                                    enabled = !state.authLoading && password.isNotEmpty(),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_password_btn")
                                ) {
                                    if (state.authLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                                    } else {
                                        Text(strings.signIn, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = !state.authError.isNullOrBlank()) {
                    Surface(
                        color = StatusDanger.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 14.dp)
                    ) {
                        Text(
                            text = state.authError.orEmpty(),
                            color = StatusDanger,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}
