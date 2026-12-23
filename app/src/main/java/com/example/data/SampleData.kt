package com.example.data

import com.example.data.local.BookingInquiryEntity
import com.example.data.local.DriverEntity
import com.example.data.local.HotelRestaurantEntity
import com.example.data.local.InquiryStatus
import com.example.data.local.MenuItemEntity
import com.example.data.local.RestaurantReviewEntity
import com.example.data.local.SponsoredBannerEntity

object SampleData {
    val hyderabadAreas = listOf(
        "Karachi",
        "Lahore",
        "Islamabad",
        "Hyderabad",
        "Kotri",
        "Jamshoro",
        "Rawalpindi",
        "Multan",
        "Faisalabad",
        "Peshawar",
        "Quetta",
        "Qasimabad",
        "Latifabad",
        "Auto Bhan",
        "Saddar"
    )

    val allPakistanCities = listOf(
        "Karachi",
        "Lahore",
        "Islamabad",
        "Rawalpindi",
        "Hyderabad",
        "Kotri",
        "Jamshoro",
        "Faisalabad",
        "Multan",
        "Peshawar",
        "Quetta",
        "Sialkot",
        "Gujranwala",
        "Bahawalpur",
        "Sargodha",
        "Sukkur",
        "Larkana",
        "Nawabshah",
        "Mirpurkhas",
        "Thatta",
        "Badin",
        "Mardan",
        "Abbottabad",
        "Murree",
        "Sahiwal",
        "Kasur",
        "Okara",
        "Jhelum",
        "Gujrat",
        "Rahim Yar Khan",
        "Dera Ghazi Khan",
        "Gwadar",
        "Turbat",
        "Muzaffarabad",
        "Mirpur",
        "Gilgit",
        "Skardu",
        "Qasimabad",
        "Qasimabad, Hyderabad",
        "Latifabad",
        "Latifabad, Hyderabad",
        "Auto Bhan, Hyderabad",
        "Saddar, Hyderabad",
        "City Gate, Hyderabad",
        "Civil Hospital, Hyderabad",
        "Khairpur",
        "Hala",
        "Matiari",
        "Tando Allahyar",
        "Tando Adam",
        "Shahdadpur",
        "Dadu",
        "Jacobabad",
        "Shikarpur",
        "Auto Bhan",
        "Saddar",
        "Gulshan-e-Iqbal, Karachi",
        "Clifton, Karachi",
        "DHA, Karachi",
        "North Nazimabad, Karachi",
        "Malir, Karachi",
        "Korangi, Karachi",
        "Johar Town, Lahore",
        "Gulberg, Lahore",
        "DHA, Lahore",
        "Model Town, Lahore",
        "F-10, Islamabad",
        "G-9, Islamabad",
        "Blue Area, Islamabad",
        "Gulshan-e-Iqbal",
        "Clifton",
        "Johar Town",
        "DHA",
        "Gulberg"
    )

    val foodAutocompleteKeywords = listOf(
        "Biryani",
        "Burger",
        "Broast",
        "BBQ",
        "Beef Pulao",
        "Butter Chicken",
        "Karahi",
        "Kebab",
        "Korma",
        "Pizza",
        "Paratha",
        "Pasta",
        "Platter",
        "Zinger",
        "Shawarma",
        "Sajji",
        "Haleem",
        "Nihari",
        "Naan",
        "Chinese",
        "Chowmein",
        "Fried Rice",
        "Roll Paratha",
        "Sandwich",
        "Breakfast",
        "Halwa Puri",
        "Chai",
        "Juice",
        "Milkshake",
        "Ice Cream",
        "Dessert",
        "Family Deal"
    )

    val restaurantReviewTags = listOf(
        "Good Food",
        "Fast Delivery",
        "Hygienic",
        "Great Value",
        "Bad Quality",
        "Late Delivery",
        "Cold Food",
        "Missing Item"
    )

    val supportIssueTypes = listOf(
        "App Bug / Error",
        "Ride / Driver Issue",
        "Payment / Wallet Issue",
        "Suggestion"
    )

