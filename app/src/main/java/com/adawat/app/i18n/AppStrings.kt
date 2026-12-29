package com.adawat.app.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.adawat.app.converter.UnitCategory
import com.adawat.app.converter.UnitDef
import com.adawat.app.expenses.ExpenseCategory
import com.adawat.app.prayer.PrayerCity
import com.adawat.app.prayer.PrayerMethod
import com.adawat.app.prayer.PrayerName
import com.adawat.app.subs.BillingCycle
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

val LocalStrings = staticCompositionLocalOf { AppStrings(AppLanguage.ARABIC) }

/**
 * All UI strings in one place (Arabic + English), so switching the app
 * language works instantly without recreating the activity.
 */
class AppStrings(val language: AppLanguage) {

    private val ar = language == AppLanguage.ARABIC

    val isArabic: Boolean get() = ar

    private fun pick(arabic: String, english: String): String = if (ar) arabic else english

    private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern(
        if (ar) "d MMMM yyyy" else "MMM d, yyyy",
        if (ar) Locale.forLanguageTag("ar-u-nu-latn") else Locale.US,
    )

    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern(
        "h:mm a",
        if (ar) Locale.forLanguageTag("ar-u-nu-latn") else Locale.US,
    )

    // ---------- General ----------
    val appName = pick("أدوات", "Adawat")
    val logoLetter = pick("أ", "A")
    val back = pick("رجوع", "Back")
    val cancel = pick("إلغاء", "Cancel")
    val save = pick("حفظ", "Save")
    val delete = pick("حذف", "Delete")
    val done = pick("تم", "Done")
    val share = pick("مشاركة", "Share")
    val close = pick("إغلاق", "Close")
    val copy = pick("نسخ", "Copy")
    val copyText = pick("نسخ النص", "Copy text")
    val openLink = pick("فتح الرابط", "Open link")
    val continueScanning = pick("متابعة المسح", "Scan again")
    val flash = pick("الفلاش", "Flash")

    // ---------- Home ----------
    val tagline = pick("كل أدواتك المفيدة في تطبيق واحد", "All your handy tools in one app")
    val scanSection = pick("المسح والتصوير", "Scan & capture")
    val moneySection = pick("المال والمصاريف", "Money & spending")
    val dailySection = pick("أدوات يومية", "Everyday tools")
    val privacyPill = pick(
        "يعمل بدون إنترنت — بياناتك لا تغادر هاتفك",
        "Works offline — your data never leaves your phone",
    )
    val toolsSection = pick("الأدوات", "Tools")
    val homeFooter = pick(
        "بدون إعلانات • بدون حسابات • بدون تتبّع",
        "No ads • No accounts • No tracking",
    )
    val qrTitle = pick("قارئ QR والباركود", "QR & Barcode Scanner")
    val qrHomeDesc = pick(
        "امسح أي رمز QR أو باركود بسرعة وأمان، بدون إنترنت.",
        "Scan any QR code or barcode quickly and safely, offline.",
    )
    val scannerTitle = pick("ماسح المستندات", "Document Scanner")
    val scannerHomeDesc = pick(
        "صوّر أوراقك، عدّل حدود الصفحة، وحوّلها إلى ملف PDF.",
        "Capture your pages, adjust the crop, and turn them into a PDF.",
    )
    val subsTitle = pick("مدير الاشتراكات", "Subscriptions Manager")
    val subsHomeDesc = pick(
        "تابع اشتراكاتك الشهرية والسنوية ونبّهك قبل التجديد.",
        "Track monthly and yearly subscriptions and get renewal reminders.",
    )
    val settingsTitle = pick("الإعدادات", "Settings")

