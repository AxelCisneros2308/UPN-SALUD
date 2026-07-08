package com.example.upnsalud.presentation.ui.screens.analysis

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.upnsalud.data.local.preferences.UserHabitGoals
import com.example.upnsalud.presentation.ui.components.*
import com.example.upnsalud.presentation.viewmodel.UpnViewModel
import com.example.upnsalud.ui.theme.UpnBlack
import com.example.upnsalud.ui.theme.UpnMuted
import com.example.upnsalud.ui.theme.UpnSoft

@Composable
fun EditHabitGoalsScreen(
    viewModel: UpnViewModel,
    onBack: () -> Unit
) {
    val currentGoals by viewModel.habitGoals.collectAsState()

    var waterGoal by remember(currentGoals) {
        mutableStateOf(currentGoals.waterGoal.toString())
    }

    var sleepGoal by remember(currentGoals) {
        mutableStateOf(formatGoalFloat(currentGoals.sleepGoal))
    }

    var exerciseGoal by remember(currentGoals) {
        mutableStateOf(currentGoals.exerciseGoal.toString())
    }

    var mealsGoal by remember(currentGoals) {
        mutableStateOf(currentGoals.mealsGoal.toString())
    }

    var moodGoal by remember(currentGoals) {
        mutableStateOf(currentGoals.moodGoal.toString())
    }

    var studyGoal by remember(currentGoals) {
        mutableStateOf(currentGoals.studyGoal.toString())
    }

    var message by remember {
        mutableStateOf("")
    }

    UpnDetailScreen(onBack = onBack, horizontalPadding = UpnLayout.horizontalPadding) {
        Text(
            text = "Editar metas",
            fontSize = 27.sp,
            fontWeight = FontWeight.Black,
            color = UpnBlack
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Define tus objetivos diarios según tu rutina.",
            fontSize = 14.sp,
            color = UpnMuted
        )

        Spacer(modifier = Modifier.height(24.dp))

        UpnCardBox(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(18.dp)
        ) {
            GoalInputSection(
                emoji = "💧",
                title = "Agua",
                subtitle = "Cantidad de vasos al día",
                value = waterGoal,
                onValueChange = { waterGoal = it },
                placeholder = "Ejemplo: 5"
            )

            Spacer(modifier = Modifier.height(16.dp))

            GoalInputSection(
                emoji = "🌙",
                title = "Sueño",
                subtitle = "Horas de sueño al día",
                value = sleepGoal,
                onValueChange = { sleepGoal = it },
                placeholder = "Ejemplo: 7.5"
            )

            Spacer(modifier = Modifier.height(16.dp))

            GoalInputSection(
                emoji = "👟",
                title = "Ejercicio",
                subtitle = "Minutos de ejercicio al día",
                value = exerciseGoal,
                onValueChange = { exerciseGoal = it },
                placeholder = "Ejemplo: 30"
            )

            Spacer(modifier = Modifier.height(16.dp))

            GoalInputSection(
                emoji = "🥗",
                title = "Alimentación",
                subtitle = "Comidas principales al día",
                value = mealsGoal,
                onValueChange = { mealsGoal = it },
                placeholder = "Ejemplo: 3"
            )

            Spacer(modifier = Modifier.height(16.dp))

            GoalInputSection(
                emoji = "🙂",
                title = "Ánimo",
                subtitle = "Meta de ánimo del 1 al 5",
                value = moodGoal,
                onValueChange = { moodGoal = it },
                placeholder = "Ejemplo: 4"
            )

            Spacer(modifier = Modifier.height(16.dp))

            GoalInputSection(
                emoji = "📖",
                title = "Estudio",
                subtitle = "Minutos de estudio al día",
                value = studyGoal,
                onValueChange = { studyGoal = it },
                placeholder = "Ejemplo: 45"
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        UpnPrimaryButton(
            text = "Guardar metas",
            onClick = {
                val newGoals = UserHabitGoals(
                    waterGoal = waterGoal.toIntOrNull()?.coerceAtLeast(1) ?: 8,
                    sleepGoal = sleepGoal.replace(",", ".").toFloatOrNull()?.coerceAtLeast(1f) ?: 8f,
                    exerciseGoal = exerciseGoal.toIntOrNull()?.coerceAtLeast(1) ?: 60,
                    mealsGoal = mealsGoal.toIntOrNull()?.coerceIn(1, 6) ?: 3,
                    moodGoal = moodGoal.toIntOrNull()?.coerceIn(1, 5) ?: 5,
                    studyGoal = studyGoal.toIntOrNull()?.coerceAtLeast(1) ?: 60
                )

                viewModel.updateHabitGoals(newGoals)

                message = "Tus metas se guardaron correctamente."
            }
        )

        if (message.isNotBlank()) {
            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(UpnSoft)
                    .padding(16.dp)
            ) {
                Text(
                    text = message,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = UpnBlack
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun GoalInputSection(
    emoji: String,
    title: String,
    subtitle: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = emoji,
            fontSize = 30.sp
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = UpnBlack
            )

            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = UpnMuted
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    UpnTextField(
        value = value,
        onValueChange = { newValue ->
            onValueChange(
                newValue.filter { char ->
                    char.isDigit() || char == '.' || char == ','
                }
            )
        },
        label = null,
        placeholder = placeholder,
        keyboardType = KeyboardType.Number
    )
}

private fun formatGoalFloat(value: Float): String {
    return if (value % 1f == 0f) {
        value.toInt().toString()
    } else {
        value.toString()
    }
}
