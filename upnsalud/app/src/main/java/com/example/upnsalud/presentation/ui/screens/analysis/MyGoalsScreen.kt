package com.example.upnsalud.presentation.ui.screens.analysis

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.upnsalud.data.local.preferences.UserHabitGoals
import com.example.upnsalud.domain.model.HealthState
import com.example.upnsalud.presentation.navigation.Routes
import com.example.upnsalud.presentation.ui.components.UpnCardBox
import com.example.upnsalud.presentation.ui.components.UpnPrimaryButton
import com.example.upnsalud.presentation.ui.components.UpnTabDetailScreen
import com.example.upnsalud.presentation.viewmodel.UpnViewModel
import com.example.upnsalud.ui.theme.UpnBlack
import com.example.upnsalud.ui.theme.UpnGreen
import com.example.upnsalud.ui.theme.UpnLine
import com.example.upnsalud.ui.theme.UpnMuted
import com.example.upnsalud.ui.theme.UpnSoft
import com.example.upnsalud.ui.theme.UpnYellow
import kotlin.math.roundToInt

@Composable
fun MyGoalsScreen(
    viewModel: UpnViewModel,
    onBack: () -> Unit,
    onEditGoals: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val habitGoals by viewModel.habitGoals.collectAsState()

    val goals = buildGoalsProgress(
        state = state,
        goals = habitGoals
    )

    val completedGoals = goals.count { it.progress >= 1f }
    val totalGoals = goals.size

    val overallProgress = if (goals.isEmpty()) {
        0
    } else {
        (goals.map { it.progress }.average() * 100).roundToInt()
    }

    val mainAdvice = buildMainAdvice(goals)

    UpnTabDetailScreen(
        selectedRoute = Routes.PROFILE,
        onNavigate = onNavigate,
        onBack = onBack
    ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Mis metas",
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Black,
                        color = UpnBlack,
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(UpnYellow)
                            .clickable(interactionSource = null, indication = null) { onEditGoals() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✎",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = UpnBlack
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                UpnCardBox(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clip(CircleShape)
                                .background(UpnSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🎯", fontSize = 34.sp)
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Progreso de hoy",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                color = UpnBlack
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "$completedGoals de $totalGoals metas completadas",
                                fontSize = 13.sp,
                                color = UpnMuted
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            GoalProgressBar(
                                progress = overallProgress / 100f
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "$overallProgress% completado",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = UpnGreen
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                UpnCardBox(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "💡",
                            fontSize = 30.sp
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Consejo del día",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = UpnBlack
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = mainAdvice,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = UpnMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Objetivos activos",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = UpnBlack
                )

                Spacer(modifier = Modifier.height(12.dp))

                goals.forEach { goal ->
                    GoalProgressCard(goal = goal)

                    Spacer(modifier = Modifier.height(12.dp))
                }

                Spacer(modifier = Modifier.height(8.dp))

                UpnPrimaryButton(
                    text = "Editar mis metas",
                    onClick = onEditGoals
                )

                Spacer(modifier = Modifier.height(22.dp))
    }
}

@Composable
private fun GoalProgressCard(
    goal: GoalProgressUi
) {
    UpnCardBox(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(UpnSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = goal.emoji,
                    fontSize = 28.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = goal.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = UpnBlack,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "${(goal.progress * 100).roundToInt()}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (goal.progress >= 1f) UpnGreen else UpnYellow
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = goal.value,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = UpnGreen
                )

                Spacer(modifier = Modifier.height(8.dp))

                GoalProgressBar(progress = goal.progress)

                Spacer(modifier = Modifier.height(7.dp))

                Text(
                    text = goal.message,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = UpnMuted
                )
            }
        }
    }
}

@Composable
private fun GoalProgressBar(
    progress: Float
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(RoundedCornerShape(50))
            .background(UpnLine)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(
                    if (progress >= 1f) {
                        UpnGreen
                    } else {
                        UpnYellow
                    }
                )
        )
    }
}

private data class GoalProgressUi(
    val emoji: String,
    val title: String,
    val value: String,
    val progress: Float,
    val message: String
)

