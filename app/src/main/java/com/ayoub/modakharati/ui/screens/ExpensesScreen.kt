package com.ayoub.modakharati.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.ayoub.modakharati.data.Expense
import com.ayoub.modakharati.data.ExpenseCategory
import com.ayoub.modakharati.ui.MainViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Daily expenses:
 * - the expense is added to ALL checked days at once (banner shows the
 *   checked days); when nothing is checked it goes to the selected day only
 * - expenses are deleted by selection (checkboxes + select-all + delete selected)
 * - any expense can be edited in place; totals update immediately
 */
@Composable
fun ExpensesScreen(vm: MainViewModel) {
    val todayExpenses by vm.todayExpenses.collectAsState()
    val todaySpent by vm.todaySpent.collectAsState()
    val selectedDate by vm.selectedDate.collectAsState()
    val checkedDays by vm.checkedDays.collectAsState()
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ExpenseCategory.NEEDS) }
    var checkedExpenseIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var editingExpense by remember { mutableStateOf<Expense?>(null) }
    var editAmountText by remember { mutableStateOf("") }
    var editNoteText by remember { mutableStateOf("") }

    val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US)

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.expenses_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.today) + ": " + selectedDate.format(dateFormatter))
        Text(stringResource(R.string.spent_today) + ": " + vm.formatMoney(todaySpent), fontWeight = FontWeight.Bold)

        // ---- Target banner: checked days get this expense too ----
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (checkedDays.isNotEmpty()) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (checkedDays.isEmpty()) {
                    stringResource(R.string.expense_target_single) + " " + selectedDate.format(dateFormatter)
                } else {
                    stringResource(R.string.expense_target_checked) + " " +
                        checkedDays.sorted().joinToString(", ") { it.format(DateTimeFormatter.ofPattern("dd", Locale.US)) }
                },
                modifier = Modifier.padding(12.dp),
                fontWeight = FontWeight.Bold
            )
        }

        Text(stringResource(R.string.category), fontWeight = FontWeight.Bold)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ExpenseCategory.ALL.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { cat ->
                        Button(
                            onClick = { category = cat },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(categoryLabelRes(cat)))
                        }
                    }
                }
            }
        }
        Text(stringResource(R.string.selected_category) + ": " + stringResource(categoryLabelRes(category)))

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
            label = { Text(stringResource(R.string.amount)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = noteText,
            onValueChange = { noteText = it },
            label = { Text(stringResource(R.string.note_optional)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Button(
            onClick = {
                amountText.toDoubleOrNull()?.let {
                    vm.addExpenseToCheckedDays(category, it, noteText)
                    amountText = ""
                    noteText = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.add_expense))
        }

        // ---- Delete by selection ----
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = {
                    checkedExpenseIds = if (checkedExpenseIds.size == todayExpenses.size) emptySet()
                    else todayExpenses.map { it.id }.toSet()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.select_all_today))
            }
            OutlinedButton(
                onClick = {
                    vm.deleteExpensesByIds(checkedExpenseIds.toList())
                    checkedExpenseIds = emptySet()
                },
                modifier = Modifier.weight(1f),
                enabled = checkedExpenseIds.isNotEmpty()
            ) {
                Text(stringResource(R.string.delete_selected))
            }
        }
        if (checkedExpenseIds.isNotEmpty()) {
            Text(stringResource(R.string.selected_count) + ": " + vm.formatNumber(checkedExpenseIds.size.toDouble()))
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
            items(todayExpenses) { expense ->
                Card(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checkedExpenseIds.contains(expense.id),
                            onCheckedChange = {
                                checkedExpenseIds = if (checkedExpenseIds.contains(expense.id)) {
                                    checkedExpenseIds - expense.id
                                } else {
                                    checkedExpenseIds + expense.id
                                }
                            }
                        )
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(categoryLabelRes(expense.category)), fontWeight = FontWeight.Bold)
                            if (expense.note.isNotBlank()) Text(expense.note)
                            Text(vm.formatMoney(expense.amount))
                        }
                        IconButton(onClick = {
                            editingExpense = expense
                            editAmountText = vm.formatNumber(expense.amount)
                            editNoteText = expense.note
                        }) {
                            Text("✏️")
                        }
                        IconButton(onClick = { vm.deleteExpense(expense) }) {
                            Text("🗑️")
                        }
                    }
                    if (editingExpense?.id == expense.id) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = editAmountText,
                                onValueChange = { editAmountText = it.filter { c -> c.isDigit() || c == '.' } },
                                label = { Text(stringResource(R.string.amount)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = editNoteText,
                                onValueChange = { editNoteText = it },
                                label = { Text(stringResource(R.string.note_optional)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    editAmountText.toDoubleOrNull()?.let {
                                        vm.updateExpense(expense.copy(amount = it, note = editNoteText))
                                    }
                                    editingExpense = null
                                }, modifier = Modifier.weight(1f)) {
                                    Text(stringResource(R.string.save_edit))
                                }
                                OutlinedButton(onClick = { editingExpense = null }, modifier = Modifier.weight(1f)) {
                                    Text(stringResource(R.string.cancel))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
