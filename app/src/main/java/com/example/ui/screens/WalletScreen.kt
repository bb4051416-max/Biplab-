package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TransactionRecord
import com.example.data.model.TxType
import com.example.data.model.UpiApp
import com.example.data.model.UserProfile
import com.example.data.model.formatRupees
import com.example.data.model.formatRupeesInt
import com.example.ui.components.OperatorBadge
import com.example.ui.components.TransactionRowItem
import com.example.ui.components.UpiQrDialog
import com.example.ui.theme.VoltBlueBright
import com.example.ui.theme.VoltBlueContainer
import com.example.ui.theme.VoltBlueDark
import com.example.ui.theme.VoltBluePrimary
import com.example.ui.theme.VoltCyanAccent
import com.example.ui.theme.VoltPureWhite
import com.example.ui.theme.VoltSuccess

@Composable
fun WalletScreen(
    userProfile: UserProfile,
    transactions: List<TransactionRecord>,
    onAddMoney: (amount: Double, methodLabel: String, upiApp: UpiApp?) -> Unit,
    onEmitMessage: (String) -> Unit,
) {
    var amountText by remember { mutableStateOf("500") }
    var selectedUpi by remember { mutableStateOf<UpiApp?>(UpiApp.PHONEPE) }
    var useQrMode by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var ledgerFilter by remember { mutableStateOf("All") }

    val quickAmounts = listOf(100, 500, 1000, 2000)
    val filterOptions = listOf("All", "Credit", "Debit", "Cashback")

    val filteredTransactions = remember(transactions, ledgerFilter) {
        when (ledgerFilter) {
            "Credit" -> transactions.filter { it.type == TxType.CREDIT || it.type == TxType.REFERRAL }
            "Debit" -> transactions.filter { it.type == TxType.DEBIT }
            "Cashback" -> transactions.filter { it.type == TxType.CASHBACK }
            else -> transactions
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        // Screen Header
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Text(
                        text = "My Wallet & Passbook",
                        style = MaterialTheme.typography.headlineMedium,
                        color = VoltBlueDark,
                    )
                    Text(
                        text = "Add balance instantly with 0% UPI charges",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Overview Balance + Commission Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(VoltBlueDark, VoltBluePrimary, VoltBlueBright)
                        )
                    )
                    .padding(20.dp),
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Total Available Balance",
                                style = MaterialTheme.typography.labelMedium,
                                color = VoltPureWhite.copy(alpha = 0.85f),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatRupees(userProfile.walletBalance),
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = 32.sp,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = VoltPureWhite,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = VoltPureWhite,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.18f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Savings,
                                contentDescription = null,
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Total Commission Earned",
                                style = MaterialTheme.typography.labelMedium,
                                color = VoltPureWhite.copy(alpha = 0.9f),
                            )
                        }
                        Text(
                            text = formatRupees(userProfile.totalCommission),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = VoltCyanAccent,
                        )
                    }
                }
            }
        }

        // Add Balance Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Add Money to Wallet",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { raw ->
                            amountText = raw.filter { it.isDigit() || it == '.' }.take(8)
                        },
                        label = { Text("Enter Amount (₹)") },
                        prefix = {
                            Text(
                                text = "₹ ",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = VoltBlueDark,
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VoltBluePrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wallet_amount_input"),
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quick-select chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickAmounts) { amt ->
                            val isSelected = amountText == amt.toString()
                            FilterChip(
                                selected = isSelected,
                                onClick = { amountText = amt.toString() },
                                label = {
                                    Text(
                                        text = "+${formatRupeesInt(amt)}",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VoltBlueContainer,
                                    selectedLabelColor = VoltBluePrimary,
                                ),
                                modifier = Modifier.testTag("quick_chip_$amt"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Select Payment Method",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // UPI Grid (2x2)
                    UpiApp.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { app ->
                                val selected = !useQrMode && selectedUpi == app
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) VoltBlueContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) VoltBluePrimary else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(58.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            useQrMode = false
                                            selectedUpi = app
                                        }
                                        .testTag("upi_option_${app.name.lowercase()}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        OperatorBadge(
                                            label = app.shortCode,
                                            brandColor = app.brandColor,
                                            size = 34.dp,
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = app.displayName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = VoltBluePrimary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // QR Code Scan Option
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (useQrMode) VoltBlueContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            width = if (useQrMode) 1.5.dp else 1.dp,
                            color = if (useQrMode) VoltBluePrimary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                useQrMode = true
                                selectedUpi = null
                            }
                            .testTag("upi_option_qr"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCode2,
                                contentDescription = "QR Code",
                                tint = VoltBlueDark,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Pay via UPI QR Code",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Generate QR & scan from any UPI app",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (useQrMode) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = VoltBluePrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val parsed = amountText.toDoubleOrNull() ?: 0.0
                            if (parsed < 10.0) {
                                onEmitMessage("Minimum amount to add is ₹10.")
                                return@Button
                            }
                            if (useQrMode) {
                                showQrDialog = true
                            } else {
                                val app = selectedUpi ?: UpiApp.PHONEPE
                                onAddMoney(parsed, app.displayName, app)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("proceed_add_money_button"),
                    ) {
                        Text(
                            text = if (useQrMode) "Generate UPI QR Code" else "Proceed to Add Money",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = VoltSuccess,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "100% Secure • Instant Wallet Credit",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
        }

        // Ledger Header & Filter Chips
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "Wallet Ledger / Passbook",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filterOptions) { option ->
                        FilterChip(
                            selected = ledgerFilter == option,
                            onClick = { ledgerFilter = option },
                            label = { Text(option) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VoltBluePrimary,
                                selectedLabelColor = VoltPureWhite,
                            ),
                            modifier = Modifier.testTag("ledger_filter_${option.lowercase()}"),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column {
                    if (filteredTransactions.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No $ledgerFilter entries found.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        filteredTransactions.forEachIndexed { index, tx ->
                            TransactionRowItem(tx = tx)
                            if (index < filteredTransactions.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    thickness = 0.6.dp,
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQrDialog) {
        val parsed = amountText.toDoubleOrNull() ?: 500.0
        UpiQrDialog(
            amount = parsed,
            upiId = "voltpe.wallet@okaxis",
            onDismiss = { showQrDialog = false },
            onSimulatePaid = {
                showQrDialog = false
                onAddMoney(parsed, "UPI QR Code", null)
            },
        )
    }
}
