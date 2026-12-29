package com.adawat.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.adawat.app.compressor.FileCompressorScreen
import com.adawat.app.converter.ConverterScreen
import com.adawat.app.expenses.ExpensesScreen
import com.adawat.app.finance.SalaryScreen
import com.adawat.app.i18n.AppLanguage
import com.adawat.app.prayer.PrayerScreen
import com.adawat.app.qr.QrScannerScreen
import com.adawat.app.scanner.DocumentScannerScreen
import com.adawat.app.settings.FontSizeOption
import com.adawat.app.settings.ThemeMode
import com.adawat.app.subs.SubscriptionScreen

private val KNOWN_ROUTES = setOf(
    "home", "qr", "scanner", "subscriptions", "settings",
    "expenses", "salary", "converter", "prayer", "compressor",
)

@Composable
fun AdawatApp(
    language: AppLanguage,
    themeMode: ThemeMode,
    fontSize: FontSizeOption,
    initialRoute: String?,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onFontSizeChange: (FontSizeOption) -> Unit,
) {
    val navController = rememberNavController()
    val widgetRoute = initialRoute?.takeIf { it in KNOWN_ROUTES && it != "home" }

    // A widget was tapped: open its tool on top of Home so Back returns Home.
    LaunchedEffect(widgetRoute) {
        if (widgetRoute != null) {
            navController.navigate(widgetRoute) { launchSingleTop = true }
        }
    }

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onOpenQr = { navController.navigate("qr") },
                onOpenScanner = { navController.navigate("scanner") },
                onOpenSubs = { navController.navigate("subscriptions") },
                onOpenExpenses = { navController.navigate("expenses") },
                onOpenSalary = { navController.navigate("salary") },
                onOpenConverter = { navController.navigate("converter") },
                onOpenPrayer = { navController.navigate("prayer") },
                onOpenCompressor = { navController.navigate("compressor") },
                onOpenSettings = { navController.navigate("settings") },
            )
        }
        composable("qr") {
            QrScannerScreen(onBack = { navController.popBackStack() })
        }
        composable("scanner") {
            DocumentScannerScreen(onBack = { navController.popBackStack() })
        }
        composable("subscriptions") {
            SubscriptionScreen(onBack = { navController.popBackStack() })
        }
        composable("expenses") {
            ExpensesScreen(onBack = { navController.popBackStack() })
        }
        composable("salary") {
            SalaryScreen(onBack = { navController.popBackStack() })
        }
        composable("converter") {
            ConverterScreen(onBack = { navController.popBackStack() })
        }
        composable("prayer") {
            PrayerScreen(onBack = { navController.popBackStack() })
        }
        composable("compressor") {
            FileCompressorScreen(onBack = { navController.popBackStack() })
        }
        composable("settings") {
            SettingsScreen(
                currentLanguage = language,
                onSelectLanguage = onLanguageChange,
                currentTheme = themeMode,
                onSelectTheme = onThemeChange,
                currentFontSize = fontSize,
                onSelectFontSize = onFontSizeChange,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
