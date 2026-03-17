package com.pdftools.app.ui.screens.rotatepdf

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.pdftools.app.ui.components.BannerAd
import com.pdftools.app.utils.InterstitialAdManager
import com.pdftools.app.viewmodel.RotatePdfViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RotatePdfScreen(
    navController: NavController,
    viewModel: RotatePdfViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as Activity
    var fileName by remember { mutableStateOf("Rotated_Document") }
    var showNameDialog by remember { mutableStateOf(false) }

    val pdfPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? -> uri?.let { viewModel.selectPdf(context, it) } }

    if (uiState.isSuccess) {
        AlertDialog(
            onDismissRequest = { viewModel.resetSuccess() },
            title = { Text("PDF Rotated! 🎉") },
            text = { Text("All pages rotated ${uiState.rotationDegrees}° and saved as $fileName.pdf") },
            confirmButton = {
                Button(onClick = {
                    InterstitialAdManager.showAd(activity) {
                        viewModel.resetSuccess(); viewModel.clearAll()
                    }
                }) { Text("Great!") }
            }
        )
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Output File Name") },
            text = {
                OutlinedTextField(value = fileName, onValueChange = { fileName = it },
                    label = { Text("File name") }, singleLine = true)
            },
            confirmButton = {
                Button(onClick = { showNameDialog = false; viewModel.rotate(context, fileName) }) {
                    Text("Rotate & Save")
                }
            },
            dismissButton = { TextButton(onClick = { showNameDialog = false }) { Text("Cancel") } }
        )
    }

    Scaffold(
        containerColor = Color(0xFF0F0F14),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F0F14)),
                title = {
                    Column {
                        Text("Rotate PDF", fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp, color = Color.White)
                        Text("Rotate all pages in a PDF",
                            fontSize = 12.sp, color = Color.White.copy(0.5f))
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
            uiState.errorMessage?.let {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF3D1515))) {
                    Text(it, modifier = Modifier.padding(12.dp), color = Color(0xFFFFB3B3))
                }
            }

            if (uiState.selectedPdfUri == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .clip(RoundedCornerShape(30.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF1B4332), Color(0xFF52B788))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Rotate90DegreesCw, null,
                                tint = Color.White, modifier = Modifier.size(54.dp))
                        }
                        Text("Rotate PDF Pages", color = Color.White,
                            fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Pick a PDF to rotate all its pages",
                            color = Color.White.copy(0.5f), fontSize = 14.sp)
                        Button(
                            onClick = { pdfPicker.launch("application/pdf") },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF52B788))
                        ) {
                            Icon(Icons.Filled.Add, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Pick PDF", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            } else {
                // PDF info
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF1A1A24))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF52B788).copy(0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, null,
                                tint = Color(0xFF52B788), modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(uiState.selectedPdfName, color = Color.White,
                                fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                        IconButton(onClick = { viewModel.clearAll() }) {
                            Icon(Icons.Filled.Close, null, tint = Color(0xFFE63946))
                        }
                    }
                }

                // Rotation options
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF1A1A24))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Choose Rotation", color = Color.White,
                            fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            listOf(90, 180, 270).forEach { deg ->
                                val selected = uiState.rotationDegrees == deg
                                val icon = when(deg) {
                                    90  -> Icons.Filled.Rotate90DegreesCw
                                    180 -> Icons.Filled.Rotate90DegreesCcw
                                    else -> Icons.Filled.RotateRight
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (selected) Color(0xFF52B788).copy(0.2f)
                                            else Color(0xFF232330)
                                        )
                                        .border(
                                            2.dp,
                                            if (selected) Color(0xFF52B788) else Color.Transparent,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .clickable { viewModel.setRotation(deg) }
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(icon, null,
                                        tint = if (selected) Color(0xFF52B788) else Color.White.copy(0.5f),
                                        modifier = Modifier.size(32.dp))
                                    Text("${deg}°", color = if (selected) Color(0xFF52B788) else Color.White,
                                        fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        when(deg) { 90 -> "Clockwise"; 180 -> "Flip"; else -> "Counter CW" },
                                        color = Color.White.copy(0.5f), fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                Button(
                    onClick = { showNameDialog = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = !uiState.isRotating,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF52B788))
                ) {
                    if (uiState.isRotating) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Rotating...")
                    } else {
                        Icon(Icons.Filled.Rotate90DegreesCw, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Rotate & Save", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}