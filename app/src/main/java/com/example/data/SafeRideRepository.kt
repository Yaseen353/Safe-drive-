package com.example.data

import com.example.data.local.BookingInquiryEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChildSafetyLogEntity
import com.example.data.local.ComplaintEntity
import com.example.data.local.DriverEntity
import com.example.data.local.DriverReviewEntity
import com.example.data.local.GpsPointEntity
import com.example.data.local.HotelRestaurantEntity
import com.example.data.local.InquiryStatus
import com.example.data.local.MenuItemEntity
import com.example.data.local.MessageLogEntity
import com.example.data.local.PassengerVerificationEntity
import com.example.data.local.RideOtpEntity
import com.example.data.local.FoodOrderEntity
import com.example.data.local.RestaurantReviewEntity
import com.example.data.local.SafeRideDao
import com.example.data.local.SafetyMediaEntity
import com.example.data.local.SecurityAlertEntity
import com.example.data.local.SponsoredBannerEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.UserAccountEntity
import com.example.data.local.WalletTransactionEntity
import kotlinx.coroutines.flow.Flow

class SafeRideRepository(private val dao: SafeRideDao) {
    val drivers: Flow<List<DriverEntity>> = dao.observeAllDrivers()
    val inquiries: Flow<List<BookingInquiryEntity>> = dao.observeAllInquiries()
    val chatMessages: Flow<List<ChatMessageEntity>> = dao.observeAllMessages()
    val safetyLogs: Flow<List<ChildSafetyLogEntity>> = dao.observeAllSafetyLogs()
    val otps: Flow<List<RideOtpEntity>> = dao.observeAllOtps()
    val reviews: Flow<List<DriverReviewEntity>> = dao.observeAllReviews()
    val complaints: Flow<List<ComplaintEntity>> = dao.observeAllComplaints()
    val passengerVerifications: Flow<List<PassengerVerificationEntity>> = dao.observeAllPassengerVerifications()
    val hotels: Flow<List<HotelRestaurantEntity>> = dao.observeAllHotels()
    val menuItems: Flow<List<MenuItemEntity>> = dao.observeAllMenuItems()
    val gpsPoints: Flow<List<GpsPointEntity>> = dao.observeRecentGpsPoints()
    val userAccounts: Flow<List<UserAccountEntity>> = dao.observeAllAccounts()
    val walletTransactions: Flow<List<WalletTransactionEntity>> = dao.observeAllWalletTransactions()
    val foodOrders: Flow<List<FoodOrderEntity>> = dao.observeAllFoodOrders()
    val restaurantReviews: Flow<List<RestaurantReviewEntity>> = dao.observeAllRestaurantReviews()
    val sponsoredBanners: Flow<List<SponsoredBannerEntity>> = dao.observeAllSponsoredBanners()
    val supportTickets: Flow<List<SupportTicketEntity>> = dao.observeAllSupportTickets()

    suspend fun ensureSeeded() {
        if (dao.getDriverCount() == 0) {
            dao.insertDrivers(SampleData.sampleDrivers)
            dao.insertInquiries(SampleData.sampleInquiries)
        }
        if (dao.getHotelCount() == 0) {
            dao.insertHotels(SampleData.sampleHotels)
            dao.insertMenuItems(SampleData.sampleMenuItems)
        }
    }

    suspend fun addDriver(driver: DriverEntity): Long = dao.insertDriver(driver)

    suspend fun deleteDriver(driverId: Long) = dao.deleteDriverById(driverId)

    suspend fun updateDriverSeats(driverId: Long, seats: Int) {
        val driver = dao.getDriverById(driverId) ?: return
        val clamped = seats.coerceIn(0, driver.totalSeats)
        dao.updateDriverSeats(driverId, clamped)
    }

    suspend fun setDriverVerified(driverId: Long, isVerified: Boolean) {
        dao.updateDriverVerification(driverId, isVerified)
    }

