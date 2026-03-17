package com.pdftools.app.ui.screens.scanner

import android.Manifest
import android.app.Activity
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.pdftools.app.navigation.NavRoutes
import com.pdftools.app.ui.components.BannerAd
import com.pdftools.app.utils.InterstitialAdManager
import com.pdftools.app.viewmodel.ScannerViewModel

enum class ScannerState {
    IDLE,       // home screen
    CAMERA,     // shooting
    CROP,       // cropping captured image
    REVIEW      // reviewing all pages
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    navController: NavController,
    viewModel: ScannerViewModel = viewModel()
) {
    val uiState         by viewModel.uiState.collectAsStateWithLifecycle()
    val context         = LocalContext.current
    val activity        = context as Activity
    var state           by remember { mutableStateOf(ScannerState.IDLE) }
    var fileName        by remember { mutableStateOf("ScannedDocument") }
    var showNameDialog  by remember { mutableStateOf(false) }
    val captureController = remember { CaptureController() }
    var scanMode        by remember { mutableStateOf(ScanMode.COLOR) }
    var scanOrientation by remember { mutableStateOf(ScanOrientation.PORTRAIT) }
    var flashEnabled    by remember { mutableStateOf(false) }
    var showGrid        by remember { mutableStateOf(false) }
    var capturedBitmap  by remember { mutableStateOf<Bitmap?>(null) }
    var fullPreview     by remember { mutableStateOf<Bitmap?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) state = ScannerState.CAMERA
    }

    // Full image preview dialog
    fullPreview?.let { bmp ->
        Dialog(
            onDismissRequest = { fullPreview = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable { fullPreview = null }
            ) {
                Image(
                    bitmap             = bmp.asImageBitmap(),
                    contentDescription = null,
                    modifier           = Modifier.fillMaxSize(),
                    contentScale       = ContentScale.Fit
                )
                IconButton(
                    onClick  = { fullPreview = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(8.dp)
                ) {
                    Icon(Icons.Filled.Close, null, tint = Color.White)
                }
            }
        }
    }

    // Success dialog
    if (uiState.isSuccess) {
        AlertDialog(
            onDismissRequest = { viewModel.resetSuccess() },
            containerColor   = Color(0xFF1A1A24),
            title = {
                Text(
                    "PDF Created! 🎉",
                    color      = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "${uiState.scannedPages.size} page(s) saved",
                        color = Color.White.copy(0.7f)
                    )
                    Text(
                        "$fileName.pdf",
                        color      = Color(0xFF7C6FE0),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val path = uiState.outputFilePath
                        InterstitialAdManager.showAd(activity) {
                            viewModel.resetSuccess()
                            viewModel.clearAll()
                            state = ScannerState.IDLE
                            if (path != null)
                                navController.navigate(NavRoutes.pdfViewer(path))
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7C6FE0)
                    )
                ) { Text("View PDF →") }
            },
            dismissButton = {
                TextButton(onClick = {
                    InterstitialAdManager.showAd(activity) {
                        viewModel.resetSuccess()
                        viewModel.clearAll()
                        state = ScannerState.IDLE
                    }
                }) { Text("Done", color = Color.White.copy(0.6f)) }
            }
        )
    }

    // File name dialog
    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor   = Color(0xFF1A1A24),
            title = {
                Text(
                    "Save PDF As",
                    color      = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                OutlinedTextField(
                    value         = fileName,
                    onValueChange = { fileName = it },
                    label         = { Text("File name") },
                    singleLine    = true,
                    leadingIcon   = {
                        Icon(Icons.Filled.PictureAsPdf, null,
                            tint = Color(0xFF7C6FE0))
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Color(0xFF7C6FE0),
                        unfocusedBorderColor = Color(0xFF3A3A50),
                        focusedTextColor     = Color.White,
                        unfocusedTextColor   = Color.White,
                        focusedLabelColor    = Color(0xFF7C6FE0),
                        unfocusedLabelColor  = Color.White.copy(0.5f),
                        cursorColor          = Color(0xFF7C6FE0)
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNameDialog = false
                        viewModel.convertToPdf(context, fileName)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7C6FE0)
                    )
                ) { Text("Save PDF") }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text("Cancel", color = Color.White.copy(0.6f))
                }
            }
        )
    }

    // ── CROP SCREEN ──
    capturedBitmap?.let { bmp ->
        if (state == ScannerState.CROP) {
            CropScreen(
                bitmap          = bmp,
                scanMode        = scanMode,
                onScanModeChange = { scanMode = it },
                onAccept = { cropped ->
                    viewModel.addScannedPage(cropped)
                    capturedBitmap = null
                    state = ScannerState.CAMERA // go back to camera for next shot
                },
                onRetake = {
                    capturedBitmap = null
                    state = ScannerState.CAMERA
                }
            )
            return@ScannerScreen
        }
    }

    // ── CAMERA SCREEN ──
    if (state == ScannerState.CAMERA) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            CameraPreview(
                modifier = Modifier.fillMaxSize(),
                onImageCaptured = { bitmap ->
                    capturedBitmap = bitmap
                    state = ScannerState.CROP
                },
                captureController  = captureController,
                flashEnabled       = flashEnabled,
                scanMode           = scanMode,
                scanOrientation    = scanOrientation
            )

            // Grid overlay
            if (showGrid) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width; val h = size.height
                    val gc = Color.White.copy(0.3f)
                    drawLine(gc, androidx.compose.ui.geometry.Offset(w/3,0f),
                        androidx.compose.ui.geometry.Offset(w/3,h), 1.dp.toPx())
                    drawLine(gc, androidx.compose.ui.geometry.Offset(2*w/3,0f),
                        androidx.compose.ui.geometry.Offset(2*w/3,h), 1.dp.toPx())
                    drawLine(gc, androidx.compose.ui.geometry.Offset(0f,h/3),
                        androidx.compose.ui.geometry.Offset(w,h/3), 1.dp.toPx())
                    drawLine(gc, androidx.compose.ui.geometry.Offset(0f,2*h/3),
                        androidx.compose.ui.geometry.Offset(w,2*h/3), 1.dp.toPx())
                }
            }

            // Document frame guide
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.85f)
                    .fillMaxHeight(0.75f)
                    .border(
                        BorderStroke(1.5.dp, Color.White.copy(0.35f)),
                        RoundedCornerShape(4.dp)
                    )
            )

            // ── TOP BAR ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                CamIconBtn(Icons.Filled.ArrowBack) {
                    state = if (uiState.scannedPages.isEmpty())
                        ScannerState.IDLE else ScannerState.REVIEW
                }

                // Page count badge
                if (uiState.scannedPages.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF7C6FE0)
                    ) {
                        Text(
                            "${uiState.scannedPages.size} page(s)",
                            modifier = Modifier.padding(
                                horizontal = 14.dp, vertical = 7.dp
                            ),
                            color      = Color.White,
                            fontSize   = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Black.copy(0.5f)
                    ) {
                        Text(
                            "Align document in frame",
                            modifier = Modifier.padding(
                                horizontal = 12.dp, vertical = 6.dp
                            ),
                            color    = Color.White.copy(0.7f),
                            fontSize = 12.sp
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CamIconBtn(
                        icon = if (flashEnabled)
                            Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                        tint = if (flashEnabled) Color(0xFFFFD60A) else Color.White
                    ) { flashEnabled = !flashEnabled }
                    CamIconBtn(
                        icon = Icons.Filled.GridOn,
                        tint = if (showGrid) Color(0xFF00B4D8) else Color.White
                    ) { showGrid = !showGrid }
                }
            }

            // ── BOTTOM PANEL ──
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(0.85f))
                    .navigationBarsPadding()
                    .padding(top = 12.dp, bottom = 20.dp, start = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Scan mode chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple(ScanMode.COLOR,       "🎨 Color",     Color(0xFF52B788)),
                        Triple(ScanMode.GRAYSCALE,   "🔲 Grayscale", Color(0xFF888888)),
                        Triple(ScanMode.BLACK_WHITE, "⚫ B&W",       Color(0xFFDDDDDD))
                    ).forEach { (mode, label, color) ->
                        val selected = scanMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) color.copy(0.25f)
                                    else Color.White.copy(0.08f)
                                )
                                .border(
                                    1.5.dp,
                                    if (selected) color else Color.Transparent,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { scanMode = mode }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                color      = if (selected) color else Color.White.copy(0.5f),
                                fontSize   = 12.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold
                                else FontWeight.Normal
                            )
                        }
                    }
                }

                // Main controls row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    // Orientation toggle
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable {
                            scanOrientation =
                                if (scanOrientation == ScanOrientation.PORTRAIT)
                                    ScanOrientation.LANDSCAPE
                                else ScanOrientation.PORTRAIT
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (scanOrientation == ScanOrientation.PORTRAIT)
                                    Icons.Filled.StayCurrentPortrait
                                else Icons.Filled.StayCurrentLandscape,
                                null,
                                tint     = Color(0xFF00B4D8),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            if (scanOrientation == ScanOrientation.PORTRAIT)
                                "Portrait" else "Landscape",
                            color    = Color(0xFF00B4D8),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Shutter button
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { captureController.takePicture() },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .border(4.dp, Color(0xFF222222), CircleShape)
                                .background(Color.White)
                        )
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(
                                    when (scanMode) {
                                        ScanMode.COLOR       -> Color(0xFF52B788)
                                        ScanMode.GRAYSCALE   -> Color(0xFF888888)
                                        ScanMode.BLACK_WHITE -> Color(0xFF222222)
                                    }
                                )
                        )
                    }

                    // Review / Done button
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable {
                            if (uiState.scannedPages.isNotEmpty())
                                state = ScannerState.REVIEW
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (uiState.scannedPages.isNotEmpty())
                                        Color(0xFF7C6FE0).copy(0.3f)
                                    else Color.White.copy(0.1f)
                                )
                                .border(
                                    1.dp,
                                    if (uiState.scannedPages.isNotEmpty())
                                        Color(0xFF7C6FE0) else Color.Transparent,
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (uiState.scannedPages.isNotEmpty()) {
                                // Show last page thumbnail
                                Image(
                                    bitmap             = uiState.scannedPages.last()
                                        .asImageBitmap(),
                                    contentDescription = null,
                                    modifier           = Modifier.fillMaxSize().clip(
                                        RoundedCornerShape(12.dp)),
                                    contentScale       = ContentScale.Crop
                                )
                                // Count badge
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(2.dp),
                                    shape = CircleShape,
                                    color = Color(0xFF7C6FE0)
                                ) {
                                    Text(
                                        "${uiState.scannedPages.size}",
                                        modifier = Modifier.padding(
                                            horizontal = 4.dp, vertical = 1.dp
                                        ),
                                        color    = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            } else {
                                Icon(
                                    Icons.Filled.PhotoLibrary, null,
                                    tint     = Color.White.copy(0.3f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Text(
                            if (uiState.scannedPages.isEmpty()) "Review"
                            else "Done (${uiState.scannedPages.size})",
                            color    = if (uiState.scannedPages.isNotEmpty())
                                Color(0xFF7C6FE0) else Color.White.copy(0.4f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
        return@ScannerScreen
    }

    // ── REVIEW SCREEN ──
    if (state == ScannerState.REVIEW && uiState.scannedPages.isNotEmpty()) {
        Scaffold(
            containerColor = Color(0xFF0F0F14),
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF0F0F14)
                    ),
                    title = {
                        Column {
                            Text(
                                "Review Pages",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize   = 20.sp,
                                color      = Color.White
                            )
                            Text(
                                "${uiState.scannedPages.size} page(s) ready",
                                fontSize = 12.sp,
                                color    = Color.White.copy(0.4f)
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { state = ScannerState.CAMERA }) {
                            Icon(Icons.Filled.ArrowBack, null, tint = Color.White)
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            viewModel.clearAll()
                            state = ScannerState.IDLE
                        }) {
                            Icon(
                                Icons.Filled.DeleteSweep, null,
                                tint = Color(0xFFE63946)
                            )
                        }
                    }
                )
            },
            bottomBar = { BannerAd() }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Pages grid
                val pages = uiState.scannedPages
                val chunked = pages.chunked(3)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chunked.forEachIndexed { rowIdx, row ->
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEachIndexed { colIdx, bmp ->
                                val pageIdx = rowIdx * 3 + colIdx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(0.7f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { fullPreview = bmp }
                                ) {
                                    Image(
                                        bitmap             = bmp.asImageBitmap(),
                                        contentDescription = null,
                                        modifier           = Modifier.fillMaxSize(),
                                        contentScale       = ContentScale.Crop
                                    )
                                    // Gradient
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .align(Alignment.BottomCenter)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color.Transparent,
                                                        Color.Black.copy(0.75f)
                                                    )
                                                )
                                            )
                                    )
                                    Text(
                                        "Pg ${pageIdx + 1}",
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(6.dp),
                                        color      = Color.White,
                                        fontSize   = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    // Delete
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFE63946).copy(0.9f))
                                            .clickable { viewModel.removePage(pageIdx) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Close, null,
                                            tint     = Color.White,
                                            modifier = Modifier.size(14.dp))
                                    }
                                    // Zoom hint
                                    Icon(
                                        Icons.Filled.ZoomIn, null,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(6.dp)
                                            .size(14.dp),
                                        tint = Color.White.copy(0.6f)
                                    )
                                }
                            }
                            // Fill empty spots
                            repeat(3 - row.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Action buttons
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { state = ScannerState.CAMERA },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape  = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFF7C6FE0).copy(0.5f))
                    ) {
                        Icon(
                            Icons.Filled.AddAPhoto, null,
                            tint     = Color(0xFF7C6FE0),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Scan More",
                            color      = Color(0xFF7C6FE0),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Button(
                        onClick  = { showNameDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        enabled = !uiState.isConverting,
                        shape   = RoundedCornerShape(14.dp),
                        colors  = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF7C6FE0)
                        )
                    ) {
                        if (uiState.isConverting) {
                            CircularProgressIndicator(
                                Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color       = Color.White
                            )
                        } else {
                            Icon(
                                Icons.Filled.PictureAsPdf, null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Save PDF", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
        return@ScannerScreen
    }

    // ── IDLE / HOME SCREEN ──
    Scaffold(
        containerColor = Color(0xFF0F0F14),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F0F14)
                ),
                title = {
                    Column {
                        Text(
                            "PDF Scanner",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize   = 22.sp,
                            color      = Color.White
                        )
                        Text(
                            "Scan, crop and convert to PDF",
                            fontSize = 12.sp,
                            color    = Color.White.copy(0.4f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, null, tint = Color.White)
                    }
                }
            )
        },
        bottomBar = { BannerAd() }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement   = Arrangement.spacedBy(16.dp),
            horizontalAlignment   = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(0.3f))

            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF6B0E15), Color(0xFFE63946))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.DocumentScanner, null,
                    tint     = Color.White,
                    modifier = Modifier.size(56.dp)
                )
            }

            Text(
                "Smart Scanner",
                color      = Color.White,
                fontSize   = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                "Take multiple shots without stopping.\nCrop each page manually.\nPick Color, B&W or Grayscale filter.",
                color     = Color.White.copy(0.5f),
                fontSize  = 14.sp,
                lineHeight = 21.sp,
                textAlign  = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            // Feature grid
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FeatureBadge("📸 Continuous Shoot",  Color(0xFF7C6FE0), Modifier.weight(1f))
                    FeatureBadge("✂️ Manual Crop",       Color(0xFF00B4D8), Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FeatureBadge("🎨 Color / B&W / Gray", Color(0xFF52B788), Modifier.weight(1f))
                    FeatureBadge("📐 Portrait & Landscape", Color(0xFFE9C46A), Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FeatureBadge("⚡ Flash Support",    Color(0xFFFFD60A), Modifier.weight(1f))
                    FeatureBadge("📄 Multi-page PDF",   Color(0xFFE63946), Modifier.weight(1f))
                }
            }

            Spacer(Modifier.weight(0.3f))

            Button(
                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape  = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE63946)
                )
            ) {
                Icon(Icons.Filled.CameraAlt, null, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(10.dp))
                Text("Start Scanning", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun FeatureBadge(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(0.12f))
            .border(1.dp, color.copy(0.25f), RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color      = color,
            fontSize   = 12.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign  = TextAlign.Center
        )
    }


}

@Composable
fun CamIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(0.5f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint     = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}