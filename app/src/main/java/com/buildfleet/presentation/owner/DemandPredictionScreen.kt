package com.buildfleet.presentation.owner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BadgeTone
import com.buildfleet.components.BfDemoBanner
import com.buildfleet.components.BfDropdownField
import com.buildfleet.components.BfFilterChip
import com.buildfleet.components.BfLineTrendChart
import com.buildfleet.components.BfStatusBadge
import com.buildfleet.components.BfTopBar
import com.buildfleet.data.model.BuildFleetLocations
import com.buildfleet.data.model.DemandForecastSummary
import com.buildfleet.theme.ConstructionYellow
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.TextPrimary
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite

@Composable
fun DemandPredictionScreen(
    forecast: DemandForecastSummary,
    onLocationChange: (String) -> Unit,
    onBack: () -> Unit
) {
    var thirtyDayView by remember { mutableStateOf(false) }
    val points = if (thirtyDayView) forecast.thirtyDayPoints else forecast.sevenDayPoints

    Scaffold(
        containerColor = WarmOffWhite,
        topBar = { BfTopBar(title = "Demand Prediction", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                BfDemoBanner("Simulated demand forecast — powered by mock regional construction activity data.")
            }
            item {
                BfDropdownField(
                    label = "Target Location",
                    selectedValue = forecast.location,
                    options = BuildFleetLocations,
                    onOptionSelected = onLocationChange
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BfFilterChip("Next 7 Days", !thirtyDayView, { thirtyDayView = false })
                    BfFilterChip("Next 30 Days", thirtyDayView, { thirtyDayView = true })
                }
            }
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, border = BorderStroke(1.dp, SoftBorder), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Demand Index", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                            BfStatusBadge("+${forecast.demandChangePercent}% Projected", BadgeTone.SUCCESS)
                        }
                        Spacer(Modifier.height(12.dp))
                        BfLineTrendChart(
                            labels = points.map { it.label },
                            values = points.map { it.demandIndex.toFloat() }
                        )
                    }
                }
            }
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, border = BorderStroke(1.dp, SoftBorder), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Popular Equipment Categories", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                        forecast.popularCategories.forEach { (category, score) ->
                            Column {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(category.displayName, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text("$score%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                                }
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(SoftBorder)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(score / 100f)
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(ConstructionYellow)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = DeepCharcoal, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Peak Demand Days", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ConstructionYellow)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            forecast.peakDays.joinToString(" · "),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Keep JCB and Excavator listings available mid-week for highest utilization in ${forecast.location}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }
    }
}
