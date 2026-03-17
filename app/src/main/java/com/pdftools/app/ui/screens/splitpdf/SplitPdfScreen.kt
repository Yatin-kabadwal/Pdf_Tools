package com.pdftools.app.ui.screens.splitpdf

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.pdftools.app.navigation.NavRoutes
import com.pdftools.app.ui.components.BannerAd
import com.pdftools.app.utils.InterstitialAdManager
import com.pdftools.app.viewmodel.SplitPdfViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitPdfScreen(
    navController: NavController,
    viewModel: SplitPdfViewModel = viewModel()
) {
    val uiState        by viewModel.uiState.collectAsStateWithLifecycle()
    val context        = LocalContext.current
    val activity       = context as Activity
    var fileName       by remember { mutableStateOf("SplitDocument") }
    var showNameDialog by remember { mutableStateOf(false) }

    val pdfPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? -> uri?.let { viewModel.selectPdf(context, it) } }

    if (uiState.isSuccess) {
        AlertDialog(
            onDismissRequest = { viewModel.resetSuccess() },
            containerColor   = Color(0xFF1A1A24),
            title = {
                Text("PDF Split! 🎉", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Pages ${uiState.fromPage}–${uiState.toPage} extracted",
                        color = Color.White.copy(0.7f)
                    )
                    Text(
                        "$fileName.pdf",
                        color      = Color(0xFF00B4D8),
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
                            if (path != null)
                                navController.navigate(NavRoutes.pdfViewer(path))
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00B4D8)
                    )
                ) { Text("View PDF →") }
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

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor   = Color(0xFF1A1A24),
            title = {
                Text("Output File Name", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                OutlinedTextField(
                    value         = fileName,
                    onValueChange = { fileName = it },
                    label         = { Text("File name") },
                    singleLine    = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Color(0xFF00B4D8),
                        unfocusedBorderColor = Color(0xFF3A3A50),
                        focusedTextColor     = Color.White,
                        unfocusedTextColor   = Color.White,
                        focusedLabelColor    = Color(0xFF00B4D8),
                        unfocusedLabelColor  = Color.White.copy(0.5f),
                        cursorColor          = Color(0xFF00B4D8)
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNameDialog = false
                        viewModel.split(context, fileName)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00B4D8)
                    )
                ) { Text("Extract Pages") }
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
                            "Split PDF",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize   = 22.sp,
                            color      = Color.White
                        )
                        Text(
                            "Extract pages from a PDF file",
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Error card
            uiState.errorMessage?.let {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF3D1515)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Error, null,
                            tint     = Color(0xFFFFB3B3),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(it, color = Color(0xFFFFB3B3), fontSize = 13.sp)
                    }
                }
            }

            if (uiState.selectedPdfUri == null) {
                // ── EMPTY STATE ──
                Box(
                    modifier         = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .clip(RoundedCornerShape(30.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF003A47), Color(0xFF00B4D8))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.CallSplit, null,
                                tint     = Color.White,
                                modifier = Modifier.size(54.dp)
                            )
                        }

                        Text(
                            "Split PDF",
                            color      = Color.White,
                            fontSize   = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Text(
                            "Pick a PDF and choose which\npages to extract into a new file",
                            color     = Color.White.copy(0.5f),
                            fontSize  = 14.sp,
                            lineHeight = 21.sp,
                            textAlign  = TextAlign.Center
                        )

                        // How it works
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF1A1A24))
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    "How it works",
                                    color      = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize   = 14.sp
                                )
                                HowItWorksStep("1", "Pick your PDF file", Color(0xFF00B4D8))
                                HowItWorksStep("2", "Set the page range (e.g. page 1 to 3)", Color(0xFF00B4D8))
                                HowItWorksStep("3", "Tap Extract — get a new smaller PDF", Color(0xFF00B4D8))
                            }
                        }

                        Button(
                            onClick  = { pdfPicker.launch("application/pdf") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp),
                            shape  = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00B4D8)
                            )
                        ) {
                            Icon(Icons.Filled.FolderOpen, null,
                                modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Pick PDF File",
                                fontSize   = 17.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            } else {
                // ── PDF SELECTED ──

                // File info card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1A1A24))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(Color(0xFF00B4D8).copy(0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.PictureAsPdf, null,
                            tint     = Color(0xFF00B4D8),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            uiState.selectedPdfName,
                            color      = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize   = 14.sp,
                            maxLines   = 1
                        )
                        Text(
                            "${uiState.totalPages} pages total",
                            color    = Color(0xFF00B4D8),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    IconButton(onClick = { viewModel.clearAll() }) {
                        Icon(
                            Icons.Filled.Close, null,
                            tint = Color(0xFFE63946)
                        )
                    }
                }

                // ── Visual page range selector ──
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF1A1A24))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        Text(
                            "Select Pages to Extract",
                            color      = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize   = 16.sp
                        )

                        // Visual from → to display
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            PageNumberBox(
                                label    = "From",
                                value    = uiState.fromPage,
                                maxValue = uiState.totalPages,
                                color    = Color(0xFF00B4D8),
                                onIncrease = {
                                    val cur = uiState.fromPage.toIntOrNull() ?: 1
                                    if (cur < (uiState.toPage.toIntOrNull() ?: uiState.totalPages))
                                        viewModel.setFromPage("${cur + 1}")
                                },
                                onDecrease = {
                                    val cur = uiState.fromPage.toIntOrNull() ?: 1
                                    if (cur > 1) viewModel.setFromPage("${cur - 1}")
                                }
                            )

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            ) {
                                Icon(
                                    Icons.Filled.ArrowForward, null,
                                    tint     = Color(0xFF00B4D8),
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    "to",
                                    color    = Color.White.copy(0.4f),
                                    fontSize = 12.sp
                                )
                            }

                            PageNumberBox(
                                label    = "To",
                                value    = uiState.toPage,
                                maxValue = uiState.totalPages,
                                color    = Color(0xFF7C6FE0),
                                onIncrease = {
                                    val cur = uiState.toPage.toIntOrNull() ?: uiState.totalPages
                                    if (cur < uiState.totalPages)
                                        viewModel.setToPage("${cur + 1}")
                                },
                                onDecrease = {
                                    val cur = uiState.toPage.toIntOrNull() ?: uiState.totalPages
                                    if (cur > (uiState.fromPage.toIntOrNull() ?: 1))
                                        viewModel.setToPage("${cur - 1}")
                                }
                            )
                        }

                        // Page count info
                        val from  = uiState.fromPage.toIntOrNull() ?: 1
                        val to    = uiState.toPage.toIntOrNull()   ?: uiState.totalPages
                        val count = (to - from + 1).coerceAtLeast(0)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF00B4D8).copy(0.1f))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Extracting $count page(s) " +
                                        "(out of ${uiState.totalPages} total)",
                                color      = Color(0xFF00B4D8),
                                fontSize   = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign  = TextAlign.Center
                            )
                        }

                        // Quick presets
                        Text(
                            "Quick presets",
                            color    = Color.White.copy(0.4f),
                            fontSize = 12.sp
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val total = uiState.totalPages
                            listOf(
                                Triple("All pages", 1, total),
                                Triple("First half", 1, total / 2),
                                Triple("Second half", total / 2 + 1, total),
                                Triple("First page", 1, 1)
                            ).forEach { (label, from, to) ->
                                Surface(
                                    onClick = {
                                        viewModel.setFromPage("$from")
                                        viewModel.setToPage("$to")
                                    },
                                    shape  = RoundedCornerShape(8.dp),
                                    color  = Color(0xFF00B4D8).copy(0.12f),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp, Color(0xFF00B4D8).copy(0.25f)
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        label,
                                        modifier  = Modifier.padding(
                                            horizontal = 4.dp, vertical = 8.dp
                                        ),
                                        color     = Color(0xFF00B4D8),
                                        fontSize  = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign  = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                // Extract button
                Button(
                    onClick  = { showNameDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    enabled = !uiState.isSplitting,
                    shape   = RoundedCornerShape(18.dp),
                    colors  = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00B4D8)
                    )
                ) {
                    if (uiState.isSplitting) {
                        CircularProgressIndicator(
                            Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color       = Color.White
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Extracting pages...", fontSize = 15.sp)
                    } else {
                        Icon(Icons.Filled.CallSplit, null,
                            modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        val from  = uiState.fromPage.toIntOrNull() ?: 1
                        val to    = uiState.toPage.toIntOrNull()   ?: uiState.totalPages
                        val count = (to - from + 1).coerceAtLeast(0)
                        Text(
                            "Extract $count Page(s)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize   = 17.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PageNumberBox(
    label: String,
    value: String,
    maxValue: Int,
    color: Color,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, color = Color.White.copy(0.5f), fontSize = 12.sp)

        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(color.copy(0.12f))
                .border(2.dp, color.copy(0.4f), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                value,
                color      = color,
                fontSize   = 34.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(0.15f))
                    .clickable { onDecrease() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Remove, null,
                    tint     = color,
                    modifier = Modifier.size(18.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(0.15f))
                    .clickable { onIncrease() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Add, null,
                    tint     = color,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Text(
            "of $maxValue",
            color    = Color.White.copy(0.35f),
            fontSize = 11.sp
        )
    }
}

@Composable
fun HowItWorksStep(number: String, text: String, color: Color) {
    Row(
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(color.copy(0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                number,
                color      = color,
                fontWeight = FontWeight.ExtraBold,
                fontSize   = 13.sp
            )
        }
        Text(text, color = Color.White.copy(0.7f), fontSize = 13.sp)
    }
}