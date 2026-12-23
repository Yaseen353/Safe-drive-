package com.example.ui.util

import com.example.data.SafeRideRepository
import com.example.data.local.SecurityAlertEntity
import com.example.data.local.UserAccountEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed class AuthOtpRequestResult {
    data class SentToInbox(
        val maskedEmail: String,
        val expiresAtMs: Long,
        val resendAvailableAtMs: Long
    ) : AuthOtpRequestResult()

    data class PreviewMode(
        val maskedEmail: String,
        val previewCode: String,
        val notice: String,
        val expiresAtMs: Long,
        val resendAvailableAtMs: Long
    ) : AuthOtpRequestResult()

    data class Error(val message: String) : AuthOtpRequestResult()
}

sealed class AuthVerifyResult {
    data class Success(val account: UserAccountEntity) : AuthVerifyResult()
    data class Error(val message: String, val isLockedOut: Boolean = false) : AuthVerifyResult()
}

private data class PendingRegistration(
    val email: String,
    val role: String,
    val fullName: String,
    val phoneNumber: String,
    val cnicNumber: String,
    val homeAddress: String,
    val photoPath: String,
    val cnicPhotoPath: String,
    val passwordHash: String,
    val otpHash: String,
    val expiresAtMs: Long,
    val lastSentAtMs: Long,
    val failedAttempts: Int
)

class SafeAuthController(private val repository: SafeRideRepository) {
    private val pendingRegMutex = Mutex()
    private val pendingRegistrations = mutableMapOf<String, PendingRegistration>()

    suspend fun requestRegistrationOtp(
        role: String,
        fullName: String,
        phoneNumber: String,
        email: String,
        cnicNumber: String,
        homeAddress: String,
        photoPath: String,
        cnicPhotoPath: String,
        password: String
    ): AuthOtpRequestResult {
        val cleanEmail = EmailOtpAuthService.normalizeEmail(email)
        if (fullName.trim().length < 2) {
            return AuthOtpRequestResult.Error("Please enter your full name.")
        }
        if (phoneNumber.filter { it.isDigit() }.length < 10) {
            return AuthOtpRequestResult.Error("Please enter a valid phone number.")
        }
        if (!EmailOtpAuthService.isValidEmail(cleanEmail)) {
            return AuthOtpRequestResult.Error("Please enter a valid email address to receive your OTP.")
        }
        if (role == "DRIVER" && cnicNumber.filter { it.isDigit() }.length < 11) {
            return AuthOtpRequestResult.Error("Please enter your valid CNIC number for Driver registration.")
        }
        if (password.length < EmailOtpAuthService.MIN_PASSWORD_LENGTH) {
            return AuthOtpRequestResult.Error("Password must be at least ${EmailOtpAuthService.MIN_PASSWORD_LENGTH} characters.")
        }

        val existing = repository.getAccountByEmail(cleanEmail)
        if (existing != null) {
            return AuthOtpRequestResult.Error("An account with this email already exists. Please use Sign In instead.")
        }

        val now = System.currentTimeMillis()
        pendingRegMutex.withLock {
            val prev = pendingRegistrations[cleanEmail]
            if (prev != null && now - prev.lastSentAtMs < EmailOtpAuthService.RESEND_COOLDOWN_MS) {
                val wait = EmailOtpAuthService.formatCountdown(EmailOtpAuthService.RESEND_COOLDOWN_MS - (now - prev.lastSentAtMs))
                return AuthOtpRequestResult.Error("Please wait $wait before requesting another OTP.")
            }
        }

        val otpCode = EmailOtpAuthService.generateSixDigitOtp()
        val expiresAt = now + EmailOtpAuthService.OTP_EXPIRY_MS
        val delivery = EmailOtpAuthService.sendLoginOtpEmail(
            toEmail = cleanEmail,
            userName = fullName.trim(),
            otpCode = otpCode,
            purpose = "REGISTER"
        )
        if (delivery is OtpDeliveryResult.Failed) {
            return AuthOtpRequestResult.Error(delivery.errorMessage)
        }

        val passwordHash = withContext(Dispatchers.Default) {
            EmailOtpAuthService.hashPassword(password)
        }
        val otpHash = EmailOtpAuthService.hashOtp(otpCode)
        pendingRegMutex.withLock {
            pendingRegistrations[cleanEmail] = PendingRegistration(
                email = cleanEmail,
                role = role,
                fullName = fullName.trim(),
                phoneNumber = phoneNumber.trim(),
                cnicNumber = cnicNumber.trim(),
                homeAddress = homeAddress.trim(),
                photoPath = photoPath,
                cnicPhotoPath = cnicPhotoPath,
                passwordHash = passwordHash,
                otpHash = otpHash,
                expiresAtMs = expiresAt,
                lastSentAtMs = now,
                failedAttempts = 0
            )
        }

        val masked = EmailOtpAuthService.maskEmail(cleanEmail)
        val resendAt = now + EmailOtpAuthService.RESEND_COOLDOWN_MS
        return when (delivery) {
            is OtpDeliveryResult.SentToInbox -> AuthOtpRequestResult.SentToInbox(masked, expiresAt, resendAt)
            is OtpDeliveryResult.PreviewMode -> AuthOtpRequestResult.PreviewMode(masked, delivery.previewCode, delivery.notice, expiresAt, resendAt)
            is OtpDeliveryResult.Failed -> AuthOtpRequestResult.Error(delivery.errorMessage)
        }
    }

