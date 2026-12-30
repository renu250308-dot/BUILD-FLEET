package com.buildfleet.presentation.onboarding

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.buildfleet.R
import com.buildfleet.components.BfPrimaryButton
import com.buildfleet.components.BfSecondaryButton
import com.buildfleet.components.BfTopBar
import com.buildfleet.data.model.UserRole
import com.buildfleet.theme.ConstructionYellow
import com.buildfleet.theme.ConstructionYellowSoft
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.TextPrimary
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 650),
        label = "splash_alpha"
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(1450)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepCharcoal),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .alpha(alpha)
                .padding(32.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ConstructionYellow,
                modifier = Modifier.size(88.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Construction,
                        contentDescription = "BuildFleet Logo",
                        tint = DeepCharcoal,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "BuildFleet",
                style = MaterialTheme.typography.displaySmall,
                color = PureWhite,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Heavy Equipment. Less Heavy Lifting.",
                style = MaterialTheme.typography.bodyMedium,
                color = ConstructionYellow,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(40.dp))
            CircularProgressIndicator(
                color = ConstructionYellow,
                trackColor = PureWhite.copy(alpha = 0.2f),
                strokeWidth = 3.dp,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onLogin: () -> Unit,
    onCreateAccount: () -> Unit,
    onDemoCustomer: () -> Unit,
    onDemoOwner: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.hero_construction),
                contentDescription = "Heavy construction equipment fleet",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                DeepCharcoal.copy(alpha = 0.35f),
                                DeepCharcoal.copy(alpha = 0.78f)
                            )
                        )
                    )
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .systemBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ConstructionYellow,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Construction, null, tint = DeepCharcoal, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    "BuildFleet",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
            ) {
                Surface(shape = RoundedCornerShape(8.dp), color = ConstructionYellow) {
                    Text(
                        "AI-POWERED MARKETPLACE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = DeepCharcoal,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Heavy Equipment.\nLess Heavy Lifting.",
                    style = MaterialTheme.typography.displaySmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Rent verified JCBs, excavators, tippers, and cranes across Sriperumbudur, Chennai, and Bengaluru — or grow your fleet earnings.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
            Spacer(Modifier.height(22.dp))
            BfPrimaryButton(
                text = "Get Started",
                onClick = onGetStarted,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BfSecondaryButton(
                    text = "Login",
                    onClick = onLogin,
                    modifier = Modifier.weight(1f)
                )
                BfSecondaryButton(
                    text = "Create Account",
                    onClick = onCreateAccount,
                    darkStyle = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(24.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Instant Demo Access",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DeepCharcoal
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Explore full customer & owner flows with pre-loaded Indian construction data.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        DemoEntryTile(
                            title = "Arjun Mehta",
                            subtitle = "Demo Customer",
                            icon = Icons.Default.Engineering,
                            onClick = onDemoCustomer,
                            modifier = Modifier.weight(1f)
                        )
                        DemoEntryTile(
                            title = "Sree Balaji",
                            subtitle = "Demo Owner",
                            icon = Icons.Default.LocalShipping,
                            onClick = onDemoOwner,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DemoEntryTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ConstructionYellowSoft.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, ConstructionYellow.copy(alpha = 0.6f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(DeepCharcoal)
            ) {
                Icon(icon, null, tint = ConstructionYellow, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
            }
        }
    }
}

@Composable
fun RoleSelectionScreen(
    selectedRole: UserRole,
    onSelectRole: (UserRole) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
    ) {
        BfTopBar(title = "Choose Your Workspace", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(
                "How will you use BuildFleet?",
                style = MaterialTheme.typography.headlineMedium,
                color = DeepCharcoal,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "You can switch between Customer and Vehicle Owner anytime from your Profile.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(Modifier.height(22.dp))
            RoleCard(
                role = UserRole.CUSTOMER,
                title = "Customer",
                description = "Find equipment, compare rates, use AI matching, book vehicles, and track rentals.",
                highlights = listOf("Discover verified nearby machines", "Smart AI equipment assistant", "Live simulated rental timeline"),
                icon = Icons.Default.Engineering,
                selected = selectedRole == UserRole.CUSTOMER,
                onClick = { onSelectRole(UserRole.CUSTOMER) }
            )
            Spacer(Modifier.height(16.dp))
            RoleCard(
                role = UserRole.OWNER,
                title = "Vehicle Owner",
                description = "List your fleet, accept rental requests, track shift hours, and optimize earnings.",
                highlights = listOf("Fleet & availability control", "Smart pricing & demand forecasts", "Monthly payouts & revenue charts"),
                icon = Icons.Default.Build,
                selected = selectedRole == UserRole.OWNER,
                onClick = { onSelectRole(UserRole.OWNER) }
            )
            Spacer(Modifier.height(28.dp))
            BfPrimaryButton(
                text = "Continue as ${selectedRole.label}",
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RoleCard(
    role: UserRole,
    title: String,
    description: String,
    highlights: List<String>,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) ConstructionYellow else SoftBorder),
        shadowElevation = if (selected) 4.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) ConstructionYellow else ConstructionYellowSoft)
                ) {
                    Icon(icon, contentDescription = title, tint = DeepCharcoal, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(
                        if (role == UserRole.CUSTOMER) "Contractors & Builders" else "Fleet Operators & Contractors",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                if (selected) {
                    Icon(Icons.Default.CheckCircle, "Selected", tint = DeepCharcoal, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Spacer(Modifier.height(10.dp))
            highlights.forEach { bullet ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF5B800))
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(bullet, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }
            }
        }
    }
}
