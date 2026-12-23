package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.local.UserAccountEntity
import com.example.ui.LocalAppStrings
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepBlueDark
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.components.LegalDocType
import com.example.ui.components.LegalFooterLinks
import com.example.ui.components.SafetyLegalDialog
import com.example.ui.util.AuthOtpRequestResult
import com.example.ui.util.AuthVerifyResult
import com.example.ui.util.TrialPolicy

enum class AuthGateMode {
    OPTIONS,
    SIGN_IN,
    REGISTER_PARENT,
    REGISTER_DRIVER,
    REGISTER_HOTEL,
    FORGOT_PASSWORD
}

@Composable
fun WelcomeGateScreen(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onContinueGuest: () -> Unit,
    onRequestRegisterOtp: suspend (
        role: String,
        fullName: String,
        phone: String,
        email: String,
        cnic: String,
        homeAddress: String,
        photoPath: String,
        cnicPhotoPath: String,
        password: String
    ) -> AuthOtpRequestResult,
    onVerifyRegisterOtp: suspend (email: String, code: String) -> AuthVerifyResult,
    onRequestLoginOtp: suspend (email: String, password: String) -> AuthOtpRequestResult,
    onVerifyLoginOtp: suspend (email: String, code: String) -> AuthVerifyResult,
    onRequestResetOtp: suspend (email: String) -> AuthOtpRequestResult,
    onVerifyResetOtpAndSetPassword: suspend (email: String, code: String, newPassword: String) -> AuthVerifyResult,
    onAuthSuccess: (account: UserAccountEntity, isNewAccount: Boolean) -> Unit,
    onPasswordResetSuccess: () -> Unit,
    initialMode: AuthGateMode = AuthGateMode.OPTIONS,
    canReturnToGuest: Boolean = false,
    onBackToGuest: () -> Unit = onContinueGuest,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    var mode by remember(initialMode) { mutableStateOf(initialMode) }
    var openLegalDoc by remember { mutableStateOf<LegalDocType?>(null) }

    BackHandler(enabled = canReturnToGuest || mode != AuthGateMode.OPTIONS) {
        when {
            mode == AuthGateMode.FORGOT_PASSWORD -> mode = AuthGateMode.SIGN_IN
            mode != AuthGateMode.OPTIONS -> mode = AuthGateMode.OPTIONS
            canReturnToGuest -> onBackToGuest()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (canReturnToGuest) {
                TextButton(
                    onClick = onBackToGuest,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .testTag("gate_back_to_guest_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Guest browsing",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Back to Guest Mode", fontWeight = FontWeight.SemiBold)
                }
            }
            // Top Bar: Brand + Language Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DeepBlue,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Text(
                        text = s.appTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                // English | اردو Switcher
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = "Language",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(16.dp)
                        )
                        AppLanguage.entries.forEach { lang ->
                            val selected = lang == currentLanguage
                            Surface(
                                onClick = { onSelectLanguage(lang) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) DeepBlue else Color.Transparent,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("gate_lang_${lang.code}")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = lang.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Hero Visual
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(DeepBlue)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_hyderabad),
                    contentDescription = s.welcomeHeadline,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    DeepBlueDark.copy(alpha = 0.28f),
                                    DeepBlueDark.copy(alpha = 0.90f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Emerald
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Safe Login • Email OTP 2FA",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Text(
                        text = s.welcomeHeadline,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Surface(
                color = Color(0xFFFEF3C7),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "🎉 ${TrialPolicy.LAUNCH_BANNER_TEXT}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF92400E),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }

            Text(
                text = "Every Passenger, Driver & Hotel account is protected with Password + 6-digit Email OTP so no one can hijack your profile.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Start
            )

            AnimatedVisibility(visible = mode == AuthGateMode.OPTIONS) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Returning users Sign In button
                    Button(
                        onClick = { mode = AuthGateMode.SIGN_IN },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("gate_signin_button")
                    ) {
                        Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Safe Login (Existing Account • Email OTP)", fontWeight = FontWeight.Bold)
                    }

                    // 1. New Passenger / Parent Option
                    RoleEntryCard(
                        title = s.roleParent,
                        description = "Create a locked Passenger profile with Password + Email OTP. Details go privately to Admin.",
                        badgeText = "Email OTP",
                        icon = Icons.Rounded.Person,
                        accentColor = DeepBlue,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        testTag = "gate_passenger_option_card",
                        onClick = { mode = AuthGateMode.REGISTER_PARENT }
                    )

                    // 2. New Driver Option
                    RoleEntryCard(
                        title = s.roleDriver,
                        description = "Protect your school van, car, Hiace, rickshaw or bike rider profile with Email OTP.",
                        badgeText = "Email OTP",
                        icon = Icons.Rounded.DirectionsBus,
                        accentColor = Emerald,
                        containerColor = EmeraldContainer,
                        testTag = "gate_driver_option_card",
                        onClick = { mode = AuthGateMode.REGISTER_DRIVER }
                    )

                    // 3. New Hotel / Restaurant Option
                    RoleEntryCard(
                        title = "Hotel & Restaurant",
                        description = "Share your food idea, upload menu photos, prices & delivery time with Email OTP.",
                        badgeText = "Menu Upload",
                        icon = Icons.Rounded.Restaurant,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        testTag = "gate_hotel_option_card",
                        onClick = { mode = AuthGateMode.REGISTER_HOTEL }
                    )

                    // 3. Guest Option (read-only browse)
                    RoleEntryCard(
                        title = s.continueAsGuest,
                        description = "Browse rides and route maps only. Profile access requires Safe Login.",
                        badgeText = "Browse Only",
                        icon = Icons.Rounded.PersonOutline,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        testTag = "gate_guest_option_card",
                        onClick = onContinueGuest
                    )

                    OutlinedButton(
                        onClick = onContinueGuest,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("gate_guest_button")
                    ) {
                        Text(s.continueAsGuest, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            AnimatedVisibility(visible = mode == AuthGateMode.SIGN_IN) {
                SafeSignInCard(
                    onBack = { mode = AuthGateMode.OPTIONS },
                    onForgotPassword = { mode = AuthGateMode.FORGOT_PASSWORD },
                    onRequestLoginOtp = onRequestLoginOtp,
                    onVerifyLoginOtp = onVerifyLoginOtp,
                    onSignedIn = { account -> onAuthSuccess(account, false) }
                )
            }

            AnimatedVisibility(visible = mode == AuthGateMode.FORGOT_PASSWORD) {
                SafeForgotPasswordCard(
                    onBackToSignIn = { mode = AuthGateMode.SIGN_IN },
                    onRequestResetOtp = onRequestResetOtp,
                    onVerifyResetOtpAndSetPassword = onVerifyResetOtpAndSetPassword,
                    onPasswordResetSuccess = {
                        onPasswordResetSuccess()
                        mode = AuthGateMode.SIGN_IN
                    }
                )
            }

            AnimatedVisibility(
                visible = mode == AuthGateMode.REGISTER_PARENT ||
                    mode == AuthGateMode.REGISTER_DRIVER ||
                    mode == AuthGateMode.REGISTER_HOTEL
            ) {
                SafeRegisterCard(
                    initialRole = when (mode) {
                        AuthGateMode.REGISTER_DRIVER -> "DRIVER"
                        AuthGateMode.REGISTER_HOTEL -> "HOTEL"
                        else -> "PARENT"
                    },
                    onBack = { mode = AuthGateMode.OPTIONS },
                    onSwitchToSignIn = { mode = AuthGateMode.SIGN_IN },
                    onRequestRegisterOtp = onRequestRegisterOtp,
                    onVerifyRegisterOtp = onVerifyRegisterOtp,
                    onAccountCreated = { account -> onAuthSuccess(account, true) }
                )
            }

            LegalFooterLinks(onOpenDoc = { openLegalDoc = it })
        }
    }

    openLegalDoc?.let { doc ->
        SafetyLegalDialog(docType = doc, onDismiss = { openLegalDoc = null })
    }
}

@Composable
private fun RoleEntryCard(
    title: String,
    description: String,
    badgeText: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.3.dp, accentColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = containerColor,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = badgeText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                }
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
