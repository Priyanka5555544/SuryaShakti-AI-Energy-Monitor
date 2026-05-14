package com.suryashakti.presentation.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.suryashakti.presentation.components.*
import com.suryashakti.presentation.theme.*

@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route

    Scaffold(
        containerColor = Background,
        bottomBar = {
            BottomNavBar(currentRoute = currentRoute) { route ->
                navController.navigate(route) {
                    popUpTo("home") { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("DASHBOARD", fontSize = 10.sp, color = TextSecondary, letterSpacing = 1.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Namaste, ${state.user?.fullName?.substringBefore(" ") ?: "User"}",
                            fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("☀️", fontSize = 18.sp)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BadgedBox(
                        badge = {
                            if (state.unreadCount > 0) Badge(containerColor = SecondaryOrange) {
                                Text(state.unreadCount.toString(), fontSize = 9.sp)
                            }
                        }
                    ) {
                        IconButton(onClick = { navController.navigate("notifications") }) {
                            Icon(Icons.Rounded.Notifications, null, tint = TextPrimary, modifier = Modifier.size(24.dp))
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(PrimaryYellow, CircleShape)
                            .clickable { navController.navigate("profile") },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.user?.fullName?.firstOrNull()?.toString() ?: "U",
                            fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Background
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Main generation card - matches screenshot
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1E1A00), Color(0xFF1A1A1A))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("CURRENT GENERATION", fontSize = 10.sp, color = TextSecondary, letterSpacing = 0.8.sp)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(PrimaryYellow.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.WbSunny, null, tint = PrimaryYellow, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = String.format(java.util.Locale.US, "%.1f", state.latestLog?.solarGenerated ?: 0f),
                                fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryYellow
                            )
                            Text(" kWh", fontSize = 16.sp, color = TextSecondary, modifier = Modifier.padding(bottom = 8.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                            // Grid dependency
                            Column {
                                Text("GRID DEPENDENCY", fontSize = 9.sp, color = TextSecondary, letterSpacing = 0.5.sp)
                                Spacer(Modifier.height(4.dp))
                                val gridDep = state.latestLog?.let {
                                    val net = it.solarGenerated - it.consumed
                                    if (net >= 0) 0 else ((it.consumed - it.solarGenerated) / it.consumed * 100).toInt()
                                } ?: 0
                                Row(
                                    modifier = Modifier
                                        .background(
                                            if (gridDep == 0) Success.copy(alpha = 0.2f) else Error.copy(alpha = 0.2f),
                                            RoundedCornerShape(6.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "$gridDep%",
                                        fontSize = 13.sp, fontWeight = FontWeight.Bold,
                                        color = if (gridDep == 0) Success else Error
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.Rounded.ElectricBolt, null,
                                        tint = if (gridDep == 0) Success else Error,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            // Battery storage
                            Column {
                                Text("BATTERY STORAGE", fontSize = 9.sp, color = TextSecondary, letterSpacing = 0.5.sp)
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier
                                        .background(Info.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${state.latestLog?.batteryPercent ?: 80}%",
                                        fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Info
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.BatteryChargingFull, null, tint = Info, modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                }
                // Yellow bottom border
                Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(PrimaryYellow))
            }

            Spacer(Modifier.height(16.dp))

            // 2x2 stat cards - matching screenshot
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    label = "CONSUMPTION",
                    value = String.format(java.util.Locale.US, "%.1f", state.latestLog?.consumed ?: 0f),
                    unit = "kWh",
                    valueColor = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "SAVINGS",
                    value = "₹${String.format(java.util.Locale.US, "%.0f", (state.latestLog?.let { minOf(it.solarGenerated, it.consumed) * (state.user?.electricityRatePerUnit ?: 7.5f) }) ?: 0f)}",
                    unit = "Today",
                    valueColor = PrimaryYellow,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    label = "GREEN SCORE",
                    value = "${state.greenScore}",
                    unit = "Points",
                    valueColor = Success,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "AVG PROD",
                    value = String.format(java.util.Locale.US, "%.1f", state.avgGenerated),
                    unit = "kWh",
                    valueColor = Info,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(16.dp))

            // AI Insight banner
            AIInsightBanner(suggestion = state.suggestion) {
                navController.navigate("ai")
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
