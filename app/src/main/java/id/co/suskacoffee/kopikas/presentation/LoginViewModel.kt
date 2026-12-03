package id.co.suskacoffee.kopikas.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.co.suskacoffee.kopikas.domain.model.Cashier
import id.co.suskacoffee.kopikas.domain.model.ShiftType
import id.co.suskacoffee.kopikas.domain.repository.AuthRepository
import id.co.suskacoffee.kopikas.presentation.utils.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState = _uiState.asStateFlow()
    private var sessionExpiryJob: kotlinx.coroutines.Job? = null

    init {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = LoginUiState.Idle
        }
    }

    fun login(username: String, pin: String, shift: ShiftType, openingCashRupiah: Long) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            authRepository.login(username, pin, shift, openingCashRupiah)
                .onSuccess { cashier ->
                    if (cashier.requiresCashClosing ||
                        cashier.sessionExpiresAtMillis <= System.currentTimeMillis()
                    ) {
                        _uiState.value = LoginUiState.CashClosingRequired(cashier)
                    } else {
                        scheduleSessionExpiry(cashier)
                        _uiState.value = LoginUiState.Success(cashier)
                    }
                }
                .onFailure { exception ->
                    _uiState.value = LoginUiState.Error(exception.toUserMessage("Login gagal"))
                }
        }
    }

    fun logout() {
        sessionExpiryJob?.cancel()
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = LoginUiState.Idle
        }
    }

    fun resetState() {
        _uiState.value = LoginUiState.Idle
    }

    private fun scheduleSessionExpiry(cashier: Cashier) {
        sessionExpiryJob?.cancel()
        sessionExpiryJob = viewModelScope.launch {
            delay((cashier.sessionExpiresAtMillis - System.currentTimeMillis()).coerceAtLeast(0L))
            _uiState.value = LoginUiState.CashClosingRequired(cashier)
        }
    }
}

sealed class LoginUiState {
    object Idle : LoginUiState()
    object Loading : LoginUiState()
    data class Success(val cashier: Cashier) : LoginUiState()
    data class CashClosingRequired(val cashier: Cashier) : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}
