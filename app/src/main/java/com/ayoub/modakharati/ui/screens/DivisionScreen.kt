package com.ayoub.modakharati.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ayoub.modakharati.R
import com.ayoub.modakharati.ui.MainViewModel

/**
 * Salary division by DIRECT AMOUNTS (no percentages, no checkboxes).
 * The user types exactly how much for savings / needs / shopping;
 * the daily amount is the remainder of the income. The percentage is
 * shown only as a small indicator next to each amount.
 */
@Composable
fun DivisionScreen(vm: MainViewModel) {
    val income by vm.income.collectAsState()
    val division by vm.division.collectAsState()
    val savingsAmt by vm.savingsAmount.collectAsState()
    val needsAmt by vm.needsAmount.collectAsState()
    val shoppingAmt by vm.shoppingAmount.collectAsState()

    var savingsText by remember(savingsAmt) { mutableStateOf(if (savingsAmt > 0) vm.formatNumber(savingsAmt) else "") }
    var needsText by remember(needsAmt) { mutableStateOf(if (needsAmt > 0) vm.formatNumber(needsAmt) else "") }
    var shoppingText by remember(shoppingAmt) { mutableStateOf(if (shoppingAmt > 0) vm.formatNumber(shoppingAmt) else "") }

    fun pctOf(amount: Double): String =
        if (income > 0) "(${vm.formatNumber(amount / income * 100)}%)" else ""

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.division_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.division_hint))
        Text(stringResource(R.string.monthly_income) + ": " + vm.formatMoney(income), fontWeight = FontWeight.Bold)

        AmountRow(
            label = stringResource(R.string.savings) + " 🪙",
            value = savingsText,
            onChange = { savingsText = it.filter { c -> c.isDigit() || c == '.' } },
            hint = pctOf(savingsText.toDoubleOrNull() ?: 0.0)
        )
        AmountRow(
            label = stringResource(R.string.needs),
            value = needsText,
            onChange = { needsText = it.filter { c -> c.isDigit() || c == '.' } },
            hint = pctOf(needsText.toDoubleOrNull() ?: 0.0)
        )
        AmountRow(
            label = stringResource(R.string.shopping),
            value = shoppingText,
            onChange = { shoppingText = it.filter { c -> c.isDigit() || c == '.' } },
            hint = pctOf(shoppingText.toDoubleOrNull() ?: 0.0)
        )

        if (division.overIncome) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(R.string.over_income_warning),
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.daily_spending), fontWeight = FontWeight.Bold)
                    Text(vm.formatMoney(division.dailyAmount), fontWeight = FontWeight.Bold)
                }
                Text(stringResource(R.string.daily_pool) + ": " + vm.formatMoney(division.dailyPool))
                Text(stringResource(R.string.days_in_month) + ": " + vm.daysInSelectedMonth())
            }
        }

        Button(
            onClick = {
                vm.setDivision(
                    savingsText.toDoubleOrNull() ?: 0.0,
                    needsText.toDoubleOrNull() ?: 0.0,
                    shoppingText.toDoubleOrNull() ?: 0.0
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.save_division))
        }
        Button(
            onClick = { vm.applyDivisionToAllDays() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.apply_daily_to_planner))
        }
    }
}

@Composable
fun AmountRow(label: String, value: String, onChange: (String) -> Unit, hint: String) {
    Column {
        Text(label, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            label = { Text(label) },
            trailingIcon = { Text(hint) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}