    suspend fun verifyRegistrationOtp(email: String, enteredCode: String): AuthVerifyResult {
        val cleanEmail = EmailOtpAuthService.normalizeEmail(email)
        val now = System.currentTimeMillis()
        val pending = pendingRegMutex.withLock { pendingRegistrations[cleanEmail] }
            ?: return AuthVerifyResult.Error("No pending registration found. Please tap Send OTP again.")

        if (now > pending.expiresAtMs) {
            pendingRegMutex.withLock { pendingRegistrations.remove(cleanEmail) }
            return AuthVerifyResult.Error("OTP expired. Please request a new verification code.")
        }

        if (!EmailOtpAuthService.verifyOtp(enteredCode, pending.otpHash)) {
            val attempts = pending.failedAttempts + 1
            if (attempts >= EmailOtpAuthService.MAX_FAILED_ATTEMPTS) {
                pendingRegMutex.withLock { pendingRegistrations.remove(cleanEmail) }
                return AuthVerifyResult.Error("Too many wrong OTP attempts. Registration cancelled — please start again.", isLockedOut = true)
            } else {
                pendingRegMutex.withLock {
                    pendingRegistrations[cleanEmail] = pending.copy(failedAttempts = attempts)
                }
                val left = EmailOtpAuthService.MAX_FAILED_ATTEMPTS - attempts
                return AuthVerifyResult.Error("Wrong OTP code. $left attempt(s) remaining.")
            }
        }

        if (repository.getAccountByEmail(cleanEmail) != null) {
            pendingRegMutex.withLock { pendingRegistrations.remove(cleanEmail) }
            return AuthVerifyResult.Error("This email is already registered. Please Sign In.")
        }

        val safeName = InputSanitizer.sanitizeText(pending.fullName, 80)
        val safePhone = InputSanitizer.sanitizePhone(pending.phoneNumber)
        val safeCnic = InputSanitizer.sanitizeText(pending.cnicNumber, 24)
        val safeAddress = InputSanitizer.sanitizeText(pending.homeAddress, 200)
        val account = UserAccountEntity(
            email = pending.email,
            role = pending.role,
            fullName = safeName,
            phoneNumber = safePhone,
            cnicNumber = safeCnic,
            homeAddress = safeAddress,
            photoPath = pending.photoPath,
            cnicPhotoPath = pending.cnicPhotoPath,
            passwordHash = pending.passwordHash,
            isEmailVerified = true,
            lastLoginAt = now,
            lastLoginSummary = "Email OTP + Password verified • 30-Day Free Trial activated",
            walletBalancePkr = 0,
            trialStartedAt = now,
            trialEndsAt = now + TrialPolicy.FREE_TRIAL_MS,
            trialEnabled = true,
            encryptedPhone = WalletLedgerCrypto.encryptSensitiveField(safePhone),
            encryptedCnic = WalletLedgerCrypto.encryptSensitiveField(safeCnic),
            createdAt = now
        )
        val id = repository.insertAccount(account)
        pendingRegMutex.withLock { pendingRegistrations.remove(cleanEmail) }
        return AuthVerifyResult.Success(account.copy(id = id))
    }

