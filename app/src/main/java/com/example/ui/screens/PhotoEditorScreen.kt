package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.I18n
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

private data class DrawStroke(val points: List<Offset>, val color: Color, val width: Float)

@Composable
fun PhotoEditorDialog(
    uri: Uri,
    strings: I18n.Strings,
    onDismiss: () -> Unit,
    onSend: (ByteArray, String, Boolean) -> Unit,
) {
    val ctx = LocalContext.current
    var baseBitmap by remember(uri) { mutableStateOf<Bitmap?>(null) }
    var rotation by remember { mutableStateOf(0f) }
    var flipped by remember { mutableStateOf(false) }
    var drawColor by remember { mutableStateOf(Color(0xFFEF4444)) }
    var brushSize by remember { mutableStateOf(10f) }
    var strokes by remember { mutableStateOf<List<DrawStroke>>(emptyList()) }
    var currentPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var caption by remember { mutableStateOf("") }
    var asFile by remember { mutableStateOf(false) }

    LaunchedEffect(uri) {
        baseBitmap = withContext(Dispatchers.IO) {
            ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
        }
    }

    val transformedBitmap = remember(baseBitmap, rotation, flipped) {
        baseBitmap?.let { src ->
            val m = Matrix()
            if (flipped) m.preScale(-1f, 1f)
            if (rotation != 0f) m.postRotate(rotation)
            Bitmap.createBitmap(src, 0, 0, src.width, src.height, m, true)
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(modifier = Modifier.fillMaxSize().background(Color(0xFF060B14)).safeDrawingPadding().imePadding()) {
            // Top controls
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = strings.close, tint = Color.White) }
                Text(strings.photoEditor, color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                IconButton(onClick = { if (strokes.isNotEmpty()) strokes = strokes.dropLast(1) }) {
                    Icon(Icons.Default.Undo, contentDescription = "Undo", tint = Color.White)
                }
                IconButton(onClick = { rotation = (rotation + 90f) % 360f }) {
                    Icon(Icons.Default.RotateRight, contentDescription = strings.rotate, tint = Color.White)
                }
                IconButton(onClick = { flipped = !flipped }) {
                    Icon(Icons.Default.Flip, contentDescription = strings.flip, tint = Color.White)
                }
            }

            // Canvas area
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().onSizeChanged { canvasSize = it },
                contentAlignment = Alignment.Center
            ) {
                transformedBitmap?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = strings.photo,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Canvas(
                    modifier = Modifier.fillMaxSize().pointerInput(drawColor, brushSize) {
                        detectDragGestures(
                            onDragStart = { p -> currentPoints = listOf(p) },
                            onDrag = { change, _ ->
                                change.consume()
                                currentPoints = currentPoints + change.position
                            },
                            onDragEnd = {
                                if (currentPoints.size > 1) {
                                    strokes = strokes + DrawStroke(currentPoints, drawColor, brushSize)
                                }
                                currentPoints = emptyList()
                            }
                        )
                    }
                ) {
                    (strokes + DrawStroke(currentPoints, drawColor, brushSize)).forEach { st ->
                        if (st.points.size > 1) {
                            val p = Path().apply {
                                moveTo(st.points.first().x, st.points.first().y)
                                st.points.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(p, color = st.color, style = Stroke(width = st.width, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        }
                    }
                }
            }

            // Color swatches & Send as file toggle
            Column(modifier = Modifier.fillMaxWidth().background(Color(0xCC0D1626)).padding(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF22C55E), Color(0xFF3B82F6), Color.White, Color.Black).forEach { c ->
                        Box(
                            modifier = Modifier.size(30.dp).clip(CircleShape).background(c)
                                .border(2.dp, if (drawColor == c) Color.Cyan else Color.White.copy(alpha = 0.4f), CircleShape)
                                .clickable { drawColor = c }
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    FilterChip(
                        selected = asFile,
                        onClick = { asFile = !asFile },
                        label = { Text(strings.file, color = Color.White) }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        placeholder = { Text(strings.captionHint, color = Color.LightGray) },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.Cyan,
                            unfocusedBorderColor = Color.Gray,
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    FloatingActionButton(
                        onClick = {
                            val bmp = transformedBitmap ?: return@FloatingActionButton
                            val outBmp = bmp.copy(Bitmap.Config.ARGB_8888, true)
                            if (strokes.isNotEmpty() && canvasSize.width > 0 && canvasSize.height > 0) {
                                val ac = AndroidCanvas(outBmp)
                                val sx = outBmp.width.toFloat() / canvasSize.width.toFloat()
                                val sy = outBmp.height.toFloat() / canvasSize.height.toFloat()
                                strokes.forEach { st ->
                                    val paint = Paint().apply {
                                        color = st.color.toArgb()
                                        strokeWidth = st.width * ((sx + sy) / 2f)
                                        style = Paint.Style.STROKE
                                        strokeCap = Paint.Cap.ROUND
                                        strokeJoin = Paint.Join.ROUND
                                        isAntiAlias = true
                                    }
                                    val ap = android.graphics.Path().apply {
                                        moveTo(st.points.first().x * sx, st.points.first().y * sy)
                                        st.points.drop(1).forEach { lineTo(it.x * sx, it.y * sy) }
                                    }
                                    ac.drawPath(ap, paint)
                                }
                            }
                            val os = ByteArrayOutputStream()
                            outBmp.compress(Bitmap.CompressFormat.JPEG, if (asFile) 96 else 84, os)
                            onSend(os.toByteArray(), caption.trim(), asFile)
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.send)
                    }
                }
            }
        }
    }
}
