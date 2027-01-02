package com.example.data

import kotlinx.coroutines.flow.Flow

class SolarRepository(
    private val dao: SolarDao,
    private val preferencesRepository: PreferencesRepository
) {
    val bookings: Flow<List<BookingEntity>> = dao.observeBookings()
    val reminders: Flow<List<ReminderEntity>> = dao.observeReminders()
    val preferences: Flow<UserPreferences> = preferencesRepository.preferencesFlow

    suspend fun createBooking(booking: BookingEntity): Long = dao.insertBooking(booking)

    suspend fun updatePaymentStatus(bookingId: Int, status: PaymentStatus) =
        dao.updatePaymentStatus(bookingId, status)

    suspend fun updateBookingStatus(bookingId: Int, status: BookingStatus) =
        dao.updateBookingStatus(bookingId, status)

    suspend fun deleteBooking(bookingId: Int) = dao.deleteBookingById(bookingId)

    suspend fun saveReminder(reminder: ReminderEntity): Long = dao.insertReminder(reminder)

    suspend fun setReminderEnabled(reminderId: Int, enabled: Boolean) =
        dao.setReminderEnabled(reminderId, enabled)

    suspend fun deleteReminder(reminder: ReminderEntity) = dao.deleteReminder(reminder)

    suspend fun setPreferredCity(city: ServiceCity) = preferencesRepository.setPreferredCity(city)

    suspend fun saveCustomerProfile(name: String, phone: String, address: String, city: ServiceCity) =
        preferencesRepository.saveCustomerProfile(name, phone, address, city)

    suspend fun saveMerchantUpiId(upiId: String) = preferencesRepository.saveMerchantUpiId(upiId)
}
