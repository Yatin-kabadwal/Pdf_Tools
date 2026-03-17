package com.pdftools.app.ui.screens.history

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.pdftools.app.data.model.HistoryEntity
import com.pdftools.app.navigation.NavRoutes
import com.pdftools.app.ui.components.BannerAd
import com.pdftools.app.viewmodel.HistoryViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(navController: NavController) {
    val viewModel: HistoryViewModel = viewModel()
    val history by viewModel.history.collectAsStateWithLifecycle()
    var showClearDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }

    val filtered = if (searchQuery.isBlank()) history
    else history.filter {
        it.fileName.contains(searchQuery, ignoreCase = true) ||
                it.toolType.contains(searchQuery, ignoreCase = true)
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = Color(0xFF1A1A24),
            title = {
                Text(
                    "Clear All History",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Delete all records? This cannot be undone.",
                    color = Color.White.copy(0.7f)
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.clearAll(); showClearDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE63946)
                    )
                ) { Text("Delete All") }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = Color.White.copy(0.6f))
                }
            }
        )
    }

    Scaffold(
        containerColor = Color(0xFF0F0F14),
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF0F0F14)
                    ),
                    title = {
                        if (!showSearch) {
                            Column {
                                Text(
                                    "History",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 26.sp,
                                    color = Color.White
                                )
                                Text(
                                    "${history.size} file(s) created",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(0.4f)
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            showSearch = !showSearch
                            searchQuery = ""
                        }) {
                            Icon(
                                if (showSearch) Icons.Filled.Close
                                else Icons.Filled.Search,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                        if (history.isNotEmpty() && !showSearch) {
                            IconButton(onClick = { showClearDialog = true }) {
                                Icon(
                                    Icons.Filled.DeleteSweep,
                                    contentDescription = null,
                                    tint = Color(0xFFE63946)
                                )
                            }
                        }
                    }
                )

                AnimatedVisibility(visible = showSearch) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        placeholder = {
                            Text(
                                "Search by name or tool...",
                                color = Color.White.copy(0.4f)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Search,
                                contentDescription = null,
                                tint = Color(0xFF7C6FE0)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        Icons.Filled.Clear,
                                        contentDescription = null,
                                        tint = Color.White.copy(0.5f)
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF7C6FE0),
                            unfocusedBorderColor = Color(0xFF3A3A50),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = Color(0xFF7C6FE0),
                            focusedContainerColor = Color(0xFF1A1A24),
                            unfocusedContainerColor = Color(0xFF1A1A24)
                        ),
                        singleLine = true
                    )
                }
            }
        },
        bottomBar = { BannerAd() }
    ) { padding ->
        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color(0xFF7C6FE0).copy(0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (searchQuery.isNotBlank())
                                Icons.Filled.SearchOff
                            else Icons.Filled.History,
                            contentDescription = null,
                            modifier = Modifier.size(50.dp),
                            tint = Color(0xFF7C6FE0)
                        )
                    }
                    Text(
                        if (searchQuery.isNotBlank())
                            "No results for \"$searchQuery\""
                        else "No history yet",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        if (searchQuery.isNotBlank())
                            "Try searching with a different name"
                        else "Your created PDFs will appear here",
                        color = Color.White.copy(0.4f),
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(filtered) { item ->
                    HistoryCard(
                        item = item,
                        onDelete = { viewModel.deleteItem(item) },
                        onTap = {
                            if (item.filePath.isNotBlank()) {
                                navController.navigate(NavRoutes.pdfViewer(item.filePath))
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun HistoryCard(
    item: HistoryEntity,
    onDelete: () -> Unit,
    onTap: () -> Unit
) {
    val toolColor: Color
    val toolIcon: ImageVector

    when (item.toolType) {
        "Image to PDF" -> {
            toolColor = Color(0xFF7C6FE0)
            toolIcon = Icons.Filled.Image
        }
        "Merge PDF" -> {
            toolColor = Color(0xFF00B4D8)
            toolIcon = Icons.Filled.MergeType
        }
        "Compress PDF" -> {
            toolColor = Color(0xFF52B788)
            toolIcon = Icons.Filled.Compress
        }
        "Split PDF" -> {
            toolColor = Color(0xFF0096B7)
            toolIcon = Icons.Filled.CallSplit
        }
        "Rotate PDF" -> {
            toolColor = Color(0xFF76B947)
            toolIcon = Icons.Filled.Rotate90DegreesCw
        }
        else -> {
            toolColor = Color(0xFFE63946)
            toolIcon = Icons.Filled.DocumentScanner
        }
    }

    val fmt = SimpleDateFormat("MMM dd, yyyy · hh:mm a", Locale.getDefault())

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF1A1A24))
            .clickable { onTap() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon box
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(toolColor.copy(0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                toolIcon,
                contentDescription = null,
                tint = toolColor,
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        // File info
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.fileName,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1
            )
            Spacer(Modifier.height(5.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = toolColor.copy(0.15f)
                ) {
                    Text(
                        text = item.toolType,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        fontSize = 10.sp,
                        color = toolColor,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = fmt.format(Date(item.createdAt)),
                color = Color.White.copy(0.35f),
                fontSize = 11.sp
            )
        }

        // Open PDF indicator
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(toolColor.copy(0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.OpenInNew,
                    contentDescription = "Open",
                    tint = toolColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Delete",
                    tint = Color(0xFFE63946).copy(0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}