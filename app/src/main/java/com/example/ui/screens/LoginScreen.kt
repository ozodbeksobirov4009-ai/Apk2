package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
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
import com.example.ui.theme.StatusAutoReply
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusGhost
import com.example.ui.theme.StatusPremium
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

    val pulse = rememberInfiniteTransition(label = "logoHalo")
    val haloScale by pulse.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "haloScale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top utility bar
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
                        border = BorderStroke(1.dp, if (selected) ext.accentSecondary.copy(alpha = 0.7f) else ext.glassBorder),
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("lang_pill_$key")
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            Row {
                IconButton(onClick = onOpenAppearance, modifier = Modifier.testTag("login_appearance_btn")) {
                    Icon(Icons.Default.Palette, contentDescription = strings.appearance, tint = ext.accent)
                }
                IconButton(onClick = onThemeToggle, modifier = Modifier.testTag("login_theme_toggle")) {
                    Icon(
                        if (ext.isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = strings.theme
                    )
                }
            }
        }

        Spacer(Modifier.height(34.dp))

        // Luminous halo emblem
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(136.dp)) {
            Box(
                modifier = Modifier
                    .size(126.dp)
                    .scale(haloScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(ext.accent.copy(alpha = 0.45f), ext.accentSecondary.copy(alpha = 0.16f), Color.Transparent)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .shadow(22.dp, RoundedCornerShape(30.dp), ambientColor = ext.accent, spotColor = ext.accentSecondary)
                    .clip(RoundedCornerShape(30.dp))
                    .background(ext.accentGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = strings.appName,
                    tint = Color.White,
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = strings.appName,
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 38.sp, letterSpacing = (-1).sp),
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = strings.tagline,
            style = MaterialTheme.typography.bodyMedium,
            color = ext.subtleText,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 310.dp)
        )

        Spacer(Modifier.height(18.dp))

        // Feature showcase chips
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            listOf(
                Triple(Icons.Default.SmartToy, "Avtojavob", StatusAutoReply),
                Triple(Icons.Default.AutoAwesome, "Sharpa", StatusGhost),
                Triple(Icons.Default.MusicNote, "Musiqa", StatusPremium),
                Triple(Icons.Default.Palette, "6+ Mavzu", ext.accent),
            ).forEach { (icon, label, color) ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = color.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
                        Text(label, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(26.dp))

        GlassCard(
            modifier = Modifier.fillMaxWidth().widthIn(max = 440.dp),
            cornerRadius = 30.dp,
            strong = true,
            glow = true,
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                // Step progress pill bar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val stepIdx = when (state.loginStep) {
                        LoginStep.PHONE -> 0
                        LoginStep.CODE -> 1
                        LoginStep.PASSWORD -> 2
                    }
                    repeat(3) { i ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (i <= stepIdx) ext.accentGradient
                                    else Brush.horizontalGradient(listOf(ext.glassBorder, ext.glassBorder))
                                )
                        )
                    }
                }

                AnimatedContent(targetState = state.loginStep, label = "loginStep") { step ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        when (step) {
                            LoginStep.PHONE -> {
                                Text(strings.signIn, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                                Spacer(Modifier.height(4.dp))
                                Text("Telegram hisobingiz bilan tezkor kiring", style = MaterialTheme.typography.bodySmall, color = ext.subtleText)
                                Spacer(Modifier.height(16.dp))
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text(strings.phoneHint) },
                                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = ext.accent) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { if (!state.authLoading) onSendCode(phone) }),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("phone_input")
                                )
                                Spacer(Modifier.height(18.dp))
                                GradientActionButton(
                                    text = strings.sendCode,
                                    loading = state.authLoading,
                                    enabled = !state.authLoading && phone.replace(Regex("\\D"), "").length >= 7,
                                    onClick = { onSendCode(phone) },
                                    modifier = Modifier.fillMaxWidth().testTag("send_code_btn")
                                )
                            }
                            LoginStep.CODE -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = onResetStep) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                                    }
                                    Text(strings.codeLabel, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                                }
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = code,
                                    onValueChange = { code = it },
                                    label = { Text(strings.codeHint) },
                                    leadingIcon = { Icon(Icons.Default.Sms, contentDescription = null, tint = ext.accent) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { if (!state.authLoading) onSubmitCode(code) }),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("code_input")
                                )
                                Spacer(Modifier.height(18.dp))
                                GradientActionButton(
                                    text = strings.signIn,
                                    loading = state.authLoading,
                                    enabled = !state.authLoading && code.trim().length >= 4,
                                    onClick = { onSubmitCode(code) },
                                    modifier = Modifier.fillMaxWidth().testTag("submit_code_btn")
                                )
                            }
                            LoginStep.PASSWORD -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = onResetStep) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                                    }
                                    Text(strings.passwordLabel, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                                }
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    label = { Text(strings.passwordHint) },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = ext.accent) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { if (!state.authLoading) onSubmitPassword(password) }),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("password_input")
                                )
                                Spacer(Modifier.height(18.dp))
                                GradientActionButton(
                                    text = strings.signIn,
                                    loading = state.authLoading,
                                    enabled = !state.authLoading && password.isNotEmpty(),
                                    onClick = { onSubmitPassword(password) },
                                    modifier = Modifier.fillMaxWidth().testTag("submit_password_btn")
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = !state.authError.isNullOrBlank()) {
                    Surface(
                        color = StatusDanger.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 14.dp)
                    ) {
                        Text(
                            text = state.authError.orEmpty(),
                            color = StatusDanger,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun GradientActionButton(
    text: String,
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = UchqunTheme.colors
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .height(54.dp)
            .clip(shape)
            .background(
                if (enabled) ext.accentGradient
                else Brush.horizontalGradient(listOf(ext.subtleText.copy(alpha = 0.3f), ext.subtleText.copy(alpha = 0.3f)))
            )
            .let { if (enabled) it.shadow(12.dp, shape, ambientColor = ext.accent, spotColor = ext.accentSecondary) else it }
            .clip(shape),
        contentAlignment = Alignment.Center
    ) {
        TextButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxSize(),
            shape = shape
        ) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.4.dp, color = Color.White)
            } else {
                Text(text, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
            }
        }
    }
}
