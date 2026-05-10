package com.example.weathersnap.ui.report

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.weathersnap.data.models.GeocodingResult
import com.example.weathersnap.data.models.WeatherCondition
import com.example.weathersnap.data.models.WeatherResponse
import com.example.weathersnap.ui.camera.CameraScreen
import com.example.weathersnap.ui.theme.*
import com.example.weathersnap.utils.ImageCompressor
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReportScreen(
    navController: NavController,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val imageCompressor = ImageCompressor(context)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCamera by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val weatherData = navController.previousBackStackEntry?.savedStateHandle?.get<Pair<GeocodingResult, WeatherResponse>>("weather_data")
        if (weatherData != null && uiState.selectedCity == null) {
            viewModel.setWeatherData(weatherData.first, weatherData.second)
        }
    }

    if (showCamera) {
        CameraScreen(
            onImageCaptured = { file ->
                viewModel.setCapturedImage(file)
                showCamera = false
            },
            onClose = { showCamera = false }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Card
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
                            text = "Create Report",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = HeaderCardText
                        )
                        Text(
                            text = "Capture, compress, annotate",
                            fontSize = 12.sp,
                            color = HeaderCardText.copy(alpha = 0.8f)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { navController.navigateUp() },
                        colors = ButtonDefaults.buttonColors(containerColor = HeaderCardButton),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Back", color = PrimaryAccent, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weather Card (copied from WeatherScreen for isolation)
            if (uiState.selectedCity != null && uiState.weatherData != null) {
                val condition = WeatherCondition.fromCode(uiState.weatherData!!.current.weatherCode)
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

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BoxHumidity)
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text("Humidity", color = TextSecondary, fontSize = 10.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("${uiState.weatherData!!.current.relativeHumidity2m}%", color = TextTeal, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BoxWind)
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text("Wind", color = TextSecondary, fontSize = 10.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("${uiState.weatherData!!.current.windSpeed10m} m/s", color = TextBlue, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            uiState.weatherData!!.current.pressure?.let { pressure ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(BoxPressure)
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Text("Pressure", color = TextSecondary, fontSize = 10.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("$pressure", color = TextOrange, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Photo Preview Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(PhotoPreviewBox)
                            .clickable { showCamera = true },
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.capturedImageFile != null) {
                            Image(
                                painter = rememberAsyncImagePainter(uiState.capturedImageFile),
                                contentDescription = "Captured image",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text("Photo preview", color = TextPrimary, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { showCamera = true },
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryAccent)
                    ) {
                        Text(if (uiState.capturedImageFile != null) "Retake Photo" else "Capture Photo", color = Color.Black, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Field Notes Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Field Notes", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = uiState.notes,
                        onValueChange = { viewModel.updateNotes(it) },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        placeholder = { Text("Notes", color = TextSecondary) },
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
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Save Report Button
            Button(
                onClick = { viewModel.saveReport { navController.navigate("reports") { popUpTo("weather") { inclusive = false } } } },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                enabled = uiState.capturedImageFile != null && !uiState.isSaving,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryAccent,
                    disabledContainerColor = PrimaryAccent.copy(alpha = 0.5f)
                )
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.Black)
                } else {
                    Text("Save Report", color = Color.Black, fontWeight = FontWeight.Medium)
                }
            }
            
            if (uiState.saveError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = uiState.saveError!!, color = Color.Red, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}