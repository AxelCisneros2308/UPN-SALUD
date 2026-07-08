package com.example.upnsalud.presentation.ui.screens.tracking

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.upnsalud.ui.theme.*
import com.example.upnsalud.domain.model.HabitType
import com.example.upnsalud.presentation.navigation.Routes
import com.example.upnsalud.presentation.ui.components.*
import com.example.upnsalud.presentation.viewmodel.UpnViewModel
import com.example.upnsalud.ui.theme.UpnBlack
import com.example.upnsalud.ui.theme.UpnBlue
import com.example.upnsalud.ui.theme.UpnCard
import com.example.upnsalud.ui.theme.UpnGreen
import com.example.upnsalud.ui.theme.UpnLine
import com.example.upnsalud.ui.theme.UpnMuted
import com.example.upnsalud.ui.theme.UpnPurple
import com.example.upnsalud.ui.theme.UpnSoft
import com.example.upnsalud.ui.theme.UpnText
import com.example.upnsalud.ui.theme.UpnYellow
import android.app.TimePickerDialog
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.*
import com.example.upnsalud.data.util.ConnectivityObserver
import com.example.upnsalud.presentation.ui.components.OfflineBanner
import androidx.compose.ui.zIndex
import kotlin.math.roundToInt
import com.example.upnsalud.data.local.preferences.UserHabitGoals

