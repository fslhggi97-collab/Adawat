@file:OptIn(ExperimentalMaterial3Api::class)

package com.adawat.app.converter

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adawat.app.i18n.LocalStrings
import com.adawat.app.ui.components.AdawatTopBar
import com.adawat.app.ui.components.PickerDialog
import com.adawat.app.ui.components.PickerOption
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

private enum class UnitTarget { FROM, TO }

@Composable
fun ConverterScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val s = LocalStrings.current

    var category by remember { mutableStateOf(UnitCategory.LENGTH) }
    val initialPair = remember { UnitConverter.defaultPair(UnitCategory.LENGTH) }
    var from by remember { mutableStateOf(initialPair.first) }
    var to by remember { mutableStateOf(initialPair.second) }
    var input by remember { mutableStateOf("1") }
    var pickerFor by remember { mutableStateOf<UnitTarget?>(null) }

    val parsed = input.trim().replace(',', '.').toDoubleOrNull()
    val result = if (parsed != null && parsed.isFinite()) UnitConverter.convert(parsed, from, to) else null
    val resultText = if (result != null) formatResult(result) else "—"
    val unitRate = formatResult(UnitConverter.convert(1.0, from, to))

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AdawatTopBar(title = s.converterTitle, onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                UnitCategory.entries.forEach { option ->
                    FilterChip(
                        selected = category == option,
                        onClick = {
                            if (category != option) {
                                category = option
                                val pair = UnitConverter.defaultPair(option)
                                from = pair.first
                                to = pair.second
                            }
                        },
                        label = { Text(s.unitCategory(option)) },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = s.fromUnit,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = input,
                        onValueChange = { raw ->
                            input = raw.filter { it.isDigit() || it == '.' || it == ',' || it == '-' }.take(18)
                        },
                        placeholder = { Text(s.enterValue) },
                        singleLine = true,
                        isError = input.isNotBlank() && parsed == null,
                        supportingText = {
                            if (input.isNotBlank() && parsed == null) {
                                Text(s.invalidNumber)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    UnitButton(
                        unit = from,
                        onClick = { pickerFor = UnitTarget.FROM },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        IconButton(
                            onClick = {
                                val temp = from
                                from = to
                                to = temp
                            },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapVert,
                                contentDescription = s.swapUnits,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }

                    Text(
                        text = s.toUnit,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    UnitButton(
                        unit = to,
                        onClick = { pickerFor = UnitTarget.TO },
                    )

                    Spacer(Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = s.resultLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = resultText,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = s.unitSymbol(to),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 5.dp),
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "1 ${s.unitSymbol(from)} = $unitRate ${s.unitSymbol(to)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    FilledTonalButton(
                        onClick = {
                            val textToCopy = "$resultText ${s.unitSymbol(to)}"
                            try {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("result", textToCopy))
                                Toast.makeText(context, s.copied, Toast.LENGTH_SHORT).show()
                            } catch (_: Exception) {
                                Toast.makeText(context, s.copyFailed, Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = result != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(),
                    ) {
                        Text(s.copyResult, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Spacer(Modifier.navigationBarsPadding())
        }
    }

    pickerFor?.let { target ->
        val options = UnitConverter.unitsFor(category).map { unit ->
            PickerOption(
                value = unit,
                label = s.unitName(unit),
                subtitle = s.unitSymbol(unit),
            )
        }
        PickerDialog(
            title = if (target == UnitTarget.FROM) s.fromUnit else s.toUnit,
            options = options,
            selected = if (target == UnitTarget.FROM) from else to,
            onSelect = { unit ->
                if (target == UnitTarget.FROM) from = unit else to = unit
            },
            onDismiss = { pickerFor = null },
        )
    }
}

@Composable
private fun UnitButton(unit: UnitDef, onClick: () -> Unit) {
    val s = LocalStrings.current
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(
            text = "${s.unitName(unit)} (${s.unitSymbol(unit)})",
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "▾",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun formatResult(value: Double): String {
    if (!value.isFinite()) return "—"
    if (value == 0.0) return "0"
    val absValue = abs(value)
    if (absValue >= 1e12 || absValue < 1e-6) {
        return String.format(Locale.US, "%.6g", value)
    }
    val formatter = DecimalFormat("0.######", DecimalFormatSymbols(Locale.US))
    return formatter.format(value)
}