    val vehicleTypes = listOf(
        "School Van",
        "Hiace",
        "Car",
        "Rickshaw",
        "Bike Rider"
    )

    val hotelBusinessCategories = listOf(
        "All",
        "Restaurant",
        "Hotel",
        "Cafe & Bakery",
        "Fast Food",
        "Desi Dhaba",
        "Sweets & Desserts"
    )

    val foodMenuCategories = listOf(
        "All",
        "Biryani",
        "BBQ",
        "Karahi & Desi",
        "Fast Food",
        "Pizza",
        "Chinese",
        "Breakfast",
        "Drinks",
        "Desserts",
        "Family Deals"
    )

    val serviceModes = listOf(
        "Monthly Pick & Drop",
        "Point-to-Point",
        "Family Booking",
        "For Rent"
    )

    val pricingUnits = listOf(
        "month",
        "trip",
        "day"
    )

    val sampleDrivers: List<DriverEntity>
        get() {
            val now = System.currentTimeMillis()
            return listOf(
                DriverEntity(
                    id = 1L,
                    fullName = "Muhammad Aslam",
                    phoneNumber = "0300-3148290",
                    vehicleType = "School Van",
                    vehicleModel = "Suzuki Bolan",
                    registrationNumber = "HYD-4821",
                    primaryArea = "Qasimabad",
                    routeDescription = "Qasimabad Main Road, Naseem Nagar → Saddar & St. Bonaventure's High School",
                    morningTime = "7:15 AM",
                    afternoonTime = "2:00 PM",
                    availableSeats = 3,
                    totalSeats = 10,
                    monthlyFeePkr = 6000,
                    isAc = false,
                    isVerified = true,
                    serviceFocus = "School Pick & Drop",
                    cnicNumber = "41304-1298431-5",
                    homeAddress = "House 14, Block B, Naseem Nagar, Qasimabad, Hyderabad",
                    licenseNumber = "HYD-LTV-48219",
                    email = "aslam.van@saferide.pk",
                    createdAt = now - 5 * 3600_000L
                ),
                DriverEntity(
                    id = 2L,
                    fullName = "Kamran Shaikh",
                    phoneNumber = "0333-2891045",
                    vehicleType = "Hiace",
                    vehicleModel = "Toyota Hiace Grand Cabin",
                    registrationNumber = "HYE-9014",
                    primaryArea = "Latifabad",
                    routeDescription = "Latifabad Unit 6, 7 & 8, Auto Bhan → The City School & IBA Campus",
                    morningTime = "7:00 AM",
                    afternoonTime = "2:30 PM",
                    availableSeats = 5,
                    totalSeats = 14,
                    monthlyFeePkr = 8500,
                    isAc = true,
                    isVerified = true,
                    serviceFocus = "School & College",
                    cnicNumber = "41303-8841209-1",
                    homeAddress = "Flat 3, Street 8, Latifabad Unit 7, Hyderabad",
                    licenseNumber = "HYD-PSV-90142",
                    email = "kamran.hiace@saferide.pk",
                    createdAt = now - 4 * 3600_000L
                ),
                DriverEntity(
                    id = 3L,
                    fullName = "Imran Qureshi",
                    phoneNumber = "0312-9045512",
                    vehicleType = "Car",
                    vehicleModel = "Toyota Corolla GLi",
                    registrationNumber = "BPL-339",
                    primaryArea = "Auto Bhan",
                    routeDescription = "Auto Bhan Road, Latifabad Unit 2 & 3 → Civil Hospital & Saddar Offices",
                    morningTime = "8:00 AM",
                    afternoonTime = "5:00 PM",
                    availableSeats = 2,
                    totalSeats = 4,
                    monthlyFeePkr = 11000,
                    isAc = true,
                    isVerified = true,
                    serviceFocus = "Office Carpool",
                    cnicNumber = "41302-5567012-7",
                    homeAddress = "Bungalow 22, Auto Bhan Phase 1, Latifabad, Hyderabad",
                    licenseNumber = "HYD-MTR-33910",
                    email = "imran.car@saferide.pk",
                    createdAt = now - 3 * 3600_000L
                ),
                DriverEntity(
                    id = 4L,
                    fullName = "Abdul Sattar Memon",
                    phoneNumber = "0345-6120987",
                    vehicleType = "School Van",
                    vehicleModel = "Suzuki Every",
                    registrationNumber = "HYK-7120",
                    primaryArea = "Jamshoro Road",
                    routeDescription = "Qasimabad Phase 1, Wahdat Colony & Jamshoro Road → MUET & Sindh University",
                    morningTime = "7:30 AM",
                    afternoonTime = "3:00 PM",
                    availableSeats = 4,
                    totalSeats = 7,
                    monthlyFeePkr = 7500,
                    isAc = true,
                    isVerified = true,
                    serviceFocus = "School & University",
                    cnicNumber = "41304-3910442-3",
                    homeAddress = "House 7, Wahdat Colony, Jamshoro Road, Hyderabad",
                    licenseNumber = "HYD-LTV-71204",
                    email = "sattar.van@saferide.pk",
                    createdAt = now - 2 * 3600_000L
                ),
                DriverEntity(
                    id = 5L,
                    fullName = "Tariq Hussain",
                    phoneNumber = "0301-7784321",
                    vehicleType = "Hiace",
                    vehicleModel = "Toyota Hiace",
                    registrationNumber = "HYC-2658",
                    primaryArea = "Latifabad",
                    routeDescription = "Latifabad Unit 10, 11 & 12 → Saddar & Beaconhouse School System",
                    morningTime = "7:20 AM",
                    afternoonTime = "1:45 PM",
                    availableSeats = 1,
                    totalSeats = 12,
                    monthlyFeePkr = 5500,
                    isAc = false,
                    isVerified = true,
                    approvalStatus = "APPROVED",
                    serviceFocus = "School Pick & Drop",
                    cnicNumber = "41303-7712904-9",
                    homeAddress = "House 51, Unit 11, Latifabad, Hyderabad",
                    licenseNumber = "HYD-PSV-26581",
                    email = "tariq.hiace@saferide.pk",
                    createdAt = now - 1 * 3600_000L
                ),
                DriverEntity(
                    id = 6L,
                    fullName = "Nadeem Lashari",
                    phoneNumber = "0304-9182736",
                    vehicleType = "Rickshaw",
                    vehicleModel = "Sazgar CNG Auto Rickshaw",
                    registrationNumber = "KTR-882",
                    primaryArea = "Kotri",
                    routeDescription = "Kotri Station, Al-Mehran Town → Hyderabad Latifabad, Saddar & City Gate",
                    morningTime = "6:00 AM",
                    afternoonTime = "11:00 PM",
                    availableSeats = 3,
                    totalSeats = 3,
                    monthlyFeePkr = 350,
                    isAc = false,
                    isVerified = true,
                    serviceFocus = "Kotri → Hyderabad Trip",
                    serviceMode = "Point-to-Point",
                    pricingUnit = "trip",
                    fromCity = "Kotri",
                    toCity = "Hyderabad",
                    cnicNumber = "41301-4429182-1",
                    homeAddress = "Mohalla Sikanderabad, Kotri, District Jamshoro",
                    licenseNumber = "KTR-RKS-8821",
                    email = "nadeem.rickshaw@saferide.pk",
                    createdAt = now - 30 * 60_000L
                ),
                DriverEntity(
                    id = 7L,
                    fullName = "Faisal Brohi",
                    phoneNumber = "0331-6645210",
                    vehicleType = "Car",
                    vehicleModel = "Suzuki Wagon R VXL",
                    registrationNumber = "JSM-514",
                    primaryArea = "Kotri",
                    routeDescription = "Kotri, Jamshoro Colony → Hyderabad, Civil Hospital, Auto Bhan & Anywhere",
                    morningTime = "Anytime",
                    afternoonTime = "24/7 On-Call",
                    availableSeats = 4,
                    totalSeats = 4,
                    monthlyFeePkr = 1200,
                    isAc = true,
                    isVerified = true,
                    serviceFocus = "Family Private Booking",
                    serviceMode = "Family Booking",
                    pricingUnit = "trip",
                    fromCity = "Kotri",
                    toCity = "Hyderabad",
                    cnicNumber = "41301-8891234-3",
                    homeAddress = "House 19, Jamshoro Colony, Kotri",
                    licenseNumber = "JSM-MTR-5140",
                    email = "faisal.family@saferide.pk",
                    createdAt = now - 25 * 60_000L
                ),
                DriverEntity(
                    id = 8L,
                    fullName = "Zubair Ahmed",
                    phoneNumber = "0315-3029481",
                    vehicleType = "Car",
                    vehicleModel = "Suzuki Cultus VXR",
                    registrationNumber = "HYJ-3302",
                    primaryArea = "Saddar",
                    routeDescription = "Available from Hyderabad to Kotri, Jamshoro, Karachi & anywhere in Sindh",
                    morningTime = "Flexible",
                    afternoonTime = "Full Day Rent",
                    availableSeats = 4,
                    totalSeats = 4,
                    monthlyFeePkr = 3500,
                    isAc = true,
                    isVerified = true,
                    serviceFocus = "Budget Car Rental",
                    serviceMode = "For Rent",
                    pricingUnit = "day",
                    fromCity = "Hyderabad",
                    toCity = "Anywhere",
                    cnicNumber = "41304-6672109-5",
                    homeAddress = "Flat 8, Gulistan-e-Sajjad, Qasimabad, Hyderabad",
                    licenseNumber = "HYD-MTR-33021",
                    email = "zubair.rent@saferide.pk",
                    createdAt = now - 20 * 60_000L
                ),
                DriverEntity(
                    id = 9L,
                    fullName = "Raza Muhammad",
                    phoneNumber = "0344-7710293",
                    vehicleType = "Hiace",
                    vehicleModel = "Toyota Hiace Family Van",
                    registrationNumber = "HYD-6490",
                    primaryArea = "Latifabad",
                    routeDescription = "Family picnics, weddings & outstation trips across Hyderabad, Kotri & Karachi",
                    morningTime = "Flexible",
                    afternoonTime = "Full Day Rent",
                    availableSeats = 12,
                    totalSeats = 12,
                    monthlyFeePkr = 7500,
                    isAc = true,
                    isVerified = false,
                    serviceFocus = "Family Rental (Cheap)",
                    serviceMode = "For Rent",
                    pricingUnit = "day",
                    fromCity = "Hyderabad",
                    toCity = "Anywhere",
                    cnicNumber = "41303-5120987-7",
                    homeAddress = "House 88, Unit 8, Latifabad, Hyderabad",
                    licenseNumber = "HYD-PSV-64905",
                    email = "raza.van@saferide.pk",
                    createdAt = now - 15 * 60_000L
                ),
                DriverEntity(
                    id = 10L,
                    fullName = "Shahid Mahmood",
                    phoneNumber = "0300-4451982",
                    vehicleType = "Car",
                    vehicleModel = "Toyota Corolla Altis AC",
                    registrationNumber = "LHR-9041",
                    primaryArea = "Lahore",
                    routeDescription = "Lahore Gulberg, DHA → Islamabad, Murree & All Pakistan Family Trips (Drop Only or Return)",
                    morningTime = "24/7 Ready",
                    afternoonTime = "Return Option",
                    availableSeats = 4,
                    totalSeats = 4,
                    monthlyFeePkr = 4500,
                    isAc = true,
                    isVerified = true,
                    serviceFocus = "Family Trip & Drop Only",
                    serviceMode = "Family Booking",
                    pricingUnit = "day",
                    fromCity = "Lahore",
                    toCity = "Islamabad",
                    cnicNumber = "35202-8843219-1",
                    homeAddress = "House 32, Street 11, Johar Town, Lahore",
                    licenseNumber = "LHR-MTR-90411",
                    email = "shahid.trips@saferide.pk",
                    createdAt = now - 10 * 60_000L
                ),
                DriverEntity(
                    id = 11L,
                    fullName = "Waqas Siddiqui",
                    phoneNumber = "0321-7789021",
                    vehicleType = "School Van",
                    vehicleModel = "Suzuki APV Family Van AC",
                    registrationNumber = "KHI-3827",
                    primaryArea = "Karachi",
                    routeDescription = "Karachi Gulshan, Clifton → Hyderabad, Thatta & All Pakistan Family Trips",
                    morningTime = "Flexible",
                    afternoonTime = "Return Option",
                    availableSeats = 7,
                    totalSeats = 7,
                    monthlyFeePkr = 5500,
                    isAc = true,
                    isVerified = true,
                    serviceFocus = "Family Van Trip",
                    serviceMode = "Family Booking",
                    pricingUnit = "day",
                    fromCity = "Karachi",
                    toCity = "Hyderabad",
                    cnicNumber = "42101-6712345-3",
                    homeAddress = "Flat 12, Block 10, Gulshan-e-Iqbal, Karachi",
                    licenseNumber = "KHI-LTV-38274",
                    email = "waqas.apv@saferide.pk",
                    createdAt = now - 5 * 60_000L
                ),
                DriverEntity(
                    id = 12L,
                    fullName = "Arslan Memon",
                    phoneNumber = "0312-4490812",
                    vehicleType = "Bike Rider",
                    vehicleModel = "Honda CD 70 (Fast Delivery & Ride)",
                    registrationNumber = "HYD-B-7742",
                    primaryArea = "Latifabad",
                    routeDescription = "Latifabad, Qasimabad, Auto Bhan & Kotri • Fast Solo Rides & Food/Parcel Delivery",
                    morningTime = "7:00 AM",
                    afternoonTime = "11:30 PM",
                    availableSeats = 1,
                    totalSeats = 1,
                    monthlyFeePkr = 180,
                    isAc = false,
                    isVerified = true,
                    serviceFocus = "Quick Bike Ride & Delivery",
                    serviceMode = "Point-to-Point",
                    pricingUnit = "trip",
                    fromCity = "Hyderabad",
                    toCity = "Kotri",
                    cnicNumber = "41303-2241980-1",
                    homeAddress = "Street 9, Unit 6, Latifabad, Hyderabad",
                    licenseNumber = "HYD-MC-77421",
                    email = "arslan.bike@saferide.pk",
                    createdAt = now - 3 * 60_000L
                ),
                DriverEntity(
                    id = 13L,
                    fullName = "Usman Qureshi",
                    phoneNumber = "0345-8821044",
                    vehicleType = "Bike Rider",
                    vehicleModel = "Honda CG 125 Special Edition",
                    registrationNumber = "KHI-M-9034",
                    primaryArea = "Karachi",
                    routeDescription = "Gulshan, Clifton, Saddar & Johar • Express City Rides & Restaurant Delivery",
                    morningTime = "8:00 AM",
                    afternoonTime = "12:00 AM",
                    availableSeats = 1,
                    totalSeats = 1,
                    monthlyFeePkr = 220,
                    isAc = false,
                    isVerified = true,
                    serviceFocus = "Express Bike & Food Drop",
                    serviceMode = "Point-to-Point",
                    pricingUnit = "trip",
                    fromCity = "Karachi",
                    toCity = "Anywhere",
                    cnicNumber = "42101-7752103-5",
                    homeAddress = "Block 7, Gulshan-e-Iqbal, Karachi",
                    licenseNumber = "KHI-MC-90342",
                    email = "usman.rider@saferide.pk",
                    createdAt = now - 2 * 60_000L
                )
            )
        }

