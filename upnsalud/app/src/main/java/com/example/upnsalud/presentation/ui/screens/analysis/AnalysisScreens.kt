package com.example.upnsalud.presentation.ui.screens.analysis

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.upnsalud.ui.theme.*
import com.example.upnsalud.presentation.navigation.Routes
import com.example.upnsalud.presentation.ui.components.*
import com.example.upnsalud.presentation.viewmodel.UpnViewModel
import com.example.upnsalud.ui.theme.UpnBlack
import com.example.upnsalud.ui.theme.UpnBlue
import com.example.upnsalud.ui.theme.UpnCard
import com.example.upnsalud.ui.theme.UpnGreen
import com.example.upnsalud.ui.theme.UpnLine
import com.example.upnsalud.ui.theme.UpnMuted
import com.example.upnsalud.ui.theme.UpnSoft
import com.example.upnsalud.ui.theme.UpnYellow
import androidx.compose.foundation.clickable
import android.app.DatePickerDialog
import androidx.compose.ui.platform.LocalContext
import com.example.upnsalud.domain.model.Gender
import com.example.upnsalud.domain.model.HealthState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import androidx.compose.ui.zIndex
import com.example.upnsalud.data.local.preferences.UserHabitGoals
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete

@Composable
fun HistoryScreen(
    viewModel: UpnViewModel,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    val selectedDate = remember {
        mutableStateOf(Calendar.getInstance())
    }

    val weekDays = remember(selectedDate.value.timeInMillis) {
        buildWeekDays(selectedDate.value)
    }

    val currentEntries = remember(selectedDate.value.timeInMillis, state) {
        buildHistoryEntriesForDate(selectedDate.value, state)
    }

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, day ->
            selectedDate.value = Calendar.getInstance().apply {
                set(year, month, day)
            }
        },
        selectedDate.value.get(Calendar.YEAR),
        selectedDate.value.get(Calendar.MONTH),
        selectedDate.value.get(Calendar.DAY_OF_MONTH)
    )

    UpnTabScreen(
        selectedRoute = Routes.HISTORY,
        onNavigate = onNavigate
    ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "←",
                        fontSize = 30.sp,
                        color = UpnBlack,
                        modifier = Modifier
                            .clickable(interactionSource = null, indication = null) { onBack() }
                            .padding(end = 12.dp)
                    )

                    Text(
                        text = "Historial",
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(UpnYellow)
                            .clickable(interactionSource = null, indication = null) { datePickerDialog.show() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📅", fontSize = 22.sp)
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    weekDays.forEach { day ->
                        DayChip(
                            day = day.first,
                            number = day.second,
                            selected = day.third,
                            onClick = {
                                selectedDate.value = day.fourth
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = formatSectionTitle(selectedDate.value),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (currentEntries.isEmpty()) {
                    EmptyHistoryCard()
                } else {
                    currentEntries.forEach {
                        HistoryItem(
                            emoji = it.emoji,
                            title = it.title,
                            subtitle = it.subtitle,
                            completed = it.completed
                        )
                    }
                }
    }
}

@Composable
fun StatisticsScreen(
    viewModel: UpnViewModel,
    onNavigate: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val habitGoals by viewModel.habitGoals.collectAsState()
    var selectedTab by remember { mutableStateOf("Semana") }

    val currentProgress = calculateOverallProgressForStats(
        state = state,
        goals = habitGoals
    )

    val labels = if (selectedTab == "Semana") {
        listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
    } else {
        listOf("Sem 1", "Sem 2", "Sem 3", "Sem 4")
    }

    val values = if (selectedTab == "Semana") {
        buildWeeklyStatsValues(currentProgress)
    } else {
        buildMonthlyStatsValues(currentProgress)
    }

    val periodTitle = if (selectedTab == "Semana") {
        getCurrentWeekRange()
    } else {
        getCurrentMonthLabel()
    }

    val waterPercent = (
            state.waterGlasses / habitGoals.waterGoal.toFloat() * 100
            ).toInt().coerceIn(0, 100)

    val sleepPercent = (
            state.sleepHours / habitGoals.sleepGoal * 100
            ).toInt().coerceIn(0, 100)

    val exercisePercent = (
            state.exerciseMinutes / habitGoals.exerciseGoal.toFloat() * 100
            ).toInt().coerceIn(0, 100)

    val moodPercent = (
            state.moodLevel / habitGoals.moodGoal.toFloat() * 100
            ).toInt().coerceIn(0, 100)

    val foodPercent = (
            state.meals / habitGoals.mealsGoal.toFloat() * 100
            ).toInt().coerceIn(0, 100)

    val studyPercent = (
            state.studyMinutes / habitGoals.studyGoal.toFloat() * 100
            ).toInt().coerceIn(0, 100)

    val waterText = "${state.waterGlasses} vasos\n$waterPercent%"
    val sleepText = "${formatSleepForStats(state.sleepHours)}\n$sleepPercent%"
    val exerciseText = "${state.exerciseMinutes} min\n$exercisePercent%"
    val moodText = "${moodLabelForStats(state.moodLevel)}\n$moodPercent%"

    UpnTabScreen(
        selectedRoute = Routes.STATS,
        onNavigate = onNavigate
    ) {
                Text(
                    "Estadísticas",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(UpnCard)
                ) {
                    StatsTab(
                        text = "Semana",
                        selected = selectedTab == "Semana",
                        modifier = Modifier.weight(1f)
                    ) {
                        selectedTab = "Semana"
                    }

                    StatsTab(
                        text = "Mes",
                        selected = selectedTab == "Mes",
                        modifier = Modifier.weight(1f)
                    ) {
                        selectedTab = "Mes"
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Progreso ${selectedTab.lowercase()}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = periodTitle,
                    fontSize = 12.sp,
                    color = UpnMuted
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlexibleBarChart(
                    labels = labels,
                    values = values
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    "Resumen de hábitos",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SummaryCard(
                        emoji = "💧",
                        title = "Agua",
                        value = waterText,
                        modifier = Modifier.weight(1f)
                    )

                    SummaryCard(
                        emoji = "🌙",
                        title = "Sueño",
                        value = sleepText,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SummaryCard(
                        emoji = "👟",
                        title = "Ejercicio",
                        value = exerciseText,
                        modifier = Modifier.weight(1f)
                    )

                    SummaryCard(
                        emoji = "🙂",
                        title = "Ánimo",
                        value = moodText,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SummaryCard(
                        emoji = "🥗",
                        title = "Alimentación",
                        value = "${state.meals} comidas",
                        modifier = Modifier.weight(1f)
                    )

                    SummaryCard(
                        emoji = "📖",
                        title = "Estudio",
                        value = "${state.studyMinutes} min",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 80.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(UpnSoft),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🏆", fontSize = 28.sp)

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = if (currentProgress == 0) {
                                    "¡Empieza tu progreso!"
                                } else {
                                    "¡Vas por buen camino!"
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )

                            Text(
                                text = if (currentProgress == 0) {
                                    "Registra hábitos para ver tus estadísticas."
                                } else {
                                    "Tu progreso actual es de $currentProgress%."
                                },
                                fontSize = 12.sp,
                                color = UpnMuted
                            )
                        }
                    }
                }
    }
}

@Composable
fun ProfileScreen(
    viewModel: UpnViewModel,
    onNavigate: (String) -> Unit,
    onGoals: () -> Unit,
    onEditProfile: () -> Unit,
    onAccountSettings: () -> Unit,
    onReminders: () -> Unit,
    onCloudSync: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val user = state.user

    UpnTabScreen(
        selectedRoute = Routes.PROFILE,
        onNavigate = onNavigate
    ) {
                Text(
                    "Perfil",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(16.dp))

                UpnCardBox(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(86.dp)
                                .clip(CircleShape)
                                .background(UpnSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = avatarEmojiForGender(user.gender),
                                fontSize = 55.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(18.dp))

                        Column {
                            Text(
                                user.name.ifBlank { "Usuario UPN" },
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                user.email.ifBlank { "correo@upn.edu.pe" },
                                fontSize = 13.sp,
                                color = UpnMuted
                            )
                            Text(
                                "Estudiante UPN",
                                fontSize = 13.sp,
                                color = UpnMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row {
                        Text(
                            "Nivel ${user.level}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "${user.currentXp} / ${user.maxXp} XP",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(UpnLine)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(
                                    (user.currentXp / user.maxXp.toFloat()).coerceIn(0f, 1f)
                                )
                                .fillMaxHeight()
                                .background(UpnYellow)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                ProfileMenuItem(
                    emoji = "🎯",
                    title = "Mis metas",
                    subtitle = "Seguir construyendo hábitos\nsaludables cada día.",
                    onClick = onGoals
                )

                ProfileMenuItem(
                    emoji = "♙",
                    title = "Editar perfil",
                    subtitle = "",
                    onClick = onEditProfile
                )

                ProfileMenuItem(
                    emoji = "⚙",
                    title = "Ajustes de cuenta",
                    subtitle = "",
                    onClick = onAccountSettings
                )

                ProfileMenuItem(
                    emoji = "🔔",
                    title = "Recordatorios",
                    subtitle = "",
                    onClick = onReminders
                )

                ProfileMenuItem(
                    emoji = "☁",
                    title = "Sincronización en la nube",
                    subtitle = "",
                    onClick = onCloudSync
                )

                Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun RemindersScreen(
    viewModel: UpnViewModel,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    onAddReminder: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var reminderToDelete by remember { mutableStateOf<Int?>(null) }

    UpnTabDetailScreen(
        selectedRoute = Routes.PROFILE,
        onNavigate = onNavigate,
        onBack = onBack,
        trailing = {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(UpnYellow)
                    .clickable(interactionSource = null, indication = null) { onAddReminder() },
                contentAlignment = Alignment.Center
            ) {
                Text("+", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) {
                Text(
                    "Recordatorios",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    "Tus recordatorios",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (state.reminders.isEmpty()) {
                    UpnCardBox(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🔔",
                                fontSize = 48.sp,
                                lineHeight = 52.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Sin recordatorios",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                color = UpnBlack
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Aún no has creado ningún recordatorio.\nToca + para agregar uno nuevo.",
                                fontSize = 13.sp,
                                color = UpnMuted,
                                lineHeight = 18.sp
                            )
                        }
                    }
                } else {
                    state.reminders.forEachIndexed { index, reminder ->
                        ReminderRow(
                            emoji = reminder.emoji,
                            title = reminder.title,
                            time = reminder.time,
                            checked = reminder.enabled,
                            onChecked = { viewModel.toggleReminder(index) },
                            onDelete = { reminderToDelete = index }
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                UpnCardBox(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("☁", fontSize = 50.sp, color = UpnBlue)
                        Spacer(modifier = Modifier.width(18.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Sincronización en la nube",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("●", color = UpnGreen, fontSize = 12.sp)
                            }
                            Text(
                                "Conectado a AWS\n\nTus datos están respaldados\ny sincronizados de forma segura.",
                                fontSize = 13.sp,
                                color = UpnMuted,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🛡", fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "Tus recordatorios se mantendrán\nactivos en todos tus dispositivos.",
                        fontSize = 12.sp,
                        color = UpnMuted
                    )
                }
        reminderToDelete?.let { index ->

            val reminder = state.reminders.getOrNull(index)

            AlertDialog(
                onDismissRequest = {
                    reminderToDelete = null
                },
                title = {
                    Text(
                        text = "Eliminar recordatorio",
                        fontWeight = FontWeight.Black
                    )
                },
                text = {
                    Text(
                        text = if (reminder != null) {
                            "¿Deseas eliminar \"${reminder.title}\"?"
                        } else {
                            "¿Deseas eliminar este recordatorio?"
                        }
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteReminder(index)
                            reminderToDelete = null
                        }
                    ) {
                        Text(
                            text = "Eliminar",
                            color = Color(0xFFD64545),
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            reminderToDelete = null
                        }
                    ) {
                        Text(
                            text = "Cancelar",
                            color = UpnBlack
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun DayChip(
    day: String,
    number: String,
    selected: Boolean = false,
    onClick: () -> Unit = {}
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(interactionSource = null, indication = null) { onClick() }
    ) {
        Text(
            day,
            fontSize = 11.sp,
            color = UpnMuted
        )

        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) UpnYellow else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Text(
                number,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = UpnBlack
            )
        }
    }
}

@Composable
private fun HistoryItem(
    emoji: String,
    title: String,
    subtitle: String,
    completed: Boolean
) {
    UpnCardBox(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 82.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                emoji,
                fontSize = 30.sp,
                lineHeight = 32.sp
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    subtitle,
                    fontSize = 13.sp,
                    color = UpnMuted,
                    maxLines = 1
                )
            }

            Text(
                if (completed) "✓" else "○",
                fontSize = 28.sp,
                color = if (completed) UpnGreen else UpnYellow
            )
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun WeeklyChart() {
    val values = listOf(60, 80, 90, 70, 85, 65, 50)
    val labels = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.Bottom
    ) {
        values.forEachIndexed { index, value ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text("$value%", fontSize = 11.sp, fontWeight = FontWeight.Bold)

                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height((value * 1.05).dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(UpnYellow)
                )

                Text(labels[index], fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun SummaryCard(
    emoji: String,
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    UpnCardBox(modifier = modifier.heightIn(min = 74.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 28.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Black)
                Text(value, fontSize = 12.sp, color = UpnGreen)
            }
        }
    }
}

@Composable
private fun ProfileMenuItem(
    emoji: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit = {}
) {
    UpnCardBox(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (subtitle.isBlank()) 64.dp else 78.dp)
            .clickable(interactionSource = null, indication = null) { onClick() }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 27.sp)

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )

                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = UpnMuted
                    )
                }
            }

            Text(
                text = "›",
                fontSize = 25.sp,
                color = UpnMuted
            )
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun ReminderRow(
    emoji: String,
    title: String,
    time: String,
    checked: Boolean,
    onChecked: () -> Unit,
    onDelete: () -> Unit
) {
    UpnCardBox(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 78.dp),
        contentPadding = PaddingValues(
            horizontal = 14.dp,
            vertical = 10.dp
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = emoji,
                fontSize = 31.sp
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )

                Text(
                    text = time,
                    fontSize = 13.sp,
                    color = UpnMuted,
                    maxLines = 1
                )
            }

            IconButton(
                onClick = onDelete
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Eliminar recordatorio",
                    tint = Color(0xFFD64545)
                )
            }

            Switch(
                checked = checked,
                onCheckedChange = {
                    onChecked()
                },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = UpnYellow,
                    checkedThumbColor = Color.White
                )
            )
        }
    }
}

@Composable
private fun StatsTab(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(3.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) UpnYellow else UpnCard)
            .clickable(interactionSource = null, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun FlexibleBarChart(
    labels: List<String>,
    values: List<Int>
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.Bottom
    ) {
        values.forEachIndexed { index, value ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    "$value%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .width(if (labels.size <= 4) 24.dp else 18.dp)
                        .height((value.coerceAtLeast(1) * 1.05).dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(if (value == 0) UpnLine else UpnYellow)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    labels[index],
                    fontSize = 11.sp
                )
            }
        }
    }
}

private data class HistoryUiItem(
    val emoji: String,
    val title: String,
    val subtitle: String,
    val completed: Boolean
)

private fun buildWeekDays(selectedDate: Calendar): List<Quadruple<String, String, Boolean, Calendar>> {
    val start = (selectedDate.clone() as Calendar).apply {
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
    }

    val formatterDay = SimpleDateFormat("EEE", Locale.forLanguageTag("es-ES"))
    val result = mutableListOf<Quadruple<String, String, Boolean, Calendar>>()

    repeat(7) {
        val itemDate = start.clone() as Calendar
        val label = formatterDay.format(itemDate.time)
            .replaceFirstChar { c -> c.uppercase() }
            .take(3)

        result.add(
            Quadruple(
                label,
                itemDate.get(Calendar.DAY_OF_MONTH).toString(),
                isSameDay(itemDate, selectedDate),
                itemDate
            )
        )

        start.add(Calendar.DAY_OF_MONTH, 1)
    }

    return result
}

private fun formatSectionTitle(date: Calendar): String {
    val today = Calendar.getInstance()
    val format = SimpleDateFormat("d 'de' MMMM", Locale.forLanguageTag("es-ES"))
    return if (isSameDay(date, today)) {
        "Hoy, ${format.format(date.time)}"
    } else {
        format.format(date.time).replaceFirstChar { it.uppercase() }
    }
}

private fun formatPreviousSectionTitle(date: Calendar): String {
    val today = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -1) }
    val format = SimpleDateFormat("d 'de' MMMM", Locale.forLanguageTag("es-ES"))
    return if (isSameDay(date, today)) {
        "Ayer, ${format.format(date.time)}"
    } else {
        format.format(date.time).replaceFirstChar { it.uppercase() }
    }
}

private fun buildHistoryEntriesForDate(
    date: Calendar,
    state: HealthState
): List<HistoryUiItem> {
    val today = Calendar.getInstance()

    if (!isSameDay(date, today)) {
        return emptyList()
    }

    val entries = mutableListOf<HistoryUiItem>()

    if (state.waterGlasses > 0) {
        entries.add(
            HistoryUiItem(
                emoji = "💧",
                title = "Agua",
                subtitle = "${state.waterGlasses} vasos",
                completed = state.waterGlasses >= 8
            )
        )
    }

    if (state.sleepHours > 0f) {
        entries.add(
            HistoryUiItem(
                emoji = "🌙",
                title = "Sueño",
                subtitle = formatSleepSubtitle(state.sleepHours),
                completed = state.sleepHours >= 8f
            )
        )
    }

    if (state.exerciseMinutes > 0) {
        entries.add(
            HistoryUiItem(
                emoji = "👟",
                title = "Ejercicio",
                subtitle = "${state.exerciseMinutes} min",
                completed = state.exerciseMinutes >= 30
            )
        )
    }

    if (state.meals > 0) {
        entries.add(
            HistoryUiItem(
                emoji = "🥗",
                title = "Alimentación",
                subtitle = "${state.meals} comidas",
                completed = state.meals >= 3
            )
        )
    }

    if (state.moodLevel > 0) {
        entries.add(
            HistoryUiItem(
                emoji = "🙂",
                title = "Ánimo",
                subtitle = moodLabel(state.moodLevel),
                completed = state.moodLevel >= 4
            )
        )
    }

    return entries
}

private fun formatSleepSubtitle(hours: Float): String {
    val full = hours.toInt()
    val minutes = if ((hours - full) >= 0.5f) 30 else 0
    return if (minutes == 0) "$full h" else "$full h $minutes min"
}

private fun moodLabel(level: Int): String {
    return when (level) {
        1 -> "Muy mal"
        2 -> "Mal"
        3 -> "Regular"
        4 -> "Bien"
        else -> "Muy bien"
    }
}

private fun isSameDay(a: Calendar, b: Calendar): Boolean {
    return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
}

private fun daysBetween(a: Calendar, b: Calendar): Int {
    val millisPerDay = 24 * 60 * 60 * 1000L
    return ((a.timeInMillis - b.timeInMillis) / millisPerDay).toInt()
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

private fun calculateOverallProgressForStats(
    state: HealthState,
    goals: UserHabitGoals
): Int {
    val water =
        (state.waterGlasses / goals.waterGoal.toFloat()).coerceIn(0f, 1f)

    val sleep =
        (state.sleepHours / goals.sleepGoal).coerceIn(0f, 1f)

    val exercise =
        (state.exerciseMinutes / goals.exerciseGoal.toFloat()).coerceIn(0f, 1f)

    val food =
        (state.meals / goals.mealsGoal.toFloat()).coerceIn(0f, 1f)

    val mood =
        (state.moodLevel / goals.moodGoal.toFloat()).coerceIn(0f, 1f)

    val study =
        (state.studyMinutes / goals.studyGoal.toFloat()).coerceIn(0f, 1f)

    return (
            ((water + sleep + exercise + food + mood + study) / 6f) * 100
            ).toInt()
}

private fun buildWeeklyStatsValues(currentProgress: Int): List<Int> {
    val today = Calendar.getInstance()
    val todayIndex = when (today.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        Calendar.SUNDAY -> 6
        else -> 0
    }

    return List(7) { index ->
        if (index == todayIndex) {
            currentProgress
        } else {
            0
        }
    }
}

private fun buildMonthlyStatsValues(currentProgress: Int): List<Int> {
    val today = Calendar.getInstance()
    val day = today.get(Calendar.DAY_OF_MONTH)

    val currentWeekIndex = when {
        day <= 7 -> 0
        day <= 14 -> 1
        day <= 21 -> 2
        else -> 3
    }

    return List(4) { index ->
        if (index == currentWeekIndex) {
            currentProgress
        } else {
            0
        }
    }
}

private fun getCurrentWeekRange(): String {
    val calendar = Calendar.getInstance()
    calendar.firstDayOfWeek = Calendar.MONDAY

    val start = calendar.clone() as Calendar
    start.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)

    val end = calendar.clone() as Calendar
    end.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)

    val dayFormat = SimpleDateFormat("d", Locale.forLanguageTag("es-ES"))
    val monthFormat = SimpleDateFormat("MMMM", Locale.forLanguageTag("es-ES"))

    return "${dayFormat.format(start.time)} - ${dayFormat.format(end.time)} de ${monthFormat.format(end.time)}"
}

private fun getCurrentMonthLabel(): String {
    val calendar = Calendar.getInstance()
    val formatter = SimpleDateFormat("MMMM yyyy", Locale.forLanguageTag("es-ES"))
    return formatter.format(calendar.time).replaceFirstChar { it.uppercase() }
}

private fun formatSleepForStats(hours: Float): String {
    if (hours <= 0f) return "0 h"

    val fullHours = hours.toInt()
    val minutes = if ((hours - fullHours) >= 0.5f) 30 else 0

    return if (minutes == 0) {
        "$fullHours h"
    } else {
        "$fullHours h $minutes min"
    }
}

private fun moodLabelForStats(level: Int): String {
    return when (level) {
        0 -> "Sin registro"
        1 -> "Muy mal"
        2 -> "Mal"
        3 -> "Regular"
        4 -> "Bien"
        else -> "Muy bien"
    }
}

@Composable
private fun EmptyHistoryCard() {
    UpnCardBox(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 120.dp),
        contentPadding = PaddingValues(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "📭",
                fontSize = 42.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Sin registros",
                fontSize = 17.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "No hay hábitos guardados para esta fecha.",
                fontSize = 13.sp,
                color = UpnMuted
            )
        }
    }
}