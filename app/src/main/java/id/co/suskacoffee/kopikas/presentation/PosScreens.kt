package id.co.suskacoffee.kopikas.presentation

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import androidx.compose.ui.platform.LocalConfiguration
import id.co.suskacoffee.kopikas.R
import id.co.suskacoffee.kopikas.data.remote.dto.WeeklyBestSellerDto
import id.co.suskacoffee.kopikas.data.remote.dto.DamagedItemReportDto
import id.co.suskacoffee.kopikas.data.remote.dto.DamagedItemMonthlyTotal
import id.co.suskacoffee.kopikas.data.remote.dto.InventoryItemRequestDto
import id.co.suskacoffee.kopikas.data.remote.dto.MaterialStockDto
import id.co.suskacoffee.kopikas.data.remote.dto.RestockRequestDto
import id.co.suskacoffee.kopikas.domain.model.PaymentMethod
import id.co.suskacoffee.kopikas.domain.model.ShiftType
import id.co.suskacoffee.kopikas.presentation.theme.*
import id.co.suskacoffee.kopikas.presentation.utils.formatRupiah
import java.util.Locale

// Bentuk lengkungan Header Wave yang identik dengan desain
private val HeaderWaveShape = GenericShape { size, _ ->
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height - 35.dp.value)
    quadraticTo(
        size.width / 2, size.height + 25.dp.value,
        0f, size.height - 35.dp.value
    )
    close()
}

@Composable
fun MainLayout(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable (RowScope.() -> Unit)? = null,
    bottomBar: @Composable () -> Unit = {},
    bodyTopPadding: Dp? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    val statusBarInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val headerHeight = maxOf(150.dp, statusBarInset + 126.dp)
    val resolvedBodyTopPadding = bodyTopPadding ?: maxOf(100.dp, statusBarInset + 76.dp)

    Scaffold(
        containerColor = BackgroundLight,
        bottomBar = bottomBar
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Background Header Wave
            Surface(
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(headerHeight)
                    .clip(HeaderWaveShape)
                    .background(HeaderGradient)
            ) {
                Box(Modifier.fillMaxSize()) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 26.dp, y = (-48).dp)
                            .size(190.dp)
                            .background(Color.White.copy(alpha = 0.06f), CircleShape)
                    )
                    Box(
                        Modifier
                            .align(Alignment.CenterEnd)
                            .offset(x = 36.dp, y = 18.dp)
                            .size(132.dp)
                            .background(Color.White.copy(alpha = 0.05f), CircleShape)
                    )
                }
                Column(Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onBack != null) {
                            Surface(
                                modifier = Modifier.size(42.dp),
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                onClick = onBack
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                        } else {
                            Spacer(Modifier.width(16.dp))
                        }
                        
                        Column(Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                            if (subtitle != null) {
                                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                            }
                        }
                        
                        if (actions != null) actions()
                        Spacer(Modifier.width(8.dp))
                    }
                }
            }
            
            // Konten Utama dengan Padding Top agar tidak tertutup header tapi bisa overlap
            Box(modifier = Modifier.padding(top = resolvedBodyTopPadding)) {
                content(PaddingValues(bottom = padding.calculateBottomPadding()))
            }
        }
    }
}

@Composable
internal fun LoginScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onLogin: (String, String, ShiftType, Long) -> Unit
) {
    var showCashierLogin by remember { mutableStateOf(false) }

    BackHandler(enabled = showCashierLogin) {
        if (!isLoading) {
            showCashierLogin = false
            onClearError()
        }
    }

    if (!showCashierLogin) {
        WelcomeScreen(onOpenLogin = { showCashierLogin = true })
        return
    }

    var email by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var openingCash by remember { mutableStateOf("50000") }
    val canLogin = email.contains("@") && pin.isNotBlank() && !isLoading
    val formattedOpeningCash = formatRupiah(openingCash.toLongOrNull() ?: 0L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF2F7F8))
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(292.dp)
                .clip(RoundedCornerShape(bottomStart = 34.dp))
                .background(MainGradient)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 75.dp, y = (-88).dp)
                    .size(250.dp)
                    .background(Color.White.copy(alpha = 0.07f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 55.dp, y = 16.dp)
                    .size(160.dp)
                    .background(Color.White.copy(alpha = 0.05f), CircleShape)
            )
            Image(
                painter = painterResource(R.drawable.welcome_coffee),
                contentDescription = "Kopi Suska Coffee",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 22.dp)
                    .size(126.dp)
                    .clip(CircleShape)
                    .border(3.dp, Color.White.copy(alpha = 0.9f), CircleShape)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, top = 28.dp, end = 132.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.17f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Coffee,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Suska Coffee",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            "Kopi kampus, kerja lebih praktis.",
                            color = Color.White.copy(alpha = 0.82f),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp)
                        )
                    }
                }

                Spacer(Modifier.height(28.dp))
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f)
                ) {
                    Text(
                        "SISTEM KASIR KAMPUS",
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                    )
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    "Seduh semangat,\nmulai harimu.",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 34.sp,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp)
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .offset(y = (-30).dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 5.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Selamat datang kembali",
                    color = TextDeepBlue,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp)
                )
                Text(
                    "Masuk untuk memulai operasional hari ini.",
                    color = TextLightGray,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                )

                LoginFieldLabel("Email kasir")
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it.trim().lowercase()
                        if (errorMessage != null) onClearError()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text("kasir@suskacoffee.id") },
                    leadingIcon = {
                        Icon(Icons.Filled.Email, contentDescription = null, tint = TextLightGray)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = loginFieldColors()
                )

                LoginFieldLabel("PIN keamanan")
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        pin = it
                        if (errorMessage != null) onClearError()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text("Masukkan PIN atau kata sandi") },
                    leadingIcon = {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = TextLightGray)
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = loginFieldColors()
                )

                LoginFieldLabel("Modal awal (tunai)")
                OutlinedTextField(
                    value = formattedOpeningCash,
                    onValueChange = {
                        openingCash = it.filter(Char::isDigit)
                        if (errorMessage != null) onClearError()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    leadingIcon = {
                        Icon(
                            Icons.Filled.AccountBalanceWallet,
                            contentDescription = null,
                            tint = TextLightGray
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = loginFieldColors()
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE8F1F2)
                ) {
                    Text(
                        "08.00–16.00 • Pagi–sore",
                        modifier = Modifier.padding(vertical = 7.dp),
                        color = DarkTeal,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                    )
                }

                errorMessage?.let { message ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f)
                    ) {
                        Text(
                            message,
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Button(
                    onClick = {
                        onLogin(
                            email.trim(),
                            pin,
                            ShiftType.MORNING,
                            openingCash.toLongOrNull() ?: 0L
                        )
                    },
                    enabled = canLogin,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MainGradient)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        }
                        Text(
                            if (isLoading) "Memeriksa akun..." else "Buka kasir",
                            modifier = Modifier.weight(1f),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 0.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Akses aman khusus tim Suska Coffee",
                color = TextLightGray,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
            )
            TextButton(
                onClick = {
                    onLogin(
                        "demo@suskacoffee.co.id",
                        "1234",
                        ShiftType.MORNING,
                        openingCash.toLongOrNull() ?: 50000L
                    )
                },
                enabled = !isLoading
            ) {
                Text(
                    "Coba mode demo",
                    color = PrimaryTeal,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun WelcomeScreen(
    onOpenLogin: () -> Unit
) {
    val compactHeight = LocalConfiguration.current.screenHeightDp < 700
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF2F7F8))) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (compactHeight) 0.48f else 0.60f)
                .clip(RoundedCornerShape(bottomStart = 32.dp))
        ) {
            Image(
                painter = painterResource(R.drawable.welcome_coffee),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xB8072632),
                                Color(0x33072632),
                                Color(0xA6072028)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 28.dp, end = 24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.18f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Coffee,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Suska Coffee",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp)
                        )
                        Text(
                            "KOPI KAMPUS, CERITA KITA",
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp)
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    "Satu seduhan!\nBanyak cerita.",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 38.sp,
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 27.sp)
                )
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 22.dp)
                    .height(46.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "UIN SUSKA RIAU",
                        color = PrimaryTeal,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                    )
                    Text(
                        "Dibuat untuk tim Suska Coffee, Pekanbaru.",
                        color = TextLightGray,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (compactHeight) 0.52f else 0.40f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            Text(
                "Kelola kopi kampus,\nlebih berkelas.",
                color = TextDeepBlue,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 38.sp,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 27.sp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Pesanan, pembayaran, dan kas harian.\nLebih rapi dalam satu tempat.",
                color = TextLightGray,
                lineHeight = 18.sp,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp)
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Kasir cepat", "Tunai & QRIS", "Kas harian").forEach { label ->
                    Surface(
                        modifier = Modifier.weight(1f).height(30.dp),
                        shape = CircleShape,
                        color = Color(0xFFE4EFF0)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                label,
                                color = PrimaryTeal,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onOpenLogin,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MainGradient)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Masuk ke kasir",
                        modifier = Modifier.weight(1f),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "08.00–16.00 • Operasional pagi–sore",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = TextLightGray,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
            )
        }
    }
}

@Composable
private fun LoginFieldLabel(text: String) {
    Text(
        text,
        color = TextLightGray,
        fontWeight = FontWeight.Medium,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
    )
}

@Composable
private fun loginFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedBorderColor = Color(0xFFB7D3DA),
    unfocusedBorderColor = Color(0xFFD8E5E9),
    focusedTextColor = TextDeepBlue,
    unfocusedTextColor = TextDeepBlue,
    cursorColor = PrimaryTeal
)

