@file:OptIn(ExperimentalMaterial3Api::class)

package com.adawat.app.subs

import android.Manifest
import android.app.DatePickerDialog
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.adawat.app.i18n.LocalStrings
import com.adawat.app.ui.components.AdawatTopBar
import com.adawat.app.ui.components.HeroCard
import com.adawat.app.ui.theme.LocalMonochrome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import java.util.UUID

@Composable
fun SubscriptionScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val s = LocalStrings.current

    var subs by remember { mutableStateOf<List<Subscription>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Subscription?>(null) }
    var deleteTarget by remember { mutableStateOf<Subscription?>(null) }
    var reminders by remember { mutableStateOf(true) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            reminders = true
            SubscriptionStore.setRemindersEnabled(context, true)
            RenewalWorker.schedule(context)
        } else {
            reminders = false
            SubscriptionStore.setRemindersEnabled(context, false)
            Toast.makeText(context, s.notificationsDenied, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        subs = withContext(Dispatchers.IO) { SubscriptionStore.loadNormalized(context) }
        reminders = SubscriptionStore.remindersEnabled(context)
        loaded = true
    }

    fun persist(newSubs: List<Subscription>) {
        subs = newSubs
        SubscriptionStore.save(context, newSubs)
        com.adawat.app.widget.WidgetSupport.updateAll(context)
    }

    val onToggleReminders: (Boolean) -> Unit = { checked ->
        if (!checked) {
            reminders = false
            SubscriptionStore.setRemindersEnabled(context, false)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !hasNotificationPermission(context)
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            reminders = true
            SubscriptionStore.setRemindersEnabled(context, true)
            RenewalWorker.schedule(context)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AdawatTopBar(title = s.subsTitle, onBack = onBack)
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editing = null
                    showEditor = true
                },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text(s.addSubscription, fontWeight = FontWeight.Bold) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp),
            )
        },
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 10.dp,
                    bottom = 110.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { SummaryCard(subs) }
                item { ReminderCard(reminders = reminders, onToggle = onToggleReminders) }

                if (subs.isEmpty()) {
                    item {
                        EmptySubscriptions(
                            onAdd = {
                                editing = null
                                showEditor = true
                            }
                        )
                    }
                } else {
                    item {
                        Text(
                            text = s.yourSubs(subs.size),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 6.dp, start = 2.dp),
                        )
                    }
                    items(subs.sortedBy { it.renewalEpochDay }, key = { it.id }) { sub ->
                        SubscriptionRow(
                            sub = sub,
                            onEdit = {
                                editing = sub
                                showEditor = true
                            },
                            onDelete = { deleteTarget = sub },
                        )
                    }
                }
            }
        }
    }

    if (showEditor) {
        SubscriptionEditorDialog(
            initial = editing,
            onDismiss = { showEditor = false },
            onSave = { sub ->
                val exists = subs.any { it.id == sub.id }
                val updated = if (exists) {
                    subs.map { if (it.id == sub.id) sub else it }
                } else {
                    subs + sub
                }
                persist(updated)
                showEditor = false
            },
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = {
                Text(text = s.deleteSubTitle, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(s.deleteSubMessage(target.name))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        persist(subs.filterNot { it.id == target.id })
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text(s.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(s.cancel)
                }
            },
        )
    }
}

@Composable
private fun SummaryCard(subs: List<Subscription>) {
    val s = LocalStrings.current
    val monthlyTotals = subs.groupBy { it.currency }
        .mapValues { entry -> entry.value.sumOf { it.monthlyCost } }
    val yearlyTotals = subs.groupBy { it.currency }
        .mapValues { entry -> entry.value.sumOf { it.yearlyCost } }

    HeroCard {
            Text(
                text = s.monthlyTotal,
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(8.dp))
            if (monthlyTotals.isEmpty()) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "0.00",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = s.startAddingSubs,
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 5.dp),
                    )
                }
            } else {
                monthlyTotals.forEach { (currency, total) ->
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.padding(bottom = 2.dp),
                    ) {
                        Text(
                            text = formatAmount(total),
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = currency,
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 5.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                InfoPill(s.subscriptionsCount(subs.size))
                val singleCurrency = monthlyTotals.keys.singleOrNull()
                if (singleCurrency != null) {
                    val yearly = yearlyTotals[singleCurrency] ?: 0.0
                    InfoPill(s.yearlyTotal(formatAmount(yearly), singleCurrency))
                }
            }
    }
}

@Composable
private fun InfoPill(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.14f),
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun ReminderCard(
    reminders: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val s = LocalStrings.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = s.reminderTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = s.reminderSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = reminders, onCheckedChange = onToggle)
        }
    }
}

@Composable
private fun EmptySubscriptions(onAdd: () -> Unit) {
    val s = LocalStrings.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 28.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.tertiaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Subscriptions,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(34.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = s.emptySubsTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = s.emptySubsDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp,
            )
            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = onAdd,
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(s.addFirstSub)
            }
        }
    }
}

