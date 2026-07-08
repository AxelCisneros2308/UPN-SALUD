package com.example.upnsalud.presentation.ui.screens.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import com.example.upnsalud.R
import com.example.upnsalud.ui.theme.*
import com.example.upnsalud.presentation.ui.components.*
import com.example.upnsalud.presentation.viewmodel.AuthViewModel
import com.example.upnsalud.ui.theme.UpnBlack
import com.example.upnsalud.ui.theme.UpnLine
import com.example.upnsalud.ui.theme.UpnMuted
import com.example.upnsalud.ui.theme.UpnSoft
import com.example.upnsalud.ui.theme.UpnText
import com.example.upnsalud.ui.theme.UpnYellow
import com.example.upnsalud.ui.theme.UpnYellowDark
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.platform.LocalContext
import com.example.upnsalud.data.util.NetworkUtils
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onContinue: () -> Unit
) {
    UpnAuthScreen(
        scrollable = false,
        horizontalPadding = 30.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_upn),
                contentDescription = "UPN Salud+",
                modifier = Modifier.size(180.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Pequeños hábitos,\ngrandes cambios",
                fontSize = 21.sp,
                lineHeight = 28.sp,
                color = UpnBlack,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .size(180.dp)
                    .clip(CircleShape)
                    .background(UpnSoft),
                contentAlignment = Alignment.Center
            ) {
                Text("🧘‍♂️", fontSize = 90.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))

            Column(
                modifier = Modifier.clickable(interactionSource = null, indication = null) { onContinue() },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("☝", fontSize = 32.sp, color = UpnYellow)
                Text(
                    text = "Toca para continuar",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = UpnBlack
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun OnboardingOneScreen(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    var studentEmojiIndex by remember { mutableStateOf(0) }
    val studentEmojis = listOf("👩‍🎓", "👨‍🎓")

    LaunchedEffect(Unit) {
        while (true) {
            delay(1800)
            studentEmojiIndex = (studentEmojiIndex + 1) % studentEmojis.size
        }
    }

    UpnAuthScreen {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.weight(1f))

            AssistChip(
                onClick = onSkip,
                label = {
                    Text("Omitir", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                },
                shape = RoundedCornerShape(20.dp),
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = UpnSoft,
                    labelColor = UpnMuted
                )
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier.size(172.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(148.dp)
                    .clip(CircleShape)
                    .background(UpnSoft.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                Text(studentEmojis[studentEmojiIndex], fontSize = 86.sp)
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "Tu bienestar,\ntu mejor rendimiento",
            fontSize = 29.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Black,
            color = UpnBlack,
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .padding(top = 12.dp)
                .width(48.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(UpnYellow)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Pequeños hábitos diarios y saludables\nmejoran tu energía, concentración\ny estado de ánimo.",
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = UpnMuted,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MiniHabit("🌙", "Dormir", Modifier.weight(1f))
            MiniHabit("💧", "Agua", Modifier.weight(1f))
            MiniHabit("🥗", "Comida", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 34.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MiniHabit("👟", "Ejercicio", Modifier.weight(1f))
            MiniHabit("🙂", "Ánimo", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .width(20.dp)
                .height(6.dp)
                .clip(CircleShape)
                .background(UpnYellow)
        )

        Spacer(modifier = Modifier.height(22.dp))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            UpnPrimaryButton(
                text = "Siguiente",
                arrow = true,
                onClick = onNext,
                modifier = Modifier.fillMaxWidth(0.72f)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun OnboardingTwoScreen(
    onStart: () -> Unit,
    onSkip: () -> Unit
) {
    UpnAuthScreen {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            AssistChip(
                onClick = onSkip,
                label = {
                    Text("Omitir", fontWeight = FontWeight.Bold)
                },
                shape = RoundedCornerShape(18.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Registra, analiza\ny mejora",
            fontSize = 26.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Black,
            color = UpnBlack
        )

        Box(
            modifier = Modifier
                .padding(top = 10.dp)
                .width(32.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(UpnYellow)
        )

        Spacer(modifier = Modifier.height(24.dp))

        FeatureCard(
            "📋",
            "Seguimiento diario",
            "Registra tus hábitos y actividades de forma rápida y sencilla."
        )

        Spacer(modifier = Modifier.height(16.dp))

        FeatureCard(
            "📊",
            "Estadísticas",
            "Visualiza tu progreso con gráficos claros y motivadores."
        )

        Spacer(modifier = Modifier.height(16.dp))

        FeatureCard(
            "🔔",
            "Recordatorios",
            "Recibe notificaciones para mantener tus hábitos al día."
        )

        Spacer(modifier = Modifier.weight(1f))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            UpnPrimaryButton(
                text = "Comenzar",
                arrow = true,
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(0.55f)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    lastUserEmail: String = "",
    onLogin: (String, String) -> Unit,
    onOfflineLogin: ((String) -> Unit)? = null,
    onRegister: () -> Unit,
    onForgot: () -> Unit
) {
    val context = LocalContext.current

    var email by remember(lastUserEmail) { mutableStateOf(lastUserEmail) }
    var password by remember { mutableStateOf("") }
    var localMessage by remember { mutableStateOf("") }
    val authState by authViewModel.authState.collectAsState()

    UpnAuthScreen {
        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_upn),
                contentDescription = "UPN Salud+",
                modifier = Modifier.size(140.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Inicia sesión para continuar",
                fontSize = 15.sp,
                color = UpnMuted
            )

            Spacer(modifier = Modifier.height(20.dp))

            UpnTextField(
                value = email,
                onValueChange = { email = it },
                label = "Correo universitario",
                placeholder = "tu.nombre@upn.edu.pe",
                leadingIcon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )

            Spacer(modifier = Modifier.height(12.dp))

            UpnTextField(
                value = password,
                onValueChange = { password = it },
                label = "Contraseña",
                placeholder = "••••••••",
                leadingIcon = Icons.Outlined.Lock,
                isPassword = true,
                imeAction = ImeAction.Done
            )

            Spacer(modifier = Modifier.height(16.dp))

            UpnPrimaryButton(
                text = "Iniciar sesión",
                onClick = {
                    localMessage = ""

                    if (NetworkUtils.isOnline(context)) {
                        authViewModel.signIn(
                            email = email,
                            password = password,
                            onSuccess = onLogin
                        )
                    } else {
                        if (onOfflineLogin != null) {
                            onOfflineLogin(email.trim().lowercase())
                        } else {
                            localMessage = "No hay internet. Primero debes iniciar sesión con conexión."
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (authState.isLoading) {
                CircularProgressIndicator()
            }

            if (authState.message.isNotBlank()) {
                Text(
                    text = authState.message,
                    fontSize = 13.sp,
                    color = UpnMuted
                )
            }

            if (localMessage.isNotBlank()) {
                Text(
                    text = localMessage,
                    fontSize = 13.sp,
                    color = UpnMuted
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "¿Olvidaste tu contraseña?",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = UpnBlack,
                modifier = Modifier.clickable(interactionSource = null, indication = null) { onForgot() }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                Text("  o  ", color = UpnMuted)
                HorizontalDivider(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row {
                Text("¿No tienes cuenta? ", color = UpnText)
                Text(
                    text = "Regístrate",
                    color = UpnYellowDark,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(interactionSource = null, indication = null) { onRegister() }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun MiniHabit(
    emoji: String,
    title: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.heightIn(min = 92.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = UpnCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        border = BorderStroke(1.dp, UpnLine.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(UpnSoft.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emoji,
                    fontSize = 25.sp,
                    lineHeight = 27.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                color = UpnBlack
            )
        }
    }
}

@Composable
private fun FeatureCard(
    emoji: String,
    title: String,
    description: String
) {
    UpnCardBox(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            EmojiCircle(emoji, size = 70)

            Spacer(modifier = Modifier.width(18.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = description,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = UpnMuted
                )
            }
        }
    }
}
