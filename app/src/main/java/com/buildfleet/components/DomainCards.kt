package com.buildfleet.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.buildfleet.R
import com.buildfleet.data.model.AppNotification
import com.buildfleet.data.model.Booking
import com.buildfleet.data.model.BookingStatus
import com.buildfleet.data.model.Equipment
import com.buildfleet.data.model.EquipmentAvailability
import com.buildfleet.data.model.EquipmentCategory
import com.buildfleet.data.model.NotificationType
import com.buildfleet.data.model.OwnerInfo
import com.buildfleet.data.model.formatInr
import com.buildfleet.theme.ConstructionYellow
import com.buildfleet.theme.ConstructionYellowSoft
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.InfoBlue
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.TextPrimary
import com.buildfleet.theme.TextSecondary

@DrawableRes
fun resolveEquipmentDrawable(imageKey: String?, category: EquipmentCategory? = null): Int {
    return when (imageKey?.lowercase()) {
        "jcb" -> R.drawable.eq_jcb
        "excavator" -> R.drawable.eq_excavator
        "tipper" -> R.drawable.eq_tipper
        "crane" -> R.drawable.eq_crane
        "bulldozer" -> R.drawable.eq_bulldozer
        "lorry" -> R.drawable.eq_tipper
        "tractor" -> R.drawable.eq_jcb
        "road_roller" -> R.drawable.eq_bulldozer
        "hero" -> R.drawable.hero_construction
        else -> when (category) {
            EquipmentCategory.JCB, EquipmentCategory.TRACTOR -> R.drawable.eq_jcb
            EquipmentCategory.EXCAVATOR -> R.drawable.eq_excavator
            EquipmentCategory.TIPPER_TRUCK, EquipmentCategory.LORRY -> R.drawable.eq_tipper
            EquipmentCategory.CRANE -> R.drawable.eq_crane
            EquipmentCategory.BULLDOZER, EquipmentCategory.ROAD_ROLLER -> R.drawable.eq_bulldozer
            null -> R.drawable.eq_jcb
        }
    }
}

fun availabilityTone(availability: EquipmentAvailability): BadgeTone = when (availability) {
    EquipmentAvailability.AVAILABLE -> BadgeTone.SUCCESS
    EquipmentAvailability.ON_RENT -> BadgeTone.INFO
    EquipmentAvailability.MAINTENANCE -> BadgeTone.WARNING
}

fun bookingStatusTone(status: BookingStatus): BadgeTone = when (status) {
    BookingStatus.CONFIRMED, BookingStatus.DISPATCHED, BookingStatus.ON_THE_WAY -> BadgeTone.INFO
    BookingStatus.ARRIVED, BookingStatus.IN_PROGRESS -> BadgeTone.GOLD
    BookingStatus.COMPLETED -> BadgeTone.SUCCESS
    BookingStatus.CANCELLED -> BadgeTone.ERROR
}

@Composable
fun BfCategoryCard(
    category: EquipmentCategory,
    selected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) DeepCharcoal else PureWhite,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) ConstructionYellow else SoftBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .width(104.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(resolveEquipmentDrawable(null, category)),
                contentDescription = category.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = category.shortName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) ConstructionYellow else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun BfEquipmentCard(
    equipment: Equipment,
    onClick: () -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SoftBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column {
            Box {
                Image(
                    painter = painterResource(
                        resolveEquipmentDrawable(equipment.imageKeys.firstOrNull(), equipment.category)
                    ),
                    contentDescription = equipment.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (compact) 132.dp else 164.dp)
                )
                BfStatusBadge(
                    label = equipment.availability.label,
                    tone = availabilityTone(equipment.availability),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DeepCharcoal.copy(alpha = 0.88f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = equipment.category.shortName,
                        color = ConstructionYellow,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = equipment.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    BfRatingPill(rating = equipment.rating)
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "${equipment.location} · ${String.format("%.1f", equipment.distanceKm)} km",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BfPriceDisplay(amountInr = equipment.dailyRateInr, suffix = "/day")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (equipment.operatorAvailable) {
                            Icon(
                                Icons.Default.Engineering,
                                contentDescription = "Operator available",
                                tint = InfoBlue,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Operator",
                                style = MaterialTheme.typography.labelSmall,
                                color = InfoBlue,
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Text(
                                text = "Self-operated",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BfBookingCard(
    booking: Booking,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SoftBorder),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = booking.id,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary
                )
                BfStatusBadge(label = booking.status.label, tone = bookingStatusTone(booking.status))
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(
                        resolveEquipmentDrawable(booking.equipmentImageKey, booking.equipmentCategory)
                    ),
                    contentDescription = booking.equipmentName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.equipmentName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarToday, null, tint = TextSecondary, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${booking.startDate} – ${booking.endDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, null, tint = TextSecondary, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = booking.location,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatInr(booking.totalAmountInr),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DeepCharcoal
                    )
                    Text(
                        text = "${booking.days}d",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun BfOwnerCard(owner: OwnerInfo, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, SoftBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BfAvatar(name = owner.businessName, sizeDp = 46)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = owner.businessName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    if (owner.verified) {
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Default.Verified, "Verified", tint = InfoBlue, modifier = Modifier.size(15.dp))
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${owner.location} · ${owner.completedJobs} jobs · ${owner.responseTime}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            BfRatingPill(rating = owner.rating)
        }
    }
}

@Composable
fun BfMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color = ConstructionYellow,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, SoftBorder),
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f))
            ) {
                Icon(icon, contentDescription = null, tint = DeepCharcoal, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = DeepCharcoal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun BfNotificationCard(
    notification: AppNotification,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (notification.type) {
        NotificationType.PAYMENT_RECEIVED, NotificationType.PAYMENT_UPDATE -> Icons.Default.Payments
        NotificationType.VEHICLE_DISPATCHED, NotificationType.VEHICLE_ARRIVED -> Icons.Default.LocalShipping
        NotificationType.AI_RECOMMENDATION -> Icons.Default.SmartToy
        NotificationType.NEW_RENTAL_REQUEST -> Icons.Default.Build
        else -> Icons.Default.Notifications
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (notification.isRead) PureWhite else ConstructionYellowSoft.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, if (notification.isRead) SoftBorder else ConstructionYellow.copy(alpha = 0.6f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (notification.isRead) SoftBorder.copy(alpha = 0.6f) else ConstructionYellow)
            ) {
                Icon(icon, contentDescription = null, tint = DeepCharcoal, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notification.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = notification.timestampLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            if (!notification.isRead) {
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(DeepCharcoal)
                        .align(Alignment.CenterVertically)
                )
            }
        }
    }
}
