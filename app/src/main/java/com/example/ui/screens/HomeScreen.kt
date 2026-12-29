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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.NotificationItem
import com.example.data.model.PromoOffer
import com.example.data.model.TransactionRecord
import com.example.data.model.UserProfile
import com.example.data.repository.SampleCatalog
import com.example.ui.components.TransactionRowItem
import com.example.ui.components.WalletBalanceHeroCard
import com.example.ui.navigation.Routes
import com.example.ui.theme.VoltBlueContainer
import com.example.ui.theme.VoltBlueDark
import com.example.ui.theme.VoltBluePrimary
import com.example.ui.theme.VoltCyanAccent
import com.example.ui.theme.VoltError
import com.example.ui.theme.VoltPureWhite
import com.example.ui.theme.VoltSuccess
import com.example.ui.theme.VoltWarning

private data class ServiceAction(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconTint: Color,
    val containerColor: Color,
    val route: String,
    val testTag: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userProfile: UserProfile,
    transactions: List<TransactionRecord>,
    notifications: List<NotificationItem>,
    unreadCount: Int,
    balanceHidden: Boolean,
    onToggleBalanceVisibility: () -> Unit,
    onNavigate: (String) -> Unit,
    onMarkNotificationsRead: () -> Unit,
) {
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val services = remember {
        listOf(
            ServiceAction(
                title = "Mobile Recharge",
                subtitle = "Prepaid & Postpaid",
                icon = Icons.Rounded.PhoneAndroid,
                iconTint = VoltBluePrimary,
                containerColor = VoltBlueContainer,
                route = Routes.MOBILE_RECHARGE,
                testTag = "service_mobile_recharge",
            ),
            ServiceAction(
                title = "DTH Recharge",
                subtitle = "All Operators",
                icon = Icons.Rounded.Tv,
                iconTint = Color(0xFF0284C7),
                containerColor = Color(0xFFE0F2FE),
                route = Routes.DTH_RECHARGE,
                testTag = "service_dth_recharge",
            ),
            ServiceAction(
                title = "Add Balance",
                subtitle = "Instant UPI / QR",
                icon = Icons.Rounded.AccountBalanceWallet,
                iconTint = VoltSuccess,
                containerColor = Color(0xFFECFDF5),
                route = Routes.WALLET,
                testTag = "service_add_balance",
            ),
            ServiceAction(
                title = "Refer & Earn",
                subtitle = "Flat ₹50 Bonus",
                icon = Icons.Rounded.CardGiftcard,
                iconTint = Color(0xFF7C3AED),
                containerColor = Color(0xFFF3E8FF),
                route = Routes.REFER,
                testTag = "service_refer_earn",
            ),
            ServiceAction(
                title = "Commission Chart",
                subtitle = "Up to 3.5% Margin",
                icon = Icons.Rounded.BarChart,
                iconTint = VoltWarning,
                containerColor = Color(0xFFFFFBEB),
                route = Routes.COMMISSION_CHART,
                testTag = "service_commission_chart",
            ),
            ServiceAction(
                title = "Transaction History",
                subtitle = "Full Passbook",
                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                iconTint = Color(0xFF0F766E),
                containerColor = Color(0xFFCCFBF1),
                route = Routes.TRANSACTION_HISTORY,
                testTag = "service_tx_history",
            ),
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        // Top Header with User Avatar, Name & Notification Bell
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val avatarPreview = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_user_avatar)
                    } else null

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(2.dp, VoltBlueContainer, CircleShape)
                            .clickable { onNavigate(Routes.PROFILE) }
                            .testTag("home_profile_avatar"),
                    ) {
                        AsyncImage(
                            model = R.drawable.img_user_avatar,
                            contentDescription = "User profile avatar",
                            placeholder = avatarPreview,
                            error = avatarPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Namaste, Welcome Back",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = userProfile.fullName,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = VoltBlueDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    IconButton(
                        onClick = {
                            showNotificationsSheet = true
                            onMarkNotificationsRead()
                        },
                        modifier = Modifier.testTag("home_notification_bell"),
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge(containerColor = VoltError) {
                                        Text(
                                            text = unreadCount.toString(),
                                            color = VoltPureWhite,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    }
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Notifications",
                                tint = VoltBlueDark,
                            )
                        }
                    }
                }
            }
        }

        // Wallet Balance Hero Card
        item {
            WalletBalanceHeroCard(
                balance = userProfile.walletBalance,
                commission = userProfile.totalCommission,
                hidden = balanceHidden,
                onToggleVisibility = onToggleBalanceVisibility,
                onAddMoney = { onNavigate(Routes.WALLET) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            )
        }

        // Promotional Offer Banner Slider
        item {
            PromoBannerSlider(
                offers = SampleCatalog.promoOffers,
                onOfferClick = { route -> onNavigate(route) },
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Services Section Title
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Quick Services",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = VoltBlueContainer,
                ) {
                    Text(
                        text = "0% Fee",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = VoltBluePrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // 2x3 Main Services Grid
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    services.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            rowItems.forEach { service ->
                                ServiceGridTile(
                                    service = service,
                                    onClick = { onNavigate(service.route) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
        }

        // Recent Transactions Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                TextButton(
                    onClick = { onNavigate(Routes.TRANSACTION_HISTORY) },
                    modifier = Modifier.testTag("home_view_all_tx"),
                ) {
                    Text(
                        text = "View All",
                        style = MaterialTheme.typography.labelLarge,
                        color = VoltBluePrimary,
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = VoltBluePrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Recent Transactions Card List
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
                    val previewList = transactions.take(4)
                    if (previewList.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Your transactions will appear here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        previewList.forEachIndexed { index, tx ->
                            TransactionRowItem(
                                tx = tx,
                                onClick = { onNavigate(Routes.TRANSACTION_HISTORY) },
                            )
                            if (index < previewList.lastIndex) {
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

    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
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
                    text = "Notifications",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(14.dp))
                notifications.forEachIndexed { index, item ->
                    Column(modifier = Modifier.padding(vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = VoltBlueDark,
                            )
                            Text(
                                text = item.timeAgo,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (index < notifications.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun PromoBannerSlider(
    offers: List<PromoOffer>,
    onOfferClick: (String) -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { offers.size })
    val bannerPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_promo_cashback)
    } else null
    val referPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_refer_banner)
    } else null

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            val offer = offers[page]
            val imageRes = if (page == 2) R.drawable.img_refer_banner else R.drawable.img_promo_cashback
            val preview = if (page == 2) referPreview else bannerPreview

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onOfferClick(offer.actionRoute) }
                    .testTag("promo_banner_$page"),
            ) {
                AsyncImage(
                    model = imageRes,
                    contentDescription = "Promotional offer banner",
                    placeholder = preview,
                    error = preview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    VoltBlueDark.copy(alpha = 0.88f),
                                    VoltBluePrimary.copy(alpha = 0.55f),
                                    Color.Transparent,
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = VoltCyanAccent.copy(alpha = 0.92f),
                    ) {
                        Text(
                            text = offer.tag,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp,
                                letterSpacing = 0.5.sp,
                            ),
                            color = VoltBlueDark,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }

                    Column {
                        Text(
                            text = offer.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                lineHeight = 22.sp,
                            ),
                            color = VoltPureWhite,
                            maxLines = 2,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = offer.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = VoltPureWhite.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(0.75f),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(offers.size) { idx ->
                val active = pagerState.currentPage == idx
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (active) 20.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) VoltBluePrimary else VoltBluePrimary.copy(alpha = 0.25f)
                        ),
                )
            }
        }
    }
}

@Composable
private fun ServiceGridTile(
    service: ServiceAction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp)
            .testTag(service.testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(service.containerColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = service.icon,
                contentDescription = service.title,
                tint = service.iconTint,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = service.title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                lineHeight = 15.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = service.subtitle,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
