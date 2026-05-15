package com.example.kreedaprerana.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.util.Log
import android.widget.Toast
import com.example.kreedaprerana.data.Athlete
import com.example.kreedaprerana.data.Trial
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExportUtils {
    fun exportAthleteReport(context: Context, athlete: Athlete, trials: List<Trial>) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint()

        // Title
        paint.color = Color.BLACK
        paint.textSize = 24f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Kreeda-Prerana Scout: Athlete Report", 50f, 50f, paint)

        // Athlete Details
        paint.textSize = 16f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Name: ${athlete.name}", 50f, 100f, paint)
        canvas.drawText("Age: ${athlete.age}", 50f, 130f, paint)
        canvas.drawText("Sport: ${athlete.sport}", 50f, 160f, paint)
        canvas.drawText("School: ${athlete.school}", 50f, 190f, paint)

        // Performance History
        paint.textSize = 20f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Performance History", 50f, 240f, paint)

        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        var yPos = 280f
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

        for (trial in trials) {
            val dateStr = dateFormat.format(Date(trial.date))
            canvas.drawText("${trial.eventType} - ${trial.result}s on $dateStr", 50f, yPos, paint)
            yPos += 30f
        }

        pdfDocument.finishPage(page)

        // Save PDF to Downloads directory
        val fileName = "AthleteReport_${athlete.name.replace(" ", "_")}_${System.currentTimeMillis()}.pdf"
        val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(directory, fileName)

        try {
            pdfDocument.writeTo(FileOutputStream(file))
            Toast.makeText(context, "PDF saved to Downloads folder", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Log.e("PdfExport", "Error writing PDF", e)
            Toast.makeText(context, "Failed to save PDF", Toast.LENGTH_LONG).show()
        } finally {
            pdfDocument.close()
        }
    }
}
