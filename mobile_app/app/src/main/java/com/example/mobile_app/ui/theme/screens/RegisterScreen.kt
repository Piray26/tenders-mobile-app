package com.example.mobile_app.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobile_app.data.UserProfile
import com.example.mobile_app.ui.theme.components.AppHeader
import com.example.mobile_app.ui.theme.components.AuthAction
import com.example.mobile_app.ui.theme.components.AuthTabSwitcher
import com.example.mobile_app.ui.theme.components.LabeledField
import com.example.mobile_app.ui.theme.components.TermsFooter
import com.example.mobile_app.ui.theme.*

private val spheres = listOf("Строительство", "IT и связь", "Медицина", "Логистика", "Образование")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onGoLogin: () -> Unit,
    onRegister: suspend (profile: UserProfile, password: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var fio by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var org by remember { mutableStateOf("") }
    var sphere by remember { mutableStateOf("Строительство") }
    var showPass by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }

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

        AuthTabSwitcher(selectedAuth = false, onSelect = { if (it) onGoLogin() })
        Spacer(Modifier.height(24.dp))

        LabeledField("ФИО", fio, { fio = it }, Icons.Outlined.Person, "Иванов Иван Иванович")
        Spacer(Modifier.height(16.dp))

        LabeledField("Email", email, { email = it }, Icons.Outlined.MailOutline, "name@company.ru")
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
        Spacer(Modifier.height(16.dp))

        LabeledField(
            "Название организации",
            org,
            { org = it },
            Icons.Outlined.Business,
            "ООО «Компания»"
        )
        Spacer(Modifier.height(16.dp))

        // Выпадающий список «Сфера деятельности»
        Column(Modifier.fillMaxWidth()) {
            Text("Сфера деятельности", fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(6.dp))
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(
                    value = sphere,
                    onValueChange = {},
                    readOnly = true,
                    leadingIcon = { Icon(Icons.Outlined.Apartment, null, tint = TextSecondary, modifier = Modifier.size(20.dp)) },
                    trailingIcon = { Icon(Icons.Filled.ExpandMore, null, tint = TextSecondary) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Outline,
                        focusedBorderColor = Primary,
                        unfocusedContainerColor = FieldBg,
                        focusedContainerColor = FieldBg
                    )
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    spheres.forEach { s ->
                        DropdownMenuItem(
                            text = { Text(s) },
                            onClick = { sphere = s; expanded = false }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        AuthAction(label = "Зарегистрироваться", pendingLabel = "Регистрируем…") {
            onRegister(UserProfile(fio.trim(), email.trim(), org.trim(), sphere), password)
        }

        Spacer(Modifier.height(20.dp))
        TermsFooter()
    }
}
