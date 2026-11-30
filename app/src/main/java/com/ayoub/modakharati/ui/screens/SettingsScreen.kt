package com.ayoub.modakharati.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import com.ayoub.modakharati.R
import com.ayoub.modakharati.ui.MainViewModel

/**
 * Settings: language, optional login (guest is the default, nothing is
 * gated), and clear-all with two-tap confirm — clear this month only,
 * or clear all months and years.
 */
@Composable
fun SettingsScreen(vm: MainViewModel) {
    val language by vm.language.collectAsState()
    val currencyCode by vm.currencyCode.collectAsState()
    val userName by vm.userName.collectAsState()
    val userEmail by vm.userEmail.collectAsState()
    val loggedIn by vm.loggedIn.collectAsState()
    val yearMonth by vm.selectedYearMonth.collectAsState()

    var nameText by remember { mutableStateOf("") }
    var emailText by remember { mutableStateOf("") }
    var showClearMonthConfirm by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.settings_title), style = androidx.compose.material3.MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        // ---- Optional login (not mandatory) ----
        Text(stringResource(R.string.login_title), fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.login_hint))
        if (loggedIn) {
            Text(stringResource(R.string.logged_in_as) + " " + userName + " (" + userEmail + ")")
            OutlinedButton(onClick = { vm.logout() }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.logout))
            }
        } else {
            OutlinedTextField(
                value = nameText,
                onValueChange = { nameText = it },
                label = { Text(stringResource(R.string.name)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = emailText,
                onValueChange = { emailText = it },
                label = { Text(stringResource(R.string.email)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = {
                    if (nameText.isNotBlank() && emailText.isNotBlank()) {
                        vm.login(nameText.trim(), emailText.trim())
                        nameText = ""
                        emailText = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.login))
            }
            Text(stringResource(R.string.continue_as_guest))
        }

        Text(stringResource(R.string.language), fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.setLanguage("ar") }) { Text("العربية") }
            OutlinedButton(onClick = { vm.setLanguage("en") }) { Text("English") }
        }
        Text(stringResource(R.string.current_language) + ": " + if (language == "ar") "العربية" else "English")
        Text(stringResource(R.string.current_currency) + ": $currencyCode")

        Text(stringResource(R.string.about_title), fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.about_body))

        // ---- Clear this month only (two-tap confirm) ----
        Text(stringResource(R.string.danger_zone), fontWeight = FontWeight.Bold)
        if (!showClearMonthConfirm) {
            OutlinedButton(onClick = { showClearMonthConfirm = true }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.clear_this_month) + " (" + vm.monthLabel(yearMonth) + ")")
            }
        } else {
            Text(stringResource(R.string.clear_month_confirm))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.clearCurrentMonth(); showClearMonthConfirm = false }) {
                    Text(stringResource(R.string.yes_delete))
                }
                OutlinedButton(onClick = { showClearMonthConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }

        // ---- Clear all months and years (two-tap confirm) ----
        if (!showResetConfirm) {
            OutlinedButton(onClick = { showResetConfirm = true }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.reset_data))
            }
        } else {
            Text(stringResource(R.string.reset_confirm))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.resetAllData(); showResetConfirm = false }) {
                    Text(stringResource(R.string.yes_delete))
                }
                OutlinedButton(onClick = { showResetConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    }
}
