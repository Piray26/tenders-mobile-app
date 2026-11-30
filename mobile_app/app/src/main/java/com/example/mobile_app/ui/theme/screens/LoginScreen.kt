package com.example.mobile_app.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobile_app.ui.theme.Background
import com.example.mobile_app.ui.theme.Primary
import com.example.mobile_app.ui.theme.TextSecondary
import com.example.mobile_app.ui.theme.components.AppHeader
import com.example.mobile_app.ui.theme.components.AuthAction
import com.example.mobile_app.ui.theme.components.AuthTabSwitcher
import com.example.mobile_app.ui.theme.components.LabeledField
import com.example.mobile_app.ui.theme.components.TermsFooter

@Composable
fun LoginScreen(
    onGoRegister: () -> Unit,
    onLogin: suspend (email: String, password: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppHeader()
        Spacer(Modifier.height(28.dp))

        AuthTabSwitcher(selectedAuth = true, onSelect = { if (!it) onGoRegister() })
        Spacer(Modifier.height(24.dp))

        LabeledField(
            label = "Email",
            value = email,
            onValueChange = { email = it },
            leadingIcon = Icons.Outlined.MailOutline,
            placeholder = "name@company.ru"
        )
        Spacer(Modifier.height(16.dp))

        LabeledField(
            label = "Пароль",
            value = password,
            onValueChange = { password = it },
            leadingIcon = Icons.Outlined.Lock,
            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
            trailing = {
                IconButton(onClick = { showPass = !showPass }) {
                    Icon(
                        if (showPass) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        if (showPass) "Скрыть пароль" else "Показать пароль", tint = TextSecondary
                    )
                }
            }
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text(
                "Забыли пароль?",
                fontSize = 13.sp,
                color = Primary,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 8.dp).clickable { /* TODO */ }
            )
        }

        Spacer(Modifier.height(22.dp))
        AuthAction(label = "Войти", pendingLabel = "Входим…") {
            onLogin(email, password)
        }

        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Нет аккаунта? ", fontSize = 13.sp, color = TextSecondary)
            Text(
                "Зарегистрироваться",
                fontSize = 13.sp,
                color = Primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onGoRegister)   // 👈 прямой clickable, импорт выше
            )
        }

        Spacer(Modifier.weight(1f))
        TermsFooter()
    }
}

