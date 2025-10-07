package com.example.tombstonedesigner.export

import android.content.Context
import java.io.File

object ProjectStorage {
    fun save(context: Context, name: String, items: List<TextItem>): File {
        val file = File(context.cacheDir, "$name.json")
        SvgExporter.saveProject(items, file)
        return file
    }

    fun load(context: Context, name: String): List<TextItem>? {
        val file = File(context.cacheDir, "$name.json")
        return if (file.exists()) SvgExporter.loadProject(file) else null
    }
}
