package id.co.suskacoffee.kopikas.presentation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Location
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.qualifiers.ApplicationContext
import id.co.suskacoffee.kopikas.data.remote.AuthSessionStore
import id.co.suskacoffee.kopikas.data.location.DriverLocationTracker
import id.co.suskacoffee.kopikas.data.remote.api.DriverLocationApi
import id.co.suskacoffee.kopikas.data.remote.api.MaterialApi
import id.co.suskacoffee.kopikas.data.remote.api.ProfileStorageApi
import id.co.suskacoffee.kopikas.data.remote.dto.CreateDamagedItemReportDto
import dagger.hilt.android.lifecycle.HiltViewModel
import id.co.suskacoffee.kopikas.data.remote.dto.CreateRestockRequestDto
import id.co.suskacoffee.kopikas.data.remote.dto.CreateInventoryItemRequestDto
import id.co.suskacoffee.kopikas.data.remote.dto.DriverLocationTrackingDto
import id.co.suskacoffee.kopikas.data.remote.dto.DriverLocationUpsertDto
import id.co.suskacoffee.kopikas.data.remote.dto.InventoryItemRequestDto
import id.co.suskacoffee.kopikas.data.remote.dto.MaterialStockDto
import id.co.suskacoffee.kopikas.data.remote.dto.DamagedItemReportDto
import id.co.suskacoffee.kopikas.data.remote.dto.DamagedItemMonthlyTotal
import id.co.suskacoffee.kopikas.data.remote.dto.RestockRequestDto
import id.co.suskacoffee.kopikas.data.remote.dto.UpdateOwnProfileRequest
import id.co.suskacoffee.kopikas.data.remote.api.PrayerResponse
import id.co.suskacoffee.kopikas.data.remote.api.PosApi
import id.co.suskacoffee.kopikas.data.remote.api.QrisApi
import id.co.suskacoffee.kopikas.data.remote.dto.CreateOrderItemRequest
import id.co.suskacoffee.kopikas.data.remote.dto.CreateOrderRequest
import id.co.suskacoffee.kopikas.data.remote.dto.CashClosingDto
import id.co.suskacoffee.kopikas.data.remote.dto.CashClosingSummaryDto
import id.co.suskacoffee.kopikas.data.remote.dto.CashDenominationDto
import id.co.suskacoffee.kopikas.data.remote.dto.OrderDto
import id.co.suskacoffee.kopikas.data.remote.dto.ProductDto
import id.co.suskacoffee.kopikas.data.remote.dto.CreateQrisRequest
import id.co.suskacoffee.kopikas.data.remote.dto.QrisStatusRequest
import id.co.suskacoffee.kopikas.data.remote.dto.QrisStatusResponse
import id.co.suskacoffee.kopikas.data.remote.dto.QrisTransactionResponse
import id.co.suskacoffee.kopikas.data.remote.dto.WeeklyBestSellerDto
import id.co.suskacoffee.kopikas.domain.model.PaymentMethod
import id.co.suskacoffee.kopikas.domain.model.UpdatedUserProfile
import id.co.suskacoffee.kopikas.domain.repository.CashClosingRepository
import id.co.suskacoffee.kopikas.domain.repository.OrderRepository
import id.co.suskacoffee.kopikas.domain.repository.ProductRepository
import id.co.suskacoffee.kopikas.domain.repository.PrayerRepository
import id.co.suskacoffee.kopikas.presentation.utils.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.UUID
import kotlin.coroutines.coroutineContext
import javax.inject.Inject

private val TRACKED_LOCATION_ROLES = setOf("driver", "kasir", "barista")
private val REPORT_TIME_ZONE = ZoneId.of("Asia/Jakarta")
private const val DAMAGED_REPORT_PAGE_SIZE = 1000
private const val MAX_PROFILE_SOURCE_BYTES = 20 * 1024 * 1024
private const val MAX_PROFILE_UPLOAD_BYTES = 5 * 1024 * 1024
private const val MAX_PROFILE_IMAGE_DIMENSION = 1280
private const val LOCATION_WORK_STATUS_ACTIVE = "active"
private const val LOCATION_WORK_STATUS_BREAK = "break"
private const val LOCATION_WORK_STATUS_OFFLINE = "offline"

