package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class SolarTypeConverters {
    @TypeConverter fun fromPlan(value: CleaningPlan): String = value.name
    @TypeConverter fun toPlan(value: String): CleaningPlan =
        runCatching { CleaningPlan.valueOf(value) }.getOrDefault(CleaningPlan.GOLD)

    @TypeConverter fun fromCity(value: ServiceCity): String = value.name
    @TypeConverter fun toCity(value: String): ServiceCity =
        runCatching { ServiceCity.valueOf(value) }.getOrDefault(ServiceCity.PATNA)

    @TypeConverter fun fromTimeSlot(value: TimeSlot): String = value.name
    @TypeConverter fun toTimeSlot(value: String): TimeSlot =
        runCatching { TimeSlot.valueOf(value) }.getOrDefault(TimeSlot.MORNING)

    @TypeConverter fun fromPaymentMethod(value: PaymentMethod): String = value.name
    @TypeConverter fun toPaymentMethod(value: String): PaymentMethod =
        runCatching { PaymentMethod.valueOf(value) }.getOrDefault(PaymentMethod.UPI_ONLINE)

    @TypeConverter fun fromPaymentStatus(value: PaymentStatus): String = value.name
    @TypeConverter fun toPaymentStatus(value: String): PaymentStatus =
        runCatching { PaymentStatus.valueOf(value) }.getOrDefault(PaymentStatus.PENDING)

    @TypeConverter fun fromBookingStatus(value: BookingStatus): String = value.name
    @TypeConverter fun toBookingStatus(value: String): BookingStatus =
        runCatching { BookingStatus.valueOf(value) }.getOrDefault(BookingStatus.SCHEDULED)

    @TypeConverter fun fromFrequency(value: ReminderFrequency): String = value.name
    @TypeConverter fun toFrequency(value: String): ReminderFrequency =
        runCatching { ReminderFrequency.valueOf(value) }.getOrDefault(ReminderFrequency.EVERY_30_DAYS)
}

@Database(
    entities = [BookingEntity::class, ReminderEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(SolarTypeConverters::class)
abstract class SolarDatabase : RoomDatabase() {
    abstract fun solarDao(): SolarDao

    companion object {
        @Volatile
        private var INSTANCE: SolarDatabase? = null

        fun getInstance(context: Context): SolarDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SolarDatabase::class.java,
                    "solar_safai.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
