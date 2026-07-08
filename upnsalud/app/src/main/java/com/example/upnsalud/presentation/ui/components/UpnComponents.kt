package com.example.upnsalud.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.upnsalud.ui.theme.*
import com.example.upnsalud.presentation.navigation.Routes
import com.example.upnsalud.ui.theme.UpnBlack
import com.example.upnsalud.ui.theme.UpnCard
import com.example.upnsalud.ui.theme.UpnLine
import com.example.upnsalud.ui.theme.UpnMuted
import com.example.upnsalud.ui.theme.UpnSoft
import com.example.upnsalud.ui.theme.UpnText
import com.example.upnsalud.ui.theme.UpnYellow
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun UpnBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(UpnBackground)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = UpnSoft,
                radius = size.width * 0.36f,
                center = Offset(-size.width * 0.05f, -size.width * 0.05f)
            )

            drawCircle(
                color = UpnSoft,
                radius = size.width * 0.42f,
                center = Offset(size.width * 0.92f, size.height * 1.02f)
            )

            for (x in 0..6) {
                for (y in 0..5) {
                    drawCircle(
                        color = UpnYellow.copy(alpha = 0.35f),
                        radius = 2.2f,
                        center = Offset(
                            size.width - 150f + x * 22f,
                            size.height - 125f + y * 22f
                        )
                    )
                }
            }
        }

        content()
    }
}

@Composable
fun BackTopBar(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, start = 8.dp, end = 14.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = "Regresar",
            tint = UpnBlack,
            modifier = Modifier
                .size(24.dp)
                .clickable(interactionSource = null, indication = null) { onBack() }
        )

        Spacer(modifier = Modifier.weight(1f))
        trailing()
    }
}

@Composable
fun UpnTitle(
    title: String,
    subtitle: String? = null,
    center: Boolean = true
) {
    Column(
        horizontalAlignment = if (center) Alignment.CenterHorizontally else Alignment.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            fontSize = 24.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Black,
            color = UpnBlack
        )

        Box(
            modifier = Modifier
                .padding(top = 8.dp, bottom = 12.dp)
                .width(28.dp)
                .height(2.dp)
                .clip(RoundedCornerShape(50))
                .background(UpnYellow)
        )

        if (subtitle != null) {
            Text(
                text = subtitle,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = UpnMuted,
                modifier = Modifier.padding(horizontal = 22.dp)
            )
        }
    }
}

@Composable
fun UpnPrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    arrow: Boolean = false
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = UpnYellow,
            contentColor = UpnBlack
        ),
        shape = RoundedCornerShape(14.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            if (arrow) {
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    tint = UpnBlack,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun UpnTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    label: String? = null,
    leadingIcon: ImageVector? = null,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: androidx.compose.ui.text.input.ImeAction = androidx.compose.ui.text.input.ImeAction.Next,
    onImeAction: () -> Unit = {},
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    suffix: @Composable (() -> Unit)? = null
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        if (label != null) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = UpnText,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            suffix = suffix,
            placeholder = {
                Text(
                    text = placeholder,
                    color = UpnMuted.copy(alpha = 0.6f)
                )
            },
            leadingIcon = if (leadingIcon != null) {
                {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = UpnMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else null,
            trailingIcon = if (isPassword) {
                {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                        tint = UpnMuted,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(interactionSource = null, indication = null) {
                                passwordVisible = !passwordVisible
                            }
                    )
                }
            } else null,
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation(mask = '*')
            } else {
                VisualTransformation.None
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
                imeAction = imeAction
            ),
            keyboardActions = KeyboardActions(
                onDone = { onImeAction() },
                onNext = { onImeAction() },
                onSearch = { onImeAction() },
                onGo = { onImeAction() },
                onSend = { onImeAction() }
            ),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = UpnYellow,
                unfocusedBorderColor = UpnLine,
                focusedContainerColor = UpnCard,
                unfocusedContainerColor = UpnCard
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
        )
    }
}

