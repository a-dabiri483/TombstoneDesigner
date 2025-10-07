package com.example.tombstonedesigner.export

import android.graphics.Paint
import android.graphics.Path
import java.io.File
import java.io.FileOutputStream
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Serializable
data class TextItem(val text: String, val x: Float, val y: Float, val fontSize: Float, val colorHex: String)

object SvgExporter {
    fun exportTextItemsToSvg(items: List<TextItem>, width: Int, height: Int, outFile: File) {
        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
        sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"${width}px\" height=\"${height}px\">\n")

        for (item in items) {
            // Default: try to render text as path for best portability
            try {
                val paint = Paint().apply {
                    isAntiAlias = true
                    textSize = item.fontSize
                    style = Paint.Style.FILL
                    color = android.graphics.Color.BLACK
                }
                val path = Path()
                paint.getTextPath(item.text, 0, item.text.length, item.x, item.y, path)
                val d = PathToSvg.pathToSvgPathData(path)
                sb.append("  <path d=\"$d\" fill=\"${item.colorHex}\" />\n")
            } catch (e: Throwable) {
                // Fallback to plain text element
                sb.append("  <text x=\"${item.x}\" y=\"${item.y}\" font-size=\"${item.fontSize}\" fill=\"${item.colorHex}\">${escapeXml(item.text)}</text>\n")
            }
        }

        sb.append("</svg>\n")

        FileOutputStream(outFile).use { fos ->
            fos.write(sb.toString().toByteArray(Charsets.UTF_8))
        }
    }

    private fun escapeXml(s: String): String {
        return s.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }

    // Project serialization helpers
    fun saveProject(items: List<TextItem>, outFile: File) {
        val json = Json { prettyPrint = true }
        outFile.writeText(json.encodeToString(items))
    }

    fun loadProject(inFile: File): List<TextItem> {
        val json = Json { ignoreUnknownKeys = true }
        return json.decodeFromString(inFile.readText())
    }
}
