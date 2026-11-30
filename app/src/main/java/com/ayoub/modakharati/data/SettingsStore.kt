package com.ayoub.modakharati.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.YearMonth

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "modakharati_settings")

/**
 * Local settings, stored on-device only (DataStore). Everything persists
 * after the app is closed — monthly data lives in Room, settings here.
 *
 * Salary division is stored as DIRECT AMOUNTS (not percentages), exactly
 * as the user asked: savings / needs / shopping amounts, and the daily
 * amount is income minus those three.
 *
 * Login is optional: guest mode is the default, all features stay open.
 * A local name+email login only shows the user's name in the app.
 */
class SettingsStore(private val context: Context) {

    companion object {
        private val KEY_INCOME = doublePreferencesKey("monthly_income")
        private val KEY_CURRENCY = stringPreferencesKey("currency_code")
        private val KEY_LANGUAGE = stringPreferencesKey("language") // "ar" or "en"
        private val KEY_SAVINGS_AMOUNT = doublePreferencesKey("savings_amount")
        private val KEY_NEEDS_AMOUNT = doublePreferencesKey("needs_amount")
        private val KEY_SHOPPING_AMOUNT = doublePreferencesKey("shopping_amount")
        private val KEY_YEAR = intPreferencesKey("selected_year")
        private val KEY_MONTH = intPreferencesKey("selected_month")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        private val KEY_LOGGED_IN = booleanPreferencesKey("logged_in")
    }

    val income: Flow<Double> = context.dataStore.data.map { it[KEY_INCOME] ?: 0.0 }
    val currencyCode: Flow<String> = context.dataStore.data.map { it[KEY_CURRENCY] ?: "DZD" }
    val language: Flow<String> = context.dataStore.data.map { it[KEY_LANGUAGE] ?: "ar" }

    // Direct amounts for the salary division (no percentages).
    val savingsAmount: Flow<Double> = context.dataStore.data.map { it[KEY_SAVINGS_AMOUNT] ?: 0.0 }
    val needsAmount: Flow<Double> = context.dataStore.data.map { it[KEY_NEEDS_AMOUNT] ?: 0.0 }
    val shoppingAmount: Flow<Double> = context.dataStore.data.map { it[KEY_SHOPPING_AMOUNT] ?: 0.0 }

    // Selected month/year for the planner (defaults to the current month).
    val selectedYearMonth: Flow<YearMonth> = context.dataStore.data.map {
        val now = YearMonth.now()
        val year = it[KEY_YEAR] ?: now.year
        val month = it[KEY_MONTH] ?: now.monthValue
        try {
            YearMonth.of(year, month)
        } catch (_: Exception) {
            now
        }
    }

    // Optional local login (name + email). Guest is the default.
    val userName: Flow<String> = context.dataStore.data.map { it[KEY_USER_NAME] ?: "" }
    val userEmail: Flow<String> = context.dataStore.data.map { it[KEY_USER_EMAIL] ?: "" }
    val loggedIn: Flow<Boolean> = context.dataStore.data.map { it[KEY_LOGGED_IN] ?: false }

    suspend fun setIncome(value: Double) {
        context.dataStore.edit { it[KEY_INCOME] = value }
    }

    suspend fun setCurrency(code: String) {
        context.dataStore.edit { it[KEY_CURRENCY] = code }
    }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[KEY_LANGUAGE] = code }
    }

    suspend fun setDivision(savings: Double, needs: Double, shopping: Double) {
        context.dataStore.edit {
            it[KEY_SAVINGS_AMOUNT] = savings
            it[KEY_NEEDS_AMOUNT] = needs
            it[KEY_SHOPPING_AMOUNT] = shopping
        }
    }

    suspend fun setSelectedYearMonth(yearMonth: YearMonth) {
        context.dataStore.edit {
            it[KEY_YEAR] = yearMonth.year
            it[KEY_MONTH] = yearMonth.monthValue
        }
    }

    /** Local optional login — name + email only, stored on-device. */
    suspend fun login(name: String, email: String) {
        context.dataStore.edit {
            it[KEY_USER_NAME] = name
            it[KEY_USER_EMAIL] = email
            it[KEY_LOGGED_IN] = true
        }
    }

    suspend fun logout() {
        context.dataStore.edit {
            it[KEY_USER_NAME] = ""
            it[KEY_USER_EMAIL] = ""
            it[KEY_LOGGED_IN] = false
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
