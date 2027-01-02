package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.BookingEntity
import com.example.data.BusinessConstants
import com.example.data.PaymentStatus
import com.example.ui.theme.SolarDiamond
import com.example.ui.theme.SolarDiamondContainer
import com.example.ui.theme.SolarDiamondOnContainer
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldContainer
import com.example.ui.theme.SolarEmeraldOnContainer
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldContainer
import com.example.ui.theme.SolarGoldOnContainer
import com.example.util.SolarActions

@Composable
fun DrawableAsyncImage(
    resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: androidx.compose.ui.layout.ContentScale = androidx.compose.ui.layout.ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(resId)
    } else {
        null
    }
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PaymentStatusBadge(status: PaymentStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        PaymentStatus.PAID -> SolarEmeraldContainer to SolarEmeraldOnContainer
        PaymentStatus.INITIATED -> SolarDiamondContainer to SolarDiamondOnContainer
        PaymentStatus.PAY_AT_VISIT -> SolarGoldContainer to SolarGoldOnContainer
        PaymentStatus.PENDING -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
    }
    StatusPill(
        text = status.label.uppercase(),
        containerColor = bg,
        contentColor = fg,
        modifier = modifier
    )
}

@Composable
fun BookingConfirmationDialog(
    booking: BookingEntity,
    onSendWhatsApp: () -> Unit,
    onShare: () -> Unit,
    onPayUpiNow: () -> Unit,
    onCallNow: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(SolarEmeraldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Booking Confirmed",
                    tint = SolarEmerald,
                    modifier = Modifier.size(32.dp)
                )
            }
        },
        title = {
            Text(
                text = "Booking Saved!",
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Share your booking & location with ${BusinessConstants.ENTERPRISE_NAME} (${BusinessConstants.PHONE_NUMBER}) to confirm arrival.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${booking.plan.title} • ₹${booking.amountInr}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            PaymentStatusBadge(booking.paymentStatus)
                        }
                        Text(
                            text = "Ref: ${booking.referenceCode} • ${booking.city.displayName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${SolarActions.formatDate(booking.scheduledDateMillis)} • ${booking.timeSlot.label}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (booking.latitude != null && booking.longitude != null) {
                            Text(
                                text = "GPS location attached",
                                style = MaterialTheme.typography.labelMedium,
                                color = SolarEmerald
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Button(
                    onClick = onSendWhatsApp,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SolarEmerald,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_send_whatsapp_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Send Booking on WhatsApp")
                }
                if (booking.paymentStatus != PaymentStatus.PAID) {
                    OutlinedButton(
                        onClick = onPayUpiNow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("confirm_pay_upi_button")
                    ) {
                        Text("Pay ₹${booking.amountInr} Online (UPI)", color = SolarDiamond)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCallNow,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("confirm_call_button")
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Call")
                    }
                    OutlinedButton(
                        onClick = onShare,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("confirm_share_button")
                    ) {
                        Text("Share")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("confirm_done_button")
            ) {
                Text("Done")
            }
        }
    )
}