    suspend fun requestLoginOtp(email: String, password: String): AuthOtpRequestResult {
        val cleanEmail = EmailOtpAuthService.normalizeEmail(email)
        if (!EmailOtpAuthService.isValidEmail(cleanEmail)) {
            return AuthOtpRequestResult.Error("Please enter a valid email address.")
        }
        if (password.isBlank()) {
            return AuthOtpRequestResult.Error("Please enter your password.")
        }

        val account = repository.getAccountByEmail(cleanEmail)
            ?: return AuthOtpRequestResult.Error("Invalid email or password.")

        val now = System.currentTimeMillis()
        if (account.isFrozen) {
            return AuthOtpRequestResult.Error("This account has been temporarily frozen by FairGo Security for your protection. Please contact Support.")
        }
        if (account.lockedUntilAt > now) {
            val wait = EmailOtpAuthService.formatCountdown(account.lockedUntilAt - now)
            return AuthOtpRequestResult.Error("Account temporarily locked for security. Try again in $wait.")
        }

        val passwordOk = withContext(Dispatchers.Default) {
            EmailOtpAuthService.verifyPassword(password, account.passwordHash)
        }
        if (!passwordOk) {
            val nextAttempts = account.failedPasswordAttempts + 1
            val lockUntil = if (nextAttempts >= EmailOtpAuthService.MAX_FAILED_ATTEMPTS) {
                now + EmailOtpAuthService.LOCKOUT_DURATION_MS
            } else {
                0L
            }
            repository.updateAccountPasswordFailure(cleanEmail, nextAttempts, lockUntil)
            val left = (EmailOtpAuthService.MAX_FAILED_ATTEMPTS - nextAttempts).coerceAtLeast(0)
            return if (lockUntil > 0L) {
                val alertMsg = "Account locked for 15 minutes after 5 failed password attempts."
                repository.insertSecurityAlert(
                    SecurityAlertEntity(
                        alertType = "ACCOUNT_LOCKED",
                        severity = "HIGH",
                        targetEmail = cleanEmail,
                        targetName = account.fullName,
                        message = alertMsg
                    )
                )
                EmailOtpAuthService.sendSecurityAlertEmail(
                    toEmail = cleanEmail,
                    userName = account.fullName,
                    subject = "Suspicious Login Attempt — Account Locked 15m",
                    message = alertMsg
                )
                AuthOtpRequestResult.Error("Too many failed attempts. Account locked for 15 minutes. A suspicious login alert has been sent.")
            } else {
                if (nextAttempts >= 3) {
                    repository.insertSecurityAlert(
                        SecurityAlertEntity(
                            alertType = "FAILED_LOGIN",
                            severity = "MEDIUM",
                            targetEmail = cleanEmail,
                            targetName = account.fullName,
                            message = "Failed password attempt #$nextAttempts ($left remaining before 15-minute lock)."
                        )
                    )
                }
                val warnSuffix = when (nextAttempts) {
                    3 -> " Warning: 2 attempts remaining before temporary 15-minute lock."
                    4 -> " Final warning: 1 attempt remaining before 15-minute lock."
                    else -> " $left attempt(s) remaining."
                }
                AuthOtpRequestResult.Error("Invalid email or password.$warnSuffix")
            }
        }

        if (now - account.otpLastSentAt < EmailOtpAuthService.RESEND_COOLDOWN_MS && account.otpPurpose == "LOGIN" && account.otpHash.isNotBlank()) {
            val wait = EmailOtpAuthService.formatCountdown(EmailOtpAuthService.RESEND_COOLDOWN_MS - (now - account.otpLastSentAt))
            return AuthOtpRequestResult.Error("Please wait $wait before requesting a new login OTP.")
        }

        return issueAccountOtp(account, "LOGIN", now)
    }

    suspend fun requestPasswordResetOtp(email: String): AuthOtpRequestResult {
        val cleanEmail = EmailOtpAuthService.normalizeEmail(email)
        if (!EmailOtpAuthService.isValidEmail(cleanEmail)) {
            return AuthOtpRequestResult.Error("Please enter a valid registered email address.")
        }
        val account = repository.getAccountByEmail(cleanEmail)
            ?: return AuthOtpRequestResult.Error("No FairGo account found for this email.")

        val now = System.currentTimeMillis()
        if (account.lockedUntilAt > now) {
            val wait = EmailOtpAuthService.formatCountdown(account.lockedUntilAt - now)
            return AuthOtpRequestResult.Error("Account temporarily locked. Try again in $wait.")
        }
        if (now - account.otpLastSentAt < EmailOtpAuthService.RESEND_COOLDOWN_MS && account.otpPurpose == "RESET" && account.otpHash.isNotBlank()) {
            val wait = EmailOtpAuthService.formatCountdown(EmailOtpAuthService.RESEND_COOLDOWN_MS - (now - account.otpLastSentAt))
            return AuthOtpRequestResult.Error("Please wait $wait before requesting another reset OTP.")
        }

        return issueAccountOtp(account, "RESET", now)
    }