@Composable
fun DashboardScreen(
    viewModel: UpnViewModel,
    onDailyRegister: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val habitGoals by viewModel.habitGoals.collectAsState()

    val context = LocalContext.current
    val userName = state.user.name.ifBlank { "Usuario" }

    val progress = calculateOverallProgress(
        state = state,
        goals = habitGoals
    )

    var isOnline by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        ConnectivityObserver.observe(context).collect { isOnline = it }
    }

    UpnTabScreen(
        selectedRoute = Routes.DASHBOARD,
        onNavigate = onNavigate
    ) {
                OfflineBanner(isOnline = isOnline)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "¡Hola, $userName!",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            "Feliz de verte hoy. ¡Sigue cuidándote!",
                            fontSize = 13.sp,
                            color = UpnMuted
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(UpnCard)
                            .clickable(interactionSource = null, indication = null) { onNavigate(Routes.REMINDERS) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🔔", fontSize = 23.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                UpnCardBox(modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Tu progreso general",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        ProgressRing(percent = progress, modifier = Modifier.size(120.dp))

                        Text(
                            "Meta semanal: 85%",
                            fontSize = 14.sp,
                            color = UpnMuted,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DashboardMetric(
                        emoji = "💧",
                        title = "Agua",
                        value = "${state.waterGlasses} / ${habitGoals.waterGoal} vasos",
                        color = UpnBlue,
                        progress = (
                                state.waterGlasses / habitGoals.waterGoal.toFloat()
                                ).coerceIn(0f, 1f),
                        modifier = Modifier.weight(1f)
                    )

                    DashboardMetric(
                        emoji = "🌙",
                        title = "Sueño",
                        value = "${state.sleepHours} / ${habitGoals.sleepGoal} h",
                        color = UpnPurple,
                        progress = (
                                state.sleepHours / habitGoals.sleepGoal
                                ).coerceIn(0f, 1f),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DashboardMetric(
                        emoji = "👟",
                        title = "Ejercicio",
                        value = "${state.exerciseMinutes} / ${habitGoals.exerciseGoal} min",
                        color = UpnYellow,
                        progress = (
                                state.exerciseMinutes / habitGoals.exerciseGoal.toFloat()
                                ).coerceIn(0f, 1f),
                        modifier = Modifier.weight(1f)
                    )

                    DashboardMetric(
                        emoji = "🙂",
                        title = "Ánimo",
                        value = "${state.moodLevel} / ${habitGoals.moodGoal}",
                        color = UpnGreen,
                        progress = (
                                state.moodLevel / habitGoals.moodGoal.toFloat()
                                ).coerceIn(0f, 1f),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DashboardMetric(
                        emoji = "🥗",
                        title = "Alimentación",
                        value = "${state.meals} / ${habitGoals.mealsGoal} comidas",
                        color = UpnGreen,
                        progress = (
                                state.meals / habitGoals.mealsGoal.toFloat()
                                ).coerceIn(0f, 1f),
                        modifier = Modifier.weight(1f)
                    )

                    DashboardMetric(
                        emoji = "📖",
                        title = "Estudio",
                        value = "${state.studyMinutes} / ${habitGoals.studyGoal} min",
                        color = UpnPurple,
                        progress = (
                                state.studyMinutes / habitGoals.studyGoal.toFloat()
                                ).coerceIn(0f, 1f),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                UpnPrimaryButton(
                    text = "Registrar hábito de hoy",
                    onClick = onDailyRegister
                )
    }
}

@Composable
fun DailyRegisterScreen(
    onBack: () -> Unit,
    onWater: () -> Unit,
    onSleep: () -> Unit,
    onExercise: () -> Unit,
    onFood: () -> Unit,
    onMood: () -> Unit,
    onStudy: () -> Unit,
    onNavigate: (String) -> Unit
) {
    UpnTabDetailScreen(
        selectedRoute = Routes.DASHBOARD,
        onNavigate = onNavigate,
        onBack = onBack
    ) {
                UpnTitle(
                    title = "Registro diario",
                    subtitle = "¿Qué hábito quieres\nregistrar hoy?"
                )

                Spacer(modifier = Modifier.height(14.dp))

                val habits = HabitType.entries.toList()

                habits.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        row.forEach { habit ->
                            HabitOptionCard(
                                emoji = habit.emoji,
                                title = habit.title,
                                modifier = Modifier.weight(1f),
                                selected = false,
                                onClick = {
                                    when (habit) {
                                        HabitType.WATER -> onWater()
                                        HabitType.SLEEP -> onSleep()
                                        HabitType.EXERCISE -> onExercise()
                                        HabitType.FOOD -> onFood()
                                        HabitType.MOOD -> onMood()
                                        HabitType.STUDY -> onStudy()
                                    }
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
    }
}

@Composable
fun WaterScreen(
    viewModel: UpnViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val habitGoals by viewModel.habitGoals.collectAsState()
    val levelUpMessage by viewModel.levelUpMessage.collectAsState()
    var notes by remember { mutableStateOf("") }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    UpnDetailScreen(onBack = onBack) {
            UpnTitle(
                title = "Registrar agua",
                subtitle = "¡Hidratarte es cuidar tu cuerpo\ny tu mente!"
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Hoy",
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            UpnCardBox(modifier = Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    repeat(2) { row ->
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            repeat(5) { col ->
                                val index = row * 5 + col + 1
                                Text(
                                    text = if (index <= state.waterGlasses) "🥤" else "▱",
                                    fontSize = 34.sp,
                                    modifier = Modifier.padding(7.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            "${state.waterGlasses}",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            " / ${habitGoals.waterGoal} vasos",
                            fontSize = 16.sp,
                            color = UpnMuted,
                            modifier = Modifier.padding(bottom = 7.dp)
                        )
                    }

                    Text(
                        "¡Vas por buen camino!",
                        fontSize = 14.sp,
                        color = UpnMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                "Actualizar",
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundAction("−") { viewModel.decreaseWater() }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "${state.waterGlasses}",
                        fontSize = 35.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        if (state.waterGlasses == 1) "vaso" else "vasos",
                        fontSize = 13.sp,
                        color = UpnMuted
                    )
                }

                RoundAction("+") { viewModel.increaseWater() }
            }

            Spacer(modifier = Modifier.height(24.dp))

            UpnTextArea(
                label = "Notas (opcional)",
                placeholder = "¿Cómo te sentiste hoy?",
                value = notes,
                onValueChange = { notes = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            UpnPrimaryButton(
                text = if (isSaving) "Guardando..." else "Guardar",
                onClick = {
                    if (!isSaving) {
                        isSaving = true

                        viewModel.syncHabitToAws(
                            type = HabitType.WATER,
                            notes = notes,
                            onSuccess = {
                                isSaving = false
                                showSuccessDialog = true
                            },
                            onError = { message ->
                                isSaving = false
                                errorMessage = message
                            }
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(20.dp))
    }

    if (showSuccessDialog) {
        HabitSavedDialog(
            habitName = "agua",
            levelUpMessage = levelUpMessage,
            onAccept = {
                viewModel.clearLevelUpMessage()
                showSuccessDialog = false
                onBack()
            }
        )
    }

    if (errorMessage.isNotBlank()) {
        HabitErrorDialog(
            message = errorMessage,
            onDismiss = {
                errorMessage = ""
            }
        )
    }
}

@Composable
fun SleepScreen(
    viewModel: UpnViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var sleepHour by remember { mutableStateOf(23) }
    var sleepMinute by remember { mutableStateOf(0) }

    var wakeHour by remember { mutableStateOf(7) }
    var wakeMinute by remember { mutableStateOf(30) }

    var selectedQuality by remember { mutableStateOf("Buena") }
    var notes by remember { mutableStateOf("") }

    var showSuccessDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    val levelUpMessage by viewModel.levelUpMessage.collectAsState()

    val totalHours = calculateSleepHours(
        sleepHour = sleepHour,
        sleepMinute = sleepMinute,
        wakeHour = wakeHour,
        wakeMinute = wakeMinute
    )

    val qualityMessage = when (selectedQuality) {
        "Muy mala" -> "Necesitas descansar mejor"
        "Mala" -> "Puede mejorar"
        "Regular" -> "Vas a medias"
        "Buena" -> "¡Excelente!"
        else -> "¡Descanso top!"
    }

    UpnDetailScreen(onBack = onBack) {
            UpnTitle(
                title = "Registrar sueño",
                subtitle = "Dormir bien te ayuda a rendir\nmejor cada día."
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text("Horario", fontSize = 15.sp, fontWeight = FontWeight.Black)

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TimeCard(
                    emoji = "🌙",
                    title = "Hora de dormir",
                    time = formatTime(sleepHour, sleepMinute),
                    modifier = Modifier.weight(1f),
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                sleepHour = hour
                                sleepMinute = minute
                            },
                            sleepHour,
                            sleepMinute,
                            false
                        ).show()
                    }
                )

                TimeCard(
                    emoji = "☀",
                    title = "Hora de despertar",
                    time = formatTime(wakeHour, wakeMinute),
                    modifier = Modifier.weight(1f),
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                wakeHour = hour
                                wakeMinute = minute
                            },
                            wakeHour,
                            wakeMinute,
                            false
                        ).show()
                    }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                "Horas totales de sueño",
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(10.dp))

            UpnCardBox(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🛏", fontSize = 50.sp)

                    Spacer(modifier = Modifier.width(24.dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "$totalHours h",
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Black
                        )

                        Text(
                            qualityMessage,
                            fontSize = 17.sp,
                            color = UpnPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                "Calidad del sueño",
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(10.dp))

            UpnCardBox(modifier = Modifier.fillMaxWidth()) {
                val qualities = listOf(
                    "☹" to "Muy mala",
                    "🙁" to "Mala",
                    "😐" to "Regular",
                    "🙂" to "Buena",
                    "🤩" to "Excelente"
                )

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    qualities.forEach { item ->
                        SleepQuality(
                            emoji = item.first,
                            label = item.second,
                            selected = selectedQuality == item.second,
                            onClick = {
                                selectedQuality = item.second
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            UpnTextArea(
                label = "Notas (opcional)",
                placeholder = "¿Cómo fue tu descanso?",
                value = notes,
                onValueChange = { notes = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            UpnPrimaryButton(
                text = if (isSaving) "Guardando..." else "Guardar",
                onClick = {
                    if (!isSaving) {
                        isSaving = true

                        viewModel.saveSleep(totalHours)

                        viewModel.syncHabitToAws(
                            type = HabitType.SLEEP,
                            notes = notes,
                            onSuccess = {
                                isSaving = false
                                showSuccessDialog = true
                            },
                            onError = { message ->
                                isSaving = false
                                errorMessage = message
                            }
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(20.dp))
    }

    if (showSuccessDialog) {
        HabitSavedDialog(
            habitName = "sueño",
            levelUpMessage = levelUpMessage,
            onAccept = {
                viewModel.clearLevelUpMessage()
                showSuccessDialog = false
                onBack()
            }
        )
    }

    if (errorMessage.isNotBlank()) {
        HabitErrorDialog(
            message = errorMessage,
            onDismiss = {
                errorMessage = ""
            }
        )
    }
}

@Composable
fun GenericHabitScreen(
    viewModel: UpnViewModel,
    habitType: HabitType,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val levelUpMessage by viewModel.levelUpMessage.collectAsState()
    var notes by remember { mutableStateOf("") }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    val currentValue = when (habitType) {
        HabitType.EXERCISE -> state.exerciseMinutes
        HabitType.FOOD -> state.meals
        HabitType.MOOD -> state.moodLevel
        HabitType.STUDY -> state.studyMinutes
        HabitType.WATER -> state.waterGlasses
        HabitType.SLEEP -> state.sleepHours.toInt()
    }

    val unit = when (habitType) {
        HabitType.EXERCISE -> "min"
        HabitType.FOOD -> "comidas"
        HabitType.MOOD -> "/ 5"
        HabitType.STUDY -> "min"
        HabitType.WATER -> "vasos"
        HabitType.SLEEP -> "h"
    }

    val subtitle = when (habitType) {
        HabitType.EXERCISE -> "Moverte también es cuidar tu salud."
        HabitType.FOOD -> "Registra tus comidas saludables del día."
        HabitType.MOOD -> "Cuéntanos cómo te sentiste hoy."
        HabitType.STUDY -> "Organiza tu tiempo de estudio diario."
        HabitType.WATER -> "¡Hidratarte es cuidar tu cuerpo!"
        HabitType.SLEEP -> "Dormir bien te ayuda a rendir mejor."
    }

    UpnDetailScreen(onBack = onBack) {
            UpnTitle(
                title = "Registrar ${habitType.title.lowercase()}",
                subtitle = subtitle
            )

            Spacer(modifier = Modifier.height(14.dp))

            UpnCardBox(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = habitType.emoji,
                        fontSize = 56.sp,
                        lineHeight = 60.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = habitType.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "$currentValue $unit",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Black,
                        color = UpnBlack
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Actualiza tu registro de hoy",
                        fontSize = 13.sp,
                        color = UpnMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Actualizar",
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundAction("−") {
                    viewModel.decreaseHabit(habitType)
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = currentValue.toString(),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = unit,
                        fontSize = 13.sp,
                        color = UpnMuted
                    )
                }

                RoundAction("+") {
                    viewModel.increaseHabit(habitType)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            UpnTextArea(
                label = "Notas (opcional)",
                placeholder = when (habitType) {
                    HabitType.EXERCISE -> "¿Qué actividad realizaste?"
                    HabitType.FOOD -> "¿Qué comiste hoy?"
                    HabitType.MOOD -> "¿Cómo estuvo tu ánimo?"
                    HabitType.STUDY -> "¿Qué estudiaste hoy?"
                    else -> "Escribe una nota"
                },
                value = notes,
                onValueChange = { notes = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            UpnPrimaryButton(
                text = if (isSaving) "Guardando..." else "Guardar",
                onClick = {
                    if (!isSaving) {
                        isSaving = true

                        viewModel.syncHabitToAws(
                            type = habitType,
                            notes = notes,
                            onSuccess = {
                                isSaving = false
                                showSuccessDialog = true
                            },
                            onError = { message ->
                                isSaving = false
                                errorMessage = message
                            }
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(20.dp))
    }

    if (showSuccessDialog) {
        HabitSavedDialog(
            habitName = habitType.title.lowercase(),
            levelUpMessage = levelUpMessage,
            onAccept = {
                viewModel.clearLevelUpMessage()
                showSuccessDialog = false
                onBack()
            }
        )
    }

    if (errorMessage.isNotBlank()) {
        HabitErrorDialog(
            message = errorMessage,
            onDismiss = {
                errorMessage = ""
            }
        )
    }
}

@Composable
private fun DashboardMetric(
    emoji: String,
    title: String,
    value: String,
    color: Color,
    progress: Float,
    modifier: Modifier = Modifier
) {
    UpnCardBox(modifier = modifier.heightIn(min = 66.dp)) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 34.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(title, fontSize = 14.sp, fontWeight = FontWeight.Black)
                    Text(value, fontSize = 13.sp, color = UpnMuted)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(UpnLine)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(color)
                )
            }
        }
    }
}

@Composable
private fun RoundAction(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(if (text == "+") UpnYellow else UpnCard)
            .clickable(interactionSource = null, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 28.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun UpnTextArea(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Column {
        Text(
            label,
            fontSize = 15.sp,
            color = UpnText,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    placeholder,
                    color = UpnMuted.copy(alpha = 0.7f)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 78.dp),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = UpnYellow,
                unfocusedBorderColor = UpnLine,
                focusedContainerColor = UpnCard,
                unfocusedContainerColor = UpnCard
            )
        )
    }
}

@Composable
private fun TimeCard(
    emoji: String,
    title: String,
    time: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    UpnCardBox(
        modifier = modifier
            .height(96.dp)
            .clickable(interactionSource = null, indication = null) { onClick() },
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            "$emoji  $title",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        Text(
            time,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun SleepQuality(
    emoji: String,
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(interactionSource = null, indication = null) { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(if (selected) UpnYellow.copy(alpha = 0.25f) else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 24.sp)
        }

        Text(
            label,
            fontSize = 10.sp,
            color = UpnBlack,
            maxLines = 1
        )
    }
}

private fun calculateSleepHours(
    sleepHour: Int,
    sleepMinute: Int,
    wakeHour: Int,
    wakeMinute: Int
): Float {
    val startMinutes = sleepHour * 60 + sleepMinute
    var endMinutes = wakeHour * 60 + wakeMinute

    if (endMinutes <= startMinutes) {
        endMinutes += 24 * 60
    }

    val totalMinutes = endMinutes - startMinutes
    return ((totalMinutes / 60f) * 10).roundToInt() / 10f
}

private fun formatTime(hour: Int, minute: Int): String {
    val isPm = hour >= 12
    val displayHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }

    val formattedMinute = minute.toString().padStart(2, '0')
    val suffix = if (isPm) "p. m." else "a. m."

    return "$displayHour:$formattedMinute $suffix"
}

private fun calculateOverallProgress(
    state: com.example.upnsalud.domain.model.HealthState,
    goals: UserHabitGoals
): Int {
    val water = (
            state.waterGlasses / goals.waterGoal.toFloat()
            ).coerceIn(0f, 1f)

    val sleep = (
            state.sleepHours / goals.sleepGoal
            ).coerceIn(0f, 1f)

    val exercise = (
            state.exerciseMinutes / goals.exerciseGoal.toFloat()
            ).coerceIn(0f, 1f)

    val food = (
            state.meals / goals.mealsGoal.toFloat()
            ).coerceIn(0f, 1f)

    val mood = (
            state.moodLevel / goals.moodGoal.toFloat()
            ).coerceIn(0f, 1f)

    val study = (
            state.studyMinutes / goals.studyGoal.toFloat()
            ).coerceIn(0f, 1f)

    return (
            ((water + sleep + exercise + food + mood + study) / 6f) * 100
            ).toInt()
}
@Composable
private fun HabitSavedDialog(
    habitName: String,
    levelUpMessage: String? = null,
    onAccept: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {},
        title = {
            Text(
                text = if (levelUpMessage != null) {
                    "¡Subiste de nivel!"
                } else {
                    "Registro exitoso"
                },
                fontWeight = FontWeight.Black
            )
        },
        text = {
            Text(
                text = if (levelUpMessage != null) {
                    "$levelUpMessage\n\nTu registro de $habitName se guardó correctamente."
                } else {
                    "Tu registro de $habitName se guardó correctamente."
                }
            )
        },
        confirmButton = {
            TextButton(
                onClick = onAccept
            ) {
                Text(
                    text = "Aceptar",
                    color = UpnYellow,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@Composable
private fun HabitErrorDialog(
    message: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "No se pudo guardar",
                fontWeight = FontWeight.Black
            )
        },
        text = {
            Text(text = message)
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    text = "Aceptar",
                    color = UpnYellow,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}