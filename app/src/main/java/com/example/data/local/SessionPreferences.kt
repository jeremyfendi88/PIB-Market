package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ShippingAddress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "pibmarket_prefs")

class SessionPreferences(private val context: Context) {
    private object Keys {
        val LOGGED_IN_USER_ID = stringPreferencesKey("logged_in_user_id")
        val IS_GUEST = booleanPreferencesKey("is_guest")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
        val REMEMBERED_EMAIL = stringPreferencesKey("remembered_email")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val RECIPIENT_NAME = stringPreferencesKey("recipient_name")
        val RECIPIENT_PHONE = stringPreferencesKey("recipient_phone")
        val SHIPPING_ADDRESS = stringPreferencesKey("shipping_address")
    }

    val loggedInUserId: Flow<String?> = context.dataStore.data.map { it[Keys.LOGGED_IN_USER_ID] }
    val isGuest: Flow<Boolean> = context.dataStore.data.map { it[Keys.IS_GUEST] ?: false }
    val rememberMe: Flow<Boolean> = context.dataStore.data.map { it[Keys.REMEMBER_ME] ?: true }
    val rememberedEmail: Flow<String> = context.dataStore.data.map { it[Keys.REMEMBERED_EMAIL] ?: "student@pib.ac.id" }
    val darkMode: Flow<Boolean> = context.dataStore.data.map { it[Keys.DARK_MODE] ?: false }

    val shippingAddress: Flow<ShippingAddress> = context.dataStore.data.map { prefs ->
        ShippingAddress(
            recipientName = prefs[Keys.RECIPIENT_NAME] ?: "Komang Edo",
            phone = prefs[Keys.RECIPIENT_PHONE] ?: "+62 812-3456-7890",
            fullAddress = prefs[Keys.SHIPPING_ADDRESS]
                ?: "Gedung B, Ruang Student Lounge Lt. 2, Politeknik Internasional Bali (PIB College), Tabanan"
        )
    }

    suspend fun saveSession(userId: String?, isGuest: Boolean, rememberEmail: String?) {
        context.dataStore.edit { prefs ->
            if (userId != null) {
                prefs[Keys.LOGGED_IN_USER_ID] = userId
            } else {
                prefs.remove(Keys.LOGGED_IN_USER_ID)
            }
            prefs[Keys.IS_GUEST] = isGuest
            if (rememberEmail != null) {
                prefs[Keys.REMEMBERED_EMAIL] = rememberEmail
                prefs[Keys.REMEMBER_ME] = true
            }
        }
    }

    suspend fun setRememberMe(remember: Boolean, email: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.REMEMBER_ME] = remember
            if (remember) {
                prefs[Keys.REMEMBERED_EMAIL] = email
            } else {
                prefs.remove(Keys.REMEMBERED_EMAIL)
            }
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.LOGGED_IN_USER_ID)
            prefs[Keys.IS_GUEST] = false
        }
    }

    suspend fun saveShippingAddress(address: ShippingAddress) {
        context.dataStore.edit { prefs ->
            prefs[Keys.RECIPIENT_NAME] = address.recipientName
            prefs[Keys.RECIPIENT_PHONE] = address.phone
            prefs[Keys.SHIPPING_ADDRESS] = address.fullAddress
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }
}
