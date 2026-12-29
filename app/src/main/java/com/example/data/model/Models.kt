package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BrandAirtel
import com.example.ui.theme.BrandBhim
import com.example.ui.theme.BrandBsnl
import com.example.ui.theme.BrandD2h
import com.example.ui.theme.BrandDishTv
import com.example.ui.theme.BrandGPay
import com.example.ui.theme.BrandJio
import com.example.ui.theme.BrandPaytm
import com.example.ui.theme.BrandPhonePe
import com.example.ui.theme.BrandSunDirect
import com.example.ui.theme.BrandTataPlay
import com.example.ui.theme.BrandVi
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class TxType(val label: String) {
    CREDIT("Credit"),
    DEBIT("Debit"),
    CASHBACK("Cashback"),
    REFERRAL("Referral"),
}

enum class TxStatus(val label: String) {
    SUCCESS("Success"),
    PENDING("Pending"),
    FAILED("Failed"),
}

enum class PlanCategory(val label: String) {
    POPULAR("Popular"),
    DATA("Data"),
    UNLIMITED("Unlimited"),
    TOPUP("Top-up"),
}

enum class MobileOperator(
    val displayName: String,
    val shortCode: String,
    val brandColor: Color,
    val commissionPercent: Double,
    val prefixes: List<String>,
) {
    JIO("Jio", "Jio", BrandJio, 2.5, listOf("6", "70", "79", "89", "93")),
    AIRTEL("Airtel", "Airtel", BrandAirtel, 2.2, listOf("98", "99", "88", "80", "97")),
    VI("Vi", "Vi", BrandVi, 3.0, listOf("96", "95", "91", "84", "75")),
    BSNL("BSNL", "BSNL", BrandBsnl, 3.5, listOf("94", "82", "74")),
}

enum class DthOperator(
    val displayName: String,
    val shortCode: String,
    val brandColor: Color,
    val commissionPercent: Double,
    val sampleSubscriberId: String,
) {
    TATA_PLAY("Tata Play", "TP", BrandTataPlay, 3.2, "1048293012"),
    AIRTEL_DTH("Airtel Digital TV", "AD", BrandAirtel, 3.0, "3029481726"),
    DISH_TV("Dish TV", "DT", BrandDishTv, 3.4, "01829374651"),
    VIDEOCON_D2H("Videocon D2H", "D2H", BrandD2h, 3.5, "8291047562"),
    SUN_DIRECT("Sun Direct", "SD", BrandSunDirect, 3.1, "74019283741"),
}

enum class UpiApp(
    val displayName: String,
    val shortCode: String,
    val brandColor: Color,
    val handle: String,
) {
    PHONEPE("PhonePe", "Pe", BrandPhonePe, "voltpe@ybl"),
    GPAY("Google Pay", "GPay", BrandGPay, "voltpe@okaxis"),
    PAYTM("Paytm", "Pay", BrandPaytm, "voltpe@paytm"),
    BHIM("BHIM UPI", "BHIM", BrandBhim, "voltpe@upi"),
}

data class RechargePlan(
    val id: String,
    val operator: MobileOperator,
    val category: PlanCategory,
    val price: Int,
    val validity: String,
    val data: String,
    val calls: String,
    val sms: String,
    val cashbackPercent: Double,
    val badge: String? = null,
) {
    val cashbackAmount: Double
        get() = Math.round(price * cashbackPercent) / 100.0
}

data class DthPlan(
    val id: String,
    val operator: DthOperator,
    val name: String,
    val price: Int,
    val validity: String,
    val channels: String,
    val hdCount: String,
)

data class DthCustomerInfo(
    val subscriberId: String,
    val customerName: String,
    val operator: DthOperator,
    val currentPlan: String,
    val status: String,
    val monthlyCharge: Int,
    val balanceDueDate: String,
)

data class TransactionRecord(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: Double,
    val type: TxType,
    val status: TxStatus,
    val dateLabel: String,
    val timeLabel: String,
    val timestampMillis: Long,
    val referenceId: String,
    val cashbackEarned: Double = 0.0,
    val categoryTag: String = "Wallet",
)

data class ReferredFriend(
    val id: String,
    val name: String,
    val maskedPhone: String,
    val joinedDate: String,
    val status: String, // "Completed" or "Joined"
    val bonusEarned: Double,
)

data class CommissionItem(
    val name: String,
    val shortCode: String,
    val category: String, // "Prepaid", "Postpaid", "DTH"
    val ratePercent: Double,
    val brandColor: Color,
    val note: String,
)

data class PromoOffer(
    val id: String,
    val tag: String,
    val title: String,
    val subtitle: String,
    val ctaLabel: String,
    val actionRoute: String,
)

data class NotificationItem(
    val id: String,
    val title: String,
    val body: String,
    val timeAgo: String,
    val isUnread: Boolean,
)

data class UserProfile(
    val fullName: String,
    val mobileNumber: String,
    val email: String,
    val referralCode: String,
    val kycStatus: String,
    val walletBalance: Double,
    val totalCommission: Double,
    val totalReferralEarnings: Double,
    val transactionPin: String,
    val notificationsEnabled: Boolean,
)

data class ReceiptInfo(
    val title: String,
    val subtitle: String,
    val amount: Double,
    val cashback: Double,
    val referenceId: String,
    val dateLabel: String,
    val timeLabel: String,
    val isAddMoney: Boolean = false,
)

fun formatRupees(amount: Double, showDecimals: Boolean = true): String {
    val absAmount = kotlin.math.abs(amount)
    val pattern = if (showDecimals) "##,##,##0.00" else "##,##,##0"
    val formatted = DecimalFormat(pattern, DecimalFormatSymbols(Locale("en", "IN"))).format(absAmount)
    return if (amount < 0) "-₹$formatted" else "₹$formatted"
}

fun formatRupeesInt(amount: Int): String {
    val formatted = DecimalFormat("##,##,##0", DecimalFormatSymbols(Locale("en", "IN"))).format(amount)
    return "₹$formatted"
}

fun detectOperatorFromNumber(mobile: String): MobileOperator {
    val clean = mobile.filter { it.isDigit() }
    if (clean.length < 2) return MobileOperator.JIO
    val firstTwo = clean.take(2)
    return when {
        firstTwo in listOf("98", "99", "88", "80", "97", "81") -> MobileOperator.AIRTEL
        firstTwo in listOf("96", "95", "91", "84", "75", "90") -> MobileOperator.VI
        firstTwo in listOf("94", "82", "74") -> MobileOperator.BSNL
        else -> MobileOperator.JIO
    }
}
