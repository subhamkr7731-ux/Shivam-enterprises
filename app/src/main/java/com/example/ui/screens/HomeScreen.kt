package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlarmAdd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BusinessConstants
import com.example.data.CleaningPlan
import com.example.data.ReminderEntity
import com.example.data.ServiceCity
import com.example.ui.SolarUiState
import com.example.ui.components.DrawableAsyncImage
import com.example.ui.components.StatusPill
import com.example.ui.theme.SolarDiamond
import com.example.ui.theme.SolarDiamondContainer
import com.example.ui.theme.SolarDiamondOnContainer
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldContainer
import com.example.ui.theme.SolarEmeraldOnContainer
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldBright
import com.example.ui.theme.SolarGoldContainer
import com.example.ui.theme.SolarGoldOnContainer
import com.example.ui.theme.SolarNavy
import com.example.ui.theme.SolarNavyDeep
import com.example.util.SolarActions

@Composable
fun HomeScreen(
    uiState: SolarUiState,
    onSelectCity: (ServiceCity) -> Unit,
    onBookPlan: (CleaningPlan) -> Unit,
    onOpenSchedule: () -> Unit,
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onSendLocationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Branded Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        DrawableAsyncImage(
                            resId = R.drawable.ic_solar_safai_icon,
                            contentDescription = "Solar Safai Logo",
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Column {
                            Text(
                                text = "Solar Safai",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = BusinessConstants.ENTERPRISE_NAME,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        onClick = onCallClick,
                        shape = RoundedCornerShape(999.dp),
                        color = SolarEmeraldContainer,
                        contentColor = SolarEmeraldOnContainer,
                        border = BorderStroke(1.dp, SolarEmerald.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("home_call_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = "Call Shivam Enterprises",
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = BusinessConstants.PHONE_NUMBER,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Hero Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(SolarNavyDeep)
                ) {
                    DrawableAsyncImage(
                        resId = R.drawable.img_solar_hero,
                        contentDescription = "Clean rooftop solar panels",
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        SolarNavyDeep.copy(alpha = 0.20f),
                                        SolarNavyDeep.copy(alpha = 0.65f),
                                        SolarNavyDeep.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatusPill(
                            text = "PATNA • ARWAL • ARA • AURANGABAD",
                            containerColor = SolarGoldBright.copy(alpha = 0.95f),
                            contentColor = SolarNavyDeep,
                            icon = Icons.Rounded.Bolt
                        )
                        Text(
                            text = "Sparkling Panels,\nMaximum Power",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onBookPlan(CleaningPlan.GOLD) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SolarGoldBright,
                                    contentColor = SolarNavyDeep
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("hero_book_now_button")
                            ) {
                                Text(
                                    text = "1-Click Book",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                onClick = onSendLocationClick,
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                contentColor = Color.White,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("hero_send_location_button")
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.GpsFixed,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Send Location",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }

                // Service Area Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Select Service Area",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ServiceCity.entries.forEach { city ->
                            val selected = uiState.preferredCity == city
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCity(city) },
                                label = {
                                    Text(
                                        text = city.displayName,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("home_city_${city.name.lowercase()}")
                            )
                        }
                    }
                }

                // Plans Section Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "Choose Cleaning Plan",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "Available in ${uiState.preferredCity.displayName} • Online UPI or Cash",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Adaptive Gold & Diamond Cards
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val useTwoColumns = maxWidth >= 600.dp
                    if (useTwoColumns) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            PlanShowcaseCard(
                                plan = CleaningPlan.GOLD,
                                imageRes = R.drawable.img_plan_gold,
                                onBookClick = { onBookPlan(CleaningPlan.GOLD) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("plan_card_gold")
                            )
                            PlanShowcaseCard(
                                plan = CleaningPlan.DIAMOND,
                                imageRes = R.drawable.img_plan_diamond,
                                onBookClick = { onBookPlan(CleaningPlan.DIAMOND) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("plan_card_diamond")
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            PlanShowcaseCard(
                                plan = CleaningPlan.GOLD,
                                imageRes = R.drawable.img_plan_gold,
                                onBookClick = { onBookPlan(CleaningPlan.GOLD) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("plan_card_gold")
                            )
                            PlanShowcaseCard(
                                plan = CleaningPlan.DIAMOND,
                                imageRes = R.drawable.img_plan_diamond,
                                onBookClick = { onBookPlan(CleaningPlan.DIAMOND) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("plan_card_diamond")
                            )
                        }
                    }
                }

                // Reminder Highlight Card
                NextReminderCard(
                    reminder = uiState.nextEnabledReminder,
                    onOpenSchedule = onOpenSchedule
                )

                // Shivam Enterprises Trust Card
                Surface(
                    color = SolarNavy,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = BusinessConstants.ENTERPRISE_NAME,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "Patna • Arwal • Ara • Aurangabad",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                            StatusPill(
                                text = "TRUSTED",
                                containerColor = SolarGoldBright,
                                contentColor = SolarNavyDeep
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onCallClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = SolarNavy
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_footer_call_button")
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Call Now", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = onWhatsAppClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SolarEmerald,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_footer_whatsapp_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("WhatsApp", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanShowcaseCard(
    plan: CleaningPlan,
    imageRes: Int,
    onBookClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGold = plan == CleaningPlan.GOLD
    val accent = if (isGold) SolarGold else SolarDiamond
    val badgeBg = if (isGold) SolarGoldContainer else SolarDiamondContainer
    val badgeFg = if (isGold) SolarGoldOnContainer else SolarDiamondOnContainer

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                DrawableAsyncImage(
                    resId = imageRes,
                    contentDescription = "${plan.title} solar panel cleaning",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                            )
                        )
                )
                StatusPill(
                    text = plan.badge,
                    containerColor = badgeBg,
                    contentColor = badgeFg,
                    icon = if (isGold) Icons.Rounded.Star else Icons.Rounded.Diamond,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent,
                    contentColor = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "₹${plan.priceInr}",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = plan.title,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = plan.durationLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = plan.shortSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    plan.features.forEach { feature ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = feature,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))
                Button(
                    onClick = onBookClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag(if (isGold) "book_gold_button" else "book_diamond_button")
                ) {
                    Text(
                        text = "Book ${plan.title} • ₹${plan.priceInr}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun NextReminderCard(
    reminder: ReminderEntity?,
    onOpenSchedule: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(SolarGoldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (reminder != null) Icons.Rounded.NotificationsActive else Icons.Rounded.AlarmAdd,
                    contentDescription = null,
                    tint = SolarGoldOnContainer,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (reminder != null) {
                        "Next Alert • ${SolarActions.formatDaysRemaining(reminder.triggerAtMillis)}"
                    } else {
                        "Cleaning Reminder"
                    },
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = reminder?.let {
                        "${it.title} (${SolarActions.formatShortDate(it.triggerAtMillis)})"
                    } ?: "Schedule monthly safai alerts to boost solar output.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            OutlinedButton(
                onClick = onOpenSchedule,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("home_schedule_cta")
            ) {
                Text(if (reminder != null) "Manage" else "Set")
            }
        }
    }
}
