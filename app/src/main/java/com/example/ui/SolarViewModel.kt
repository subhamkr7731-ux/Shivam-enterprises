package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BookingEntity
import com.example.data.BookingStatus
import com.example.data.CleaningPlan
import com.example.data.PaymentMethod
import com.example.data.PaymentStatus
import com.example.data.PreferencesRepository
import com.example.data.ReminderEntity
import com.example.data.ReminderFrequency
import com.example.data.ServiceCity
import com.example.data.SolarDatabase
import com.example.data.SolarRepository
import com.example.data.TimeSlot
import com.example.reminder.ReminderScheduler
import com.example.util.CapturedLocation
import com.example.util.SolarActions
import com.example.util.UpiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class SolarViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SolarRepository

    private val _uiState = MutableStateFlow(SolarUiState())
    val uiState: StateFlow<SolarUiState> = _uiState.asStateFlow()

    init {
        val db = SolarDatabase.getInstance(application)
        val prefs = PreferencesRepository(application)
        repository = SolarRepository(db.solarDao(), prefs)

        viewModelScope.launch {
            combine(
                repository.bookings,
                repository.reminders,
                repository.preferences
            ) { bookings, reminders, userPrefs ->
                Triple(bookings, reminders, userPrefs)
            }.collect { (bookings, reminders, userPrefs) ->
                _uiState.update { state ->
                    state.copy(
                        bookings = bookings,
                        reminders = reminders,
                        preferredCity = userPrefs.preferredCity,
                        merchantUpiId = userPrefs.merchantUpiId,
                        savedCustomerName = userPrefs.customerName,
                        savedCustomerPhone = userPrefs.customerPhone,
                        savedAddress = userPrefs.savedAddress
                    )
                }
            }
        }
    }

    fun selectTab(tab: SolarTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectCity(city: ServiceCity) {
        viewModelScope.launch {
            repository.setPreferredCity(city)
        }
        _uiState.update { state ->
            state.copy(
                preferredCity = city,
                bookingDraft = if (state.isBookingSheetOpen) state.bookingDraft.copy(city = city) else state.bookingDraft
            )
        }
    }

    fun setBookingFilter(filter: BookingFilter) {
        _uiState.update { it.copy(bookingFilter = filter) }
    }

    fun openBookingSheet(plan: CleaningPlan = CleaningPlan.GOLD) {
        val current = _uiState.value
        _uiState.update {
            it.copy(
                isBookingSheetOpen = true,
                locationError = null,
                bookingDraft = BookingDraft(
                    plan = plan,
                    city = current.preferredCity,
                    scheduledDateMillis = defaultNextMorningMillis(daysAhead = 1),
                    timeSlot = TimeSlot.MORNING,
                    panelSizeLabel = if (plan == CleaningPlan.DIAMOND) "5–10 kW" else "3–5 kW",
                    customerName = current.savedCustomerName,
                    customerPhone = current.savedCustomerPhone,
                    addressText = current.savedAddress.ifBlank { current.latestLocation?.resolvedAddress.orEmpty() },
                    paymentMethod = PaymentMethod.UPI_ONLINE,
                    autoAddReminder = true,
                    capturedLocation = current.latestLocation
                )
            )
        }
    }

    fun closeBookingSheet() {
        _uiState.update { it.copy(isBookingSheetOpen = false, locationError = null) }
    }

    fun updateDraft(transform: (BookingDraft) -> BookingDraft) {
        _uiState.update { it.copy(bookingDraft = transform(it.bookingDraft)) }
    }

    fun fetchLiveLocation(forDraft: Boolean = true) {
        if (_uiState.value.isFetchingLocation) return
        _uiState.update { it.copy(isFetchingLocation = true, locationError = null) }
        viewModelScope.launch {
            val result = SolarActions.fetchCurrentLocation(getApplication())
            result.onSuccess { captured ->
                _uiState.update { state ->
                    val updatedDraft = if (forDraft) {
                        val filledAddress = state.bookingDraft.addressText.ifBlank { captured.resolvedAddress }
                        state.bookingDraft.copy(
                            capturedLocation = captured,
                            addressText = filledAddress
                        )
                    } else {
                        state.bookingDraft
                    }
                    state.copy(
                        isFetchingLocation = false,
                        latestLocation = captured,
                        bookingDraft = updatedDraft,
                        locationError = null,
                        snackbarMessage = "GPS location captured!"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isFetchingLocation = false,
                        locationError = err.message ?: "Unable to fetch location",
                        snackbarMessage = err.message ?: "Turn on GPS and retry"
                    )
                }
            }
        }
    }

    fun submitBooking(launchUpiIfOnline: Boolean = true) {
        val state = _uiState.value
        val draft = state.bookingDraft
        val refCode = "SS-${(System.currentTimeMillis() % 100000).toString().padStart(5, '0')}"
        val initialPayStatus = when (draft.paymentMethod) {
            PaymentMethod.UPI_ONLINE -> PaymentStatus.PENDING
            PaymentMethod.PAY_AFTER_SERVICE -> PaymentStatus.PAY_AT_VISIT
        }

        val booking = BookingEntity(
            referenceCode = refCode,
            plan = draft.plan,
            amountInr = draft.plan.priceInr,
            city = draft.city,
            scheduledDateMillis = draft.scheduledDateMillis,
            timeSlot = draft.timeSlot,
            customerName = draft.customerName.trim(),
            customerPhone = draft.customerPhone.trim(),
            addressText = draft.addressText.trim(),
            latitude = draft.capturedLocation?.latitude,
            longitude = draft.capturedLocation?.longitude,
            panelSizeLabel = draft.panelSizeLabel,
            paymentMethod = draft.paymentMethod,
            paymentStatus = initialPayStatus,
            status = BookingStatus.SCHEDULED,
            notes = draft.notes.trim()
        )

        viewModelScope.launch {
            if (draft.customerName.isNotBlank() || draft.customerPhone.isNotBlank() || draft.addressText.isNotBlank()) {
                repository.saveCustomerProfile(
                    name = draft.customerName,
                    phone = draft.customerPhone,
                    address = draft.addressText,
                    city = draft.city
                )
            }

            val id = repository.createBooking(booking).toInt()
            val savedBooking = booking.copy(id = id)

            if (draft.autoAddReminder) {
                val triggerAt = combineDateAndSlot(draft.scheduledDateMillis, draft.timeSlot)
                val reminder = ReminderEntity(
                    title = "${draft.plan.title} • ${draft.timeSlot.label}",
                    plan = draft.plan,
                    city = draft.city,
                    triggerAtMillis = maxOf(triggerAt, System.currentTimeMillis() + 60_000L),
                    frequency = ReminderFrequency.ONCE,
                    isEnabled = true,
                    linkedBookingRef = refCode,
                    notes = draft.addressText.ifBlank { "Scheduled visit from Shivam Enterprises" }
                )
                val reminderId = repository.saveReminder(reminder).toInt()
                ReminderScheduler.schedule(getApplication(), reminder.copy(id = reminderId))
            }

            val upiReq = if (launchUpiIfOnline && draft.paymentMethod == PaymentMethod.UPI_ONLINE) {
                PendingUpiRequest(
                    bookingId = id,
                    amountInr = draft.plan.priceInr,
                    upiId = state.merchantUpiId,
                    note = "${draft.plan.title} ${refCode}",
                    referenceCode = refCode
                )
            } else {
                null
            }

            _uiState.update {
                it.copy(
                    isBookingSheetOpen = false,
                    lastCreatedBooking = savedBooking,
                    showConfirmationDialog = upiReq == null,
                    pendingUpiRequest = upiReq,
                    snackbarMessage = if (upiReq != null) {
                        "Booking $refCode saved! Opening UPI payment…"
                    } else {
                        "Booking $refCode confirmed & reminder set!"
                    }
                )
            }
        }
    }

    fun requestUpiPayment(booking: BookingEntity) {
        _uiState.update { state ->
            state.copy(
                pendingUpiRequest = PendingUpiRequest(
                    bookingId = booking.id,
                    amountInr = booking.amountInr,
                    upiId = state.merchantUpiId,
                    note = "${booking.plan.title} ${booking.referenceCode}",
                    referenceCode = booking.referenceCode
                )
            )
        }
    }

    fun consumePendingUpiRequest() {
        _uiState.update { it.copy(pendingUpiRequest = null) }
    }

    fun onUpiPaymentLaunchedWithoutApp(bookingId: Int) {
        viewModelScope.launch {
            repository.updatePaymentStatus(bookingId, PaymentStatus.PENDING)
            val booking = _uiState.value.bookings.firstOrNull { it.id == bookingId }
                ?: _uiState.value.lastCreatedBooking?.takeIf { it.id == bookingId }
            _uiState.update {
                it.copy(
                    lastCreatedBooking = booking,
                    showConfirmationDialog = booking != null,
                    snackbarMessage = "No UPI app found. Pay via WhatsApp/UPI ID or Cash on Visit."
                )
            }
        }
    }

    fun onUpiPaymentResult(bookingId: Int, result: UpiResult, message: String) {
        val newStatus = when (result) {
            UpiResult.SUCCESS -> PaymentStatus.PAID
            UpiResult.SUBMITTED -> PaymentStatus.INITIATED
            UpiResult.FAILURE, UpiResult.CANCELLED -> PaymentStatus.PENDING
        }
        viewModelScope.launch {
            repository.updatePaymentStatus(bookingId, newStatus)
            val booking = _uiState.value.bookings.firstOrNull { it.id == bookingId }
                ?: _uiState.value.lastCreatedBooking?.takeIf { it.id == bookingId }?.copy(paymentStatus = newStatus)
            _uiState.update {
                it.copy(
                    lastCreatedBooking = booking,
                    showConfirmationDialog = booking != null,
                    snackbarMessage = message
                )
            }
        }
    }

    fun markBookingPaid(bookingId: Int) {
        viewModelScope.launch {
            repository.updatePaymentStatus(bookingId, PaymentStatus.PAID)
            showMessage("Marked as Paid.")
        }
    }

    fun markBookingCompleted(bookingId: Int) {
        viewModelScope.launch {
            repository.updateBookingStatus(bookingId, BookingStatus.COMPLETED)
            showMessage("Cleaning marked Completed!")
        }
    }

    fun deleteBooking(bookingId: Int) {
        viewModelScope.launch {
            repository.deleteBooking(bookingId)
            showMessage("Booking removed.")
        }
    }

    fun dismissConfirmationDialog() {
        _uiState.update { it.copy(showConfirmationDialog = false) }
    }

    fun openReminderDialog() {
        _uiState.update { it.copy(isReminderDialogOpen = true) }
    }

    fun closeReminderDialog() {
        _uiState.update { it.copy(isReminderDialogOpen = false) }
    }

    fun addQuickReminder(daysFromNow: Int, plan: CleaningPlan = CleaningPlan.GOLD) {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, daysFromNow)
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val freq = when (daysFromNow) {
            15 -> ReminderFrequency.EVERY_15_DAYS
            30 -> ReminderFrequency.EVERY_30_DAYS
            45 -> ReminderFrequency.EVERY_45_DAYS
            60 -> ReminderFrequency.EVERY_60_DAYS
            else -> ReminderFrequency.ONCE
        }
        createReminder(
            title = "Clean Solar Panels (${freq.label})",
            plan = plan,
            city = _uiState.value.preferredCity,
            triggerAtMillis = cal.timeInMillis,
            frequency = freq,
            notes = "Regular dust & efficiency wash reminder"
        )
    }

    fun createReminder(
        title: String,
        plan: CleaningPlan,
        city: ServiceCity,
        triggerAtMillis: Long,
        frequency: ReminderFrequency,
        notes: String
    ) {
        viewModelScope.launch {
            val safeTitle = title.trim().ifBlank { "Solar Panel Cleaning Reminder" }
            val safeTime = maxOf(triggerAtMillis, System.currentTimeMillis() + 60_000L)
            val entity = ReminderEntity(
                title = safeTitle,
                plan = plan,
                city = city,
                triggerAtMillis = safeTime,
                frequency = frequency,
                isEnabled = true,
                notes = notes.trim()
            )
            val id = repository.saveReminder(entity).toInt()
            ReminderScheduler.schedule(getApplication(), entity.copy(id = id))
            _uiState.update {
                it.copy(
                    isReminderDialogOpen = false,
                    snackbarMessage = "Reminder set for ${SolarActions.formatDateTime(safeTime)}"
                )
            }
        }
    }

    fun toggleReminder(reminder: ReminderEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.setReminderEnabled(reminder.id, enabled)
            if (enabled) {
                ReminderScheduler.schedule(getApplication(), reminder.copy(isEnabled = true))
                showMessage("Reminder turned ON.")
            } else {
                ReminderScheduler.cancel(getApplication(), reminder.id)
                showMessage("Reminder paused.")
            }
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            ReminderScheduler.cancel(getApplication(), reminder.id)
            repository.deleteReminder(reminder)
            showMessage("Reminder deleted.")
        }
    }

    fun saveMerchantUpiId(upiId: String) {
        viewModelScope.launch {
            repository.saveMerchantUpiId(upiId)
            showMessage("UPI ID saved.")
        }
    }

    fun clearLocationError() {
        _uiState.update { it.copy(locationError = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun combineDateAndSlot(dateMillis: Long, slot: TimeSlot): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = dateMillis
            set(Calendar.HOUR_OF_DAY, slot.startHour)
            set(Calendar.MINUTE, slot.startMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}

fun formatRupees(amount: Int): String {
    return String.format(Locale.US, "₹%d", amount)
}

fun CapturedLocation.shortSummary(): String =
    resolvedAddress.ifBlank { shortCoords }
