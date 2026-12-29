@file:OptIn(ExperimentalMaterial3Api::class)

package com.adawat.app.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.adawat.app.expenses.Expense
import com.adawat.app.expenses.ExpenseStore
import com.adawat.app.expenses.sumExpenses
import com.adawat.app.i18n.LocalStrings
import com.adawat.app.subs.CURRENCIES
import com.adawat.app.subs.formatAmount
import com.adawat.app.subs.formatMoney
import com.adawat.app.subs.formatNumber
import com.adawat.app.ui.components.AdawatTopBar
import com.adawat.app.ui.components.HeroCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

@Composable
fun SalaryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()

    var settings by remember { mutableStateOf<SalarySettings?>(null) }
    var currency by remember { mutableStateOf(CURRENCIES.first()) }
    var expenses by remember { mutableStateOf<List<Expense>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val (loadedSettings, loadedExpenses, storedCurrency) = withContext(Dispatchers.IO) {
            Triple(SalaryStore.load(context), ExpenseStore.load(context), SalaryStore.currency(context))
        }
        settings = loadedSettings
        expenses = loadedExpenses
        currency = loadedSettings?.currency ?: storedCurrency
        loaded = true
    }

    fun save(newSettings: SalarySettings) {
        settings = newSettings
        currency = newSettings.currency
        showEditor = false
        scope.launch(Dispatchers.IO) { SalaryStore.save(context, newSettings) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AdawatTopBar(title = s.salaryTitle, onBack = onBack) },
    ) { padding ->
        if (!loaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            val current = settings
            if (current == null) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 40.dp),
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Payments,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(34.dp),
                                    )
                                }
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = s.salarySetupTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = s.salarySetupDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 19.sp,
                                )
                                Spacer(Modifier.height(18.dp))
                                SalaryForm(
                                    initial = null,
                                    onSave = { save(it) },
                                )
                            }
                        }
                    }
                }
            } else {
                val today = LocalDate.now()
                val nextPayday = current.nextPayday(today)
                val daysLeft = current.daysUntilPayday(today)
                val cycleStart = current.cycleStart(today)
                val cycleExpenses = expenses
                    .filter { it.dateEpochDay >= cycleStart.toEpochDay() && it.dateEpochDay <= today.toEpochDay() }
                    .sortedByDescending { it.dateEpochDay }
                val spent = sumExpenses(cycleExpenses)
                val remaining = current.amount - spent
                val progress = if (current.amount > 0.0) (spent / current.amount).coerceIn(0.0, 1.0) else 0.0

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 40.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        HeroCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = s.nextSalary,
                                    color = Color.White.copy(alpha = 0.82f),
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    onClick = { showEditor = true },
                                    colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                                        contentColor = Color.White,
                                    ),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp),
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(s.editLabel, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            if (daysLeft == 0L) {
                                Text(
                                    text = s.paydayToday,
                                    color = Color.White,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            } else {
                                Text(
                                    text = s.daysLeft(daysLeft),
                                    color = Color.White,
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = s.formatDate(nextPayday),
                                color = Color.White.copy(alpha = 0.82f),
                                fontSize = 13.sp,
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                SalaryPill("${s.salaryAmountLabel}: ${formatAmount(current.amount)} $currency")
                                SalaryPill(s.daysUntilSalary)
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = s.salaryRemaining,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = formatMoney(remaining.coerceAtLeast(0.0), currency),
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (remaining < 0.0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = s.salarySpent,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = formatMoney(spent, currency),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                                LinearProgressIndicator(
                                    progress = { progress.toFloat() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = if (remaining < 0.0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                )
                                if (remaining < 0.0) {
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = "${s.salaryOverBudget}: ${formatMoney(-remaining, currency)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = s.salaryCycleExpenses,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 6.dp, start = 2.dp),
                        )
                    }

                    if (cycleExpenses.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = s.noCycleExpenses,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(18.dp),
                                )
                            }
                        }
                    } else {
                        items(cycleExpenses, key = { it.id }) { expense ->
                            CycleExpenseRow(expense = expense, currency = currency)
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        Dialog(
            onDismissRequest = { showEditor = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .imePadding(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(22.dp)
                ) {
                    Text(
                        text = s.editLabel + " " + s.salaryTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(16.dp))
                    SalaryForm(
                        initial = settings,
                        onSave = { save(it) },
                        onCancel = { showEditor = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun SalaryPill(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.14f),
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun SalaryForm(
    initial: SalarySettings?,
    onSave: (SalarySettings) -> Unit,
    onCancel: (() -> Unit)? = null,
) {
    val s = LocalStrings.current
    var amountText by remember { mutableStateOf(initial?.let { formatNumber(it.amount) } ?: "") }
    var currency by remember { mutableStateOf(initial?.currency ?: CURRENCIES.first()) }
    var paydayText by remember { mutableStateOf(initial?.payday?.toString() ?: "25") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = amountText,
            onValueChange = { raw ->
                amountText = raw.filter { it.isDigit() || it == '.' || it == ',' }.take(12)
                error = null
            },
            label = { Text("${s.salaryAmountLabel} ($currency)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
        )
        Spacer(Modifier.height(12.dp))

        Text(
            text = s.currencyLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CURRENCIES.forEach { option ->
                FilterChip(
                    selected = currency == option,
                    onClick = { currency = option },
                    label = { Text(option) },
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = paydayText,
            onValueChange = { raw ->
                paydayText = raw.filter { it.isDigit() }.take(2)
                error = null
            },
            label = { Text(s.salaryPaydayLabel) },
            placeholder = { Text(s.salaryPaydayHint) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
        )

        val errorText = error
        if (errorText != null) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (onCancel != null) {
                androidx.compose.material3.OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(s.cancel)
                }
            }
            Button(
                onClick = {
                    val amount = amountText.trim().replace(',', '.').toDoubleOrNull()
                    val payday = paydayText.trim().toIntOrNull()
                    when {
                        amount == null || !amount.isFinite() || amount <= 0.0 -> error = s.errorSalaryAmount
                        amount > 1_000_000_000.0 -> error = s.errorAmountTooLarge
                        payday == null || payday !in 1..31 -> error = s.errorSalaryPayday
                        else -> onSave(SalarySettings(amount = amount, currency = currency, payday = payday))
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(s.save, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CycleExpenseRow(expense: Expense, currency: String) {
    val s = LocalStrings.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${s.expenseCategory(expense.category)} • ${s.formatDate(expense.date)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = formatMoney(expense.amount, currency),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}
