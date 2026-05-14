package com.suryashakti.presentation.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.foundation.Canvas
import com.suryashakti.presentation.components.*
import com.suryashakti.presentation.theme.*

@Composable
fun StatsScreen(
    navController: NavHostController,
    viewModel: StatsViewModel = hiltViewModel()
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
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(20.dp))
            SectionHeader(title = "Analytics", subtitle = "Energy trends for your plant")
            Spacer(Modifier.height(24.dp))

            // Line chart card - matching screenshot
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Surface),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("POWER TRENDS (KWH)", fontSize = 10.sp, color = TextSecondary, letterSpacing = 0.5.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            LegendDot(color = PrimaryYellow, label = "GEN")
                            LegendDot(color = SecondaryOrange, label = "CON")
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    if (state.recentLogs.isNotEmpty()) {
                        EnergyLineChart(
                            genData = state.recentLogs.map { it.solarGenerated }.reversed(),
                            conData = state.recentLogs.map { it.consumed }.reversed(),
                            labels = state.recentLogs.map { it.date.substring(0, 3) }.reversed(),
                            modifier = Modifier.fillMaxWidth().height(180.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    label = "LIFETIME GEN",
                    value = String.format(java.util.Locale.US, "%.1f", state.totalGenerated),
                    unit = "Total (kWh)",
                    valueColor = PrimaryYellow,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "GRID CREDITS",
                    value = String.format(java.util.Locale.US, "%.1f", state.totalExported),
                    unit = "Exported (kWh)",
                    valueColor = Info,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    label = "TOTAL SAVINGS",
                    value = "₹${String.format(java.util.Locale.US, "%.0f", state.totalSavings)}",
                    unit = "All time",
                    valueColor = Success,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "CO₂ REDUCED",
                    value = String.format(java.util.Locale.US, "%.1f", state.totalGenerated * 0.82f),
                    unit = "kg",
                    valueColor = Color(0xFF4CAF50),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).background(color, RoundedCornerShape(4.dp)))
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 10.sp, color = TextSecondary)
    }
}

@Composable
fun EnergyLineChart(
    genData: List<Float>,
    conData: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier
) {
    val maxVal = (genData + conData).maxOrNull() ?: 1f
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height - 30.dp.toPx()
        val spacing = width / (genData.size - 1).coerceAtLeast(1)

        fun yPos(value: Float) = height - (value / maxVal * height)

        // Draw grid lines
        repeat(4) { i ->
            val y = height * i / 3
            drawLine(Color(0xFF2A2A2A), Offset(0f, y), Offset(width, y), strokeWidth = 1.dp.toPx())
        }

        // Gen path (yellow with fill)
        if (genData.size > 1) {
            val genPath = Path()
            val genFillPath = Path()
            genData.forEachIndexed { index, value ->
                val x = index * spacing
                val y = yPos(value)
                if (index == 0) { genPath.moveTo(x, y); genFillPath.moveTo(x, height) }
                else genPath.lineTo(x, y)
                genFillPath.lineTo(x, y)
            }
            genFillPath.lineTo((genData.size - 1) * spacing, height)
            genFillPath.close()
            drawPath(genFillPath, brush = Brush.verticalGradient(
                listOf(PrimaryYellow.copy(alpha = 0.3f), Color.Transparent)
            ))
            drawPath(genPath, color = PrimaryYellow, style = Stroke(width = 2.5.dp.toPx()))
        }

        // Con path (orange)
        if (conData.size > 1) {
            val conPath = Path()
            conData.forEachIndexed { index, value ->
                val x = index * spacing
                val y = yPos(value)
                if (index == 0) conPath.moveTo(x, y) else conPath.lineTo(x, y)
            }
            drawPath(conPath, color = SecondaryOrange, style = Stroke(width = 2.5.dp.toPx()))
        }
    }
}
