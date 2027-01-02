package com.example.ui

import com.example.data.BookingEntity
import com.example.data.BusinessConstants
import com.example.data.CleaningPlan
import com.example.data.PaymentMethod
import com.example.data.ReminderEntity
import com.example.data.ServiceCity
import com.example.data.TimeSlot
import com.example.util.CapturedLocation

enum class SolarTab(val label: String) {
    HOME("Home"),
    SCHEDULE("Schedule"),
    BOOKINGS("Bookings"),
    CONTACT("Contact")
}

enum class BookingFilter(val label: String) {
    ALL("All"),
    SCHEDULED("Scheduled"),
    COMPLETED("Completed")
}

data class BookingDraft(
    val plan: CleaningPlan = CleaningPlan.GOLD,
    val city: ServiceCity = ServiceCity.PATNA,
    val scheduledDateMillis: Long = defaultNextMorningMillis(),
    val timeSlot: TimeSlot = TimeSlot.MORNING,
    val panelSizeLabel: String = "3–5 kW",
    val customerName: String = "",
    val customerPhone: String = "",
    val addressText: String = "",
    val notes: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.UPI_ONLINE,
    val autoAddReminder: Boolean = true,
    val capturedLocation: CapturedLocation? = null
)

data class PendingUpiRequest(
    val bookingId: Int,
    val amountInr: Int,
    val upiId: String,
    val note: String,
    val referenceCode: String
)

data class SolarUiState(
    val activeTab: SolarTab = SolarTab.HOME,
    val preferredCity: ServiceCity = ServiceCity.PATNA,
    val bookings: List<BookingEntity> = emptyList(),
    val reminders: List<ReminderEntity> = emptyList(),
    val bookingFilter: BookingFilter = BookingFilter.ALL,
    val merchantUpiId: String = BusinessConstants.DEFAULT_UPI_ID,
    val savedCustomerName: String = "",
    val savedCustomerPhone: String = "",
    val savedAddress: String = "",
    val isBookingSheetOpen: Boolean = false,
    val bookingDraft: BookingDraft = BookingDraft(),
    val isFetchingLocation: Boolean = false,
    val latestLocation: CapturedLocation? = null,
    val locationError: String? = null,
    val lastCreatedBooking: BookingEntity? = null,
    val showConfirmationDialog: Boolean = false,
    val isReminderDialogOpen: Boolean = false,
    val snackbarMessage: String? = null,
    val pendingUpiRequest: PendingUpiRequest? = null
) {
    val nextEnabledReminder: ReminderEntity?
        get() = reminders
            .filter { it.isEnabled }
            .minByOrNull { it.triggerAtMillis }

    val filteredBookings: List<BookingEntity>
        get() = when (bookingFilter) {
            BookingFilter.ALL -> bookings
            BookingFilter.SCHEDULED -> bookings.filter { it.status == com.example.data.BookingStatus.SCHEDULED }
            BookingFilter.COMPLETED -> bookings.filter { it.status == com.example.data.BookingStatus.COMPLETED }
        }
}

fun defaultNextMorningMillis(daysAhead: Int = 1): Long {
    val cal = java.util.Calendar.getInstance().apply {
        add(java.util.Calendar.DAY_OF_YEAR, daysAhead)
        set(java.util.Calendar.HOUR_OF_DAY, 8)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }
    return cal.timeInMillis
}
