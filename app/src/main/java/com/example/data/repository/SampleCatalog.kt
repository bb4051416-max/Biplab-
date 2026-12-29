package com.example.data.repository

import com.example.data.model.CommissionItem
import com.example.data.model.DthOperator
import com.example.data.model.DthPlan
import com.example.data.model.MobileOperator
import com.example.data.model.NotificationItem
import com.example.data.model.PlanCategory
import com.example.data.model.PromoOffer
import com.example.data.model.RechargePlan
import com.example.data.model.ReferredFriend
import com.example.data.model.TransactionRecord
import com.example.data.model.TxStatus
import com.example.data.model.TxType
import com.example.ui.theme.BrandAirtel
import com.example.ui.theme.BrandBsnl
import com.example.ui.theme.BrandD2h
import com.example.ui.theme.BrandDishTv
import com.example.ui.theme.BrandJio
import com.example.ui.theme.BrandSunDirect
import com.example.ui.theme.BrandTataPlay
import com.example.ui.theme.BrandVi

object SampleCatalog {
    val telecomCircles = listOf(
        "West Bengal",
        "Delhi NCR",
        "Maharashtra & Goa",
        "Karnataka",
        "Tamil Nadu",
        "Mumbai",
        "Kolkata",
        "Gujarat",
        "Rajasthan",
        "Uttar Pradesh East",
        "Uttar Pradesh West",
        "Andhra Pradesh & Telangana",
        "Kerala",
        "Punjab",
        "Bihar & Jharkhand",
    )

    val quickContacts = listOf(
        "Rohan Mukherjee" to "9830112233",
        "Priya Nair" to "9876501234",
        "Vikram Patel" to "9654321098",
        "Ananya Das" to "9433123456",
        "Kabir Verma" to "7001987654",
    )

    val promoOffers = listOf(
        PromoOffer(
            id = "p1",
            tag = "LIMITED OFFER",
            title = "Get 2% Cashback on\nEvery Recharge",
            subtitle = "Instant credit to VoltPe Wallet on Jio, Airtel, Vi & BSNL",
            ctaLabel = "Recharge Now",
            actionRoute = "mobile_recharge",
        ),
        PromoOffer(
            id = "p2",
            tag = "DTH SPECIAL",
            title = "Up to 3.5% Commission\non DTH Bills",
            subtitle = "Tata Play, Airtel Digital TV, Dish TV & Sun Direct",
            ctaLabel = "Pay DTH",
            actionRoute = "dth_recharge",
        ),
        PromoOffer(
            id = "p3",
            tag = "REFER & EARN",
            title = "Earn ₹50 for Every\nFriend You Invite",
            subtitle = "Share code WIN500 — instant reward on 1st recharge",
            ctaLabel = "Invite Now",
            actionRoute = "refer",
        ),
    )

    val notifications = listOf(
        NotificationItem(
            id = "n1",
            title = "Cashback Credited! 🎉",
            body = "₹7.48 cashback earned on your Jio recharge of ₹299 for 9830112233.",
            timeAgo = "2 hrs ago",
            isUnread = true,
        ),
        NotificationItem(
            id = "n2",
            title = "Referral Bonus Unlocked",
            body = "Soham Sen completed his first recharge! ₹50.00 added to your wallet.",
            timeAgo = "Yesterday",
            isUnread = true,
        ),
        NotificationItem(
            id = "n3",
            title = "Zero Convenience Fee",
            body = "Add money via any UPI app (PhonePe, GPay, Paytm, BHIM) with 0% charges.",
            timeAgo = "2 days ago",
            isUnread = false,
        ),
    )

