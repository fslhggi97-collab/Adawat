@file:OptIn(ExperimentalMaterial3Api::class)

package com.adawat.app.prayer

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adawat.app.i18n.LocalStrings
import com.adawat.app.ui.components.AdawatTopBar
import com.adawat.app.ui.components.HeroCard
import com.adawat.app.ui.components.PickerDialog
import com.adawat.app.ui.components.PickerOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

@Composable
fun PrayerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()

    var settings by remember { mutableStateOf<PrayerSettings?>(null) }
    var loaded by remember { mutableStateOf(false) }
    var showCityPicker by remember { mutableStateOf(false) }
    var tick by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        settings = withContext(Dispatchers.IO) { PrayerStore.load(context) }
        loaded = true
        while (true) {
            delay(1000)
            tick = System.currentTimeMillis()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AdawatTopBar(title = s.prayerTitle, onBack = onBack) },
    ) { padding ->
        val current = settings
        if (!loaded || current == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val zone = remember(current.city.id) { zoneOf(current.city) }
        val now = remember(tick, zone) { ZonedDateTime.ofInstant(Instant.ofEpochMilli(tick), zone) }
        val today = PrayerCalculator.times(
            date = now.toLocalDate(),
            lat = current.city.lat,
            lng = current.city.lng,
            zone = zone,
            method = current.method,
        )
        val next = remember(tick / 1000, current) { PrayerCalculator.nextPrayer(current, now) }
        val target = ZonedDateTime.of(next.dateTime, zone)
        val remainingSeconds = Duration.between(now, target).seconds.coerceAtLeast(0L)
        val hours = remainingSeconds / 3600
        val minutes = (remainingSeconds % 3600) / 60
        val seconds = remainingSeconds % 60

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(10.dp))

            HeroCard {
                Text(
                    text = "${s.nextPrayerLabel} • ${s.formatDate(now.toLocalDate())}",
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = s.prayerName(next.name),
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = s.formatTime(next.dateTime.toLocalTime()),
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                if (next.tomorrow) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = s.tomorrowLabel,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${s.remainingLabel}: ${s.countdown(hours, minutes, seconds)}",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            Spacer(Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedButton(
                        onClick = { showCityPicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = s.cityLabel(current.city),
                            modifier = Modifier.weight(1f),
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "▾",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = s.methodLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PrayerMethod.entries.forEach { option ->
                            FilterChip(
                                selected = current.method == option,
                                onClick = {
                                    if (current.method != option) {
                                        settings = current.copy(method = option)
                                        scope.launch(Dispatchers.IO) {
                                            PrayerStore.saveMethod(context, option)
                                        }
                                    }
                                },
                                label = { Text(s.prayerMethodName(option)) },
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    PrayerName.entries.forEach { name ->
                        val isNext = !next.tomorrow && next.name == name
                        PrayerRow(
                            name = s.prayerName(name),
                            time = s.formatTime(today.timeOf(name)),
                            icon = prayerIcon(name),
                            highlighted = isNext,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp, horizontal = 14.dp)
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    )
                    PrayerRow(
                        name = s.sunriseLabel,
                        time = s.formatTime(today.sunrise),
                        icon = Icons.Rounded.WbSunny,
                        highlighted = false,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = s.prayerNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Spacer(Modifier.height(24.dp))
            Spacer(Modifier.navigationBarsPadding())
        }
    }

    if (showCityPicker) {
        val s2 = LocalStrings.current
        val options = PRAYER_CITIES.map { city ->
            PickerOption(
                value = city,
                label = if (s2.isArabic) city.arName else city.enName,
                subtitle = if (s2.isArabic) city.arCountry else city.enCountry,
            )
        }
        PickerDialog(
            title = s.chooseCityTitle,
            options = options,
            selected = settings?.city,
            onSelect = { city ->
                settings = PrayerSettings(city = city, method = city.defaultMethod)
                scope.launch(Dispatchers.IO) { PrayerStore.saveCity(context, city.id) }
            },
            onDismiss = { showCityPicker = false },
        )
    }
}

@Composable
private fun PrayerRow(
    name: String,
    time: String,
    icon: ImageVector,
    highlighted: Boolean,
) {
    val containerColor = if (highlighted) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val contentColor = if (highlighted) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlighted) contentColor else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (highlighted) FontWeight.ExtraBold else FontWeight.Medium,
                color = contentColor,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = time,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (highlighted) FontWeight.ExtraBold else FontWeight.Bold,
                color = contentColor,
            )
        }
    }
}

private fun prayerIcon(name: PrayerName): ImageVector = when (name) {
    PrayerName.FAJR -> Icons.Rounded.NightsStay
    PrayerName.DHUHR -> Icons.Rounded.WbSunny
    PrayerName.ASR -> Icons.Rounded.Cloud
    PrayerName.MAGHRIB -> Icons.Rounded.WbTwilight
    PrayerName.ISHA -> Icons.Rounded.NightsStay
}
