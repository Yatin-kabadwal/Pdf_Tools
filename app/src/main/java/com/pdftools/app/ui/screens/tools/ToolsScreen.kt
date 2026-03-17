package com.pdftools.app.ui.screens.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pdftools.app.navigation.NavRoutes
import com.pdftools.app.ui.components.BannerAd

data class ToolListItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val gradientStart: Color,
    val gradientEnd: Color,
    val route: String,
    val tag: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(navController: NavController) {
    val tools = listOf(
        ToolListItem("Image to PDF",
            "Convert JPG, PNG photos into high-quality PDF instantly",
            Icons.Filled.Image, Color(0xFF4C3B9E), Color(0xFF7C6FE0),
            NavRoutes.IMAGE_TO_PDF, "Popular"),
        ToolListItem("Merge PDF",
            "Combine two or more PDF files into one single document",
            Icons.Filled.MergeType, Color(0xFF005F8E), Color(0xFF00B4D8),
            NavRoutes.MERGE_PDF),
        ToolListItem("Compress PDF",
            "Shrink PDF file size while preserving best quality",
            Icons.Filled.Compress, Color(0xFF1B4332), Color(0xFF52B788),
            NavRoutes.COMPRESS_PDF, "Popular"),
        ToolListItem("Split PDF",
            "Extract specific pages from a PDF into a new file",
            Icons.Filled.CallSplit, Color(0xFF003A47), Color(0xFF0096B7),
            NavRoutes.SPLIT_PDF, "New"),
        ToolListItem("Rotate PDF",
            "Rotate all pages in a PDF — 90°, 180° or 270°",
            Icons.Filled.Rotate90DegreesCw, Color(0xFF1A3D00), Color(0xFF76B947),
            NavRoutes.ROTATE_PDF, "New"),
        ToolListItem("PDF Scanner",
            "Scan documents — Color, B&W, landscape & portrait modes",
            Icons.Filled.DocumentScanner, Color(0xFF6B0E15), Color(0xFFE63946),
            NavRoutes.SCANNER)
    )

    Scaffold(
        containerColor = Color(0xFF0F0F14),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F0F14)),
                title = {
                    Column {
                        Text("All Tools", fontWeight = FontWeight.ExtraBold,
                            fontSize = 26.sp, color = Color.White)
                        Text("${tools.size} tools available",
                            fontSize = 12.sp, color = Color.White.copy(0.4f))
                    }
                }
            )
        },
        bottomBar = { BannerAd() }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(tools) { tool ->
                ToolCard(tool = tool, onClick = { navController.navigate(tool.route) })
            }
        }
    }
}

@Composable
fun ToolCard(tool: ToolListItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF1A1A24))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        listOf(tool.gradientStart, tool.gradientEnd)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(tool.icon, null, tint = Color.White, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tool.title, color = Color.White,
                    fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                if (tool.tag.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))
                    val tagColor = when (tool.tag) {
                        "New" -> Color(0xFF52B788)
                        "Popular" -> Color(0xFF7C6FE0)
                        else -> Color(0xFF00B4D8)
                    }
                    Surface(shape = RoundedCornerShape(6.dp), color = tagColor.copy(0.2f)) {
                        Text(tool.tag,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            fontSize = 10.sp, color = tagColor,
                            fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(tool.description, color = Color.White.copy(0.45f),
                fontSize = 12.sp, lineHeight = 17.sp)
        }
        Spacer(Modifier.width(8.dp))
        Icon(Icons.Filled.ChevronRight, null,
            tint = Color.White.copy(0.3f), modifier = Modifier.size(20.dp))
    }
}