@Composable
fun UpnCardBox(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = UpnCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, UpnLine.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogPickerRow(
    emoji: String,
    title: String,
    value: String,
    options: List<String>,
    onSelected: (String) -> Unit
) {
    var openSheet by remember { mutableStateOf(false) }
    val hasValue = value.isNotBlank() && !value.startsWith("Selecciona")

    UpnCardBox(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(interactionSource = null, indication = null) { openSheet = true },
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(UpnSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 24.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = UpnBlack
                )

                Text(
                    text = value,
                    fontSize = 13.sp,
                    color = if (hasValue) UpnText else UpnMuted
                )
            }

            Text("⌄", fontSize = 22.sp, color = UpnMuted)
        }
    }

    if (openSheet) {
        ModalBottomSheet(
            onDismissRequest = { openSheet = false },
            containerColor = UpnCard,
            dragHandle = {
                BottomSheetDefaults.DragHandle(color = UpnMuted.copy(alpha = 0.35f))
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 30.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 22.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = UpnBlack
                )

                Text(
                    text = "Desliza y selecciona una opción",
                    fontSize = 13.sp,
                    color = UpnMuted,
                    modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                )

                options.forEach { option ->
                    val selected = option == value

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) UpnYellow.copy(alpha = 0.20f) else Color.Transparent)
                            .clickable(interactionSource = null, indication = null) {
                                onSelected(option)
                                openSheet = false
                            }
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option,
                            fontSize = if (selected) 18.sp else 16.sp,
                            fontWeight = if (selected) FontWeight.Black else FontWeight.Medium,
                            color = UpnBlack,
                            modifier = Modifier.weight(1f)
                        )

                        if (selected) {
                            Text("✓", fontSize = 18.sp, fontWeight = FontWeight.Black, color = UpnYellow)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmojiCircle(
    emoji: String,
    size: Int = 70,
    backgroundAlpha: Float = 1f
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(UpnSoft.copy(alpha = backgroundAlpha)),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = (size / 2).sp)
    }
}

@Composable
fun HabitOptionCard(
    emoji: String,
    title: String,
    subtitle: String? = null,
    selected: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .heightIn(min = 110.dp)
            .clickable(interactionSource = null, indication = null) { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = UpnCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) UpnYellow else UpnLine
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(UpnYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✓", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .border(1.dp, UpnMuted.copy(alpha = 0.45f), CircleShape)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(emoji, fontSize = 34.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = title,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = UpnBlack,
                    maxLines = 2
                )

                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = UpnMuted
                    )
                }
            }
        }
    }
}

@Composable
fun UpnLogoLarge() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = UpnBlack)) {
                    append("UPN")
                }
                append("\n")
                withStyle(SpanStyle(color = UpnYellow)) {
                    append("Salud+")
                }
            },
            fontSize = 49.sp,
            lineHeight = 55.sp,
            fontWeight = FontWeight.Black
        )

        Box(
            modifier = Modifier
                .padding(top = 12.dp)
                .width(42.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(UpnYellow)
        )
    }
}

private data class BottomBarItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun UpnBottomBar(
    selectedRoute: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        BottomBarItem(Routes.DASHBOARD, "Inicio", Icons.Outlined.Home),
        BottomBarItem(Routes.HISTORY, "Historial", Icons.Outlined.History),
        BottomBarItem(Routes.STATS, "Estadísticas", Icons.Outlined.BarChart),
        BottomBarItem(Routes.REPORTS, "Reportes", Icons.Outlined.Description),
        BottomBarItem(Routes.PROFILE, "Perfil", Icons.Outlined.Person)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(UpnCard)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            items.forEach { item ->
                val selected = selectedRoute == item.route

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(interactionSource = null, indication = null) { if (item.route != selectedRoute) onNavigate(item.route) }
                        .padding(vertical = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (selected) UpnYellow else UpnMuted,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.height(1.dp))

                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        maxLines = 1,
                        softWrap = false,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) UpnYellow else UpnMuted
                    )
                }
            }
        }
    }
}

@Composable
fun OfflineBanner(
    isOnline: Boolean
) {
    if (!isOnline) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFE53935))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "⚠",
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Sin conexión a internet. Algunas funciones no estarán disponibles.",
                fontSize = 13.sp,
                color = Color.White,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
fun ProgressRing(
    percent: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(150.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = UpnLine,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
            )

            drawArc(
                color = UpnYellow,
                startAngle = -90f,
                sweepAngle = 360f * (percent / 100f),
                useCenter = false,
                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Text(
            text = "$percent%",
            fontSize = 34.sp,
            fontWeight = FontWeight.Black,
            color = UpnBlack
        )
    }
}
