package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DthCustomerInfo
import com.example.data.model.DthOperator
import com.example.data.model.formatRupees
import com.example.data.model.formatRupeesInt
import com.example.data.repository.SampleCatalog
import com.example.ui.components.OperatorBadge
import com.example.ui.components.PinConfirmationDialog
import com.example.ui.components.VoltPeTopBar
import com.example.ui.theme.VoltBlueContainer
import com.example.ui.theme.VoltBlueDark
import com.example.ui.theme.VoltBluePrimary
import com.example.ui.theme.VoltSuccess
import com.example.ui.theme.VoltSuccessBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DthRechargeScreen(
    walletBalance: Double,
    expectedPin: String,
    customerInfo: DthCustomerInfo?,
    isLookingUp: Boolean,
    onBack: () -> Unit,
    onLookupCustomer: (DthOperator, String) -> Unit,
    onClearCustomer: () -> Unit,
    onConfirmRecharge: (DthOperator, String, Double) -> Unit,
    onEmitMessage: (String) -> Unit,
) {
    var selectedOperator by remember { mutableStateOf(DthOperator.TATA_PLAY) }
    var subscriberId by remember { mutableStateOf(DthOperator.TATA_PLAY.sampleSubscriberId) }
    var amountText by remember { mutableStateOf("350") }
    var showPlansSheet by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }

    val dthPlans = remember(selectedOperator) { SampleCatalog.dthPlansFor(selectedOperator) }
    val amountValue = amountText.toDoubleOrNull() ?: 0.0
    val estCashback = amountValue * selectedOperator.commissionPercent / 100.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        VoltPeTopBar(
            title = "DTH Recharge",
            subtitle = "Wallet: ${formatRupees(walletBalance)}",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Operator Selector Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Select DTH Operator",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(DthOperator.entries) { op ->
                                val selected = op == selectedOperator
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) VoltBlueContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    border = BorderStroke(
                                        width = if (selected) 1.8.dp else 1.dp,
                                        color = if (selected) VoltBluePrimary else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    modifier = Modifier
                                        .width(96.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            selectedOperator = op
                                            subscriberId = op.sampleSubscriberId
                                            onClearCustomer()
                                        }
                                        .padding(vertical = 12.dp, horizontal = 8.dp)
                                        .testTag("dth_op_${op.name.lowercase()}"),
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        OperatorBadge(op.shortCode, op.brandColor, 42.dp)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = op.displayName.replace(" Digital TV", ""),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (selected) VoltBlueDark else MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${op.commissionPercent}% CB",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = VoltSuccess,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Subscriber ID & Customer Info Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = subscriberId,
                            onValueChange = { raw ->
                                subscriberId = raw.filter { it.isDigit() }.take(12)
                                onClearCustomer()
                            },
                            label = { Text("Subscriber ID / Registered Mobile") },
                            placeholder = { Text("e.g., ${selectedOperator.sampleSubscriberId}") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.LiveTv,
                                    contentDescription = null,
                                    tint = selectedOperator.brandColor,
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
                                .testTag("dth_subscriber_input"),
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = { onLookupCustomer(selectedOperator, subscriberId) },
                            enabled = !isLookingUp,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, VoltBluePrimary.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("dth_check_info_button"),
                        ) {
                            if (isLookingUp) {
                                CircularProgressIndicator(
                                    color = VoltBluePrimary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Fetching Customer Info...")
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.PersonSearch,
                                    contentDescription = null,
                                    tint = VoltBluePrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Check Customer Info", color = VoltBluePrimary)
                            }
                        }

                        AnimatedVisibility(visible = customerInfo != null) {
                            customerInfo?.let { info ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = VoltSuccessBg,
                                    border = BorderStroke(1.dp, VoltSuccess.copy(alpha = 0.3f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = VoltSuccess,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = info.customerName,
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = VoltBlueDark,
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = VoltSuccess,
                                            ) {
                                                Text(
                                                    text = info.status,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Current Pack: ${info.currentPlan}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = "Monthly: ${formatRupeesInt(info.monthlyCharge)} • Next Due: ${info.balanceDueDate}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = VoltSuccess,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Amount & View DTH Plans Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Recharge Amount",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = VoltBlueContainer,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showPlansSheet = true }
                                    .testTag("view_dth_plans_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = VoltBluePrimary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "View DTH Plans",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = VoltBluePrimary,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { raw -> amountText = raw.filter { it.isDigit() }.take(5) },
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
                                .testTag("dth_amount_input"),
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Savings,
                                contentDescription = null,
                                tint = VoltSuccess,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Instant Cashback (${selectedOperator.commissionPercent}%): +${formatRupees(estCashback)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = VoltSuccess,
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = {
                                when {
                                    subscriberId.length < 6 -> onEmitMessage("Enter a valid Subscriber ID.")
                                    amountValue < 50.0 -> onEmitMessage("Minimum DTH recharge amount is ₹50.")
                                    amountValue > walletBalance -> onEmitMessage("Insufficient wallet balance. Please add money first.")
                                    else -> showPinDialog = true
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("dth_recharge_now_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Recharge Now • ${if (amountValue > 0) formatRupeesInt(amountValue.toInt()) else "₹0"}",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPlansSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPlansSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
            ) {
                Text(
                    text = "${selectedOperator.displayName} Plans",
                    style = MaterialTheme.typography.headlineMedium,
                    color = VoltBlueDark,
                )
                Spacer(modifier = Modifier.height(12.dp))
                dthPlans.forEachIndexed { idx, plan ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                amountText = plan.price.toString()
                                showPlansSheet = false
                            }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(plan.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${plan.channels} • ${plan.hdCount} • ${plan.validity}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = VoltBlueContainer,
                        ) {
                            Text(
                                text = formatRupeesInt(plan.price),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = VoltBluePrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                    if (idx < dthPlans.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }

    if (showPinDialog) {
        PinConfirmationDialog(
            title = selectedOperator.displayName,
            subtitle = "Subscriber ID: $subscriberId",
            amount = amountValue,
            expectedPin = expectedPin,
            onDismiss = { showPinDialog = false },
            onVerified = {
                showPinDialog = false
                onConfirmRecharge(selectedOperator, subscriberId, amountValue)
            },
        )
    }
}
