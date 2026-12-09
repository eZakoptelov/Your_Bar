package com.example.yourbar.profile.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yourbar.R
import com.example.yourbar.core.compose.OriginalText
import com.example.yourbar.core.compose.OriginalTheme
import com.example.yourbar.core.compose.SteelButton
import com.example.yourbar.core.theme.AppTheme
import com.example.yourbar.profile.presentation.viewmodel.ProfileUiState
import androidx.compose.foundation.clickable
import androidx.compose.runtime.LaunchedEffect

@Composable
fun ProfileScreen(state: ProfileUiState, isAdmin: Boolean, selectedTheme: AppTheme,
    onTheme: (AppTheme) -> Unit, onSave: (String, String) -> Unit, onLogout: () -> Unit,
    onAdmin: (String) -> Unit, onExitAdmin: () -> Unit, onMessage: (String) -> Unit,
    resumeCount: Int = 0) {
    var name by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var adminPassword by remember { mutableStateOf("") }
    var showAdmin by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(resumeCount) { showAdmin = false; adminPassword = "" }
    Column(Modifier.fillMaxSize().background(colorResource(R.color.surface)).imePadding()
        .verticalScroll(rememberScrollState()).padding(24.dp)) {
        OriginalText("Профиль", 24, Modifier.align(Alignment.CenterHorizontally), bold = true)
        Spacer(Modifier.height(24.dp))
        val shape = RoundedCornerShape(16.dp)
        Column(Modifier.fillMaxWidth().background(colorResource(R.color.surface_variant), shape)
            .border(1.dp, colorResource(R.color.outline), shape).padding(16.dp)) {
            OriginalText("Оформление", 18, bold = true)
            Spacer(Modifier.height(8.dp))
            Column(Modifier.selectableGroup()) {
                listOf(AppTheme.SYSTEM to "Как на устройстве", AppTheme.LIGHT to "Светлая", AppTheme.DARK to "Тёмная").forEach { (theme, label) ->
                    Row(Modifier.fillMaxWidth().height(46.dp)
                        .selectable(selectedTheme == theme, role = Role.RadioButton, onClick = { onTheme(theme) }),
                        verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                            RadioButton(selectedTheme == theme, onClick = null, colors = RadioButtonDefaults.colors(
                                selectedColor = colorResource(R.color.accent), unselectedColor = colorResource(R.color.text_secondary)))
                        }
                        OriginalText(label, 14)
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        if (state.hasProfile) {
            OriginalText(state.profileName.orEmpty(), 20, Modifier.align(Alignment.CenterHorizontally), bold = true)
            Spacer(Modifier.height(16.dp))
            DangerButton("Сбросить профиль", onLogout, 12)
        } else {
            OriginalText("Создание профиля", 18, bold = true)
            Spacer(Modifier.height(16.dp))
            ProfileInput(name, { name = it }, "Ваше имя", KeyboardOptions(capitalization = KeyboardCapitalization.Words))
            Spacer(Modifier.height(12.dp))
            ProfileInput(password, { password = it }, "Пароль", KeyboardOptions(keyboardType = KeyboardType.Password),
                transformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailing = { EyeButton(passwordVisible) { passwordVisible = !passwordVisible } })
            Spacer(Modifier.height(16.dp))
            SteelButton("Сохранить профиль", {
                val trimmedName = name.trim()
                val trimmedPassword = password.trim()
                when {
                    trimmedName.isEmpty() -> onMessage("Введите имя")
                    trimmedPassword.isEmpty() -> onMessage("Введите пароль")
                    else -> { onSave(trimmedName.replaceFirstChar { it.uppercase() }, trimmedPassword); password = "" }
                }
            }, Modifier.fillMaxWidth(), height = 48.dp)
        }
        Spacer(Modifier.height(24.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(colorResource(R.color.text_secondary)))
        Spacer(Modifier.height(24.dp))
        val outline = RoundedCornerShape(24.dp)
        Box(Modifier.fillMaxWidth().height(48.dp).padding(vertical = 6.dp)
            .clip(outline).border(2.dp, colorResource(R.color.text_secondary), outline)
            .clickable(role = Role.Button) { showAdmin = true }, contentAlignment = Alignment.Center) {
            OriginalText("ВХОД АДМИНИСТРАТОРА", 16, spacing = 0.06f)
        }
        if (isAdmin) {
            Spacer(Modifier.height(12.dp))
            DangerButton("Выйти из режима администратора", onExitAdmin, 24)
        }
        if (showAdmin) {
            LaunchedEffect(Unit) { focusRequester.requestFocus() }
            Spacer(Modifier.height(6.dp))
            ProfileInput(adminPassword, { adminPassword = it }, "Введите пароль",
                KeyboardOptions(keyboardType = KeyboardType.Password), Modifier.focusRequester(focusRequester),
                transformation = PasswordVisualTransformation())
            Spacer(Modifier.height(6.dp))
            Row {
                SteelButton("Отмена", { showAdmin = false; adminPassword = "" }, Modifier.weight(1f), height = 44.dp)
                Spacer(Modifier.width(8.dp))
                SteelButton("Войти", { onAdmin(adminPassword); adminPassword = "" }, Modifier.weight(1f), height = 44.dp)
            }
        }
    }
}

@Composable
private fun ProfileInput(value: String, onChange: (String) -> Unit, label: String, keyboard: KeyboardOptions,
    modifier: Modifier = Modifier, transformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null) {
    OutlinedTextField(value, onChange, modifier = modifier.fillMaxWidth(),
        label = { Text(label, color = colorResource(R.color.text_secondary)) },
        textStyle = TextStyle(fontSize = 16.sp), singleLine = true,
        shape = RoundedCornerShape(12.dp), visualTransformation = transformation,
        keyboardOptions = keyboard, trailingIcon = trailing,
        colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = colorResource(R.color.outline),
            focusedBorderColor = colorResource(R.color.accent),
            focusedTextColor = colorResource(R.color.text_primary), unfocusedTextColor = colorResource(R.color.text_primary)))
}

@Composable
private fun EyeButton(visible: Boolean, onClick: () -> Unit) {
    val ink = colorResource(R.color.text_secondary)
    val surface = colorResource(R.color.surface)
    val description = if (visible) "Скрыть пароль" else "Показать пароль"
    IconButton(onClick, Modifier.semantics { contentDescription = description }) {
        Canvas(Modifier.size(24.dp)) {
            val w = size.width; val h = size.height
            val eye = Path().apply {
                moveTo(w * 0.08f, h * 0.5f)
                quadraticBezierTo(w * 0.5f, -h * 0.12f, w * 0.92f, h * 0.5f)
                quadraticBezierTo(w * 0.5f, h * 1.12f, w * 0.08f, h * 0.5f)
                close()
            }
            drawPath(eye, ink)
            drawCircle(surface, w * 0.19f)
            drawCircle(ink, w * 0.11f)
            if (visible) drawLine(ink, Offset(w * 0.12f, h * 0.12f), Offset(w * 0.88f, h * 0.88f), strokeWidth = 2.dp.toPx())
        }
    }
}

@Composable
private fun DangerButton(label: String, onClick: () -> Unit, radius: Int) {
    Button(onClick, Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(radius.dp),
        colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.danger))) {
        OriginalText(label, 16, colorId = R.color.on_danger)
    }
}

@Preview(name = "Light", showBackground = true, widthDp = 393, heightDp = 740)
@Preview(name = "Dark", showBackground = true, widthDp = 393, heightDp = 740,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfilePreview() { OriginalTheme { ProfileScreen(ProfileUiState(), false, AppTheme.SYSTEM, {}, { _, _ -> }, {}, {}, {}, {}) } }
