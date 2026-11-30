package com.ayoub.modakharati.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Expense categories — a day's expense is made of these. */
object ExpenseCategory {
    const val NEEDS = "needs"
    const val BREAKFAST = "breakfast"
    const val LUNCH = "lunch"
    const val DINNER = "dinner"
    const val SHOPPING = "shopping"
    const val OTHER = "other"

    val ALL = listOf(NEEDS, BREAKFAST, LUNCH, DINNER, SHOPPING, OTHER)
}

/** Palette for the day color system: days with the same planned amount share one color. */
val DAY_COLORS = listOf(
    0xFF0C5B6E, // petrol
    0xFFD97E06, // amber
    0xFF2E7D32, // green
    0xFF1565C0, // blue
    0xFF6A1B9A, // purple
    0xFFC62828, // red
    0xFF00897B, // teal
    0xFF5D4037  // brown
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Date as yyyy-MM-dd in the device locale. */
    val date: String,
    /** One of ExpenseCategory.* */
    val category: String,
    val amount: Double,
    val note: String = ""
)

@Entity(tableName = "day_budgets")
data class DayBudget(
    /** Date as yyyy-MM-dd — one planned amount per day. */
    @PrimaryKey val date: String,
    val plannedAmount: Double,
    /**
     * Locked days: once a day has a planned amount set, it cannot be
     * re-selected individually or via bulk/distribute — only edited.
     */
    val locked: Boolean = false
)

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY date DESC, id DESC")
    fun getAll(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE date = :date ORDER BY id DESC")
    fun getForDate(date: String): Flow<List<Expense>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE date = :date")
    fun getTotalForDate(date: String): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE substr(date, 1, 7) = :yearMonth")
    fun getTotalForMonth(yearMonth: String): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE category = :category AND substr(date, 1, 7) = :yearMonth")
    fun getTotalForCategoryInMonth(category: String, yearMonth: String): Flow<Double>

    @Insert
    suspend fun insert(expense: Expense): Long

    @Insert
    suspend fun insertAll(expenses: List<Expense>)

    @Update
    suspend fun update(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)

    @Query("DELETE FROM expenses WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("DELETE FROM expenses WHERE substr(date, 1, 7) = :yearMonth")
    suspend fun deleteForMonth(yearMonth: String)

    @Query("DELETE FROM expenses WHERE date IN (:dates)")
    suspend fun deleteForDates(dates: List<String>)

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()
}

@Dao
interface DayBudgetDao {
    @Query("SELECT * FROM day_budgets WHERE substr(date, 1, 7) = :yearMonth ORDER BY date ASC")
    fun getForMonth(yearMonth: String): Flow<List<DayBudget>>

    @Query("SELECT * FROM day_budgets WHERE date = :date")
    suspend fun getForDate(date: String): DayBudget?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(budget: DayBudget)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(budgets: List<DayBudget>)

    @Query("DELETE FROM day_budgets WHERE date = :date")
    suspend fun deleteForDate(date: String)

    @Query("DELETE FROM day_budgets WHERE date IN (:dates)")
    suspend fun deleteForDates(dates: List<String>)

    @Query("DELETE FROM day_budgets WHERE substr(date, 1, 7) = :yearMonth")
    suspend fun deleteForMonth(yearMonth: String)

    @Query("DELETE FROM day_budgets")
    suspend fun deleteAll()
}

@Database(
    entities = [Expense::class, DayBudget::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun dayBudgetDao(): DayBudgetDao
}