    // ---------- Permissions ----------
    val cameraPermissionTitle = pick("صلاحية الكاميرا مطلوبة", "Camera permission needed")
    val allowCamera = pick("السماح بالكاميرا", "Allow camera")
    val openAppSettings = pick("فتح إعدادات التطبيق", "Open app settings")
    val qrPermissionMessage = pick(
        "نحتاج صلاحية الكاميرا لمسح رموز QR والباركود. الصور تُعالج على جهازك فقط ولا تُحفظ ولا تُرسل.",
        "We need camera access to scan QR codes and barcodes. Frames are processed on your device only — never saved or sent.",
    )
    val scannerPermissionMessage = pick(
        "نحتاج صلاحية الكاميرا لتصوير مستنداتك. الصور تُعالج على جهازك فقط ولا تُرسل لأي مكان.",
        "We need camera access to photograph your documents. Photos are processed on your device only and never sent anywhere.",
    )
    val cameraUnavailable = pick(
        "تعذّر تشغيل الكاميرا على هذا الجهاز",
        "Couldn't start the camera on this device",
    )

    // ---------- QR ----------
    val qrHint = pick("وجّه الكاميرا نحو الرمز", "Point the camera at the code")
    val qrDetected = pick("تم اكتشاف الرمز", "Code detected")
    val noAppToOpenLink = pick("لا يوجد تطبيق لفتح هذا الرابط", "No app available to open this link")
    val copied = pick("تم نسخ النص", "Text copied")
    val copyFailed = pick("تعذّر النسخ", "Couldn't copy")

    // ---------- Document scanner ----------
    val cropTitle = pick("قصّ المستند", "Crop document")
    val cropHint = pick(
        "اسحب الزوايا الأربع لتحديد حدود الورقة",
        "Drag the four corners to frame the page",
    )
    val cropTooSmall = pick(
        "المنطقة المحددة صغيرة جداً. وسّع الإطار أولاً.",
        "The selected area is too small. Widen the frame first.",
    )
    val retake = pick("إعادة التصوير", "Retake")
    val confirmCrop = pick("اعتماد القص", "Apply crop")
    val cropping = pick("جاري القص...", "Cropping...")
    val imageReadError = pick(
        "تعذّر قراءة الصورة، حاول مرة أخرى",
        "Couldn't read the image, please try again",
    )
    val cropFailed = pick(
        "تعذّر قص الصورة، جرّب تعديل الزوايا",
        "Couldn't crop the image, try adjusting the corners",
    )
    val pdfFailed = pick("تعذّر إنشاء ملف PDF", "Couldn't create the PDF file")
    val pdfCreatedTitle = pick("تم إنشاء المستند", "Document created")
    val pdfSavedMessage = pick("تم حفظ ملف PDF بنجاح.", "The PDF was saved successfully.")
    val pdfLocationDownloads = pick(
        "المكان: التنزيلات ← مجلد Adawat",
        "Saved to: Downloads → Adawat folder",
    )
    val pdfLocationAppFolder = pick(
        "المكان: مجلد مستندات التطبيق",
        "Saved to: the app's documents folder",
    )
    val pdfFileNamePrefix = pick("مستند", "Document")
    val creatingPdf = pick("جاري إنشاء PDF...", "Creating PDF...")
    val capturePhoto = pick("التقاط الصورة", "Take photo")
    val scanFirstPageHint = pick(
        "صوّر أول صفحة من المستند",
        "Capture the first page of the document",
    )
    val scanMorePagesHint = pick(
        "صوّر صفحة أخرى أو أنشئ ملف PDF",
        "Capture another page or create the PDF",
    )
    val captureFailed = pick("تعذّر التقاط الصورة", "Couldn't capture the photo")
    val noShareApp = pick("لا يوجد تطبيق للمشاركة", "No app available to share")

