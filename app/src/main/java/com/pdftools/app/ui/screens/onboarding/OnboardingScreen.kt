package com.pdftools.app.ui.screens.onboarding

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pdftools.app.navigation.NavRoutes

data class OnboardPage(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val gradientColors: List<Color>,
    val accentColor: Color
)

@Composable
fun OnboardingScreen(navController: NavController) {
    val context = LocalContext.current
    var currentPage by remember { mutableStateOf(0) }

    val pages = listOf(
        OnboardPage(
            title = "All PDF Tools\nIn One Place",
            subtitle = "Convert images, merge, compress, scan and more — everything you need for PDFs",
            icon = Icons.Filled.PictureAsPdf,
            gradientColors = listOf(Color(0xFF1A1040), Color(0xFF2D1B69), Color(0xFF0F0F14)),
            accentColor = Color(0xFF7C6FE0)
        ),
        OnboardPage(
            title = "Scan Documents\nInstantly",
            subtitle = "Use your camera to scan documents in Color, Grayscale or Black & White with flash support",
            icon = Icons.Filled.DocumentScanner,
            gradientColors = listOf(Color(0xFF1A0A0A), Color(0xFF4A1020), Color(0xFF0F0F14)),
            accentColor = Color(0xFFE63946)
        ),
        OnboardPage(
            title = "Fast, Free &\nPrivate",
            subtitle = "All processing happens on your device. No uploads, no servers. Your files stay private.",
            icon = Icons.Filled.Security,
            gradientColors = listOf(Color(0xFF0A1A10), Color(0xFF0D3B22), Color(0xFF0F0F14)),
            accentColor = Color(0xFF52B788)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F14))
    ) {
        AnimatedContent(
            targetState = currentPage,
            transitionSpec = {
                slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
            }
        ) { page ->
            val p = pages[page]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.radialGradient(
                        colors = p.gradientColors,
                        radius = 1200f
                    ))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(0.5f))

            // Icon area
            AnimatedContent(targetState = currentPage) { page ->
                val p = pages[page]
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(RoundedCornerShape(44.dp))
                        .background(p.accentColor.copy(alpha = 0.15f))
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .clip(RoundedCornerShape(42.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(p.accentColor.copy(0.3f), p.accentColor.copy(0.1f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            p.icon,
                            contentDescription = null,
                            tint = p.accentColor,
                            modifier = Modifier.size(72.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.weight(0.3f))

            // Text
            AnimatedContent(targetState = currentPage) { page ->
                val p = pages[page]
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = p.title,
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        lineHeight = 40.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = p.subtitle,
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                }
            }

            Spacer(Modifier.weight(0.4f))

            // Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pages.size) { i ->
                    val width by animateDpAsState(if (i == currentPage) 28.dp else 8.dp)
                    val color = if (i == currentPage)
                        pages[currentPage].accentColor
                    else Color.White.copy(0.3f)
                    Box(
                        modifier = Modifier
                            .width(width)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            // Button
            val isLast = currentPage == pages.size - 1
            Button(
                onClick = {
                    if (isLast) {
                        saveOnboardingDone(context)
                        navController.navigate(NavRoutes.HOME) {
                            popUpTo(NavRoutes.ONBOARDING) { inclusive = true }
                        }
                    } else {
                        currentPage++
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = pages[currentPage].accentColor
                )
            ) {
                Text(
                    text = if (isLast) "Get Started →" else "Next →",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            if (!isLast) {
                TextButton(onClick = {
                    saveOnboardingDone(context)
                    navController.navigate(NavRoutes.HOME) {
                        popUpTo(NavRoutes.ONBOARDING) { inclusive = true }
                    }
                }) {
                    Text("Skip", color = Color.White.copy(0.4f), fontSize = 14.sp)
                }
            } else {
                Spacer(Modifier.height(48.dp))
            }
        }
    }
}

fun saveOnboardingDone(context: Context) {
    context.getSharedPreferences("prefs", Context.MODE_PRIVATE)
        .edit().putBoolean("onboarding_done", true).apply()
}

fun isOnboardingDone(context: Context): Boolean {
    return context.getSharedPreferences("prefs", Context.MODE_PRIVATE)
        .getBoolean("onboarding_done", false)
}