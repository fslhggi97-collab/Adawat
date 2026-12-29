@file:OptIn(ExperimentalMaterial3Api::class)

package com.adawat.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adawat.app.i18n.LocalStrings

@Composable
fun HomeScreen(
    onOpenQr: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenSubs: () -> Unit,
    onOpenExpenses: () -> Unit,
    onOpenSalary: () -> Unit,
    onOpenConverter: () -> Unit,
    onOpenPrayer: () -> Unit,
    onOpenCompressor: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val s = LocalStrings.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background,
                    ),
                    endY = 950f,
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(22.dp))

            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(58.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = s.logoLetter,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.appName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = s.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = s.settingsTitle,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Privacy pill
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                tonalElevation = 1.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = s.privacyPill,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(26.dp))

            // ---------- Scan & capture ----------
            SectionTitle(s.scanSection)

            ToolCard(
                title = s.qrTitle,
                description = s.qrHomeDesc,
                icon = Icons.Rounded.QrCodeScanner,
                tint = MaterialTheme.colorScheme.primary,
                onClick = onOpenQr,
            )

            Spacer(Modifier.height(12.dp))

            ToolCard(
                title = s.scannerTitle,
                description = s.scannerHomeDesc,
                icon = Icons.Rounded.DocumentScanner,
                tint = MaterialTheme.colorScheme.secondary,
                onClick = onOpenScanner,
            )

            Spacer(Modifier.height(22.dp))

            // ---------- Money & spending ----------
            SectionTitle(s.moneySection)

            ToolCard(
                title = s.subsTitle,
                description = s.subsHomeDesc,
                icon = Icons.Rounded.Subscriptions,
                tint = MaterialTheme.colorScheme.tertiary,
                onClick = onOpenSubs,
            )

            Spacer(Modifier.height(12.dp))

            ToolCard(
                title = s.expensesTitle,
                description = s.expensesHomeDesc,
                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                tint = MaterialTheme.colorScheme.primary,
                onClick = onOpenExpenses,
            )

            Spacer(Modifier.height(12.dp))

            ToolCard(
                title = s.salaryTitle,
                description = s.salaryHomeDesc,
                icon = Icons.Rounded.Payments,
                tint = MaterialTheme.colorScheme.secondary,
                onClick = onOpenSalary,
            )

            Spacer(Modifier.height(22.dp))

            // ---------- Everyday tools ----------
            SectionTitle(s.dailySection)

            ToolCard(
                title = s.prayerTitle,
                description = s.prayerHomeDesc,
                icon = Icons.Rounded.Mosque,
                tint = MaterialTheme.colorScheme.tertiary,
                onClick = onOpenPrayer,
            )

            Spacer(Modifier.height(12.dp))

            ToolCard(
                title = s.converterTitle,
                description = s.converterHomeDesc,
                icon = Icons.Rounded.SwapHoriz,
                tint = MaterialTheme.colorScheme.primary,
                onClick = onOpenConverter,
            )

            Spacer(Modifier.height(12.dp))

            ToolCard(
                title = s.compressorTitle,
                description = s.compressorHomeDesc,
                icon = Icons.Rounded.FolderZip,
                tint = MaterialTheme.colorScheme.secondary,
                onClick = onOpenCompressor,
            )

            Spacer(Modifier.height(28.dp))

            Text(
                text = s.homeFooter,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(28.dp))
            Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(bottom = 12.dp, start = 2.dp),
    )
}

@Composable
private fun ToolCard(
    title: String,
    description: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .background(tint.copy(alpha = 0.14f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(31.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp,
                )
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        }
    }
}
