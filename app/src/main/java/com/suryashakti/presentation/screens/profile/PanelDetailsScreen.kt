package com.suryashakti.presentation.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.suryashakti.presentation.theme.*

@Composable
fun PanelDetailsScreen(
    navController: NavHostController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var capacity by remember { mutableStateOf(state.user?.solarCapacityKW?.toString() ?: "3.5") }
    var panelType by remember { mutableStateOf("Monocrystalline") }
    var installYear by remember { mutableStateOf("2023") }
    var panelCount by remember { mutableStateOf("12") }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        containerColor = Background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Rounded.ArrowBack, null, tint = TextPrimary)
                }
                Text("Panel Details", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
            Spacer(Modifier.height(24.dp))

            // Solar panel visual card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Surface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(GradientYellowOrange))
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("MY SOLAR SETUP", fontSize = 10.sp, color = Background.copy(alpha = 0.7f), letterSpacing = 0.5.sp)
                            Spacer(Modifier.height(4.dp))
                            Text("${capacity} kW System", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Background)
                            Text("$panelCount Panels · $panelType", fontSize = 13.sp, color = Background.copy(alpha = 0.8f))
                        }
                        Icon(Icons.Rounded.WbSunny, null, tint = Background, modifier = Modifier.size(48.dp))
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Panel Configuration", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                    PanelTextField("Total Capacity (kW)", capacity, KeyboardType.Decimal) { capacity = it }
                    PanelTextField("Number of Panels", panelCount, KeyboardType.Number) { panelCount = it }
                    PanelTextField("Panel Type", panelType, KeyboardType.Text) { panelType = it }
                    PanelTextField("Installation Year", installYear, KeyboardType.Number) { installYear = it }
                }
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    viewModel.updateSolarCapacity(capacity.toFloatOrNull() ?: 3.5f)
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryYellow)
            ) {
                Text("Save Panel Details", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Background)
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
fun PanelTextField(label: String, value: String, keyboardType: KeyboardType, onValueChange: (String) -> Unit) {
    Column {
        Text(label, fontSize = 12.sp, color = TextSecondary)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryYellow,
                unfocusedBorderColor = CardBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = PrimaryYellow,
                focusedContainerColor = Background,
                unfocusedContainerColor = Background
            )
        )
    }
}