    suspend fun requestSensitiveEditOtp(currentEmail: String): AuthOtpRequestResult {
        val cleanEmail = EmailOtpAuthService.normalizeEmail(currentEmail)
        val account = repository.getAccountByEmail(cleanEmail)
            ?: return AuthOtpRequestResult.Error("Account record not found. Please sign in again.")

        val now = System.currentTimeMillis()
        if (account.lockedUntilAt > now) {
            val wait = EmailOtpAuthService.formatCountdown(account.lockedUntilAt - now)
            return AuthOtpRequestResult.Error("Account temporarily locked. Try again in $wait.")
        }
        if (now - account.otpLastSentAt < EmailOtpAuthService.RESEND_COOLDOWN_MS && account.otpPurpose == "PROFILE_EDIT" && account.otpHash.isNotBlank()) {
            val wait = EmailOtpAuthService.formatCountdown(EmailOtpAuthService.RESEND_COOLDOWN_MS - (now - account.otpLastSentAt))
            return AuthOtpRequestResult.Error("Please wait $wait before requesting another security OTP.")
        }

        return issueAccountOtp(account, "PROFILE_EDIT", now)
    }

    private suspend fun issueAccountOtp(
        account: UserAccountEntity,
        purpose: String,
        now: Long
    ): AuthOtpRequestResult {
        val otpCode = EmailOtpAuthService.generateSixDigitOtp()
        val expiresAt = now + EmailOtpAuthService.OTP_EXPIRY_MS
        val delivery = EmailOtpAuthService.sendLoginOtpEmail(
            toEmail = account.email,
            userName = account.fullName,
            otpCode = otpCode,
            purpose = purpose
        )
        if (delivery is OtpDeliveryResult.Failed) {
            return AuthOtpRequestResult.Error(delivery.errorMessage)
        }

        repository.saveAccountOtpChallenge(
            email = account.email,
            otpHash = EmailOtpAuthService.hashOtp(otpCode),
            otpPurpose = purpose,
            otpExpiresAt = expiresAt,
            otpLastSentAt = now
        )

        val masked = EmailOtpAuthService.maskEmail(account.email)
        val resendAt = now + EmailOtpAuthService.RESEND_COOLDOWN_MS
        return when (delivery) {
            is OtpDeliveryResult.SentToInbox -> AuthOtpRequestResult.SentToInbox(masked, expiresAt, resendAt)
            is OtpDeliveryResult.PreviewMode -> AuthOtpRequestResult.PreviewMode(masked, delivery.previewCode, delivery.notice, expiresAt, resendAt)
            is OtpDeliveryResult.Failed -> AuthOtpRequestResult.Error(delivery.errorMessage)
        }
    }

    suspend fun verifyLoginOtp(email: String, enteredCode: String): AuthVerifyResult {
        return verifyAccountOtpInternal(email, enteredCode, expectedPurpose = "LOGIN") { account, now ->
            repository.completeAccountVerifiedLogin(
                email = account.email,
                loginAt = now,
                summary = "Email OTP + Password verified"
            )
            account.copy(isEmailVerified = true, lastLoginAt = now, failedOtpAttempts = 0, failedPasswordAttempts = 0, lockedUntilAt = 0L)
        }
    }

    suspend fun verifyResetOtpAndSetPassword(
        email: String,
        enteredCode: String,
        newPassword: String
    ): AuthVerifyResult {
        if (newPassword.length < EmailOtpAuthService.MIN_PASSWORD_LENGTH) {
            return AuthVerifyResult.Error("New password must be at least ${EmailOtpAuthService.MIN_PASSWORD_LENGTH} characters.")
        }
        return verifyAccountOtpInternal(email, enteredCode, expectedPurpose = "RESET") { account, _ ->
            val newHash = withContext(Dispatchers.Default) {
                EmailOtpAuthService.hashPassword(newPassword)
            }
            repository.updateAccountPassword(account.email, newHash)
            account.copy(passwordHash = newHash, failedOtpAttempts = 0, failedPasswordAttempts = 0, lockedUntilAt = 0L)
        }
    }

