package com.pdftools.app.ui.screens.pdfviewer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerScreen(
    navController: NavController,
    filePath: String
) {
    val context     = LocalContext.current
    var pages       by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var isLoading   by remember { mutableStateOf(true) }
    var error       by remember { mutableStateOf<String?>(null) }
    var scale       by remember { mutableStateOf(1f) }
    var offsetX     by remember { mutableStateOf(0f) }
    var offsetY     by remember { mutableStateOf(0f) }
    val listState   = rememberLazyListState()
    val totalPages  = pages.size
    var currentPage by remember { mutableStateOf(0) }

    LaunchedEffect(listState.firstVisibleItemIndex) {
        currentPage = listState.firstVisibleItemIndex
    }

    LaunchedEffect(filePath) {
        try {
            pages     = renderPdfPages(context, filePath)
            isLoading = false
        } catch (e: Exception) {
            error     = e.message ?: "Cannot open PDF"
            isLoading = false
        }
    }

    // Reset offset when scale goes back to 1
    LaunchedEffect(scale) {
        if (scale <= 1f) {
            offsetX = 0f
            offsetY = 0f
        }
    }

    Scaffold(
        containerColor = Color(0xFF0A0A0F),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1A1A24)
                ),
                title = {
                    Column {
                        Text(
                            text = filePath.substringAfterLast("/"),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                        if (totalPages > 0) {
                            Text(
                                text = "Page ${currentPage + 1} of $totalPages",
                                color = Color(0xFF7C6FE0),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    if (scale != 1f) {
                        IconButton(onClick = {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                        }) {
                            Icon(
                                Icons.Filled.ZoomOutMap,
                                contentDescription = "Reset",
                                tint = Color(0xFF52B788)
                            )
                        }
                    }
                    IconButton(onClick = {
                        scale = (scale + 0.5f).coerceAtMost(5f)
                    }) {
                        Icon(
                            Icons.Filled.ZoomIn,
                            contentDescription = "Zoom In",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = {
                        scale = (scale - 0.5f).coerceAtLeast(1f)
                        if (scale == 1f) {
                            offsetX = 0f
                            offsetY = 0f
                        }
                    }) {
                        Icon(
                            Icons.Filled.ZoomOut,
                            contentDescription = "Zoom Out",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { shareFile(context, filePath) }) {
                        Icon(
                            Icons.Filled.Share,
                            contentDescription = "Share",
                            tint = Color(0xFF7C6FE0)
                        )
                    }
                }
            )
        }
    ) { padding ->
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .background(Color(0xFF0A0A0F)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF7C6FE0),
                            modifier = Modifier.size(56.dp),
                            strokeWidth = 4.dp
                        )
                        Text(
                            "Rendering PDF...",
                            color = Color.White.copy(0.6f),
                            fontSize = 15.sp
                        )
                    }
                }
            }

            error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .background(Color(0xFF0A0A0F)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color(0xFFE63946).copy(0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                modifier = Modifier.size(44.dp),
                                tint = Color(0xFFE63946)
                            )
                        }
                        Text(
                            "Cannot Open PDF",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            error ?: "Unknown error",
                            color = Color.White.copy(0.5f),
                            fontSize = 13.sp
                        )
                        Button(
                            onClick = { openWithExternalApp(context, filePath) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF7C6FE0)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(Icons.Filled.OpenInNew, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Open with another app", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { shareFile(context, filePath) },
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp, Color(0xFF7C6FE0)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(
                                Icons.Filled.Share, null,
                                tint = Color(0xFF7C6FE0)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Share PDF", color = Color(0xFF7C6FE0))
                        }
                    }
                }
            }

            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .background(Color(0xFF0A0A0F))
                        // ── Single pointerInput handles BOTH
                        //    pinch-zoom AND pan drag ──
                        .pointerInput(Unit) {
                            detectTransformGestures(
                                panZoomLock = false
                            ) { _, pan, zoom, _ ->
                                // Update scale
                                val newScale = (scale * zoom).coerceIn(1f, 5f)
                                scale = newScale

                                // Only allow panning when zoomed in
                                if (newScale > 1f) {
                                    offsetX += pan.x
                                    offsetY += pan.y

                                    // Clamp offsets so user can't
                                    // drag content fully off screen
                                    val maxX = (newScale - 1f) * 800f
                                    val maxY = (newScale - 1f) * 400f
                                    offsetX = offsetX.coerceIn(-maxX, maxX)
                                    offsetY = offsetY.coerceIn(-maxY, maxY)
                                } else {
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            }
                        }
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX          = scale,
                                scaleY          = scale,
                                translationX    = offsetX,
                                translationY    = offsetY,
                                transformOrigin = TransformOrigin(0.5f, 0f)
                            ),
                        contentPadding = PaddingValues(
                            horizontal = 8.dp,
                            vertical   = 12.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        // Disable LazyColumn scroll when zoomed
                        // so drag gesture pans instead of scrolls
                        userScrollEnabled = scale <= 1f
                    ) {
                        itemsIndexed(pages) { index, bitmap ->
                            Card(
                                modifier  = Modifier.fillMaxWidth(),
                                shape     = RoundedCornerShape(6.dp),
                                elevation = CardDefaults.cardElevation(6.dp),
                                colors    = CardDefaults.cardColors(
                                    containerColor = Color.White
                                )
                            ) {
                                Box {
                                    Image(
                                        bitmap            = bitmap.asImageBitmap(),
                                        contentDescription = "Page ${index + 1}",
                                        modifier          = Modifier.fillMaxWidth(),
                                        contentScale      = ContentScale.FillWidth
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(8.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.Black.copy(0.6f)
                                    ) {
                                        Text(
                                            text     = "${index + 1} / $totalPages",
                                            modifier = Modifier.padding(
                                                horizontal = 10.dp,
                                                vertical   = 5.dp
                                            ),
                                            color        = Color.White,
                                            fontSize     = 11.sp,
                                            fontWeight   = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        item { Spacer(Modifier.height(24.dp)) }
                    }

                    // ── Page indicator pill ──
                    if (totalPages > 1) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Black.copy(0.65f)
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 14.dp,
                                    vertical   = 7.dp
                                ),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment     = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.Description, null,
                                    tint     = Color(0xFF7C6FE0),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    "Page ${currentPage + 1} of $totalPages",
                                    color      = Color.White,
                                    fontSize   = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // ── Zoom % + reset hint ──
                    if (scale > 1f) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 16.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF1A1A24).copy(0.92f)
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 16.dp,
                                    vertical   = 8.dp
                                ),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment     = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.ZoomIn, null,
                                    tint     = Color(0xFF7C6FE0),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    "${(scale * 100).toInt()}%",
                                    color      = Color(0xFF7C6FE0),
                                    fontSize   = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    "· Pinch or drag to pan",
                                    color    = Color.White.copy(0.4f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // ── Hint when at normal zoom ──
                    if (scale == 1f && totalPages > 1) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 16.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Black.copy(0.5f)
                        ) {
                            Text(
                                "Scroll ↕ to flip pages · Pinch to zoom",
                                modifier = Modifier.padding(
                                    horizontal = 14.dp,
                                    vertical   = 7.dp
                                ),
                                color    = Color.White.copy(0.5f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

suspend fun renderPdfPages(
    context: Context,
    filePath: String
): List<Bitmap> = withContext(Dispatchers.IO) {
    val bitmaps = mutableListOf<Bitmap>()
    val file = File(filePath)
    if (!file.exists()) throw Exception("File not found:\n$filePath")

    val fd = ParcelFileDescriptor.open(
        file,
        ParcelFileDescriptor.MODE_READ_ONLY
    )
    val renderer = PdfRenderer(fd)

    for (i in 0 until renderer.pageCount) {
        val page         = renderer.openPage(i)
        val scale        = 2f
        val bitmapWidth  = (page.width  * scale).toInt()
        val bitmapHeight = (page.height * scale).toInt()

        val bitmap = Bitmap.createBitmap(
            bitmapWidth, bitmapHeight,
            Bitmap.Config.ARGB_8888
        )
        bitmap.eraseColor(android.graphics.Color.WHITE)
        page.render(
            bitmap, null, null,
            PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
        )
        page.close()
        bitmaps.add(bitmap)
    }

    renderer.close()
    fd.close()
    bitmaps
}

fun shareFile(context: Context, filePath: String) {
    try {
        val file = File(filePath)
        if (!file.exists()) return
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context, "${context.packageName}.provider", file
        )
        val intent = android.content.Intent(
            android.content.Intent.ACTION_SEND
        ).apply {
            type = "application/pdf"
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            android.content.Intent.createChooser(intent, "Share PDF via")
        )
    } catch (e: Exception) { e.printStackTrace() }
}

fun openWithExternalApp(context: Context, filePath: String) {
    try {
        val file = File(filePath)
        if (!file.exists()) return
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context, "${context.packageName}.provider", file
        )
        val intent = android.content.Intent(
            android.content.Intent.ACTION_VIEW
        ).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    } catch (e: Exception) { e.printStackTrace() }
}