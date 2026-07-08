package com.example.upnsalud.presentation.ui.screens.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.upnsalud.ui.theme.*
import com.example.upnsalud.presentation.ui.components.*
import com.example.upnsalud.presentation.viewmodel.UpnViewModel
import com.example.upnsalud.ui.theme.UpnMuted
import com.example.upnsalud.ui.theme.UpnSoft
import com.example.upnsalud.ui.theme.UpnText
import com.example.upnsalud.ui.theme.UpnYellowDark
import com.example.upnsalud.presentation.viewmodel.AuthViewModel
import androidx.compose.material3.CircularProgressIndicator
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.upnsalud.domain.model.Gender
import com.example.upnsalud.domain.validation.ProfileValidator


@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onCodeSent: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var accepted by remember { mutableStateOf(false) }
    val authState by authViewModel.authState.collectAsState()
    var selectedGender by remember { mutableStateOf(Gender.UNSPECIFIED) }
    var localMessage by remember { mutableStateOf("") }

    UpnDetailScreen(onBack = onBack) {
            UpnTitle(
                title = "Crear cuenta",
                subtitle = "Completa tus datos para\ncrear tu cuenta"
            )

            Spacer(modifier = Modifier.height(14.dp))

            UpnTextField(name, { name = it }, "Nombre completo", leadingIcon = Icons.Outlined.Person, imeAction = ImeAction.Next)
            Spacer(modifier = Modifier.height(10.dp))
            UpnTextField(email, { email = it }, "tu.nombre@upn.edu.pe", label = "Correo universitario", leadingIcon = Icons.Outlined.Email, imeAction = ImeAction.Next)
            Spacer(modifier = Modifier.height(10.dp))
            UpnTextField(pass, { pass = it }, "••••••••", label = "Contraseña", leadingIcon = Icons.Outlined.Lock, isPassword = true, imeAction = ImeAction.Next)
            Spacer(modifier = Modifier.height(10.dp))
            UpnTextField(confirm, { confirm = it }, "••••••••", label = "Confirmar contraseña", leadingIcon = Icons.Outlined.Lock, isPassword = true, imeAction = ImeAction.Done)

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = accepted,
                    onCheckedChange = { accepted = it }
                )
                Text("Acepto los ", fontSize = 13.sp)
                Text(
                    "términos y condiciones",
                    fontSize = 13.sp,
                    color = UpnYellowDark,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            UpnPrimaryButton(
                text = "Registrarme",
                onClick = {
                    localMessage = ""

                    if (name.isBlank()) {
                        localMessage = "Ingresa tu nombre completo."
                        return@UpnPrimaryButton
                    }

                    if (email.isBlank()) {
                        localMessage = "Ingresa tu correo universitario."
                        return@UpnPrimaryButton
                    }

                    if (pass.length < 8) {
                        localMessage = "La contraseña debe tener al menos 8 caracteres."
                        return@UpnPrimaryButton
                    }

                    if (pass != confirm) {
                        localMessage = "Las contraseñas no coinciden."
                        return@UpnPrimaryButton
                    }

                    if (!accepted) {
                        localMessage = "Debes aceptar los términos y condiciones."
                        return@UpnPrimaryButton
                    }

                    authViewModel.signUp(
                        name = name,
                        email = email,
                        password = pass,
                        onCodeSent = onCodeSent
                    )
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (authState.isLoading) {
                CircularProgressIndicator()
            }

            if (localMessage.isNotBlank()) {
                Text(
                    text = localMessage,
                    fontSize = 13.sp,
                    color = UpnMuted
                )
            }

            if (authState.message.isNotBlank()) {
                Text(
                    text = authState.message,
                    fontSize = 13.sp,
                    color = UpnMuted
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun ForgotPasswordScreen(
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onPasswordChanged: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var codeSent by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    UpnDetailScreen(onBack = onBack) {
            UpnTitle(
                title = "Recuperar\ncontraseña",
                subtitle = if (!codeSent) {
                    "Ingresa tu correo universitario\ny te enviaremos un código para\nrestablecer tu contraseña."
                } else {
                    "Ingresa el código enviado a tu correo\ny crea una nueva contraseña."
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(UpnSoft),
                contentAlignment = Alignment.Center
            ) {
                Text("✉", fontSize = 48.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            UpnTextField(
                value = email,
                onValueChange = { email = it },
                label = "Correo universitario",
                placeholder = "tu.nombre@upn.edu.pe",
                leadingIcon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done
            )

            if (codeSent) {
                Spacer(modifier = Modifier.height(10.dp))

                UpnTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = "Código recibido",
                    placeholder = "Código de verificación",
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                )

                Spacer(modifier = Modifier.height(10.dp))

                UpnTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = "Nueva contraseña",
                    placeholder = "••••••••",
                    isPassword = true,
                    imeAction = ImeAction.Next
                )

                Spacer(modifier = Modifier.height(10.dp))

                UpnTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = "Confirmar nueva contraseña",
                    placeholder = "••••••••",
                    isPassword = true,
                    imeAction = ImeAction.Done
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            UpnPrimaryButton(
                text = when {
                    loading -> "Procesando..."
                    !codeSent -> "Enviar código"
                    else -> "Restablecer contraseña"
                },
                onClick = {
                    loading = true
                    message = ""

                    if (!codeSent) {
                        authViewModel.sendPasswordResetCode(
                            email = email,
                            onSuccess = {
                                loading = false
                                codeSent = true
                                message = "Código enviado. Revisa tu correo electrónico."
                            },
                            onError = { error ->
                                loading = false
                                message = error
                            }
                        )
                    } else {
                        authViewModel.confirmPasswordReset(
                            email = email,
                            code = code,
                            newPassword = newPassword,
                            confirmPassword = confirmPassword,
                            onSuccess = {
                                loading = false
                                message = "Contraseña restablecida correctamente."
                                onPasswordChanged()
                            },
                            onError = { error ->
                                loading = false
                                message = error
                            }
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (message.isNotBlank()) {
                UpnCardBox(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (codeSent) "✅" else "ℹ️",
                            fontSize = 28.sp
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Text(
                            text = message,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = UpnText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun CompleteProfileScreen(
    viewModel: UpnViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var career by remember { mutableStateOf("") }
    var cycle by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf(Gender.UNSPECIFIED) }
    var errorMessage by remember { mutableStateOf("") }

    UpnDetailScreen(onBack = onBack) {
            UpnTitle(
                title = "Completa tu perfil",
                subtitle = "Cuéntanos un poco más para ofrecerte\nrecomendaciones personalizadas."
            )

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(UpnSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (selectedGender) {
                        Gender.MALE -> "👨"
                        Gender.FEMALE -> "👩"
                        Gender.OTHER -> "🧑"
                        Gender.UNSPECIFIED -> "🧑"
                    },
                    fontSize = 40.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            DialogPickerRow(
                emoji = "🗓",
                title = "Edad",
                value = age.ifBlank { "Selecciona tu edad" },
                options = (16..35).map { "$it años" },
                onSelected = {
                    age = it
                    errorMessage = ""
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            DialogPickerRow(
                emoji = "🎓",
                title = "Carrera",
                value = career.ifBlank { "Selecciona tu carrera" },
                options = listOf(
                    "Ingeniería de Sistemas",
                    "Ingeniería Industrial",
                    "Administración",
                    "Contabilidad",
                    "Psicología",
                    "Arquitectura"
                ),
                onSelected = {
                    career = it
                    errorMessage = ""
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            DialogPickerRow(
                emoji = "📊",
                title = "Ciclo",
                value = cycle.ifBlank { "Selecciona tu ciclo" },
                options = (1..10).map { "Ciclo $it" },
                onSelected = {
                    cycle = it
                    errorMessage = ""
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Género",
                fontSize = 14.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GenderOptionCard(
                    label = "Hombre",
                    emoji = "👨",
                    selected = selectedGender == Gender.MALE,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        selectedGender = Gender.MALE
                        errorMessage = ""
                    }
                )

                GenderOptionCard(
                    label = "Mujer",
                    emoji = "👩",
                    selected = selectedGender == Gender.FEMALE,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        selectedGender = Gender.FEMALE
                        errorMessage = ""
                    }
                )

                GenderOptionCard(
                    label = "Otro",
                    emoji = "🧑",
                    selected = selectedGender == Gender.OTHER,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        selectedGender = Gender.OTHER
                        errorMessage = ""
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            UpnCardBox(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⚖", fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Peso / altura",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    UpnTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        placeholder = "Peso (kg)",
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "/",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    UpnTextField(
                        value = height,
                        onValueChange = { height = it },
                        placeholder = "Altura (cm)",
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (errorMessage.isNotBlank()) {
                UpnCardBox(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = errorMessage,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = Color.Red
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            UpnPrimaryButton(
                text = "Continuar",
                onClick = {
                    errorMessage = when {
                        !ProfileValidator.isAgeValid(age) -> "Selecciona una edad válida."
                        !ProfileValidator.isCareerValid(career) -> "Selecciona tu carrera."
                        !ProfileValidator.isCycleValid(cycle) -> "Selecciona tu ciclo académico."
                        selectedGender == Gender.UNSPECIFIED -> "Selecciona tu género."
                        !ProfileValidator.isWeightValid(weight) -> "Ingresa un peso válido entre 30 y 200 kg."
                        !ProfileValidator.isHeightValid(height) -> "Ingresa una altura válida entre 120 y 220 cm."
                        else -> ""
                    }

                    if (errorMessage.isNotBlank()) {
                        return@UpnPrimaryButton
                    }

                    viewModel.updateProfile(
                        name = state.user.name,
                        email = state.user.email,
                        career = career,
                        cycle = cycle,
                        gender = selectedGender,
                        age = age,
                        weight = weight,
                        height = height
                    )

                    onContinue()
                }
            )

            Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun GoalsScreen(
    viewModel: UpnViewModel,
    onBack: () -> Unit,
    onSave: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    val goals = listOf(
        Triple("🌙", "Dormir mejor", "Dormir mejor"),
        Triple("💧", "Beber más agua", "Beber más agua"),
        Triple("🥗", "Comer saludable", "Comer saludable"),
        Triple("👟", "Hacer ejercicio", "Hacer ejercicio"),
        Triple("🙂", "Reducir estrés", "Reducir estrés"),
        Triple("🧠", "Mejorar\nconcentración", "Mejorar concentración")
    )

    UpnDetailScreen(onBack = onBack) {
            UpnTitle(
                title = "Elige tus objetivos",
                subtitle = "Selecciona los objetivos que\nquieres trabajar."
            )

            Spacer(modifier = Modifier.height(14.dp))

            goals.chunked(2).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    rowItems.forEach { goal ->
                        HabitOptionCard(
                            emoji = goal.first,
                            title = goal.second,
                            selected = goal.third in state.selectedGoals,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.toggleGoal(goal.third) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            UpnPrimaryButton(
                text = "Guardar objetivos",
                onClick = onSave
            )

            Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun ProfileSelectRow(
    emoji: String,
    title: String,
    subtitle: String
) {
    UpnCardBox(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 25.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Text(subtitle, fontSize = 13.sp, color = UpnMuted)
            }
            Text("⌄", fontSize = 20.sp)
        }
    }
}

@Composable
private fun GenderOptionCard(
    label: String,
    emoji: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) UpnYellow.copy(alpha = 0.18f) else UpnCard)
            .clickable(interactionSource = null, indication = null) { onClick() }
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = emoji,
                fontSize = 28.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = UpnBlack
            )
        }
    }
}