    val sampleHotels: List<HotelRestaurantEntity>
        get() {
            val now = System.currentTimeMillis()
            return listOf(
                HotelRestaurantEntity(
                    id = 1L,
                    ownerEmail = "royal.tandoor@saferide.pk",
                    name = "Royal Tandoor & Biryani House",
                    businessCategory = "Restaurant",
                    city = "Hyderabad",
                    area = "Auto Bhan",
                    address = "Main Auto Bhan Road, near Pizza Point, Hyderabad",
                    phoneNumber = "0300-5541290",
                    descriptionIdea = "Slow-cooked Sindhi dum biryani, live charcoal BBQ platters & fresh garlic naan delivered hot by SafeRide Bike Riders.",
                    defaultDeliveryTime = "30-40 min",
                    isOpen = true,
                    isVerified = true,
                    createdAt = now - 120 * 60_000L
                ),
                HotelRestaurantEntity(
                    id = 2L,
                    ownerEmail = "indus.grand@saferide.pk",
                    name = "Indus Grand Hotel & Cafe",
                    businessCategory = "Hotel",
                    city = "Karachi",
                    area = "Clifton",
                    address = "Block 4, Clifton Main Boulevard, Karachi",
                    phoneNumber = "0321-6642311",
                    descriptionIdea = "Family dining, sizzling mutton karahi, crispy zinger combos, fresh juices & midnight desserts.",
                    defaultDeliveryTime = "25-35 min",
                    isOpen = true,
                    isVerified = true,
                    createdAt = now - 90 * 60_000L
                )
            )
        }

