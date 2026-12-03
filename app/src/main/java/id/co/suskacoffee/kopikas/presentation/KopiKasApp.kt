package id.co.suskacoffee.kopikas.presentation

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import id.co.suskacoffee.kopikas.data.remote.api.PrayerResponse
import id.co.suskacoffee.kopikas.data.remote.dto.CashDenominationDto
import id.co.suskacoffee.kopikas.data.remote.dto.ProductDto
import id.co.suskacoffee.kopikas.domain.model.PaymentMethod
import id.co.suskacoffee.kopikas.domain.model.ShiftType
import id.co.suskacoffee.kopikas.presentation.theme.*
import id.co.suskacoffee.kopikas.presentation.utils.formatRupiah
import id.co.suskacoffee.kopikas.presentation.utils.toUserMessage
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

data class StatusOrderState(
    val orderNumber: String = "",
    val status: String = "Siap"
)

private fun ProductDto.toMenuProduct() = MenuProduct(
    id = id,
    name = name,
    description = categoryName,
    price = priceRupiah.toLong(),
    category = categoryName,
    emoji = emoji,
    stock = stock,
    imageUrl = imageUrl
)

private val demoProductsList = listOf(
    MenuProduct("demo-1", "Kopi Susu Gula Aren", "creamy & manis", 18000, "Kopi", "☕", 50),
    MenuProduct("demo-2", "Americano Ice", "segar & bold", 15000, "Kopi", "🧊", 30),
    MenuProduct("demo-3", "Matcha Latte", "creamy", 22000, "Non-kopi", "🍵", 25),
    MenuProduct("demo-4", "Kopi Panas", "Fresh", 20000, "Kopi", "☕", 20)
)

