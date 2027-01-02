package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.BookingEntity
import com.example.data.BookingStatus
import com.example.data.CleaningPlan
import com.example.data.PaymentStatus
import com.example.ui.BookingFilter
import com.example.ui.SolarUiState
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.SolarDiamond
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldContainer
import com.example.ui.theme.SolarEmeraldOnContainer
import com.example.ui.theme.SolarGold
import com.example.util.SolarActions

@Composable
fun BookingsScreen(
    uiState: SolarUiState,
    onSelectFilter: (BookingFilter) -> Unit,
    onBookNewClick: () -> Unit,
    onPayUpiClick: (BookingEntity) -> Unit,
    onSendWhatsAppClick: (BookingEntity) -> Unit,
    onOpenMapClick: (BookingEntity) -> Unit,
    onMarkCompletedClick: (Int) -> Unit,
    onDeleteBookingClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "My Bookings",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "Track slots, UPI status & share GPS pin anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onBookNewClick,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("bookings_new_button")
                    ) {
                        Text("Book")
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BookingFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = uiState.bookingFilter == filter,
                            onClick = { onSelectFilter(filter) },
                            label = { Text(filter.label) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("bookings_filter_${filter.name.lowercase()}")
                        )
                    }
                }

                if (uiState.filteredBookings.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "No Bookings Here Yet",
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Book Gold Safai (₹599) or Diamond Safai (₹799) in one click.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = onBookNewClick,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("bookings_empty_cta")
                        ) {
                            Text("Book Solar Safai Now")
                        }
                    }
                }
            }
        }

        items(uiState.filteredBookings, key = { it.id }) { booking ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp)
            ) {
                BookingHistoryCard(
                    booking = booking,
                    onPayUpiClick = { onPayUpiClick(booking) },
                    onSendWhatsAppClick = { onSendWhatsAppClick(booking) },
                    onOpenMapClick = { onOpenMapClick(booking) },
                    onMarkCompletedClick = { onMarkCompletedClick(booking.id) },
                    onDeleteClick = { onDeleteBookingClick(booking.id) }
                )
            }
        }
    }
}

@Composable
private fun BookingHistoryCard(
    booking: BookingEntity,
    onPayUpiClick: () -> Unit,
    onSendWhatsAppClick: () -> Unit,
    onOpenMapClick: () -> Unit,
    onMarkCompletedClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val accent = if (booking.plan == CleaningPlan.GOLD) SolarGold else SolarDiamond
    val isCompleted = booking.status == BookingStatus.COMPLETED

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("booking_card_${booking.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${booking.plan.title} • ₹${booking.amountInr}",
                            style = MaterialTheme.typography.titleLarge,
                            color = accent
                        )
                        if (isCompleted) {
                            StatusPill(
                                text = "DONE",
                                containerColor = SolarEmeraldContainer,
                                contentColor = SolarEmeraldOnContainer,
                                icon = Icons.Rounded.CheckCircle
                            )
                        }
                    }
                    Text(
                        text = "Ref ${booking.referenceCode} • ${booking.city.displayName} • ${booking.panelSizeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PaymentStatusBadge(booking.paymentStatus)
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${SolarActions.formatDate(booking.scheduledDateMillis)}  |  ${booking.timeSlot.label}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (booking.addressText.isNotBlank()) {
                    Text(
                        text = booking.addressText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (booking.latitude != null && booking.longitude != null) {
                    TextButton(
                        onClick = onOpenMapClick,
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Open Attached GPS Pin")
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onSendWhatsAppClick,
                    colors = ButtonDefaults.buttonColors(containerColor = SolarEmerald, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("booking_whatsapp_${booking.id}")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("WhatsApp", maxLines = 1)
                }
                if (booking.paymentStatus != PaymentStatus.PAID) {
                    OutlinedButton(
                        onClick = onPayUpiClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("booking_pay_${booking.id}")
                    ) {
                        Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pay UPI", maxLines = 1)
                    }
                } else if (!isCompleted) {
                    OutlinedButton(
                        onClick = onMarkCompletedClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Mark Done")
                    }
                }
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.testTag("booking_delete_${booking.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete booking",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