    val sampleMenuItems: List<MenuItemEntity>
        get() {
            val now = System.currentTimeMillis()
            return listOf(
                MenuItemEntity(
                    id = 1L,
                    hotelId = 1L,
                    name = "Special Chicken Dum Biryani",
                    category = "Biryani",
                    pricePkr = 480,
                    deliveryTime = "25-35 min",
                    description = "Full plate aromatic basmati rice with tender chicken, raita & kachumber salad.",
                    isAvailable = true,
                    createdAt = now - 80 * 60_000L
                ),
                MenuItemEntity(
                    id = 2L,
                    hotelId = 1L,
                    name = "Charcoal Seekh Kebab Platter",
                    category = "BBQ",
                    pricePkr = 950,
                    deliveryTime = "30-40 min",
                    description = "6 smoky beef & chicken seekh kebabs served with 2 garlic naan & mint chutney.",
                    isAvailable = true,
                    createdAt = now - 75 * 60_000L
                ),
                MenuItemEntity(
                    id = 3L,
                    hotelId = 2L,
                    name = "Crispy Zinger Burger Combo",
                    category = "Fast Food",
                    pricePkr = 690,
                    deliveryTime = "20-30 min",
                    description = "Double crunchy fillet burger with seasoned fries & chilled soft drink.",
                    isAvailable = true,
                    createdAt = now - 70 * 60_000L
                ),
                MenuItemEntity(
                    id = 4L,
                    hotelId = 2L,
                    name = "Half Peshawari Mutton Karahi",
                    category = "Karahi & Desi",
                    pricePkr = 1650,
                    deliveryTime = "35-45 min",
                    description = "Freshly cooked in pure desi ghee with black pepper, tomatoes & ginger.",
                    isAvailable = true,
                    createdAt = now - 65 * 60_000L
                )
            )
        }

