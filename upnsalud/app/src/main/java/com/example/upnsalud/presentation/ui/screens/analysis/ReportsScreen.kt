package com.example.upnsalud.presentation.ui.screens.analysis

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.upnsalud.presentation.navigation.Routes
import com.example.upnsalud.presentation.ui.components.UpnCardBox
import com.example.upnsalud.presentation.ui.components.UpnPrimaryButton
import com.example.upnsalud.presentation.ui.components.UpnTabScreen
import com.example.upnsalud.presentation.viewmodel.UpnViewModel
import com.example.upnsalud.ui.theme.UpnBlack
import com.example.upnsalud.ui.theme.UpnLine
import com.example.upnsalud.ui.theme.UpnMuted
import com.example.upnsalud.ui.theme.UpnSoft
import com.example.upnsalud.ui.theme.UpnYellow
import androidx.compose.ui.platform.LocalContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun ReportsScreen(
    viewModel: UpnViewModel,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val selectedMonth = remember {
        mutableStateOf(Calendar.getInstance())
    }

    var loading by remember {
        mutableStateOf(false)
    }

    UpnTabScreen(
        selectedRoute = Routes.REPORTS,
        onNavigate = onNavigate
    ) {
                Text(
                    text = "Reportes",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Black,
                    color = UpnBlack
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Genera un PDF mensual con tus estadísticas e historial.",
                    fontSize = 14.sp,
                    color = UpnMuted
                )

                Spacer(modifier = Modifier.height(26.dp))

                MonthReportSelector(
                    monthLabel = formatMonthLabel(selectedMonth.value),
                    onPrevious = {
                        selectedMonth.value =
                            (selectedMonth.value.clone() as Calendar).apply {
                                add(Calendar.MONTH, -1)
                            }
                    },
                    onNext = {
                        selectedMonth.value =
                            (selectedMonth.value.clone() as Calendar).apply {
                                add(Calendar.MONTH, 1)
                            }
                    }
                )

                Spacer(modifier = Modifier.height(18.dp))

                UpnCardBox(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Text(
                        text = "El PDF incluirá:",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ReportBullet("Resumen general del mes")
                    ReportBullet("Progreso promedio mensual")
                    ReportBullet("Promedios por hábito")
                    ReportBullet("Historial día por día")
                    ReportBullet("Agua, sueño, ejercicio, alimentación, ánimo y estudio")
                }

                Spacer(modifier = Modifier.height(24.dp))

                UpnPrimaryButton(
                    text = if (loading) "Generando PDF..." else "Generar PDF del mes",
                    onClick = {
                        if (!loading) {
                            loading = true

                            viewModel.generateMonthlyPdfReport(
                                selectedMonth = selectedMonth.value,
                                onSuccess = { uri ->
                                    loading = false

                                    Toast.makeText(
                                        context,
                                        "PDF generado correctamente",
                                        Toast.LENGTH_LONG
                                    ).show()

                                    openPdf(context, uri)
                                },
                                onError = { message ->
                                    loading = false

                                    Toast.makeText(
                                        context,
                                        message,
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
private fun MonthReportSelector(
    monthLabel: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    UpnCardBox(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Mes del reporte",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = UpnBlack
                )

                Text(
                    text = "Elige el periodo para tu PDF mensual",
                    fontSize = 12.sp,
                    color = UpnMuted,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(UpnYellow.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "PDF",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = UpnBlack
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(UpnSoft.copy(alpha = 0.65f))
                .border(BorderStroke(1.dp, UpnLine.copy(alpha = 0.55f)), RoundedCornerShape(24.dp))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MonthButton(
                text = "‹",
                contentDescription = "Mes anterior",
                onClick = onPrevious
            )

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = monthLabel,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = UpnBlack
                )

                Text(
                    text = "Reporte mensual",
                    fontSize = 12.sp,
                    color = UpnMuted,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            MonthButton(
                text = "›",
                contentDescription = "Mes siguiente",
                onClick = onNext
            )
        }
    }
}

@Composable
private fun MonthButton(
    text: String,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(UpnYellow)
            .clickable(interactionSource = null, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 25.sp,
            fontWeight = FontWeight.Black,
            color = UpnBlack
        )
    }
}

@Composable
private fun ReportBullet(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(UpnYellow)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = text,
            fontSize = 13.sp,
            color = UpnMuted
        )
    }
}

private fun formatMonthLabel(calendar: Calendar): String {
    val formatter = SimpleDateFormat("MMMM yyyy", Locale.forLanguageTag("es-ES"))

    return formatter
        .format(calendar.time)
        .replaceFirstChar { it.uppercase() }
}

private fun openPdf(
    context: Context,
    uri: Uri
) {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/pdf")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "PDF generado, pero no hay una app instalada para abrirlo.",
            Toast.LENGTH_LONG
        ).show()
    }
}
