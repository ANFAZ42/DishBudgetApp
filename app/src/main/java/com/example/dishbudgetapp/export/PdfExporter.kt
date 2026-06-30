package com.example.dishbudgetapp.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.dishbudgetapp.data.Entry
import java.io.File
import java.io.FileOutputStream

object PdfExporter {
    fun exportToPdf(context: Context, entries: List<Entry>) {
        val pdfDocument = PdfDocument()
        
        // Setup paints
        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        
        val headerPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        
        val bodyPaint = Paint().apply {
            color = Color.BLACK
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1f
        }

        val summaryPaint = Paint().apply {
            color = Color.rgb(103, 80, 164) // Material Primary
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val a4Width = 595
        val a4Height = 842
        val margin = 40f
        
        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(a4Width, a4Height, pageNumber).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas
        
        var currentY = margin + 30f
        
        // Draw Header
        canvas.drawText("Dish Expense & Budget Report", margin, currentY, titlePaint)
        currentY += 15f
        canvas.drawLine(margin, currentY, a4Width - margin, currentY, Paint().apply { color = Color.BLACK; strokeWidth = 2f })
        currentY += 25f
        
        // Summary calculations
        val grandTotal = entries.sumOf { it.totalCost }
        val categorySpends = entries.groupBy { it.category }.mapValues { it.value.sumOf { entry -> entry.totalCost } }
        
        // Draw Summary
        canvas.drawText("Summary:", margin, currentY, headerPaint)
        currentY += 18f
        canvas.drawText("Total Spends: $${String.format("%.2f", grandTotal)}", margin + 10f, currentY, summaryPaint)
        currentY += 18f
        
        // Category spend summary
        canvas.drawText("Spend by Category:", margin + 10f, currentY, headerPaint)
        currentY += 15f
        for ((category, spend) in categorySpends) {
            canvas.drawText("- $category: $${String.format("%.2f", spend)}", margin + 20f, currentY, bodyPaint)
            currentY += 15f
        }
        currentY += 15f
        
        // Table Header
        canvas.drawLine(margin, currentY, a4Width - margin, currentY, linePaint)
        currentY += 15f
        
        val colDate = margin
        val colDish = margin + 80f
        val colCategory = margin + 220f
        val colQty = margin + 320f
        val colRate = margin + 370f
        val colTotal = margin + 440f
        
        canvas.drawText("Date", colDate, currentY, headerPaint)
        canvas.drawText("Dish", colDish, currentY, headerPaint)
        canvas.drawText("Category", colCategory, currentY, headerPaint)
        canvas.drawText("Qty", colQty, currentY, headerPaint)
        canvas.drawText("Rate", colRate, currentY, headerPaint)
        canvas.drawText("Total", colTotal, currentY, headerPaint)
        
        currentY += 8f
        canvas.drawLine(margin, currentY, a4Width - margin, currentY, linePaint)
        currentY += 18f
        
        // Draw entries table
        for (entry in entries) {
            // Check page boundary
            if (currentY > a4Height - margin - 40f) {
                pdfDocument.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(a4Width, a4Height, pageNumber).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                currentY = margin + 30f
                
                // Redraw table header on new page
                canvas.drawText("Date", colDate, currentY, headerPaint)
                canvas.drawText("Dish", colDish, currentY, headerPaint)
                canvas.drawText("Category", colCategory, currentY, headerPaint)
                canvas.drawText("Qty", colQty, currentY, headerPaint)
                canvas.drawText("Rate", colRate, currentY, headerPaint)
                canvas.drawText("Total", colTotal, currentY, headerPaint)
                currentY += 8f
                canvas.drawLine(margin, currentY, a4Width - margin, currentY, linePaint)
                currentY += 18f
            }
            
            canvas.drawText(entry.date, colDate, currentY, bodyPaint)
            // Truncate dish name if too long
            var dishName = entry.dish
            if (dishName.length > 25) {
                dishName = dishName.substring(0, 22) + "..."
            }
            canvas.drawText(dishName, colDish, currentY, bodyPaint)
            canvas.drawText(entry.category, colCategory, currentY, bodyPaint)
            canvas.drawText(entry.quantity.toString(), colQty, currentY, bodyPaint)
            canvas.drawText("$${String.format("%.2f", entry.rate)}", colRate, currentY, bodyPaint)
            canvas.drawText("$${String.format("%.2f", entry.totalCost)}", colTotal, currentY, bodyPaint)
            
            currentY += 10f
            canvas.drawLine(margin, currentY, a4Width - margin, currentY, linePaint)
            currentY += 18f
        }
        
        pdfDocument.finishPage(page)
        
        val file = File(context.cacheDir, "dish_budget_report.pdf")
        try {
            val fos = FileOutputStream(file)
            pdfDocument.writeTo(fos)
            pdfDocument.close()
            fos.close()
            
            // Share
            val uri = FileProvider.getUriForFile(
                context,
                "com.example.dishbudgetapp.fileprovider",
                file
            )
            
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Dish Budget PDF Report")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Export PDF"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
