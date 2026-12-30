package com.buildfleet.presentation.assistant

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BfDemoBanner
import com.buildfleet.components.BfDropdownField
import com.buildfleet.components.BfEquipmentCard
import com.buildfleet.components.BfPrimaryButton
import com.buildfleet.components.BfTextField
import com.buildfleet.components.BfTopBar
import com.buildfleet.data.model.BuildFleetLocations
import com.buildfleet.data.model.formatInr
import com.buildfleet.theme.ConstructionYellow
import com.buildfleet.theme.ConstructionYellowSoft
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.TextPrimary
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite

@Composable
fun AiAssistantScreen(
    state: AssistantUiState,
    onPromptChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onBudgetChange: (Int) -> Unit,
    onDurationChange: (Int) -> Unit,
    onOperatorToggle: (Boolean) -> Unit,
    onSuggestedPromptClick: (String) -> Unit,
    onGenerate: () -> Unit,
    onEquipmentClick: (String) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = WarmOffWhite,
        topBar = { BfTopBar(title = "AI Equipment Assistant", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DeepCharcoal,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(12.dp), color = ConstructionYellow, modifier = Modifier.size(46.dp)) {
                            Icon(Icons.Default.SmartToy, null, tint = DeepCharcoal, modifier = Modifier.padding(10.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Smart Fleet Matcher", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PureWhite)
                            Text("Describe your construction task to get tailored vehicle matches.", style = MaterialTheme.typography.bodySmall, color = PureWhite.copy(alpha = 0.78f))
                        }
                    }
                }
            }

            item {
                BfDemoBanner("Local Recommendation Engine (Demo Mode) — architected for future live LLM/API integration.")
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, SoftBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        BfTextField(
                            value = state.prompt,
                            onValueChange = onPromptChange,
                            label = "Project Description",
                            placeholder = "e.g., I need a JCB for foundation digging in Sriperumbudur for two days.",
                            singleLine = false,
                            minLines = 2
                        )
                        Spacer(Modifier.height(12.dp))
                        BfDropdownField(
                            label = "Preferred Location",
                            selectedValue = state.location,
                            options = listOf("All Locations") + BuildFleetLocations,
                            onOptionSelected = onLocationChange
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("Daily Budget Cap: ${formatInr(state.budgetPerDay)}/day", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Slider(
                            value = state.budgetPerDay.toFloat(),
                            onValueChange = { onBudgetChange(it.toInt()) },
                            valueRange = 2500f..25000f,
                            colors = SliderDefaults.colors(thumbColor = DeepCharcoal, activeTrackColor = ConstructionYellow)
                        )
                        Text("Rental Duration: ${state.durationDays} day(s)", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Slider(
                            value = state.durationDays.toFloat(),
                            onValueChange = { onDurationChange(it.toInt()) },
                            valueRange = 1f..14f,
                            colors = SliderDefaults.colors(thumbColor = DeepCharcoal, activeTrackColor = ConstructionYellow)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = state.operatorNeeded, onCheckedChange = onOperatorToggle)
                            Text("Include certified operator", style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(Modifier.height(10.dp))
                        BfPrimaryButton(
                            text = "Get Recommendations",
                            icon = Icons.Default.AutoAwesome,
                            loading = state.isThinking,
                            onClick = onGenerate,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Suggested Questions", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                    state.suggestedPrompts.forEach { suggestion ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, SoftBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSuggestedPromptClick(suggestion) }
                        ) {
                            Text(
                                text = "“$suggestion”",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            state.recommendation?.let { rec ->
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ConstructionYellowSoft,
                        border = BorderStroke(1.dp, ConstructionYellow),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, null, tint = DeepCharcoal, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("BuildFleet AI Summary (Demo)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(rec.summary, style = MaterialTheme.typography.bodyMedium, color = DeepCharcoal)
                            Spacer(Modifier.height(10.dp))
                            Surface(shape = RoundedCornerShape(10.dp), color = PureWhite) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CompareArrows, null, tint = DeepCharcoal, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(rec.comparisonTip, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        "Recommended Vehicles (${rec.matchedEquipment.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepCharcoal
                    )
                }

                items(rec.matchedEquipment, key = { "ai_${it.id}" }) { equipment ->
                    BfEquipmentCard(
                        equipment = equipment,
                        onClick = { onEquipmentClick(equipment.id) }
                    )
                }
            }
        }
    }
}
