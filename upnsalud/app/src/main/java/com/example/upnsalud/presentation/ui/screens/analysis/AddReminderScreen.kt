package com.example.upnsalud.presentation.ui.screens.analysis

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.upnsalud.presentation.ui.components.UpnDetailScreen
import com.example.upnsalud.presentation.ui.components.UpnPrimaryButton
import com.example.upnsalud.presentation.ui.components.UpnTextField
import com.example.upnsalud.presentation.ui.components.UpnTitle
import com.example.upnsalud.presentation.viewmodel.UpnViewModel
import com.example.upnsalud.ui.theme.UpnBlack
import com.example.upnsalud.ui.theme.UpnCard
import com.example.upnsalud.ui.theme.UpnLine
import com.example.upnsalud.ui.theme.UpnMuted
import com.example.upnsalud.ui.theme.UpnSoft
import com.example.upnsalud.ui.theme.UpnYellow
import java.util.Locale

private data class ReminderHabitOption(
    val emoji: String,
    val name: String,
    val defaultTitle: String
)

@Composable
fun AddReminderScreen(
    viewModel: UpnViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val habits = remember {
        listOf(
            ReminderHabitOption("💧", "Agua", "Beber agua"),
            ReminderHabitOption("🌙", "Sueño", "Hora de dormir"),
            ReminderHabitOption("👟", "Ejercicio", "Hacer ejercicio"),
            ReminderHabitOption("🥗", "Alimentación", "Comer saludable"),
            ReminderHabitOption("📖", "Estudio", "Tiempo de estudio"),
            ReminderHabitOption("🙂", "Ánimo", "Registrar mi ánimo")
        )
    }

    var selectedHabit by remember { mutableStateOf(habits.first()) }
    var title by remember { mutableStateOf(habits.first().defaultTitle) }

    val frequencyOptions = remember {
        listOf("Cada día", "Lunes a viernes", "Fines de semana")
    }
    var frequency by remember { mutableStateOf(frequencyOptions.first()) }
    var frequencyMenuExpanded by remember { mutableStateOf(false) }

    var selectedHour by remember { mutableIntStateOf(9) }
    var selectedMinute by remember { mutableIntStateOf(0) }

    val formattedTime = remember(selectedHour, selectedMinute) {
        String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute)
    }

    val timePickerDialog = remember(selectedHour, selectedMinute) {
        TimePickerDialog(
            context,
            { _, hour, minute ->
                selectedHour = hour
                selectedMinute = minute
            },
            selectedHour,
            selectedMinute,
            true
        )
    }

    UpnDetailScreen(onBack = onBack) {
        UpnTitle(
            title = "Nuevo recordatorio",
            subtitle = "Crea una alerta para mantener tus hábitos al día."
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Tipo de hábito",
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            color = UpnBlack
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            habits.forEach { habit ->
                val selected = habit == selectedHabit

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clickable {
                            val previousDefaultTitle = selectedHabit.defaultTitle
                            selectedHabit = habit

                            if (title.isBlank() || title == previousDefaultTitle) {
                                title = habit.defaultTitle
                            }
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) UpnSoft else UpnCard
                    ),
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) UpnYellow else UpnLine.copy(alpha = 0.55f)
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (selected) 1.dp else 4.dp
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = habit.emoji,
                            fontSize = if (selected) 27.sp else 24.sp
                        )

                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(5.dp)
                                    .size(17.dp)
                                    .background(UpnYellow, RoundedCornerShape(50)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "✓",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = UpnBlack
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Seleccionado: ${selectedHabit.name}",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = UpnMuted
        )

        Spacer(modifier = Modifier.height(18.dp))

        UpnTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = "Ejemplo: Beber agua",
            label = "Nombre del recordatorio",
            imeAction = ImeAction.Done
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Horario",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = UpnBlack
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.weight(1.35f)) {
                ScheduleSelectorCard(
                    text = frequency,
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.ArrowDropDown,
                            contentDescription = "Desplegar frecuencia",
                            tint = UpnMuted
                        )
                    },
                    onClick = { frequencyMenuExpanded = true }
                )

                DropdownMenu(
                    expanded = frequencyMenuExpanded,
                    onDismissRequest = { frequencyMenuExpanded = false }
                ) {
                    frequencyOptions.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = option,
                                    fontWeight = if (option == frequency) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Normal
                                    }
                                )
                            },
                            onClick = {
                                frequency = option
                                frequencyMenuExpanded = false
                            }
                        )
                    }
                }
            }

            ScheduleSelectorCard(
                text = formattedTime,
                modifier = Modifier.weight(0.85f),
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = "Seleccionar hora",
                        tint = UpnMuted,
                        modifier = Modifier.size(20.dp)
                    )
                },
                onClick = { timePickerDialog.show() }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "$frequency a las $formattedTime",
            fontSize = 12.sp,
            color = UpnMuted
        )

        Spacer(modifier = Modifier.height(24.dp))

        UpnPrimaryButton(
            text = "Guardar recordatorio",
            onClick = {
                val cleanTitle = title.trim()
                if (cleanTitle.isNotEmpty()) {
                    viewModel.addReminder(
                        title = cleanTitle,
                        emoji = selectedHabit.emoji,
                        time = "$frequency • $formattedTime"
                    )
                    onBack()
                }
            }
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun ScheduleSelectorCard(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingIcon: @Composable () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = UpnCard),
        border = BorderStroke(1.dp, UpnLine),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = UpnBlack,
                maxLines = 1
            )

            Spacer(modifier = Modifier.width(4.dp))
            trailingIcon()
        }
    }
}