    val initialTransactions: List<TransactionRecord> = run {
        val now = System.currentTimeMillis()
        listOf(
            TransactionRecord(
                id = "tx_101",
                title = "Jio Prepaid Recharge",
                subtitle = "9830112233 • West Bengal",
                amount = 299.00,
                type = TxType.DEBIT,
                status = TxStatus.SUCCESS,
                dateLabel = "29 Dec 2026",
                timeLabel = "11:42 AM",
                timestampMillis = now - 3_600_000L,
                referenceId = "VPT9841203841",
                cashbackEarned = 7.48,
                categoryTag = "Mobile",
            ),
            TransactionRecord(
                id = "tx_102",
                title = "Cashback Earned",
                subtitle = "2.5% on Jio Recharge ₹299",
                amount = 7.48,
                type = TxType.CASHBACK,
                status = TxStatus.SUCCESS,
                dateLabel = "29 Dec 2026",
                timeLabel = "11:42 AM",
                timestampMillis = now - 3_650_000L,
                referenceId = "VCB9841203841",
                categoryTag = "Cashback",
            ),
            TransactionRecord(
                id = "tx_103",
                title = "Money Added via PhonePe",
                subtitle = "UPI Ref • 432981047211",
                amount = 1000.00,
                type = TxType.CREDIT,
                status = TxStatus.SUCCESS,
                dateLabel = "28 Dec 2026",
                timeLabel = "06:15 PM",
                timestampMillis = now - 86_400_000L,
                referenceId = "VUP4329810472",
                categoryTag = "UPI",
            ),
            TransactionRecord(
                id = "tx_104",
                title = "Tata Play DTH Recharge",
                subtitle = "Subscriber ID: 1048293012",
                amount = 350.00,
                type = TxType.DEBIT,
                status = TxStatus.SUCCESS,
                dateLabel = "27 Dec 2026",
                timeLabel = "02:30 PM",
                timestampMillis = now - 172_800_000L,
                referenceId = "VDT7728192031",
                cashbackEarned = 11.20,
                categoryTag = "DTH",
            ),
            TransactionRecord(
                id = "tx_105",
                title = "Referral Bonus",
                subtitle = "Soham Sen completed 1st recharge",
                amount = 50.00,
                type = TxType.REFERRAL,
                status = TxStatus.SUCCESS,
                dateLabel = "26 Dec 2026",
                timeLabel = "09:10 AM",
                timestampMillis = now - 259_200_000L,
                referenceId = "VRF1092837465",
                categoryTag = "Referral",
            ),
            TransactionRecord(
                id = "tx_106",
                title = "Airtel Prepaid Recharge",
                subtitle = "9876501234 • Delhi NCR",
                amount = 199.00,
                type = TxType.DEBIT,
                status = TxStatus.PENDING,
                dateLabel = "24 Dec 2026",
                timeLabel = "04:55 PM",
                timestampMillis = now - 432_000_000L,
                referenceId = "VPT5512983410",
                categoryTag = "Mobile",
            ),
            TransactionRecord(
                id = "tx_107",
                title = "BSNL Top-up Failed",
                subtitle = "Auto-refunded to wallet",
                amount = 107.00,
                type = TxType.DEBIT,
                status = TxStatus.FAILED,
                dateLabel = "22 Dec 2026",
                timeLabel = "12:08 PM",
                timestampMillis = now - 604_800_000L,
                referenceId = "VPT3390128371",
                categoryTag = "Mobile",
            ),
        )
    }

    val initialReferrals = listOf(
        ReferredFriend("r1", "Soham Sen", "+91 9830 ••• 412", "25 Dec 2026", "Completed", 50.0),
        ReferredFriend("r2", "Meera Iyer", "+91 9845 ••• 821", "21 Dec 2026", "Completed", 50.0),
        ReferredFriend("r3", "Ritik Raj", "+91 9123 ••• 109", "18 Dec 2026", "Completed", 50.0),
        ReferredFriend("r4", "Neha Kulkarni", "+91 9920 ••• 774", "28 Dec 2026", "Joined", 0.0),
        ReferredFriend("r5", "Arjun Ghosh", "+91 7003 ••• 552", "29 Dec 2026", "Joined", 0.0),
    )

    val commissionRates = listOf(
        CommissionItem("Jio Prepaid", "Jio", "Prepaid", 2.5, BrandJio, "Instant wallet credit"),
        CommissionItem("Airtel Prepaid", "Airtel", "Prepaid", 2.2, BrandAirtel, "Instant wallet credit"),
        CommissionItem("Vi Prepaid", "Vi", "Prepaid", 3.0, BrandVi, "Higher margin tier"),
        CommissionItem("BSNL Prepaid", "BSNL", "Prepaid", 3.5, BrandBsnl, "Top prepaid margin"),
        CommissionItem("Jio Postpaid", "Jio", "Postpaid", 1.2, BrandJio, "Bill settlement bonus"),
        CommissionItem("Airtel Postpaid", "Airtel", "Postpaid", 1.0, BrandAirtel, "Zero service fee"),
        CommissionItem("Tata Play DTH", "TP", "DTH", 3.2, BrandTataPlay, "All India circles"),
        CommissionItem("Airtel Digital TV", "AD", "DTH", 3.0, BrandAirtel, "Instant activation"),
        CommissionItem("Dish TV", "DT", "DTH", 3.4, BrandDishTv, "Instant activation"),
        CommissionItem("Videocon D2H", "D2H", "DTH", 3.5, BrandD2h, "Best DTH commission"),
        CommissionItem("Sun Direct", "SD", "DTH", 3.1, BrandSunDirect, "South & Pan-India"),
    )