@Composable
internal fun CatalogScreen(
    cashierName: String,
    products: List<MenuProduct>,
    cart: List<CartLine>,
    total: Long,
    itemCount: Int,
    isLoading: Boolean,
    weeklyBestSellers: List<WeeklyBestSellerDto>,
    isLoadingWeeklyBestSeller: Boolean,
    weeklyBestSellerError: String?,
    onRetryWeeklyBestSeller: () -> Unit,
    canTrackLocation: Boolean,
    isOnBreak: Boolean,
    isLocationTracking: Boolean,
    isStartingLocationTracking: Boolean,
    locationTrackingError: String?,
    onAdd: (MenuProduct) -> Unit,
    onDecrease: (MenuProduct) -> Unit,
    onCheckout: () -> Unit,
    onPrinterSettings: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val horizontalPadding = if (screenWidth < 360) 16.dp else 20.dp
    val productColumns = if (screenWidth < 360) 1 else 2
    val categoryProducts = if (selectedCategory == "Best Seller") {
        weeklyBestSellers.mapNotNull { bestSeller ->
            products.firstOrNull { product -> product.id == bestSeller.productId }
        }
    } else {
        products
    }
    val visibleProducts = categoryProducts.filter { product ->
        val matchesCategory = selectedCategory == "Semua" ||
            selectedCategory == "Best Seller" ||
            normalizeMenuCategory(product.category).equals(selectedCategory, ignoreCase = true)
        val matchesSearch = product.name.contains(searchQuery, ignoreCase = true) ||
            product.category.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    Box(Modifier.fillMaxSize().background(BackgroundLight)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(126.dp)
                .clip(HeaderWaveShape)
                .background(HeaderGradient)
        ) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 30.dp, y = (-42).dp)
                    .size(180.dp)
                    .background(Color.White.copy(alpha = 0.06f), CircleShape)
            )
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 38.dp, y = 18.dp)
                    .size(112.dp)
                    .background(Color.White.copy(alpha = 0.05f), CircleShape)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = horizontalPadding, top = 12.dp, end = horizontalPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.16f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Coffee, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Suska Coffee", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text("Kasir • UIN Suska Riau", color = Color.White.copy(alpha = 0.82f), fontSize = 12.sp)
                }
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                    onClick = onPrinterSettings
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Print, contentDescription = "Pengaturan printer", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 85.dp),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                bottom = if (itemCount > 0) 96.dp else 20.dp
            )
        ) {
            item {
                CashierWelcomeBanner()
                if (canTrackLocation) {
                    Spacer(Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Pemantauan lokasi",
                                color = TextDeepBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                when {
                                    isOnBreak ->
                                        "Status kerja istirahat. GPS dijeda sementara."
                                    isLocationTracking ->
                                        "Status kerja aktif. Lokasi otomatis dibagikan saat aplikasi terbuka."
                                    isStartingLocationTracking ->
                                        "Status kerja aktif. Sedang menghubungkan GPS..."
                                    else ->
                                        "Lokasi otomatis dibagikan saat login setelah izin lokasi diberikan."
                                },
                                color = TextLightGray,
                                style = MaterialTheme.typography.bodySmall
                            )
                            locationTrackingError?.let { message ->
                                Text(
                                    message,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = TextLightGray, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        androidx.compose.foundation.text.BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextDeepBlue),
                            decorationBox = { innerTextField ->
                                if (searchQuery.isEmpty()) {
                                    Text("Cari menu...", color = TextLightGray, style = MaterialTheme.typography.bodyMedium)
                                }
                                innerTextField()
                            }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Semua", "Kopi", "Non-kopi", "Best Seller").forEach { category ->
                        val selected = category == selectedCategory
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (selected) MainGradient else Brush.linearGradient(listOf(Color.White, Color.White)))
                                .then(if (selected) Modifier else Modifier.border(1.dp, Color(0xFFE2E8F0), CircleShape))
                                .clickable { selectedCategory = category }
                                .padding(horizontal = 15.dp, vertical = 8.dp)
                        ) {
                            Text(
                                category,
                                color = if (selected) Color.White else TextLightGray,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (selectedCategory == "Best Seller") "Best Seller Minggu Ini" else "Daftar menu",
                        color = TextDeepBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            if (isLoading || (selectedCategory == "Best Seller" && isLoadingWeeklyBestSeller)) {
                item {
                    Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryTeal)
                    }
                }
            } else if (selectedCategory == "Best Seller" && weeklyBestSellerError != null) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            weeklyBestSellerError,
                            textAlign = TextAlign.Center,
                            color = TextLightGray,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        TextButton(onClick = onRetryWeeklyBestSeller) {
                            Text("Coba lagi")
                        }
                    }
                }
            } else if (visibleProducts.isEmpty()) {
                item {
                    Text(
                        when {
                            selectedCategory == "Best Seller" && weeklyBestSellers.isEmpty() && searchQuery.isEmpty() ->
                                "Belum ada penjualan minuman minggu ini."
                            products.isEmpty() -> "Belum ada produk yang tersedia."
                            else -> "Tidak ada menu yang cocok."
                        },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        textAlign = TextAlign.Center,
                        color = TextLightGray,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                items(visibleProducts.chunked(productColumns)) { rowProducts ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowProducts.forEach { product ->
                            ProductGridItem(
                                product = product,
                                quantity = cart.firstOrNull { it.product.id == product.id }?.quantity ?: 0,
                                onAdd = { onAdd(product) },
                                onDecrease = { onDecrease(product) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (productColumns == 2 && rowProducts.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        if (itemCount > 0) {
            Surface(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                shadowElevation = 5.dp
            ) {
                Row(
                    modifier = Modifier.background(MainGradient).padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("$itemCount item · ${formatRupiah(total)}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("$cashierName • $itemCount item dipilih", color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp)
                    }
                    TextButton(onClick = onCheckout, contentPadding = PaddingValues(horizontal = 6.dp)) {
                        Text("Bayar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Bayar", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CashierWelcomeBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MainGradient)
    ) {
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight().padding(start = 16.dp, top = 9.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Siap melayani\nkopi kampus?",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 22.sp
            )
            Text("08.00–16.00 • Kasir siap melayani", color = Color.White.copy(alpha = 0.86f), fontSize = 9.sp)
        }
        Box(
            modifier = Modifier
                .width(112.dp)
                .fillMaxHeight()
                .background(Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.14f)))),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Coffee, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(50.dp))
            Text("☕", fontSize = 34.sp, modifier = Modifier.align(Alignment.Center))
        }
    }
}

@Composable
private fun ProductGridItem(
    product: MenuProduct,
    quantity: Int,
    onAdd: () -> Unit,
    onDecrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        onClick = onAdd
    ) {
        Column {
            Box(
                modifier = Modifier.fillMaxWidth().height(68.dp).background(Color(0xFFE7EFF1)),
                contentAlignment = Alignment.Center
            ) {
                if (product.imageUrl != null) {
                    AsyncImage(model = product.imageUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Text(product.emoji, fontSize = 38.sp)
                }
            }
            Surface(
                modifier = Modifier
                    .padding(start = 10.dp, top = 6.dp)
                    .align(Alignment.Start),
                shape = RoundedCornerShape(10.dp),
                color = if (product.stock > 0) LabelSuccessBg else MaterialTheme.colorScheme.errorContainer
            ) {
                Text(
                    text = if (product.stock > 0) "Sisa stok: ${product.stock}" else "Stok habis",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    color = if (product.stock > 0) LabelSuccessText else MaterialTheme.colorScheme.error,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text(product.name, color = TextDeepBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                val caption = product.description.takeIf { it.isNotBlank() && it != product.category }
                Text(
                    if (caption != null) "${product.category} • $caption" else product.category,
                    color = TextLightGray,
                    fontSize = 9.sp,
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(formatRupiah(product.price), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryTeal, modifier = Modifier.weight(1f), maxLines = 1)
                    if (quantity > 0) {
                        Surface(
                            modifier = Modifier.size(28.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFE7EFF1),
                            onClick = onDecrease
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Remove, contentDescription = "Kurangi ${product.name}", tint = PrimaryTeal, modifier = Modifier.size(18.dp))
                            }
                        }
                        Text(
                            quantity.toString(),
                            modifier = Modifier.widthIn(min = 24.dp).padding(horizontal = 4.dp),
                            textAlign = TextAlign.Center,
                            color = TextDeepBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        modifier = Modifier.size(28.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Transparent,
                        shadowElevation = 2.dp,
                        onClick = onAdd
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize().background(MainGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Tambah ${product.name}", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun normalizeMenuCategory(category: String): String = when {
    category.equals("non-kopi", ignoreCase = true) ||
        category.equals("non-coffee", ignoreCase = true) ||
        category.equals("milk", ignoreCase = true) ||
        category.startsWith("add-on milk", ignoreCase = true) -> "Non-kopi"
    category.equals("coffee milk", ignoreCase = true) ||
        category.equals("black", ignoreCase = true) ||
        category.equals("kopi", ignoreCase = true) ||
        category.startsWith("add-on coffee", ignoreCase = true) -> "Kopi"
    category.equals("camilan", ignoreCase = true) ||
        category.equals("cemilan", ignoreCase = true) ||
        category.equals("snack", ignoreCase = true) -> "Camilan"
    else -> category
}

@Composable
internal fun CheckoutScreen(
    cart: List<CartLine>,
    total: Long,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onProcessPayment: (PaymentMethod, Long) -> Unit
) {
    var amountReceived by remember(total) { mutableStateOf(total.toString()) }
    var selectedMethod by remember { mutableStateOf(PaymentMethod.CASH) }
    val receivedAmount = amountReceived.toLongOrNull() ?: 0L
    val paymentReady = selectedMethod == PaymentMethod.QRIS || receivedAmount >= total
    
    MainLayout(
        title = "Selesaikan Pembayaran", subtitle = "Ringkasan pesanan kasir", onBack = onBack,
        bottomBar = {
            Button(
                onClick = { 
                    val received = if (selectedMethod == PaymentMethod.QRIS) total else (amountReceived.toLongOrNull() ?: total)
                    onProcessPayment(selectedMethod, received) 
                },
                enabled = paymentReady && !isSubmitting,
                modifier = Modifier.padding(16.dp).fillMaxWidth().height(56.dp).navigationBarsPadding(),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text(if(selectedMethod == PaymentMethod.QRIS) "Lanjut ke QRIS" else "Selesaikan pembayaran", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(22.dp))
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(horizontal = 16.dp).padding(padding).fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(shape = MaterialTheme.shapes.extraLarge, color = Color.White, shadowElevation = 2.dp) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Ringkasan pesanan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${cart.sumOf { it.quantity }} item", style = MaterialTheme.typography.bodySmall, color = TextLightGray)
                    cart.forEach { item ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${item.quantity}× ${item.product.name}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Text(formatRupiah(item.product.price * item.quantity), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    HorizontalDivider(color = BackgroundLight, thickness = 2.dp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Total tagihan", style = MaterialTheme.typography.bodyMedium, color = TextLightGray)
                        Text(formatRupiah(total), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = PrimaryTeal)
                    }
                }
            }

            Text("Metode pembayaran", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PaymentMethodButton(modifier = Modifier.weight(1f), title = "Tunai", icon = Icons.Default.Payments, selected = selectedMethod == PaymentMethod.CASH, onClick = { selectedMethod = PaymentMethod.CASH })
                PaymentMethodButton(modifier = Modifier.weight(1f), title = "QRIS", icon = Icons.Default.QrCode, selected = selectedMethod == PaymentMethod.QRIS, onClick = { selectedMethod = PaymentMethod.QRIS })
            }
            
            if (selectedMethod == PaymentMethod.CASH) {
                Surface(shape = MaterialTheme.shapes.extraLarge, color = Color.White, shadowElevation = 2.dp) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Uang diterima · ketik nominal", style = MaterialTheme.typography.bodySmall, color = TextLightGray)
                        OutlinedTextField(
                            value = amountReceived, onValueChange = { if (it.all { c -> c.isDigit() }) amountReceived = it },
                            modifier = Modifier.fillMaxWidth(), placeholder = { Text("0") }, prefix = { Text("Rp ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = MaterialTheme.shapes.medium, singleLine = true,
                            textStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(total, maxOf(total, 50000L), maxOf(total, 100000L)).distinct().forEach { amount ->
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    onClick = { amountReceived = amount.toString() },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (receivedAmount == amount) LabelDemoBg else BackgroundLight
                                ) {
                                    Text(
                                        formatRupiah(amount),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                        textAlign = TextAlign.Center,
                                        color = PrimaryTeal,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Kembalian", color = TextLightGray, style = MaterialTheme.typography.bodyMedium)
                            Text(formatRupiah((receivedAmount - total).coerceAtLeast(0)), fontWeight = FontWeight.Bold, color = PrimaryTeal, style = MaterialTheme.typography.titleMedium)
                        }
                        if (amountReceived.isNotEmpty() && receivedAmount < total) {
                            Text("Uang diterima belum mencukupi.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            Spacer(Modifier.height(100.dp))
        }
    }
}

@Composable
internal fun QrisPaymentScreen(
    total: Long,
    onConfirm: () -> Unit,
    onBack: () -> Unit,
    isDemoMode: Boolean = false,
    transaction: id.co.suskacoffee.kopikas.data.remote.dto.QrisTransactionResponse? = null,
    status: id.co.suskacoffee.kopikas.data.remote.dto.QrisStatusResponse? = null,
    error: String? = null,
    isLoading: Boolean = false,
    onRetry: () -> Unit = {}
) {
    MainLayout(
        title = "Pembayaran QRIS", subtitle = "Pindai kode untuk membayar", onBack = onBack,
        bottomBar = {
            Button(
                onClick = onConfirm,
                enabled = isDemoMode || status?.paid == true,
                modifier = Modifier.padding(16.dp).fillMaxWidth().height(56.dp).navigationBarsPadding(),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
            ) {
                Text(
                    if (isDemoMode || status?.paid == true) "Catat pembayaran QRIS" else "Menunggu pembayaran...",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(top = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.large,
                color = PrimaryTeal
            ) {
                Row(
                    modifier = Modifier.background(MainGradient).padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total pembayaran", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                        Text(formatRupiah(total), color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    }
                    Text("QRIS", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = Color.White,
                shadowElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Suska Coffee", fontWeight = FontWeight.Bold)
                        Text(if (isDemoMode) "MODE DEMO" else "QRIS DINAMIS", color = LabelDemoText, style = MaterialTheme.typography.labelSmall)
                    }
                    Text("Tunjukkan kode ke pelanggan", modifier = Modifier.fillMaxWidth(), color = TextLightGray, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(18.dp))
                    if (isDemoMode) {
                        Surface(
                            modifier = Modifier.size(190.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = BackgroundLight
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.QrCode2, null, modifier = Modifier.size(150.dp), tint = TextDeepBlue)
                                Surface(color = Color.White, shape = RoundedCornerShape(4.dp)) {
                                    Text("DEMO", modifier = Modifier.padding(horizontal = 5.dp), color = PrimaryTeal, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else if (!transaction?.qrUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = transaction?.qrUrl,
                            contentDescription = "Kode QRIS pembayaran",
                            modifier = Modifier.size(190.dp).clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.FillBounds
                        )
                    } else {
                        Surface(
                            modifier = Modifier.size(190.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = BackgroundLight
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isLoading) {
                                    CircularProgressIndicator(color = PrimaryTeal)
                                } else {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.QrCode2, null, modifier = Modifier.size(72.dp), tint = TextLightGray)
                                        TextButton(onClick = onRetry) { Text("Buat ulang QR") }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (isDemoMode) {
                        Text("Kode contoh, bukan untuk pembayaran.", color = TextLightGray, style = MaterialTheme.typography.bodySmall)
                    } else if (status?.paid == true) {
                        Text("Pembayaran berhasil terverifikasi.", color = LabelSuccessText, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    } else if (!error.isNullOrBlank()) {
                        Text(error, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text("Menunggu pembayaran pelanggan...", color = TextLightGray, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("Pembayaran harus dikonfirmasi kasir secara manual.", color = TextLightGray, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun OrderQueueScreen(
    sales: List<CompletedSale>,
    completedOrderNumbers: Set<String>,
    isDemoMode: Boolean,
    onBack: (() -> Unit)? = null,
    onComplete: (String) -> Unit,
    onViewStatus: (String, String) -> Unit
) {
    var selectedFilter by remember { mutableStateOf<QueueOrderStatus?>(null) }
    val orders = remember(isDemoMode, sales, completedOrderNumbers) {
        mutableStateListOf<QueueOrder>().apply {
            addAll(
                sales.map { sale ->
                    QueueOrder(
                        orderNumber = sale.queueNumber,
                        itemsSummary = sale.items.joinToString(" · ") {
                            "${it.quantity}× ${it.product.name}"
                        },
                        paymentMethod = if (sale.method == PaymentMethod.CASH) "Tunai" else "QRIS",
                        elapsedMinutes = 0,
                        status = if (sale.queueNumber in completedOrderNumbers) {
                            QueueOrderStatus.DONE
                        } else {
                            QueueOrderStatus.PREPARING
                        }
                    )
                }
            )
        }
    }

    val preparingCount = orders.count { it.status == QueueOrderStatus.PREPARING }
    val readyCount = orders.count { it.status == QueueOrderStatus.READY }
    val visibleOrders = selectedFilter?.let { status -> orders.filter { it.status == status } } ?: orders

    MainLayout(
        title = "Antrean pesanan",
        subtitle = "Pesanan yang sudah dibayar",
        onBack = onBack,
        bodyTopPadding = 124.dp
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QueueSummaryCard(
                    count = preparingCount,
                    label = "Sedang disiapkan",
                    countColor = LabelInfoText,
                    modifier = Modifier.weight(1f),
                    selected = selectedFilter == QueueOrderStatus.PREPARING,
                    onClick = {
                        selectedFilter = if (selectedFilter == QueueOrderStatus.PREPARING) null
                        else QueueOrderStatus.PREPARING
                    }
                )
                QueueSummaryCard(
                    count = readyCount,
                    label = "Siap diambil",
                    countColor = LabelDemoText,
                    modifier = Modifier.weight(1f),
                    selected = selectedFilter == QueueOrderStatus.READY,
                    onClick = {
                        selectedFilter = if (selectedFilter == QueueOrderStatus.READY) null
                        else QueueOrderStatus.READY
                    }
                )
            }

            if (visibleOrders.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        when (selectedFilter) {
                            QueueOrderStatus.PREPARING -> "Belum ada pesanan yang sedang disiapkan."
                            QueueOrderStatus.READY -> "Belum ada pesanan yang siap diambil."
                            else -> "Belum ada pesanan."
                        },
                        color = TextLightGray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(visibleOrders, key = { it.orderNumber }) { order ->
                        val currentIndex = orders.indexOfFirst { it.orderNumber == order.orderNumber }
                        OrderQueueItem(
                            order = order,
                            onOpen = {
                                onViewStatus(
                                    order.orderNumber,
                                    when (order.status) {
                                        QueueOrderStatus.PREPARING -> "Disiapkan"
                                        QueueOrderStatus.READY -> "Siap"
                                        QueueOrderStatus.DONE -> "Selesai"
                                    }
                                )
                            },
                            onAction = {
                                if (currentIndex >= 0 && order.status != QueueOrderStatus.DONE) {
                                    val nextStatus = if (order.status == QueueOrderStatus.PREPARING) {
                                        QueueOrderStatus.READY
                                    } else {
                                        onComplete(order.orderNumber)
                                        QueueOrderStatus.DONE
                                    }
                                    orders[currentIndex] = order.copy(status = nextStatus)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QueueSummaryCard(
    count: Int,
    label: String,
    countColor: Color,
    modifier: Modifier = Modifier,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(88.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = if (selected) PrimaryTeal else Color.White,
        shadowElevation = 3.dp
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
        ) {
            Text(
                count.toString().padStart(2, '0'),
                fontSize = 27.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) Color.White else countColor
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White.copy(alpha = 0.85f) else TextLightGray,
                maxLines = 1
            )
            Box(
                Modifier
                    .padding(top = 3.dp)
                    .width(28.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(if (selected) Color.White.copy(alpha = 0.85f) else countColor)
            )
        }
    }
}

private enum class QueueOrderStatus {
    PREPARING,
    READY,
    DONE
}

private data class QueueOrder(
    val orderNumber: String,
    val itemsSummary: String,
    val paymentMethod: String,
    val elapsedMinutes: Int,
    val status: QueueOrderStatus
)

@Composable
private fun OrderQueueItem(
    order: QueueOrder,
    onOpen: () -> Unit,
    onAction: () -> Unit
) {
    val isReady = order.status == QueueOrderStatus.READY
    val isDone = order.status == QueueOrderStatus.DONE
    val statusLabel = when (order.status) {
        QueueOrderStatus.PREPARING -> "Disiapkan"
        QueueOrderStatus.READY -> "Siap diambil"
        QueueOrderStatus.DONE -> "Selesai"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 4.dp
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    order.orderNumber,
                    modifier = Modifier.weight(1f).clickable(onClick = onOpen),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextDeepBlue,
                    maxLines = 1
                )
                Surface(
                    modifier = Modifier.width(106.dp),
                    shape = CircleShape,
                    color = when (order.status) {
                        QueueOrderStatus.PREPARING -> LabelDemoBg
                        QueueOrderStatus.READY -> LabelSuccessBg
                        QueueOrderStatus.DONE -> LabelInfoBg
                    }
                ) {
                    Text(
                        statusLabel,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        color = when (order.status) {
                            QueueOrderStatus.PREPARING -> LabelDemoText
                            QueueOrderStatus.READY -> LabelSuccessText
                            QueueOrderStatus.DONE -> LabelInfoText
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
            }
            }
            Text(
                order.itemsSummary,
                modifier = Modifier.padding(top = 5.dp).clickable(onClick = onOpen),
                style = MaterialTheme.typography.bodySmall,
                color = TextDeepBlue,
                maxLines = 1
            )
            Row(
                modifier = Modifier.padding(top = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(15.dp), tint = PrimaryTeal)
                Spacer(Modifier.width(6.dp))
                Text("Sudah dibayar • ${order.paymentMethod}", style = MaterialTheme.typography.labelSmall, color = TextLightGray)
            }
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (order.elapsedMinutes == 0) "Baru saja" else "${order.elapsedMinutes} menit lalu",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextLightGray,
                    modifier = Modifier.weight(1f)
                )
                if (!isDone) {
                    Surface(
                        onClick = onAction,
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier
                                .background(Brush.horizontalGradient(listOf(DarkTeal, PrimaryTeal, LightTeal)), RoundedCornerShape(14.dp))
                                .padding(horizontal = 15.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isReady) "Selesaikan" else "Tandai siap", color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(12.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(17.dp), tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun OrderStatusScreen(orderNumber: String, status: String, onBack: () -> Unit) {
    MainLayout(title = if (status == "Siap") "Pesanan Siap" else "Pesanan Selesai", onBack = onBack) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            val isReady = status == "Siap"
            Surface(color = if (isReady) LabelSuccessBg else LabelInfoBg, shape = CircleShape, modifier = Modifier.size(120.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(if (isReady) Icons.Default.CheckCircle else Icons.Default.TaskAlt, null, tint = if (isReady) LabelSuccessText else LabelInfoText, modifier = Modifier.size(72.dp)) }
            }
            Spacer(Modifier.height(28.dp))
            Text(if (isReady) "Pesanan siap diambil!" else "Pesanan telah selesai", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(if (isReady) "Beritahu pelanggan untuk mengambil pesanan di kasir." else "Terima kasih telah melayani pelanggan.", style = MaterialTheme.typography.bodyLarge, color = TextLightGray, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(56.dp))
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = Color.White, border = BorderStroke(1.dp, BackgroundLight), shadowElevation = 8.dp) {
                Column(Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("NOMOR ANTREAN", style = MaterialTheme.typography.labelSmall, color = TextLightGray)
                    Text(orderNumber, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.ExtraBold, color = PrimaryTeal)
                    Spacer(Modifier.height(12.dp))
                }
            }
            Spacer(Modifier.height(56.dp))
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth().height(64.dp), shape = MaterialTheme.shapes.large, colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)) {
                Text("Kembali ke Antrean", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

@Composable
internal fun SuccessScreen(
    sale: CompletedSale,
    onNewOrder: () -> Unit,
    onCloseShift: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(28.dp))
        Surface(color = LabelSuccessBg, shape = CircleShape, modifier = Modifier.size(104.dp), shadowElevation = 8.dp) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Check, null, tint = LabelSuccessText, modifier = Modifier.size(58.dp))
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("Pembayaran Berhasil", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(formatRupiah(sale.total), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.ExtraBold, color = PrimaryTeal)
        Spacer(Modifier.height(20.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            shadowElevation = 3.dp
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("STRUK PEMBAYARAN", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontWeight = FontWeight.ExtraBold)
                Text("SUSKA COFFEE", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = TextLightGray, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(12.dp))
                Text("Nomor antrean: ${sale.queueNumber}", fontWeight = FontWeight.SemiBold)
                Text("Waktu: ${sale.time}", color = TextLightGray, style = MaterialTheme.typography.bodySmall)
                HorizontalDivider(Modifier.padding(vertical = 10.dp), color = BackgroundLight)
                sale.items.forEach { line ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text("${line.quantity}x ${line.product.name}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Text(formatRupiah(line.product.price * line.quantity), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 10.dp), color = BackgroundLight)
                ReceiptSummaryRow("Metode", if (sale.method == PaymentMethod.CASH) "Tunai" else "QRIS")
                ReceiptSummaryRow("Total", formatRupiah(sale.total), emphasized = true)
                if (sale.method == PaymentMethod.CASH) {
                    ReceiptSummaryRow("Diterima", formatRupiah(sale.received))
                    ReceiptSummaryRow("Kembalian", formatRupiah(sale.change))
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { printReceipt(context, sale) },
            modifier = Modifier.fillMaxWidth().height(58.dp),
            shape = MaterialTheme.shapes.large,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
        ) {
            Icon(Icons.Default.Print, null)
            Spacer(Modifier.width(10.dp))
            Text("Cetak Struk", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onNewOrder,
            modifier = Modifier.fillMaxWidth().height(58.dp),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(2.dp, PrimaryTeal)
        ) {
            Text("Transaksi Baru", color = PrimaryTeal, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onCloseShift) {
            Text("Buka halaman tutup kas")
        }
    }
}

@Composable
private fun ReceiptSummaryRow(label: String, value: String, emphasized: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal)
    }
}

private fun printReceipt(context: Context, sale: CompletedSale) {
    val itemRows = sale.items.joinToString("") { line ->
        """
        <tr>
          <td>${escapeHtml("${line.quantity}x ${line.product.name}")}</td>
          <td align="right">${escapeHtml(formatRupiah(line.product.price * line.quantity))}</td>
        </tr>
        """.trimIndent()
    }
    val cashRows = if (sale.method == PaymentMethod.CASH) """
        <tr><td>Diterima</td><td align="right">${escapeHtml(formatRupiah(sale.received))}</td></tr>
        <tr><td>Kembalian</td><td align="right">${escapeHtml(formatRupiah(sale.change))}</td></tr>
    """.trimIndent() else ""
    val html = """
        <html><body style="font-family:sans-serif;width:58mm;margin:0;padding:8px">
        <h2 style="text-align:center;margin:4px">SUSKA COFFEE</h2>
        <p style="text-align:center">STRUK PEMBAYARAN</p>
        <hr><p>Nomor antrean: ${escapeHtml(sale.queueNumber)}<br>Waktu: ${escapeHtml(sale.time)}</p><hr>
        <table style="width:100%" cellspacing="4">$itemRows</table>
        <hr><table style="width:100%">
        <tr><td>Metode</td><td align="right">${if (sale.method == PaymentMethod.CASH) "Tunai" else "QRIS"}</td></tr>
        <tr><td><b>TOTAL</b></td><td align="right"><b>${escapeHtml(formatRupiah(sale.total))}</b></td></tr>
        $cashRows
        </table><hr><p style="text-align:center">Terima kasih</p>
        </body></html>
    """.trimIndent()

    val webView = WebView(context)
    webView.settings.javaScriptEnabled = false
    webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    webView.webViewClient = object : android.webkit.WebViewClient() {
        override fun onPageFinished(view: WebView, url: String?) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
            val adapter = view.createPrintDocumentAdapter("Struk-${sale.queueNumber}")
            printManager.print(
                "Struk-${sale.queueNumber}",
                adapter,
                PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A6).build()
            )
        }
    }
}

private fun escapeHtml(value: String): String =
    value.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

@Composable
private fun DamagedItemReportTotalsCard(
    materials: List<MaterialStockDto>,
    totals: List<DamagedItemMonthlyTotal>
) {
    val materialById = materials.associateBy { it.id }
    val monthlyTotals = totals
        .filter { it.monthlyQuantity > 0 }
        .sortedBy { materialById[it.materialId]?.name.orEmpty() }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Total barang rusak bulan ini", fontWeight = FontWeight.Bold)
            if (monthlyTotals.isEmpty()) {
                Text(
                    "Belum ada laporan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextLightGray
                )
            } else {
                monthlyTotals.forEach { total ->
                    val material = materialById[total.materialId]
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            material?.name ?: "Bahan",
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "${formatMaterialQuantity(total.monthlyQuantity)} ${material?.unit.orEmpty()}".trim(),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun StockScreen(
    products: List<MenuProduct>,
    isLoading: Boolean,
    productError: String?,
    materialStocks: List<MaterialStockDto>,
    restockRequests: List<RestockRequestDto>,
    damagedItemReportPeriodTotals: List<DamagedItemMonthlyTotal>?,
    canRequestRestock: Boolean,
    isLoadingMaterials: Boolean,
    materialError: String?,
    restockMessage: String?,
    isSubmittingRestock: Boolean,
    isSubmittingDamagedReport: Boolean,
    onBack: () -> Unit,
    onRefreshMaterials: () -> Unit,
    onSubmitRestock: (String, Double, Double, String) -> Unit,
    onSubmitDamagedReport: (String, Double, String) -> Unit,
    onClearRestockMessage: () -> Unit
) {
    var activeAction by remember { mutableStateOf<StockActionKind?>(null) }
    var selectedMaterial by remember { mutableStateOf<MaterialStockDto?>(null) }
    LaunchedEffect(restockMessage) {
        if (restockMessage != null) {
            activeAction = null
            selectedMaterial = null
        }
    }

    activeAction?.let { action ->
        StockActionPage(
            action = action,
            materials = materialStocks,
            requests = restockRequests,
            selectedMaterial = selectedMaterial,
            isSubmitting = if (action == StockActionKind.RESTOCK) isSubmittingRestock else isSubmittingDamagedReport,
            error = materialError,
            onBack = {
                if (selectedMaterial != null) selectedMaterial = null
                else activeAction = null
            },
            onSelectMaterial = { selectedMaterial = it },
            onSubmitRestock = { material, remaining, requested, note ->
                onSubmitRestock(material.id, remaining, requested, note)
            },
            onSubmitDamaged = { material, quantity, note ->
                onSubmitDamagedReport(material.id, quantity, note)
            }
        )
        return
    }

    MainLayout(
        title = "Stok produk",
        subtitle = "Pantau jumlah stok produk minuman",
        onBack = onBack,
        bodyTopPadding = 88.dp,
        actions = {
            IconButton(onClick = onRefreshMaterials, enabled = !isLoadingMaterials) {
                Icon(Icons.Default.Refresh, contentDescription = "Muat ulang stok", tint = Color.White)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (canRequestRestock) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StockActionCard(
                            title = "Ajukan restok",
                            description = "Minta tambahan stok bahan",
                            icon = Icons.Default.Inventory2,
                            containerColor = LabelInfoBg,
                            iconColor = PrimaryTeal,
                            buttonColor = PrimaryTeal,
                            isSubmitting = isSubmittingRestock,
                            onClick = {
                                selectedMaterial = null
                                activeAction = StockActionKind.RESTOCK
                            },
                            modifier = Modifier.weight(1f)
                        )
                        StockActionCard(
                            title = "Barang rusak",
                            description = "Laporkan bahan yang rusak",
                            icon = Icons.Default.ReportProblem,
                            containerColor = Color(0xFFFFEFEC),
                            iconColor = MaterialTheme.colorScheme.error,
                            buttonColor = MaterialTheme.colorScheme.error,
                            isSubmitting = isSubmittingDamagedReport,
                            onClick = {
                                selectedMaterial = null
                                activeAction = StockActionKind.DAMAGED
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                damagedItemReportPeriodTotals?.let { totals ->
                    item {
                        DamagedItemReportTotalsCard(
                            materials = materialStocks,
                            totals = totals
                        )
                    }
                }
            }
            if (restockMessage != null) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = LabelSuccessBg
                    ) {
                        Row(Modifier.padding(start = 12.dp, end = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(restockMessage, Modifier.weight(1f), color = LabelSuccessText)
                            IconButton(onClick = onClearRestockMessage) {
                                Icon(Icons.Default.Close, contentDescription = "Tutup")
                            }
                        }
                    }
                }
            }
            if (materialError != null) {
                item {
                    Text(
                        materialError,
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            if (isLoading) {
                item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            } else if (productError != null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(productError, color = MaterialTheme.colorScheme.error)
                    }
                }
            } else if (products.isEmpty()) {
                item {
                    Text(
                        "Belum ada data stok produk.",
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        textAlign = TextAlign.Center,
                        color = TextLightGray
                    )
                }
            } else {
                items(products, key = { it.id }) { product ->
                    Surface(shape = MaterialTheme.shapes.large, color = Color.White, shadowElevation = 2.dp) {
                        Row(
                            Modifier.padding(12.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(64.dp),
                                shape = MaterialTheme.shapes.medium,
                                color = BackgroundLight
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (!product.imageUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = product.imageUrl,
                                            contentDescription = product.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Text(product.emoji, fontSize = 30.sp)
                                    }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(product.name, fontWeight = FontWeight.Bold)
                                Text(product.category, style = MaterialTheme.typography.bodySmall, color = TextLightGray)
                            }
                            Text(
                                "${product.stock} porsi",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (product.stock < 10) WarningText else PrimaryTeal,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

}

private enum class StockActionKind {
    RESTOCK,
    DAMAGED
}

@Composable
private fun StockActionPage(
    action: StockActionKind,
    materials: List<MaterialStockDto>,
    requests: List<RestockRequestDto>,
    selectedMaterial: MaterialStockDto?,
    isSubmitting: Boolean,
    error: String?,
    onBack: () -> Unit,
    onSelectMaterial: (MaterialStockDto) -> Unit,
    onSubmitRestock: (MaterialStockDto, Double, Double, String) -> Unit,
    onSubmitDamaged: (MaterialStockDto, Double, String) -> Unit
) {
    BackHandler(enabled = true, onBack = onBack)
    var remaining by remember(action, selectedMaterial?.id) {
        mutableStateOf(selectedMaterial?.let { formatMaterialQuantity(it.quantity) }.orEmpty())
    }
    var quantity by remember(action, selectedMaterial?.id) { mutableStateOf("") }
    var note by remember(action, selectedMaterial?.id) { mutableStateOf("") }
    var validationError by remember(action, selectedMaterial?.id) { mutableStateOf<String?>(null) }
    val isRestock = action == StockActionKind.RESTOCK
    val title = if (isRestock) "Ajukan restok" else "Laporkan barang rusak"
    val activeMaterialIds = requests
        .filter { it.status in listOf("pending", "approved", "prepared") }
        .mapTo(mutableSetOf()) { it.materialId }

    MainLayout(
        title = title,
        subtitle = if (selectedMaterial == null) {
            "Pilih bahan yang ingin didata"
        } else {
            "Lengkapi informasi ${selectedMaterial.name}"
        },
        onBack = onBack,
        bodyTopPadding = 88.dp
    ) { padding ->
        if (selectedMaterial == null) {
            if (materials.isEmpty()) {
                Box(
                    Modifier.fillMaxSize().padding(padding).padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Belum ada bahan yang dapat dipilih.",
                        color = TextLightGray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(materials, key = { it.id }) { material ->
                        val hasActiveRequest = isRestock && material.id in activeMaterialIds
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !hasActiveRequest && !isSubmitting) {
                                    onSelectMaterial(material)
                                },
                            shape = MaterialTheme.shapes.large,
                            color = Color.White,
                            border = BorderStroke(
                                1.dp,
                                if (hasActiveRequest) MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                            ),
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier.size(48.dp),
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        material.imageUrl?.takeIf(String::isNotBlank)?.let { imageUrl ->
                                            AsyncImage(
                                                model = imageUrl,
                                                contentDescription = material.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } ?: Text(materialImageEmoji(material.name), fontSize = 24.sp)
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(material.name, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Stok ${formatMaterialQuantity(material.quantity)} ${material.unit}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextLightGray
                                    )
                                    if (hasActiveRequest) {
                                        Text(
                                            "Pengajuan ${restockStatusLabel(requests.first { it.materialId == material.id && it.status in listOf("pending", "approved", "prepared") }.status)} sedang diproses",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextLightGray
                                        )
                                    }
                                }
                                if (!hasActiveRequest) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = Color.White,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isRestock) LabelInfoBg else Color(0xFFFFEFEC)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    if (isRestock) Icons.Default.Inventory2 else Icons.Default.ReportProblem,
                                    contentDescription = null,
                                    tint = if (isRestock) PrimaryTeal else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                if (isRestock) "Bahan untuk direstok" else "Bahan yang dilaporkan",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextLightGray
                            )
                            Text(selectedMaterial.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Stok saat ini ${formatMaterialQuantity(selectedMaterial.quantity)} ${selectedMaterial.unit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextLightGray
                            )
                        }
                        IconButton(onClick = onBack, enabled = !isSubmitting) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Ganti bahan",
                                tint = PrimaryTeal
                            )
                        }
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = Color.White,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
                    shadowElevation = 1.dp
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            if (isRestock) "Detail permintaan" else "Detail barang rusak",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextDeepBlue
                        )
                        if (isRestock) {
                            OutlinedTextField(
                                value = remaining,
                                onValueChange = { remaining = it },
                                label = { Text("Stok tersisa (${selectedMaterial.unit})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = quantity,
                                onValueChange = { quantity = it },
                                label = { Text("Jumlah yang diminta (${selectedMaterial.unit})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            OutlinedTextField(
                                value = quantity,
                                onValueChange = { quantity = it },
                                label = { Text("Jumlah barang rusak (${selectedMaterial.unit})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it.take(300) },
                            label = { Text("Catatan / lokasi (opsional)") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        validationError?.let {
                            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        error?.let {
                            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Button(
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRestock) PrimaryTeal else MaterialTheme.colorScheme.error
                    ),
                    onClick = {
                        if (isRestock) {
                            val remainingValue = remaining.trim().replace(',', '.').toDoubleOrNull()
                            val requestedValue = quantity.trim().replace(',', '.').toDoubleOrNull()
                            validationError = when {
                                remainingValue == null || !remainingValue.isFinite() || remainingValue < 0 ->
                                    "Stok tersisa harus 0 atau lebih."
                                requestedValue == null || !requestedValue.isFinite() || requestedValue <= 0 ->
                                    "Jumlah yang diminta harus lebih dari 0."
                                else -> null
                            }
                            if (validationError == null) {
                                onSubmitRestock(selectedMaterial, remainingValue!!, requestedValue!!, note.trim())
                            }
                        } else {
                            val damagedValue = quantity.trim().replace(',', '.').toDoubleOrNull()
                            validationError = when {
                                damagedValue == null || !damagedValue.isFinite() || damagedValue <= 0 ->
                                    "Jumlah barang rusak harus lebih dari 0."
                                damagedValue > selectedMaterial.quantity ->
                                    "Jumlah rusak melebihi stok yang tersedia."
                                else -> null
                            }
                            if (validationError == null) {
                                onSubmitDamaged(selectedMaterial, damagedValue!!, note.trim())
                            }
                        }
                    }
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(if (isRestock) "Kirim pengajuan restok" else "Kirim laporan barang rusak")
                    }
                }
            }
        }
    }
}

@Composable
private fun StockActionCard(
    title: String,
    description: String,
    icon: ImageVector,
    containerColor: Color,
    iconColor: Color,
    buttonColor: Color,
    isSubmitting: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = containerColor
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Surface(
                modifier = Modifier.size(38.dp),
                shape = MaterialTheme.shapes.small,
                color = Color.White.copy(alpha = 0.8f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = iconColor)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, fontWeight = FontWeight.Bold, color = TextDeepBlue)
                Text(
                    description,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextLightGray,
                    minLines = 2
                )
            }
            Button(
                onClick = onClick,
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor,
                    contentColor = Color.White
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text(title, maxLines = 1, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun MaterialActionPicker(
    title: String,
    materials: List<MaterialStockDto>,
    requests: List<RestockRequestDto> = emptyList(),
    emptyMessage: String,
    onDismiss: () -> Unit,
    onSelect: (MaterialStockDto) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title)
                Text(
                    "Pilih bahan dari daftar stok",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextLightGray
                )
            }
        },
        text = {
            if (materials.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        emptyMessage,
                        modifier = Modifier.padding(16.dp),
                        color = TextLightGray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(materials, key = { it.id }) { material ->
                        val activeRequest = requests.firstOrNull {
                            it.materialId == material.id &&
                                it.status in listOf("pending", "approved", "prepared")
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable(enabled = activeRequest == null) {
                                onSelect(material)
                            },
                            shape = MaterialTheme.shapes.medium,
                            color = Color.White,
                            border = BorderStroke(
                                1.dp,
                                if (activeRequest == null) {
                                    MaterialTheme.colorScheme.outline
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                }
                            )
                        ) {
                            Row(
                                Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier.size(42.dp),
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(materialImageEmoji(material.name), fontSize = 22.sp)
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(material.name, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        activeRequest?.let {
                                            "Pengajuan ${restockStatusLabel(it.status)} · stok " +
                                                "${formatMaterialQuantity(material.quantity)} ${material.unit}"
                                        } ?: "Stok ${formatMaterialQuantity(material.quantity)} ${material.unit}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextLightGray
                                    )
                                }
                                if (activeRequest == null) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                                } else {
                                    StatusLabel(restockStatusLabel(activeRequest.status))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        }
    )
}

@Composable
private fun MaterialStockScreen(
    materials: List<MaterialStockDto>,
    requests: List<RestockRequestDto>,
    damagedReports: List<DamagedItemReportDto>,
    itemRequests: List<InventoryItemRequestDto>,
    canRequestRestock: Boolean,
    canRequestNewMaterial: Boolean,
    isLoading: Boolean,
    error: String?,
    message: String?,
    isSubmitting: Boolean,
    isSubmittingDamageReport: Boolean,
    isSubmittingNewMaterial: Boolean,
    onRefresh: () -> Unit,
    onSubmit: (String, Double, Double, String) -> Unit,
    onSubmitDamageReport: (String, Double, String) -> Unit,
    onSubmitNewMaterial: (String, String, Double, Double, Double, String) -> Unit,
    onClearMessage: () -> Unit,
    onShowMenuStock: () -> Unit
) {
    var selectedMaterial by remember { mutableStateOf<MaterialStockDto?>(null) }
    var selectedDamagedMaterial by remember { mutableStateOf<MaterialStockDto?>(null) }
    var showNewMaterialDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }
    val materialById = materials.associateBy { it.id }
    val activeRequests = requests
        .filter { it.status in listOf("pending", "approved", "prepared") }
        .associateBy { it.materialId }
    val visibleRequestHistory = requests.filterNot {
        it.status.trim().lowercase() in setOf("approved", "delivered")
    }
    val lowStockCount = materials.count { it.quantity <= it.minimumStock }

    LaunchedEffect(message) {
        if (message != null) {
            selectedMaterial = null
            selectedDamagedMaterial = null
            showNewMaterialDialog = false
        }
    }

    MainLayout(
        title = "Stok bahan",
        subtitle = "Stok inventaris yang tersedia",
        actions = {
            TextButton(onClick = onShowMenuStock) {
                Text("Stok menu", color = Color.White)
            }
            IconButton(onClick = onRefresh, enabled = !isLoading) {
                Icon(Icons.Default.Refresh, contentDescription = "Muat ulang stok", tint = Color.White)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                TabRow(selectedTabIndex = selectedTab) {
                    listOf("Stok bahan", "Restok", "Barang rusak").forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title, maxLines = 1) }
                        )
                    }
                }
            }
            if (message != null) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = LabelSuccessBg
                    ) {
                        Row(
                            Modifier.padding(start = 12.dp, end = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(message, Modifier.weight(1f), color = LabelSuccessText)
                            IconButton(onClick = onClearMessage) {
                                Icon(Icons.Default.Close, contentDescription = "Tutup")
                            }
                        }
                    }
                }
            }
            if (isLoading) {
                item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            }
            if (!isLoading && error != null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(error, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = onRefresh) { Text("Coba lagi") }
                    }
                }
            }

            if (selectedTab == 0 && lowStockCount > 0) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WarningAmber, null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "$lowStockCount bahan mencapai batas minimum.",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
            if (selectedTab == 0 && !isLoading && error == null && materials.isEmpty()) {
                item {
                    Text(
                        "Belum ada data stok bahan.",
                        color = TextLightGray,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    )
                }
            }
            if (selectedTab == 0 && canRequestNewMaterial) {
                item {
                    OutlinedButton(
                        onClick = { showNewMaterialDialog = true },
                        enabled = !isSubmittingNewMaterial,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Ajukan bahan")
                    }
                }
            }
            if (selectedTab == 0) items(materials, key = { it.id }) { material ->
                val activeRequest = activeRequests[material.id]
                val isAtMinimum = material.quantity <= material.minimumStock
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(materialImageEmoji(material.name), fontSize = 28.sp)
                                material.imageUrl?.takeIf(String::isNotBlank)?.let { imageUrl ->
                                    AsyncImage(
                                        model = imageUrl,
                                        contentDescription = material.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp))
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(material.name, fontWeight = FontWeight.Bold)
                                Text(
                                    "Batas minimum ${formatMaterialQuantity(material.minimumStock)} ${material.unit}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextLightGray,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            Text(
                                "${formatMaterialQuantity(material.quantity)} ${material.unit}",
                                color = if (isAtMinimum) WarningText else PrimaryTeal,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (isAtMinimum) {
                            Text(
                                "Pengingat: stok ${material.name} mencapai batas minimum.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 70.dp, top = 4.dp)
                            )
                        }
                    }
                }
            }
            if (selectedTab == 0 && itemRequests.isNotEmpty()) {
                item {
                    Text(
                        "Permintaan bahan belum terdaftar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(itemRequests, key = { "new-item-${it.id}" }) { request ->
                    Surface(shape = MaterialTheme.shapes.large, color = Color.White, shadowElevation = 1.dp) {
                        Column(
                            Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${request.name} · ${request.unit}",
                                    Modifier.weight(1f),
                                    fontWeight = FontWeight.Bold
                                )
                                StatusLabel(restockStatusLabel(request.status))
                            }
                            Text(
                                "Stok tersisa ${formatMaterialQuantity(request.remainingStock)} · " +
                                    "Diminta ${formatMaterialQuantity(request.requestedQuantity)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextLightGray
                            )
                            if (request.damagedQuantity > 0) {
                                Text(
                                    "Barang rusak ${formatMaterialQuantity(request.damagedQuantity)} ${request.unit}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            request.catatan?.takeIf(String::isNotBlank)?.let {
                                Text("Catatan / lokasi: $it", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                request.createdAt.replace('T', ' ').take(16),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextLightGray
                            )
                        }
                    }
                }
            }

            if (selectedTab == 1) {
                item {
                    Text(
                        "Ajukan restok bahan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (canRequestRestock) {
                    items(materials, key = { "restock-material-${it.id}" }) { material ->
                        val activeRequest = activeRequests[material.id]
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = Color.White,
                            shadowElevation = 2.dp
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(material.name, fontWeight = FontWeight.Bold)
                                        Text(
                                            "Stok saat ini ${formatMaterialQuantity(material.quantity)} ${material.unit}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextLightGray
                                        )
                                    }
                                    Text(
                                        "Min. ${formatMaterialQuantity(material.minimumStock)} ${material.unit}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextLightGray
                                    )
                                }
                                Button(
                                    onClick = { selectedMaterial = material },
                                    enabled = activeRequest == null && !isSubmitting,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(activeRequest?.let { restockStatusLabel(it.status) } ?: "Ajukan restok")
                                }
                            }
                        }
                    }
                }
                item {
                    Text(
                        "Riwayat restok bahan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
            if (selectedTab == 1 && visibleRequestHistory.isEmpty()) {
                item {
                    Text(
                        "Belum ada pengajuan restok bahan.",
                        color = TextLightGray,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            } else if (selectedTab == 1) {
                items(visibleRequestHistory, key = { "request-${it.id}" }) { request ->
                        val material = materialById[request.materialId]
                        val unit = material?.unit.orEmpty()
                        Surface(shape = MaterialTheme.shapes.large, color = Color.White, shadowElevation = 1.dp) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        material?.name ?: "Bahan",
                                        Modifier.weight(1f),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            restockStatusLabel(request.status),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    "Stok tersisa ${formatMaterialQuantity(request.reportedRemaining)} $unit · " +
                                        "Diminta ${formatMaterialQuantity(request.requestedQuantity)} $unit",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextLightGray
                                )
                                request.deliveredQuantity?.let {
                                    Text(
                                        "Diserahkan ${formatMaterialQuantity(it)} $unit",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PrimaryTeal
                                    )
                                }
                                request.driverNote?.takeIf(String::isNotBlank)?.let {
                                    Text("Catatan / lokasi: $it", style = MaterialTheme.typography.bodySmall)
                                }
                                request.adminNote?.takeIf(String::isNotBlank)?.let {
                                    Text("Catatan: $it", style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    request.createdAt.replace('T', ' ').take(16),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextLightGray
                                )
                            }
                        }
                    }
            }
            if (selectedTab == 2) {
                item {
                    Text(
                        "Laporkan bahan rusak",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (canRequestRestock) {
                    items(materials, key = { "damaged-material-${it.id}" }) { material ->
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(material.name, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Stok ${formatMaterialQuantity(material.quantity)} ${material.unit}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextLightGray
                                    )
                                }
                                OutlinedButton(
                                    onClick = { selectedDamagedMaterial = material },
                                    enabled = !isSubmittingDamageReport
                                ) {
                                    Text("Laporkan")
                                }
                            }
                        }
                    }
                }
                item {
                    Text(
                        "Riwayat laporan barang rusak",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
            if (selectedTab == 2 && damagedReports.isEmpty()) {
                item {
                    Text(
                        "Belum ada laporan barang rusak.",
                        color = TextLightGray,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            } else if (selectedTab == 2) {
                items(damagedReports, key = { "damaged-${it.id}" }) { report ->
                    val material = materialById[report.materialId]
                    val unit = material?.unit.orEmpty()
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                        shadowElevation = 1.dp
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    material?.name ?: "Bahan",
                                    Modifier.weight(1f),
                                    fontWeight = FontWeight.Bold
                                )
                                StatusLabel(restockStatusLabel(report.status))
                            }
                            Text(
                                "Jumlah rusak ${formatMaterialQuantity(report.damagedQuantity)} $unit",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                            report.driverNote?.takeIf(String::isNotBlank)?.let {
                                Text("Catatan / lokasi: $it", style = MaterialTheme.typography.bodySmall)
                            }
                            report.adminNote?.takeIf(String::isNotBlank)?.let {
                                Text("Catatan admin: $it", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                report.createdAt.replace('T', ' ').take(16),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextLightGray
                            )
                        }
                    }
                }
            }
        }
    }

    selectedMaterial?.let { material ->
        RestockRequestDialog(
            material = material,
            isSubmitting = isSubmitting,
            error = error,
            onDismiss = { if (!isSubmitting) selectedMaterial = null },
            onSubmit = { remaining, quantity, note ->
                onSubmit(material.id, remaining, quantity, note)
            }
        )
    }
    selectedDamagedMaterial?.let { material ->
        DamagedItemReportDialog(
            material = material,
            isSubmitting = isSubmittingDamageReport,
            error = error,
            onDismiss = { if (!isSubmittingDamageReport) selectedDamagedMaterial = null },
            onSubmit = { quantity, note ->
                onSubmitDamageReport(material.id, quantity, note)
            }
        )
    }
    if (showNewMaterialDialog) {
        NewMaterialRequestDialog(
            isSubmitting = isSubmittingNewMaterial,
            error = error,
            onDismiss = { if (!isSubmittingNewMaterial) showNewMaterialDialog = false },
            onSubmit = onSubmitNewMaterial
        )
    }
}

@Composable
private fun StatusLabel(text: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun NewMaterialRequestDialog(
    isSubmitting: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSubmit: (String, String, Double, Double, Double, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("") }
    var remaining by remember { mutableStateOf("0") }
    var requested by remember { mutableStateOf("") }
    var damaged by remember { mutableStateOf("0") }
    var note by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajukan bahan") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Isi data bahan yang belum ada. Pengajuan akan dikirim ke admin dan tidak langsung menambah stok.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextLightGray
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(100) },
                    label = { Text("Nama bahan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it.take(30) },
                    label = { Text("Satuan (contoh: pcs, kg, liter)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = remaining,
                    onValueChange = { remaining = it },
                    label = { Text("Stok tersisa") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = requested,
                    onValueChange = { requested = it },
                    label = { Text("Jumlah yang diminta") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = damaged,
                    onValueChange = { damaged = it },
                    label = { Text("Barang rusak") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(300) },
                    label = { Text("Catatan / lokasi (opsional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                validationError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    val remainingValue = remaining.trim().replace(',', '.').toDoubleOrNull()
                    val requestedValue = requested.trim().replace(',', '.').toDoubleOrNull()
                    val damagedValue = damaged.trim().replace(',', '.').toDoubleOrNull()
                    validationError = when {
                        name.isBlank() -> "Nama bahan wajib diisi."
                        unit.isBlank() -> "Satuan wajib diisi."
                        remainingValue == null || !remainingValue.isFinite() || remainingValue < 0 ->
                            "Stok tersisa harus 0 atau lebih."
                        requestedValue == null || !requestedValue.isFinite() || requestedValue <= 0 ->
                            "Jumlah yang diminta harus lebih dari 0."
                        damagedValue == null || !damagedValue.isFinite() || damagedValue < 0 ->
                            "Jumlah barang rusak harus 0 atau lebih."
                        else -> null
                    }
                    if (validationError == null) {
                        onSubmit(
                            name.trim(),
                            unit.trim(),
                            remainingValue!!,
                            requestedValue!!,
                            damagedValue!!,
                            note.trim()
                        )
                    }
                }
            ) {
                if (isSubmitting) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("Kirim permintaan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) { Text("Batal") }
        }
    )
}

@Composable
private fun RestockRequestDialog(
    material: MaterialStockDto,
    isSubmitting: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSubmit: (Double, Double, String) -> Unit
) {
    var remaining by remember(material.id) { mutableStateOf(formatMaterialQuantity(material.quantity)) }
    var requested by remember(material.id) { mutableStateOf("") }
    var note by remember(material.id) { mutableStateOf("") }
    var validationError by remember(material.id) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    modifier = Modifier.size(42.dp),
                    shape = MaterialTheme.shapes.small,
                    color = LabelInfoBg
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Inventory2, contentDescription = null, tint = PrimaryTeal)
                    }
                }
                Column {
                    Text("Ajukan restok")
                    Text(material.name, style = MaterialTheme.typography.bodySmall, color = TextLightGray)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = LabelInfoBg
                ) {
                    Text(
                        "Stok saat ini ${formatMaterialQuantity(material.quantity)} ${material.unit}. Isi jumlah yang dibutuhkan.",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextDeepBlue
                    )
                }
                OutlinedTextField(
                    value = remaining,
                    onValueChange = { remaining = it },
                    label = { Text("Stok tersisa (${material.unit})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = requested,
                    onValueChange = { requested = it },
                    label = { Text("Jumlah yang diminta (${material.unit})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(300) },
                    label = { Text("Catatan / lokasi (opsional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                validationError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                onClick = {
                    val remainingValue = remaining.trim().replace(',', '.').toDoubleOrNull()
                    val requestedValue = requested.trim().replace(',', '.').toDoubleOrNull()
                    validationError = when {
                        remainingValue == null || !remainingValue.isFinite() || remainingValue < 0 ->
                            "Stok tersisa harus 0 atau lebih."
                        requestedValue == null || !requestedValue.isFinite() || requestedValue <= 0 ->
                            "Jumlah yang diminta harus lebih dari 0."
                        else -> null
                    }
                    if (validationError == null) {
                        onSubmit(remainingValue!!, requestedValue!!, note.trim())
                    }
                }
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Text("Kirim pengajuan restok")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) { Text("Batal") }
        }
    )
}

@Composable
private fun DamagedItemReportDialog(
    material: MaterialStockDto,
    isSubmitting: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSubmit: (Double, String) -> Unit
) {
    var damaged by remember(material.id) { mutableStateOf("") }
    var note by remember(material.id) { mutableStateOf("") }
    var validationError by remember(material.id) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    modifier = Modifier.size(42.dp),
                    shape = MaterialTheme.shapes.small,
                    color = Color(0xFFFFEFEC)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.ReportProblem,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
                Column {
                    Text("Laporkan bahan rusak")
                    Text(material.name, style = MaterialTheme.typography.bodySmall, color = TextLightGray)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = Color(0xFFFFEFEC)
                ) {
                    Text(
                        "Catat jumlah bahan yang rusak. Stok tersedia: " +
                            "${formatMaterialQuantity(material.quantity)} ${material.unit}.",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextDeepBlue
                    )
                }
                OutlinedTextField(
                    value = damaged,
                    onValueChange = { damaged = it },
                    label = { Text("Jumlah barang rusak (${material.unit})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(300) },
                    label = { Text("Catatan / lokasi (opsional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                validationError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                onClick = {
                    val damagedValue = damaged.trim().replace(',', '.').toDoubleOrNull()
                    validationError = when {
                        damagedValue == null || !damagedValue.isFinite() || damagedValue <= 0 ->
                            "Jumlah barang rusak harus lebih dari 0."
                        else -> null
                    }
                    if (validationError == null) onSubmit(damagedValue!!, note.trim())
                }
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Text("Kirim laporan barang rusak")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) { Text("Batal") }
        }
    )
}

private fun materialImageEmoji(name: String): String = when {
    name.contains("kopi", ignoreCase = true) || name.contains("espresso", ignoreCase = true) -> "☕"
    name.contains("susu", ignoreCase = true) -> "🥛"
    name.contains("es batu", ignoreCase = true) || name.contains("ice", ignoreCase = true) -> "🧊"
    name.contains("gula", ignoreCase = true) -> "🍬"
    name.contains("cup", ignoreCase = true) -> "🥤"
    name.contains("soda", ignoreCase = true) -> "🫧"
    else -> "📦"
}

private fun formatMaterialQuantity(quantity: Double): String =
    if (quantity == quantity.toLong().toDouble()) quantity.toLong().toString()
    else String.format(Locale("id", "ID"), "%.2f", quantity)

private fun restockStatusLabel(status: String): String = when (status.lowercase()) {
    "pending", "menunggu" -> "Menunggu"
    "approved", "disetujui" -> "Disetujui"
    "prepared", "disiapkan" -> "Disiapkan"
    "delivered", "diserahkan" -> "Diserahkan"
    "rejected", "ditolak" -> "Ditolak"
    "reported" -> "Dilaporkan"
    "resolved" -> "Selesai"
    else -> status
}

@Composable
private fun MenuStockScreen(
    products: List<MenuProduct>,
    isLoading: Boolean,
    onShowMaterials: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val visibleProducts = products.filter { it.name.contains(searchQuery, ignoreCase = true) }
    val lowStockCount = products.count { it.stock < 10 }

    MainLayout(
        title = "Stok menu",
        subtitle = "Pantau ketersediaan hari ini",
        actions = {
            TextButton(onClick = onShowMaterials) {
                Text("Stok bahan", color = Color.White)
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PrimaryTeal) }
        } else {
            Column(Modifier.fillMaxSize().padding(padding)) {
                if (lowStockCount > 0) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = MaterialTheme.shapes.large,
                        color = Color.White
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WarningAmber, null, tint = WarningText)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("$lowStockCount menu perlu restok", fontWeight = FontWeight.Bold)
                                Text("Periksa menu dengan stok rendah.", color = TextLightGray, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = CircleShape,
                    color = Color.White
                ) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Search, null, tint = TextLightGray)
                        Spacer(Modifier.width(10.dp))
                        androidx.compose.foundation.text.BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextDeepBlue),
                            decorationBox = { innerTextField ->
                                if (searchQuery.isEmpty()) Text("Cari nama menu...", color = TextLightGray, style = MaterialTheme.typography.bodySmall)
                                innerTextField()
                            }
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                items(visibleProducts) { product ->
                    Surface(shape = MaterialTheme.shapes.large, color = Color.White, shadowElevation = 2.dp) {
                        Row(Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Surface(modifier = Modifier.size(56.dp), shape = MaterialTheme.shapes.medium, color = BackgroundLight) {
                                Box(contentAlignment = Alignment.Center) { if(product.imageUrl != null) { AsyncImage(product.imageUrl, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) } else { Text(product.emoji, fontSize = 28.sp) } }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(product.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                Text(product.category, style = MaterialTheme.typography.bodySmall, color = TextLightGray)
                                Text("${product.stock} porsi", style = MaterialTheme.typography.bodySmall, color = if (product.stock < 10) WarningText else PrimaryTeal, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                    if (visibleProducts.isEmpty()) {
                        item {
                            Text(
                                if (products.isEmpty()) "Belum ada data stok." else "Menu tidak ditemukan.",
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                textAlign = TextAlign.Center,
                                color = TextLightGray
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CashClosingScreen(
    summaryAvailable: Boolean,
    openingCash: Long,
    cashSales: Long,
    qrisSales: Long,
    transactionCount: Int,
    boothLocation: String,
    shift: ShiftType,
    physicalCash: Long?,
    note: String,
    isLoading: Boolean,
    errorMessage: String?,
    canClose: Boolean,
    onNoteChange: (String) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onNavigateToCashCount: () -> Unit,
    onOpenPrayerSchedule: () -> Unit,
    onCloseShift: () -> Unit
) {
    val expectedCash = openingCash + cashSales
    val difference = if (summaryAvailable) physicalCash?.minus(expectedCash) else null
    val unavailableSummaryText = if (isLoading) "Memuat..." else "Tidak tersedia"
    val shiftHours = if (shift == ShiftType.MORNING) "08.00–16.00" else "16.00–00.00"

    MainLayout(
        title = "Tutup kas",
        subtitle = "Rekap rapi, pulang tenang.",
        onBack = onBack,
        bodyTopPadding = 88.dp
    ) { padding ->
        Column(
            modifier = Modifier.padding(horizontal = 16.dp).padding(padding).fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = Color.White,
                shadowElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.WbSunny, null, tint = PrimaryTeal)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Operasional harian", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text("$shiftHours · $boothLocation", color = TextLightGray, style = MaterialTheme.typography.bodySmall)
                    }
                    Surface(color = LabelSuccessBg, shape = CircleShape) {
                        Text("Aktif", modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), color = LabelSuccessText, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = PrimaryTeal,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.background(MainGradient).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Penjualan hari ini", color = Color.White.copy(alpha = 0.86f), style = MaterialTheme.typography.bodySmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (summaryAvailable) formatRupiah(cashSales + qrisSales) else unavailableSummaryText,
                            modifier = Modifier.weight(1f),
                            color = Color.White,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            if (summaryAvailable) "$transactionCount transaksi" else unavailableSummaryText,
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.32f))
                    ClosingRow("Modal awal", formatRupiah(openingCash), light = true)
                    ClosingRow(
                        "Penjualan tunai",
                        if (summaryAvailable) formatRupiah(cashSales) else unavailableSummaryText,
                        light = true
                    )
                    ClosingRow(
                        "Penjualan QRIS",
                        if (summaryAvailable) formatRupiah(qrisSales) else unavailableSummaryText,
                        light = true
                    )
                }
            }

            if (errorMessage != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = WarningBg
                ) {
                    Text(
                        errorMessage,
                        modifier = Modifier.padding(14.dp),
                        color = WarningText,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = Color.White,
                shadowElevation = 3.dp
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Uang fisik di laci", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        Text(
                            if (summaryAvailable) "Seharusnya ${formatRupiah(expectedCash)}" else "Penjualan belum termuat",
                            color = TextLightGray,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Surface(
                        onClick = onNavigateToCashCount,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFD8E3EA))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                physicalCash?.let(::formatRupiah) ?: "Hitung uang fisik",
                                modifier = Modifier.weight(1f),
                                color = if (physicalCash == null) TextLightGray else TextDeepBlue,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = when {
                                    difference == null -> LabelInfoBg
                                    difference == 0L -> LabelSuccessBg
                                    else -> WarningBg
                                },
                                shape = CircleShape
                            ) {
                                Text(
                                    when {
                                        difference == null -> "Belum dihitung"
                                        difference == 0L -> "Sesuai"
                                        else -> "Selisih ${formatRupiah(difference)}"
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    color = when {
                                        difference == null -> LabelInfoText
                                        difference == 0L -> LabelSuccessText
                                        else -> WarningText
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = onNavigateToCashCount,
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Transparent
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Hitung per pecahan uang", modifier = Modifier.weight(1f), color = PrimaryTeal, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = PrimaryTeal, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text("Catatan harian (opsional)", color = TextLightGray, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = note,
                        onValueChange = onNoteChange,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        singleLine = true,
                        placeholder = { Text("Tambahkan catatan untuk tim berikutnya…", style = MaterialTheme.typography.bodySmall) },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color.White,
                            focusedContainerColor = Color.White,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = LabelDemoBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.WbTwilight, null, tint = LabelDemoText)
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Jeda salat", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text("Atur jeda operasional gerai", color = TextLightGray, style = MaterialTheme.typography.bodySmall)
                    }
                    Surface(
                        onClick = onOpenPrayerSchedule,
                        color = LabelInfoBg,
                        shape = CircleShape
                    ) {
                        Text(
                            "Atur jeda",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            color = LabelInfoText,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            Button(
                onClick = if (errorMessage != null) onRetry else onCloseShift,
                enabled = !isLoading && (errorMessage != null || canClose),
                modifier = Modifier.fillMaxWidth().height(54.dp).clip(MaterialTheme.shapes.large).background(MainGradient),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    contentColor = Color.White,
                    disabledContentColor = Color.White.copy(alpha = 0.6f)
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (errorMessage != null) "Muat ulang ringkasan" else "Konfirmasi & tutup kas",
                            modifier = Modifier.weight(1f),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ClosingRow(label: String, value: String, highlight: Boolean = false, light: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = if (light) Color.White.copy(alpha = 0.86f) else if(highlight) TextDeepBlue else TextLightGray, fontWeight = if(highlight) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontWeight = FontWeight.Bold, color = if (light) Color.White else if(highlight) PrimaryTeal else TextDeepBlue, style = if(highlight) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun PaymentMethodButton(modifier: Modifier, title: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier, shape = MaterialTheme.shapes.large, color = if (selected) LabelInfoBg else Color.White, border = if (selected) BorderStroke(2.dp, PrimaryTeal) else null, shadowElevation = if(selected) 4.dp else 1.dp) {
        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = PrimaryTeal, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(10.dp))
            Text(title, fontWeight = FontWeight.Bold, color = PrimaryTeal, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun SummaryRowItem(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = TextLightGray)
        Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
    }
}
