package com.example.data.repository

import android.content.Context
import com.example.data.local.UserPreferences
import com.example.data.local.VoltPeDatabase
import com.example.data.local.toEntity
import com.example.data.model.DthCustomerInfo
import com.example.data.model.DthOperator
import com.example.data.model.MobileOperator
import com.example.data.model.ReceiptInfo
import com.example.data.model.RechargePlan
import com.example.data.model.ReferredFriend
import com.example.data.model.TransactionRecord
import com.example.data.model.TxStatus
import com.example.data.model.TxType
import com.example.data.model.UpiApp
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong
import kotlin.random.Random

class VoltPeRepository(context: Context) {
    private val db = VoltPeDatabase.getInstance(context)
    private val txDao = db.transactionDao()
    private val referralDao = db.referralDao()
    private val prefs = UserPreferences(context)

    val isLoggedIn: Flow<Boolean> = prefs.isLoggedIn
    val userProfile: Flow<UserProfile> = prefs.userProfile
    val transactions: Flow<List<TransactionRecord>> = txDao.observeAll().map { list -> list.map { it.toDomain() } }
    val referrals: Flow<List<ReferredFriend>> = referralDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun ensureSeeded() {
        if (txDao.count() == 0) {
            txDao.insertAll(SampleCatalog.initialTransactions.map { it.toEntity() })
        }
        if (referralDao.count() == 0) {
            referralDao.insertAll(SampleCatalog.initialReferrals.map { it.toEntity() })
        }
    }

    suspend fun completeSignIn(fullName: String?, mobile: String) {
        ensureSeeded()
        prefs.saveSession(fullName, mobile)
    }

    suspend fun logout() {
        prefs.logout()
    }

    suspend fun updatePin(newPin: String) {
        prefs.updateTransactionPin(newPin)
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        prefs.updateNotificationsEnabled(enabled)
    }