private fun formatQueueNumber(number: Int): String =
    "SC-${number.toString().padStart(3, '0')}"

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KopiKasApp(
    viewModel: LoginViewModel = hiltViewModel()
) {
    val mainViewModel: MainViewModel = hiltViewModel()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val loginUiState by viewModel.uiState.collectAsState()
    val productDtos by mainViewModel.products.collectAsState()
    val isLoadingProducts by mainViewModel.isLoadingProducts.collectAsState()
    val productError by mainViewModel.productError.collectAsState()
    val materialStocks by mainViewModel.materialStocks.collectAsState()
    val restockRequests by mainViewModel.restockRequests.collectAsState()
    val damagedItemReportPeriodTotals by mainViewModel.damagedItemReportPeriodTotals.collectAsState()
    val canRequestRestock by mainViewModel.canRequestRestock.collectAsState()
    val isLoadingMaterials by mainViewModel.isLoadingMaterials.collectAsState()
    val materialError by mainViewModel.materialError.collectAsState()
    val isSubmittingRestock by mainViewModel.isSubmittingRestock.collectAsState()
    val isSubmittingDamagedReport by mainViewModel.isSubmittingDamagedReport.collectAsState()
    val isUpdatingProfile by mainViewModel.isUpdatingProfile.collectAsState()
    val restockMessage by mainViewModel.restockMessage.collectAsState()
    val weeklyBestSeller by mainViewModel.weeklyBestSeller.collectAsState()
    val isLoadingWeeklyBestSeller by mainViewModel.isLoadingWeeklyBestSeller.collectAsState()
    val weeklyBestSellerError by mainViewModel.weeklyBestSellerError.collectAsState()
    val orderResult by mainViewModel.orderResult.collectAsState()
    val isSubmittingOrder by mainViewModel.isSubmittingOrder.collectAsState()
    val closingSummary by mainViewModel.closingSummary.collectAsState()
    val closingError by mainViewModel.closingError.collectAsState()
    val isLoadingClosingSummary by mainViewModel.isLoadingClosingSummary.collectAsState()
    val closingResult by mainViewModel.closingResult.collectAsState()
    val isClosingShift by mainViewModel.isClosingShift.collectAsState()
    val prayerTimes by mainViewModel.prayerTimes.collectAsState()
    val prayerError by mainViewModel.prayerError.collectAsState()
    val qrisTransaction by mainViewModel.qrisTransaction.collectAsState()
    val qrisStatus by mainViewModel.qrisStatus.collectAsState()
    val qrisError by mainViewModel.qrisError.collectAsState()
    val isCreatingQris by mainViewModel.isCreatingQris.collectAsState()
    val canTrackLocation by mainViewModel.canTrackLocation.collectAsState()
    val isLocationTracking by mainViewModel.isLocationTracking.collectAsState()
    val isStartingLocationTracking by mainViewModel.isStartingLocationTracking.collectAsState()
    val locationTrackingError by mainViewModel.locationTrackingError.collectAsState()

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.any { it }) {
            mainViewModel.startLocationTracking()
        } else {
            mainViewModel.reportLocationPermissionDenied()
        }
    }

    val requestLocationTracking = {
        val hasLocationPermission =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
        if (hasLocationPermission) {
            mainViewModel.startLocationTracking()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    var destination by remember { mutableStateOf(Destination.LOGIN) }
    var cashierName by remember { mutableStateOf("") }
    var cashierPhotoPath by remember { mutableStateOf<String?>(null) }
    var profileEditingAvailable by remember { mutableStateOf(false) }
    var cashierId by remember { mutableStateOf("") }
    var resetQueueOnLogin by remember { mutableStateOf(false) }
    var pendingShiftClosure by remember { mutableStateOf(false) }
    var nestedScreenReturnDestination by remember { mutableStateOf(Destination.PROFILE) }
    var boothLocation by remember { mutableStateOf("Kasir Android") }
    var shift by remember { mutableStateOf(ShiftType.MORNING) }
    var openingCash by remember { mutableStateOf(0L) }
    var activeShiftId by remember { mutableStateOf("") }
    var nextQueueNumber by remember { mutableIntStateOf(1) }
    var isOnline by remember { mutableStateOf(false) }
    var isDemoMode by remember { mutableStateOf(false) }
    var isOnBreak by remember { mutableStateOf(false) }
    var prayerReminderEnabled by remember { mutableStateOf(false) }
    var lastPrayerReminder by remember { mutableStateOf("") }
    var pendingPaymentMethod by remember { mutableStateOf(PaymentMethod.CASH) }
    var countedDenominations by remember { mutableStateOf<List<CashDenominationDto>>(emptyList()) }
    var physicalCash by remember { mutableStateOf<Long?>(null) }
    var closingNote by remember { mutableStateOf("") }
    
    var selectedOrderForStatus by remember { mutableStateOf(StatusOrderState()) }
    
    val cart = remember { mutableStateListOf<CartLine>() }
    val sales = remember { mutableStateListOf<CompletedSale>() }
    val completedOrderNumbers = remember { mutableStateListOf<String>() }
    var activeSale by remember { mutableStateOf<CompletedSale?>(null) }

    val products = remember(productDtos, isDemoMode) { 
        if (isDemoMode) demoProductsList else productDtos.map(ProductDto::toMenuProduct) 
    }

    val cartTotal = cart.sumOf { it.product.price * it.quantity }
    val cartCount = cart.sumOf { it.quantity }

    var showProfileSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = pendingShiftClosure) {}
    BackHandler(enabled = isOnBreak) {}

    SideEffect {
        activity?.let {
            WindowInsetsControllerCompat(it.window, it.window.decorView).apply {
                isAppearanceLightStatusBars = destination != Destination.LOGIN
                isAppearanceLightNavigationBars = destination != Destination.LOGIN
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        mainViewModel.onAppBackgrounded()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        mainViewModel.onAppForegrounded()
    }

    LaunchedEffect(prayerTimes, prayerReminderEnabled) {
        if (!prayerReminderEnabled) return@LaunchedEffect
        val currentPrayerTimes = prayerTimes ?: return@LaunchedEffect
        val zone = ZoneId.of("Asia/Jakarta")
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        while (true) {
            val now = LocalTime.now(zone).withSecond(0).withNano(0)
            val dateKey = LocalDate.now(zone).toString()
            val times = currentPrayerTimes.data.timings
            val reminders = listOf(
                "Subuh" to times.Fajr,
                "Dzuhur" to times.Dhuhr,
                "Ashar" to times.Asr,
                "Maghrib" to times.Maghrib,
                "Isya" to times.Isha
            )
            reminders.firstOrNull { (_, value) ->
                val prayerTime = try {
                    LocalTime.parse(value.substringBefore(" ").take(5), formatter)
                } catch (_: DateTimeParseException) {
                    null
                }
                prayerTime?.minusMinutes(5) == now
            }?.let { (name, _) ->
                val reminderKey = "$dateKey-$name"
                if (lastPrayerReminder != reminderKey) {
                    Toast.makeText(context, "Waktu salat $name akan tiba dalam 5 menit.", Toast.LENGTH_LONG).show()
                    lastPrayerReminder = reminderKey
                }
            }
            delay(15000)
        }
    }

    LaunchedEffect(Unit) { mainViewModel.loadPrayerTimes() }

    LaunchedEffect(destination, isDemoMode, cartTotal) {
        if (destination == Destination.QRIS_PAYMENT && !isDemoMode && qrisTransaction == null && !isCreatingQris) {
            mainViewModel.createQris(
                cartTotal,
                "SSK-QR-${System.currentTimeMillis().toString().takeLast(8)}"
            )
        }
    }

    LaunchedEffect(productError) {
        productError?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(destination, isDemoMode) {
        if (destination == Destination.CATALOG && !isDemoMode) {
            mainViewModel.loadWeeklyBestSeller()
        }
        if (destination == Destination.STOCK && !isDemoMode) {
            mainViewModel.loadMaterialStock()
        }
    }

    LaunchedEffect(destination, activeShiftId, isDemoMode) {
        if (destination in listOf(Destination.CLOSING, Destination.SHIFT_INFO) &&
            !isDemoMode && activeShiftId.isNotBlank()
        ) {
            mainViewModel.loadCashClosingSummary(activeShiftId)
        }
    }

    LaunchedEffect(loginUiState) {
        when (val state = loginUiState) {
            is LoginUiState.Success -> {
                cashierName = state.cashier.displayName
                cashierPhotoPath = state.cashier.profilePhotoPath
                profileEditingAvailable = state.cashier.profileEditingAvailable
                cashierId = state.cashier.id.take(8)
                shift = state.cashier.shiftType
                openingCash = state.cashier.openingCashRupiah
                activeShiftId = state.cashier.activeShiftId
                countedDenominations = emptyList()
                physicalCash = null
                closingNote = ""
                isOnline = true
                isDemoMode = false
                if (resetQueueOnLogin) {
                    sales.clear()
                    completedOrderNumbers.clear()
                    nextQueueNumber = 1
                    resetQueueOnLogin = false
                } else {
                    nextQueueNumber = state.cashier.transactionCount + 1
                }
                mainViewModel.loadProducts()
                destination = Destination.CATALOG
                if (mainViewModel.canTrackLocation.value) {
                    requestLocationTracking()
                }
                viewModel.resetState()
            }
            is LoginUiState.CashClosingRequired -> {
                cashierName = state.cashier.displayName
                cashierPhotoPath = state.cashier.profilePhotoPath
                profileEditingAvailable = state.cashier.profileEditingAvailable
                cashierId = state.cashier.id.take(8)
                shift = state.cashier.shiftType
                openingCash = state.cashier.openingCashRupiah
                activeShiftId = state.cashier.activeShiftId
                isOnline = true
                isDemoMode = false
                resetQueueOnLogin = false
                pendingShiftClosure = true
                destination = Destination.CLOSING
            }
            is LoginUiState.Error -> resetQueueOnLogin = false
            else -> {}
        }
    }

    LaunchedEffect(orderResult) {
        val result = orderResult ?: return@LaunchedEffect
        result.onSuccess { order ->
            val queueNumber = formatQueueNumber(nextQueueNumber)
            nextQueueNumber += 1
            val sale = CompletedSale(
                receiptNumber = order.receiptNumber,
                items = cart.toList(),
                total = order.totalRupiah,
                received = order.amountReceivedRupiah,
                change = order.changeRupiah,
                method = pendingPaymentMethod,
                time = java.text.SimpleDateFormat("HH:mm", Locale("id", "ID")).format(java.util.Date()),
                queueNumber = queueNumber
            )
            sales.add(0, sale)
            activeSale = sale
            cart.clear()
            mainViewModel.loadProducts()
            if (activeShiftId.isNotBlank()) {
                mainViewModel.loadCashClosingSummary(activeShiftId)
            }
            destination = Destination.RECEIPT
        }.onFailure { exception ->
            Toast.makeText(context, exception.toUserMessage("Gagal menyimpan."), Toast.LENGTH_LONG).show()
        }
        mainViewModel.clearOrderResult()
    }

    LaunchedEffect(closingResult) {
        val result = closingResult ?: return@LaunchedEffect
        result.onSuccess { closing ->
            Toast.makeText(
                context,
                "Closing tersimpan. Selisih ${formatRupiah(closing.differenceRupiah)}",
                Toast.LENGTH_LONG
            ).show()
            mainViewModel.stopLocationTracking {
                viewModel.logout()
                isDemoMode = false
                pendingShiftClosure = false
                activeShiftId = ""
                cashierPhotoPath = null
                profileEditingAvailable = false
                sales.clear()
                completedOrderNumbers.clear()
                nextQueueNumber = 1
                countedDenominations = emptyList()
                physicalCash = null
                closingNote = ""
                destination = Destination.LOGIN
            }
        }.onFailure { exception ->
            Toast.makeText(
                context,
                exception.toUserMessage("Gagal menyimpan closing."),
                Toast.LENGTH_LONG
            ).show()
        }
        mainViewModel.clearClosingResult()
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Keluar") },
            text = { Text("Sebelum keluar, tutup shift dan hitung uang fisik. Transaksi tetap tersimpan di riwayat.") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    pendingShiftClosure = true
                    destination = Destination.CLOSING
                }) { Text("Tutup kas", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showLogoutDialog = false }) { Text("Batal") } }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (destination == Destination.LOGIN) {
                DarkTeal
            } else {
                BackgroundLight
            },
            bottomBar = {
                if (!pendingShiftClosure && destination in listOf(
                        Destination.CATALOG, Destination.ORDER_QUEUE, Destination.STOCK,
                        Destination.CLOSING, Destination.PROFILE, Destination.TRANSACTION_HISTORY,
                        Destination.SHIFT_INFO, Destination.ATTENDANCE_RECAP, Destination.SHIFT_HISTORY,
                        Destination.PRINTER_SETTINGS, Destination.PRAYER_SCHEDULE
                    )
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .navigationBarsPadding(),
                        shape = RoundedCornerShape(24.dp),
                        color = PrimaryTeal,
                        shadowElevation = 12.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .background(MainGradient)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BottomNavItem("Kasir", Icons.Outlined.GridView, destination == Destination.CATALOG) { destination = Destination.CATALOG }
                            BottomNavItem("Antrean", Icons.AutoMirrored.Outlined.ReceiptLong, destination == Destination.ORDER_QUEUE) { destination = Destination.ORDER_QUEUE }
                            BottomNavItem("Stok", Icons.Outlined.Inventory2, destination == Destination.STOCK) { destination = Destination.STOCK }
                            BottomNavItem("Kas", Icons.Outlined.BarChart, destination == Destination.CLOSING) { destination = Destination.CLOSING }
                            BottomNavItem("Profil", Icons.Outlined.PersonOutline, destination in listOf(
                                Destination.PROFILE, Destination.TRANSACTION_HISTORY, Destination.SHIFT_INFO,
                                Destination.ATTENDANCE_RECAP, Destination.SHIFT_HISTORY,
                                Destination.PRINTER_SETTINGS, Destination.PRAYER_SCHEDULE
                            )) { destination = Destination.PROFILE }
                        }
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                when (destination) {
                    Destination.LOGIN -> LoginScreen(
                        isLoading = loginUiState is LoginUiState.Loading,
                        errorMessage = when (val state = loginUiState) {
                            is LoginUiState.Error -> state.message
                            is LoginUiState.CashClosingRequired ->
                                "Tutup kas yang masih terbuka sebelum memulai shift baru."
                            else -> null
                        },
                        onClearError = { viewModel.resetState() },
                        onLogin = { u, p, s, o ->
                        if (u.equals("demo@suskacoffee.co.id", ignoreCase = true)) {
                            isDemoMode = true
                            cashierName = "Nabila"
                            cashierPhotoPath = null
                            profileEditingAvailable = false
                            cashierId = "CSH-DEMO-01"
                            boothLocation = "UIN Suska Riau"
                            shift = s
                            openingCash = o
                            
                            // Inisialisasi data transaksi demo
                            sales.clear()
                            completedOrderNumbers.clear()
                            nextQueueNumber = 4
                            sales.addAll(listOf(
                                CompletedSale(
                                    receiptNumber = "SSK-DEMO-001",
                                    items = listOf(CartLine(demoProductsList[0], 2)),
                                    total = 36000,
                                    received = 50000,
                                    change = 14000,
                                    method = PaymentMethod.CASH,
                                    time = "08:15",
                                    queueNumber = "SC-001"
                                ),
                                CompletedSale(
                                    receiptNumber = "SSK-DEMO-002",
                                    items = listOf(CartLine(demoProductsList[2], 1)),
                                    total = 22000,
                                    received = 22000,
                                    change = 0,
                                    method = PaymentMethod.QRIS,
                                    time = "09:30",
                                    queueNumber = "SC-002"
                                ),
                                CompletedSale(
                                    receiptNumber = "SSK-DEMO-003",
                                    items = listOf(CartLine(demoProductsList[3], 1)),
                                    total = 20000,
                                    received = 50000,
                                    change = 30000,
                                    method = PaymentMethod.CASH,
                                    time = "10:20",
                                    queueNumber = "SC-003"
                                )
                            ))
                            destination = Destination.CATALOG
                        } else {
                            resetQueueOnLogin = true
                            viewModel.login(u, p, s, o)
                        }
                    })
                    Destination.CATALOG -> CatalogScreen(
                        cashierName = cashierName, products = products, cart = cart, total = cartTotal, itemCount = cartCount,
                        isLoading = if (isDemoMode) false else isLoadingProducts,
                        weeklyBestSellers = weeklyBestSeller,
                        isLoadingWeeklyBestSeller = isLoadingWeeklyBestSeller,
                        weeklyBestSellerError = weeklyBestSellerError,
                        onRetryWeeklyBestSeller = { mainViewModel.loadWeeklyBestSeller() },
                        canTrackLocation = !isDemoMode && canTrackLocation,
                        isOnBreak = isOnBreak,
                        isLocationTracking = isLocationTracking,
                        isStartingLocationTracking = isStartingLocationTracking,
                        locationTrackingError = locationTrackingError,
                        onAdd = { p ->
                            val quantityInCart = cart.firstOrNull { it.product.id == p.id }?.quantity ?: 0
                            if (quantityInCart >= p.stock) return@CatalogScreen
                            val i = cart.indexOfFirst { it.product.id == p.id }
                            if (i >= 0) cart[i] = cart[i].copy(quantity = cart[i].quantity + 1) else cart.add(CartLine(p, 1))
                        },
                        onDecrease = { p ->
                            val i = cart.indexOfFirst { it.product.id == p.id }
                            if (i >= 0) {
                                if (cart[i].quantity == 1) cart.removeAt(i)
                                else cart[i] = cart[i].copy(quantity = cart[i].quantity - 1)
                            }
                        },
                        onCheckout = { if (cart.isNotEmpty()) destination = Destination.PAYMENT },
                        onPrinterSettings = {
                            nestedScreenReturnDestination = Destination.CATALOG
                            destination = Destination.PRINTER_SETTINGS
                        }
                    )
                    Destination.PAYMENT -> CheckoutScreen(cart = cart, total = cartTotal, isSubmitting = isSubmittingOrder, onBack = { destination = Destination.CATALOG },
                        onProcessPayment = { m, r ->
                            pendingPaymentMethod = m
                            if (m == PaymentMethod.QRIS) destination = Destination.QRIS_PAYMENT
                            else {
                                if (isDemoMode) {
                                    val queueNumber = formatQueueNumber(nextQueueNumber)
                                    nextQueueNumber += 1
                                    val sale = CompletedSale("DEMO-${System.currentTimeMillis().toString().takeLast(6)}", cart.toList(), cartTotal, r, (r - cartTotal).coerceAtLeast(0L), m, java.text.SimpleDateFormat("HH:mm", Locale("id", "ID")).format(java.util.Date()), queueNumber)
                                    sales.add(0, sale); activeSale = sale; cart.clear(); destination = Destination.RECEIPT
                                } else mainViewModel.createOrder(activeShiftId, m, r, cart.toList(), "SSK-${System.currentTimeMillis().toString().takeLast(8)}")
                            }
                        }
                    )
                    Destination.QRIS_PAYMENT -> QrisPaymentScreen(total = cartTotal, onBack = {
                        mainViewModel.clearQris()
                        destination = Destination.PAYMENT
                    }, onConfirm = {
                        if (isDemoMode) {
                            val queueNumber = formatQueueNumber(nextQueueNumber)
                            nextQueueNumber += 1
                            val sale = CompletedSale("DEMO-QR-${System.currentTimeMillis()}", cart.toList(), cartTotal, cartTotal, 0, PaymentMethod.QRIS, java.text.SimpleDateFormat("HH:mm", Locale("id", "ID")).format(java.util.Date()), queueNumber)
                            sales.add(0, sale); activeSale = sale; cart.clear(); destination = Destination.RECEIPT
                        } else mainViewModel.createOrder(activeShiftId, PaymentMethod.QRIS, cartTotal, cart.toList(), "SSK-QR")
                    }, isDemoMode = isDemoMode, transaction = qrisTransaction, status = qrisStatus, error = qrisError, isLoading = isCreatingQris, onRetry = {
                        mainViewModel.clearQris()
                        mainViewModel.createQris(cartTotal, "SSK-QR-${System.currentTimeMillis().toString().takeLast(8)}")
                    })
                    Destination.RECEIPT -> activeSale?.let { s ->
                        SuccessScreen(
                            sale = s,
                            onNewOrder = { destination = Destination.CATALOG },
                            onCloseShift = { destination = Destination.CLOSING }
                        )
                    }
                    Destination.ORDER_QUEUE -> OrderQueueScreen(
                        sales = sales.toList(),
                        completedOrderNumbers = completedOrderNumbers.toSet(),
                        isDemoMode = isDemoMode,
                        onBack = { destination = Destination.CATALOG },
                        onComplete = { orderNumber ->
                            if (orderNumber !in completedOrderNumbers) {
                                completedOrderNumbers.add(orderNumber)
                            }
                        },
                        onViewStatus = { num, stat ->
                            selectedOrderForStatus = StatusOrderState(num, stat)
                            destination = Destination.ORDER_STATUS
                        }
                    )
                    Destination.ORDER_STATUS -> OrderStatusScreen(selectedOrderForStatus.orderNumber, selectedOrderForStatus.status, { destination = Destination.ORDER_QUEUE })
                    Destination.STOCK -> StockScreen(
                        products = products,
                        isLoading = if (isDemoMode) false else isLoadingProducts,
                        productError = if (isDemoMode) null else productError,
                        materialStocks = materialStocks,
                        restockRequests = restockRequests,
                        damagedItemReportPeriodTotals = damagedItemReportPeriodTotals,
                        canRequestRestock = canRequestRestock,
                        isLoadingMaterials = isLoadingMaterials,
                        materialError = materialError,
                        restockMessage = restockMessage,
                        isSubmittingRestock = isSubmittingRestock,
                        isSubmittingDamagedReport = isSubmittingDamagedReport,
                        onBack = { destination = Destination.CATALOG },
                        onRefreshMaterials = {
                            mainViewModel.loadMaterialStock()
                            mainViewModel.loadProducts()
                        },
                        onSubmitRestock = mainViewModel::submitRestockRequest,
                        onSubmitDamagedReport = mainViewModel::submitDamagedItemReport,
                        onClearRestockMessage = mainViewModel::clearRestockMessage
                    )
                    Destination.CLOSING -> CashClosingScreen(
                        summaryAvailable = isDemoMode || closingSummary != null,
                        openingCash = if (isDemoMode) openingCash else (closingSummary?.openingCashRupiah ?: openingCash),
                        cashSales = if (isDemoMode) sales.filter { it.method == PaymentMethod.CASH }.sumOf { it.total } else (closingSummary?.cashSalesRupiah ?: 0L),
                        qrisSales = if (isDemoMode) sales.filter { it.method == PaymentMethod.QRIS }.sumOf { it.total } else (closingSummary?.qrisSalesRupiah ?: 0L),
                        transactionCount = if (isDemoMode) sales.size else (closingSummary?.transactionCount ?: 0),
                        boothLocation = boothLocation,
                        shift = shift,
                        physicalCash = physicalCash,
                        note = closingNote,
                        isLoading = if (isDemoMode) false else isLoadingClosingSummary,
                        errorMessage = if (isDemoMode) null else closingError,
                        canClose = physicalCash != null && (isDemoMode || closingSummary != null),
                        onNoteChange = { closingNote = it },
                        onBack = {
                            if (!pendingShiftClosure) destination = Destination.CATALOG
                        },
                        onRetry = { mainViewModel.loadCashClosingSummary(activeShiftId) },
                        onNavigateToCashCount = { destination = Destination.CASH_COUNT },
                        onOpenPrayerSchedule = {
                            nestedScreenReturnDestination = Destination.CLOSING
                            destination = Destination.PRAYER_SCHEDULE
                        },
                        onCloseShift = {
                            if (isDemoMode) {
                                Toast.makeText(context, "Closing demo selesai; data tidak disimpan.", Toast.LENGTH_LONG).show()
                                viewModel.logout()
                                isDemoMode = false
                                pendingShiftClosure = false
                                sales.clear()
                                completedOrderNumbers.clear()
                                nextQueueNumber = 1
                                cart.clear()
                                countedDenominations = emptyList()
                                physicalCash = null
                                closingNote = ""
                                destination = Destination.LOGIN
                            } else {
                                mainViewModel.closeShift(activeShiftId, countedDenominations, closingNote)
                            }
                        }
                    )
                    Destination.CASH_COUNT -> PhysicalCashCountScreen(
                        expectedCash = if (isDemoMode) {
                            openingCash + sales.filter { it.method == PaymentMethod.CASH }.sumOf { it.total }
                        } else {
                            (closingSummary?.openingCashRupiah ?: openingCash) + (closingSummary?.cashSalesRupiah ?: 0L)
                        },
                        isSubmitting = isClosingShift,
                        onConfirm = { denominations ->
                            countedDenominations = denominations
                            physicalCash = denominations.sumOf { it.denominationRupiah * it.quantity }
                            destination = Destination.CLOSING
                        },
                        onBack = { destination = Destination.CLOSING }
                    )
                    Destination.TRANSACTION_HISTORY -> RiwayatPenjualanScreen(sales, { destination = Destination.PROFILE })
                    Destination.SHIFT_INFO -> InfoShiftScreen(
                        cashierName = cashierName,
                        cashierId = cashierId,
                        boothLocation = boothLocation,
                        shift = shift,
                        openingCash = if (isDemoMode) openingCash else closingSummary?.openingCashRupiah ?: openingCash,
                        cashSales = if (isDemoMode) sales.filter { it.method == PaymentMethod.CASH }.sumOf { it.total } else closingSummary?.cashSalesRupiah ?: 0L,
                        qrisSales = if (isDemoMode) sales.filter { it.method == PaymentMethod.QRIS }.sumOf { it.total } else closingSummary?.qrisSalesRupiah ?: 0L,
                        transactionCount = if (isDemoMode) sales.size else closingSummary?.transactionCount ?: 0,
                        onBack = { destination = Destination.PROFILE }
                    )
                    Destination.ATTENDANCE_RECAP -> TotalHariKerjaScreen(isDemoMode) { destination = Destination.PROFILE }
                    Destination.SHIFT_HISTORY -> RiwayatShiftScreen(isDemoMode) { destination = Destination.PROFILE }
                    Destination.PRINTER_SETTINGS -> PrinterSettingsScreen { destination = nestedScreenReturnDestination }
                    Destination.PRAYER_SCHEDULE -> PrayerScheduleScreen(
                        prayerTimes = prayerTimes,
                        loadError = prayerError,
                        reminderEnabled = prayerReminderEnabled,
                        onReminderChange = { prayerReminderEnabled = it },
                        onRetry = { mainViewModel.loadPrayerTimes() },
                        onBack = { destination = nestedScreenReturnDestination }
                    )
                    Destination.PROFILE -> ProfileScreen(
                        cashierName = cashierName,
                        cashierId = cashierId,
                        profilePhotoPath = cashierPhotoPath,
                        boothLocation = boothLocation,
                        canEditProfile = !isDemoMode && profileEditingAvailable,
                        profileMigrationRequired = !isDemoMode && !profileEditingAvailable,
                        isUpdatingProfile = isUpdatingProfile,
                        onUpdateProfile = { name, photoUri, onComplete ->
                            mainViewModel.updateOwnProfile(
                                displayName = name,
                                photoUri = photoUri,
                                currentPhotoPath = cashierPhotoPath
                            ) { result ->
                                result.onSuccess { updatedProfile ->
                                    cashierName = updatedProfile.displayName
                                    cashierPhotoPath = updatedProfile.profilePhotoPath
                                }
                                onComplete(result)
                            }
                        },
                        onLogout = { showLogoutDialog = true },
                        onBreak = {
                            isOnBreak = true
                            mainViewModel.startBreak()
                        },
                        onNavigate = { d ->
                            nestedScreenReturnDestination = Destination.PROFILE
                            destination = d
                        },
                        onBack = { destination = Destination.CATALOG }
                    )
                }
            }
        }

        if (isOnBreak) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(DarkTeal.copy(alpha = 0.76f))
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                                }
                            }
                        }
                )
                Card(
                    modifier = Modifier.padding(24.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("Sedang Istirahat", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Semua halaman dikunci selama istirahat.")
                        Button(onClick = {
                            isOnBreak = false
                            mainViewModel.finishBreak()
                            requestLocationTracking()
                        }) {
                            Text("Selesai istirahat")
                        }
                    }

                }
            }
        }
    }
}

@Composable
private fun RowScope.BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.weight(1f).height(54.dp).padding(horizontal = 2.dp),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) Color.White else Color.Transparent
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (selected) PrimaryTeal else Color.White,
                modifier = Modifier.size(21.dp)
            )
            Text(
                label,
                color = if (selected) PrimaryTeal else Color.White,
                fontSize = 10.sp,
                lineHeight = 12.sp
            )
        }
    }
}