    suspend fun verifySensitiveEditOtp(email: String, enteredCode: String): AuthVerifyResult {
        return verifyAccountOtpInternal(email, enteredCode, expectedPurpose = "PROFILE_EDIT") { account, _ ->
            repository.clearAccountOtp(account.email)
            account
        }
    }

    private suspend fun verifyAccountOtpInternal(
        email: String,
        enteredCode: String,
        expectedPurpose: String,
        onVerified: suspend (UserAccountEntity, Long) -> UserAccountEntity
    ): AuthVerifyResult {
        val cleanEmail = EmailOtpAuthService.normalizeEmail(email)
        val account = repository.getAccountByEmail(cleanEmail)
            ?: return AuthVerifyResult.Error("Account not found.")

        val now = System.currentTimeMillis()
        if (account.isFrozen) {
            return AuthVerifyResult.Error("This account is frozen by FairGo Security. Please contact Support.", isLockedOut = true)
        }
        if (account.lockedUntilAt > now) {
            val wait = EmailOtpAuthService.formatCountdown(account.lockedUntilAt - now)
            return AuthVerifyResult.Error("Account temporarily locked. Try again in $wait.", isLockedOut = true)
        }
        if (account.otpHash.isBlank() || account.otpPurpose != expectedPurpose) {
            return AuthVerifyResult.Error("No active OTP found. Please request a new code.")
        }
        if (now > account.otpExpiresAt) {
            repository.clearAccountOtp(cleanEmail)
            return AuthVerifyResult.Error("This OTP has expired. Please request a fresh code.")
        }

        if (!EmailOtpAuthService.verifyOtp(enteredCode, account.otpHash)) {
            val attempts = account.failedOtpAttempts + 1
            val lock = attempts >= EmailOtpAuthService.MAX_FAILED_ATTEMPTS
            val lockUntil = if (lock) now + EmailOtpAuthService.LOCKOUT_DURATION_MS else 0L
            repository.updateAccountOtpFailure(
                email = cleanEmail,
                attempts = attempts,
                lockedUntilAt = lockUntil,
                invalidateOtp = lock
            )
            return if (lock) {
                val alertMsg = "Account locked for 15 minutes after 5 failed OTP verification attempts."
                repository.insertSecurityAlert(
                    SecurityAlertEntity(
                        alertType = "ACCOUNT_LOCKED",
                        severity = "HIGH",
                        targetEmail = cleanEmail,
                        targetName = account.fullName,
                        message = alertMsg
                    )
                )
                EmailOtpAuthService.sendSecurityAlertEmail(
                    toEmail = cleanEmail,
                    userName = account.fullName,
                    subject = "Suspicious OTP Attempts — Account Locked 15m",
                    message = alertMsg
                )
                AuthVerifyResult.Error("Too many wrong OTP attempts. Account locked for 15 minutes. Security alert sent.", isLockedOut = true)
            } else {
                val left = EmailOtpAuthService.MAX_FAILED_ATTEMPTS - attempts
                val warnSuffix = when (attempts) {
                    3 -> " Warning: 2 attempts remaining before temporary 15-minute lock."
                    4 -> " Final warning: 1 attempt remaining before 15-minute lock."
                    else -> " $left attempt(s) left."
                }
                AuthVerifyResult.Error("Incorrect OTP code.$warnSuffix")
            }
        }

        return AuthVerifyResult.Success(onVerified(account, now))
    }

    suspend fun getAccountByEmail(email: String): UserAccountEntity? =
        repository.getAccountByEmail(EmailOtpAuthService.normalizeEmail(email))

    suspend fun updateAccountProfile(
        currentEmail: String,
        newEmail: String,
        role: String,
        fullName: String,
        phoneNumber: String,
        cnicNumber: String,
        homeAddress: String,
        photoPath: String
    ): Result<Unit> {
        val cleanCurrent = EmailOtpAuthService.normalizeEmail(currentEmail)
        val cleanNew = EmailOtpAuthService.normalizeEmail(newEmail)
        if (!EmailOtpAuthService.isValidEmail(cleanNew)) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (cleanCurrent != cleanNew && repository.getAccountByEmail(cleanNew) != null) {
            return Result.failure(IllegalArgumentException("That email address is already registered to another profile."))
        }
        repository.updateAccountProfile(
            currentEmail = cleanCurrent,
            newEmail = cleanNew,
            role = role,
            fullName = fullName,
            phoneNumber = phoneNumber,
            cnicNumber = cnicNumber,
            homeAddress = homeAddress,
            photoPath = photoPath
        )
        return Result.success(Unit)
    }
}
