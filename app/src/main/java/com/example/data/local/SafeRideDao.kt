package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SafeRideDao {
    // Drivers
    @Query("SELECT * FROM drivers ORDER BY createdAt DESC")
    fun observeAllDrivers(): Flow<List<DriverEntity>>

    @Query("SELECT COUNT(*) FROM drivers")
    suspend fun getDriverCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDriver(driver: DriverEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrivers(drivers: List<DriverEntity>)

    @Query("DELETE FROM drivers WHERE id = :driverId")
    suspend fun deleteDriverById(driverId: Long)

    @Query("UPDATE drivers SET availableSeats = :seats WHERE id = :driverId")
    suspend fun updateDriverSeats(driverId: Long, seats: Int)

    @Query("UPDATE drivers SET isVerified = :isVerified WHERE id = :driverId")
    suspend fun updateDriverVerification(driverId: Long, isVerified: Boolean)

    @Query("UPDATE drivers SET approvalStatus = :approvalStatus WHERE id = :driverId")
    suspend fun updateDriverApprovalStatus(driverId: Long, approvalStatus: String)

    @Query(
        """
        UPDATE drivers SET
            fullName = :fullName,
            phoneNumber = :phoneNumber,
            email = :email,
            vehicleType = :vehicleType,
            vehicleModel = :vehicleModel,
            registrationNumber = :registrationNumber,
            primaryArea = :primaryArea,
            routeDescription = :routeDescription,
            fromCity = :fromCity,
            toCity = :toCity,
            morningTime = :morningTime,
            afternoonTime = :afternoonTime,
            totalSeats = :totalSeats,
            availableSeats = :availableSeats,
            monthlyFeePkr = :monthlyFeePkr,
            isAc = :isAc,
            cnicNumber = :cnicNumber,
            licenseNumber = :licenseNumber,
            homeAddress = :homeAddress
        WHERE id = :driverId
        """
    )
    suspend fun updateDriverListingAdmin(
        driverId: Long,
        fullName: String,
        phoneNumber: String,
        email: String,
        vehicleType: String,
        vehicleModel: String,
        registrationNumber: String,
        primaryArea: String,
        routeDescription: String,
        fromCity: String,
        toCity: String,
        morningTime: String,
        afternoonTime: String,
        totalSeats: Int,
        availableSeats: Int,
        monthlyFeePkr: Int,
        isAc: Boolean,
        cnicNumber: String,
        licenseNumber: String,
        homeAddress: String
    )

    @Query("UPDATE drivers SET aiVerificationStatus = :status, aiVerificationSummary = :summary, aiConfidenceScore = :confidence WHERE id = :driverId")
    suspend fun updateDriverAiResult(driverId: Long, status: String, summary: String, confidence: Int)

    @Query(
        """
        UPDATE drivers SET
            aiVerificationStatus = :status,
            aiVerificationSummary = :summary,
            aiConfidenceScore = :confidence,
            aiAuthenticityStatus = :authenticityStatus,
            aiRecommendation = :recommendation,
            aiReportText = :reportText,
            aiCheckedAt = :checkedAt,
            aiReportSentToAdmin = :reportSentToAdmin
        WHERE id = :driverId
        """
    )
    suspend fun updateDriverAiFullReport(
        driverId: Long,
        status: String,
        summary: String,
        confidence: Int,
        authenticityStatus: String,
        recommendation: String,
        reportText: String,
        checkedAt: Long,
        reportSentToAdmin: Boolean
    )

    @Query(
        """
        UPDATE drivers SET
            subscriptionStatus = 'PAYMENT_PENDING',
            paymentScreenshotPath = :screenshotPath,
            paymentTxId = :txId,
            paymentAmountPkr = :amountPkr,
            paymentSubmittedAt = :submittedAt,
            paymentAiStatus = 'CHECKING',
            paymentAiConfidence = 0,
            paymentAiSummary = 'Live AI is inspecting your payment screenshot...',
            paymentAiReportText = '',
            paymentCheckedAt = 0
        WHERE id = :driverId
        """
    )
    suspend fun updateDriverPaymentSubmission(
        driverId: Long,
        screenshotPath: String,
        txId: String,
        amountPkr: Int,
        submittedAt: Long
    )

    @Query(
        """
        UPDATE drivers SET
            paymentTxId = CASE WHEN :detectedTxId != '' THEN :detectedTxId ELSE paymentTxId END,
            paymentAmountPkr = CASE WHEN :detectedAmountPkr > 0 THEN :detectedAmountPkr ELSE paymentAmountPkr END,
            paymentAiStatus = :aiStatus,
            paymentAiConfidence = :confidence,
            paymentAiSummary = :summary,
            paymentAiReportText = :reportText,
            paymentCheckedAt = :checkedAt
        WHERE id = :driverId
        """
    )
    suspend fun updateDriverPaymentAiReport(
        driverId: Long,
        detectedTxId: String,
        detectedAmountPkr: Int,
        aiStatus: String,
        confidence: Int,
        summary: String,
        reportText: String,
        checkedAt: Long
    )

    @Query(
        """
        UPDATE drivers SET
            subscriptionStatus = :subscriptionStatus,
            paidUntilAt = :paidUntilAt
        WHERE id = :driverId
        """
    )
    suspend fun updateDriverSubscriptionDecision(
        driverId: Long,
        subscriptionStatus: String,
        paidUntilAt: Long
    )

    @Query("UPDATE drivers SET driverPhotoPath = :photoPath WHERE id = :driverId")
    suspend fun updateDriverProfilePhoto(driverId: Long, photoPath: String)

    @Query("UPDATE drivers SET fullName = :fullName, phoneNumber = :phoneNumber, email = :email, cnicNumber = :cnicNumber, homeAddress = :homeAddress, driverPhotoPath = :photoPath WHERE id = :driverId")
    suspend fun updateDriverBasicProfile(
        driverId: Long,
        fullName: String,
        phoneNumber: String,
        email: String,
        cnicNumber: String,
        homeAddress: String,
        photoPath: String
    )

    @Query("UPDATE drivers SET routeDescription = :routeDescription, fromCity = :fromCity, toCity = :toCity, morningTime = :morningTime, afternoonTime = :afternoonTime, hasRouteAssigned = :hasRouteAssigned WHERE id = :driverId")
    suspend fun updateDriverRoute(
        driverId: Long,
        routeDescription: String,
        fromCity: String,
        toCity: String,
        morningTime: String,
        afternoonTime: String,
        hasRouteAssigned: Boolean
    )

    @Query("SELECT * FROM drivers WHERE id = :driverId LIMIT 1")
    suspend fun getDriverById(driverId: Long): DriverEntity?

    // Booking Inquiries
    @Query("SELECT * FROM booking_inquiries ORDER BY createdAt DESC")
    fun observeAllInquiries(): Flow<List<BookingInquiryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInquiry(inquiry: BookingInquiryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInquiries(inquiries: List<BookingInquiryEntity>)

    @Query("UPDATE booking_inquiries SET status = :status WHERE id = :inquiryId")
    suspend fun updateInquiryStatus(inquiryId: Long, status: String)

    @Query("SELECT * FROM booking_inquiries WHERE id = :inquiryId LIMIT 1")
    suspend fun getInquiryById(inquiryId: Long): BookingInquiryEntity?

    @Query("DELETE FROM booking_inquiries WHERE id = :inquiryId")
    suspend fun deleteInquiryById(inquiryId: Long)

    @Transaction
    suspend fun confirmInquiryAndReserveSeats(inquiryId: Long): Boolean {
        val inquiry = getInquiryById(inquiryId) ?: return false
        if (inquiry.status == InquiryStatus.CONFIRMED.name) return true
        val driver = getDriverById(inquiry.driverId) ?: return false
        val newSeats = (driver.availableSeats - inquiry.seatsRequested).coerceAtLeast(0)
        updateDriverSeats(driver.id, newSeats)
        updateInquiryStatus(inquiryId, InquiryStatus.CONFIRMED.name)
        return true
    }

    @Transaction
    suspend fun declineInquiryAndRestoreIfConfirmed(inquiryId: Long) {
        val inquiry = getInquiryById(inquiryId) ?: return
        if (inquiry.status == InquiryStatus.CONFIRMED.name) {
            val driver = getDriverById(inquiry.driverId)
            if (driver != null) {
                val restored = (driver.availableSeats + inquiry.seatsRequested)
                    .coerceAtMost(driver.totalSeats)
                updateDriverSeats(driver.id, restored)
            }
        }
        updateInquiryStatus(inquiryId, InquiryStatus.DECLINED.name)
    }

    // In-App Chat Messages
    @Query("SELECT * FROM chat_messages ORDER BY createdAt ASC")
    fun observeAllMessages(): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages ORDER BY createdAt ASC")
    suspend fun getAllMessagesSnapshot(): List<ChatMessageEntity>

    @Query("SELECT * FROM chat_messages WHERE createdAt < :cutoffMs ORDER BY createdAt ASC")
    suspend fun getMessagesOlderThan(cutoffMs: Long): List<ChatMessageEntity>

    @Query("DELETE FROM chat_messages WHERE createdAt < :cutoffMs")
    suspend fun deleteMessagesOlderThan(cutoffMs: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    // Daily Child Safety Logs
    @Query("SELECT * FROM child_safety_logs ORDER BY createdAt DESC")
    fun observeAllSafetyLogs(): Flow<List<ChildSafetyLogEntity>>

    @Query("SELECT * FROM child_safety_logs ORDER BY createdAt DESC")
    suspend fun getAllSafetyLogsSnapshot(): List<ChildSafetyLogEntity>

    @Query("SELECT * FROM child_safety_logs WHERE createdAt < :cutoffMs ORDER BY createdAt ASC")
    suspend fun getSafetyLogsOlderThan(cutoffMs: Long): List<ChildSafetyLogEntity>

    @Query("DELETE FROM child_safety_logs WHERE createdAt < :cutoffMs")
    suspend fun deleteSafetyLogsOlderThan(cutoffMs: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafetyLog(log: ChildSafetyLogEntity): Long

    // In-App Safety OTPs (no SMS)
    @Query("SELECT * FROM ride_otps ORDER BY createdAt DESC")
    fun observeAllOtps(): Flow<List<RideOtpEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOtp(otp: RideOtpEntity): Long

    @Query("UPDATE ride_otps SET status = :status WHERE driverId = :driverId AND phase = :phase AND status = 'ACTIVE'")
    suspend fun expireActiveOtpsForDriverPhase(driverId: Long, phase: String, status: String = "EXPIRED")

    @Query("UPDATE ride_otps SET status = :status, attempts = :attempts, verifiedAt = :verifiedAt WHERE id = :otpId")
    suspend fun updateOtpStatus(otpId: Long, status: String, attempts: Int, verifiedAt: Long?)

    // Driver Ratings (Behavior, Goodness & Safety)
    @Query("SELECT * FROM driver_reviews ORDER BY createdAt DESC")
    fun observeAllReviews(): Flow<List<DriverReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: DriverReviewEntity): Long

    // Complaints & Admin Resolution
    @Query("SELECT * FROM complaints ORDER BY createdAt DESC")
    fun observeAllComplaints(): Flow<List<ComplaintEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: ComplaintEntity): Long

    @Query("UPDATE complaints SET status = :status, adminNote = :adminNote, resolvedAt = :resolvedAt WHERE id = :complaintId")
    suspend fun updateComplaintStatus(complaintId: Long, status: String, adminNote: String, resolvedAt: Long?)

    // Admin-Only Passenger Verifications (never shown to drivers)
    @Query("SELECT * FROM passenger_verifications ORDER BY createdAt DESC")
    fun observeAllPassengerVerifications(): Flow<List<PassengerVerificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPassengerVerification(request: PassengerVerificationEntity): Long

    @Query("UPDATE passenger_verifications SET status = :status, adminNote = :adminNote, reviewedAt = :reviewedAt WHERE id = :requestId")
    suspend fun updatePassengerVerificationStatus(requestId: Long, status: String, adminNote: String, reviewedAt: Long?)

    @Query("UPDATE passenger_verifications SET fullName = :fullName, phoneNumber = :phoneNumber, email = :email, cnicNumber = :cnicNumber, homeAddress = :homeAddress WHERE id = :requestId")
    suspend fun updatePassengerVerificationInfo(
        requestId: Long,
        fullName: String,
        phoneNumber: String,
        email: String,
        cnicNumber: String,
        homeAddress: String
    )

    @Query("DELETE FROM passenger_verifications WHERE id = :requestId")
    suspend fun deletePassengerVerificationById(requestId: Long)

    // School Pick/Drop GPS Tracker (All Vehicles)
    @Query("UPDATE drivers SET gpsStatus = :status, gpsLat = :lat, gpsLng = :lng, gpsSpeedKmh = :speedKmh, gpsAccuracyM = :accuracyM, gpsLastUpdatedAt = :updatedAt WHERE id = :driverId")
    suspend fun updateDriverGpsLive(
        driverId: Long,
        status: String,
        lat: Double,
        lng: Double,
        speedKmh: Float,
        accuracyM: Float,
        updatedAt: Long
    )

    @Query("UPDATE drivers SET gpsStatus = :status, gpsLastOffAt = :offAt, gpsAutoOffNote = :note, gpsSpeedKmh = 0.0 WHERE id = :driverId")
    suspend fun turnOffDriverGps(
        driverId: Long,
        status: String,
        offAt: Long,
        note: String
    )

    @Query("SELECT * FROM gps_points ORDER BY recordedAt DESC LIMIT 200")
    fun observeRecentGpsPoints(): Flow<List<GpsPointEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGpsPoint(point: GpsPointEntity): Long

    @Query("DELETE FROM gps_points WHERE driverId = :driverId")
    suspend fun clearGpsPointsForDriver(driverId: Long)

    // Safe Login Accounts (Driver, Owner, Passenger — unique email + Email OTP 2FA)
    @Query("SELECT * FROM user_accounts WHERE email = :email LIMIT 1")
    suspend fun getAccountByEmail(email: String): UserAccountEntity?

    @Query("SELECT COUNT(*) FROM user_accounts")
    suspend fun getAccountCount(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: UserAccountEntity): Long

    @Query(
        """
        UPDATE user_accounts SET
            otpHash = :otpHash,
            otpPurpose = :otpPurpose,
            otpExpiresAt = :otpExpiresAt,
            otpLastSentAt = :otpLastSentAt,
            failedOtpAttempts = 0
        WHERE email = :email
        """
    )
    suspend fun saveAccountOtpChallenge(
        email: String,
        otpHash: String,
        otpPurpose: String,
        otpExpiresAt: Long,
        otpLastSentAt: Long
    )

    @Query(
        """
        UPDATE user_accounts SET
            failedPasswordAttempts = :attempts,
            lockedUntilAt = :lockedUntilAt
        WHERE email = :email
        """
    )
    suspend fun updateAccountPasswordFailure(email: String, attempts: Int, lockedUntilAt: Long)

    @Query(
        """
        UPDATE user_accounts SET
            failedOtpAttempts = :attempts,
            lockedUntilAt = :lockedUntilAt,
            otpHash = CASE WHEN :invalidateOtp = 1 THEN '' ELSE otpHash END
        WHERE email = :email
        """
    )
    suspend fun updateAccountOtpFailure(
        email: String,
        attempts: Int,
        lockedUntilAt: Long,
        invalidateOtp: Boolean
    )

    @Query(
        """
        UPDATE user_accounts SET
            isEmailVerified = 1,
            otpHash = '',
            otpPurpose = '',
            otpExpiresAt = 0,
            failedOtpAttempts = 0,
            failedPasswordAttempts = 0,
            lockedUntilAt = 0,
            lastLoginAt = :loginAt,
            lastLoginSummary = :summary
        WHERE email = :email
        """
    )
    suspend fun completeAccountVerifiedLogin(email: String, loginAt: Long, summary: String)

    @Query(
        """
        UPDATE user_accounts SET
            passwordHash = :newPasswordHash,
            otpHash = '',
            otpPurpose = '',
            otpExpiresAt = 0,
            failedOtpAttempts = 0,
            failedPasswordAttempts = 0,
            lockedUntilAt = 0
        WHERE email = :email
        """
    )
    suspend fun updateAccountPassword(email: String, newPasswordHash: String)

    @Query(
        """
        UPDATE user_accounts SET
            otpHash = '',
            otpPurpose = '',
            otpExpiresAt = 0,
            failedOtpAttempts = 0
        WHERE email = :email
        """
    )
    suspend fun clearAccountOtp(email: String)

    @Query(
        """
        UPDATE user_accounts SET
            email = :newEmail,
            role = :role,
            fullName = :fullName,
            phoneNumber = :phoneNumber,
            cnicNumber = :cnicNumber,
            homeAddress = :homeAddress,
            photoPath = :photoPath
        WHERE email = :currentEmail
        """
    )
    suspend fun updateAccountProfile(
        currentEmail: String,
        newEmail: String,
        role: String,
        fullName: String,
        phoneNumber: String,
        cnicNumber: String,
        homeAddress: String,
        photoPath: String
    )

    // Hotels & Restaurants
    @Query("SELECT * FROM hotels_restaurants ORDER BY isOpen DESC, createdAt DESC")
    fun observeAllHotels(): Flow<List<HotelRestaurantEntity>>

    @Query("SELECT COUNT(*) FROM hotels_restaurants")
    suspend fun getHotelCount(): Int

    @Query("SELECT * FROM hotels_restaurants WHERE ownerEmail = :ownerEmail LIMIT 1")
    suspend fun getHotelByOwnerEmail(ownerEmail: String): HotelRestaurantEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHotel(hotel: HotelRestaurantEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHotels(hotels: List<HotelRestaurantEntity>)

    @Update
    suspend fun updateHotel(hotel: HotelRestaurantEntity)

    // Food Menu Items
    @Query("SELECT * FROM menu_items ORDER BY isAvailable DESC, createdAt DESC")
    fun observeAllMenuItems(): Flow<List<MenuItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItem(item: MenuItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMenuItems(items: List<MenuItemEntity>)

    @Update
    suspend fun updateMenuItem(item: MenuItemEntity)

    @Query("DELETE FROM menu_items WHERE id = :id")
    suspend fun deleteMenuItemById(id: Long)

    @Query("UPDATE menu_items SET isAvailable = :isAvailable WHERE id = :id")
    suspend fun setMenuItemAvailable(id: Long, isAvailable: Boolean)

    // All User Accounts (Admin Trials & Wallets)
    @Query("SELECT * FROM user_accounts ORDER BY createdAt DESC")
    fun observeAllAccounts(): Flow<List<UserAccountEntity>>

    @Query("UPDATE user_accounts SET walletBalancePkr = :balancePkr WHERE email = :email")
    suspend fun updateAccountWalletBalance(email: String, balancePkr: Int)

    @Query("UPDATE user_accounts SET trialEndsAt = :trialEndsAt, trialEnabled = :trialEnabled WHERE email = :email")
    suspend fun updateAccountTrial(email: String, trialEndsAt: Long, trialEnabled: Boolean)

    @Query("UPDATE user_accounts SET emergencyContactName = :name, emergencyContactPhone = :phone WHERE email = :email")
    suspend fun updateAccountEmergencyContact(email: String, name: String, phone: String)

    // Booking Ride Start OTP, SOS Emergency Flag & Completion
    @Query("UPDATE booking_inquiries SET status = :status, rideOtpCode = :otpCode, isOtpVerified = 0 WHERE id = :inquiryId")
    suspend fun acceptInquiryWithOtp(inquiryId: Long, status: String, otpCode: String)

    @Query("UPDATE booking_inquiries SET isOtpVerified = 1 WHERE id = :inquiryId")
    suspend fun markInquiryOtpVerified(inquiryId: Long)

    @Query("UPDATE booking_inquiries SET sosTriggered = :triggered, sosTriggeredAt = :triggeredAt WHERE id = :inquiryId")
    suspend fun updateInquirySos(inquiryId: Long, triggered: Boolean, triggeredAt: Long)

    @Query("UPDATE booking_inquiries SET status = :status, completedFarePkr = :farePkr, commissionPkr = :commissionPkr, rideLedgerHash = :ledgerHash, completedAt = :completedAt WHERE id = :inquiryId")
    suspend fun completeInquiryRide(inquiryId: Long, status: String, farePkr: Int, commissionPkr: Int, ledgerHash: String, completedAt: Long)

    // Wallet Transactions (SHA-256 Hash Chain)
    @Query("SELECT * FROM wallet_transactions ORDER BY createdAt DESC, id DESC")
    fun observeAllWalletTransactions(): Flow<List<WalletTransactionEntity>>

    @Query("SELECT * FROM wallet_transactions WHERE userEmail = :email ORDER BY createdAt ASC, id ASC")
    suspend fun getWalletTransactionsForUser(email: String): List<WalletTransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWalletTransaction(tx: WalletTransactionEntity): Long

    @Query("UPDATE wallet_transactions SET status = :status, balanceAfterPkr = :balanceAfterPkr, txHash = :txHash, reviewedAt = :reviewedAt WHERE id = :txId")
    suspend fun updateWalletTransactionDecision(txId: Long, status: String, balanceAfterPkr: Int, txHash: String, reviewedAt: Long)

    // Food Orders
    @Query("SELECT * FROM food_orders ORDER BY createdAt DESC")
    fun observeAllFoodOrders(): Flow<List<FoodOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodOrder(order: FoodOrderEntity): Long

    @Query("UPDATE food_orders SET status = :status, commissionPkr = :commissionPkr, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun updateFoodOrderStatus(orderId: Long, status: String, commissionPkr: Int, updatedAt: Long)

    @Query("UPDATE food_orders SET handoverVerified = 1, status = :status, commissionPkr = :commissionPkr, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun verifyFoodOrderHandover(orderId: Long, status: String, commissionPkr: Int, updatedAt: Long)

    @Query("UPDATE food_orders SET captainId = :captainId, captainCode = :captainCode, captainFirstName = :captainFirstName, captainPlate = :captainPlate, captainPhotoPath = :captainPhotoPath, etaMinutes = :etaMinutes, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun assignCaptainToFoodOrder(
        orderId: Long,
        captainId: Long,
        captainCode: String,
        captainFirstName: String,
        captainPlate: String,
        captainPhotoPath: String,
        etaMinutes: Int,
        updatedAt: Long
    )

    // Restaurant Reviews
    @Query("SELECT * FROM restaurant_reviews ORDER BY createdAt DESC")
    fun observeAllRestaurantReviews(): Flow<List<RestaurantReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRestaurantReview(review: RestaurantReviewEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRestaurantReviews(reviews: List<RestaurantReviewEntity>)

    // Sponsored Banners & Ad Manager
    @Query("SELECT * FROM sponsored_banners ORDER BY createdAt DESC")
    fun observeAllSponsoredBanners(): Flow<List<SponsoredBannerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSponsoredBanner(banner: SponsoredBannerEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSponsoredBanners(banners: List<SponsoredBannerEntity>)

    @Update
    suspend fun updateSponsoredBanner(banner: SponsoredBannerEntity)

    @Query("DELETE FROM sponsored_banners WHERE id = :bannerId")
    suspend fun deleteSponsoredBannerById(bannerId: Long)

    @Query("UPDATE sponsored_banners SET viewsCount = viewsCount + 1 WHERE id = :bannerId")
    suspend fun incrementBannerViews(bannerId: Long)

    @Query("UPDATE sponsored_banners SET clicksCount = clicksCount + 1 WHERE id = :bannerId")
    suspend fun incrementBannerClicks(bannerId: Long)

    // Support Tickets (Help & Report Issue)
    @Query("SELECT * FROM support_tickets ORDER BY createdAt DESC")
    fun observeAllSupportTickets(): Flow<List<SupportTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportTicket(ticket: SupportTicketEntity): Long

    @Query("UPDATE support_tickets SET status = :status, adminNote = :adminNote, resolvedAt = :resolvedAt WHERE id = :ticketId")
    suspend fun updateSupportTicketStatus(ticketId: Long, status: String, adminNote: String, resolvedAt: Long?)

    // Security & Fraud Alerts Center
    @Query("SELECT * FROM security_alerts ORDER BY createdAt DESC")
    fun observeAllSecurityAlerts(): Flow<List<SecurityAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSecurityAlert(alert: SecurityAlertEntity): Long

    @Query("UPDATE security_alerts SET isResolved = 1 WHERE id = :alertId")
    suspend fun resolveSecurityAlert(alertId: Long)

    // Account Freeze, Privacy Consents & Account Deletion
    @Query("UPDATE user_accounts SET isFrozen = :frozen WHERE email = :email")
    suspend fun setAccountFrozen(email: String, frozen: Boolean)

    @Query("UPDATE user_accounts SET shareLocationConsent = :shareLocation, shareAnalyticsConsent = :shareAnalytics WHERE email = :email")
    suspend fun updateAccountPrivacyConsent(email: String, shareLocation: Boolean, shareAnalytics: Boolean)

    @Query("DELETE FROM user_accounts WHERE email = :email")
    suspend fun deleteAccountByEmail(email: String)

    // Bulk Approve & Driver Anti-Impersonation Selfie / Online Check
    @Query("UPDATE drivers SET approvalStatus = 'APPROVED', isVerified = 1, verificationTier = 'MANUAL_APPROVED', reviewFlagReason = '' WHERE id IN (:driverIds)")
    suspend fun bulkApproveDrivers(driverIds: List<Long>)

    @Query("UPDATE drivers SET lastSelfieCheckAt = :checkedAt, ridesSinceSelfieCheck = 0, isOnline = 1 WHERE id = :driverId")
    suspend fun recordDriverSelfieCheckAndGoOnline(driverId: Long, checkedAt: Long)

    @Query("UPDATE drivers SET isOnline = :isOnline WHERE id = :driverId")
    suspend fun setDriverOnlineStatus(driverId: Long, isOnline: Boolean)

    @Query("UPDATE drivers SET ridesSinceSelfieCheck = ridesSinceSelfieCheck + 1 WHERE id = :driverId")
    suspend fun incrementDriverRidesSinceSelfie(driverId: Long)

    // Central SMS / WhatsApp Message & Invoice Logs
    @Query("SELECT * FROM message_logs ORDER BY createdAt DESC, id DESC")
    fun observeAllMessageLogs(): Flow<List<MessageLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessageLog(log: MessageLogEntity): Long

    // Safety Media & SOS Vault (10s videos, voice notes, silent SOS)
    @Query("SELECT * FROM safety_media ORDER BY createdAt DESC, id DESC")
    fun observeAllSafetyMedia(): Flow<List<SafetyMediaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafetyMedia(media: SafetyMediaEntity): Long

    @Query("UPDATE safety_media SET status = :status, notes = :notes WHERE id = :mediaId")
    suspend fun updateSafetyMediaStatus(mediaId: Long, status: String, notes: String)
}
