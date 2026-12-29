package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.VoltPeLogoMark
import com.example.ui.theme.VoltBlueContainer
import com.example.ui.theme.VoltBlueDark
import com.example.ui.theme.VoltBluePrimary
import com.example.ui.theme.VoltPureWhite
import com.example.ui.theme.VoltSuccess
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
    onSendOtp: (fullName: String?, mobile: String) -> Unit,
    onLoginWithPassword: (mobile: String, password: String) -> Unit,
    onVerifyOtp: (otp: String) -> Unit,
    onEmitMessage: (String) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Login, 1 = Sign Up
    var isOtpStep by remember { mutableStateOf(false) }

    // Login state
    var loginMobile by remember { mutableStateOf("9876543210") }
    var loginPassword by remember { mutableStateOf("voltpe123") }
    var loginPasswordVisible by remember { mutableStateOf(false) }
    var showForgotDialog by remember { mutableStateOf(false) }

    // Sign Up state
    var signUpName by remember { mutableStateOf("") }
    var signUpMobile by remember { mutableStateOf("") }
    var signUpPassword by remember { mutableStateOf("") }
    var signUpPasswordVisible by remember { mutableStateOf(false) }
    var signUpReferral by remember { mutableStateOf("") }

    var activeOtpMobile by remember { mutableStateOf("") }

    BackHandler(enabled = isOtpStep) {
        isOtpStep = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnimatedContent(
                targetState = isOtpStep,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "auth_step_transition",
            ) { showingOtp ->
                if (showingOtp) {
                    OtpVerificationContent(
                        mobileNumber = activeOtpMobile,
                        onBack = { isOtpStep = false },
                        onResend = {
                            onSendOtp(
                                if (selectedTab == 1) signUpName else null,
                                activeOtpMobile,
                            )
                        },
                        onVerify = onVerifyOtp,
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(modifier = Modifier.height(8.dp))

                        // Brand header
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            VoltPeLogoMark(size = 44.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "VoltPe",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = (-0.5).sp,
                                    ),
                                    color = VoltBlueDark,
                                )
                                Text(
                                    text = "Instant Recharges & Wallet",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val previewPainter = if (LocalInspectionMode.current) {
                            painterResource(R.drawable.img_auth_hero)
                        } else null

                        AsyncImage(
                            model = R.drawable.img_auth_hero,
                            contentDescription = "Secure fintech illustration",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth(0.68f)
                                .height(136.dp),
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = if (selectedTab == 0) "Welcome Back" else "Create Your Account",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (selectedTab == 0) {
                                "Sign in securely to manage recharges & wallet"
                            } else {
                                "Start earning assured cashback on every recharge"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Clean segmented tab switcher
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp),
                            ) {
                                AuthTabItem(
                                    label = "Login",
                                    selected = selectedTab == 0,
                                    onClick = { selectedTab = 0 },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("auth_tab_login"),
                                )
                                AuthTabItem(
                                    label = "Sign Up",
                                    selected = selectedTab == 1,
                                    onClick = { selectedTab = 1 },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("auth_tab_signup"),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        if (selectedTab == 0) {
                            // Login Form
                            IndianMobileField(
                                value = loginMobile,
                                onValueChange = { loginMobile = it },
                                testTag = "login_mobile_input",
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedTextField(
                                value = loginPassword,
                                onValueChange = { loginPassword = it },
                                label = { Text("Password") },
                                placeholder = { Text("Enter your password") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = VoltBluePrimary,
                                    )
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { loginPasswordVisible = !loginPasswordVisible },
                                    ) {
                                        Icon(
                                            imageVector = if (loginPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = "Toggle password visibility",
                                        )
                                    }
                                },
                                visualTransformation = if (loginPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = authFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_password_input"),
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                TextButton(
                                    onClick = { showForgotDialog = true },
                                    modifier = Modifier.testTag("forgot_password_button"),
                                ) {
                                    Text(
                                        text = "Forgot Password?",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = VoltBluePrimary,
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Button(
                                onClick = { onLoginWithPassword(loginMobile, loginPassword) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("login_submit_button"),
                            ) {
                                Text("Login", style = MaterialTheme.typography.titleMedium)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedButton(
                                onClick = {
                                    val clean = loginMobile.filter { it.isDigit() }
                                    if (clean.length != 10) {
                                        onEmitMessage("Enter a valid 10-digit mobile number first.")
                                    } else {
                                        activeOtpMobile = clean
                                        onSendOtp(null, clean)
                                        isOtpStep = true
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, VoltBluePrimary.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = VoltBluePrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("login_with_otp_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Sms,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Login with OTP", style = MaterialTheme.typography.labelLarge)
                            }
                        } else {
                            // Sign Up Form
                            OutlinedTextField(
                                value = signUpName,
                                onValueChange = { signUpName = it },
                                label = { Text("Full Name") },
                                placeholder = { Text("Enter your full name") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = VoltBluePrimary,
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = authFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("signup_name_input"),
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            IndianMobileField(
                                value = signUpMobile,
                                onValueChange = { signUpMobile = it },
                                testTag = "signup_mobile_input",
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedTextField(
                                value = signUpPassword,
                                onValueChange = { signUpPassword = it },
                                label = { Text("Create Password") },
                                placeholder = { Text("Min 6 characters") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = VoltBluePrimary,
                                    )
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { signUpPasswordVisible = !signUpPasswordVisible },
                                    ) {
                                        Icon(
                                            imageVector = if (signUpPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = "Toggle password visibility",
                                        )
                                    }
                                },
                                visualTransformation = if (signUpPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = authFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("signup_password_input"),
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedTextField(
                                value = signUpReferral,
                                onValueChange = { signUpReferral = it.uppercase().take(10) },
                                label = { Text("Referral Code (Optional)") },
                                placeholder = { Text("e.g., WIN500") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.CardGiftcard,
                                        contentDescription = null,
                                        tint = VoltBluePrimary,
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = authFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("signup_referral_input"),
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = {
                                    val clean = signUpMobile.filter { it.isDigit() }
                                    when {
                                        signUpName.trim().length < 2 -> onEmitMessage("Please enter your full name.")
                                        clean.length != 10 -> onEmitMessage("Please enter a valid 10-digit mobile number.")
                                        signUpPassword.length < 4 -> onEmitMessage("Please create a password (min 4 characters).")
                                        else -> {
                                            activeOtpMobile = clean
                                            onSendOtp(signUpName.trim(), clean)
                                            isOtpStep = true
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("signup_send_otp_button"),
                            ) {
                                Text("Send 6-Digit OTP", style = MaterialTheme.typography.titleMedium)
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        // Security trust badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = VoltSuccess,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "256-bit SSL Encrypted • Secured by VoltPe",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }

    if (showForgotDialog) {
        var resetPhone by remember { mutableStateOf(loginMobile) }
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            title = { Text("Reset Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter your registered 10-digit mobile number to receive a password reset OTP.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    IndianMobileField(
                        value = resetPhone,
                        onValueChange = { resetPhone = it },
                        testTag = "reset_mobile_input",
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = resetPhone.filter { it.isDigit() }
                        if (clean.length == 10) {
                            showForgotDialog = false
                            activeOtpMobile = clean
                            onSendOtp(null, clean)
                            isOtpStep = true
                        } else {
                            onEmitMessage("Enter a valid 10-digit number.")
                        }
                    },
                ) {
                    Text("Send OTP")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun AuthTabItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) VoltPureWhite else MaterialTheme.colorScheme.surfaceVariant,
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) VoltBluePrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun IndianMobileField(
    value: String,
    onValueChange: (String) -> Unit,
    testTag: String,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw -> onValueChange(raw.filter { it.isDigit() }.take(10)) },
        label = { Text("Mobile Number") },
        placeholder = { Text("10-digit mobile number") },
        leadingIcon = {
            Row(
                modifier = Modifier.padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhoneAndroid,
                    contentDescription = null,
                    tint = VoltBluePrimary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "+91",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = VoltBlueDark,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(22.dp)
                        .background(MaterialTheme.colorScheme.outline),
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = authFieldColors(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    )
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = VoltBluePrimary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedLabelColor = VoltBluePrimary,
    focusedContainerColor = VoltPureWhite,
    unfocusedContainerColor = VoltPureWhite,
)

@Composable
private fun OtpVerificationContent(
    mobileNumber: String,
    onBack: () -> Unit,
    onResend: () -> Unit,
    onVerify: (String) -> Unit,
) {
    val digits = remember { mutableStateListOf("", "", "", "", "", "") }
    val focusRequesters = remember { List(6) { FocusRequester() } }
    var secondsLeft by remember { mutableIntStateOf(30) }

    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    LaunchedEffect(Unit) {
        focusRequesters[0].requestFocus()
    }

    val combinedOtp = digits.joinToString("")

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("otp_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(VoltBlueContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Sms,
                contentDescription = null,
                tint = VoltBluePrimary,
                modifier = Modifier.size(34.dp),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Enter 6-Digit OTP",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "We sent a verification code to",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "+91 ${mobileNumber.chunked(5).joinToString(" ")}",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = VoltBlueDark,
        )

        Spacer(modifier = Modifier.height(28.dp))

        // 6 separate digit boxes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            for (i in 0 until 6) {
                val value = digits[i]
                val isFocusedOrNext = (value.isEmpty() && digits.take(i).all { it.isNotEmpty() })
                BasicTextField(
                    value = value,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() }
                        when {
                            cleaned.length >= 6 -> {
                                cleaned.take(6).forEachIndexed { idx, ch ->
                                    digits[idx] = ch.toString()
                                }
                                focusRequesters[5].requestFocus()
                            }
                            cleaned.length == 1 -> {
                                digits[i] = cleaned
                                if (i < 5) focusRequesters[i + 1].requestFocus()
                            }
                            cleaned.isEmpty() -> {
                                digits[i] = ""
                                if (i > 0) focusRequesters[i - 1].requestFocus()
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.headlineMedium.copy(
                        color = VoltBlueDark,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                    ),
                    cursorBrush = SolidColor(VoltBluePrimary),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .size(width = 48.dp, height = 56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (value.isNotEmpty()) VoltBlueContainer.copy(alpha = 0.5f)
                                    else VoltPureWhite
                                )
                                .border(
                                    width = if (value.isNotEmpty() || isFocusedOrNext) 2.dp else 1.2.dp,
                                    color = if (value.isNotEmpty() || isFocusedOrNext) VoltBluePrimary else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(14.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            innerTextField()
                        }
                    },
                    modifier = Modifier
                        .focusRequester(focusRequesters[i])
                        .testTag("otp_box_$i"),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick helper chip for instant demo testing
        TextButton(
            onClick = {
                "123456".forEachIndexed { idx, ch -> digits[idx] = ch.toString() }
            },
            modifier = Modifier.testTag("autofill_demo_otp_button"),
        ) {
            Text(
                text = "Auto-fill Demo OTP (123456)",
                style = MaterialTheme.typography.labelMedium,
                color = VoltBluePrimary,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 30-second countdown timer & Resend OTP
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (secondsLeft > 0) {
                Text(
                    text = "Resend OTP in ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "00:${secondsLeft.toString().padStart(2, '0')}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = VoltBluePrimary,
                )
            } else {
                Text(
                    text = "Didn't receive code? ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(
                    onClick = {
                        secondsLeft = 30
                        onResend()
                    },
                    modifier = Modifier.testTag("resend_otp_button"),
                ) {
                    Text(
                        text = "Resend OTP",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = VoltBluePrimary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { onVerify(combinedOtp) },
            enabled = combinedOtp.length == 6,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("otp_verify_button"),
        ) {
            Text("Verify & Continue", style = MaterialTheme.typography.titleMedium)
        }
    }
}
