package com.example.upnsalud.presentation.ui.screens.setup

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import com.example.upnsalud.presentation.ui.components.UpnDetailScreen
import com.example.upnsalud.presentation.ui.components.UpnPrimaryButton
import com.example.upnsalud.presentation.ui.components.UpnTextField
import com.example.upnsalud.presentation.ui.components.UpnTitle
import com.example.upnsalud.presentation.viewmodel.AuthViewModel
import com.example.upnsalud.ui.theme.UpnMuted
import com.example.upnsalud.ui.theme.UpnYellow

@Composable
fun ConfirmAccountScreen(
    email: String,
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onConfirmed: () -> Unit
) {
    val state by authViewModel.authState.collectAsState()
    var code by remember { mutableStateOf("") }

    UpnDetailScreen(onBack = onBack) {
        UpnTitle(
            title = "Verifica tu correo",
            subtitle = "Te enviamos un código de autenticación a:\n$email"
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Ingresa el código recibido",
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        UpnTextField(
            value = code,
            onValueChange = { code = it },
            placeholder = "Código de verificación",
            leadingIcon = Icons.Outlined.Lock,
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        )

        Spacer(modifier = Modifier.height(24.dp))

        UpnPrimaryButton(
            text = "Confirmar cuenta",
            onClick = {
                authViewModel.confirmSignUp(
                    email = email,
                    code = code,
                    onConfirmed = onConfirmed
                )
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Reenviar código",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = UpnYellow,
            modifier = Modifier
                .padding(top = 8.dp, bottom = 24.dp)
                .clickable(interactionSource = null, indication = null) { authViewModel.resendCode(email) }
        )

        if (state.isLoading) {
            CircularProgressIndicator()
        }

        if (state.message.isNotBlank()) {
            Text(
                text = state.message,
                fontSize = 13.sp,
                color = UpnMuted,
                modifier = Modifier.padding(top = 14.dp)
            )
        }
    }
}