    val sampleInquiries: List<BookingInquiryEntity>
        get() {
            val now = System.currentTimeMillis()
            return listOf(
                BookingInquiryEntity(
                    id = 1L,
                    driverId = 1L,
                    driverName = "Muhammad Aslam",
                    vehicleLabel = "Suzuki Bolan • HYD-4821",
                    parentName = "Sana Ahmed",
                    contactNumber = "0300-8812345",
                    childName = "Ayesha Ahmed (Grade 4)",
                    pickupLocation = "Block B, Naseem Nagar, Qasimabad",
                    schoolName = "St. Bonaventure's High School",
                    seatsRequested = 1,
                    preferredShift = "Morning & Afternoon",
                    notes = "Please honk at Gate 2 near the bakery at 7:15 AM.",
                    parentEmail = "sana.ahmed@example.pk",
                    status = InquiryStatus.PENDING.name,
                    createdAt = now - 45 * 60_000L
                ),
                BookingInquiryEntity(
                    id = 2L,
                    driverId = 2L,
                    driverName = "Kamran Shaikh",
                    vehicleLabel = "Toyota Hiace Grand Cabin • HYE-9014",
                    parentName = "Bilal Rajput",
                    contactNumber = "0332-5541920",
                    childName = "Hamza & Zainab",
                    pickupLocation = "Street 4, Latifabad Unit 7",
                    schoolName = "The City School, Auto Bhan Campus",
                    seatsRequested = 2,
                    preferredShift = "Morning & Afternoon",
                    notes = "Sibling discount if available? Looking to start Monday.",
                    parentEmail = "bilal.rajput@example.pk",
                    status = InquiryStatus.CONFIRMED.name,
                    createdAt = now - 3 * 3600_000L
                )
            )
        }

