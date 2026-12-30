package com.buildfleet.presentation.owner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BadgeTone
import com.buildfleet.components.BfPrimaryButton
import com.buildfleet.components.BfSecondaryButton
import com.buildfleet.components.BfStatusBadge
import com.buildfleet.components.BfTextField
import com.buildfleet.components.BfTopBar
import com.buildfleet.data.model.RentalProgress
import com.buildfleet.data.model.WorkProgressStatus
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.TextPrimary
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite
import java.util.Locale

@Composable
fun RentalProgressScreen(
    jobs: List<RentalProgress>,
    onStartWork: (RentalProgress) -> Unit,
    onLogProgress: (RentalProgress, Double, String) -> Unit,
    onCompleteShift: (RentalProgress, String) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = WarmOffWhite,
        topBar = { BfTopBar(title = "Work Progress Tracker", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(jobs, key = { it.id }) { job ->
                var hoursText by remember(job.id) { mutableStateOf("1.5") }
                var noteText by remember(job.id) { mutableStateOf("") }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, SoftBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(job.jobTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal, modifier = Modifier.weight(1f))
                            val tone = when (job.status) {
                                WorkProgressStatus.SCHEDULED -> BadgeTone.INFO
                                WorkProgressStatus.STARTED -> BadgeTone.GOLD
                                WorkProgressStatus.PAUSED -> BadgeTone.WARNING
                                WorkProgressStatus.COMPLETED -> BadgeTone.SUCCESS
                            }
                            BfStatusBadge(job.status.label, tone)
                        }
                        Text(job.equipmentName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Text(job.worksiteAddress, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text(
                            "Shift: ${job.startTime} – ${job.endTime} · Logged: ${String.format(Locale.ENGLISH, "%.1f", job.totalWorkingHours)} hrs",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = DeepCharcoal
                        )
                        Text("Latest Note: ${job.operatorNotes}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)

                        if (job.status != WorkProgressStatus.COMPLETED) {
                            HorizontalDivider(color = SoftBorder)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                BfTextField(
                                    value = hoursText,
                                    onValueChange = { hoursText = it },
                                    label = "Add Hrs",
                                    keyboardType = KeyboardType.Decimal,
                                    modifier = Modifier.weight(0.35f)
                                )
                                BfTextField(
                                    value = noteText,
                                    onValueChange = { noteText = it },
                                    label = "Operator Note",
                                    placeholder = "e.g., Foundation 70% done",
                                    modifier = Modifier.weight(0.65f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                if (job.status == WorkProgressStatus.SCHEDULED) {
                                    BfPrimaryButton("Start Work", { onStartWork(job) }, modifier = Modifier.weight(1f))
                                } else {
                                    BfPrimaryButton(
                                        "Log Progress",
                                        {
                                            val hrs = hoursText.toDoubleOrNull() ?: 0.0
                                            onLogProgress(job, hrs, noteText)
                                            noteText = ""
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    BfSecondaryButton(
                                        "Complete Shift",
                                        {
                                            onCompleteShift(job, noteText)
                                            noteText = ""
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        if (job.history.isNotEmpty()) {
                            HorizontalDivider(color = SoftBorder)
                            Text("Progress History", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                            job.history.reversed().take(4).forEach { entry ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${entry.timestamp} · ${entry.note}", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.weight(1f))
                                    if (entry.hoursLogged > 0) {
                                        Text("+${entry.hoursLogged}h", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
