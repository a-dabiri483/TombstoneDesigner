package com.example.tombstonedesigner

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.tombstonedesigner.export.SvgExporter
import com.example.tombstonedesigner.export.TextItem
import java.io.File
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.offset

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DesignerScreen()
                }
            }
        }
    }
}

@Composable
fun DesignerScreen() {
    val context = LocalContext.current
    var canvasSize by remember { mutableStateOf(IntSize(800, 1200)) }

    // Simple list of text items
    var items by remember { mutableStateOf(listOf(TextItem(text = "نام نمونه", x = 100f, y = 200f, fontSize = 48f, colorHex = "#000000"))) }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    var editText by remember { mutableStateOf("") }
    var editFontSize by remember { mutableStateOf(48f) }
    var editColor by remember { mutableStateOf("#000000") }
    var images by remember { mutableStateOf(listOf<Pair<Uri, Offset>>()) }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            images = images + (it to Offset(150f, 300f))
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text(text = "Tombstone Designer", style = MaterialTheme.typography.h5)

        Box(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .background(Color(0xFFEFEFEF))
            .padding(8.dp)) {

            // Canvas area (not a pixel-perfect canvas, but enough for demo)
            Box(modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        // If an item is selected, move it
                        selectedIndex?.let { idx ->
                            val cur = items[idx]
                            val updated = cur.copy(x = cur.x + dragAmount.x, y = cur.y + dragAmount.y)
                            items = items.toMutableList().also { it[idx] = updated }
                        }
                    }
                }
            ) {
                // Render images
                for ((i, image) in images.withIndex()) {
                    val (uri, pos) = image
                    val stream = context.contentResolver.openInputStream(uri)
                    val bmp = stream?.use { BitmapFactory.decodeStream(it) }
                    bmp?.let { b ->
                        Image(bitmap = b.asImageBitmap(), contentDescription = null, modifier = Modifier
                            .offset(x = pos.x.dp, y = pos.y.dp)
                            .pointerInput(i) {
                                detectDragGestures(onDragStart = { /*select image*/ }) { change, dragAmount ->
                                    change.consume()
                                    images = images.toMutableList().also { lst -> lst[i] = lst[i].copy(second = lst[i].second + Offset(dragAmount.x, dragAmount.y)) }
                                }
                            }, contentScale = ContentScale.Fit)
                    }
                }

                // Render text items
                for ((i, it) in items.withIndex()) {
                    Box(modifier = Modifier
                        .offset(x = it.x.dp, y = it.y.dp)
                        .wrapContentSize()
                        .pointerInput(i) {
                            detectDragGestures(onDragStart = { selectedIndex = i }) { change, dragAmount ->
                                change.consume()
                                val cur = items[i]
                                val updated = cur.copy(x = cur.x + dragAmount.x, y = cur.y + dragAmount.y)
                                items = items.toMutableList().also { it[i] = updated }
                            }
                        }
                    ) {
                        Text(text = it.text, fontSize = (it.fontSize / 2).sp)
                    }
                }
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BasicTextField(value = editText, onValueChange = { editText = it }, modifier = Modifier.weight(1f), textStyle = TextStyle(fontSize = 18.sp))
                Button(onClick = {
                    selectedIndex?.let { idx ->
                        val cur = items[idx]
                        items = items.toMutableList().also { it[idx] = cur.copy(text = editText, fontSize = editFontSize, colorHex = editColor) }
                    }
                }) { Text("بروزرسانی") }
            }

            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "فونت:" )
                Button(onClick = { editFontSize = (editFontSize + 4f).coerceAtMost(200f) }) { Text("+") }
                Button(onClick = { editFontSize = (editFontSize - 4f).coerceAtLeast(8f) }) { Text("-") }
                Spacer(modifier = Modifier.width(12.dp))
                Button(onClick = { editColor = "#000000" }) { Text("سیاه") }
                Button(onClick = { editColor = "#7F7F7F" }) { Text("خاکستری") }
                Button(onClick = { editColor = "#FFFFFF" }) { Text("سفید") }
            }

            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    // Save project
                    com.example.tombstonedesigner.export.ProjectStorage.save(LocalContext.current, "last_design", items)
                }) { Text("ذخیره") }

                Button(onClick = {
                    val loaded = com.example.tombstonedesigner.export.ProjectStorage.load(LocalContext.current, "last_design")
                    if (loaded != null) items = loaded
                }) { Text("بارگذاری") }
            }

            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Spacer(modifier = Modifier.weight(1f))

                // Export buttons row follows
            }

            // Export row inserted below
            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    // add new text
                    items = items + TextItem(text = "متن جدید", x = 120f, y = 250f, fontSize = 36f, colorHex = "#000000")
                }) { Text("افزودن متن") }

                Button(onClick = { pickImage.launch("image/*") }) { Text("وارد کردن عکس") }

                Button(onClick = {
                    // Export SVG with font-family attribute (uses system default family)
                    val svgFile = File(context.cacheDir, "design.svg")
                    SvgExporter.exportTextItemsToSvg(items, canvasSize.width, canvasSize.height, svgFile)

                    val uri: Uri = FileProvider.getUriForFile(context, "com.example.tombstonedesigner.fileprovider", svgFile)
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "image/svg+xml"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(share, "اشتراک گذاری SVG"))
                }) { Text("خروجی SVG") }

                Button(onClick = {
                    // PDF export using PdfExporter
                    val pdfFile = File(context.cacheDir, "design.pdf")
                    com.example.tombstonedesigner.export.PdfExporter.exportTextItemsToPdf(items, canvasSize.width, canvasSize.height, pdfFile)
                    val uri: Uri = FileProvider.getUriForFile(context, "com.example.tombstonedesigner.fileprovider", pdfFile)
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(share, "اشتراک گذاری PDF"))
                }) { Text("خروجی PDF") }
            }
        }
    }
}

