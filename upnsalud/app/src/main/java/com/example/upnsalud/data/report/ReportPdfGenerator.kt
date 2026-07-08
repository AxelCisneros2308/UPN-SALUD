package com.example.upnsalud.data.report

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.upnsalud.data.local.entity.HabitEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

object ReportPdfGenerator {

    fun createMonthlyReport(
        context: Context,
        userName: String,
        userEmail: String,
        month: Calendar,
        records: List<HabitEntity>
    ): Uri {
        val dailyReports = buildDailyReports(records)

        val monthTitle = SimpleDateFormat("MMMM yyyy", Locale.forLanguageTag("es-ES"))
            .format(month.time)
            .replaceFirstChar { it.uppercase() }

        val fileMonth = SimpleDateFormat("yyyy_MM", Locale.US).format(month.time)
        val fileName = "Reporte_UPNSalud_$fileMonth.pdf"

        val pdf = PdfDocument()

        val pageWidth = 595
        val pageHeight = 842
        var pageNumber = 1

        var page = pdf.startPage(
            PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        )
        var canvas = page.canvas
        var y = 58f

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 23f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 12f
        }

        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val normalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(45, 45, 45)
            textSize = 11f
        }

        val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(70, 70, 70)
            textSize = 8.5f
        }

        val boldSmallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val yellowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 184, 0)
            style = Paint.Style.FILL
        }

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(248, 248, 248)
            style = Paint.Style.FILL
        }

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(225, 225, 225)
            strokeWidth = 1f
        }

        fun newPage() {
            pdf.finishPage(page)
            pageNumber++
            page = pdf.startPage(
                PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            )
            canvas = page.canvas
            y = 58f

            canvas.drawText("UPN Salud+ - Reporte mensual", 40f, y, sectionPaint)
            y += 25f
            canvas.drawLine(40f, y, 555f, y, linePaint)
            y += 25f
        }

        fun ensureSpace(requiredHeight: Float) {
            if (y + requiredHeight > pageHeight - 55f) {
                newPage()
            }
        }

        fun drawFooter() {
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.GRAY
                textSize = 9f
            }

            canvas.drawText(
                "Generado desde UPN Salud+",
                40f,
                pageHeight - 28f,
                footerPaint
            )

            canvas.drawText(
                "Página $pageNumber",
                pageWidth - 90f,
                pageHeight - 28f,
                footerPaint
            )
        }

        fun drawCard(
            x: Float,
            top: Float,
            width: Float,
            height: Float,
            title: String,
            value: String
        ) {
            canvas.drawRoundRect(
                RectF(x, top, x + width, top + height),
                14f,
                14f,
                cardPaint
            )

            canvas.drawText(title, x + 12f, top + 22f, smallPaint)

            val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = 17f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            canvas.drawText(value, x + 12f, top + 48f, valuePaint)
        }

        fun drawTableHeader() {
            canvas.drawRoundRect(
                RectF(40f, y - 15f, 555f, y + 8f),
                6f,
                6f,
                yellowPaint
            )

            canvas.drawText("Fecha", 46f, y, boldSmallPaint)
            canvas.drawText("Prog.", 92f, y, boldSmallPaint)
            canvas.drawText("Agua", 137f, y, boldSmallPaint)
            canvas.drawText("Sueño", 188f, y, boldSmallPaint)
            canvas.drawText("Ejerc.", 239f, y, boldSmallPaint)
            canvas.drawText("Comida", 293f, y, boldSmallPaint)
            canvas.drawText("Ánimo", 354f, y, boldSmallPaint)
            canvas.drawText("Estudio", 410f, y, boldSmallPaint)
            canvas.drawText("Estado", 480f, y, boldSmallPaint)

            y += 24f
        }

        fun drawTableRow(day: DailyReport) {
            canvas.drawText(day.date.substring(5), 46f, y, smallPaint)
            canvas.drawText("${day.progress}%", 92f, y, smallPaint)
            canvas.drawText("${day.water} v.", 137f, y, smallPaint)
            canvas.drawText("${day.sleep} h", 188f, y, smallPaint)
            canvas.drawText("${day.exercise} m.", 239f, y, smallPaint)
            canvas.drawText("${day.food} com.", 293f, y, smallPaint)
            canvas.drawText("${day.mood}/5", 354f, y, smallPaint)
            canvas.drawText("${day.study} m.", 410f, y, smallPaint)
            canvas.drawText(day.status, 480f, y, smallPaint)

            y += 10f
            canvas.drawLine(40f, y, 555f, y, linePaint)
            y += 13f
        }

        val daysWithRecords = dailyReports.size
        val avgProgress = if (dailyReports.isEmpty()) {
            0
        } else {
            dailyReports.map { it.progress }.average().roundToInt()
        }

        val avgWater = dailyReports.averageOf { it.water }
        val avgSleep = dailyReports.averageOf { it.sleep }
        val avgExercise = dailyReports.averageOf { it.exercise }
        val avgFood = dailyReports.averageOf { it.food }
        val avgMood = dailyReports.averageOf { it.mood }
        val avgStudy = dailyReports.averageOf { it.study }

        canvas.drawText("UPN Salud+", 40f, y, titlePaint)
        y += 28f

        canvas.drawRoundRect(
            RectF(40f, y, 150f, y + 4f),
            4f,
            4f,
            yellowPaint
        )
        y += 28f

        canvas.drawText("Reporte mensual de hábitos", 40f, y, sectionPaint)
        y += 21f

        canvas.drawText("Periodo: $monthTitle", 40f, y, subtitlePaint)
        y += 17f

        canvas.drawText("Usuario: ${userName.ifBlank { "Usuario UPN" }}", 40f, y, subtitlePaint)
        y += 15f

        canvas.drawText("Correo: ${userEmail.ifBlank { "Sin correo registrado" }}", 40f, y, subtitlePaint)
        y += 30f

        canvas.drawText("Resumen general", 40f, y, sectionPaint)
        y += 18f

        drawCard(
            x = 40f,
            top = y,
            width = 155f,
            height = 65f,
            title = "Días con registros",
            value = "$daysWithRecords días"
        )

        drawCard(
            x = 220f,
            top = y,
            width = 155f,
            height = 65f,
            title = "Progreso promedio",
            value = "$avgProgress%"
        )

        drawCard(
            x = 400f,
            top = y,
            width = 155f,
            height = 65f,
            title = "Estado del mes",
            value = when {
                avgProgress >= 85 -> "Excelente"
                avgProgress >= 60 -> "Bueno"
                avgProgress > 0 -> "En proceso"
                else -> "Sin datos"
            }
        )

        y += 95f

        canvas.drawText("Promedios por hábito", 40f, y, sectionPaint)
        y += 18f

        drawCard(40f, y, 155f, 58f, "Agua", String.format(Locale.US, "%.1f vasos", avgWater))
        drawCard(220f, y, 155f, 58f, "Sueño", String.format(Locale.US, "%.1f h", avgSleep))
        drawCard(400f, y, 155f, 58f, "Ejercicio", String.format(Locale.US, "%.1f min", avgExercise))

        y += 78f

        drawCard(40f, y, 155f, 58f, "Alimentación", String.format(Locale.US, "%.1f comidas", avgFood))
        drawCard(220f, y, 155f, 58f, "Ánimo", String.format(Locale.US, "%.1f / 5", avgMood))
        drawCard(400f, y, 155f, 58f, "Estudio", String.format(Locale.US, "%.1f min", avgStudy))

        y += 92f

        ensureSpace(80f)

        canvas.drawText("Historial del mes", 40f, y, sectionPaint)
        y += 25f

        if (dailyReports.isEmpty()) {
            canvas.drawText(
                "No hay registros guardados para este mes.",
                40f,
                y,
                normalPaint
            )
        } else {
            drawTableHeader()

            dailyReports.forEach { day ->
                ensureSpace(30f)
                drawTableRow(day)
            }
        }

        drawFooter()
        pdf.finishPage(page)

        val uri = savePdf(context, pdf, fileName)
        pdf.close()

        return uri
    }

    private fun buildDailyReports(records: List<HabitEntity>): List<DailyReport> {
        return records
            .groupBy { it.date }
            .map { (date, items) ->
                DailyReport(
                    date = date,
                    water = latestValue(items, "WATER"),
                    sleep = latestValue(items, "SLEEP"),
                    exercise = latestValue(items, "EXERCISE"),
                    food = latestValue(items, "FOOD"),
                    mood = latestValue(items, "MOOD"),
                    study = latestValue(items, "STUDY")
                )
            }
            .sortedBy { it.date }
    }

    private fun latestValue(
        items: List<HabitEntity>,
        type: String
    ): Int {
        return items
            .filter { it.habitType == type }
            .maxByOrNull { it.timestamp }
            ?.value ?: 0
    }

    private fun List<DailyReport>.averageOf(selector: (DailyReport) -> Int): Double {
        return if (isEmpty()) 0.0 else map(selector).average()
    }

    private fun savePdf(
        context: Context,
        pdf: PdfDocument,
        fileName: String
    ): Uri {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver

            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/UPNSalud"
                )
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }

            val uri = resolver.insert(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                values
            ) ?: error("No se pudo crear el archivo PDF.")

            resolver.openOutputStream(uri)?.use { output ->
                pdf.writeTo(output)
            } ?: error("No se pudo escribir el archivo PDF.")

            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, values, null, null)

            uri
        } else {
            val dir = File(
                context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
                "UPNSalud"
            )

            if (!dir.exists()) {
                dir.mkdirs()
            }

            val file = File(dir, fileName)

            FileOutputStream(file).use { output ->
                pdf.writeTo(output)
            }

            FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )
        }
    }

    private data class DailyReport(
        val date: String,
        val water: Int,
        val sleep: Int,
        val exercise: Int,
        val food: Int,
        val mood: Int,
        val study: Int
    ) {
        val progress: Int
            get() {
                val waterProgress = (water / 8f).coerceIn(0f, 1f)
                val sleepProgress = (sleep / 8f).coerceIn(0f, 1f)
                val exerciseProgress = (exercise / 60f).coerceIn(0f, 1f)
                val foodProgress = (food / 3f).coerceIn(0f, 1f)
                val moodProgress = (mood / 5f).coerceIn(0f, 1f)
                val studyProgress = (study / 60f).coerceIn(0f, 1f)

                return (
                        (
                                waterProgress +
                                        sleepProgress +
                                        exerciseProgress +
                                        foodProgress +
                                        moodProgress +
                                        studyProgress
                                ) / 6f * 100
                        ).roundToInt()
            }

        val status: String
            get() = when {
                progress >= 85 -> "Completo"
                progress >= 60 -> "Bueno"
                progress > 0 -> "Parcial"
                else -> "Sin datos"
            }
    }
}