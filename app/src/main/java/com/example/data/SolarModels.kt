package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object BusinessConstants {
    const val ENTERPRISE_NAME = "Shivam Enterprises"
    const val PHONE_NUMBER = "8092060777"
    const val PHONE_WITH_CODE = "+918092060777"
    const val WHATSAPP_NUMBER = "918092060777"
    const val DEFAULT_UPI_ID = "8092060777@upi"
}

enum class CleaningPlan(
    val title: String,
    val badge: String,
    val priceInr: Int,
    val shortSummary: String,
    val features: List<String>,
    val durationLabel: String
) {
    GOLD(
        title = "Gold Safai",
        badge = "BEST VALUE",
        priceInr = 599,
        shortSummary = "Pure water rinse & soft microfiber brush wash for rooftop panels.",
        features = listOf(
            "Pure water jet rinse",
            "Soft microfiber scratch-free wash",
            "Aluminium frame & edge wipe",
            "Up to 5 kW rooftop array"
        ),
        durationLabel = "45–60 min"
    ),
    DIAMOND(
        title = "Diamond Safai",
        badge = "DEEP SHINE",
        priceInr = 799,
        shortSummary = "RO water deep wash, bird-drop removal, polish & wiring inspection.",
        features = listOf(
            "TDS-free RO deep cleaning",
            "Stubborn bird-drop & tar removal",
            "Anti-dust hydrophobic shine coat",
            "Junction box & cable visual check"
        ),
        durationLabel = "75–90 min"
    )
}

enum class ServiceCity(
    val displayName: String,
    val districtHint: String,
    val coverageNote: String
) {
    PATNA(
        displayName = "Patna",
        districtHint = "Patna Metro & Danapur",
        coverageNote = "Same-day slots in Kankarbagh, Boring Rd, Danapur, Bailey Rd & Phulwari."
    ),
    ARWAL(
        displayName = "Arwal",
        districtHint = "Arwal Town & Nearby",
        coverageNote = "Home & shop solar cleaning across Arwal, Kurtha, Karpi & Sonbhadra."
    ),
    ARA(
        displayName = "Ara",
        districtHint = "Bhojpur / Ara City",
        coverageNote = "Fast rooftop service in Ara, Koilwar, Jagdishpur & Bihta corridor."
    ),
    AURANGABAD(
        displayName = "Aurangabad",
        districtHint = "Aurangabad & Daudnagar",
        coverageNote = "Dedicated crew covering Aurangabad, Daudnagar, Obra & Rafiganj."
    )
}

enum class TimeSlot(val label: String, val startHour: Int, val startMinute: Int) {
    MORNING("7:00 – 9:00 AM", 7, 30),
    MID_MORNING("9:00 – 11:00 AM", 9, 30),
    AFTERNOON("12:00 – 3:00 PM", 12, 30),
    EVENING("4:00 – 6:00 PM", 16, 30)
}

enum class PaymentMethod(val label: String) {
    UPI_ONLINE("Online UPI"),
    PAY_AFTER_SERVICE("Pay After Service")
}

enum class PaymentStatus(val label: String) {
    PAID("Paid"),
    INITIATED("UPI Pending"),
    PAY_AT_VISIT("Cash / UPI on Visit"),
    PENDING("Unpaid")
}

enum class BookingStatus(val label: String) {
    SCHEDULED("Scheduled"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

enum class ReminderFrequency(val label: String, val intervalDays: Int) {
    ONCE("One-time", 0),
    EVERY_15_DAYS("Every 15 days", 15),
    EVERY_30_DAYS("Every 30 days", 30),
    EVERY_45_DAYS("Every 45 days", 45),
    EVERY_60_DAYS("Every 60 days", 60)
}

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val referenceCode: String,
    val plan: CleaningPlan,
    val amountInr: Int,
    val city: ServiceCity,
    val scheduledDateMillis: Long,
    val timeSlot: TimeSlot,
    val customerName: String,
    val customerPhone: String,
    val addressText: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val panelSizeLabel: String = "3–5 kW",
    val paymentMethod: PaymentMethod,
    val paymentStatus: PaymentStatus,
    val status: BookingStatus = BookingStatus.SCHEDULED,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val plan: CleaningPlan,
    val city: ServiceCity,
    val triggerAtMillis: Long,
    val frequency: ReminderFrequency,
    val isEnabled: Boolean = true,
    val linkedBookingRef: String? = null,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)
