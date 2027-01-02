package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.Geocoder
import android.location.Location
import android.net.Uri
import android.os.Build
import android.widget.Toast
import com.example.data.BookingEntity
import com.example.data.BusinessConstants
import com.example.data.PaymentStatus
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume

data class CapturedLocation(
    val latitude: Double,
    val longitude: Double,
    val resolvedAddress: String
) {
    val mapsUrl: String
        get() = "https://maps.google.com/?q=${"%.6f".format(Locale.US, latitude)},${"%.6f".format(Locale.US, longitude)}"

    val shortCoords: String
        get() = "${"%.5f".format(Locale.US, latitude)}, ${"%.5f".format(Locale.US, longitude)}"
}

enum class UpiResult {
    SUCCESS,
    SUBMITTED,
    FAILURE,
    CANCELLED
}

object SolarActions {
    fun dialShivamEnterprises(context: Context) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${BusinessConstants.PHONE_NUMBER}"))
        safeStart(context, intent, "Unable to open phone dialer")
    }

    fun sendWhatsAppMessage(context: Context, message: String) {
        val encoded = Uri.encode(message)
        val waUri = Uri.parse("https://wa.me/${BusinessConstants.WHATSAPP_NUMBER}?text=$encoded")
        val waIntent = Intent(Intent.ACTION_VIEW, waUri)
        val launched = runCatching {
            context.startActivity(waIntent)
            true
        }.getOrDefault(false)
        if (!launched) {
            shareText(context, message, "Send booking to Shivam Enterprises")
        }
    }

    fun sendSmsToShivam(context: Context, message: String) {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${BusinessConstants.PHONE_NUMBER}")).apply {
            putExtra("sms_body", message)
        }
        safeStart(context, intent, "Unable to open SMS app")
    }

    fun shareText(context: Context, text: String, chooserTitle: String = "Share Solar Safai details") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        safeStart(context, Intent.createChooser(intent, chooserTitle), "Unable to share")
    }

    fun openMapsLink(context: Context, lat: Double, lng: Double) {
        val uri = Uri.parse("https://maps.google.com/?q=$lat,$lng")
        safeStart(context, Intent(Intent.ACTION_VIEW, uri), "No maps app available")
    }

    fun buildUpiPaymentIntent(
        upiId: String,
        amountInr: Int,
        note: String,
        txnRef: String
    ): Intent {
        val cleanUpi = upiId.trim().ifBlank { BusinessConstants.DEFAULT_UPI_ID }
        val uri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", cleanUpi)
            .appendQueryParameter("pn", BusinessConstants.ENTERPRISE_NAME)
            .appendQueryParameter("tr", txnRef)
            .appendQueryParameter("tn", note)
            .appendQueryParameter("am", "$amountInr.00")
            .appendQueryParameter("cu", "INR")
            .build()
        return Intent(Intent.ACTION_VIEW, uri)
    }

    fun hasUpiApp(context: Context, intent: Intent): Boolean {
        return intent.resolveActivity(context.packageManager) != null
    }

    fun parseUpiResponse(resultData: Intent?): Pair<UpiResult, String> {
        val raw = resultData?.getStringExtra("response").orEmpty()
        if (raw.isBlank()) {
            return UpiResult.CANCELLED to "Payment not completed yet."
        }
        val params = raw.split("&").mapNotNull { pair ->
            val idx = pair.indexOf('=')
            if (idx > 0) {
                pair.substring(0, idx).lowercase(Locale.ROOT) to pair.substring(idx + 1)
            } else {
                null
            }
        }.toMap()
        val status = params["status"]?.lowercase(Locale.ROOT).orEmpty()
        val txnId = params["txnid"] ?: params["txnref"].orEmpty()
        return when (status) {
            "success" -> UpiResult.SUCCESS to if (txnId.isNotBlank()) "Payment confirmed (Txn: $txnId)" else "Payment confirmed!"
            "submitted", "pending" -> UpiResult.SUBMITTED to "UPI payment submitted. Waiting for bank confirmation."
            "failure", "failed" -> UpiResult.FAILURE to "Payment failed. You can retry or pay after service."
            else -> UpiResult.CANCELLED to "Payment cancelled."
        }
    }

    fun formatBookingMessage(booking: BookingEntity): String {
        val locationLine = if (booking.latitude != null && booking.longitude != null) {
            "GPS Location: https://maps.google.com/?q=${"%.6f".format(Locale.US, booking.latitude)},${"%.6f".format(Locale.US, booking.longitude)}"
        } else {
            "GPS Location: Not attached"
        }
        val paymentText = when (booking.paymentStatus) {
            PaymentStatus.PAID -> "PAID (₹${booking.amountInr} Online)"
            PaymentStatus.INITIATED -> "UPI Initiated (₹${booking.amountInr})"
            PaymentStatus.PAY_AT_VISIT -> "Pay After Service (₹${booking.amountInr})"
            PaymentStatus.PENDING -> "Pending (₹${booking.amountInr})"
        }
        return buildString {
            appendLine("Solar Safai Booking - ${BusinessConstants.ENTERPRISE_NAME}")
            appendLine("Ref: ${booking.referenceCode}")
            appendLine("Plan: ${booking.plan.title} (₹${booking.amountInr})")
            appendLine("City: ${booking.city.displayName}")
            appendLine("Schedule: ${formatDate(booking.scheduledDateMillis)} | ${booking.timeSlot.label}")
            appendLine("System Size: ${booking.panelSizeLabel}")
            if (booking.customerName.isNotBlank()) appendLine("Name: ${booking.customerName}")
            if (booking.customerPhone.isNotBlank()) appendLine("Phone: ${booking.customerPhone}")
            if (booking.addressText.isNotBlank()) appendLine("Address: ${booking.addressText}")
            appendLine(locationLine)
            appendLine("Payment: $paymentText")
            if (booking.notes.isNotBlank()) appendLine("Notes: ${booking.notes}")
        }.trim()
    }

    fun formatLocationOnlyMessage(
        location: CapturedLocation,
        cityName: String,
        customerName: String,
        customerPhone: String,
        manualAddress: String
    ): String {
        return buildString {
            appendLine("My Solar Cleaning Location - ${BusinessConstants.ENTERPRISE_NAME}")
            appendLine("City: $cityName")
            if (customerName.isNotBlank()) appendLine("Name: $customerName")
            if (customerPhone.isNotBlank()) appendLine("Phone: $customerPhone")
            val addr = manualAddress.ifBlank { location.resolvedAddress }
            if (addr.isNotBlank()) appendLine("Address: $addr")
            appendLine("Coordinates: ${location.shortCoords}")
            appendLine("Google Maps: ${location.mapsUrl}")
        }.trim()
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): Result<CapturedLocation> {
        val fused = LocationServices.getFusedLocationProviderClient(context)
        val location: Location? = suspendCancellableCoroutine { cont ->
            val tokenSource = CancellationTokenSource()
            cont.invokeOnCancellation { tokenSource.cancel() }
            fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token)
                .addOnSuccessListener { fresh ->
                    if (fresh != null) {
                        if (cont.isActive) cont.resume(fresh)
                    } else {
                        fused.lastLocation
                            .addOnSuccessListener { cached ->
                                if (cont.isActive) cont.resume(cached)
                            }
                            .addOnFailureListener {
                                if (cont.isActive) cont.resume(null)
                            }
                    }
                }
                .addOnFailureListener {
                    fused.lastLocation
                        .addOnSuccessListener { cached ->
                            if (cont.isActive) cont.resume(cached)
                        }
                        .addOnFailureListener {
                            if (cont.isActive) cont.resume(null)
                        }
                }
        }

        if (location == null) {
            return Result.failure(IllegalStateException("Could not get GPS fix. Turn on device location and try again."))
        }

        val addressLine = reverseGeocode(context, location.latitude, location.longitude)
        return Result.success(
            CapturedLocation(
                latitude = location.latitude,
                longitude = location.longitude,
                resolvedAddress = addressLine
            )
        )
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocode(context: Context, lat: Double, lng: Double): String {
        if (!Geocoder.isPresent()) return ""
        return withContext(Dispatchers.IO) {
            runCatching {
                val geocoder = Geocoder(context, Locale.getDefault())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(lat, lng, 1) { addresses ->
                            val line = addresses.firstOrNull()?.getAddressLine(0).orEmpty()
                            if (cont.isActive) cont.resume(line)
                        }
                    }
                } else {
                    geocoder.getFromLocation(lat, lng, 1)
                        ?.firstOrNull()
                        ?.getAddressLine(0)
                        .orEmpty()
                }
            }.getOrDefault("")
        }
    }

    fun formatDate(millis: Long): String {
        val sdf = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun formatShortDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun formatDateTime(millis: Long): String {
        val sdf = SimpleDateFormat("EEE, dd MMM • hh:mm a", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun formatDaysRemaining(targetMillis: Long): String {
        val diff = targetMillis - System.currentTimeMillis()
        if (diff <= 0L) return "Due now"
        val hours = diff / (1000L * 60L * 60L)
        val days = hours / 24L
        return when {
            days >= 2 -> "In $days days"
            days == 1L -> "Tomorrow"
            hours >= 1 -> "In ${hours}h"
            else -> "Soon"
        }
    }

    private fun safeStart(context: Context, intent: Intent, fallbackError: String) {
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, fallbackError, Toast.LENGTH_SHORT).show()
        }
    }
}