    // ---------- Subscriptions ----------
    val addSubscription = pick("إضافة اشتراك", "Add subscription")
    val editSubscription = pick("تعديل الاشتراك", "Edit subscription")
    val addFirstSub = pick("أضف أول اشتراك", "Add your first subscription")
    val emptySubsTitle = pick("لا توجد اشتراكات بعد", "No subscriptions yet")
    val emptySubsDesc = pick(
        "أضف اشتراكاتك الشهرية والسنوية لتتابع مصاريفك وتنبّهك قبل موعد التجديد.",
        "Add your monthly and yearly subscriptions to track your costs and get reminders before renewal.",
    )
    val monthlyTotal = pick("إجمالي المصاريف الشهرية", "Total monthly cost")
    val startAddingSubs = pick("ابدأ بإضافة اشتراكاتك", "Start by adding your subscriptions")
    val reminderTitle = pick("تذكير قبل التجديد", "Renewal reminders")
    val reminderSubtitle = pick("قبل 3 أيام من موعد التجديد", "3 days before each renewal")
    val notificationsDenied = pick(
        "لم يتم منح صلاحية الإشعارات",
        "Notification permission was not granted",
    )
    val deleteSubTitle = pick("حذف الاشتراك؟", "Delete subscription?")
    val subNameLabel = pick("اسم الاشتراك", "Subscription name")
    val subNameHint = pick("مثال: نتفليكس", "e.g. Netflix")
    val priceLabel = pick("السعر", "Price")
    val priceHint = pick("مثال: 56", "e.g. 56")
    val currencyLabel = pick("العملة", "Currency")
    val billingCycleLabel = pick("دورة الفوترة", "Billing cycle")
    val nextRenewalLabel = pick("تاريخ التجديد القادم", "Next renewal date")
    val errorName = pick("اكتب اسم الاشتراك أولاً", "Enter a subscription name first")
    val errorPrice = pick("أدخل سعراً صحيحاً أكبر من صفر", "Enter a valid price greater than zero")
    val errorPriceTooLarge = pick("السعر كبير جداً", "Price is too large")

    // ---------- Notifications ----------
    val channelName = pick("تذكير بتجديد الاشتراكات", "Subscription renewal reminders")
    val channelDescription = pick(
        "تنبيهات قبل موعد تجديد الاشتراكات",
        "Notifications before subscriptions renew",
    )

    // ---------- Settings ----------
    val languageSection = pick("اللغة", "Language")
    val languageDesc = pick("اختر لغة واجهة التطبيق", "Choose the app interface language")
    val arabicName = "العربية"
    val englishName = "English"
    val aboutSection = pick("عن التطبيق", "About")
    val aboutVersion = pick("الإصدار 1.1.0", "Version 1.1.0")
    val aboutPrivacy = pick(
        "يعمل بدون إنترنت، بدون إعلانات، ولا يجمع أي بيانات. كل شيء يبقى على جهازك.",
        "Works offline, has no ads, and collects no data. Everything stays on your device.",
    )
    val aboutLicense = pick("مفتوح المصدر — رخصة MIT", "Open source — MIT License")

    // ---------- Settings: appearance ----------
    val appearanceSection = pick("المظهر", "Appearance")
    val themeLabel = pick("الثيم", "Theme")
    val themeSystem = pick("حسب النظام", "System default")
    val themeLight = pick("فاتح", "Light")
    val themeDark = pick("داكن", "Dark")
    val themeMono = pick("أسود وأبيض", "Black & white")
    val fontSizeLabel = pick("حجم الخط", "Font size")
    val fontSmall = pick("صغير", "Small")
    val fontNormal = pick("عادي", "Normal")
    val fontLarge = pick("كبير", "Large")
    val fontXLarge = pick("كبير جداً", "Extra large")
    val fontSizeSample = pick("نموذج لنص التطبيق", "Sample app text")