    private fun currentDateTime(): Pair<String, String> {
        val now = Date()
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale("en", "IN")).format(now)
        val timeStr = SimpleDateFormat("hh:mm a", Locale("en", "IN")).format(now)
        return dateStr to timeStr
    }

    private fun generateRef(prefix: String): String {
        val digits = Random.nextInt(100000, 999999)
        val tail = Random.nextInt(1000, 9999)
        return "$prefix$digits$tail"
    }

    suspend fun addMoney(amount: Double, methodLabel: String, upiApp: UpiApp?): ReceiptInfo {
        val profile = prefs.userProfile.first()
        val newBalance = roundMoney(profile.walletBalance + amount)
        val nowMillis = System.currentTimeMillis()
        val (dateLabel, timeLabel) = currentDateTime()
        val ref = generateRef("VUP")

        val subtitle = if (upiApp != null) {
            "${upiApp.handle} • Instant UPI"
        } else {
            "$methodLabel • Instant Credit"
        }

        val tx = TransactionRecord(
            id = "tx_$nowMillis",
            title = "Money Added via $methodLabel",
            subtitle = subtitle,
            amount = amount,
            type = TxType.CREDIT,
            status = TxStatus.SUCCESS,
            dateLabel = dateLabel,
            timeLabel = timeLabel,
            timestampMillis = nowMillis,
            referenceId = ref,
            categoryTag = "UPI",
        )
        txDao.insert(tx.toEntity())
        prefs.updateBalanceAndCommission(newBalance = newBalance)

        return ReceiptInfo(
            title = "Wallet Top-Up Successful",
            subtitle = "Added via $methodLabel",
            amount = amount,
            cashback = 0.0,
            referenceId = ref,
            dateLabel = dateLabel,
            timeLabel = timeLabel,
            isAddMoney = true,
        )
    }

    suspend fun performMobileRecharge(
        mobileNumber: String,
        operator: MobileOperator,
        circle: String,
        plan: RechargePlan,
        isPostpaid: Boolean,
    ): Result<ReceiptInfo> {
        val profile = prefs.userProfile.first()
        val amount = plan.price.toDouble()
        if (amount > profile.walletBalance) {
            return Result.failure(IllegalStateException("Insufficient wallet balance. Please add money first."))
        }
        val commissionRate = if (isPostpaid) 1.0 else operator.commissionPercent
        val cashback = roundMoney(amount * commissionRate / 100.0)
        val newBalance = roundMoney(profile.walletBalance - amount + cashback)
        val nowMillis = System.currentTimeMillis()
        val (dateLabel, timeLabel) = currentDateTime()
        val ref = generateRef("VPT")
        val cbRef = generateRef("VCB")

        val modeLabel = if (isPostpaid) "Postpaid Bill" else "Prepaid Recharge"
        val debitTx = TransactionRecord(
            id = "tx_$nowMillis",
            title = "${operator.displayName} $modeLabel",
            subtitle = "$mobileNumber • $circle",
            amount = amount,
            type = TxType.DEBIT,
            status = TxStatus.SUCCESS,
            dateLabel = dateLabel,
            timeLabel = timeLabel,
            timestampMillis = nowMillis + 1L,
            referenceId = ref,
            cashbackEarned = cashback,
            categoryTag = "Mobile",
        )
        txDao.insert(debitTx.toEntity())

        if (cashback > 0) {
            val cbTx = TransactionRecord(
                id = "tx_cb_$nowMillis",
                title = "Cashback Earned",
                subtitle = "$commissionRate% on ${operator.displayName} ₹${plan.price}",
                amount = cashback,
                type = TxType.CASHBACK,
                status = TxStatus.SUCCESS,
                dateLabel = dateLabel,
                timeLabel = timeLabel,
                timestampMillis = nowMillis,
                referenceId = cbRef,
                categoryTag = "Cashback",
            )
            txDao.insert(cbTx.toEntity())
        }

        prefs.updateBalanceAndCommission(newBalance = newBalance, addedCommission = cashback)

        return Result.success(
            ReceiptInfo(
                title = "$modeLabel Successful",
                subtitle = "${operator.displayName} • $mobileNumber ($circle)",
                amount = amount,
                cashback = cashback,
                referenceId = ref,
                dateLabel = dateLabel,
                timeLabel = timeLabel,
            )
        )
    }

    suspend fun performDthRecharge(
        operator: DthOperator,
        subscriberId: String,
        amount: Double,
    ): Result<ReceiptInfo> {
        val profile = prefs.userProfile.first()
        if (amount <= 0) {
            return Result.failure(IllegalArgumentException("Enter a valid recharge amount."))
        }
        if (amount > profile.walletBalance) {
            return Result.failure(IllegalStateException("Insufficient wallet balance. Please add money first."))
        }
        val cashback = roundMoney(amount * operator.commissionPercent / 100.0)
        val newBalance = roundMoney(profile.walletBalance - amount + cashback)
        val nowMillis = System.currentTimeMillis()
        val (dateLabel, timeLabel) = currentDateTime()
        val ref = generateRef("VDT")
        val cbRef = generateRef("VCB")

        val debitTx = TransactionRecord(
            id = "tx_$nowMillis",
            title = "${operator.displayName} DTH Recharge",
            subtitle = "Subscriber ID: $subscriberId",
            amount = amount,
            type = TxType.DEBIT,
            status = TxStatus.SUCCESS,
            dateLabel = dateLabel,
            timeLabel = timeLabel,
            timestampMillis = nowMillis + 1L,
            referenceId = ref,
            cashbackEarned = cashback,
            categoryTag = "DTH",
        )
        txDao.insert(debitTx.toEntity())

        if (cashback > 0) {
            val cbTx = TransactionRecord(
                id = "tx_cb_$nowMillis",
                title = "DTH Cashback Earned",
                subtitle = "${operator.commissionPercent}% on ${operator.displayName}",
                amount = cashback,
                type = TxType.CASHBACK,
                status = TxStatus.SUCCESS,
                dateLabel = dateLabel,
                timeLabel = timeLabel,
                timestampMillis = nowMillis,
                referenceId = cbRef,
                categoryTag = "Cashback",
            )
            txDao.insert(cbTx.toEntity())
        }

        prefs.updateBalanceAndCommission(newBalance = newBalance, addedCommission = cashback)

        return Result.success(
            ReceiptInfo(
                title = "DTH Recharge Successful",
                subtitle = "${operator.displayName} • ID $subscriberId",
                amount = amount,
                cashback = cashback,
                referenceId = ref,
                dateLabel = dateLabel,
                timeLabel = timeLabel,
            )
        )
    }

    fun lookupDthCustomer(operator: DthOperator, subscriberId: String): DthCustomerInfo {
        val sampleNames = listOf("Rajesh Banerjee", "Sunita Deshmukh", "Amitava Roy", "Kavita Menon")
        val idx = (subscriberId.sumOf { it.code }) % sampleNames.size
        return DthCustomerInfo(
            subscriberId = subscriberId,
            customerName = sampleNames[idx],
            operator = operator,
            currentPlan = "Hindi Value HD + Sports",
            status = "Active",
            monthlyCharge = 350,
            balanceDueDate = "05 Jan 2027",
        )
    }

    private fun roundMoney(value: Double): Double = (value * 100.0).roundToLong() / 100.0
}