    suspend fun setDriverApprovalStatus(driverId: Long, approvalStatus: String) {
        dao.updateDriverApprovalStatus(driverId, approvalStatus)
    }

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
    ) {
        dao.updateDriverListingAdmin(
            driverId = driverId,
            fullName = fullName,
            phoneNumber = phoneNumber,
            email = email,
            vehicleType = vehicleType,
            vehicleModel = vehicleModel,
            registrationNumber = registrationNumber,
            primaryArea = primaryArea,
            routeDescription = routeDescription,
            fromCity = fromCity,
            toCity = toCity,
            morningTime = morningTime,
            afternoonTime = afternoonTime,
            totalSeats = totalSeats,
            availableSeats = availableSeats.coerceIn(0, totalSeats),
            monthlyFeePkr = monthlyFeePkr,
            isAc = isAc,
            cnicNumber = cnicNumber,
            licenseNumber = licenseNumber,
            homeAddress = homeAddress
        )
    }

    suspend fun saveDriverAiResult(driverId: Long, status: String, summary: String, confidence: Int) {
        dao.updateDriverAiResult(driverId, status, summary, confidence)
    }

    suspend fun saveDriverAiFullReport(
        driverId: Long,
        status: String,
        summary: String,
        confidence: Int,
        authenticityStatus: String,
        recommendation: String,
        reportText: String,
        checkedAt: Long,
        reportSentToAdmin: Boolean
    ) {
        dao.updateDriverAiFullReport(
            driverId = driverId,
            status = status,
            summary = summary,
            confidence = confidence,
            authenticityStatus = authenticityStatus,
            recommendation = recommendation,
            reportText = reportText,
            checkedAt = checkedAt,
            reportSentToAdmin = reportSentToAdmin
        )
    }

    suspend fun submitDriverPayment(
        driverId: Long,
        screenshotPath: String,
        txId: String,
        amountPkr: Int,
        submittedAt: Long
    ) {
        dao.updateDriverPaymentSubmission(driverId, screenshotPath, txId, amountPkr, submittedAt)
    }

    suspend fun saveDriverPaymentAiReport(
        driverId: Long,
        detectedTxId: String,
        detectedAmountPkr: Int,
        aiStatus: String,
        confidence: Int,
        summary: String,
        reportText: String,
        checkedAt: Long
    ) {
        dao.updateDriverPaymentAiReport(
            driverId = driverId,
            detectedTxId = detectedTxId,
            detectedAmountPkr = detectedAmountPkr,
            aiStatus = aiStatus,
            confidence = confidence,
            summary = summary,
            reportText = reportText,
            checkedAt = checkedAt
        )
    }

    suspend fun setDriverSubscriptionDecision(
        driverId: Long,
        subscriptionStatus: String,
        paidUntilAt: Long
    ) {
        dao.updateDriverSubscriptionDecision(driverId, subscriptionStatus, paidUntilAt)
    }

    suspend fun updateDriverProfilePhoto(driverId: Long, photoPath: String) {
        dao.updateDriverProfilePhoto(driverId, photoPath)
    }

    suspend fun updateDriverBasicProfile(
        driverId: Long,
        fullName: String,
        phoneNumber: String,
        email: String,
        cnicNumber: String,
        homeAddress: String,
        photoPath: String
    ) {
        dao.updateDriverBasicProfile(
            driverId = driverId,
            fullName = fullName,
            phoneNumber = phoneNumber,
            email = email,
            cnicNumber = cnicNumber,
            homeAddress = homeAddress,
            photoPath = photoPath
        )
    }

    suspend fun updateDriverRoute(
        driverId: Long,
        routeDescription: String,
        fromCity: String,
        toCity: String,
        morningTime: String,
        afternoonTime: String,
        hasRouteAssigned: Boolean
    ) {
        dao.updateDriverRoute(
            driverId = driverId,
            routeDescription = routeDescription,
            fromCity = fromCity,
            toCity = toCity,
            morningTime = morningTime,
            afternoonTime = afternoonTime,
            hasRouteAssigned = hasRouteAssigned
        )
    }

    suspend fun submitBookingInquiry(inquiry: BookingInquiryEntity): Long =
        dao.insertInquiry(inquiry)

    suspend fun confirmInquiry(inquiryId: Long): Boolean =
        dao.confirmInquiryAndReserveSeats(inquiryId)

    suspend fun declineInquiry(inquiryId: Long) =
        dao.declineInquiryAndRestoreIfConfirmed(inquiryId)

    suspend fun reopenInquiry(inquiryId: Long) =
        dao.updateInquiryStatus(inquiryId, InquiryStatus.PENDING.name)

    suspend fun deleteInquiry(inquiryId: Long) = dao.deleteInquiryById(inquiryId)

    suspend fun sendChatMessage(message: ChatMessageEntity): Long = dao.insertMessage(message)

    suspend fun insertSafetyLog(log: ChildSafetyLogEntity): Long = dao.insertSafetyLog(log)

    suspend fun getAllMessagesSnapshot(): List<ChatMessageEntity> = dao.getAllMessagesSnapshot()

    suspend fun getAllSafetyLogsSnapshot(): List<ChildSafetyLogEntity> = dao.getAllSafetyLogsSnapshot()

    suspend fun getMessagesOlderThan(cutoffMs: Long): List<ChatMessageEntity> =
        dao.getMessagesOlderThan(cutoffMs)

    suspend fun getSafetyLogsOlderThan(cutoffMs: Long): List<ChildSafetyLogEntity> =
        dao.getSafetyLogsOlderThan(cutoffMs)

    suspend fun deleteMessagesOlderThan(cutoffMs: Long): Int =
        dao.deleteMessagesOlderThan(cutoffMs)

    suspend fun deleteSafetyLogsOlderThan(cutoffMs: Long): Int =
        dao.deleteSafetyLogsOlderThan(cutoffMs)

    suspend fun createOtp(otp: RideOtpEntity): Long {
        dao.expireActiveOtpsForDriverPhase(otp.driverId, otp.phase)
        return dao.insertOtp(otp)
    }

    suspend fun updateOtpStatus(otpId: Long, status: String, attempts: Int, verifiedAt: Long?) {
        dao.updateOtpStatus(otpId, status, attempts, verifiedAt)
    }

    suspend fun addReview(review: DriverReviewEntity): Long = dao.insertReview(review)

    suspend fun addComplaint(complaint: ComplaintEntity): Long = dao.insertComplaint(complaint)

    suspend fun updateComplaintStatus(complaintId: Long, status: String, adminNote: String, resolvedAt: Long?) {
        dao.updateComplaintStatus(complaintId, status, adminNote, resolvedAt)
    }

    suspend fun submitPassengerVerification(request: PassengerVerificationEntity): Long =
        dao.insertPassengerVerification(request)

    suspend fun updatePassengerVerificationStatus(
        requestId: Long,
        status: String,
        adminNote: String,
        reviewedAt: Long?
    ) {
        dao.updatePassengerVerificationStatus(requestId, status, adminNote, reviewedAt)
    }

    suspend fun updatePassengerVerificationInfo(
        requestId: Long,
        fullName: String,
        phoneNumber: String,
        email: String,
        cnicNumber: String,
        homeAddress: String
    ) {
        dao.updatePassengerVerificationInfo(
            requestId = requestId,
            fullName = fullName,
            phoneNumber = phoneNumber,
            email = email,
            cnicNumber = cnicNumber,
            homeAddress = homeAddress
        )
    }

    suspend fun deletePassengerVerification(requestId: Long) {
        dao.deletePassengerVerificationById(requestId)
    }

    suspend fun recordDriverGpsFix(
        driverId: Long,
        phase: String,
        lat: Double,
        lng: Double,
        speedKmh: Float,
        accuracyM: Float
    ) {
        val now = System.currentTimeMillis()
        dao.updateDriverGpsLive(
            driverId = driverId,
            status = phase,
            lat = lat,
            lng = lng,
            speedKmh = speedKmh,
            accuracyM = accuracyM,
            updatedAt = now
        )
        dao.insertGpsPoint(
            GpsPointEntity(
                driverId = driverId,
                phase = phase,
                latitude = lat,
                longitude = lng,
                speedKmh = speedKmh,
                accuracyM = accuracyM,
                recordedAt = now
            )
        )
    }

    suspend fun setDriverGpsPhaseActive(driverId: Long, phase: String) {
        val driver = dao.getDriverById(driverId) ?: return
        dao.updateDriverGpsLive(
            driverId = driverId,
            status = phase,
            lat = driver.gpsLat,
            lng = driver.gpsLng,
            speedKmh = 0f,
            accuracyM = driver.gpsAccuracyM,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun turnOffDriverGps(driverId: Long, note: String) {
        dao.turnOffDriverGps(
            driverId = driverId,
            status = "OFF_AFTER_DROP",
            offAt = System.currentTimeMillis(),
            note = note
        )
    }

    suspend fun clearGpsPointsForDriver(driverId: Long) {
        dao.clearGpsPointsForDriver(driverId)
    }

    // Safe Login Accounts
    suspend fun getAccountByEmail(email: String): UserAccountEntity? =
        dao.getAccountByEmail(email.trim().lowercase())

    suspend fun insertAccount(account: UserAccountEntity): Long =
        dao.insertAccount(account.copy(email = account.email.trim().lowercase()))

    suspend fun saveAccountOtpChallenge(
        email: String,
        otpHash: String,
        otpPurpose: String,
        otpExpiresAt: Long,
        otpLastSentAt: Long
    ) {
        dao.saveAccountOtpChallenge(
            email = email.trim().lowercase(),
            otpHash = otpHash,
            otpPurpose = otpPurpose,
            otpExpiresAt = otpExpiresAt,
            otpLastSentAt = otpLastSentAt
        )
    }

    suspend fun updateAccountPasswordFailure(email: String, attempts: Int, lockedUntilAt: Long) {
        dao.updateAccountPasswordFailure(email.trim().lowercase(), attempts, lockedUntilAt)
    }

    suspend fun updateAccountOtpFailure(
        email: String,
        attempts: Int,
        lockedUntilAt: Long,
        invalidateOtp: Boolean
    ) {
        dao.updateAccountOtpFailure(email.trim().lowercase(), attempts, lockedUntilAt, invalidateOtp)
    }

    suspend fun completeAccountVerifiedLogin(email: String, loginAt: Long, summary: String) {
        dao.completeAccountVerifiedLogin(email.trim().lowercase(), loginAt, summary)
    }

    suspend fun updateAccountPassword(email: String, newPasswordHash: String) {
        dao.updateAccountPassword(email.trim().lowercase(), newPasswordHash)
    }

    suspend fun clearAccountOtp(email: String) {
        dao.clearAccountOtp(email.trim().lowercase())
    }

    suspend fun updateAccountProfile(
        currentEmail: String,
        newEmail: String,
        role: String,
        fullName: String,
        phoneNumber: String,
        cnicNumber: String,
        homeAddress: String,
        photoPath: String
    ) {
        dao.updateAccountProfile(
            currentEmail = currentEmail.trim().lowercase(),
            newEmail = newEmail.trim().lowercase(),
            role = role,
            fullName = fullName.trim(),
            phoneNumber = phoneNumber.trim(),
            cnicNumber = cnicNumber.trim(),
            homeAddress = homeAddress.trim(),
            photoPath = photoPath
        )
    }

    // Hotels, Restaurants & Food Menus
    suspend fun getHotelByOwnerEmail(ownerEmail: String): HotelRestaurantEntity? =
        dao.getHotelByOwnerEmail(ownerEmail.trim().lowercase())

    suspend fun insertHotel(hotel: HotelRestaurantEntity): Long =
        dao.insertHotel(hotel.copy(ownerEmail = hotel.ownerEmail.trim().lowercase()))

    suspend fun updateHotel(hotel: HotelRestaurantEntity) {
        dao.updateHotel(hotel.copy(ownerEmail = hotel.ownerEmail.trim().lowercase()))
    }

    suspend fun insertMenuItem(item: MenuItemEntity): Long =
        dao.insertMenuItem(item)

    suspend fun updateMenuItem(item: MenuItemEntity) {
        dao.updateMenuItem(item)
    }

    suspend fun deleteMenuItemById(id: Long) {
        dao.deleteMenuItemById(id)
    }

    suspend fun setMenuItemAvailable(id: Long, isAvailable: Boolean) {
        dao.setMenuItemAvailable(id, isAvailable)
    }

    // Accounts, Wallet Balance, Trials & Emergency Contact
    suspend fun updateAccountWalletBalance(email: String, balancePkr: Int) {
        dao.updateAccountWalletBalance(email.trim().lowercase(), balancePkr)
    }

    suspend fun updateAccountTrial(email: String, trialEndsAt: Long, trialEnabled: Boolean) {
        dao.updateAccountTrial(email.trim().lowercase(), trialEndsAt, trialEnabled)
    }

    suspend fun updateAccountEmergencyContact(email: String, name: String, phone: String) {
        dao.updateAccountEmergencyContact(email.trim().lowercase(), name.trim(), phone.trim())
    }

    // Booking Ride Start OTP, SOS & Ride Completion
    suspend fun acceptInquiryWithOtp(inquiryId: Long, otpCode: String): Boolean {
        val ok = dao.confirmInquiryAndReserveSeats(inquiryId)
        if (ok) dao.acceptInquiryWithOtp(inquiryId, InquiryStatus.CONFIRMED.name, otpCode)
        return ok
    }

    suspend fun markInquiryOtpVerified(inquiryId: Long) {
        dao.markInquiryOtpVerified(inquiryId)
    }

    suspend fun updateInquirySos(inquiryId: Long, triggered: Boolean) {
        dao.updateInquirySos(inquiryId, triggered, if (triggered) System.currentTimeMillis() else 0L)
    }

    suspend fun completeInquiryRide(inquiryId: Long, farePkr: Int, commissionPkr: Int, ledgerHash: String, completedAt: Long = System.currentTimeMillis()) {
        dao.completeInquiryRide(inquiryId, "COMPLETED", farePkr, commissionPkr, ledgerHash, completedAt)
    }

    // Wallet Transactions (SHA-256 Hash Chain)
    suspend fun getWalletTransactionsForUser(email: String): List<WalletTransactionEntity> =
        dao.getWalletTransactionsForUser(email.trim().lowercase())

    suspend fun insertWalletTransaction(tx: WalletTransactionEntity): Long =
        dao.insertWalletTransaction(tx.copy(userEmail = tx.userEmail.trim().lowercase()))

    suspend fun updateWalletTransactionDecision(txId: Long, status: String, balanceAfterPkr: Int, txHash: String) {
        dao.updateWalletTransactionDecision(txId, status, balanceAfterPkr, txHash, System.currentTimeMillis())
    }

    // Food Orders
    suspend fun insertFoodOrder(order: FoodOrderEntity): Long =
        dao.insertFoodOrder(order)

    suspend fun updateFoodOrderStatus(orderId: Long, status: String, commissionPkr: Int = 0) {
        dao.updateFoodOrderStatus(orderId, status, commissionPkr, System.currentTimeMillis())
    }

    // Restaurant Reviews
    suspend fun insertRestaurantReview(review: RestaurantReviewEntity): Long =
        dao.insertRestaurantReview(review)

    // Sponsored Banners
    suspend fun insertSponsoredBanner(banner: SponsoredBannerEntity): Long =
        dao.insertSponsoredBanner(banner)

    suspend fun updateSponsoredBanner(banner: SponsoredBannerEntity) {
        dao.updateSponsoredBanner(banner)
    }

    suspend fun deleteSponsoredBanner(bannerId: Long) {
        dao.deleteSponsoredBannerById(bannerId)
    }

    suspend fun incrementBannerViews(bannerId: Long) {
        dao.incrementBannerViews(bannerId)
    }

    suspend fun incrementBannerClicks(bannerId: Long) {
        dao.incrementBannerClicks(bannerId)
    }

    // Support Tickets
    suspend fun insertSupportTicket(ticket: SupportTicketEntity): Long =
        dao.insertSupportTicket(ticket)

    suspend fun updateSupportTicketStatus(ticketId: Long, status: String, adminNote: String) {
        val resolvedAt = if (status == "RESOLVED") System.currentTimeMillis() else null
        dao.updateSupportTicketStatus(ticketId, status, adminNote, resolvedAt)
    }

    // Security & Fraud Alerts
    val allSecurityAlerts: Flow<List<SecurityAlertEntity>> = dao.observeAllSecurityAlerts()

    suspend fun insertSecurityAlert(alert: SecurityAlertEntity): Long =
        dao.insertSecurityAlert(alert)

    suspend fun resolveSecurityAlert(alertId: Long) {
        dao.resolveSecurityAlert(alertId)
    }

    // Account Freeze, Privacy & Deletion
    suspend fun setAccountFrozen(email: String, frozen: Boolean) {
        dao.setAccountFrozen(email.trim().lowercase(), frozen)
    }

    suspend fun updateAccountPrivacyConsent(email: String, shareLocation: Boolean, shareAnalytics: Boolean) {
        dao.updateAccountPrivacyConsent(email.trim().lowercase(), shareLocation, shareAnalytics)
    }

    suspend fun deleteAccountByEmail(email: String) {
        dao.deleteAccountByEmail(email.trim().lowercase())
    }

    // Bulk Approve & Driver Selfie Anti-Impersonation
    suspend fun bulkApproveDrivers(driverIds: List<Long>) {
        if (driverIds.isNotEmpty()) {
            dao.bulkApproveDrivers(driverIds)
        }
    }

    suspend fun recordDriverSelfieCheckAndGoOnline(driverId: Long) {
        dao.recordDriverSelfieCheckAndGoOnline(driverId, System.currentTimeMillis())
    }

    suspend fun setDriverOnlineStatus(driverId: Long, isOnline: Boolean) {
        dao.setDriverOnlineStatus(driverId, isOnline)
    }

    suspend fun incrementDriverRidesSinceSelfie(driverId: Long) {
        dao.incrementDriverRidesSinceSelfie(driverId)
    }

    // Food Pickup Handover PIN Verification & Masked Captain Assignment
    suspend fun verifyFoodOrderHandover(orderId: Long, status: String, commissionPkr: Int = 0) {
        dao.verifyFoodOrderHandover(orderId, status, commissionPkr, System.currentTimeMillis())
    }

    suspend fun assignCaptainToFoodOrder(
        orderId: Long,
        captainId: Long,
        captainCode: String,
        captainFirstName: String,
        captainPlate: String,
        captainPhotoPath: String,
        etaMinutes: Int
    ) {
        dao.assignCaptainToFoodOrder(
            orderId = orderId,
            captainId = captainId,
            captainCode = captainCode,
            captainFirstName = captainFirstName,
            captainPlate = captainPlate,
            captainPhotoPath = captainPhotoPath,
            etaMinutes = etaMinutes,
            updatedAt = System.currentTimeMillis()
        )
    }

    // Central SMS & WhatsApp Message Logs
    val allMessageLogs: Flow<List<MessageLogEntity>> = dao.observeAllMessageLogs()

    suspend fun insertMessageLog(log: MessageLogEntity): Long =
        dao.insertMessageLog(log)

    // Safety Media & SOS Vault
    val allSafetyMedia: Flow<List<SafetyMediaEntity>> = dao.observeAllSafetyMedia()

    suspend fun insertSafetyMedia(media: SafetyMediaEntity): Long =
        dao.insertSafetyMedia(media)

    suspend fun updateSafetyMediaStatus(mediaId: Long, status: String, notes: String) {
        dao.updateSafetyMediaStatus(mediaId, status, notes)
    }
}
