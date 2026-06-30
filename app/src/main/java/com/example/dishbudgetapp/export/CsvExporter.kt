package com.example.dishbudgetapp.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.dishbudgetapp.data.Entry
import java.io.File
import java.io.FileWriter

object CsvExporter {
    fun exportToCsv(context: Context, entries: List<Entry>) {
        val file = File(context.cacheDir, "dish_budget_report.csv")
        try {
            val writer = FileWriter(file)
            writer.append("ID,Date,Category,Dish,Quantity,Rate,Total Cost,Description\n")
            for (entry in entries) {
                val dish = escapeCsv(entry.dish)
                val category = escapeCsv(entry.category)
                val description = escapeCsv(entry.description)
                writer.append("${entry.id},${entry.date},$category,$dish,${entry.quantity},${entry.rate},${entry.totalCost},$description\n")
            }
            writer.flush()
            writer.close()

            val uri = FileProvider.getUriForFile(
                context,
                "com.example.dishbudgetapp.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Dish Budget Report")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Export CSV"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun escapeCsv(value: String): String {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\""
        }
        return value
    }
}
