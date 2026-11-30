package com.example.mobile_app.ui.theme.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mobile_app.data.AuthException
import kotlinx.coroutines.launch

@Composable
internal fun AuthAction(
    label: String,
    pendingLabel: String,
    action: suspend () -> Unit
) {
    val scope = rememberCoroutineScope()
    var pending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    error?.let {
        Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
    }

    PrimaryButton(
        text = if (pending) pendingLabel else label,
        enabled = !pending,
        onClick = {
            if (!pending) {
                pending = true
                error = null
                scope.launch {
                    try {
                        action()
                    } catch (failure: AuthException) {
                        error = failure.message
                    } finally {
                        pending = false
                    }
                }
            }
        }
    )
}