    // ---------- Expenses ----------
    val expensesTitle = pick("متتبع المصاريف", "Expense Tracker")
    val expensesHomeDesc = pick(
        "سجّل مصاريفك اليومية وتابع مجموع ما أنفقته هذا الشهر.",
        "Log your daily expenses and track what you spent this month.",
    )
    val monthlyExpenses = pick("مصاريف هذا الشهر", "This month's expenses")
    val todayLabel = pick("اليوم", "Today")
    val addExpense = pick("إضافة مصروف", "Add expense")
    val editExpense = pick("تعديل المصروف", "Edit expense")
    val emptyExpensesTitle = pick("لا توجد مصاريف بعد", "No expenses yet")
    val emptyExpensesDesc = pick(
        "ابدأ بتسجيل أول مصروف لتتابع إنفاقك وتقارنه براتبك.",
        "Start by logging your first expense to track your spending against your salary.",
    )
    val addFirstExpense = pick("سجّل أول مصروف", "Log your first expense")
    val expenseNameLabel = pick("اسم المصروف", "Expense name")
    val expenseNameHint = pick("مثال: قهوة", "e.g. Coffee")
    val amountLabel = pick("المبلغ", "Amount")
    val amountHint = pick("مثال: 25", "e.g. 25")
    val expenseCategoryLabel = pick("التصنيف", "Category")
    val expenseNoteLabel = pick("ملاحظة (اختياري)", "Note (optional)")
    val expenseDateLabel = pick("التاريخ", "Date")
    val errorExpenseName = pick("اكتب اسم المصروف أولاً", "Enter an expense name first")
    val errorExpenseAmount = pick("أدخل مبلغاً صحيحاً أكبر من صفر", "Enter a valid amount greater than zero")
    val errorAmountTooLarge = pick("المبلغ كبير جداً", "Amount is too large")
    val deleteExpenseTitle = pick("حذف المصروف؟", "Delete expense?")

    // ---------- Salary ----------
    val salaryTitle = pick("متتبع الراتب", "Salary Tracker")
    val salaryHomeDesc = pick(
        "حدّد راتبك ويوم نزوله وتابع كم تبقى للموعد وكم بقي من المبلغ.",
        "Set your salary and payday, and track the days and money left.",
    )
    val salaryAmountLabel = pick("مبلغ الراتب", "Salary amount")
    val salaryPaydayLabel = pick("يوم الراتب في الشهر", "Payday of the month")
    val salaryPaydayHint = pick("من 1 إلى 31", "From 1 to 31")
    val errorSalaryAmount = pick("أدخل مبلغاً صحيحاً أكبر من صفر", "Enter a valid amount greater than zero")
    val errorSalaryPayday = pick("أدخل يوماً بين 1 و31", "Enter a day between 1 and 31")
    val nextSalary = pick("الراتب القادم", "Next salary")
    val daysUntilSalary = pick("كم تبقى للراتب", "Days until salary")
    val paydayToday = pick("اليوم موعد الراتب 🎉", "Payday is today 🎉")
    val salaryRemaining = pick("المتبقي من الراتب", "Remaining from salary")
    val salarySpent = pick("المصروف منذ آخر راتب", "Spent since last payday")
    val salaryOverBudget = pick("تجاوزت الراتب بمقدار", "Over salary by")
    val salarySetupTitle = pick("اضبط راتبك", "Set up your salary")
    val salarySetupDesc = pick(
        "أدخل مبلغ الراتب ويوم نزوله لنحسب لك كم تبقى للموعد وكم بقي من المبلغ.",
        "Enter your salary amount and payday to calculate days and money left.",
    )
    val editLabel = pick("تعديل", "Edit")
    val salaryCycleExpenses = pick("مصاريف هذه الدورة", "This cycle's expenses")
    val noCycleExpenses = pick(
        "لا توجد مصاريف مسجلة منذ آخر راتب.",
        "No expenses logged since your last payday.",
    )

    // ---------- Unit converter ----------
    val converterTitle = pick("محول الوحدات", "Unit Converter")
    val converterHomeDesc = pick(
        "حوّل بين وحدات الطول والوزن والحرارة والمساحة والحجم والسرعة والبيانات.",
        "Convert length, weight, temperature, area, volume, speed and data units.",
    )
    val fromUnit = pick("من", "From")
    val toUnit = pick("إلى", "To")
    val swapUnits = pick("تبديل الوحدتين", "Swap units")
    val resultLabel = pick("النتيجة", "Result")
    val enterValue = pick("أدخل القيمة", "Enter value")
    val invalidNumber = pick("أدخل رقماً صحيحاً", "Enter a valid number")
    val copyResult = pick("نسخ النتيجة", "Copy result")

