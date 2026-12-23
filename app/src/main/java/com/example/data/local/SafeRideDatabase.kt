package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.SampleData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        DriverEntity::class,
        BookingInquiryEntity::class,
        ChatMessageEntity::class,
        ChildSafetyLogEntity::class,
        RideOtpEntity::class,
        DriverReviewEntity::class,
        ComplaintEntity::class,
        PassengerVerificationEntity::class,
        GpsPointEntity::class,
        UserAccountEntity::class,
        HotelRestaurantEntity::class,
        MenuItemEntity::class,
        WalletTransactionEntity::class,
        FoodOrderEntity::class,
        RestaurantReviewEntity::class,
        SponsoredBannerEntity::class,
        SupportTicketEntity::class,
        SecurityAlertEntity::class,
        MessageLogEntity::class,
        SafetyMediaEntity::class
    ],
    version = 19,
    exportSchema = false
)
abstract class SafeRideDatabase : RoomDatabase() {
    abstract fun safeRideDao(): SafeRideDao

    companion object {
        @Volatile
        private var INSTANCE: SafeRideDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE drivers ADD COLUMN cnicNumber TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN homeAddress TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN licenseNumber TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN driverPhotoPath TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN cnicPhotoPath TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN licensePhotoPath TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE drivers ADD COLUMN serviceMode TEXT NOT NULL DEFAULT 'Monthly Pick & Drop'")
                db.execSQL("ALTER TABLE drivers ADD COLUMN pricingUnit TEXT NOT NULL DEFAULT 'month'")
                db.execSQL("ALTER TABLE drivers ADD COLUMN fromCity TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN toCity TEXT NOT NULL DEFAULT ''")

                val now = System.currentTimeMillis()
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO drivers (
                        id, fullName, phoneNumber, vehicleType, vehicleModel, registrationNumber,
                        primaryArea, routeDescription, morningTime, afternoonTime,
                        availableSeats, totalSeats, monthlyFeePkr, isAc, isVerified, serviceFocus,
                        serviceMode, pricingUnit, fromCity, toCity,
                        cnicNumber, homeAddress, licenseNumber,
                        driverPhotoPath, cnicPhotoPath, licensePhotoPath, createdAt
                    ) VALUES
                    (6, 'Nadeem Lashari', '0304-9182736', 'Rickshaw', 'Sazgar CNG Auto Rickshaw', 'KTR-882',
                     'Kotri', 'Kotri Station, Al-Mehran Town → Hyderabad Latifabad, Saddar & City Gate', '6:00 AM', '11:00 PM',
                     3, 3, 350, 0, 1, 'Kotri → Hyderabad Trip',
                     'Point-to-Point', 'trip', 'Kotri', 'Hyderabad',
                     '41301-4429182-1', 'Mohalla Sikanderabad, Kotri, District Jamshoro', 'KTR-RKS-8821',
                     '', '', '', ${now - 30 * 60_000L}),
                    (7, 'Faisal Brohi', '0331-6645210', 'Car', 'Suzuki Wagon R VXL', 'JSM-514',
                     'Kotri', 'Kotri, Jamshoro Colony → Hyderabad, Civil Hospital, Auto Bhan & Anywhere', 'Anytime', '24/7 On-Call',
                     4, 4, 1200, 1, 1, 'Family Private Booking',
                     'Family Booking', 'trip', 'Kotri', 'Hyderabad',
                     '41301-8891234-3', 'House 19, Jamshoro Colony, Kotri', 'JSM-MTR-5140',
                     '', '', '', ${now - 25 * 60_000L}),
                    (8, 'Zubair Ahmed', '0315-3029481', 'Car', 'Suzuki Cultus VXR', 'HYJ-3302',
                     'Saddar', 'Available from Hyderabad to Kotri, Jamshoro, Karachi & anywhere in Sindh', 'Flexible', 'Full Day Rent',
                     4, 4, 3500, 1, 1, 'Budget Car Rental',
                     'For Rent', 'day', 'Hyderabad', 'Anywhere',
                     '41304-6672109-5', 'Flat 8, Gulistan-e-Sajjad, Qasimabad, Hyderabad', 'HYD-MTR-33021',
                     '', '', '', ${now - 20 * 60_000L}),
                    (9, 'Raza Muhammad', '0344-7710293', 'Hiace', 'Toyota Hiace Family Van', 'HYD-6490',
                     'Latifabad', 'Family picnics, weddings & outstation trips across Hyderabad, Kotri & Karachi', 'Flexible', 'Full Day Rent',
                     12, 12, 7500, 1, 0, 'Family Rental (Cheap)',
                     'For Rent', 'day', 'Hyderabad', 'Anywhere',
                     '41303-5120987-7', 'House 88, Unit 8, Latifabad, Hyderabad', 'HYD-PSV-64905',
                     '', '', '', ${now - 15 * 60_000L})
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS chat_messages (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        driverId INTEGER NOT NULL,
                        senderRole TEXT NOT NULL,
                        senderName TEXT NOT NULL,
                        messageText TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(driverId) REFERENCES drivers(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_chat_messages_driverId ON chat_messages(driverId)")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val now = System.currentTimeMillis()
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO drivers (
                        id, fullName, phoneNumber, vehicleType, vehicleModel, registrationNumber,
                        primaryArea, routeDescription, morningTime, afternoonTime,
                        availableSeats, totalSeats, monthlyFeePkr, isAc, isVerified, serviceFocus,
                        serviceMode, pricingUnit, fromCity, toCity,
                        cnicNumber, homeAddress, licenseNumber,
                        driverPhotoPath, cnicPhotoPath, licensePhotoPath, createdAt
                    ) VALUES
                    (10, 'Shahid Mahmood', '0300-4451982', 'Car', 'Toyota Corolla Altis AC', 'LHR-9041',
                     'Lahore', 'Lahore Gulberg, DHA → Islamabad, Murree & All Pakistan Family Trips (Drop Only or Return)', '24/7 Ready', 'Return Option',
                     4, 4, 4500, 1, 1, 'Family Trip & Drop Only',
                     'Family Booking', 'day', 'Lahore', 'Islamabad',
                     '35202-8843219-1', 'House 32, Street 11, Johar Town, Lahore', 'LHR-MTR-90411',
                     '', '', '', ${now - 10 * 60_000L}),
                    (11, 'Waqas Siddiqui', '0321-7789021', 'School Van', 'Suzuki APV Family Van AC', 'KHI-3827',
                     'Karachi', 'Karachi Gulshan, Clifton → Hyderabad, Thatta & All Pakistan Family Trips', 'Flexible', 'Return Option',
                     7, 7, 5500, 1, 1, 'Family Van Trip',
                     'Family Booking', 'day', 'Karachi', 'Hyderabad',
                     '42101-6712345-3', 'Flat 12, Block 10, Gulshan-e-Iqbal, Karachi', 'KHI-LTV-38274',
                     '', '', '', ${now - 5 * 60_000L})
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE drivers ADD COLUMN email TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE booking_inquiries ADD COLUMN parentEmail TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN photoPath TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS child_safety_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        driverId INTEGER NOT NULL,
                        driverName TEXT NOT NULL,
                        dateKey TEXT NOT NULL,
                        phase TEXT NOT NULL,
                        timeLabel TEXT NOT NULL,
                        expectedCount INTEGER NOT NULL,
                        countedChildren INTEGER NOT NULL,
                        photoPath TEXT NOT NULL,
                        note TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(driverId) REFERENCES drivers(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_child_safety_logs_driverId ON child_safety_logs(driverId)")
                db.execSQL("UPDATE drivers SET email = 'aslam.van@saferide.pk' WHERE id = 1")
                db.execSQL("UPDATE drivers SET email = 'kamran.hiace@saferide.pk' WHERE id = 2")
                db.execSQL("UPDATE drivers SET email = 'imran.car@saferide.pk' WHERE id = 3")
                db.execSQL("UPDATE drivers SET email = 'sattar.van@saferide.pk' WHERE id = 4")
                db.execSQL("UPDATE drivers SET email = 'tariq.hiace@saferide.pk' WHERE id = 5")
                db.execSQL("UPDATE drivers SET email = 'nadeem.rickshaw@saferide.pk' WHERE id = 6")
                db.execSQL("UPDATE drivers SET email = 'faisal.family@saferide.pk' WHERE id = 7")
                db.execSQL("UPDATE drivers SET email = 'zubair.rent@saferide.pk' WHERE id = 8")
                db.execSQL("UPDATE drivers SET email = 'raza.van@saferide.pk' WHERE id = 9")
                db.execSQL("UPDATE drivers SET email = 'shahid.trips@saferide.pk' WHERE id = 10")
                db.execSQL("UPDATE drivers SET email = 'waqas.apv@saferide.pk' WHERE id = 11")
                db.execSQL("UPDATE booking_inquiries SET parentEmail = 'sana.ahmed@example.pk' WHERE id = 1")
                db.execSQL("UPDATE booking_inquiries SET parentEmail = 'bilal.rajput@example.pk' WHERE id = 2")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE drivers ADD COLUMN isOwnerSubmittingForDriver INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE drivers ADD COLUMN ownerName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN ownerPhone TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN livenessPhotoPath TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN aiVerificationStatus TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN aiVerificationSummary TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN aiConfidenceScore INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS ride_otps (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        driverId INTEGER NOT NULL,
                        driverName TEXT NOT NULL,
                        passengerName TEXT NOT NULL,
                        phase TEXT NOT NULL,
                        otpCode TEXT NOT NULL,
                        status TEXT NOT NULL,
                        attempts INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        expiresAt INTEGER NOT NULL,
                        verifiedAt INTEGER,
                        FOREIGN KEY(driverId) REFERENCES drivers(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_ride_otps_driverId ON ride_otps(driverId)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS driver_reviews (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        driverId INTEGER NOT NULL,
                        driverName TEXT NOT NULL,
                        reviewerName TEXT NOT NULL,
                        overallRating INTEGER NOT NULL,
                        behaviorRating INTEGER NOT NULL,
                        goodnessRating INTEGER NOT NULL,
                        safetyRating INTEGER NOT NULL,
                        comment TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(driverId) REFERENCES drivers(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_driver_reviews_driverId ON driver_reviews(driverId)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS complaints (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        driverId INTEGER NOT NULL,
                        driverName TEXT NOT NULL,
                        reporterName TEXT NOT NULL,
                        reporterEmail TEXT NOT NULL,
                        category TEXT NOT NULL,
                        severity TEXT NOT NULL,
                        description TEXT NOT NULL,
                        status TEXT NOT NULL,
                        adminNote TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        resolvedAt INTEGER,
                        FOREIGN KEY(driverId) REFERENCES drivers(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_complaints_driverId ON complaints(driverId)")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE drivers ADD COLUMN hasRouteAssigned INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS passenger_verifications (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        fullName TEXT NOT NULL,
                        phoneNumber TEXT NOT NULL,
                        email TEXT NOT NULL,
                        cnicNumber TEXT NOT NULL,
                        homeAddress TEXT NOT NULL,
                        passengerPhotoPath TEXT NOT NULL,
                        cnicPhotoPath TEXT NOT NULL,
                        status TEXT NOT NULL,
                        adminNote TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        reviewedAt INTEGER
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE drivers ADD COLUMN livenessVideoPath TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE drivers ADD COLUMN gpsStatus TEXT NOT NULL DEFAULT 'OFF'")
                db.execSQL("ALTER TABLE drivers ADD COLUMN gpsLat REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE drivers ADD COLUMN gpsLng REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE drivers ADD COLUMN gpsSpeedKmh REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE drivers ADD COLUMN gpsAccuracyM REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE drivers ADD COLUMN gpsLastUpdatedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE drivers ADD COLUMN gpsLastOffAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE drivers ADD COLUMN gpsAutoOffNote TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS gps_points (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        driverId INTEGER NOT NULL,
                        phase TEXT NOT NULL,
                        latitude REAL NOT NULL,
                        longitude REAL NOT NULL,
                        speedKmh REAL NOT NULL,
                        accuracyM REAL NOT NULL,
                        recordedAt INTEGER NOT NULL,
                        FOREIGN KEY(driverId) REFERENCES drivers(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_gps_points_driverId ON gps_points(driverId)")
            }
        }

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE drivers ADD COLUMN approvalStatus TEXT NOT NULL DEFAULT 'APPROVED'")
            }
        }

        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE drivers ADD COLUMN aiAuthenticityStatus TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN aiRecommendation TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN aiReportText TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN aiCheckedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE drivers ADD COLUMN aiReportSentToAdmin INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val now = System.currentTimeMillis()
                val trialEnd = now + 30L * 24L * 60L * 60L * 1000L
                db.execSQL("ALTER TABLE drivers ADD COLUMN subscriptionStatus TEXT NOT NULL DEFAULT 'FREE_TRIAL'")
                db.execSQL("ALTER TABLE drivers ADD COLUMN trialStartAt INTEGER NOT NULL DEFAULT $now")
                db.execSQL("ALTER TABLE drivers ADD COLUMN trialEndsAt INTEGER NOT NULL DEFAULT $trialEnd")
                db.execSQL("ALTER TABLE drivers ADD COLUMN paidUntilAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE drivers ADD COLUMN paymentScreenshotPath TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN paymentTxId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN paymentAmountPkr INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE drivers ADD COLUMN paymentSubmittedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE drivers ADD COLUMN paymentAiStatus TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN paymentAiConfidence INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE drivers ADD COLUMN paymentAiSummary TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN paymentAiReportText TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN paymentCheckedAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS user_accounts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        email TEXT NOT NULL,
                        role TEXT NOT NULL,
                        fullName TEXT NOT NULL,
                        phoneNumber TEXT NOT NULL,
                        cnicNumber TEXT NOT NULL DEFAULT '',
                        homeAddress TEXT NOT NULL DEFAULT '',
                        photoPath TEXT NOT NULL DEFAULT '',
                        cnicPhotoPath TEXT NOT NULL DEFAULT '',
                        passwordHash TEXT NOT NULL,
                        isEmailVerified INTEGER NOT NULL DEFAULT 0,
                        otpHash TEXT NOT NULL DEFAULT '',
                        otpPurpose TEXT NOT NULL DEFAULT '',
                        otpExpiresAt INTEGER NOT NULL DEFAULT 0,
                        otpLastSentAt INTEGER NOT NULL DEFAULT 0,
                        failedOtpAttempts INTEGER NOT NULL DEFAULT 0,
                        failedPasswordAttempts INTEGER NOT NULL DEFAULT 0,
                        lockedUntilAt INTEGER NOT NULL DEFAULT 0,
                        lastLoginAt INTEGER NOT NULL DEFAULT 0,
                        lastLoginSummary TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_user_accounts_email ON user_accounts(email)")
            }
        }

        private val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val now = System.currentTimeMillis()
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS hotels_restaurants (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        ownerEmail TEXT NOT NULL,
                        name TEXT NOT NULL,
                        businessCategory TEXT NOT NULL DEFAULT 'Restaurant',
                        city TEXT NOT NULL,
                        area TEXT NOT NULL DEFAULT '',
                        address TEXT NOT NULL DEFAULT '',
                        phoneNumber TEXT NOT NULL,
                        descriptionIdea TEXT NOT NULL DEFAULT '',
                        defaultDeliveryTime TEXT NOT NULL DEFAULT '30-40 min',
                        coverPhotoPath TEXT NOT NULL DEFAULT '',
                        isOpen INTEGER NOT NULL DEFAULT 1,
                        isVerified INTEGER NOT NULL DEFAULT 1,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_hotels_restaurants_ownerEmail ON hotels_restaurants(ownerEmail)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS menu_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        hotelId INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        category TEXT NOT NULL DEFAULT 'Biryani',
                        pricePkr INTEGER NOT NULL,
                        deliveryTime TEXT NOT NULL DEFAULT '30-40 min',
                        description TEXT NOT NULL DEFAULT '',
                        photoPath TEXT NOT NULL DEFAULT '',
                        isAvailable INTEGER NOT NULL DEFAULT 1,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(hotelId) REFERENCES hotels_restaurants(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_menu_items_hotelId ON menu_items(hotelId)")

                // Seed 2 Bike Riders (id 12 & 13) safely
                val trialEnd = now + 30L * 24L * 60L * 60L * 1000L
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO drivers (
                        id, fullName, phoneNumber, vehicleType, vehicleModel, registrationNumber,
                        primaryArea, routeDescription, morningTime, afternoonTime,
                        availableSeats, totalSeats, monthlyFeePkr, isAc, isVerified, serviceFocus,
                        serviceMode, pricingUnit, fromCity, toCity,
                        cnicNumber, homeAddress, licenseNumber,
                        driverPhotoPath, cnicPhotoPath, licensePhotoPath, email,
                        isOwnerSubmittingForDriver, ownerName, ownerPhone,
                        livenessPhotoPath, livenessVideoPath,
                        aiVerificationStatus, aiVerificationSummary, aiConfidenceScore,
                        aiAuthenticityStatus, aiRecommendation, aiReportText, aiCheckedAt, aiReportSentToAdmin,
                        hasRouteAssigned,
                        gpsStatus, gpsLat, gpsLng, gpsSpeedKmh, gpsAccuracyM, gpsLastUpdatedAt, gpsLastOffAt, gpsAutoOffNote,
                        approvalStatus, subscriptionStatus, trialStartAt, trialEndsAt, paidUntilAt,
                        paymentScreenshotPath, paymentTxId, paymentAmountPkr, paymentSubmittedAt,
                        paymentAiStatus, paymentAiConfidence, paymentAiSummary, paymentAiReportText, paymentCheckedAt,
                        createdAt
                    ) VALUES
                    (12, 'Arslan Memon', '0312-4490812', 'Bike Rider', 'Honda CD 70 (Fast Delivery & Ride)', 'HYD-B-7742',
                     'Latifabad', 'Latifabad, Qasimabad, Auto Bhan & Kotri • Fast Solo Rides & Food/Parcel Delivery', '7:00 AM', '11:30 PM',
                     1, 1, 180, 0, 1, 'Quick Bike Ride & Delivery',
                     'Point-to-Point', 'trip', 'Hyderabad', 'Kotri',
                     '41303-2241980-1', 'Street 9, Unit 6, Latifabad, Hyderabad', 'HYD-MC-77421',
                     '', '', '', 'arslan.bike@saferide.pk',
                     0, '', '', '', '',
                     '', '', 0, '', '', '', 0, 0,
                     1,
                     'OFF', 0.0, 0.0, 0.0, 0.0, 0, 0, '',
                     'APPROVED', 'FREE_TRIAL', $now, $trialEnd, 0,
                     '', '', 0, 0, '', 0, '', '', 0,
                     ${now - 3 * 60_000L}),
                    (13, 'Usman Qureshi', '0345-8821044', 'Bike Rider', 'Honda CG 125 Special Edition', 'KHI-M-9034',
                     'Karachi', 'Gulshan, Clifton, Saddar & Johar • Express City Rides & Restaurant Delivery', '8:00 AM', '12:00 AM',
                     1, 1, 220, 0, 1, 'Express Bike & Food Drop',
                     'Point-to-Point', 'trip', 'Karachi', 'Anywhere',
                     '42101-7752103-5', 'Block 7, Gulshan-e-Iqbal, Karachi', 'KHI-MC-90342',
                     '', '', '', 'usman.rider@saferide.pk',
                     0, '', '', '', '',
                     '', '', 0, '', '', '', 0, 0,
                     1,
                     'OFF', 0.0, 0.0, 0.0, 0.0, 0, 0, '',
                     'APPROVED', 'FREE_TRIAL', $now, $trialEnd, 0,
                     '', '', 0, 0, '', 0, '', '', 0,
                     ${now - 2 * 60_000L})
                    """.trimIndent()
                )

                // Seed 2 sample Hotels & Restaurants + 4 menu items
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO hotels_restaurants (
                        id, ownerEmail, name, businessCategory, city, area, address, phoneNumber,
                        descriptionIdea, defaultDeliveryTime, coverPhotoPath, isOpen, isVerified, createdAt
                    ) VALUES
                    (1, 'royal.tandoor@saferide.pk', 'Royal Tandoor & Biryani House', 'Restaurant', 'Hyderabad', 'Auto Bhan',
                     'Main Auto Bhan Road, near Pizza Point, Hyderabad', '0300-5541290',
                     'Slow-cooked Sindhi dum biryani, live charcoal BBQ platters & fresh garlic naan delivered hot by SafeRide Bike Riders.',
                     '30-40 min', '', 1, 1, ${now - 120 * 60_000L}),
                    (2, 'indus.grand@saferide.pk', 'Indus Grand Hotel & Cafe', 'Hotel', 'Karachi', 'Clifton',
                     'Block 4, Clifton Main Boulevard, Karachi', '0321-6642311',
                     'Family dining, sizzling mutton karahi, crispy zinger combos, fresh juices & midnight desserts.',
                     '25-35 min', '', 1, 1, ${now - 90 * 60_000L})
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    INSERT OR IGNORE INTO menu_items (
                        id, hotelId, name, category, pricePkr, deliveryTime, description, photoPath, isAvailable, createdAt
                    ) VALUES
                    (1, 1, 'Special Chicken Dum Biryani', 'Biryani', 480, '25-35 min',
                     'Full plate aromatic basmati rice with tender chicken, raita & kachumber salad.', '', 1, ${now - 80 * 60_000L}),
                    (2, 1, 'Charcoal Seekh Kebab Platter', 'BBQ', 950, '30-40 min',
                     '6 smoky beef & chicken seekh kebabs served with 2 garlic naan & mint chutney.', '', 1, ${now - 75 * 60_000L}),
                    (3, 2, 'Crispy Zinger Burger Combo', 'Fast Food', 690, '20-30 min',
                     'Double crunchy fillet burger with seasoned fries & chilled soft drink.', '', 1, ${now - 70 * 60_000L}),
                    (4, 2, 'Half Peshawari Mutton Karahi', 'Karahi & Desi', 1650, '35-45 min',
                     'Freshly cooked in pure desi ghee with black pepper, tomatoes & ginger.', '', 1, ${now - 65 * 60_000L})
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val now = System.currentTimeMillis()
                val trialEnd = now + 30L * 24L * 60L * 60L * 1000L

                // Extend user_accounts with Wallet, 30-Day Free Trial, Emergency Guardian & Encrypted fields
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN walletBalancePkr INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN trialStartedAt INTEGER NOT NULL DEFAULT $now")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN trialEndsAt INTEGER NOT NULL DEFAULT $trialEnd")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN trialEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN emergencyContactName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN emergencyContactPhone TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN encryptedPhone TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN encryptedCnic TEXT NOT NULL DEFAULT ''")

                // Extend booking_inquiries with 4-digit Ride Start OTP, SOS Flag & Ride Hash Chain fields
                db.execSQL("ALTER TABLE booking_inquiries ADD COLUMN rideOtpCode TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE booking_inquiries ADD COLUMN isOtpVerified INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE booking_inquiries ADD COLUMN sosTriggered INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE booking_inquiries ADD COLUMN sosTriggeredAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE booking_inquiries ADD COLUMN completedFarePkr INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE booking_inquiries ADD COLUMN commissionPkr INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE booking_inquiries ADD COLUMN rideLedgerHash TEXT NOT NULL DEFAULT ''")

                // Wallet Transactions Ledger (SHA-256 hash chain)
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS wallet_transactions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userEmail TEXT NOT NULL,
                        userName TEXT NOT NULL DEFAULT '',
                        userRole TEXT NOT NULL DEFAULT 'PARENT',
                        txType TEXT NOT NULL,
                        amountPkr INTEGER NOT NULL,
                        balanceAfterPkr INTEGER NOT NULL,
                        paymentMethod TEXT NOT NULL DEFAULT 'Wallet',
                        referenceCode TEXT NOT NULL DEFAULT '',
                        note TEXT NOT NULL DEFAULT '',
                        status TEXT NOT NULL DEFAULT 'APPROVED',
                        previousHash TEXT NOT NULL,
                        txHash TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        reviewedAt INTEGER
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_wallet_transactions_userEmail ON wallet_transactions(userEmail)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_wallet_transactions_status ON wallet_transactions(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_wallet_transactions_createdAt ON wallet_transactions(createdAt)")

                // Food Orders
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS food_orders (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        hotelId INTEGER NOT NULL,
                        hotelName TEXT NOT NULL,
                        ownerEmail TEXT NOT NULL,
                        customerEmail TEXT NOT NULL,
                        customerName TEXT NOT NULL,
                        customerPhone TEXT NOT NULL,
                        deliveryAddress TEXT NOT NULL,
                        itemsSummary TEXT NOT NULL,
                        totalAmountPkr INTEGER NOT NULL,
                        commissionPkr INTEGER NOT NULL DEFAULT 0,
                        status TEXT NOT NULL DEFAULT 'PENDING',
                        notes TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_food_orders_hotelId ON food_orders(hotelId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_food_orders_ownerEmail ON food_orders(ownerEmail)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_food_orders_customerEmail ON food_orders(customerEmail)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_food_orders_status ON food_orders(status)")

                // Restaurant Reviews
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS restaurant_reviews (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        hotelId INTEGER NOT NULL,
                        hotelName TEXT NOT NULL,
                        reviewerName TEXT NOT NULL,
                        reviewerEmail TEXT NOT NULL DEFAULT '',
                        starRating INTEGER NOT NULL,
                        sentiment TEXT NOT NULL DEFAULT 'GOOD',
                        tags TEXT NOT NULL DEFAULT '',
                        comment TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(hotelId) REFERENCES hotels_restaurants(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_restaurant_reviews_hotelId ON restaurant_reviews(hotelId)")

                // Sponsored Banners & Ad Manager
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS sponsored_banners (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        subtitle TEXT NOT NULL DEFAULT '',
                        imageUrl TEXT NOT NULL DEFAULT '',
                        targetType TEXT NOT NULL DEFAULT 'RESTAURANT',
                        targetValue TEXT NOT NULL DEFAULT '',
                        placement TEXT NOT NULL DEFAULT 'PASSENGER_HOME',
                        ownerEmail TEXT NOT NULL DEFAULT '',
                        feePaidPkr INTEGER NOT NULL DEFAULT 0,
                        isActive INTEGER NOT NULL DEFAULT 1,
                        approvalStatus TEXT NOT NULL DEFAULT 'APPROVED',
                        viewsCount INTEGER NOT NULL DEFAULT 0,
                        clicksCount INTEGER NOT NULL DEFAULT 0,
                        expiresAt INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sponsored_banners_placement ON sponsored_banners(placement)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sponsored_banners_isActive ON sponsored_banners(isActive)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sponsored_banners_approvalStatus ON sponsored_banners(approvalStatus)")

                // Support Tickets (Help & Report Issue)
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS support_tickets (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userEmail TEXT NOT NULL DEFAULT '',
                        userName TEXT NOT NULL DEFAULT '',
                        userRole TEXT NOT NULL DEFAULT 'PARENT',
                        issueType TEXT NOT NULL,
                        message TEXT NOT NULL,
                        status TEXT NOT NULL DEFAULT 'OPEN',
                        adminNote TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL,
                        resolvedAt INTEGER
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_support_tickets_status ON support_tickets(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_support_tickets_createdAt ON support_tickets(createdAt)")

                // Seed initial restaurant reviews & non-intrusive sponsored banners
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO restaurant_reviews (
                        id, hotelId, hotelName, reviewerName, reviewerEmail, starRating, sentiment, tags, comment, createdAt
                    ) VALUES
                    (1, 1, 'Royal Tandoor & Biryani House', 'Ayesha Khan', 'ayesha@example.pk', 5, 'GOOD', 'Good Food,Fast Delivery', 'Hot aromatic Sindhi biryani arrived in 25 minutes. SafeRide rider was polite!', ${now - 6 * 3600_000L}),
                    (2, 1, 'Royal Tandoor & Biryani House', 'Zain Ali', 'zain@example.pk', 4, 'GOOD', 'Good Food,Great Value', 'BBQ platter tasted great and portion size was generous.', ${now - 3 * 3600_000L}),
                    (3, 2, 'Indus Grand Hotel & Cafe', 'Hira Siddiqui', 'hira@example.pk', 5, 'GOOD', 'Good Food,Hygienic', 'Crispy zinger combo and mutton karahi were fresh and neatly packed.', ${now - 2 * 3600_000L})
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    INSERT OR IGNORE INTO sponsored_banners (
                        id, title, subtitle, imageUrl, targetType, targetValue, placement, ownerEmail, feePaidPkr, isActive, approvalStatus, viewsCount, clicksCount, expiresAt, createdAt
                    ) VALUES
                    (1, 'Royal Tandoor Biryani — 15% Off', 'Featured Hyderabad Kitchen • Free SafeRide Rider Drop on PKR 1,500+', '', 'RESTAURANT', '1', 'PASSENGER_HOME', 'royal.tandoor@saferide.pk', 1000, 1, 'APPROVED', 128, 19, $trialEnd, ${now - 5 * 3600_000L}),
                    (2, 'Indus Grand Family Karahi Deal', 'Clifton, Karachi • Fresh Mutton Karahi + 4 Naan Special', '', 'RESTAURANT', '2', 'PASSENGER_HOME', 'indus.grand@saferide.pk', 1000, 1, 'APPROVED', 94, 14, $trialEnd, ${now - 4 * 3600_000L}),
                    (3, 'Driver Fuel & Oil Service Discount', 'Save PKR 250 on engine oil change at partner stations in Hyderabad & Karachi', '', 'OFFER', '', 'DRIVER_DASHBOARD', '', 0, 1, 'APPROVED', 62, 9, $trialEnd, ${now - 2 * 3600_000L})
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Flexible Driving License Options + AI Verification Tier + Anti-Impersonation Selfie Check
                db.execSQL("ALTER TABLE drivers ADD COLUMN licenseStatus TEXT NOT NULL DEFAULT 'PERMANENT'")
                db.execSQL("ALTER TABLE drivers ADD COLUMN vehicleRegCardPhotoPath TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN licenseGraceEndsAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE drivers ADD COLUMN verificationTier TEXT NOT NULL DEFAULT 'MANUAL_APPROVED'")
                db.execSQL("ALTER TABLE drivers ADD COLUMN reviewFlagReason TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drivers ADD COLUMN lastSelfieCheckAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE drivers ADD COLUMN ridesSinceSelfieCheck INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE drivers ADD COLUMN isOnline INTEGER NOT NULL DEFAULT 0")

                // User Account Freeze & Data Privacy Consents
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN isFrozen INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN shareLocationConsent INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN shareAnalyticsConsent INTEGER NOT NULL DEFAULT 1")

                // Encrypted Audio Blackbox attachment on Complaints
                db.execSQL("ALTER TABLE complaints ADD COLUMN audioBlackboxPath TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE complaints ADD COLUMN audioDurationSec INTEGER NOT NULL DEFAULT 0")

                // Real-Time Security & Fraud Alerts Center table
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS security_alerts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        alertType TEXT NOT NULL,
                        severity TEXT NOT NULL,
                        targetEmail TEXT NOT NULL DEFAULT '',
                        targetName TEXT NOT NULL DEFAULT '',
                        message TEXT NOT NULL,
                        isResolved INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_security_alerts_alertType ON security_alerts(alertType)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_security_alerts_isResolved ON security_alerts(isResolved)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_security_alerts_createdAt ON security_alerts(createdAt)")
            }
        }

        private val MIGRATION_18_19 = object : Migration(18, 19) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Booking inquiries privacy/invoice/expiry columns
                db.execSQL("ALTER TABLE booking_inquiries ADD COLUMN invoiceNumber TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE booking_inquiries ADD COLUMN captainCode TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE booking_inquiries ADD COLUMN passengerCode TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE booking_inquiries ADD COLUMN completedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE booking_inquiries ADD COLUMN guardianToken TEXT NOT NULL DEFAULT ''")

                // Food orders pickup privacy card & handover PIN columns
                db.execSQL("ALTER TABLE food_orders ADD COLUMN invoiceNumber TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE food_orders ADD COLUMN pickupToken TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE food_orders ADD COLUMN restaurantCode TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE food_orders ADD COLUMN captainId INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE food_orders ADD COLUMN captainCode TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE food_orders ADD COLUMN captainFirstName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE food_orders ADD COLUMN captainPlate TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE food_orders ADD COLUMN captainPhotoPath TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE food_orders ADD COLUMN handoverPin TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE food_orders ADD COLUMN handoverVerified INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE food_orders ADD COLUMN etaMinutes INTEGER NOT NULL DEFAULT 8")
                db.execSQL("ALTER TABLE food_orders ADD COLUMN prepMinutes INTEGER NOT NULL DEFAULT 20")

                // Central SMS & WhatsApp Message Logs table
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS message_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        direction TEXT NOT NULL,
                        channel TEXT NOT NULL,
                        invoiceNumber TEXT NOT NULL DEFAULT '',
                        recipientRole TEXT NOT NULL,
                        maskedTargetId TEXT NOT NULL,
                        eventType TEXT NOT NULL,
                        messageBody TEXT NOT NULL,
                        otpStatus TEXT NOT NULL DEFAULT 'N/A',
                        deliveryStatus TEXT NOT NULL DEFAULT 'DELIVERED',
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_message_logs_invoiceNumber ON message_logs(invoiceNumber)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_message_logs_maskedTargetId ON message_logs(maskedTargetId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_message_logs_channel ON message_logs(channel)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_message_logs_direction ON message_logs(direction)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_message_logs_createdAt ON message_logs(createdAt)")

                // Safety Media & SOS Vault (10s verification videos, voice notes, silent SOS)
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS safety_media (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        invoiceNumber TEXT NOT NULL,
                        inquiryId INTEGER NOT NULL DEFAULT 0,
                        captainCode TEXT NOT NULL DEFAULT '',
                        passengerCode TEXT NOT NULL DEFAULT '',
                        mediaType TEXT NOT NULL,
                        filePath TEXT NOT NULL DEFAULT '',
                        durationSec INTEGER NOT NULL DEFAULT 10,
                        status TEXT NOT NULL DEFAULT 'UPLOADED',
                        expiresAt INTEGER NOT NULL,
                        notes TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_safety_media_invoiceNumber ON safety_media(invoiceNumber)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_safety_media_captainCode ON safety_media(captainCode)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_safety_media_mediaType ON safety_media(mediaType)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_safety_media_createdAt ON safety_media(createdAt)")
            }
        }

        fun getInstance(context: Context): SafeRideDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): SafeRideDatabase {
            return Room.databaseBuilder(
                context,
                SafeRideDatabase::class.java,
                "saferide_database"
            )
                .addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5,
                    MIGRATION_5_6,
                    MIGRATION_6_7,
                    MIGRATION_7_8,
                    MIGRATION_8_9,
                    MIGRATION_9_10,
                    MIGRATION_10_11,
                    MIGRATION_11_12,
                    MIGRATION_12_13,
                    MIGRATION_13_14,
                    MIGRATION_14_15,
                    MIGRATION_15_16,
                    MIGRATION_16_17,
                    MIGRATION_17_18,
                    MIGRATION_18_19
                )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                            val dao = getInstance(context).safeRideDao()
                            dao.insertDrivers(SampleData.sampleDrivers)
                            dao.insertInquiries(SampleData.sampleInquiries)
                            dao.insertHotels(SampleData.sampleHotels)
                            dao.insertMenuItems(SampleData.sampleMenuItems)
                            dao.insertRestaurantReviews(SampleData.sampleRestaurantReviews)
                            dao.insertSponsoredBanners(SampleData.sampleSponsoredBanners)
                        }
                    }
                })
                .build()
        }
    }
}
