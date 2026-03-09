package com.aikosh.krishidrishti.ui.screens.soil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aikosh.krishidrishti.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FertilizerScreen(
    onNavigateBack: () -> Unit,
    viewModel: SoilViewModel = hiltViewModel()
) {
    val recommendation by viewModel.fertilizerRecommendation.collectAsState()
    var cropId by remember { mutableStateOf("rice") }
    var season by remember { mutableStateOf("Kharif") }
    var expandedCrop by remember { mutableStateOf(false) }
    var expandedSeason by remember { mutableStateOf(false) }

    val crops = listOf("rice", "wheat", "cotton", "sugarcane", "tomato", "potato")
    val seasons = listOf("Kharif", "Rabi", "Zaid")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.fertilizer_calculator)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ExposedDropdownMenuBox(
                    expanded = expandedCrop,
                    onExpandedChange = { expandedCrop = it }
                ) {
                    OutlinedTextField(
                        value = cropId.replaceFirstChar { it.uppercase() },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Crop") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCrop) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCrop,
                        onDismissRequest = { expandedCrop = false }
                    ) {
                        crops.forEach { crop ->
                            DropdownMenuItem(
                                text = { Text(crop.replaceFirstChar { it.uppercase() }) },
                                onClick = {
                                    cropId = crop
                                    expandedCrop = false
                                }
                            )
                        }
                    }
                }
            }

            item {
                ExposedDropdownMenuBox(
                    expanded = expandedSeason,
                    onExpandedChange = { expandedSeason = it }
                ) {
                    OutlinedTextField(
                        value = season,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Season") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSeason) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedSeason,
                        onDismissRequest = { expandedSeason = false }
                    ) {
                        seasons.forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s) },
                                onClick = {
                                    season = s
                                    expandedSeason = false
                                }
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { viewModel.getFertilizerRecommendation(cropId, season) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Calculate")
                }
            }

            recommendation?.let { rec ->
                item {
                    Text(
                        text = "Recommended Dosage per Acre",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "NPK Ratio: ${rec.npkRatio}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Urea: ${rec.ureaPerAcre} kg/acre")
                            Text("DAP: ${rec.dapPerAcre} kg/acre")
                            Text("MOP: ${rec.mopPerAcre} kg/acre")
                            Text("SSP: ${rec.sspPerAcre} kg/acre")
                        }
                    }
                }

                item {
                    Text(
                        text = "Application Schedule",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = rec.applicationSchedule,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                if (rec.organicAlternative.isNotBlank()) {
                    item {
                        Text(
                            text = "Organic Alternative",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = rec.organicAlternative,
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
