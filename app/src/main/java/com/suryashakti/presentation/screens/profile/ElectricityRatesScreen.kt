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
import java.util.Locale

@Composable
fun ElectricityRatesScreen(
    navController: NavHostController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var rate by remember { mutableStateOf(state.user?.electricityRatePerUnit?.toString() ?: "7.5") }
    var saved by remember { mutableStateOf(false) }

    val currentRate = rate.toFloatOrNull() ?: 7.5f
    val dailyAvgGen = 12f  // average kWh/day
    val monthlyEstimate = dailyAvgGen * currentRate * 30f
    val yearlyEstimate = monthlyEstimate * 12f

    Scaffold(containerColor = Background) { padding ->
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
                Text("Electricity Rates", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
            Spacer(Modifier.height(24.dp))

            // Rate savings projection card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Surface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(GradientGreenTeal))
                        .padding(20.dp)
                ) {
                    Column {
                        Text("CURRENT RATE", fontSize = 10.sp, color = Background.copy(alpha = 0.7f), letterSpacing = 0.5.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("₹$currentRate / unit", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Background)
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                            Column {
                                Text("Monthly Savings", fontSize = 10.sp, color = Background.copy(0.7f))
                                Text("₹${String.format(Locale.US, "%.0f", monthlyEstimate)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Background)
                            }
                            Column {
                                Text("Yearly Savings", fontSize = 10.sp, color = Background.copy(0.7f))
                                Text("₹${String.format(Locale.US, "%.0f", yearlyEstimate)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Background)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Set Your Rate", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    Text("Enter the per-unit electricity rate charged by your utility provider.", fontSize = 13.sp, color = TextSecondary)
                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = rate,
                        onValueChange = { rate = it; saved = false },
                        label = { Text("Rate per Unit (₹)") },
                        leadingIcon = { Icon(Icons.Rounded.CurrencyRupee, null, tint = PrimaryYellow) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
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

                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Tip: Average rate in India is ₹5–₹9 per unit depending on your state.",
                        fontSize = 11.sp, color = TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // State rate reference card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Common State Rates", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(Modifier.height(12.dp))
                    listOf(
                        "Telangana" to "₹7.50",
                        "Karnataka" to "₹6.95",
                        "Maharashtra" to "₹8.25",
                        "Gujarat" to "₹5.80",
                        "Rajasthan" to "₹6.50"
                    ).forEach { (state, stateRate) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(state, fontSize = 13.sp, color = TextSecondary)
                            Text(stateRate, fontSize = 13.sp, color = PrimaryYellow, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            if (saved) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.CheckCircle, null, tint = Success, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Rate saved successfully!", color = Success, fontSize = 13.sp)
                }
                Spacer(Modifier.height(8.dp))
            }

            Button(
                onClick = {
                    viewModel.updateElectricityRate(rate.toFloatOrNull() ?: 7.5f)
                    saved = true
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryYellow)
            ) {
                Text("Save Rate", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Background)
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}
