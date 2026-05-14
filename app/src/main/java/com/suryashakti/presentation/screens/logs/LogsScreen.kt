package com.suryashakti.presentation.screens.logs

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.suryashakti.data.local.entity.EnergyLogEntity
import com.suryashakti.presentation.components.BottomNavBar
import com.suryashakti.presentation.components.SectionHeader
import com.suryashakti.presentation.theme.*
import com.suryashakti.util.DateUtils
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogsScreen(
    navController: NavHostController,
    viewModel: LogsViewModel = hiltViewModel()
) {
    var date by remember { mutableStateOf(DateUtils.today()) }
    var solarGen by remember { mutableStateOf("") }
    var consumption by remember { mutableStateOf("") }
    var batteryPercent by remember { mutableStateOf("80") }
    var weather by remember { mutableStateOf("Sunny") }
    var weatherExpanded by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route
    val uiState by viewModel.uiState.collectAsState()
    val allLogs by viewModel.allLogs.collectAsState()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            showSuccess = true
            snackbarHostState.showSnackbar("Entry saved successfully!")
            viewModel.resetSaved()
            kotlinx.coroutines.delay(2000)
            showSuccess = false
        }
    }

    val weatherOptions = listOf("Sunny", "Cloudy", "Rainy")

    Scaffold(
        containerColor = Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
            SectionHeader(title = "Energy Logs", subtitle = "Manage your generation history")
            Spacer(Modifier.height(24.dp))

            // Entry Form
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ADD NEW ENTRY", fontSize = 10.sp, color = PrimaryYellow, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    
                    // Date field
                    Column {
                        Text("DATE", fontSize = 10.sp, color = TextSecondary, letterSpacing = 0.5.sp)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = date,
                            onValueChange = { date = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = { Icon(Icons.Rounded.CalendarMonth, null, tint = TextSecondary) },
                            colors = fieldColors()
                        )
                    }
                    Spacer(Modifier.height(16.dp))

                    // Solar & Consumption row
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("SOLAR (KWH)", fontSize = 10.sp, color = TextSecondary)
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = solarGen,
                                onValueChange = { solarGen = it },
                                placeholder = { Text("0.0", color = TextSecondary) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = fieldColors()
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("USED (KWH)", fontSize = 10.sp, color = TextSecondary)
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = consumption,
                                onValueChange = { consumption = it },
                                placeholder = { Text("0.0", color = TextSecondary) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = fieldColors()
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))

                    // Battery & Weather row
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("BATTERY %", fontSize = 10.sp, color = TextSecondary)
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = batteryPercent,
                                onValueChange = { batteryPercent = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = fieldColors()
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("WEATHER", fontSize = 10.sp, color = TextSecondary)
                            Spacer(Modifier.height(6.dp))
                            ExposedDropdownMenuBox(
                                expanded = weatherExpanded,
                                onExpandedChange = { weatherExpanded = it }
                            ) {
                                OutlinedTextField(
                                    value = weather,
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(weatherExpanded) },
                                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = fieldColors()
                                )
                                ExposedDropdownMenu(
                                    expanded = weatherExpanded,
                                    onDismissRequest = { weatherExpanded = false },
                                    modifier = Modifier.background(Surface)
                                ) {
                                    weatherOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option, color = TextPrimary) },
                                            onClick = { weather = option; weatherExpanded = false }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            viewModel.saveLog(date, solarGen.toFloatOrNull() ?: 0f,
                                consumption.toFloatOrNull() ?: 0f,
                                batteryPercent.toIntOrNull() ?: 80, weather)
                            solarGen = ""; consumption = ""
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryYellow),
                        enabled = !uiState.isLoading
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Background,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Save Entry", fontWeight = FontWeight.Bold, color = Background)
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            // Recent Entries List
            Text("RECENT ENTRIES", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(16.dp))

            if (allLogs.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("No logs found. Add your first entry above!", color = TextSecondary, fontSize = 14.sp)
                }
            } else {
                allLogs.sortedByDescending { it.id }.forEach { log ->
                    LogEntryItem(log)
                    Spacer(Modifier.height(12.dp))
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun LogEntryItem(log: EnergyLogEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon based on net energy
            val isSurplus = log.solarGenerated >= log.consumed
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(if (isSurplus) Success.copy(alpha = 0.1f) else Error.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSurplus) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown,
                    contentDescription = null,
                    tint = if (isSurplus) Success else Error,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(log.date, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 15.sp)
                Text(log.weatherCondition, color = TextSecondary, fontSize = 12.sp)
            }

            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(String.format(Locale.US, "%.1f", log.solarGenerated), fontWeight = FontWeight.Bold, color = PrimaryYellow)
                    Text(" kWh", color = TextSecondary, fontSize = 10.sp)
                }
                Text("Used: ${String.format(Locale.US, "%.1f", log.consumed)}", color = TextSecondary, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PrimaryYellow,
    unfocusedBorderColor = CardBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = PrimaryYellow,
    focusedContainerColor = Color(0xFF121212),
    unfocusedContainerColor = Color(0xFF121212)
)
