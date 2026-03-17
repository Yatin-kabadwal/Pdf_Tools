package com.pdftools.app.ui.screens.imagetopdf

import android.Manifest
import android.app.Activity
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.pdftools.app.navigation.NavRoutes
import com.pdftools.app.ui.components.BannerAd
import com.pdftools.app.utils.InterstitialAdManager
import com.pdftools.app.viewmodel.ImageToPdfViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageToPdfScreen(
    navController: NavController,
    viewModel: ImageToPdfViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as Activity
    var fileName by remember { mutableStateOf("MyDocument") }
    var showNameDialog by remember { mutableStateOf(false) }

    // ── Modern photo picker (Android 13+) — supports multi-select ──
    val modernPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 50)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) viewModel.addImages(uris)
    }

    // ── Legacy picker for older Android ──
    val legacyPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) viewModel.addImages(uris)
    }

    val legacyPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) legacyPicker.launch("image/*")
    }

    fun openPicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            modernPicker.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        } else {
            legacyPermission.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    // Success dialog
    if (uiState.isSuccess) {
        AlertDialog(
            onDismissRequest = { viewModel.resetSuccess() },
            containerColor = Color(0xFF1A1A24),
            title = {
                Text(
                    "PDF Created! 🎉",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "${uiState.selectedImages.size} image(s) converted",
                        color = Color.White.copy(0.7f)
                    )
                    Text(
                        "$fileName.pdf",
                        color = Color(0xFF7C6FE0),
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
                            if (path != null) {
                                navController.navigate(NavRoutes.pdfViewer(path))
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7C6FE0)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("View PDF →", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = {
                    InterstitialAdManager.showAd(activity) {
                        viewModel.resetSuccess()
                        viewModel.clearAll()
                    }
                }) { Text("Done", color = Color.White.copy(0.6f)) }
            }
        )
    }

    // File name dialog
    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor = Color(0xFF1A1A24),
            title = {
                Text(
                    "Save PDF As",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                OutlinedTextField(
                    value = fileName,
                    onValueChange = { fileName = it },
                    label = { Text("File name") },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            Icons.Filled.PictureAsPdf,
                            contentDescription = null,
                            tint = Color(0xFF7C6FE0)
                        )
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
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Convert to PDF", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text("Cancel", color = Color.White.copy(0.6f))
                }
            }
        )
    }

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
                            "Image to PDF",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            color = Color.White
                        )
                        Text(
                            "Select multiple photos at once",
                            fontSize = 12.sp,
                            color = Color.White.copy(0.4f)
                        )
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
                    if (uiState.selectedImages.isNotEmpty()) {
                        // Add more button in top bar
                        IconButton(onClick = { openPicker() }) {
                            Icon(
                                Icons.Filled.AddPhotoAlternate,
                                contentDescription = "Add more",
                                tint = Color(0xFF7C6FE0)
                            )
                        }
                        // Clear button
                        IconButton(onClick = { viewModel.clearAll() }) {
                            Icon(
                                Icons.Filled.DeleteSweep,
                                contentDescription = "Clear",
                                tint = Color(0xFFE63946)
                            )
                        }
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
        ) {
            // Error card
            uiState.errorMessage?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF3D1515)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Error,
                            contentDescription = null,
                            tint = Color(0xFFFFB3B3),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(error, color = Color(0xFFFFB3B3), fontSize = 13.sp)
                    }
                }
            }

            if (uiState.selectedImages.isEmpty()) {
                // ── EMPTY STATE ──
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(RoundedCornerShape(32.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFF4C3B9E),
                                            Color(0xFF7C6FE0)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.AddPhotoAlternate,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(56.dp)
                            )
                        }

                        Text(
                            "Select Photos",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Text(
                            "Pick one or multiple photos at once\nfrom your gallery — all converted\ninto a single PDF",
                            color = Color.White.copy(0.5f),
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )

                        // Feature badges
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InfoChip("📸 Multi-select", Color(0xFF7C6FE0))
                            InfoChip("📄 A4 Standard", Color(0xFF00B4D8))
                            InfoChip("🔁 Reorder", Color(0xFF52B788))
                        }

                        // Main pick button
                        Button(
                            onClick = { openPicker() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF7C6FE0)
                            )
                        ) {
                            Icon(
                                Icons.Filled.AddPhotoAlternate,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Pick Photos",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            } else {
                // ── IMAGES SELECTED ──

                // Counter header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF7C6FE0).copy(0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${uiState.selectedImages.size}",
                                color = Color(0xFF7C6FE0),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                        Text(
                            "photo(s) selected",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                    TextButton(
                        onClick = { openPicker() },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = Color(0xFF7C6FE0)
                        )
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Add More",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }

                // Images grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(uiState.selectedImages) { uri ->
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    1.dp,
                                    Color(0xFF7C6FE0).copy(0.3f),
                                    RoundedCornerShape(12.dp)
                                )
                        ) {
                            AsyncImage(
                                model = uri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            // Dark gradient overlay at top
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(36.dp)
                                    .align(Alignment.TopCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Black.copy(0.5f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            // Remove button
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE63946))
                                    .clickable { viewModel.removeImage(uri) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = "Remove",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    // Add more tile at end
                    item {
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF7C6FE0).copy(0.1f))
                                .border(
                                    BorderStroke(
                                        1.5.dp,
                                        Color(0xFF7C6FE0).copy(0.4f)
                                    ),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { openPicker() },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = Color(0xFF7C6FE0),
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    "Add More",
                                    color = Color(0xFF7C6FE0),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Bottom action buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.clearAll() },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFE63946).copy(0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFFE63946)
                        )
                    ) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Clear All",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = { showNameDialog = true },
                        modifier = Modifier
                            .weight(2f)
                            .height(52.dp),
                        enabled = !uiState.isConverting,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF7C6FE0)
                        )
                    ) {
                        if (uiState.isConverting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Converting...")
                        } else {
                            Icon(
                                Icons.Filled.PictureAsPdf,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Convert to PDF",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoChip(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = color.copy(0.13f),
        border = BorderStroke(1.dp, color.copy(0.25f))
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}