    // ---------- Prayer times ----------
    val prayerTitle = pick("أوقات الصلاة", "Prayer Times")
    val prayerHomeDesc = pick(
        "مواقيت الصلاة الخمس لمدينتك مع عدّاد تنازلي للصلاة القادمة بدون إنترنت.",
        "Five daily prayer times for your city with a countdown to the next prayer, offline.",
    )
    val nextPrayerLabel = pick("الصلاة القادمة", "Next prayer")
    val cityLabel = pick("المدينة", "City")
    val methodLabel = pick("طريقة الحساب", "Calculation method")
    val chooseCityTitle = pick("اختر المدينة", "Choose a city")
    val prayerNote = pick(
        "الحساب تقديري وقد يختلف بدقائق عن التقويم المحلي. اختر مدينتك يدوياً — التطبيق لا يطلب صلاحية الموقع.",
        "Times are estimates and may differ by a few minutes from local calendars. Pick your city manually — the app never asks for location permission.",
    )
    val remainingLabel = pick("المتبقي", "Remaining")
    val sunriseLabel = pick("الشروق", "Sunrise")
    val tomorrowLabel = pick("غداً", "Tomorrow")

    // ---------- File compressor ----------
    val compressorTitle = pick("ضاغط الملفات", "File Compressor")
    val compressorHomeDesc = pick(
        "اختر أي ملف واضغطه بصيغة ZIP مع عرض الحجم قبل وبعد.",
        "Pick any file and compress it to ZIP with before/after sizes.",
    )
    val chooseFile = pick("اختر ملفاً", "Choose a file")
    val compressFile = pick("ضغط الملف", "Compress file")
    val compressingLabel = pick("جاري الضغط...", "Compressing...")
    val compressionDone = pick("تم ضغط الملف", "File compressed")
    val originalSizeLabel = pick("الحجم الأصلي", "Original size")
    val compressedSizeLabel = pick("الحجم بعد الضغط", "Compressed size")
    val savedLabel = pick("تم توفير", "Saved")
    val noSavingsLabel = pick(
        "الملف مضغوط مسبقاً — الحجم لم يقل",
        "The file is already compressed — size didn't shrink",
    )
    val compressorEmptyTitle = pick("اضغط ملفاتك بدون إنترنت", "Compress files offline")
    val compressorEmptyDesc = pick(
        "اختر ملفاً من جهازك وسيتم ضغطه إلى ZIP وحفظه في التنزيلات/Adawat. كل شيء يجري على جهازك.",
        "Pick a file from your device; it will be zipped and saved to Downloads/Adawat. Everything stays on your device.",
    )
    val zipSavedDownloads = pick(
        "تم الحفظ في: التنزيلات ← مجلد Adawat",
        "Saved to: Downloads → Adawat folder",
    )
    val zipSavedAppFolder = pick(
        "تم الحفظ في مجلد ملفات التطبيق",
        "Saved to the app's files folder",
    )
    val compressAnother = pick("ضغط ملف آخر", "Compress another file")
    val compressFailed = pick("تعذّر ضغط الملف", "Couldn't compress the file")
    val filePickFailed = pick("تعذّر قراءة الملف المحدد", "Couldn't read the selected file")

    // ---------- Widgets ----------
    val widgetTapToOpen = pick("اضغط للفتح", "Tap to open")
    val widgetSubsTitle = pick("الاشتراكات الشهرية", "Monthly subscriptions")
    val widgetNextRenewal = pick("أقرب تجديد", "Next renewal")
    val widgetSalaryNotSet = pick("اضبط راتبك", "Set up your salary")
    val widgetSalaryNotSetSub = pick("اضغط للبدء", "Tap to start")
    val widgetNoData = pick("لا توجد بيانات بعد", "No data yet")

