package id.co.suskacoffee.kopikas.presentation

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.co.suskacoffee.kopikas.data.remote.api.PrayerResponse
import id.co.suskacoffee.kopikas.data.remote.dto.CashDenominationDto
import id.co.suskacoffee.kopikas.domain.model.UpdatedUserProfile
import id.co.suskacoffee.kopikas.domain.model.PaymentMethod
import id.co.suskacoffee.kopikas.domain.model.ShiftType
import id.co.suskacoffee.kopikas.BuildConfig
import id.co.suskacoffee.kopikas.presentation.theme.*
import id.co.suskacoffee.kopikas.presentation.utils.formatRupiah
import id.co.suskacoffee.kopikas.presentation.utils.toUserMessage
import coil.compose.AsyncImage
import java.time.Duration
import java.time.ZoneId
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

@Composable
fun RiwayatPenjualanScreen(
    sales: List<CompletedSale>,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val visibleSales = sales.filter { sale ->
        sale.queueNumber.contains(searchQuery, ignoreCase = true) ||
            sale.receiptNumber.contains(searchQuery, ignoreCase = true)
    }

    MainLayout(
        title = "Riwayat Transaksi",
        subtitle = "Arsip penjualan hari ini",
        onBack = onBack
    ) { padding ->
        Column(
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxSize()
        ) {
            Spacer(Modifier.height(padding.calculateTopPadding() + 16.dp))
            
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = PrimaryTeal,
                shadowElevation = 8.dp
            ) {
                Column(Modifier.padding(28.dp)) {
                    Text("Total penjualan hari ini", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                        Text(formatRupiah(sales.sumOf { it.total }), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Surface(color = Color.White.copy(alpha = 0.2f), shape = CircleShape) {
                            Text("${sales.size} transaksi", modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Row(Modifier.padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, null, tint = TextLightGray)
                    Spacer(Modifier.width(12.dp))
                    androidx.compose.foundation.text.BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextDeepBlue),
                        decorationBox = { innerTextField ->
                            if (searchQuery.isEmpty()) Text("Cari kode antrean atau struk", color = TextLightGray, style = MaterialTheme.typography.bodySmall)
                            innerTextField()
                        }
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.weight(1f)) {
                items(visibleSales) { sale ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = Color.White,
                        shadowElevation = 2.dp
                    ) {
                        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(modifier = Modifier.size(52.dp), shape = MaterialTheme.shapes.medium, color = LabelInfoBg) {
                                Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Receipt, null, tint = PrimaryTeal, modifier = Modifier.size(28.dp)) }
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(sale.queueNumber, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                Text("${sale.time} • ${if(sale.method == PaymentMethod.CASH) "Tunai" else "QRIS"}", style = MaterialTheme.typography.bodySmall, color = TextLightGray)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(formatRupiah(sale.total), fontWeight = FontWeight.ExtraBold, color = PrimaryTeal, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(6.dp))
                                Surface(color = LabelSuccessBg, shape = CircleShape) {
                                    Text("Lunas", modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), color = LabelSuccessText, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
                if (visibleSales.isEmpty()) {
                    item {
                        Text(
                            if (sales.isEmpty()) "Belum ada transaksi pada sesi ini." else "Tidak ada transaksi yang cocok.",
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

@Composable
fun TotalHariKerjaScreen(isDemoMode: Boolean, onBack: () -> Unit) {
    if (!isDemoMode) {
        MainLayout(
            title = "Rekap kehadiran",
            subtitle = "Data absensi belum terhubung",
            onBack = onBack
        ) { _ ->
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    "Rekap kehadiran belum tersedia karena layanan absensi belum terhubung.",
                    textAlign = TextAlign.Center,
                    color = TextLightGray
                )
            }
        }
        return
    }

    MainLayout(
        title = "Rekap Kehadiran",
        subtitle = "Data contoh · kasir demo",
        onBack = onBack
    ) { padding ->
        Column(
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxSize().verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(padding.calculateTopPadding() + 16.dp))
            
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = Color.White, shadowElevation = 2.dp) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {}) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = PrimaryTeal) }
                    Text("November 2026", modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = {}) { Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = PrimaryTeal) }
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AttendanceStatCard("18", "Hadir", Modifier.weight(1f))
                AttendanceStatCard("01", "Izin", Modifier.weight(1f))
                AttendanceStatCard("00", "Alpa", Modifier.weight(1f))
            }

            Spacer(Modifier.height(24.dp))

            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = Color.White, shadowElevation = 4.dp) {
                Column(Modifier.padding(24.dp)) {
                    Text("Riwayat Bulan Ini", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(20.dp))
                    listOf("23 Nov", "22 Nov", "21 Nov", "20 Nov", "19 Nov").forEachIndexed { index, date ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(date, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                            Text("08:00 - 16:00", modifier = Modifier.weight(2f), textAlign = TextAlign.Center, color = TextLightGray)
                            Surface(color = LabelSuccessBg, shape = CircleShape) {
                                Text("Hadir", modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = LabelSuccessText)
                            }
                        }
                        if (index < 4) HorizontalDivider(color = BackgroundLight)
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun AttendanceStatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = MaterialTheme.shapes.large, color = Color.White, shadowElevation = 4.dp) {
        Column(Modifier.padding(20.dp)) {
            Text(value, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold, color = PrimaryTeal)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextLightGray)
        }
    }
}

@Composable
fun InfoShiftScreen(
    cashierName: String,
    cashierId: String,
    boothLocation: String,
    shift: ShiftType,
    openingCash: Long,
    cashSales: Long,
    qrisSales: Long,
    transactionCount: Int,
    onBack: () -> Unit
) {
    MainLayout(
        title = "Operasional Hari Ini",
        subtitle = "Detail shift dan modal",
        onBack = onBack
    ) { padding ->
        Column(
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxSize().verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(padding.calculateTopPadding() + 16.dp))
            val shiftHours = if (shift == ShiftType.MORNING) "08.00–16.00" else "16.00–00.00"
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = Color.White, shadowElevation = 4.dp) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(color = LabelSuccessBg, shape = CircleShape) {
                        Text("KASIR AKTIF", modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), color = LabelSuccessText, style = MaterialTheme.typography.labelSmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Kasir harian", modifier = Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(shiftHours, color = PrimaryTeal, fontWeight = FontWeight.Bold)
                    }
                    Text("Dimulai ${if (shift == ShiftType.MORNING) "08.00" else "16.00"} · $boothLocation", color = TextLightGray, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ShiftMetricCard("Penjualan hari ini", formatRupiah(cashSales + qrisSales), Modifier.weight(1f))
                ShiftMetricCard("Transaksi berhasil", "$transactionCount transaksi", Modifier.weight(1f))
            }

            Spacer(Modifier.height(12.dp))
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = Color.White, shadowElevation = 3.dp) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    Text("Rincian kas", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    SummaryRowItem("Modal awal tunai", formatRupiah(openingCash))
                    SummaryRowItem("Penjualan tunai", formatRupiah(cashSales))
                    SummaryRowItem("Penjualan QRIS", formatRupiah(qrisSales))
                    HorizontalDivider(color = BackgroundLight)
                    SummaryRowItem("Tunai seharusnya", formatRupiah(openingCash + cashSales))
                }
            }

            Spacer(Modifier.height(12.dp))
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = Color.White) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(cashierName, fontWeight = FontWeight.Bold)
                    Text("ID: $cashierId · Kasir Android", color = TextLightGray, style = MaterialTheme.typography.bodySmall)
                    Text("ID kas harian tersedia di database saat koneksi aktif.", color = TextLightGray, style = MaterialTheme.typography.labelSmall)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ShiftMetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = MaterialTheme.shapes.large, color = Color.White, shadowElevation = 2.dp) {
        Column(Modifier.padding(14.dp)) {
            Text(label, color = TextLightGray, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            Text(value, color = PrimaryTeal, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ProfileScreen(
    cashierName: String,
    cashierId: String,
    profilePhotoPath: String?,
    boothLocation: String,
    canEditProfile: Boolean,
    profileMigrationRequired: Boolean,
    isUpdatingProfile: Boolean,
    onUpdateProfile: (
        String,
        Uri?,
        (Result<UpdatedUserProfile>) -> Unit
    ) -> Unit,
    onLogout: () -> Unit,
    onBreak: () -> Unit,
    onNavigate: (Destination) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var showProfileEditor by remember { mutableStateOf(false) }
    var editedName by remember { mutableStateOf(cashierName) }
    var selectedPhoto by remember { mutableStateOf<Uri?>(null) }
    var profileEditError by remember { mutableStateOf<String?>(null) }
    val profilePhotoUrl = remember(profilePhotoPath) {
        profilePhotoPath?.takeIf(String::isNotBlank)?.let { path ->
            val encodedPath = path.split('/').joinToString("/") { Uri.encode(it) }
            "${BuildConfig.SUPABASE_URL.trimEnd('/')}/storage/v1/object/public/profile-photos/$encodedPath"
        }
    }
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedPhoto = uri
            profileEditError = null
        }
    }
    val openProfileEditor = {
        editedName = cashierName
        selectedPhoto = null
        profileEditError = null
        showProfileEditor = true
    }

    MainLayout(
        title = "Profil Saya",
        subtitle = "Pengaturan akun dan sesi",
        onBack = onBack,
        bodyTopPadding = 88.dp
    ) { _ ->
        Column(
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxSize().verticalScroll(rememberScrollState())
        ) {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = Color.White, shadowElevation = 8.dp) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(64.dp)) {
                            Surface(
                                modifier = Modifier.size(56.dp).align(Alignment.TopStart),
                                shape = CircleShape,
                                color = LabelInfoBg
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (profilePhotoUrl != null) {
                                        AsyncImage(
                                            model = profilePhotoUrl,
                                            contentDescription = "Foto profil",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                                        )
                                    } else {
                                        Text(cashierName.take(1).uppercase(), color = PrimaryTeal, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            if (canEditProfile) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(PrimaryTeal)
                                        .clickable(enabled = !isUpdatingProfile, onClick = openProfileEditor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.CameraAlt,
                                        contentDescription = "Ubah foto profil",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(cashierName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                            Text("ID: $cashierId · $boothLocation", style = MaterialTheme.typography.bodySmall, color = TextLightGray)
                        }
                        Surface(color = LabelInfoBg, shape = CircleShape) {
                            Text("Kasir", modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), color = PrimaryTeal, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    HorizontalDivider(color = BackgroundLight)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, null, tint = PrimaryTeal)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Istirahat & salat", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text("Jeda operasional gerai", style = MaterialTheme.typography.bodySmall, color = TextLightGray)
                        }
                        Button(
                            onClick = onBreak,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                        ) {
                            Text("Istirahat")
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            if (profileMigrationRequired) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        "Fitur ubah profil belum aktif. Admin perlu menjalankan migration profil pengguna di Supabase.",
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                Spacer(Modifier.height(16.dp))
            }

            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = Color.White, shadowElevation = 4.dp) {
                Column {
                    ProfileMenuItem(Icons.Default.ReceiptLong, "Riwayat transaksi") { onNavigate(Destination.TRANSACTION_HISTORY) }
                    ProfileMenuItem(Icons.Default.BarChart, "Operasional hari ini") { onNavigate(Destination.SHIFT_INFO) }
                    ProfileMenuItem(Icons.Default.History, "Riwayat kas harian") { onNavigate(Destination.SHIFT_HISTORY) }
                    ProfileMenuItem(Icons.Default.EventAvailable, "Rekap kehadiran") { onNavigate(Destination.ATTENDANCE_RECAP) }
                    ProfileMenuItem(Icons.Default.Print, "Pengaturan printer") { onNavigate(Destination.PRINTER_SETTINGS) }
                    ProfileMenuItem(Icons.Default.Mosque, "Jadwal salat") { onNavigate(Destination.PRAYER_SCHEDULE) }
                    HorizontalDivider(Modifier.padding(horizontal = 24.dp), color = BackgroundLight)
                    ProfileMenuItem(Icons.Default.Logout, "Keluar Sesi Kasir", isError = true) { onLogout() }
                }
            }
            
            Spacer(Modifier.height(32.dp))
            Text("Suska Coffee POS v2.1.0\nBuild ID: 2026.11.24.01", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = TextLightGray, style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(48.dp))
        }
    }

    if (showProfileEditor) {
        AlertDialog(
            onDismissRequest = { if (!isUpdatingProfile) showProfileEditor = false },
            title = { Text("Ubah profil") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        modifier = Modifier.size(88.dp).align(Alignment.CenterHorizontally),
                        shape = CircleShape,
                        color = LabelInfoBg
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            val photoModel = selectedPhoto ?: profilePhotoUrl
                            if (photoModel != null) {
                                AsyncImage(
                                    model = photoModel,
                                    contentDescription = "Pratinjau foto profil",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            } else {
                                Text(
                                    editedName.take(1).uppercase(),
                                    color = PrimaryTeal,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { photoPicker.launch("image/*") },
                        enabled = !isUpdatingProfile,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Pilih foto dari galeri")
                    }
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { editedName = it.take(100) },
                        label = { Text("Nama tampilan") },
                        singleLine = true,
                        enabled = !isUpdatingProfile,
                        modifier = Modifier.fillMaxWidth()
                    )
                    profileEditError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isUpdatingProfile,
                    onClick = {
                        if (editedName.isBlank()) {
                            profileEditError = "Nama tampilan wajib diisi."
                        } else {
                            profileEditError = null
                            onUpdateProfile(editedName.trim(), selectedPhoto) { result ->
                                result.onSuccess { updatedProfile ->
                                    showProfileEditor = false
                                    selectedPhoto = null
                                    val message = updatedProfile.warning
                                        ?: "Profil berhasil diperbarui."
                                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                }.onFailure { exception ->
                                    profileEditError = exception.toUserMessage("Profil gagal diperbarui.")
                                }
                            }
                        }
                    }
                ) {
                    if (isUpdatingProfile) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Simpan")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showProfileEditor = false },
                    enabled = !isUpdatingProfile
                ) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun ProfileMenuItem(icon: ImageVector, label: String, isError: Boolean = false, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(color = if(isError) Color(0xFFFEF2F2) else LabelInfoBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(44.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = if(isError) Color.Red else PrimaryTeal, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(Modifier.width(20.dp))
        Text(label, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = if(isError) Color.Red else TextDeepBlue, style = MaterialTheme.typography.bodyLarge)
        Icon(Icons.Default.ChevronRight, null, tint = TextLightGray)
    }
}

@Composable
fun PrayerScheduleScreen(
    prayerTimes: PrayerResponse?,
    loadError: String?,
    reminderEnabled: Boolean,
    onReminderChange: (Boolean) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    val timings = prayerTimes?.data?.timings
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val times = timings?.let {
        listOf(
            "Subuh" to it.Fajr,
            "Dzuhur" to it.Dhuhr,
            "Ashar" to it.Asr,
            "Maghrib" to it.Maghrib,
            "Isya" to it.Isha
        ).map { (name, value) -> name to value.substringBefore(" ").take(5) }
    } ?: emptyList()
    val parsedTimes = times.mapNotNull { (name, time) ->
        val parsedTime = try {
            LocalTime.parse(time, timeFormatter)
        } catch (_: DateTimeParseException) {
            null
        }
        parsedTime?.let { name to it }
    }
    val now = LocalTime.now(ZoneId.of("Asia/Jakarta"))
    val nextPrayer = parsedTimes.firstOrNull { !it.second.isBefore(now) } ?: parsedTimes.firstOrNull()
    val nextPrayerMinutes = nextPrayer?.let { (name, time) ->
        val difference = Duration.between(now, time)
        name to (if (difference.isNegative) difference.plusDays(1) else difference).toMinutes()
    }

    MainLayout(
        title = "Jadwal Salat",
        subtitle = "Pekanbaru · WIB (UTC+7)",
        onBack = onBack
    ) { padding ->
        Column(
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxSize().verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(padding.calculateTopPadding() + 16.dp))
            if (prayerTimes == null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = Color.White
                ) {
                    Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (loadError == null) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(12.dp))
                            Text("Memuat jadwal salat Pekanbaru…", color = TextLightGray)
                        } else {
                            Column {
                                Text(loadError, color = MaterialTheme.colorScheme.error)
                                TextButton(onClick = onRetry) { Text("Coba lagi") }
                            }
                        }
                    }
                }
            } else {
                Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = Color.White) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, null, tint = PrimaryTeal)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Pekanbaru, Riau", fontWeight = FontWeight.Bold)
                            Text(prayerTimes.data.date.readable, color = TextLightGray, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = PrimaryTeal) {
                    Row(
                        modifier = Modifier.background(MainGradient).padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Salat berikutnya", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                            Text(nextPrayer?.first ?: "Selesai", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Text(
                                nextPrayerMinutes?.let { "${it.second / 60} jam ${it.second % 60} menit lagi" } ?: "Jadwal hari ini selesai",
                                color = Color.White.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(
                            nextPrayer?.second?.format(timeFormatter) ?: "--:--",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (parsedTimes.size != times.size) {
                    Text(
                        "Sebagian waktu salat tidak dapat dibaca.",
                        modifier = Modifier.padding(top = 8.dp),
                        color = WarningText,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(Modifier.height(14.dp))
                Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = CardWhite, shadowElevation = 3.dp) {
                    Column(Modifier.padding(8.dp)) {
                        times.forEachIndexed { index, (name, time) ->
                            val isNext = name == nextPrayer?.first
                            Row(
                                modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)
                                    .background(if (isNext) LabelDemoBg else Color.Transparent)
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(name, fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium, color = if (isNext) PrimaryTeal else TextDeepBlue)
                                Text(time, fontWeight = FontWeight.Bold, color = if (isNext) PrimaryTeal else TextDeepBlue)
                            }
                            if (index < times.size - 1) HorizontalDivider(color = BackgroundLight)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = CardWhite) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Pengingat 5 menit sebelum", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text("Aktif saat aplikasi terbuka", color = TextLightGray, style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = reminderEnabled, onCheckedChange = onReminderChange)
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
internal fun PhysicalCashCountScreen(
    expectedCash: Long,
    isSubmitting: Boolean,
    onConfirm: (List<CashDenominationDto>) -> Unit,
    onBack: () -> Unit
) {
    val denominations = listOf(100000L, 50000L, 20000L, 10000L, 5000L, 2000L, 1000L, 500L, 200L, 100L)
    val counts = remember { mutableStateOf(denominations.associateWith { "0" }) }
    val total = denominations.sumOf { (counts.value[it]?.toLongOrNull() ?: 0L) * it }
    val count = denominations.sumOf { counts.value[it]?.toIntOrNull() ?: 0 }

    MainLayout(
        title = "Hitung Uang Fisik",
        subtitle = "Tutup kas · hitung lembar dan koin",
        onBack = onBack,
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 24.dp, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
                Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp).navigationBarsPadding()) {
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total uang fisik", style = MaterialTheme.typography.bodySmall, color = TextLightGray)
                            Text("$count lembar/keping", style = MaterialTheme.typography.labelSmall, color = TextLightGray)
                        }
                        Text(formatRupiah(total), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = PrimaryTeal)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Seharusnya ${formatRupiah(expectedCash)}", style = MaterialTheme.typography.bodySmall, color = TextLightGray)
                            Text(
                                "Selisih ${formatRupiah(total - expectedCash)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (total == expectedCash) LabelSuccessText else WarningText
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onConfirm(denominations.map { denomination ->
                                CashDenominationDto(
                                    denominationRupiah = denomination,
                                    quantity = counts.value[denomination]?.toIntOrNull() ?: 0
                                )
                            })
                        },
                        enabled = !isSubmitting,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("Gunakan hasil hitungan", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
        Text(
            "Masukkan jumlah lembar atau keping tiap pecahan.",
            modifier = Modifier.padding(horizontal = 20.dp),
            color = TextLightGray,
            style = MaterialTheme.typography.bodySmall
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(denominations) { denom ->
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = Color.White,
                    border = BorderStroke(1.dp, BackgroundLight),
                    shadowElevation = 2.dp
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(formatRupiah(denom), fontWeight = FontWeight.Bold, color = TextDeepBlue, style = MaterialTheme.typography.bodyMedium)
                        OutlinedTextField(
                            value = counts.value[denom] ?: "",
                            onValueChange = { if(it.all(Char::isDigit)) counts.value = counts.value.toMutableMap().apply { put(denom, it) } },
                            placeholder = { Text("0", color = TextLightGray) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused && counts.value[denom] == "0") {
                                        counts.value = counts.value.toMutableMap().apply { put(denom, "") }
                                    }
                                },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            "= ${formatRupiah(denom * (counts.value[denom]?.toLongOrNull() ?: 0L))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryTeal
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
fun RiwayatShiftScreen(isDemoMode: Boolean, onBack: () -> Unit) {
    if (!isDemoMode) {
        MainLayout(
            title = "Riwayat kas harian",
            subtitle = "Arsip kas belum terhubung",
            onBack = onBack
        ) { _ ->
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    "Riwayat kas sebelumnya belum tersedia. Closing shift aktif tetap tersimpan di database.",
                    textAlign = TextAlign.Center,
                    color = TextLightGray
                )
            }
        }
        return
    }

    MainLayout(
        title = "Riwayat Kas Harian",
        subtitle = "Data contoh · arsip penutupan",
        onBack = onBack
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxSize(),
            contentPadding = PaddingValues(top = padding.calculateTopPadding() + 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(8) { index ->
                Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = Color.White, shadowElevation = 4.dp) {
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = LabelInfoBg, shape = RoundedCornerShape(8.dp)) {
                                Text("SHIFT PAGI", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = PrimaryTeal, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(12.dp))
                            Text("${23-index} Nov 2026", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                            Surface(color = LabelSuccessBg, shape = CircleShape) {
                                Text("Sesuai", modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = LabelSuccessText)
                            }
                        }
                        Row(verticalAlignment = Alignment.Bottom) {
                            Column(Modifier.weight(1f)) {
                                Text("Penjualan Bersih", style = MaterialTheme.typography.bodySmall, color = TextLightGray)
                                Text(formatRupiah(580000L - index * 25000), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = PrimaryTeal)
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = PrimaryTeal, modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrinterSettingsScreen(onBack: () -> Unit) {
    var autoPrint by remember { mutableStateOf(false) }
    var showLogo by remember { mutableStateOf(true) }
    var printNote by remember { mutableStateOf(true) }
    var useWidePaper by remember { mutableStateOf(false) }

    MainLayout(
        title = "Pengaturan Printer",
        subtitle = "Cetak struk dari perangkat kasir",
        onBack = onBack
    ) { padding ->
        Column(
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(Modifier.height(padding.calculateTopPadding() + 24.dp))
            
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = Color.White, shadowElevation = 6.dp) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(modifier = Modifier.size(72.dp), shape = MaterialTheme.shapes.large, color = LabelInfoBg) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Print, null, tint = PrimaryTeal, modifier = Modifier.size(36.dp)) }
                        }
                        Spacer(Modifier.width(20.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Belum ada printer", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Bluetooth, null, tint = PrimaryTeal, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Bluetooth · belum terhubung", style = MaterialTheme.typography.bodySmall, color = TextLightGray)
                            }
                        }
                        Surface(color = LabelDemoBg, shape = CircleShape) {
                            Text("DEMO", modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = LabelDemoText, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("Integrasi printer Bluetooth belum tersedia pada build ini.", style = MaterialTheme.typography.bodyMedium, color = TextLightGray)
                }
            }

            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = Color.White, shadowElevation = 4.dp) {
                Column(Modifier.padding(28.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                    Text("Preferensi Cetak", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    
                    ToggleRow("Cetak struk otomatis", autoPrint) { autoPrint = it }
                    ToggleRow("Tampilkan logo Suska Coffee", showLogo) { showLogo = it }
                    ToggleRow("Cetak catatan pesanan", printNote) { printNote = it }
                    ToggleRow("Gunakan kertas 80mm", useWidePaper) { useWidePaper = it }
                }
            }

            Button(
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth().height(64.dp).clip(MaterialTheme.shapes.large).background(MainGradient),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Cetak percobaan setelah printer terhubung", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(12.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.height(48.dp))
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedTrackColor = PrimaryTeal))
    }
}

@Composable
private fun SummaryRowItem(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = TextLightGray)
        Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
    }
}