    fun mobilePlansFor(operator: MobileOperator): List<RechargePlan> {
        val cb = operator.commissionPercent
        return listOf(
            // Popular
            RechargePlan("pl_p1", operator, PlanCategory.POPULAR, 299, "28 Days", "1.5 GB/day", "Unlimited Calls", "100 SMS/day", cb, "BESTSELLER"),
            RechargePlan("pl_p2", operator, PlanCategory.POPULAR, 349, "28 Days", "2 GB/day", "Unlimited Calls", "100 SMS/day", cb, "5G UNLIMITED"),
            RechargePlan("pl_p3", operator, PlanCategory.POPULAR, 719, "84 Days", "1.5 GB/day", "Unlimited Calls", "100 SMS/day", cb, "VALUE PACK"),
            RechargePlan("pl_p4", operator, PlanCategory.POPULAR, 239, "24 Days", "1.5 GB/day", "Unlimited Calls", "100 SMS/day", cb),
            // Data
            RechargePlan("pl_d1", operator, PlanCategory.DATA, 19, "1 Day", "1 GB Data", "No voice", "No SMS", cb),
            RechargePlan("pl_d2", operator, PlanCategory.DATA, 49, "1 Day", "Unlimited Data", "No voice", "No SMS", cb, "CRICKET PACK"),
            RechargePlan("pl_d3", operator, PlanCategory.DATA, 175, "28 Days", "10 GB Data", "OTT Included", "No SMS", cb),
            RechargePlan("pl_d4", operator, PlanCategory.DATA, 219, "30 Days", "30 GB Data", "No voice", "No SMS", cb, "WORK FROM HOME"),
            // Unlimited
            RechargePlan("pl_u1", operator, PlanCategory.UNLIMITED, 859, "84 Days", "2 GB/day", "Unlimited Calls", "100 SMS/day", cb, "MOST POPULAR"),
            RechargePlan("pl_u2", operator, PlanCategory.UNLIMITED, 979, "84 Days", "2 GB/day + OTT", "Unlimited Calls", "100 SMS/day", cb),
            RechargePlan("pl_u3", operator, PlanCategory.UNLIMITED, 3599, "365 Days", "2.5 GB/day", "Unlimited Calls", "100 SMS/day", cb, "ANNUAL SAVER"),
            // Top-up
            RechargePlan("pl_t1", operator, PlanCategory.TOPUP, 10, "Unlimited", "Talktime ₹7.47", "NA", "NA", cb),
            RechargePlan("pl_t2", operator, PlanCategory.TOPUP, 20, "Unlimited", "Talktime ₹14.95", "NA", "NA", cb),
            RechargePlan("pl_t3", operator, PlanCategory.TOPUP, 100, "Unlimited", "Talktime ₹81.75", "NA", "NA", cb),
            RechargePlan("pl_t4", operator, PlanCategory.TOPUP, 500, "Unlimited", "Talktime ₹423.73", "NA", "NA", cb),
        )
    }

    fun dthPlansFor(operator: DthOperator): List<DthPlan> {
        return listOf(
            DthPlan("dth_1", operator, "Family Starter Pack", 249, "30 Days", "195+ Channels", "12 HD"),
            DthPlan("dth_2", operator, "Hindi Value HD", 350, "30 Days", "260+ Channels", "42 HD"),
            DthPlan("dth_3", operator, "Sports & Movies Dhamaka", 449, "30 Days", "310+ Channels", "65 HD"),
            DthPlan("dth_4", operator, "Bengali / Regional Plus", 299, "30 Days", "225+ Channels", "28 HD"),
            DthPlan("dth_5", operator, "Semi-Annual Mega HD", 1999, "180 Days", "320+ Channels", "70 HD"),
        )
    }
}
