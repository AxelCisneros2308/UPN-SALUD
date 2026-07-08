package com.example.upnsalud.presentation.ui.screens.setup

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.upnsalud.presentation.ui.components.UpnCardBox
import com.example.upnsalud.presentation.ui.components.UpnDetailScreen
import com.example.upnsalud.presentation.ui.components.UpnPrimaryButton
import com.example.upnsalud.presentation.ui.components.UpnTextField
import com.example.upnsalud.presentation.ui.components.UpnTitle
import com.example.upnsalud.presentation.viewmodel.AuthViewModel
import com.example.upnsalud.ui.theme.UpnText

@Composable
fun ChangePasswordScreen(
    authViewModel: AuthViewModel,
    onBack: () -> Unit
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    UpnDetailScreen(onBack = onBack) {
        UpnTitle(
            title = "Cambiar\ncontraseña",
            subtitle = "Ingresa tu contraseña actual\ny define una nueva contraseña."
        )

        Spacer(modifier = Modifier.height(16.dp))

        UpnTextField(
            value = currentPassword,
            onValueChange = { currentPassword = it },
            label = "Contraseña actual",
            placeholder = "••••••••",
            leadingIcon = Icons.Outlined.Lock,
            isPassword = true,
            imeAction = ImeAction.Next
        )

        Spacer(modifier = Modifier.height(14.dp))

        UpnTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = "Nueva contraseña",
            placeholder = "••••••••",
            leadingIcon = Icons.Outlined.Lock,
            isPassword = true,
            imeAction = ImeAction.Next
        )

        Spacer(modifier = Modifier.height(14.dp))

        UpnTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = "Confirmar nueva contraseña",
            placeholder = "••••••••",
            leadingIcon = Icons.Outlined.Lock,
            isPassword = true,
            imeAction = ImeAction.Done
        )

        Spacer(modifier = Modifier.height(24.dp))

        UpnPrimaryButton(
            text = if (loading) "Actualizando..." else "Cambiar contraseña",
            onClick = {
                loading = true
                message = ""

                authViewModel.changePassword(
                    currentPassword = currentPassword,
                    newPassword = newPassword,
                    confirmPassword = confirmPassword,
                    onSuccess = {
                        loading = false
                        message = "Contraseña actualizada correctamente."
                        currentPassword = ""
                        newPassword = ""
                        confirmPassword = ""
                    },
                    onError = { error ->
                        loading = false
                        message = error
                    }
                )
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (message.isNotBlank()) {
            UpnCardBox(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = message,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = UpnText
                )
            }
        }
    }
}
