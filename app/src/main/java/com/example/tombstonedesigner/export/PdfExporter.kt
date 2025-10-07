package com.example.tombstonedesigner.export

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream

object PdfExporter {
    fun exportTextItemsToPdf(items: List<TextItem>, pageWidth: Int, pageHeight: Int, outFile: File) {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply {
            isAntiAlias = true
            textSize = 48f
            color = android.graphics.Color.BLACK
        }

        for (item in items) {
            paint.textSize = item.fontSize
            // simple drawing, y coordinate in PdfDocument is baseline
            canvas.drawText(item.text, item.x, item.y, paint)
        }

        doc.finishPage(page)

        FileOutputStream(outFile).use { fos ->
            doc.writeTo(fos)
        }
        doc.close()
    }
}

