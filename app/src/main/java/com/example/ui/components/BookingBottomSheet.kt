package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BusinessConstants
import com.example.data.CleaningPlan
import com.example.data.PaymentMethod
import com.example.data.ServiceCity
import com.example.data.TimeSlot
import com.example.ui.BookingDraft
import com.example.ui.defaultNextMorningMillis
import com.example.ui.theme.SolarDiamond
import com.example.ui.theme.SolarDiamondContainer
import com.example.ui.theme.SolarDiamondOnContainer
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldContainer
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldContainer
import com.example.ui.theme.SolarGoldOnContainer
import com.example.util.SolarActions

private val PANEL_SIZE_OPTIONS = listOf("1–3 kW", "3–5 kW", "5–10 kW", "10+ kW")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingBottomSheet(
    draft: BookingDraft,
    merchantUpiId: String,
    isFetchingLocation: Boolean,
    locationError: String?,
    onDraftChange: ((BookingDraft) -> BookingDraft) -> Unit,
    onRequestLocation: () -> Unit,
    onConfirmBooking: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = draft.scheduledDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { picked ->
                            onDraftChange { it.copy(scheduledDateMillis = picked) }
                        }
                        showDatePicker = false
                    }
                ) { Text("Select") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Book Solar Safai",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "${BusinessConstants.ENTERPRISE_NAME} • ${BusinessConstants.PHONE_NUMBER}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 1. Plan Selection (Gold 599 vs Diamond 799)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PlanSelectorTile(
                    plan = CleaningPlan.GOLD,
                    selected = draft.plan == CleaningPlan.GOLD,
                    onClick = { onDraftChange { it.copy(plan = CleaningPlan.GOLD) } },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_select_gold")
                )
                PlanSelectorTile(
                    plan = CleaningPlan.DIAMOND,
                    selected = draft.plan == CleaningPlan.DIAMOND,
                    onClick = { onDraftChange { it.copy(plan = CleaningPlan.DIAMOND) } },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_select_diamond")
                )
            }

            // 2. Service City
            SectionLabel(text = "Service City")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ServiceCity.entries.forEach { city ->
                    FilterChip(
                        selected = draft.city == city,
                        onClick = { onDraftChange { it.copy(city = city) } },
                        label = { Text(city.displayName) },
                        leadingIcon = if (draft.city == city) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        modifier = Modifier.testTag("sheet_city_${city.name.lowercase()}")
                    )
                }
            }

            // 3. Date & Time Slot
            SectionLabel(text = "Cleaning Date & Timing", icon = Icons.Rounded.Schedule)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val today = remember { defaultNextMorningMillis(0) }
                val tomorrow = remember { defaultNextMorningMillis(1) }
                val dayAfter = remember { defaultNextMorningMillis(2) }
                DateQuickChip("Today", draft.scheduledDateMillis, today) {
                    onDraftChange { it.copy(scheduledDateMillis = today) }
                }
                DateQuickChip("Tomorrow", draft.scheduledDateMillis, tomorrow) {
                    onDraftChange { it.copy(scheduledDateMillis = tomorrow) }
                }
                DateQuickChip(SolarActions.formatShortDate(dayAfter), draft.scheduledDateMillis, dayAfter) {
                    onDraftChange { it.copy(scheduledDateMillis = dayAfter) }
                }
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("sheet_pick_date_button")
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(SolarActions.formatShortDate(draft.scheduledDateMillis))
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimeSlot.entries.forEach { slot ->
                    FilterChip(
                        selected = draft.timeSlot == slot,
                        onClick = { onDraftChange { it.copy(timeSlot = slot) } },
                        label = { Text(slot.label) },
                        modifier = Modifier.testTag("sheet_slot_${slot.name.lowercase()}")
                    )
                }
            }

            // 4. System Size
            SectionLabel(text = "Solar Capacity")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PANEL_SIZE_OPTIONS.forEach { sizeLabel ->
                    FilterChip(
                        selected = draft.panelSizeLabel == sizeLabel,
                        onClick = { onDraftChange { it.copy(panelSizeLabel = sizeLabel) } },
                        label = { Text(sizeLabel) }
                    )
                }
            }

            // 5. Location Sharing
            Surface(
                color = if (draft.capturedLocation != null) SolarEmeraldContainer else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    if (draft.capturedLocation != null) SolarEmerald else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = if (draft.capturedLocation != null) SolarEmerald else MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = if (draft.capturedLocation != null) "GPS Pin Attached" else "Attach Your Live Location",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = draft.capturedLocation?.let {
                                        it.resolvedAddress.ifBlank { it.shortCoords }
                                    } ?: "Helps our team reach your rooftop fast.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = onRequestLocation,
                            enabled = !isFetchingLocation,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("sheet_fetch_location_button")
                        ) {
                            if (isFetchingLocation) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(Icons.Rounded.GpsFixed, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (draft.capturedLocation != null) "Update" else "GPS")
                            }
                        }
                    }
                    if (!locationError.isNullOrBlank()) {
                        Text(
                            text = locationError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // 6. Customer Details (optional for true 1-click speed!)
            OutlinedTextField(
                value = draft.addressText,
                onValueChange = { value -> onDraftChange { it.copy(addressText = value) } },
                label = { Text("Landmark / Street Address (Optional)") },
                placeholder = { Text("Near Main Road, ${draft.city.displayName}") },
                singleLine = false,
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sheet_address_input")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = draft.customerName,
                    onValueChange = { value -> onDraftChange { it.copy(customerName = value) } },
                    label = { Text("Your Name") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_name_input")
                )
                OutlinedTextField(
                    value = draft.customerPhone,
                    onValueChange = { value -> onDraftChange { it.copy(customerPhone = value.filter { ch -> ch.isDigit() }.take(10)) } },
                    label = { Text("Mobile") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_phone_input")
                )
            }

            // 7. Payment Option
            SectionLabel(text = "Payment Option", icon = Icons.Rounded.Payments)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PaymentMethod.entries.forEach { method ->
                    val selected = draft.paymentMethod == method
                    Surface(
                        onClick = { onDraftChange { it.copy(paymentMethod = method) } },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) SolarDiamond else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .testTag("sheet_pay_${method.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = method.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) SolarDiamondOnContainer else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (method == PaymentMethod.UPI_ONLINE) "GPay / PhonePe / Paytm" else "Cash or UPI at visit",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            if (draft.paymentMethod == PaymentMethod.UPI_ONLINE) {
                Text(
                    text = "Payee UPI: $merchantUpiId (${BusinessConstants.ENTERPRISE_NAME}). You can update this in Contact tab.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 8. Auto Reminder Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Set visit reminder", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Get a phone notification before your cleaning slot.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = draft.autoAddReminder,
                    onCheckedChange = { checked -> onDraftChange { it.copy(autoAddReminder = checked) } },
                    modifier = Modifier.testTag("sheet_auto_reminder_switch")
                )
            }

            // Primary Submit CTA
            val buttonColor = if (draft.plan == CleaningPlan.GOLD) SolarGold else SolarDiamond
            Button(
                onClick = onConfirmBooking,
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("sheet_confirm_booking_button")
            ) {
                Text(
                    text = if (draft.paymentMethod == PaymentMethod.UPI_ONLINE) {
                        "Book & Pay ₹${draft.plan.priceInr} via UPI"
                    } else {
                        "Confirm ${draft.plan.title} • ₹${draft.plan.priceInr}"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PlanSelectorTile(
    plan: CleaningPlan,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (plan == CleaningPlan.GOLD) SolarGold else SolarDiamond
    val container = if (plan == CleaningPlan.GOLD) SolarGoldContainer else SolarDiamondContainer
    val onContainer = if (plan == CleaningPlan.GOLD) SolarGoldOnContainer else SolarDiamondOnContainer

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) container else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accent else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (plan == CleaningPlan.GOLD) Icons.Rounded.Star else Icons.Rounded.Diamond,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = plan.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) onContainer else MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "₹${plan.priceInr}",
                style = MaterialTheme.typography.headlineMedium,
                color = if (selected) onContainer else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = plan.durationLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DateQuickChip(
    label: String,
    selectedMillis: Long,
    chipMillis: Long,
    onClick: () -> Unit
) {
    val isSameDay = SolarActions.formatShortDate(selectedMillis) == SolarActions.formatShortDate(chipMillis)
    FilterChip(
        selected = isSameDay,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors()
    )
}

@Composable
private fun SectionLabel(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
