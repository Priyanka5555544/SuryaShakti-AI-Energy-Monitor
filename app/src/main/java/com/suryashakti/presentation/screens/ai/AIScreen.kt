package com.suryashakti.presentation.screens.ai

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.suryashakti.presentation.components.BottomNavBar
import com.suryashakti.presentation.theme.*

data class EnergyTip(val icon: ImageVector, val title: String, val description: String)

@Composable
fun AIScreen(
    navController: NavHostController,
    viewModel: AIViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route
    
    var selectedTip by remember { mutableStateOf<EnergyTip?>(null) }

    val tips = listOf(
        EnergyTip(Icons.Rounded.WbSunny, "Run heavy loads during 12pm-3pm", "Solar generation is at its peak during midday. Running your washing machine or dishwasher now avoids grid costs."),
        EnergyTip(Icons.Rounded.BatteryChargingFull, "Maintain battery charge above 20%", "Deep discharging can reduce battery life. Try to keep a minimum reserve for emergencies."),
        EnergyTip(Icons.Rounded.ElectricBolt, "Clean panels weekly", "Dust and bird droppings can reduce efficiency by 15-20%. A simple water rinse can significantly boost your output.")
    )

    if (selectedTip != null) {
        AlertDialog(
            onDismissRequest = { selectedTip = null },
            title = { Text(selectedTip!!.title, color = TextPrimary) },
            text = { Text(selectedTip!!.description, color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { selectedTip = null }) {
                    Text("Got it", color = PrimaryYellow)
                }
            },
            containerColor = Surface
        )
    }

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
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(20.dp))

            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(PrimaryYellow.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = PrimaryYellow, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text("Smart Insights", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }

            Spacer(Modifier.height(24.dp))

            // AI Recommendation card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Surface),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("AI RECOMMENDATION", fontSize = 10.sp, color = PrimaryYellow, letterSpacing = 0.5.sp, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.Rounded.Info, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = state.aiAnalysis,
                        fontSize = 14.sp,
                        color = TextPrimary,
                        lineHeight = 22.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    TextButton(
                        onClick = { viewModel.refreshAnalysis() },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("REFRESH ANALYSIS", color = PrimaryYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Text("ENERGY SAVING TIPS", fontSize = 10.sp, color = TextSecondary, letterSpacing = 0.8.sp)
            Spacer(Modifier.height(12.dp))

            tips.forEach { tip ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clickable { selectedTip = tip },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(PrimaryYellow.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(tip.icon, null, tint = PrimaryYellow, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(tip.title, fontSize = 14.sp, color = TextPrimary)
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Rounded.ChevronRight, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
