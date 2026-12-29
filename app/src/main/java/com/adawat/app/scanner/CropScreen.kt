package com.adawat.app.scanner

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.adawat.app.i18n.LocalStrings
import com.adawat.app.ui.components.AdawatTopBar
import com.adawat.app.ui.theme.LocalMonochrome
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Lets the user drag the four corners of a document photo to crop it.
 * [onConfirm] receives the normalized corners (0..1) in TL, TR, BR, BL order.
 */
@Composable
fun CropScreen(
    bitmap: Bitmap,
    processing: Boolean,
    onCancel: () -> Unit,
    onConfirm: (List<Offset>) -> Unit,
) {
    val s = LocalStrings.current
    val mono = LocalMonochrome.current
    val accent = if (mono) Color.White else Color(0xFF2DD4BF)
    val accentDark = if (mono) Color.White else Color(0xFF0F766E)
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val corners = remember(bitmap) {
        mutableStateListOf(
            Offset(0.03f, 0.03f),
            Offset(0.97f, 0.03f),
            Offset(0.97f, 0.97f),
            Offset(0.03f, 0.97f),
        )
    }
    var activeCorner by remember { mutableStateOf(-1) }
    var hintError by remember { mutableStateOf<String?>(null) }
    val image = remember(bitmap) { bitmap.asImageBitmap() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AdawatTopBar(title = s.cropTitle, onBack = onCancel)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Black)
                .onSizeChanged { canvasSize = it }
                .pointerInput(bitmap, canvasSize) {
                    detectDragGestures(
                        onDragStart = { pos ->
                            val rect = imageRectFor(canvasSize, bitmap)
                            var bestIndex = -1
                            var bestDistance = Float.MAX_VALUE
                            corners.forEachIndexed { index, corner ->
                                val point = Offset(
                                    rect.left + corner.x * rect.width,
                                    rect.top + corner.y * rect.height,
                                )
                                val distance = (point - pos).getDistance()
                                if (distance < bestDistance) {
                                    bestDistance = distance
                                    bestIndex = index
                                }
                            }
                            activeCorner = if (bestDistance <= 72.dp.toPx()) bestIndex else -1
                        },
                        onDragEnd = { activeCorner = -1 },
                        onDragCancel = { activeCorner = -1 },
                        onDrag = { change, dragAmount ->
                            val index = activeCorner
                            if (index >= 0) {
                                change.consume()
                                val rect = imageRectFor(canvasSize, bitmap)
                                if (rect.width > 0f && rect.height > 0f) {
                                    val current = corners[index]
                                    corners[index] = Offset(
                                        (current.x + dragAmount.x / rect.width).coerceIn(0f, 1f),
                                        (current.y + dragAmount.y / rect.height).coerceIn(0f, 1f),
                                    )
                                }
                            }
                        },
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val rect = imageRectFor(canvasSize, bitmap)
                if (rect.width <= 0f || rect.height <= 0f) return@Canvas

                drawImage(
                    image = image,
                    dstOffset = IntOffset(rect.left.roundToInt(), rect.top.roundToInt()),
                    dstSize = IntSize(rect.width.roundToInt(), rect.height.roundToInt()),
                )

                val pts = corners.map { corner ->
                    Offset(
                        rect.left + corner.x * rect.width,
                        rect.top + corner.y * rect.height,
                    )
                }

                val polygon = Path().apply {
                    moveTo(pts[0].x, pts[0].y)
                    lineTo(pts[1].x, pts[1].y)
                    lineTo(pts[2].x, pts[2].y)
                    lineTo(pts[3].x, pts[3].y)
                    close()
                }
                val scrim = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRect(Rect(0f, 0f, size.width, size.height))
                    moveTo(pts[0].x, pts[0].y)
                    lineTo(pts[1].x, pts[1].y)
                    lineTo(pts[2].x, pts[2].y)
                    lineTo(pts[3].x, pts[3].y)
                    close()
                }
                drawPath(scrim, Color.Black.copy(alpha = 0.55f))

                // 3x3 rule-of-thirds guide inside the crop quad.
                for (i in 1..2) {
                    val fraction = i / 3f
                    drawLine(
                        color = Color.White.copy(alpha = 0.32f),
                        start = lerp(pts[0], pts[1], fraction),
                        end = lerp(pts[3], pts[2], fraction),
                        strokeWidth = 1.dp.toPx(),
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.32f),
                        start = lerp(pts[0], pts[3], fraction),
                        end = lerp(pts[1], pts[2], fraction),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                drawPath(
                    path = polygon,
                    color = accent,
                    style = Stroke(width = 3.dp.toPx(), join = StrokeJoin.Round),
                )

                pts.forEachIndexed { index, point ->
                    val radius = if (index == activeCorner) 11.dp.toPx() else 9.dp.toPx()
                    drawCircle(
                        color = Color.White,
                        radius = radius + 3.dp.toPx(),
                        center = point,
                    )
                    drawCircle(
                        color = if (index == activeCorner) accentDark else accent,
                        radius = radius,
                        center = point,
                    )
                }
            }

            if (processing) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.Black.copy(alpha = 0.4f))
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = s.cropHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                val error = hintError
                if (error != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = error,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        enabled = !processing,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    ) {
                        Text(s.retake)
                    }
                    Button(
                        onClick = {
                            val area = polygonArea(corners)
                            if (area < 0.015f) {
                                hintError = s.cropTooSmall
                            } else {
                                hintError = null
                                onConfirm(corners.toList())
                            }
                        },
                        enabled = !processing,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentDark,
                            contentColor = if (mono) Color.Black else Color.White,
                        ),
                    ) {
                        if (processing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = if (mono) Color.Black else Color.White,
                                strokeWidth = 2.dp,
                            )
                            Spacer(Modifier.size(8.dp))
                            Text(s.cropping)
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.size(6.dp))
                            Text(s.confirmCrop)
                        }
                    }
                }
            }
        }
    }
}

private fun imageRectFor(size: IntSize, bitmap: Bitmap): Rect {
    if (size.width <= 0 || size.height <= 0 || bitmap.width <= 0 || bitmap.height <= 0) {
        return Rect.Zero
    }
    val canvasWidth = size.width.toFloat()
    val canvasHeight = size.height.toFloat()
    val scale = min(canvasWidth / bitmap.width, canvasHeight / bitmap.height)
    val drawWidth = bitmap.width * scale
    val drawHeight = bitmap.height * scale
    val left = (canvasWidth - drawWidth) / 2f
    val top = (canvasHeight - drawHeight) / 2f
    return Rect(left, top, left + drawWidth, top + drawHeight)
}

private fun polygonArea(points: List<Offset>): Float {
    if (points.size < 3) return 0f
    var sum = 0f
    for (i in points.indices) {
        val a = points[i]
        val b = points[(i + 1) % points.size]
        sum += a.x * b.y - b.x * a.y
    }
    return abs(sum) / 2f
}
