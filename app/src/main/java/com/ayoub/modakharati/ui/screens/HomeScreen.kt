package com.ayoub.modakharati.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ayoub.modakharati.R
import com.ayoub.modakharati.Routes
import com.ayoub.modakharati.data.ExpenseCategory
import com.ayoub.modakharati.ui.MainViewModel
import com.ayoub.modakharati.ui.theme.NavyHero
import com.ayoub.modakharati.ui.theme.NavyHeroOn

fun categoryLabelRes(category: String): Int = when (category) {
    ExpenseCategory.NEEDS -> R.string.cat_needs
    ExpenseCategory.BREAKFAST -> R.string.cat_breakfast
    ExpenseCategory.LUNCH -> R.string.cat_lunch
    ExpenseCategory.DINNER -> R.string.cat_dinner
    ExpenseCategory.SHOPPING -> R.string.cat_shopping
    else -> R.string.cat_other
}

@Composable
fun HomeScreen(vm: MainViewModel, navController: NavController) {
    val income by vm.income.collectAsState()
    val division by vm.division.collectAsState()
    val monthSpent by vm.monthSpent.collectAsState()
    val todaySpent by vm.todaySpent.collectAsState()
    val todayExpenses by vm.todayExpenses.collectAsState()
    val byCategory by vm.monthByCategory.collectAsState()
    val userName by vm.userName.collectAsState()
    val loggedIn by vm.loggedIn.collectAsState()

    val remaining = (income - monthSpent).coerceAtLeast(0.0)
    val savingsProgress = if (division.savings > 0) {
        ((income - monthSpent) / division.savings).coerceIn(0.0, 1.0).toFloat()
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Dark navy hero with the coin 🪙 savings logo.
        Card(
            colors = CardDefaults.cardColors(containerColor = NavyHero, contentColor = NavyHeroOn),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("🪙 " + stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = if (loggedIn && userName.isNotBlank()) stringResource(R.string.welcome_back) + " " + userName
                    else stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        if (!vm.hasIncome()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.setup_title), fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.setup_body))
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { navController.navigate(Routes.INCOME) }) {
                        Text(stringResource(R.string.setup_button))
                    }
                }
            }
        }

        SummaryCard(stringResource(R.string.monthly_income), vm.formatMoney(income))
        SummaryCard(stringResource(R.string.spent_this_month), vm.formatMoney(monthSpent))
        SummaryCard(stringResource(R.string.remaining), vm.formatMoney(remaining))
        SummaryCard(stringResource(R.string.spent_today), vm.formatMoney(todaySpent))
        SummaryCard(stringResource(R.string.daily_amount), vm.formatMoney(division.dailyAmount))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("🪙 " + stringResource(R.string.savings), fontWeight = FontWeight.Bold)
                    Text(vm.formatMoney(division.savings))
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { savingsProgress },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.savings_hint),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Text(stringResource(R.string.month_by_category), fontWeight = FontWeight.Bold)
        ExpenseCategory.ALL.forEach { cat ->
            val total = byCategory[cat] ?: 0.0
            if (total > 0) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(categoryLabelRes(cat)))
                    Text(vm.formatMoney(total))
                }
            }
        }

        if (todayExpenses.isNotEmpty()) {
            Text(stringResource(R.string.today_expenses), fontWeight = FontWeight.Bold)
            todayExpenses.forEach { expense ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(categoryLabelRes(expense.category)))
                    Text(vm.formatMoney(expense.amount))
                }
            }
        }

        Button(
            onClick = { navController.navigate(Routes.EXPENSES) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.add_expense))
        }
    }
}

@Composable
fun SummaryCard(label: String, value: String) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label)
            Text(value, fontWeight = FontWeight.Bold)
        }
    }
}
