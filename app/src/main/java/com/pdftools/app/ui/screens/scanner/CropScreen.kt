package com.pdftools.app.ui.screens.scanner

import android.graphics.Bitmap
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun CropScreen(
    bitmap: Bitmap,
    scanMode: ScanMode,
    onScanModeChange: (ScanMode) -> Unit,
    onAccept: (Bitmap) -> Unit,
    onRetake: () -> Unit
) {
    var imageSize  by remember { mutableStateOf(Size.Zero) }
    var topLeft    by remember { mutableStateOf(Offset(0f, 0f)) }
    var bottomRight by remember { mutableStateOf(Offset(1f, 1f)) }
    var initialized by remember { mutableStateOf(false) }

    // Initialize crop rect to full image
    LaunchedEffect(imageSize) {
        if (imageSize != Size.Zero && !initialized) {
            topLeft     = Offset(imageSize.width * 0.05f, imageSize.height * 0.05f)
            bottomRight = Offset(imageSize.width * 0.95f, imageSize.height * 0.95f)
            initialized = true
        }
    }

    // Preview of current processed image
    val previewBitmap = remember(scanMode) {
        when (scanMode) {
            ScanMode.COLOR      -> bitmap
            ScanMode.GRAYSCALE  -> applyGrayscale(bitmap)
            ScanMode.BLACK_WHITE -> applyBlackAndWhite(bitmap)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Image
        Image(
            bitmap           = previewBitmap.asImageBitmap(),
            contentDescription = null,
            modifier         = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    imageSize = Size(
                        coords.size.width.toFloat(),
                        coords.size.height.toFloat()
                    )
                },
            contentScale = ContentScale.Fit
        )

        // Crop overlay canvas
        if (imageSize != Size.Zero) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Dark overlay outside crop rect
                val cropRect = Rect(topLeft, bottomRight)

                // Top
                drawRect(
                    color  = Color.Black.copy(0.6f),
                    topLeft = Offset.Zero,
                    size   = Size(size.width, cropRect.top)
                )
                // Bottom
                drawRect(
                    color   = Color.Black.copy(0.6f),
                    topLeft = Offset(0f, cropRect.bottom),
                    size    = Size(size.width, size.height - cropRect.bottom)
                )
                // Left
                drawRect(
                    color   = Color.Black.copy(0.6f),
                    topLeft = Offset(0f, cropRect.top),
                    size    = Size(cropRect.left, cropRect.height)
                )
                // Right
                drawRect(
                    color   = Color.Black.copy(0.6f),
                    topLeft = Offset(cropRect.right, cropRect.top),
                    size    = Size(size.width - cropRect.right, cropRect.height)
                )

                // Crop border
                drawRect(
                    color   = Color.White,
                    topLeft = topLeft,
                    size    = cropRect.size,
                    style   = Stroke(width = 2.dp.toPx())
                )

                // Grid lines (rule of thirds)
                val thirdW = cropRect.width  / 3f
                val thirdH = cropRect.height / 3f
                for (i in 1..2) {
                    drawLine(
                        color       = Color.White.copy(0.3f),
                        start       = Offset(cropRect.left + thirdW * i, cropRect.top),
                        end         = Offset(cropRect.left + thirdW * i, cropRect.bottom),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color       = Color.White.copy(0.3f),
                        start       = Offset(cropRect.left, cropRect.top + thirdH * i),
                        end         = Offset(cropRect.right, cropRect.top + thirdH * i),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Corner markers
                val cornerLen = 24.dp.toPx()
                val corners = listOf(
                    topLeft,
                    Offset(cropRect.right, cropRect.top),
                    Offset(cropRect.left,  cropRect.bottom),
                    Offset(cropRect.right, cropRect.bottom)
                )
                corners.forEach { corner ->
                    val isRight  = corner.x == cropRect.right
                    val isBottom = corner.y == cropRect.bottom
                    val xSign    = if (isRight) -1f else 1f
                    val ySign    = if (isBottom) -1f else 1f
                    // Horizontal arm
                    drawLine(
                        color       = Color(0xFF7C6FE0),
                        start       = corner,
                        end         = Offset(corner.x + xSign * cornerLen, corner.y),
                        strokeWidth = 4.dp.toPx()
                    )
                    // Vertical arm
                    drawLine(
                        color       = Color(0xFF7C6FE0),
                        start       = corner,
                        end         = Offset(corner.x, corner.y + ySign * cornerLen),
                        strokeWidth = 4.dp.toPx()
                    )
                }
            }

            // Draggable corner handles
            val handleSize = 44.dp
            val handles = listOf(
                Pair(topLeft, "TL"),
                Pair(Offset(bottomRight.x, topLeft.y), "TR"),
                Pair(Offset(topLeft.x, bottomRight.y), "BL"),
                Pair(bottomRight, "BR")
            )

            handles.forEach { (pos, id) ->
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (pos.x - 22.dp.toPx()).roundToInt(),
                                (pos.y - 22.dp.toPx()).roundToInt()
                            )
                        }
                        .size(handleSize)
                        .pointerInput(id) {
                            detectDragGestures { _, drag ->
                                when (id) {
                                    "TL" -> {
                                        topLeft = Offset(
                                            (topLeft.x + drag.x)
                                                .coerceIn(0f, bottomRight.x - 80f),
                                            (topLeft.y + drag.y)
                                                .coerceIn(0f, bottomRight.y - 80f)
                                        )
                                    }
                                    "TR" -> {
                                        bottomRight = Offset(
                                            (bottomRight.x + drag.x)
                                                .coerceIn(topLeft.x + 80f, imageSize.width),
                                            bottomRight.y
                                        )
                                        topLeft = Offset(
                                            topLeft.x,
                                            (topLeft.y + drag.y)
                                                .coerceIn(0f, bottomRight.y - 80f)
                                        )
                                    }
                                    "BL" -> {
                                        topLeft = Offset(
                                            (topLeft.x + drag.x)
                                                .coerceIn(0f, bottomRight.x - 80f),
                                            topLeft.y
                                        )
                                        bottomRight = Offset(
                                            bottomRight.x,
                                            (bottomRight.y + drag.y)
                                                .coerceIn(topLeft.y + 80f, imageSize.height)
                                        )
                                    }
                                    "BR" -> {
                                        bottomRight = Offset(
                                            (bottomRight.x + drag.x)
                                                .coerceIn(topLeft.x + 80f, imageSize.width),
                                            (bottomRight.y + drag.y)
                                                .coerceIn(topLeft.y + 80f, imageSize.height)
                                        )
                                    }
                                }
                            }
                        }
                )
            }
        }

        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(Color.Black.copy(0.5f))
                    .clickable { onRetake() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                "Adjust Crop",
                color      = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize   = 16.sp
            )
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(Color(0xFF52B788).copy(0.3f))
                    .border(1.5.dp, Color(0xFF52B788),
                        androidx.compose.foundation.shape.CircleShape)
                    .clickable {
                        val cropRect = Rect(topLeft, bottomRight)
                        val cropped  = cropBitmap(previewBitmap, cropRect, imageSize)
                        onAccept(cropped)
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color(0xFF52B788),
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Bottom filter bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(0.8f))
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement   = Arrangement.spacedBy(12.dp),
            horizontalAlignment   = Alignment.CenterHorizontally
        ) {
            Text(
                "Filter",
                color    = Color.White.copy(0.5f),
                fontSize = 11.sp
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                FilterOption(
                    label    = "Color",
                    selected = scanMode == ScanMode.COLOR,
                    color    = Color(0xFF52B788),
                    preview  = bitmap
                ) { onScanModeChange(ScanMode.COLOR) }

                FilterOption(
                    label    = "Grayscale",
                    selected = scanMode == ScanMode.GRAYSCALE,
                    color    = Color(0xFF888888),
                    preview  = applyGrayscale(bitmap)
                ) { onScanModeChange(ScanMode.GRAYSCALE) }

                FilterOption(
                    label    = "B&W",
                    selected = scanMode == ScanMode.BLACK_WHITE,
                    color    = Color.White,
                    preview  = applyBlackAndWhite(bitmap)
                ) { onScanModeChange(ScanMode.BLACK_WHITE) }
            }

            // Accept button
            Button(
                onClick = {
                    val cropRect = if (imageSize != Size.Zero)
                        Rect(topLeft, bottomRight) else null
                    val cropped  = if (cropRect != null)
                        cropBitmap(previewBitmap, cropRect, imageSize)
                    else previewBitmap
                    onAccept(cropped)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape  = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7C6FE0)
                )
            ) {
                Icon(Icons.Filled.Check, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Use This Page", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun FilterOption(
    label: String,
    selected: Boolean,
    color: Color,
    preview: Bitmap,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(
                    2.dp,
                    if (selected) color else Color.Transparent,
                    RoundedCornerShape(10.dp)
                )
        ) {
            Image(
                bitmap             = preview.asImageBitmap(),
                contentDescription = null,
                modifier           = Modifier.fillMaxSize(),
                contentScale       = ContentScale.Crop
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(color)
                        .align(Alignment.TopEnd)
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Check,
                        null,
                        modifier = Modifier.size(12.dp),
                        tint     = Color.White
                    )
                }
            }
        }
        Text(
            label,
            color      = if (selected) color else Color.White.copy(0.6f),
            fontSize   = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

// Crop bitmap to the given rectangle
fun cropBitmap(
    bitmap: Bitmap,
    cropRect: Rect,
    displaySize: Size
): Bitmap {
    if (displaySize == Size.Zero) return bitmap
    val scaleX = bitmap.width  / displaySize.width
    val scaleY = bitmap.height / displaySize.height

    val left   = (cropRect.left   * scaleX).roundToInt().coerceIn(0, bitmap.width)
    val top    = (cropRect.top    * scaleY).roundToInt().coerceIn(0, bitmap.height)
    val right  = (cropRect.right  * scaleX).roundToInt().coerceIn(left, bitmap.width)
    val bottom = (cropRect.bottom * scaleY).roundToInt().coerceIn(top, bitmap.height)

    val w = (right  - left).coerceAtLeast(1)
    val h = (bottom - top ).coerceAtLeast(1)
    return Bitmap.createBitmap(bitmap, left, top, w, h)
}