private fun buildGoalsProgress(
    state: HealthState,
    goals: UserHabitGoals
): List<GoalProgressUi> {
    return listOf(
        GoalProgressUi(
            emoji = "💧",
            title = "Hidratación",
            value = "${state.waterGlasses} / ${goals.waterGoal} vasos",
            progress = (state.waterGlasses / goals.waterGoal.toFloat()).coerceIn(0f, 1f),
            message = if (state.waterGlasses >= goals.waterGoal) {
                "Meta completada. Muy buen trabajo manteniéndote hidratado."
            } else {
                "Te faltan ${goals.waterGoal - state.waterGlasses} vasos para completar tu meta diaria."
            }
        ),

        GoalProgressUi(
            emoji = "🌙",
            title = "Sueño",
            value = "${formatSleepValue(state.sleepHours)} / ${formatSleepValue(goals.sleepGoal)}",
            progress = (state.sleepHours / goals.sleepGoal).coerceIn(0f, 1f),
            message = if (state.sleepHours >= goals.sleepGoal) {
                "Buen descanso registrado. Dormir bien ayuda a tu concentración."
            } else {
                "Intenta acercarte a tu meta de sueño para mejorar tu energía."
            }
        ),

        GoalProgressUi(
            emoji = "👟",
            title = "Ejercicio",
            value = "${state.exerciseMinutes} / ${goals.exerciseGoal} min",
            progress = (state.exerciseMinutes / goals.exerciseGoal.toFloat()).coerceIn(0f, 1f),
            message = if (state.exerciseMinutes >= goals.exerciseGoal) {
                "Meta completada. Excelente actividad física hoy."
            } else {
                "Aún puedes sumar ${goals.exerciseGoal - state.exerciseMinutes} minutos de movimiento."
            }
        ),

        GoalProgressUi(
            emoji = "🥗",
            title = "Alimentación",
            value = "${state.meals} / ${goals.mealsGoal} comidas",
            progress = (state.meals / goals.mealsGoal.toFloat()).coerceIn(0f, 1f),
            message = if (state.meals >= goals.mealsGoal) {
                "Meta completada. Registraste tus comidas principales."
            } else {
                "Registra tus comidas principales para completar esta meta."
            }
        ),

        GoalProgressUi(
            emoji = "🙂",
            title = "Bienestar emocional",
            value = if (state.moodLevel > 0) {
                "${state.moodLevel} / ${goals.moodGoal}"
            } else {
                "Sin registro"
            },
            progress = (state.moodLevel / goals.moodGoal.toFloat()).coerceIn(0f, 1f),
            message = if (state.moodLevel >= goals.moodGoal) {
                "Buen estado de ánimo registrado. Sigue cuidando tu bienestar."
            } else if (state.moodLevel > 0) {
                "Tómate un momento para respirar, descansar o despejarte."
            } else {
                "Registra cómo te sientes hoy para conocer mejor tu bienestar."
            }
        ),

        GoalProgressUi(
            emoji = "📖",
            title = "Estudio",
            value = "${state.studyMinutes} / ${goals.studyGoal} min",
            progress = (state.studyMinutes / goals.studyGoal.toFloat()).coerceIn(0f, 1f),
            message = if (state.studyMinutes >= goals.studyGoal) {
                "Meta completada. Buen avance en tu tiempo de estudio."
            } else {
                "Te faltan ${goals.studyGoal - state.studyMinutes} minutos para completar tu meta de estudio."
            }
        )
    )
}

private fun buildMainAdvice(
    goals: List<GoalProgressUi>
): String {
    val pendingGoal = goals
        .filter { it.progress < 1f }
        .minByOrNull { it.progress }

    val completedCount = goals.count { it.progress >= 1f }

    return when {
        goals.isEmpty() -> {
            "Todavía no tienes metas disponibles para revisar."
        }

        completedCount == goals.size -> {
            "Completaste todas tus metas de hoy. Excelente trabajo, sigue así."
        }

        pendingGoal != null && pendingGoal.progress == 0f -> {
            "Puedes empezar por ${pendingGoal.title.lowercase()}. Un pequeño avance ya cuenta."
        }

        pendingGoal != null -> {
            "Te falta poco para mejorar en ${pendingGoal.title.lowercase()}. Revisa esa meta y complétala hoy."
        }

        else -> {
            "Sigue registrando tus hábitos para ver recomendaciones más útiles."
        }
    }
}

private fun formatSleepValue(
    hours: Float
): String {
    if (hours <= 0f) return "0 h"

    val fullHours = hours.toInt()
    val minutes = if ((hours - fullHours) >= 0.5f) 30 else 0

    return if (minutes == 0) {
        "$fullHours h"
    } else {
        "$fullHours h $minutes min"
    }
}