    // ---------- Helpers ----------
    fun expenseCategory(category: ExpenseCategory): String = when (category) {
        ExpenseCategory.FOOD -> pick("طعام", "Food")
        ExpenseCategory.TRANSPORT -> pick("مواصلات", "Transport")
        ExpenseCategory.BILLS -> pick("فواتير", "Bills")
        ExpenseCategory.SHOPPING -> pick("تسوق", "Shopping")
        ExpenseCategory.HEALTH -> pick("صحة", "Health")
        ExpenseCategory.EDUCATION -> pick("تعليم", "Education")
        ExpenseCategory.FUN -> pick("ترفيه", "Fun")
        ExpenseCategory.OTHER -> pick("أخرى", "Other")
    }

    fun expenseCount(n: Int): String =
        if (ar) "$n مصروف" else if (n == 1) "1 expense" else "$n expenses"

    fun yourExpenses(n: Int): String =
        pick("مصاريفك ($n)", "Your expenses ($n)")

    fun deleteExpense(name: String): String = pick("حذف $name", "Delete $name")

    fun deleteExpenseMessage(name: String): String = pick(
        "سيتم حذف «$name» من القائمة. لا يمكن التراجع عن هذا الإجراء.",
        "“$name” will be removed from your list. This can't be undone.",
    )

    fun daysLeft(n: Long): String {
        return if (ar) {
            when (n) {
                0L -> "اليوم"
                1L -> "يوم واحد"
                2L -> "يومان"
                in 3L..10L -> "$n أيام"
                else -> "$n يوماً"
            }
        } else {
            if (n == 1L) "1 day" else "$n days"
        }
    }

    fun unitCategory(category: UnitCategory): String = when (category) {
        UnitCategory.LENGTH -> pick("الطول", "Length")
        UnitCategory.WEIGHT -> pick("الوزن", "Weight")
        UnitCategory.TEMPERATURE -> pick("الحرارة", "Temperature")
        UnitCategory.AREA -> pick("المساحة", "Area")
        UnitCategory.VOLUME -> pick("الحجم", "Volume")
        UnitCategory.SPEED -> pick("السرعة", "Speed")
        UnitCategory.DATA -> pick("البيانات", "Data")
        UnitCategory.TIME -> pick("الوقت", "Time")
    }

    fun unitName(unit: UnitDef): String = if (ar) unit.arName else unit.enName

    fun unitSymbol(unit: UnitDef): String = if (ar) unit.arSymbol else unit.enSymbol

    fun prayerName(name: PrayerName): String = when (name) {
        PrayerName.FAJR -> pick("الفجر", "Fajr")
        PrayerName.DHUHR -> pick("الظهر", "Dhuhr")
        PrayerName.ASR -> pick("العصر", "Asr")
        PrayerName.MAGHRIB -> pick("المغرب", "Maghrib")
        PrayerName.ISHA -> pick("العشاء", "Isha")
    }

    fun prayerMethodName(method: PrayerMethod): String = when (method) {
        PrayerMethod.MAKKAH -> pick("أم القرى", "Umm al-Qura")
        PrayerMethod.MWL -> pick("رابطة العالم الإسلامي", "Muslim World League")
        PrayerMethod.EGYPT -> pick("الهيئة المصرية", "Egyptian Authority")
        PrayerMethod.KARACHI -> pick("كراتشي", "Karachi")
        PrayerMethod.ISNA -> pick("أمريكا الشمالية", "ISNA")
    }

    fun cityLabel(city: PrayerCity): String =
        if (ar) "${city.arName} — ${city.arCountry}" else "${city.enName}, ${city.enCountry}"

    fun formatTime(time: LocalTime): String = time.format(timeFormatter)

    fun countdown(hours: Long, minutes: Long, seconds: Long): String =
        if (ar) "$hours س $minutes د $seconds ث" else "${hours}h ${minutes}m ${seconds}s"

