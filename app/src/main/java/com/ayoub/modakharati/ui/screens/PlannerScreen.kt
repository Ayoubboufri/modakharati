package com.ayoub.modakharati.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ayoub.modakharati.R
import com.ayoub.modakharati.ui.MainViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Daily planner with:
 * - month/year selector (prev/next month and year, user picks the period)
 * - checkboxes to tick days; bulk actions apply to ticked days only
 * - color system: days with the same planned amount share one color + legend
 * - locked days: a day with a planned amount is locked — editable only,
 *   bulk/distribute skip it
 */
@Composable
fun PlannerScreen(vm: MainViewModel) {
    val division by vm.division.collectAsState()
    val budgets by vm.dayBudgets.collectAsState()
    val checkedDays by vm.checkedDays.collectAsState()
    val lockedDays by vm.lockedDays.collectAsState()
    val colorMap by vm.dayColorMap.collectAsState()
    val yearMonth by vm.selectedYearMonth.collectAsState()

    var bulkText by remember { mutableStateOf("") }
    var applied by remember { mutableStateOf(false) }
    var editingDay by remember { mutableStateOf<LocalDate?>(null) }
    var editText by remember { mutableStateOf("") }

    val days = vm.allDaysOfSelectedMonth()
    val dateFormatter = DateTimeFormatter.ofPattern("dd", Locale.US)

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.planner_title), style = androidx.compose.material3.MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.planner_hint))

        // ---- Month / year selector ----
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = { vm.shiftMonth(-1) }) { Text("‹") }
                    Text(vm.monthLabel(yearMonth), fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { vm.shiftMonth(1) }) { Text("›") }
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = { vm.shiftYear(-1) }) { Text("‹ " + stringResource(R.string.year)) }
                    Text(stringResource(R.string.days_in_month) + ": " + vm.daysInSelectedMonth())
                    OutlinedButton(onClick = { vm.shiftYear(1) }) { Text(stringResource(R.string.year) + " ›") }
                }
            }
        }

        Text(stringResource(R.string.suggested_daily) + ": " + vm.formatMoney(division.dailyAmount), fontWeight = FontWeight.Bold)

        // ---- Color legend: same amount = same color ----
        if (colorMap.isNotEmpty()) {
            Text(stringResource(R.string.color_legend), fontWeight = FontWeight.Bold)
            colorMap.entries.forEach { (amount, hex) ->
                val count = budgets.count { it.plannedAmount == amount }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(16.dp).background(vm.colorForAmount(amount)))
                    Text(vm.formatMoney(amount) + " — " + vm.formatNumber(count.toDouble()) + " " + stringResource(R.string.days))
                }
            }
        }

        // ---- Bulk amount: applies to checked (open) days, or to all open days ----
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = bulkText,
                onValueChange = { bulkText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text(stringResource(R.string.amount_for_all_days)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Button(onClick = {
                bulkText.toDoubleOrNull()?.let {
                    if (checkedDays.isNotEmpty()) vm.applyToCheckedDays(it) else vm.applyToAllDays(it)
                    applied = true
                }
            }) {
                Text(stringResource(R.string.apply_all))
            }
        }
        if (applied) Text(stringResource(R.string.applied_all_days))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { vm.applyDivisionToAllDays() }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.use_division_daily))
            }
            OutlinedButton(onClick = { vm.distributeRemaining() }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.distribute_remaining))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { vm.selectAllOpenDays() }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.select_all))
            }
            OutlinedButton(
                onClick = { vm.deleteCheckedDays() },
                modifier = Modifier.weight(1f),
                enabled = checkedDays.isNotEmpty()
            ) {
                Text(stringResource(R.string.delete_selected_days))
            }
        }
        if (checkedDays.isNotEmpty()) {
            Text(stringResource(R.string.checked_days_count) + ": " + vm.formatNumber(checkedDays.size.toDouble()))
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
            items(days) { day ->
                val budget = budgets.firstOrNull { it.date == day.toString() }
                val planned = budget?.plannedAmount ?: division.dailyAmount
                val locked = lockedDays.contains(day)
                val spent = vm.spentOn(day)
                val isChecked = checkedDays.contains(day)
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth()) {
                        // 5px colored top band — the day color system.
                        Box(
                            Modifier.fillMaxWidth().height(5.dp)
                                .background(if (budget != null) vm.colorForAmount(planned) else androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant)
                        )
                        Row(
                            Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { if (!locked) vm.toggleCheckedDay(day) },
                                enabled = !locked
                            )
                            Column(Modifier.weight(1f)) {
                                Text(
                                    vm.weekdayName(day) + " " + day.format(dateFormatter),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(stringResource(R.string.planned) + ": " + vm.formatMoney(planned))
                                Text(stringResource(R.string.spent) + ": " + vm.formatMoney(spent))
                                if (locked) Text("🔒 " + stringResource(R.string.locked))
                            }
                            if (locked) {
                                OutlinedButton(onClick = {
                                    editingDay = day
                                    editText = vm.formatNumber(planned)
                                }) {
                                    Text("✏️ " + stringResource(R.string.edit))
                                }
                            } else {
                                OutlinedButton(onClick = {
                                    editingDay = day
                                    editText = vm.formatNumber(planned)
                                }) {
                                    Text(stringResource(R.string.set_amount))
                                }
                            }
                        }
                        if (editingDay == day) {
                            Row(
                                Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = editText,
                                    onValueChange = { editText = it.filter { c -> c.isDigit() || c == '.' } },
                                    label = { Text(stringResource(R.string.amount)) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                Button(onClick = {
                                    editText.toDoubleOrNull()?.let { vm.editDayBudget(day, it) }
                                    editingDay = null
                                }) {
                                    Text(stringResource(R.string.save_and_lock))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
