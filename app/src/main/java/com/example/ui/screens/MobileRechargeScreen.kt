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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MobileOperator
import com.example.data.model.PlanCategory
import com.example.data.model.RechargePlan
import com.example.data.model.detectOperatorFromNumber
import com.example.data.model.formatRupees
import com.example.data.model.formatRupeesInt
import com.example.data.repository.SampleCatalog
import com.example.ui.components.OperatorBadge
import com.example.ui.components.PinConfirmationDialog
import com.example.ui.components.VoltPeTopBar
import com.example.ui.theme.VoltBlueContainer
import com.example.ui.theme.VoltBlueDark
import com.example.ui.theme.VoltBluePrimary
import com.example.ui.theme.VoltPureWhite
import com.example.ui.theme.VoltSuccess
import com.example.ui.theme.VoltSuccessBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MobileRechargeScreen(
    walletBalance: Double,
    expectedPin: String,
    onBack: () -> Unit,
    onConfirmRecharge: (mobile: String, operator: MobileOperator, circle: String, plan: RechargePlan, isPostpaid: Boolean) -> Unit,
    onEmitMessage: (String) -> Unit,
) {
    var isPostpaid by remember { mutableStateOf(false) }
    var mobileNumber by remember { mutableStateOf("9830112233") }
    var operator by remember { mutableStateOf(MobileOperator.JIO) }
    var circle by remember { mutableStateOf("West Bengal") }
    var operatorMenuOpen by remember { mutableStateOf(false) }
    var circleMenuOpen by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(PlanCategory.POPULAR) }
    var selectedPlan by remember { mutableStateOf<RechargePlan?>(null) }
    var showContactsSheet by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }

    val allPlans = remember(operator) { SampleCatalog.mobilePlansFor(operator) }
    val filteredPlans = remember(allPlans, selectedCategory) {
        allPlans.filter { it.category == selectedCategory }
    }

    // Keep selected plan synced when operator changes
    val activePlan = selectedPlan?.takeIf { it.operator == operator } ?: filteredPlans.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        VoltPeTopBar(
            title = "Mobile Recharge",
            subtitle = "Wallet: ${formatRupees(walletBalance)}",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            // Prepaid / Postpaid + Mobile Number + Operator & Circle Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Prepaid / Postpaid toggle chips
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !isPostpaid,
                                onClick = { isPostpaid = false },
                                label = { Text("Prepaid") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VoltBluePrimary,
                                    selectedLabelColor = VoltPureWhite,
                                ),
                                modifier = Modifier.testTag("toggle_prepaid"),
                            )
                            FilterChip(
                                selected = isPostpaid,
                                onClick = { isPostpaid = true },
                                label = { Text("Postpaid") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VoltBluePrimary,
                                    selectedLabelColor = VoltPureWhite,
                                ),
                                modifier = Modifier.testTag("toggle_postpaid"),
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = mobileNumber,
                            onValueChange = { raw ->
                                val clean = raw.filter { it.isDigit() }.take(10)
                                mobileNumber = clean
                                if (clean.length >= 2) {
                                    operator = detectOperatorFromNumber(clean)
                                }
                            },
                            label = { Text("10-Digit Mobile Number") },
                            placeholder = { Text("Enter mobile number") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneAndroid,
                                    contentDescription = null,
                                    tint = VoltBluePrimary,
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showContactsSheet = true },
                                    modifier = Modifier.testTag("pick_contact_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Contacts,
                                        contentDescription = "Pick mobile number from contacts",
                                        tint = VoltBluePrimary,
                                    )
                                }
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
                                .testTag("recharge_mobile_input"),
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            // Operator Dropdown
                            ExposedDropdownMenuBox(
                                expanded = operatorMenuOpen,
                                onExpandedChange = { operatorMenuOpen = it },
                                modifier = Modifier.weight(1f),
                            ) {
                                OutlinedTextField(
                                    value = operator.displayName,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Operator") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.SimCard,
                                            contentDescription = null,
                                            tint = operator.brandColor,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = operatorMenuOpen) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                        .testTag("operator_dropdown"),
                                )
                                ExposedDropdownMenu(
                                    expanded = operatorMenuOpen,
                                    onDismissRequest = { operatorMenuOpen = false },
                                ) {
                                    MobileOperator.entries.forEach { op ->
                                        DropdownMenuItem(
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    OperatorBadge(op.shortCode, op.brandColor, 28.dp)
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(op.displayName)
                                                }
                                            },
                                            onClick = {
                                                operator = op
                                                operatorMenuOpen = false
                                            },
                                        )
                                    }
                                }
                            }

                            // Circle Dropdown
                            ExposedDropdownMenuBox(
                                expanded = circleMenuOpen,
                                onExpandedChange = { circleMenuOpen = it },
                                modifier = Modifier.weight(1f),
                            ) {
                                OutlinedTextField(
                                    value = circle,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Circle") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            tint = VoltBluePrimary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = circleMenuOpen) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                        .testTag("circle_dropdown"),
                                )
                                ExposedDropdownMenu(
                                    expanded = circleMenuOpen,
                                    onDismissRequest = { circleMenuOpen = false },
                                ) {
                                    SampleCatalog.telecomCircles.forEach { c ->
                                        DropdownMenuItem(
                                            text = { Text(c) },
                                            onClick = {
                                                circle = c
                                                circleMenuOpen = false
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        if (mobileNumber.length >= 2) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Savings,
                                    contentDescription = null,
                                    tint = VoltSuccess,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Auto-detected ${operator.displayName} • Earn ${if (isPostpaid) 1.0 else operator.commissionPercent}% cashback",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = VoltSuccess,
                                )
                            }
                        }
                    }
                }
            }

            // Browse Plans Header & Category Tabs
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Browse Plans",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val categories = PlanCategory.entries
                    val selectedIndex = categories.indexOf(selectedCategory)
                    SecondaryScrollableTabRow(
                        selectedTabIndex = selectedIndex,
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = VoltBluePrimary,
                        edgePadding = 16.dp,
                    ) {
                        categories.forEachIndexed { idx, cat ->
                            Tab(
                                selected = idx == selectedIndex,
                                onClick = {
                                    selectedCategory = cat
                                    selectedPlan = null
                                },
                                text = {
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (idx == selectedIndex) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                    )
                                },
                                modifier = Modifier.testTag("plan_tab_${cat.name.lowercase()}"),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // Plan Cards
            items(filteredPlans, key = { it.id }) { plan ->
                val isSelected = activePlan?.id == plan.id
                RechargePlanCard(
                    plan = plan,
                    selected = isSelected,
                    onClick = { selectedPlan = plan },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
        }

        // Sticky Bottom Summary & Pay from Wallet Bar
        AnimatedVisibility(visible = activePlan != null) {
            activePlan?.let { plan ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 10.dp,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = "${operator.displayName} • ${formatRupeesInt(plan.price)}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = VoltBlueDark,
                            )
                            Text(
                                text = "${plan.validity} • +${formatRupees(plan.cashbackAmount)} cashback",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = VoltSuccess,
                            )
                        }
                        Button(
                            onClick = {
                                val clean = mobileNumber.filter { it.isDigit() }
                                when {
                                    clean.length != 10 -> onEmitMessage("Please enter a valid 10-digit mobile number.")
                                    plan.price > walletBalance -> onEmitMessage("Insufficient wallet balance. Please add money first.")
                                    else -> showPinDialog = true
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("pay_from_wallet_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pay from Wallet", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }

    if (showContactsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showContactsSheet = false },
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
                    text = "Select Contact",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Choose a frequent number for quick recharge",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(14.dp))
                SampleCatalog.quickContacts.forEachIndexed { idx, (name, phone) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                mobileNumber = phone
                                operator = detectOperatorFromNumber(phone)
                                showContactsSheet = false
                            }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val op = detectOperatorFromNumber(phone)
                        OperatorBadge(op.shortCode, op.brandColor, 40.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "+91 $phone • ${op.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    if (idx < SampleCatalog.quickContacts.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }

    if (showPinDialog && activePlan != null) {
        PinConfirmationDialog(
            title = "${operator.displayName} ${if (isPostpaid) "Postpaid" else "Prepaid"}",
            subtitle = "$mobileNumber • $circle",
            amount = activePlan.price.toDouble(),
            expectedPin = expectedPin,
            onDismiss = { showPinDialog = false },
            onVerified = {
                showPinDialog = false
                onConfirmRecharge(mobileNumber, operator, circle, activePlan, isPostpaid)
            },
        )
    }
}

@Composable
private fun RechargePlanCard(
    plan: RechargePlan,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) VoltBlueContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.8.dp else 0.75.dp,
            color = if (selected) VoltBluePrimary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("plan_card_${plan.price}"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatRupeesInt(plan.price),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = VoltBlueDark,
                    )
                    if (plan.badge != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = VoltBluePrimary,
                        ) {
                            Text(
                                text = plan.badge,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = VoltPureWhite,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = VoltSuccessBg,
                    ) {
                        Text(
                            text = "₹${"%.2f".format(plan.cashbackAmount)} Cashback",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = VoltSuccess,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                    if (selected) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Selected plan",
                            tint = VoltBluePrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                PlanSpecColumn("Validity", plan.validity)
                PlanSpecColumn("Data", plan.data)
                PlanSpecColumn("Calls", plan.calls)
            }
        }
    }
}

@Composable
private fun PlanSpecColumn(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
