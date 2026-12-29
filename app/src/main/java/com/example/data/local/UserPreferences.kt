package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.voltPeDataStore: DataStore<Preferences> by preferencesDataStore(name = "voltpe_prefs")

class UserPreferences(private val context: Context) {
    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val FULL_NAME = stringPreferencesKey("full_name")
        val MOBILE = stringPreferencesKey("mobile_number")
        val EMAIL = stringPreferencesKey("email")
        val REFERRAL_CODE = stringPreferencesKey("referral_code")
        val KYC_STATUS = stringPreferencesKey("kyc_status")
        val WALLET_BALANCE = doublePreferencesKey("wallet_balance")
        val TOTAL_COMMISSION = doublePreferencesKey("total_commission")
        val TOTAL_REFERRAL_EARNINGS = doublePreferencesKey("total_referral_earnings")
        val TRANSACTION_PIN = stringPreferencesKey("transaction_pin")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    }

    val isLoggedIn: Flow<Boolean> = context.voltPeDataStore.data.map { prefs ->
        prefs[Keys.IS_LOGGED_IN] ?: false
    }

    val userProfile: Flow<UserProfile> = context.voltPeDataStore.data.map { prefs ->
        UserProfile(
            fullName = prefs[Keys.FULL_NAME] ?: "Aarav Sharma",
            mobileNumber = prefs[Keys.MOBILE] ?: "9876543210",
            email = prefs[Keys.EMAIL] ?: "aarav.sharma@voltpe.in",
            referralCode = prefs[Keys.REFERRAL_CODE] ?: "WIN500",
            kycStatus = prefs[Keys.KYC_STATUS] ?: "Verified KYC",
            walletBalance = prefs[Keys.WALLET_BALANCE] ?: 1500.00,
            totalCommission = prefs[Keys.TOTAL_COMMISSION] ?: 245.50,
            totalReferralEarnings = prefs[Keys.TOTAL_REFERRAL_EARNINGS] ?: 150.00,
            transactionPin = prefs[Keys.TRANSACTION_PIN] ?: "1234",
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
        )
    }

    suspend fun saveSession(fullName: String?, mobile: String) {
        context.voltPeDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = true
            if (!fullName.isNullOrBlank()) {
                prefs[Keys.FULL_NAME] = fullName.trim()
            } else if (prefs[Keys.FULL_NAME].isNullOrBlank()) {
                prefs[Keys.FULL_NAME] = "Aarav Sharma"
            }
            prefs[Keys.MOBILE] = mobile.filter { it.isDigit() }.takeLast(10)
            if (prefs[Keys.WALLET_BALANCE] == null) prefs[Keys.WALLET_BALANCE] = 1500.00
            if (prefs[Keys.TOTAL_COMMISSION] == null) prefs[Keys.TOTAL_COMMISSION] = 245.50
            if (prefs[Keys.TOTAL_REFERRAL_EARNINGS] == null) prefs[Keys.TOTAL_REFERRAL_EARNINGS] = 150.00
            if (prefs[Keys.REFERRAL_CODE] == null) prefs[Keys.REFERRAL_CODE] = "WIN500"
            if (prefs[Keys.TRANSACTION_PIN] == null) prefs[Keys.TRANSACTION_PIN] = "1234"
        }
    }

    suspend fun updateBalanceAndCommission(newBalance: Double, addedCommission: Double = 0.0) {
        context.voltPeDataStore.edit { prefs ->
            prefs[Keys.WALLET_BALANCE] = newBalance
            if (addedCommission > 0) {
                val current = prefs[Keys.TOTAL_COMMISSION] ?: 245.50
                prefs[Keys.TOTAL_COMMISSION] = Math.round((current + addedCommission) * 100.0) / 100.0
            }
        }
    }

    suspend fun updateTransactionPin(newPin: String) {
        context.voltPeDataStore.edit { prefs ->
            prefs[Keys.TRANSACTION_PIN] = newPin
        }
    }

    suspend fun updateNotificationsEnabled(enabled: Boolean) {
        context.voltPeDataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun logout() {
        context.voltPeDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
        }
    }
}
