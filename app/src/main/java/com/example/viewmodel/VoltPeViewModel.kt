package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DthCustomerInfo
import com.example.data.model.DthOperator
import com.example.data.model.MobileOperator
import com.example.data.model.NotificationItem
import com.example.data.model.ReceiptInfo
import com.example.data.model.RechargePlan
import com.example.data.model.ReferredFriend
import com.example.data.model.TransactionRecord
import com.example.data.model.UpiApp
import com.example.data.model.UserProfile
import com.example.data.repository.SampleCatalog
import com.example.data.repository.VoltPeRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VoltPeUiState(
    val isReady: Boolean = false,
    val isLoggedIn: Boolean = false,
    val userProfile: UserProfile = UserProfile(
        fullName = "Aarav Sharma",
        mobileNumber = "9876543210",
        email = "aarav.sharma@voltpe.in",
        referralCode = "WIN500",
        kycStatus = "Verified KYC",
        walletBalance = 1500.00,
        totalCommission = 245.50,
        totalReferralEarnings = 150.00,
        transactionPin = "1234",
        notificationsEnabled = true,
    ),
    val transactions: List<TransactionRecord> = emptyList(),
    val referrals: List<ReferredFriend> = emptyList(),
    val notifications: List<NotificationItem> = SampleCatalog.notifications,
    val balanceHidden: Boolean = false,
    val dthCustomerInfo: DthCustomerInfo? = null,
    val isLookingUpDth: Boolean = false,
    val isProcessingPayment: Boolean = false,
    val activeReceipt: ReceiptInfo? = null,
    val pendingOtpMobile: String? = null,
    val pendingOtpName: String? = null,
) {
    val unreadNotificationCount: Int
        get() = notifications.count { it.isUnread }
}

class VoltPeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = VoltPeRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(VoltPeUiState())
    val uiState: StateFlow<VoltPeUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            combine(
                repository.isLoggedIn,
                repository.userProfile,
                repository.transactions,
                repository.referrals,
            ) { loggedIn, profile, txList, refList ->
                Quad(loggedIn, profile, txList, refList)
            }.collect { (loggedIn, profile, txList, refList) ->
                _uiState.update { current ->
                    current.copy(
                        isReady = true,
                        isLoggedIn = loggedIn,
                        userProfile = profile,
                        transactions = txList,
                        referrals = refList,
                    )
                }
            }
        }
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    fun emitMessage(msg: String) {
        _messages.tryEmit(msg)
    }

    fun toggleBalanceVisibility() {
        _uiState.update { it.copy(balanceHidden = !it.balanceHidden) }
    }

    fun prepareOtp(fullName: String?, mobile: String) {
        _uiState.update { it.copy(pendingOtpName = fullName?.trim(), pendingOtpMobile = mobile.filter { ch -> ch.isDigit() }.takeLast(10)) }
        emitMessage("6-digit OTP sent to +91 ${mobile.takeLast(10)} (Use 123456 or any 6 digits)")
    }

    fun loginWithPassword(mobile: String, password: String, onSuccess: () -> Unit) {
        val clean = mobile.filter { it.isDigit() }.takeLast(10)
        if (clean.length != 10) {
            emitMessage("Please enter a valid 10-digit mobile number.")
            return
        }
        if (password.length < 4) {
            emitMessage("Please enter your password (min 4 characters).")
            return
        }
        viewModelScope.launch {
            repository.completeSignIn(fullName = null, mobile = clean)
            emitMessage("Welcome back to VoltPe!")
            onSuccess()
        }
    }

    fun verifyOtpAndLogin(otp: String, onSuccess: () -> Unit) {
        if (otp.length != 6) {
            emitMessage("Please enter the complete 6-digit OTP.")
            return
        }
        val state = _uiState.value
        val mobile = state.pendingOtpMobile ?: "9876543210"
        val name = state.pendingOtpName
        viewModelScope.launch {
            repository.completeSignIn(fullName = name, mobile = mobile)
            _uiState.update { it.copy(pendingOtpMobile = null, pendingOtpName = null) }
            emitMessage("Mobile verified! Welcome to VoltPe.")
            onSuccess()
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            onDone()
        }
    }

    fun addMoney(amount: Double, methodLabel: String, upiApp: UpiApp?) {
        if (amount <= 0) {
            emitMessage("Enter a valid amount to add.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingPayment = true) }
            delay(650)
            val receipt = repository.addMoney(amount, methodLabel, upiApp)
            _uiState.update { it.copy(isProcessingPayment = false, activeReceipt = receipt) }
        }
    }

    fun executeMobileRecharge(
        mobileNumber: String,
        operator: MobileOperator,
        circle: String,
        plan: RechargePlan,
        isPostpaid: Boolean,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingPayment = true) }
            delay(750)
            val result = repository.performMobileRecharge(mobileNumber, operator, circle, plan, isPostpaid)
            result.onSuccess { receipt ->
                _uiState.update { it.copy(isProcessingPayment = false, activeReceipt = receipt) }
            }.onFailure { err ->
                _uiState.update { it.copy(isProcessingPayment = false) }
                emitMessage(err.message ?: "Recharge failed.")
            }
        }
    }

    fun lookupDthCustomer(operator: DthOperator, subscriberId: String) {
        val clean = subscriberId.trim()
        if (clean.length < 6) {
            emitMessage("Enter a valid Subscriber ID or registered mobile number.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLookingUpDth = true) }
            delay(500)
            val info = repository.lookupDthCustomer(operator, clean)
            _uiState.update { it.copy(isLookingUpDth = false, dthCustomerInfo = info) }
        }
    }

    fun clearDthCustomerInfo() {
        _uiState.update { it.copy(dthCustomerInfo = null) }
    }

    fun executeDthRecharge(operator: DthOperator, subscriberId: String, amount: Double) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingPayment = true) }
            delay(700)
            val result = repository.performDthRecharge(operator, subscriberId, amount)
            result.onSuccess { receipt ->
                _uiState.update { it.copy(isProcessingPayment = false, activeReceipt = receipt) }
            }.onFailure { err ->
                _uiState.update { it.copy(isProcessingPayment = false) }
                emitMessage(err.message ?: "DTH recharge failed.")
            }
        }
    }

    fun dismissReceipt() {
        _uiState.update { it.copy(activeReceipt = null) }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(isUnread = false) })
        }
    }

    fun updateTransactionPin(newPin: String) {
        if (newPin.length == 4 && newPin.all { it.isDigit() }) {
            viewModelScope.launch {
                repository.updatePin(newPin)
                emitMessage("Transaction PIN updated successfully.")
            }
        } else {
            emitMessage("PIN must be exactly 4 digits.")
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
        }
    }
}