@Composable
private fun SubscriptionRow(
    sub: Subscription,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val s = LocalStrings.current
    val accent = if (LocalMonochrome.current) Color.White else accentColorFor(sub.name)
    val days = sub.daysUntilRenewal()

    Surface(
        onClick = onEdit,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = sub.name.trim().take(1).uppercase(Locale.getDefault()).ifBlank { "؟" },
                    color = accent,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sub.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${formatMoney(sub.price, sub.currency)} ${s.cyclePerLabel(sub.cycle)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(5.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DueBadge(days)
                    Text(
                        text = s.renewalOn(sub.renewalDate),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = s.deleteSubscription(sub.name),
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                )
            }
        }
    }
}

@Composable
private fun DueBadge(days: Long) {
    val s = LocalStrings.current
    val label: String = s.dueLabel(days)
    val container: Color
    val content: Color
    when {
        days < 0 -> {
            container = MaterialTheme.colorScheme.errorContainer
            content = MaterialTheme.colorScheme.onErrorContainer
        }
        days == 0L -> {
            container = MaterialTheme.colorScheme.errorContainer
            content = MaterialTheme.colorScheme.onErrorContainer
        }
        days == 1L -> {
            container = MaterialTheme.colorScheme.secondaryContainer
            content = MaterialTheme.colorScheme.onSecondaryContainer
        }
        days <= 3L -> {
            container = MaterialTheme.colorScheme.secondaryContainer
            content = MaterialTheme.colorScheme.onSecondaryContainer
        }
        else -> {
            container = MaterialTheme.colorScheme.primaryContainer
            content = MaterialTheme.colorScheme.onPrimaryContainer
        }
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = container,
    ) {
        Text(
            text = label,
            color = content,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun SubscriptionEditorDialog(
    initial: Subscription?,
    onDismiss: () -> Unit,
    onSave: (Subscription) -> Unit,
) {
    val context = LocalContext.current
    val s = LocalStrings.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var priceText by remember { mutableStateOf(initial?.let { formatNumber(it.price) } ?: "") }
    var currency by remember { mutableStateOf(initial?.currency ?: CURRENCIES.first()) }
    var cycle by remember { mutableStateOf(initial?.cycle ?: BillingCycle.MONTHLY) }
    var date by remember { mutableStateOf(initial?.renewalDate ?: LocalDate.now().plusMonths(1)) }
    var error by remember { mutableStateOf<String?>(null) }

    fun openDatePicker() {
        val todayStart = LocalDate.now()
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                date = LocalDate.of(year, month + 1, dayOfMonth)
            },
            date.year,
            date.monthValue - 1,
            date.dayOfMonth,
        ).apply {
            datePicker.minDate = todayStart
        }.show()
    }

    Dialog(
        onDismissRequest = onDismiss,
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
                    text = if (initial == null) s.addSubscription else s.editSubscription,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        error = null
                    },
                    label = { Text(s.subNameLabel) },
                    placeholder = { Text(s.subNameHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = priceText,
                    onValueChange = {
                        priceText = it
                        error = null
                    },
                    label = { Text(s.priceLabel) },
                    placeholder = { Text(s.priceHint) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(14.dp))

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

                Text(
                    text = s.billingCycleLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BillingCycle.entries.forEach { option ->
                        FilterChip(
                            selected = cycle == option,
                            onClick = { cycle = option },
                            label = { Text(s.cycleLabel(option)) },
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))

                Text(
                    text = s.nextRenewalLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { openDatePicker() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = s.formatDate(date),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Start,
                    )
                    Icon(
                        imageVector = Icons.Rounded.EditCalendar,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }

                val errorText = error
                if (errorText != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = errorText,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(s.cancel)
                    }
                    Button(
                        onClick = {
                            val trimmedName = name.trim()
                            val price = priceText.trim().replace(',', '.').toDoubleOrNull()
                            when {
                                trimmedName.isEmpty() -> {
                                    error = s.errorName
                                }
                                price == null || !price.isFinite() || price <= 0.0 -> {
                                    error = s.errorPrice
                                }
                                price > 1_000_000.0 -> {
                                    error = s.errorPriceTooLarge
                                }
                                else -> {
                                    onSave(
                                        Subscription(
                                            id = initial?.id ?: UUID.randomUUID().toString(),
                                            name = trimmedName,
                                            price = price,
                                            currency = currency,
                                            cycle = cycle,
                                            renewalEpochDay = date.toEpochDay(),
                                        )
                                    )
                                }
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
    }
}

private fun accentColorFor(name: String): Color {
    val palette = listOf(
        Color(0xFF0D9488),
        Color(0xFFD97706),
        Color(0xFF2563EB),
        Color(0xFFDB2777),
        Color(0xFF7C3AED),
        Color(0xFF059669),
    )
    val index = (name.hashCode() and Int.MAX_VALUE) % palette.size
    return palette[index]
}