@HiltViewModel
class MainViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val orderRepository: OrderRepository,
    private val cashClosingRepository: CashClosingRepository,
    private val prayerRepository: PrayerRepository,
    private val qrisApi: QrisApi,
    private val posApi: PosApi,
    private val materialApi: MaterialApi,
    private val profileStorageApi: ProfileStorageApi,
    private val authSessionStore: AuthSessionStore,
    private val driverLocationApi: DriverLocationApi,
    private val driverLocationTracker: DriverLocationTracker,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val _products = MutableStateFlow<List<ProductDto>>(emptyList())
    val products = _products.asStateFlow()

    private val _isLoadingProducts = MutableStateFlow(false)
    val isLoadingProducts = _isLoadingProducts.asStateFlow()

    private val _productError = MutableStateFlow<String?>(null)
    val productError = _productError.asStateFlow()

    private val _materialStocks = MutableStateFlow<List<MaterialStockDto>>(emptyList())
    val materialStocks = _materialStocks.asStateFlow()

    private val _restockRequests = MutableStateFlow<List<RestockRequestDto>>(emptyList())
    val restockRequests = _restockRequests.asStateFlow()

    private val _damagedItemReports = MutableStateFlow<List<DamagedItemReportDto>>(emptyList())
    val damagedItemReports = _damagedItemReports.asStateFlow()

    private val _damagedItemReportPeriodTotals =
        MutableStateFlow<List<DamagedItemMonthlyTotal>?>(null)
    val damagedItemReportPeriodTotals = _damagedItemReportPeriodTotals.asStateFlow()

    private val _inventoryItemRequests = MutableStateFlow<List<InventoryItemRequestDto>>(emptyList())
    val inventoryItemRequests = _inventoryItemRequests.asStateFlow()

    private val _canRequestRestock = MutableStateFlow(false)
    val canRequestRestock = _canRequestRestock.asStateFlow()

    private val _canRequestNewMaterial = MutableStateFlow(false)
    val canRequestNewMaterial = _canRequestNewMaterial.asStateFlow()

    private val _canTrackLocation = MutableStateFlow(false)
    val canTrackLocation = _canTrackLocation.asStateFlow()

    private val _isLocationTracking = MutableStateFlow(false)
    val isLocationTracking = _isLocationTracking.asStateFlow()

    private val _isStartingLocationTracking = MutableStateFlow(false)
    val isStartingLocationTracking = _isStartingLocationTracking.asStateFlow()

    private val _locationTrackingError = MutableStateFlow<String?>(null)
    val locationTrackingError = _locationTrackingError.asStateFlow()

    private var locationTrackingRequested = false
    private var locationWorkStatus = LOCATION_WORK_STATUS_OFFLINE
    private var locationTrackingGeneration = 0
    private var locationUploadJob: Job? = null
    private var trackingStateJob: Job? = null
    private val locationWriteMutex = Mutex()

    private val _isLoadingMaterials = MutableStateFlow(false)
    val isLoadingMaterials = _isLoadingMaterials.asStateFlow()

    private val _materialError = MutableStateFlow<String?>(null)
    val materialError = _materialError.asStateFlow()

    private val _isSubmittingRestock = MutableStateFlow(false)
    val isSubmittingRestock = _isSubmittingRestock.asStateFlow()

    private val _isSubmittingDamagedReport = MutableStateFlow(false)
    val isSubmittingDamagedReport = _isSubmittingDamagedReport.asStateFlow()

    private val _isSubmittingNewMaterial = MutableStateFlow(false)
    val isSubmittingNewMaterial = _isSubmittingNewMaterial.asStateFlow()

    private val _isUpdatingProfile = MutableStateFlow(false)
    val isUpdatingProfile = _isUpdatingProfile.asStateFlow()

    private val _restockMessage = MutableStateFlow<String?>(null)
    val restockMessage = _restockMessage.asStateFlow()

    private val _orderResult = MutableStateFlow<Result<OrderDto>?>(null)
    val orderResult = _orderResult.asStateFlow()

    private val _isSubmittingOrder = MutableStateFlow(false)
    val isSubmittingOrder = _isSubmittingOrder.asStateFlow()

    private val _closingSummary = MutableStateFlow<CashClosingSummaryDto?>(null)
    val closingSummary = _closingSummary.asStateFlow()

    private val _closingError = MutableStateFlow<String?>(null)
    val closingError = _closingError.asStateFlow()

    private val _isLoadingClosingSummary = MutableStateFlow(false)
    val isLoadingClosingSummary = _isLoadingClosingSummary.asStateFlow()

    private val _isClosingShift = MutableStateFlow(false)
    val isClosingShift = _isClosingShift.asStateFlow()

    private val _closingResult = MutableStateFlow<Result<CashClosingDto>?>(null)
    val closingResult = _closingResult.asStateFlow()

    private val _prayerTimes = MutableStateFlow<PrayerResponse?>(null)
    val prayerTimes = _prayerTimes.asStateFlow()

    private val _prayerError = MutableStateFlow<String?>(null)
    val prayerError = _prayerError.asStateFlow()

    private val _qrisTransaction = MutableStateFlow<QrisTransactionResponse?>(null)
    val qrisTransaction = _qrisTransaction.asStateFlow()

    private val _qrisStatus = MutableStateFlow<QrisStatusResponse?>(null)
    val qrisStatus = _qrisStatus.asStateFlow()

    private val _qrisError = MutableStateFlow<String?>(null)
    val qrisError = _qrisError.asStateFlow()

    private val _isCreatingQris = MutableStateFlow(false)
    val isCreatingQris = _isCreatingQris.asStateFlow()

    private val _weeklyBestSeller = MutableStateFlow<List<WeeklyBestSellerDto>>(emptyList())
    val weeklyBestSeller = _weeklyBestSeller.asStateFlow()

    private val _isLoadingWeeklyBestSeller = MutableStateFlow(false)
    val isLoadingWeeklyBestSeller = _isLoadingWeeklyBestSeller.asStateFlow()

    private val _weeklyBestSellerError = MutableStateFlow<String?>(null)
    val weeklyBestSellerError = _weeklyBestSellerError.asStateFlow()

    fun loadWeeklyBestSeller() {
        viewModelScope.launch {
            _isLoadingWeeklyBestSeller.value = true
            _weeklyBestSellerError.value = null
            _weeklyBestSeller.value = emptyList()
            try {
                _weeklyBestSeller.value = posApi.getWeeklyBestSeller().take(6)
            } catch (exception: Exception) {
                _weeklyBestSellerError.value =
                    exception.toUserMessage("Best Seller minggu ini gagal dimuat.")
            } finally {
                _isLoadingWeeklyBestSeller.value = false
            }
        }
    }

    fun createQris(grossAmount: Long, receiptNumber: String) {
        viewModelScope.launch {
            _isCreatingQris.value = true
            _qrisError.value = null
            _qrisTransaction.value = null
            _qrisStatus.value = null
            try {
                val transaction = qrisApi.createQris(CreateQrisRequest(grossAmount, receiptNumber))
                _qrisTransaction.value = transaction
                pollQrisStatus(transaction.orderId)
            } catch (exception: Exception) {
                _qrisError.value = exception.toUserMessage("Gagal membuat pembayaran QRIS.")
            } finally {
                _isCreatingQris.value = false
            }
        }
    }

    private suspend fun pollQrisStatus(orderId: String) {
        repeat(120) {
            if (!coroutineContext.isActive) return
            try {
                val status = qrisApi.getStatus(QrisStatusRequest(orderId))
                _qrisStatus.value = status
                if (status.paid || status.status in listOf("deny", "cancel", "expire", "failure")) return
            } catch (exception: Exception) {
                _qrisError.value = exception.toUserMessage("Status pembayaran QRIS gagal diperiksa.")
            }
            delay(3000)
        }
    }

    fun clearQris() {
        _qrisTransaction.value = null
        _qrisStatus.value = null
        _qrisError.value = null
    }

    fun loadProducts() {
        val role = authSessionStore.current()?.role?.trim()?.lowercase()
        _canTrackLocation.value = role != null && role in TRACKED_LOCATION_ROLES
        viewModelScope.launch {
            _isLoadingProducts.value = true
            _productError.value = null
            _products.value = emptyList()
            productRepository.getProducts()
                .onSuccess { _products.value = it }
                .onFailure { _productError.value = it.toUserMessage("Produk gagal dimuat.") }
            _isLoadingProducts.value = false
        }
    }

    fun startLocationTracking() {
        val session = authSessionStore.current()
        if (session == null) {
            _locationTrackingError.value = "Sesi login berakhir. Silakan masuk kembali."
            return
        }
        if (session.role.trim().lowercase() !in TRACKED_LOCATION_ROLES) {
            _locationTrackingError.value = "Akun ini tidak diizinkan membagikan lokasi."
            return
        }

        if (locationWorkStatus != LOCATION_WORK_STATUS_ACTIVE) {
            locationWorkStatus = LOCATION_WORK_STATUS_ACTIVE
            publishTrackingStatus(
                trackingActive = false,
                workStatus = LOCATION_WORK_STATUS_ACTIVE
            )
        }
        locationTrackingRequested = true
        startLocationUpdates(session.userId)
    }

    fun stopLocationTracking(onFinished: (() -> Unit)? = null) {
        val session = authSessionStore.current()
        val canUpdateServerStatus =
            session != null && session.role.trim().lowercase() in TRACKED_LOCATION_ROLES
        locationTrackingRequested = false
        locationWorkStatus = LOCATION_WORK_STATUS_OFFLINE
        stopLocationUpdates(
            onFinished = onFinished,
            updateServerStatus = canUpdateServerStatus,
            workStatus = LOCATION_WORK_STATUS_OFFLINE
        )
    }

    fun startBreak() {
        locationTrackingRequested = false
        locationWorkStatus = LOCATION_WORK_STATUS_BREAK
        stopLocationUpdates(
            updateServerStatus = true,
            workStatus = LOCATION_WORK_STATUS_BREAK
        )
    }

    fun finishBreak() {
        if (locationWorkStatus != LOCATION_WORK_STATUS_BREAK) return
        locationWorkStatus = LOCATION_WORK_STATUS_ACTIVE
        publishTrackingStatus(
            trackingActive = false,
            workStatus = LOCATION_WORK_STATUS_ACTIVE
        )
    }

    fun onAppBackgrounded() {
        if (!locationTrackingRequested) return
        stopLocationUpdates()
    }

    fun onAppForegrounded() {
        if (!locationTrackingRequested ||
            locationWorkStatus != LOCATION_WORK_STATUS_ACTIVE
        ) return
        val session = authSessionStore.current() ?: return
        startLocationUpdates(session.userId)
    }

    fun reportLocationPermissionDenied() {
        _locationTrackingError.value =
            "Izin lokasi belum diberikan. Izinkan akses lokasi agar admin dapat melihat posisi."
    }

    private fun startLocationUpdates(userId: String) {
        if (_isLocationTracking.value || _isStartingLocationTracking.value) return

        val generation = ++locationTrackingGeneration
        _isStartingLocationTracking.value = true
        _locationTrackingError.value = null
        val pendingStatusUpdate = trackingStateJob
        viewModelScope.launch {
            pendingStatusUpdate?.join()
            if (generation != locationTrackingGeneration || !locationTrackingRequested) {
                return@launch
            }

            try {
                driverLocationTracker.start(
                    onLocation = { location ->
                        if (generation == locationTrackingGeneration &&
                            locationTrackingRequested
                        ) {
                            uploadDriverLocation(userId, generation, location)
                        }
                    },
                    onStarted = {
                        if (generation == locationTrackingGeneration &&
                            locationTrackingRequested
                        ) {
                            _isStartingLocationTracking.value = false
                            _isLocationTracking.value = true
                        }
                    },
                    onFailure = { exception ->
                        if (generation == locationTrackingGeneration) {
                            locationTrackingRequested = false
                            _isStartingLocationTracking.value = false
                            _isLocationTracking.value = false
                            _locationTrackingError.value =
                                exception.message ?: "GPS gagal diaktifkan."
                        }
                    }
                )
            } catch (exception: Exception) {
                if (generation == locationTrackingGeneration) {
                    locationTrackingRequested = false
                    _isStartingLocationTracking.value = false
                    _locationTrackingError.value =
                        exception.message ?: "GPS gagal diaktifkan."
                }
            }
        }
    }

    private fun uploadDriverLocation(
        userId: String,
        generation: Int,
        location: Location
    ) {
        locationUploadJob?.cancel()
        locationUploadJob = viewModelScope.launch {
            try {
                locationWriteMutex.withLock {
                    val response = driverLocationApi.upsertLocation(
                        DriverLocationUpsertDto(
                            driverId = userId,
                            latitude = location.latitude,
                            longitude = location.longitude,
                            accuracyMeters = location.accuracy,
                            workStatus = locationWorkStatus
                        )
                    )
                    if (!response.isSuccessful) {
                        val detail = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
                        error(
                            "Supabase menolak pembaruan lokasi (HTTP ${response.code()})." +
                                (detail?.let { " $it" } ?: "")
                        )
                    }
                }
                if (generation == locationTrackingGeneration &&
                    locationTrackingRequested
                ) {
                    _locationTrackingError.value = null
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (generation == locationTrackingGeneration) {
                    _locationTrackingError.value =
                        exception.message ?: "Lokasi gagal dikirim ke server."
                }
            }
        }
    }

    private fun stopLocationUpdates(
        onFinished: (() -> Unit)? = null,
        updateServerStatus: Boolean = true,
        workStatus: String = locationWorkStatus
    ) {
        val userId = authSessionStore.current()?.userId
        locationWorkStatus = workStatus
        locationTrackingGeneration++
        locationUploadJob?.cancel()
        locationUploadJob = null
        _isStartingLocationTracking.value = false
        _isLocationTracking.value = false
        driverLocationTracker.stop { exception ->
            _locationTrackingError.value =
                exception.message ?: "GPS gagal dihentikan di perangkat."
        }

        if (!updateServerStatus || userId == null) {
            onFinished?.invoke()
            return
        }

        publishTrackingStatus(
            trackingActive = false,
            workStatus = workStatus,
            onFinished = onFinished
        )
    }

    private fun publishTrackingStatus(
        trackingActive: Boolean,
        workStatus: String,
        onFinished: (() -> Unit)? = null
    ) {
        val session = authSessionStore.current()
        if (session == null ||
            session.role.trim().lowercase() !in TRACKED_LOCATION_ROLES
        ) {
            onFinished?.invoke()
            return
        }
        val userId = session.userId

        trackingStateJob = viewModelScope.launch {
            try {
                locationWriteMutex.withLock {
                    val response = driverLocationApi.setTrackingActive(
                        driverIdFilter = "eq.$userId",
                        tracking = DriverLocationTrackingDto(
                            trackingActive = trackingActive,
                            workStatus = workStatus
                        )
                    )
                    if (!response.isSuccessful) {
                        val detail = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
                        error(
                            "Supabase gagal memperbarui status lokasi (HTTP ${response.code()})." +
                                (detail?.let { " $it" } ?: "")
                        )
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _locationTrackingError.value =
                    exception.message ?: "Status pemantauan gagal diperbarui."
            } finally {
                onFinished?.invoke()
            }
        }
    }

    fun loadMaterialStock() {
        viewModelScope.launch {
            _isLoadingMaterials.value = true
            _materialError.value = null
            try {
                val session = authSessionStore.current()
                    ?: error("Sesi login berakhir. Silakan masuk kembali.")
                val role = session.role.trim().lowercase()
                val isDriver = role == "driver"
                _canRequestRestock.value = isDriver
                _canRequestNewMaterial.value = role in setOf("driver", "kasir", "barista")
                val inventory = materialApi.getInventoryMaterials()
                val driverInventory = if (isDriver) {
                    materialApi.getDriverMaterialInventory("eq.${session.userId}")
                        .associate { it.materialId to it.quantity }
                } else {
                    emptyMap()
                }
                _materialStocks.value = inventory
                    .map { item ->
                        MaterialStockDto(
                            id = item.id,
                            name = item.name,
                            unit = item.unit,
                            quantity = if (isDriver) {
                                driverInventory[item.id] ?: 0.0
                            } else {
                                item.warehouseStock
                            },
                            minimumStock = item.minimumStock,
                            warehouseStock = item.warehouseStock,
                            imageUrl = item.imageUrl
                        )
                    }
            } catch (exception: Exception) {
                _materialError.value =
                    exception.toUserMessage("Data stok bahan gagal dimuat.")
                _materialStocks.value = emptyList()
                _isLoadingMaterials.value = false
                return@launch
            }

            val userId = authSessionStore.current()?.userId
            if (userId == null) {
                _materialError.value = "Sesi login berakhir. Silakan masuk kembali."
                _isLoadingMaterials.value = false
                return@launch
            }
            val requestErrors = mutableListOf<String>()
            try {
                _restockRequests.value = materialApi.getRestockRequests("eq.$userId")
            } catch (exception: Exception) {
                _restockRequests.value = emptyList()
                val message = exception.toUserMessage("Riwayat restok gagal dimuat.")
                requestErrors += if (
                    message.contains("public.restock_requests", ignoreCase = true) ||
                    message.contains("schema cache", ignoreCase = true)
                ) {
                    "Tabel restok belum tersedia di Supabase. Terapkan migrasi 20261202030000_repair_stock_requests.sql."
                } else {
                    message
                }
            }
            try {
                _damagedItemReports.value =
                    materialApi.getDamagedItemReports("eq.$userId")
            } catch (exception: Exception) {
                _damagedItemReports.value = emptyList()
                requestErrors += exception.toUserMessage("Laporan barang rusak gagal dimuat.")
            }
            try {
                _damagedItemReportPeriodTotals.value = loadDamagedItemReportPeriodTotals(userId)
            } catch (exception: Exception) {
                _damagedItemReportPeriodTotals.value = null
                requestErrors += exception.toUserMessage("Total laporan barang rusak gagal dimuat.")
            }
            try {
                _inventoryItemRequests.value =
                    materialApi.getInventoryItemRequests("eq.$userId")
            } catch (exception: Exception) {
                _inventoryItemRequests.value = emptyList()
                requestErrors += exception.toUserMessage("Riwayat pengajuan bahan gagal dimuat.")
            } finally {
                _materialError.value = requestErrors.distinct().takeIf { it.isNotEmpty() }?.joinToString("\n")
                _isLoadingMaterials.value = false
            }
        }
    }

    fun submitRestockRequest(
        materialId: String,
        remainingStock: Double,
        requestedQuantity: Double,
        note: String
    ) {
        if (_isSubmittingRestock.value) return
        if (!remainingStock.isFinite() || remainingStock < 0 ||
            !requestedQuantity.isFinite() || requestedQuantity <= 0
        ) {
            _materialError.value = "Periksa kembali jumlah stok dan jumlah restok."
            return
        }

        viewModelScope.launch {
            _isSubmittingRestock.value = true
            _materialError.value = null
            _restockMessage.value = null
            try {
                try {
                    materialApi.createRestockRequest(
                        CreateRestockRequestDto(
                            materialId = materialId,
                            reportedRemaining = remainingStock,
                            requestedQuantity = requestedQuantity,
                            damagedQuantity = 0.0,
                            note = note.trim().ifEmpty { null }
                        )
                    )
                } catch (exception: Exception) {
                    _materialError.value =
                        exception.toUserMessage("Permintaan restok gagal dikirim.")
                    return@launch
                }

                _restockMessage.value = "Permintaan restok berhasil diajukan."
                val session = authSessionStore.current()
                if (session == null) {
                    _materialError.value = "Permintaan terkirim, tetapi sesi login berakhir."
                    return@launch
                }
                try {
                    _restockRequests.value =
                        materialApi.getRestockRequests("eq.${session.userId}")
                } catch (exception: Exception) {
                    _materialError.value = exception.toUserMessage(
                        "Permintaan terkirim, tetapi riwayat belum berhasil dimuat ulang."
                    )
                }
            } finally {
                _isSubmittingRestock.value = false
            }
        }
    }

    fun submitDamagedItemReport(
        materialId: String,
        damagedQuantity: Double,
        note: String
    ) {
        if (_isSubmittingDamagedReport.value) return
        if (!damagedQuantity.isFinite() || damagedQuantity <= 0) {
            _materialError.value = "Jumlah barang rusak harus lebih dari 0."
            return
        }

        viewModelScope.launch {
            _isSubmittingDamagedReport.value = true
            _materialError.value = null
            _restockMessage.value = null
            try {
                materialApi.createDamagedItemReport(
                    CreateDamagedItemReportDto(
                        materialId = materialId,
                        damagedQuantity = damagedQuantity,
                        note = note.trim().ifEmpty { null }
                    )
                )
                _restockMessage.value = "Laporan barang rusak berhasil dikirim."
                val userId = authSessionStore.current()?.userId
                    ?: error("Sesi login berakhir setelah laporan tersimpan.")
                _damagedItemReports.value =
                    materialApi.getDamagedItemReports("eq.$userId")
                _damagedItemReportPeriodTotals.value = loadDamagedItemReportPeriodTotals(userId)
            } catch (exception: Exception) {
                _materialError.value =
                    exception.toUserMessage("Laporan barang rusak gagal dikirim.")
            } finally {
                _isSubmittingDamagedReport.value = false
            }
        }
    }

    fun updateOwnProfile(
        displayName: String,
        photoUri: Uri?,
        currentPhotoPath: String?,
        onComplete: (Result<UpdatedUserProfile>) -> Unit
    ) {
        val cleanedName = displayName.trim()
        if (cleanedName.isEmpty() || cleanedName.length > 100) {
            onComplete(Result.failure(IllegalArgumentException("Nama harus diisi (maksimal 100 karakter).")))
            return
        }
        if (_isUpdatingProfile.value) return

        viewModelScope.launch {
            _isUpdatingProfile.value = true
            var uploadedPath: String? = null
            var profileSaved = false
            var result: Result<UpdatedUserProfile>? = null
            try {
                val session = authSessionStore.current()
                    ?: error("Sesi login berakhir. Silakan masuk kembali.")
                if (photoUri != null) {
                    val imageBytes = withContext(Dispatchers.IO) {
                        compressProfilePhoto(photoUri)
                    }
                    val objectPath = "${session.userId}/avatar_${UUID.randomUUID()}.jpg"
                    val response = profileStorageApi.uploadProfilePhoto(
                        objectPath = objectPath,
                        contentType = "image/jpeg",
                        image = imageBytes.toRequestBody("image/jpeg".toMediaType())
                    )
                    if (!response.isSuccessful) {
                        val detail = response.errorBody()?.string()?.takeIf(String::isNotBlank)
                        error(
                            "Foto profil gagal diunggah (HTTP ${response.code()})." +
                                (detail?.let { " $it" } ?: "")
                        )
                    }
                    uploadedPath = objectPath
                }

                val response = posApi.updateOwnProfile(
                    UpdateOwnProfileRequest(
                        displayName = cleanedName,
                        photoPath = uploadedPath
                    )
                )
                if (!response.isSuccessful) {
                    val detail = response.errorBody()?.string()?.takeIf(String::isNotBlank)
                    error(
                        "Profil gagal disimpan (HTTP ${response.code()})." +
                            (detail?.let { " $it" } ?: "")
                    )
                }
                val updatedProfile = response.body()?.singleOrNull()
                    ?: error("Server tidak mengembalikan profil yang telah diperbarui.")
                profileSaved = true
                val cleanupWarning = currentPhotoPath
                    ?.takeIf { it != updatedProfile.photoPath }
                    ?.let { deleteProfilePhoto(it) }
                result = Result.success(
                    UpdatedUserProfile(
                        displayName = updatedProfile.displayName,
                        profilePhotoPath = updatedProfile.photoPath,
                        warning = cleanupWarning
                    )
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                val cleanupWarning = uploadedPath
                    ?.takeIf { !profileSaved }
                    ?.let { deleteProfilePhoto(it) }
                val failure = if (cleanupWarning == null) {
                    exception
                } else {
                    IllegalStateException(
                        "${exception.toUserMessage("Profil gagal diperbarui.")} $cleanupWarning",
                        exception
                    )
                }
                result = Result.failure(failure)
            } finally {
                _isUpdatingProfile.value = false
            }
            result?.let(onComplete)
        }
    }

    private suspend fun deleteProfilePhoto(objectPath: String): String? =
        try {
            val response = profileStorageApi.deleteProfilePhoto(objectPath)
            if (response.isSuccessful) {
                null
            } else {
                "Foto lama tidak dapat dibersihkan (HTTP ${response.code()})."
            }
        } catch (exception: Exception) {
            "Foto lama tidak dapat dibersihkan: ${exception.message ?: "koneksi bermasalah"}."
        }

    private fun compressProfilePhoto(uri: Uri): ByteArray {
        val source = appContext.contentResolver.openInputStream(uri)
            ?: error("Foto dari galeri tidak dapat dibuka.")
        val inputBytes = source.use { input ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                if (output.size() + count > MAX_PROFILE_SOURCE_BYTES) {
                    error("Ukuran foto maksimal 20 MB.")
                }
                output.write(buffer, 0, count)
            }
            output.toByteArray()
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(inputBytes, 0, inputBytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            error("File yang dipilih bukan gambar yang valid.")
        }
        var sampleSize = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sampleSize > MAX_PROFILE_IMAGE_DIMENSION) {
            sampleSize *= 2
        }
        val bitmap = BitmapFactory.decodeByteArray(
            inputBytes,
            0,
            inputBytes.size,
            BitmapFactory.Options().apply { inSampleSize = sampleSize }
        ) ?: error("Foto tidak dapat diproses.")
        val output = ByteArrayOutputStream()
        val compressed = bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)
        bitmap.recycle()
        if (!compressed) error("Foto gagal dikompresi.")
        val result = output.toByteArray()
        if (result.size > MAX_PROFILE_UPLOAD_BYTES) {
            error("Ukuran foto setelah dikompresi melebihi 5 MB.")
        }
        return result
    }

    fun clearRestockMessage() {
        _restockMessage.value = null
    }

    fun submitInventoryItemRequest(
        name: String,
        unit: String,
        remainingStock: Double,
        requestedQuantity: Double,
        damagedQuantity: Double,
        note: String
    ) {
        val trimmedName = name.trim()
        val trimmedUnit = unit.trim()
        if (_isSubmittingNewMaterial.value) return
        if (trimmedName.isEmpty() || trimmedUnit.isEmpty() ||
            !remainingStock.isFinite() || remainingStock < 0 ||
            !requestedQuantity.isFinite() || requestedQuantity <= 0 ||
            !damagedQuantity.isFinite() || damagedQuantity < 0
        ) {
            _materialError.value = "Lengkapi nama, satuan, stok tersisa, barang rusak, dan jumlah yang diminta."
            return
        }

        viewModelScope.launch {
            _isSubmittingNewMaterial.value = true
            _materialError.value = null
            _restockMessage.value = null
            try {
                materialApi.createInventoryItemRequest(
                    CreateInventoryItemRequestDto(
                        name = trimmedName,
                        unit = trimmedUnit,
                        remainingStock = remainingStock,
                        requestedQuantity = requestedQuantity,
                        damagedQuantity = damagedQuantity,
                        note = note.trim().ifEmpty { null }
                    )
                )
                _restockMessage.value =
                    "Permintaan item \"$trimmedName\" sudah dikirim ke admin."
                val userId = authSessionStore.current()?.userId
                    ?: error("Sesi login berakhir setelah permintaan tersimpan.")
                _inventoryItemRequests.value =
                    materialApi.getInventoryItemRequests("eq.$userId")
            } catch (exception: Exception) {
                _materialError.value = exception.toUserMessage(
                    "Permintaan item gagal dikirim atau daftar permintaan gagal dimuat."
                )
            } finally {
                _isSubmittingNewMaterial.value = false
            }
        }
    }

    fun loadPrayerTimes(city: String = "Pekanbaru", country: String = "Indonesia") {
        viewModelScope.launch {
            _prayerError.value = null
            prayerRepository.getPrayerTimes(city, country)
                .onSuccess { _prayerTimes.value = it }
                .onFailure { _prayerError.value = it.toUserMessage("Jadwal salat gagal dimuat.") }
        }
    }

    fun createOrder(
        shiftId: String,
        paymentMethod: PaymentMethod,
        receivedAmount: Long,
        cartItems: List<CartLine>,
        receiptNumber: String
    ) {
        viewModelScope.launch {
            _isSubmittingOrder.value = true
            val request = CreateOrderRequest(
                shiftId = shiftId,
                receiptNumber = receiptNumber,
                paymentMethod = if (paymentMethod == PaymentMethod.CASH) "Tunai" else "QRIS",
                amountReceivedRupiah = receivedAmount,
                items = cartItems.map { CreateOrderItemRequest(it.product.id, it.quantity) }
            )
            _orderResult.value = orderRepository.createOrder(request)
            _isSubmittingOrder.value = false
        }
    }

    fun clearOrderResult() {
        _orderResult.value = null
    }

    fun loadCashClosingSummary(shiftId: String) {
        viewModelScope.launch {
            _closingSummary.value = null
            _closingError.value = null
            _isLoadingClosingSummary.value = true
            cashClosingRepository.getSummary(shiftId)
                .onSuccess { _closingSummary.value = it }
                .onFailure { _closingError.value = it.toUserMessage("Ringkasan closing gagal dimuat.") }
            _isLoadingClosingSummary.value = false
        }
    }

    fun closeShift(
        shiftId: String,
        denominations: List<CashDenominationDto>,
        note: String
    ) {
        viewModelScope.launch {
            _isClosingShift.value = true
            val result = cashClosingRepository.closeShift(shiftId, denominations, note)
            _closingResult.value = result
            result.onSuccess {
                clearMaterialData()
            }
            _isClosingShift.value = false
        }
    }

    private fun clearMaterialData() {
        _materialStocks.value = emptyList()
        _restockRequests.value = emptyList()
        _damagedItemReports.value = emptyList()
        _damagedItemReportPeriodTotals.value = null
        _inventoryItemRequests.value = emptyList()
        _materialError.value = null
        _restockMessage.value = null
    }

    private suspend fun loadDamagedItemReportPeriodTotals(
        userId: String
    ): List<DamagedItemMonthlyTotal> {
        val now = ZonedDateTime.now(REPORT_TIME_ZONE)
        val monthStart = now.toLocalDate()
            .withDayOfMonth(1)
            .atStartOfDay(REPORT_TIME_ZONE)
        val reports = mutableListOf<DamagedItemReportDto>()
        var offset = 0
        while (true) {
            val page = materialApi.getDamagedItemReports(
                driverIdFilter = "eq.$userId",
                createdAtFilter = "gte.${monthStart.toOffsetDateTime()}",
                limit = DAMAGED_REPORT_PAGE_SIZE,
                offset = offset
            )
            reports += page
            if (page.size < DAMAGED_REPORT_PAGE_SIZE) break
            offset += page.size
        }

        val monthlyTotals = mutableMapOf<String, Double>()
        reports.forEach { report ->
            val createdAt = OffsetDateTime.parse(report.createdAt)
                .atZoneSameInstant(REPORT_TIME_ZONE)
            if (!createdAt.isBefore(monthStart) && !createdAt.isAfter(now)) {
                monthlyTotals[report.materialId] =
                    (monthlyTotals[report.materialId] ?: 0.0) + report.damagedQuantity
            }
        }
        return monthlyTotals.map { (materialId, quantity) ->
            DamagedItemMonthlyTotal(
                materialId = materialId,
                monthlyQuantity = quantity
            )
        }
    }

    fun clearClosingResult() {
        _closingResult.value = null
    }
}