    fun countdownShort(totalMinutes: Long): String {
        val safe = totalMinutes.coerceAtLeast(0L)
        val hours = safe / 60
        val minutes = safe % 60
        return if (ar) {
            if (hours > 0) "$hours س $minutes د" else "$minutes د"
        } else {
            if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
        }
    }


    fun formatDate(date: LocalDate): String = date.format(dateFormatter)

    fun formatLabel(format: String): String = when (format) {
        "QR_CODE" -> pick("رمز QR", "QR Code")
        "DATA_MATRIX" -> "Data Matrix"
        "AZTEC" -> "Aztec"
        "CODE_128" -> "Code 128"
        "CODE_39" -> "Code 39"
        "CODE_93" -> "Code 93"
        "EAN_13" -> "EAN-13"
        "EAN_8" -> "EAN-8"
        "UPC_A" -> "UPC-A"
        "UPC_E" -> "UPC-E"
        "PDF_417" -> "PDF417"
        "ITF" -> "ITF"
        "CODABAR" -> "Codabar"
        else -> format
    }

    fun pagesCount(n: Int): String =
        if (ar) "$n صفحة" else if (n == 1) "1 page" else "$n pages"

    fun createPdf(n: Int): String =
        pick("إنشاء PDF ($n)", "Create PDF ($n)")

    fun subscriptionsCount(n: Int): String =
        if (ar) "$n اشتراك" else if (n == 1) "1 subscription" else "$n subscriptions"

    fun yearlyTotal(amount: String, currency: String): String =
        pick("سنوياً: $amount $currency", "Yearly: $amount $currency")

    fun yourSubs(n: Int): String =
        pick("اشتراكاتك ($n)", "Your subscriptions ($n)")

    fun cycleLabel(cycle: BillingCycle): String = when (cycle) {
        BillingCycle.MONTHLY -> pick("شهري", "Monthly")
        BillingCycle.YEARLY -> pick("سنوي", "Yearly")
    }

    fun cyclePerLabel(cycle: BillingCycle): String = when (cycle) {
        BillingCycle.MONTHLY -> pick("شهرياً", "monthly")
        BillingCycle.YEARLY -> pick("سنوياً", "yearly")
    }

    fun dueLabel(days: Long): String {
        return if (ar) {
            when {
                days < 0 -> "متأخر"
                days == 0L -> "يتجدد اليوم"
                days == 1L -> "غداً"
                days <= 10L -> "بعد $days أيام"
                else -> "بعد $days يوماً"
            }
        } else {
            when {
                days < 0 -> "Overdue"
                days == 0L -> "Renews today"
                days == 1L -> "Tomorrow"
                else -> "In $days days"
            }
        }
    }

    fun renewalOn(date: LocalDate): String =
        pick("التجديد ${formatDate(date)}", "Renews ${formatDate(date)}")

    fun deleteSubscription(name: String): String =
        pick("حذف $name", "Delete $name")

    fun deleteSubMessage(name: String): String =
        pick(
            "سيتم حذف «$name» من القائمة. لا يمكن التراجع عن هذا الإجراء.",
            "“$name” will be removed from your list. This can't be undone.",
        )

    fun reminderNotificationTitle(name: String): String =
        pick("تذكير بتجديد: $name", "Renewal reminder: $name")

    fun reminderNotificationText(days: Long, price: String): String {
        return if (ar) {
            when (days) {
                0L -> "يتجدد اليوم — $price"
                1L -> "يتجدد غداً — $price"
                2L -> "يتجدد بعد يومين — $price"
                3L -> "يتجدد بعد 3 أيام — $price"
                else -> "يتجدد بعد $days أيام — $price"
            }
        } else {
            when (days) {
                0L -> "Renews today — $price"
                1L -> "Renews tomorrow — $price"
                else -> "Renews in $days days — $price"
            }
        }
    }
}
