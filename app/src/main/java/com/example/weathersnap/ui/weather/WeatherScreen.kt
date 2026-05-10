package com.example.weathersnap.ui.weather

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.weathersnap.data.models.WeatherCondition
import com.example.weathersnap.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    navController: NavController,
    viewModel: WeatherViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Top Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = HeaderCardBackground)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WeatherSnap",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = HeaderCardText
                    )
                    Text(
                        text = "Live weather reports with camera evidence",
                        fontSize = 12.sp,
                        color = HeaderCardText.copy(alpha = 0.8f)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { navController.navigate("reports") },
                    colors = ButtonDefaults.buttonColors(containerColor = HeaderCardButton),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("Reports", color = PrimaryAccent, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        modifier = Modifier.weight(1f),
                        label = { Text("City", color = TextSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TextSecondary,
                            unfocusedBorderColor = TextSecondary,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = PrimaryAccent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(4.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = { /* Search logic triggered by query change */ },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryAccent),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Search", color = Color.Black)
                    }
                }
                Text(
                    text = "Enter more than 2 letters to start city suggestions.",
                    fontSize = 10.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        // Suggestions List
        AnimatedVisibility(visible = uiState.isShowingSuggestions && uiState.suggestions.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                    items(uiState.suggestions) { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.selectCity(city) }
                                .padding(16.dp)
                        ) {
                            Text(city.name, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(8.dp))
                            Text(city.fullName, color = TextSecondary, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterVertically))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main Weather Content
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(color = PrimaryAccent, modifier = Modifier.align(Alignment.Center))
                }
                uiState.error != null -> {
                    Text(uiState.error!!, color = Color.Red, modifier = Modifier.align(Alignment.Center))
                }
                uiState.weatherData != null && uiState.selectedCity != null -> {
                    val condition = WeatherCondition.fromCode(uiState.weatherData!!.current.weatherCode)

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Weather Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = CardBackground)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = uiState.selectedCity!!.name,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = condition.description,
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.width(8.dp))

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(TempBackground)
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = "${uiState.weatherData!!.current.temperature2m.toInt()}°C",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = PrimaryAccent
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    WeatherInfoBox(
                                        modifier = Modifier.weight(1f),
                                        label = "Humidity",
                                        value = "${uiState.weatherData!!.current.relativeHumidity2m}%",
                                        bgColor = BoxHumidity,
                                        valueColor = TextTeal
                                    )
                                    WeatherInfoBox(
                                        modifier = Modifier.weight(1f),
                                        label = "Wind",
                                        value = "${uiState.weatherData!!.current.windSpeed10m} m/s",
                                        bgColor = BoxWind,
                                        valueColor = TextBlue
                                    )
                                    uiState.weatherData!!.current.pressure?.let {
                                        WeatherInfoBox(
                                            modifier = Modifier.weight(1f),
                                            label = "Pressure",
                                            value = "$it",
                                            bgColor = BoxPressure,
                                            valueColor = TextOrange
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Report readiness
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.05f))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Report readiness", color = TextSecondary, fontSize = 12.sp)
                                    Text("Camera and Room DB enabled", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Create Report Button
                        Button(
                            onClick = {
                                navController.currentBackStackEntry?.savedStateHandle
                                    ?.set("weather_data", Pair(uiState.selectedCity, uiState.weatherData))
                                navController.navigate("create_report")
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryAccent)
                        ) {
                            Text("Create Report", color = Color.Black, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherInfoBox(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    bgColor: Color,
    valueColor: Color
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(12.dp)
    ) {
        Column {
            Text(label, color = TextSecondary, fontSize = 10.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}