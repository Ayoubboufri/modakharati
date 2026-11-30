package com.ayoub.modakharati.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.ayoub.modakharati.data.AppDatabase
import com.ayoub.modakharati.data.DAY_COLORS
import com.ayoub.modakharati.data.DayBudget
import com.ayoub.modakharati.data.Expense
import com.ayoub.modakharati.data.SettingsStore
import com.ayoub.modakharati.data.currencyByCode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Salary division by DIRECT AMOUNTS (not percentages). */
data class Division(
    val savings: Double = 0.0,
    val needs: Double = 0.0,
    val shopping: Double = 0.0,
    val dailyPool: Double = 0.0,
    val dailyAmount: Double = 0.0,
    /** True when savings+needs+shopping exceed the income. */
    val overIncome: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val settings = SettingsStore(application)
    private val db = Room.databaseBuilder(
        application, AppDatabase::class.java, "modakharati.db"
    ).fallbackToDestructiveMigration().build()
    private val expenseDao = db.expenseDao()
    private val budgetDao = db.dayBudgetDao()

    // ---- Settings flows (persisted in DataStore, survive app exit) ----
    val income: StateFlow<Double> = settings.income.stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)
    val currencyCode: StateFlow<String> = settings.currencyCode.stateIn(viewModelScope, SharingStarted.Eagerly, "DZD")
    val language: StateFlow<String> = settings.language.stateIn(viewModelScope, SharingStarted.Eagerly, "ar")
    val savingsAmount: StateFlow<Double> = settings.savingsAmount.stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)
    val needsAmount: StateFlow<Double> = settings.needsAmount.stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)
    val shoppingAmount: StateFlow<Double> = settings.shoppingAmount.stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)
    val selectedYearMonth: StateFlow<YearMonth> =
        settings.selectedYearMonth.stateIn(viewModelScope, SharingStarted.Eagerly, YearMonth.now())

    // ---- Optional login (guest is the default, nothing is gated) ----
    val userName: StateFlow<String> = settings.userName.stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val userEmail: StateFlow<String> = settings.userEmail.stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val loggedIn: StateFlow<Boolean> = settings.loggedIn.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val today: LocalDate = LocalDate.now()

    // ---- Month-scoped data (switches when the month/year selector changes) ----
    private fun monthKey(ym: YearMonth): String = ym.format(DateTimeFormatter.ofPattern("yyyy-MM"))

    val monthExpenses: StateFlow<List<Expense>> = selectedYearMonth.flatMapLatest { ym ->
        expenseDao.getAll().map { list -> list.filter { it.date.startsWith(monthKey(ym)) } }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val monthSpent: StateFlow<Double> = selectedYearMonth.flatMapLatest { ym ->
        expenseDao.getTotalForMonth(monthKey(ym))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    val dayBudgets: StateFlow<List<DayBudget>> = selectedYearMonth.flatMapLatest { ym ->
        budgetDao.getForMonth(monthKey(ym))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val monthByCategory: StateFlow<Map<String, Double>> = selectedYearMonth.flatMapLatest { ym ->
        val key = monthKey(ym)
        combine(
            expenseDao.getTotalForCategoryInMonth("needs", key),
            expenseDao.getTotalForCategoryInMonth("breakfast", key),
            expenseDao.getTotalForCategoryInMonth("lunch", key),
            expenseDao.getTotalForCategoryInMonth("dinner", key),
            expenseDao.getTotalForCategoryInMonth("shopping", key),
            expenseDao.getTotalForCategoryInMonth("other", key)
        ) { needs, breakfast, lunch, dinner, shopping, other ->
            mapOf(
                "needs" to needs, "breakfast" to breakfast, "lunch" to lunch,
                "dinner" to dinner, "shopping" to shopping, "other" to other
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    // ---- Today (always the real today, regardless of the selected month) ----
    val todayExpenses: StateFlow<List<Expense>> =
        expenseDao.getForDate(today.toString())
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val todaySpent: StateFlow<Double> =
        expenseDao.getTotalForDate(today.toString())
            .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    /** Salary division, recomputed from income + direct amounts. */
    val division: StateFlow<Division> =
        combine(income, savingsAmount, needsAmount, shoppingAmount, selectedYearMonth) { inc, s, n, sh, ym ->
            val dailyPool = (inc - s - n - sh).coerceAtLeast(0.0)
            Division(
                savings = s,
                needs = n,
                shopping = sh,
                dailyPool = dailyPool,
                dailyAmount = if (ym.lengthOfMonth() > 0) dailyPool / ym.lengthOfMonth() else 0.0,
                overIncome = (s + n + sh) > inc && inc > 0
            )
        }.stateIn(viewModelScope, SharingStarted.Eagerly, Division())

    /** Days the user checked (ticked) in the planner — shared with the expenses screen. */
    private val _checkedDays = MutableStateFlow<Set<LocalDate>>(emptySet())
    val checkedDays: StateFlow<Set<LocalDate>> = _checkedDays

    private val _selectedDate = MutableStateFlow(today)
    val selectedDate: StateFlow<LocalDate> = _selectedDate

    /** Locked days: a day with a planned amount set — editable only, never re-selectable. */
    val lockedDays: StateFlow<Set<LocalDate>> = dayBudgets.map { budgets ->
        budgets.filter { it.locked }.map { LocalDate.parse(it.date) }.toSet()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    /** Day color system: days with the same planned amount share one color. */
    val dayColorMap: StateFlow<Map<Double, Long>> = dayBudgets.map { budgets ->
        budgets.map { it.plannedAmount }.distinct().sorted()
            .mapIndexed { index, amount -> amount to DAY_COLORS[index % DAY_COLORS.size] }
            .toMap()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    fun colorForAmount(amount: Double): Color {
        val hex = dayColorMap.value[amount] ?: DAY_COLORS.first()
        return Color(hex)
    }

    /** Days in the selected month. */
    fun daysInSelectedMonth(): Int = selectedYearMonth.value.lengthOfMonth()

    fun allDaysOfSelectedMonth(): List<LocalDate> =
        (1..daysInSelectedMonth()).map { selectedYearMonth.value.atDay(it) }

    fun plannedFor(date: LocalDate): Double =
        dayBudgets.value.firstOrNull { it.date == date.toString() }?.plannedAmount
            ?: division.value.dailyAmount

    fun isLocked(date: LocalDate): Boolean = lockedDays.value.contains(date)

    fun spentOn(date: LocalDate): Double =
        monthExpenses.value.filter { it.date == date.toString() }.sumOf { it.amount }

    /** Latin digits 1,2,3 everywhere — never Arabic-Indic digits. */
    fun formatNumber(value: Double): String {
        val nf = NumberFormat.getInstance(Locale.US)
        nf.maximumFractionDigits = if (value % 1.0 == 0.0) 0 else 2
        nf.minimumFractionDigits = 0
        return nf.format(value)
    }

    fun formatMoney(amount: Double): String {
        val currency = currencyByCode(currencyCode.value)
        return "${formatNumber(amount)} ${currency.symbol}"
    }

    /** Weekday name for a date, in the current app language. */
    fun weekdayName(date: LocalDate): String {
        val locale = if (language.value == "ar") Locale("ar") else Locale.US
        return date.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, locale)
    }

    /** Month label, e.g. "November 2026" / "نوفمبر 2026" — month name localized, digits Latin. */
    fun monthLabel(ym: YearMonth): String {
        val locale = if (language.value == "ar") Locale("ar") else Locale.US
        val monthName = ym.month.getDisplayName(java.time.format.TextStyle.FULL, locale)
        return "$monthName ${ym.year}"
    }

    // ---- Month / year selector ----
    fun setSelectedYearMonth(ym: YearMonth) {
        viewModelScope.launch { settings.setSelectedYearMonth(ym) }
        _checkedDays.value = emptySet()
    }

    fun shiftMonth(deltaMonths: Long) {
        setSelectedYearMonth(selectedYearMonth.value.plusMonths(deltaMonths))
    }

    fun shiftYear(deltaYears: Long) {
        setSelectedYearMonth(selectedYearMonth.value.plusYears(deltaYears))
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun toggleCheckedDay(date: LocalDate) {
        if (isLocked(date)) return
        val current = _checkedDays.value
        _checkedDays.value = if (current.contains(date)) current - date else current + date
    }

    fun selectAllOpenDays() {
        _checkedDays.value = allDaysOfSelectedMonth().filter { !isLocked(it) }.toSet()
    }

    fun clearCheckedDays() {
        _checkedDays.value = emptySet()
    }

    // ---- Settings ----
    fun setIncome(value: Double) = viewModelScope.launch { settings.setIncome(value) }
    fun setCurrency(code: String) = viewModelScope.launch { settings.setCurrency(code) }
    fun setLanguage(code: String) = viewModelScope.launch { settings.setLanguage(code) }

    fun setDivision(savings: Double, needs: Double, shopping: Double) =
        viewModelScope.launch { settings.setDivision(savings, needs, shopping) }

    fun login(name: String, email: String) = viewModelScope.launch { settings.login(name, email) }
    fun logout() = viewModelScope.launch { settings.logout() }

    // ---- Expenses ----
    fun addExpense(date: LocalDate, category: String, amount: Double, note: String = "") {
        if (amount <= 0) return
        viewModelScope.launch {
            expenseDao.insert(Expense(date = date.toString(), category = category, amount = amount, note = note))
        }
    }

    /**
     * Add one daily expense to ALL checked days at once (same type/amount/note).
     * Falls back to the selected day when nothing is checked.
     */
    fun addExpenseToCheckedDays(category: String, amount: Double, note: String = "") {
        if (amount <= 0) return
        val targets = _checkedDays.value.ifEmpty { setOf(_selectedDate.value) }
        viewModelScope.launch {
            expenseDao.insertAll(
                targets.map { Expense(date = it.toString(), category = category, amount = amount, note = note) }
            )
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch { expenseDao.update(expense) }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch { expenseDao.delete(expense) }
    }

    fun deleteExpensesByIds(ids: List<Long>) {
        if (ids.isEmpty()) return
        viewModelScope.launch { expenseDao.deleteByIds(ids) }
    }

    // ---- Day budgets / planner ----
    /**
     * Set a day's planned amount. The day becomes LOCKED: it cannot be
     * re-selected individually or via bulk/distribute afterwards — only edited.
     */
    fun setDayBudget(date: LocalDate, amount: Double) {
        viewModelScope.launch {
            if (amount <= 0) budgetDao.deleteForDate(date.toString())
            else budgetDao.upsert(DayBudget(date = date.toString(), plannedAmount = amount, locked = true))
        }
    }

    /** Edit a locked day's amount (stays locked after saving). */
    fun editDayBudget(date: LocalDate, amount: Double) = setDayBudget(date, amount)

    fun deleteDayBudget(date: LocalDate) {
        viewModelScope.launch {
            budgetDao.deleteForDate(date.toString())
            expenseDao.deleteForDates(listOf(date.toString()))
        }
    }

    /** Delete the plans + expenses of all checked days (unlocks them). */
    fun deleteCheckedDays() {
        val dates = _checkedDays.value.map { it.toString() }
        if (dates.isEmpty()) return
        viewModelScope.launch {
            budgetDao.deleteForDates(dates)
            expenseDao.deleteForDates(dates)
            _checkedDays.value = emptySet()
        }
    }

    /** Apply one amount to every OPEN day of the selected month (locked days skipped). */
    fun applyToAllDays(amount: Double) {
        viewModelScope.launch {
            val budgets = allDaysOfSelectedMonth()
                .filter { !isLocked(it) }
                .map { DayBudget(date = it.toString(), plannedAmount = amount, locked = true) }
            budgetDao.upsertAll(budgets)
        }
    }

    /** Apply one amount to the checked (open) days only. */
    fun applyToCheckedDays(amount: Double) {
        viewModelScope.launch {
            val budgets = _checkedDays.value
                .filter { !isLocked(it) }
                .map { DayBudget(date = it.toString(), plannedAmount = amount, locked = true) }
            budgetDao.upsertAll(budgets)
        }
    }

    /** Fill every OPEN day with the computed daily amount from the salary division. */
    fun applyDivisionToAllDays() {
        applyToAllDays(division.value.dailyAmount)
    }

    /** Spread the remaining daily pool evenly over the OPEN days only. */
    fun distributeRemaining() {
        val open = allDaysOfSelectedMonth().filter { !isLocked(it) }
        if (open.isEmpty()) return
        val perDay = division.value.dailyPool / open.size
        viewModelScope.launch {
            budgetDao.upsertAll(
                open.map { DayBudget(date = it.toString(), plannedAmount = perDay, locked = true) }
            )
        }
    }

    /** Delete this month's expenses + plans only (two-tap confirm handled in the UI). */
    fun clearCurrentMonth() {
        val key = monthKey(selectedYearMonth.value)
        viewModelScope.launch {
            expenseDao.deleteForMonth(key)
            budgetDao.deleteForMonth(key)
            _checkedDays.value = emptySet()
        }
    }

    /** Delete EVERYTHING, all months and years (two-tap confirm handled in the UI). */
    fun resetAllData() {
        viewModelScope.launch {
            expenseDao.deleteAll()
            budgetDao.deleteAll()
            settings.clearAll()
            _checkedDays.value = emptySet()
        }
    }

    /** True when the user has entered an income — used to show the setup prompt. */
    fun hasIncome(): Boolean = income.value > 0
}