    val sampleRestaurantReviews: List<RestaurantReviewEntity>
        get() {
            val now = System.currentTimeMillis()
            return listOf(
                RestaurantReviewEntity(
                    id = 1L,
                    hotelId = 1L,
                    hotelName = "Royal Tandoor & Biryani House",
                    reviewerName = "Ayesha Khan",
                    reviewerEmail = "ayesha@example.pk",
                    starRating = 5,
                    sentiment = "GOOD",
                    tags = "Good Food,Fast Delivery",
                    comment = "Hot aromatic Sindhi biryani arrived in 25 minutes. SafeRide rider was polite!",
                    createdAt = now - 6 * 3600_000L
                ),
                RestaurantReviewEntity(
                    id = 2L,
                    hotelId = 1L,
                    hotelName = "Royal Tandoor & Biryani House",
                    reviewerName = "Zain Ali",
                    reviewerEmail = "zain@example.pk",
                    starRating = 4,
                    sentiment = "GOOD",
                    tags = "Good Food,Great Value",
                    comment = "BBQ platter tasted great and portion size was generous.",
                    createdAt = now - 3 * 3600_000L
                ),
                RestaurantReviewEntity(
                    id = 3L,
                    hotelId = 2L,
                    hotelName = "Indus Grand Hotel & Cafe",
                    reviewerName = "Hira Siddiqui",
                    reviewerEmail = "hira@example.pk",
                    starRating = 5,
                    sentiment = "GOOD",
                    tags = "Good Food,Hygienic",
                    comment = "Crispy zinger combo and mutton karahi were fresh and neatly packed.",
                    createdAt = now - 2 * 3600_000L
                )
            )
        }

