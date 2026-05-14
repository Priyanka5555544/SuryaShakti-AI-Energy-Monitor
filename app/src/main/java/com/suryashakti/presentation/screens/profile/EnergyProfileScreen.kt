package com.suryashakti.presentation.screens.profile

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.suryashakti.presentation.theme.*

@Composable
fun EnergyProfileScreen(
    navController: NavHostController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val user = state.user

    var name by remember(user) { mutableStateOf(user?.fullName ?: "") }
    var mobile by remember(user) { mutableStateOf(user?.mobile ?: "") }
    var location by remember(user) { mutableStateOf(user?.location ?: "") }
    var capacity by remember(user) { mutableStateOf(user?.solarCapacityKW?.toString() ?: "3.5") }
    var rate by remember(user) { mutableStateOf(user?.electricityRatePerUnit?.toString() ?: "7.5") }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            Button(
                onClick = {
                    viewModel.updateProfile(name, mobile, location)
                    viewModel.updateSolarCapacity(capacity.toFloatOrNull() ?: 3.5f)
                    viewModel.updateElectricityRate(rate.toFloatOrNull() ?: 7.5f)
                    navController.popBackStack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryYellow)
            ) {
                Text("Save Changes", color = Background, fontWeight = FontWeight.Bold)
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Rounded.ArrowBack, null, tint = TextPrimary)
                }
                Text("Edit Profile", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
            
            Spacer(Modifier.height(24.dp))

            EditField("Full Name", name, Icons.Rounded.Person) { name = it }
            EditField("Mobile Number", mobile, Icons.Rounded.Phone, KeyboardType.Phone) { mobile = it }
            EditField("Location", location, Icons.Rounded.LocationOn) { location = it }
            
            HorizontalDivider(Modifier.padding(vertical = 16.dp), color = CardBorder)
            
            Text("Energy Details", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(Modifier.height(16.dp))
            
            EditField("Solar Capacity (kW)", capacity, Icons.Rounded.WbSunny, KeyboardType.Decimal) { capacity = it }
            EditField("Electricity Rate (₹/unit)", rate, Icons.Rounded.CurrencyRupee, KeyboardType.Decimal) { rate = it }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
fun EditField(
    label: String, 
    value: String, 
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit
) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Text(label, fontSize = 12.sp, color = TextSecondary, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Icon(icon, null, tint = PrimaryYellow) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = PrimaryYellow,
                unfocusedBorderColor = CardBorder,
                focusedContainerColor = Surface,
                unfocusedContainerColor = Surface
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true
        )
    }
}
