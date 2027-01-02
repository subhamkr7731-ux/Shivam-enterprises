package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.solarDataStore by preferencesDataStore(name = "solar_safai_prefs")

data class UserPreferences(
    val preferredCity: ServiceCity = ServiceCity.PATNA,
    val customerName: String = "",
    val customerPhone: String = "",
    val savedAddress: String = "",
    val merchantUpiId: String = BusinessConstants.DEFAULT_UPI_ID
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val PREFERRED_CITY = stringPreferencesKey("preferred_city")
        val CUSTOMER_NAME = stringPreferencesKey("customer_name")
        val CUSTOMER_PHONE = stringPreferencesKey("customer_phone")
        val SAVED_ADDRESS = stringPreferencesKey("saved_address")
        val MERCHANT_UPI_ID = stringPreferencesKey("merchant_upi_id")
    }

    val preferencesFlow: Flow<UserPreferences> = context.solarDataStore.data.map { prefs ->
        val cityName = prefs[Keys.PREFERRED_CITY]
        val city = cityName?.let {
            runCatching { ServiceCity.valueOf(it) }.getOrNull()
        } ?: ServiceCity.PATNA
        val savedUpi = prefs[Keys.MERCHANT_UPI_ID]?.trim().orEmpty()

        UserPreferences(
            preferredCity = city,
            customerName = prefs[Keys.CUSTOMER_NAME].orEmpty(),
            customerPhone = prefs[Keys.CUSTOMER_PHONE].orEmpty(),
            savedAddress = prefs[Keys.SAVED_ADDRESS].orEmpty(),
            merchantUpiId = savedUpi.ifBlank { BusinessConstants.DEFAULT_UPI_ID }
        )
    }

    suspend fun setPreferredCity(city: ServiceCity) {
        context.solarDataStore.edit { it[Keys.PREFERRED_CITY] = city.name }
    }

    suspend fun saveCustomerProfile(name: String, phone: String, address: String, city: ServiceCity) {
        context.solarDataStore.edit { prefs ->
            prefs[Keys.CUSTOMER_NAME] = name.trim()
            prefs[Keys.CUSTOMER_PHONE] = phone.trim()
            prefs[Keys.SAVED_ADDRESS] = address.trim()
            prefs[Keys.PREFERRED_CITY] = city.name
        }
    }

    suspend fun saveMerchantUpiId(upiId: String) {
        context.solarDataStore.edit { prefs ->
            val clean = upiId.trim()
            prefs[Keys.MERCHANT_UPI_ID] = clean.ifBlank { BusinessConstants.DEFAULT_UPI_ID }
        }
    }
}
