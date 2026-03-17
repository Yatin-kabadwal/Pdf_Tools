package com.pdftools.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.pdftools.app.navigation.NavRoutes
import com.pdftools.app.ui.components.BannerAd
import com.pdftools.app.viewmodel.HistoryViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    navController: NavController,
    historyViewModel: HistoryViewModel = viewModel()
) {
    val history by historyViewModel.history.collectAsStateWithLifecycle()
    val recentFiles = history.take(4)

    val todayCount = history.count {
        val cal = Calendar.getInstance()
        val itemCal = Calendar.getInstance().apply { timeInMillis = it.createdAt }
        cal.get(Calendar.DAY_OF_YEAR) == itemCal.get(Calendar.DAY_OF_YEAR)
    }

    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 12 -> "Good Morning ☀️"
        hour < 17 -> "Good Afternoon 👋"
        else -> "Good Evening 🌙"
    }

    Scaffold(
        containerColor = Color(0xFF0F0F14),
        bottomBar = { BannerAd() }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {

            // ── HEADER ──
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF1A1040),
                                    Color(0xFF0D1B3E),
                                    Color(0xFF0F0F14)
                                )
                            )
                        )
                ) {
                    // Decorative blobs
                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .offset(x = 200.dp, y = (-50).dp)
                            .clip(CircleShape)
                            .background(Color(0xFF7C6FE0).copy(alpha = 0.18f))
                    )
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .offset(x = (-20).dp, y = 100.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00B4D8).copy(alpha = 0.1f))
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = 22.dp,
                                end = 22.dp,
                                top = 52.dp,
                                bottom = 20.dp
                            )
                    ) {
                        Text(
                            text = greeting,
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "PDF Tools",
                            color = Color.White,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 42.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Your all-in-one PDF workspace",
                            color = Color.White.copy(alpha = 0.45f),
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(22.dp))

                        // Stats row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HomeStatCard(
                                modifier = Modifier.weight(1f),
                                value = "${history.size}",
                                label = "Total PDFs",
                                color = Color(0xFF7C6FE0)
                            )
                            HomeStatCard(
                                modifier = Modifier.weight(1f),
                                value = "$todayCount",
                                label = "Today",
                                color = Color(0xFF00B4D8)
                            )
                            HomeStatCard(
                                modifier = Modifier.weight(1f),
                                value = "6",
                                label = "Tools",
                                color = Color(0xFF52B788)
                            )
                        }
                    }
                }
            }

            // ── TOOLS GRID ──
            item {
                Text(
                    text = "Quick Tools",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = 20.dp,
                        bottom = 14.dp
                    )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeToolCard(
                            modifier = Modifier.weight(1f),
                            title = "Image to PDF",
                            subtitle = "Photos → PDF",
                            icon = Icons.Filled.Image,
                            gradientColors = listOf(
                                Color(0xFF4C3B9E),
                                Color(0xFF7C6FE0)
                            ),
                            onClick = { navController.navigate(NavRoutes.IMAGE_TO_PDF) }
                        )
                        HomeToolCard(
                            modifier = Modifier.weight(1f),
                            title = "Merge PDF",
                            subtitle = "Combine files",
                            icon = Icons.Filled.MergeType,
                            gradientColors = listOf(
                                Color(0xFF005F8E),
                                Color(0xFF00B4D8)
                            ),
                            onClick = { navController.navigate(NavRoutes.MERGE_PDF) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeToolCard(
                            modifier = Modifier.weight(1f),
                            title = "Compress PDF",
                            subtitle = "Reduce size",
                            icon = Icons.Filled.Compress,
                            gradientColors = listOf(
                                Color(0xFF1B4332),
                                Color(0xFF52B788)
                            ),
                            onClick = { navController.navigate(NavRoutes.COMPRESS_PDF) }
                        )
                        HomeToolCard(
                            modifier = Modifier.weight(1f),
                            title = "PDF Scanner",
                            subtitle = "Scan to PDF",
                            icon = Icons.Filled.DocumentScanner,
                            gradientColors = listOf(
                                Color(0xFF9B1C24),
                                Color(0xFFE63946)
                            ),
                            onClick = { navController.navigate(NavRoutes.SCANNER) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeToolCard(
                            modifier = Modifier.weight(1f),
                            title = "Split PDF",
                            subtitle = "Extract pages",
                            icon = Icons.Filled.CallSplit,
                            gradientColors = listOf(
                                Color(0xFF003A47),
                                Color(0xFF0096B7)
                            ),
                            onClick = { navController.navigate(NavRoutes.SPLIT_PDF) }
                        )
                        HomeToolCard(
                            modifier = Modifier.weight(1f),
                            title = "Rotate PDF",
                            subtitle = "Fix orientation",
                            icon = Icons.Filled.Rotate90DegreesCw,
                            gradientColors = listOf(
                                Color(0xFF1A3D00),
                                Color(0xFF76B947)
                            ),
                            onClick = { navController.navigate(NavRoutes.ROTATE_PDF) }
                        )
                    }
                }
            }

            // ── RECENT FILES ──
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 20.dp,
                            end = 12.dp,
                            top = 28.dp,
                            bottom = 14.dp
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Recent Files",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (history.isNotEmpty()) {
                        TextButton(
                            onClick = { navController.navigate(NavRoutes.HISTORY) }
                        ) {
                            Text(
                                "See all →",
                                color = Color(0xFF7C6FE0),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (recentFiles.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF1A1A24))
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Filled.Inbox,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = Color(0xFF7C6FE0).copy(0.5f)
                            )
                            Text(
                                "No files yet",
                                color = Color.White.copy(0.8f),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                            Text(
                                "Create your first PDF to see it here",
                                color = Color.White.copy(0.4f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                items(recentFiles) { item ->
                    val toolColor = when (item.toolType) {
                        "Image to PDF"  -> Color(0xFF7C6FE0)
                        "Merge PDF"     -> Color(0xFF00B4D8)
                        "Compress PDF"  -> Color(0xFF52B788)
                        "Split PDF"     -> Color(0xFF0096B7)
                        "Rotate PDF"    -> Color(0xFF76B947)
                        else            -> Color(0xFFE63946)
                    }
                    val toolIcon: ImageVector = when (item.toolType) {
                        "Image to PDF"  -> Icons.Filled.Image
                        "Merge PDF"     -> Icons.Filled.MergeType
                        "Compress PDF"  -> Icons.Filled.Compress
                        "Split PDF"     -> Icons.Filled.CallSplit
                        "Rotate PDF"    -> Icons.Filled.Rotate90DegreesCw
                        else            -> Icons.Filled.DocumentScanner
                    }
                    val fmt = SimpleDateFormat("MMM dd · hh:mm a", Locale.getDefault())

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF1A1A24))
                            .clickable {
                                if (item.filePath.isNotBlank()) {
                                    navController.navigate(NavRoutes.pdfViewer(item.filePath))
                                }
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(toolColor.copy(0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                toolIcon,
                                contentDescription = null,
                                tint = toolColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                item.fileName,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(3.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = toolColor.copy(0.15f)
                                ) {
                                    Text(
                                        item.toolType,
                                        modifier = Modifier.padding(
                                            horizontal = 6.dp, vertical = 2.dp
                                        ),
                                        color = toolColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    fmt.format(Date(item.createdAt)),
                                    color = Color.White.copy(0.35f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(toolColor.copy(0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.OpenInNew,
                                contentDescription = null,
                                tint = toolColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeToolCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(130.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(colors = gradientColors))
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        // Decorative circle
        Box(
            modifier = Modifier
                .size(80.dp)
                .offset(x = 40.dp, y = (-20).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.07f))
                .align(Alignment.TopEnd)
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    lineHeight = 15.sp
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun HomeStatCard(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    color: Color
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.13f))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                color = color,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.45f),
                fontSize = 10.sp
            )
        }
    }
}