    val sampleSponsoredBanners: List<SponsoredBannerEntity>
        get() {
            val now = System.currentTimeMillis()
            val expiry = now + 30L * 24L * 60L * 60L * 1000L
            return listOf(
                SponsoredBannerEntity(
                    id = 1L,
                    title = "Royal Tandoor Biryani — 15% Off",
                    subtitle = "Featured Hyderabad Kitchen • Free SafeRide Rider Drop on PKR 1,500+",
                    imageUrl = "",
                    targetType = "RESTAURANT",
                    targetValue = "1",
                    placement = "PASSENGER_HOME",
                    ownerEmail = "royal.tandoor@saferide.pk",
                    feePaidPkr = 1000,
                    isActive = true,
                    approvalStatus = "APPROVED",
                    viewsCount = 128,
                    clicksCount = 19,
                    expiresAt = expiry,
                    createdAt = now - 5 * 3600_000L
                ),
                SponsoredBannerEntity(
                    id = 2L,
                    title = "Indus Grand Family Karahi Deal",
                    subtitle = "Clifton, Karachi • Fresh Mutton Karahi + 4 Naan Special",
                    imageUrl = "",
                    targetType = "RESTAURANT",
                    targetValue = "2",
                    placement = "PASSENGER_HOME",
                    ownerEmail = "indus.grand@saferide.pk",
                    feePaidPkr = 1000,
                    isActive = true,
                    approvalStatus = "APPROVED",
                    viewsCount = 94,
                    clicksCount = 14,
                    expiresAt = expiry,
                    createdAt = now - 4 * 3600_000L
                ),
                SponsoredBannerEntity(
                    id = 3L,
                    title = "Driver Fuel & Oil Service Discount",
                    subtitle = "Save PKR 250 on engine oil change at partner stations in Hyderabad & Karachi",
                    imageUrl = "",
                    targetType = "OFFER",
                    targetValue = "",
                    placement = "DRIVER_DASHBOARD",
                    ownerEmail = "",
                    feePaidPkr = 0,
                    isActive = true,
                    approvalStatus = "APPROVED",
                    viewsCount = 62,
                    clicksCount = 9,
                    expiresAt = expiry,
                    createdAt = now - 2 * 3600_000L
                )
            )
        }
}
