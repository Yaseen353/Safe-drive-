package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GateStatus
import com.example.data.SampleData
import com.example.data.UserPrefsState
import com.example.data.local.FoodOrderEntity
import com.example.data.local.HotelRestaurantEntity
import com.example.data.local.MenuItemEntity
import com.example.data.local.RestaurantReviewEntity
import com.example.data.local.SponsoredBannerEntity
import com.example.data.local.UserAccountEntity
import com.example.ui.components.BoostRestaurantDialog
import com.example.ui.components.FoodOrderDialog
import com.example.ui.components.HotelProfileEditorDialog
import com.example.ui.components.MenuItemEditorDialog
import com.example.ui.components.RestaurantReviewDialog
import com.example.ui.components.SponsoredBannerCarousel
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepBlueDark
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.components.FoodPickupPrivacyCard
import com.example.ui.components.RestaurantHandoverPinDialog
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import com.example.data.AppPreferences
import com.example.data.CachedRestaurantSummary
import com.example.ui.components.FairGoLoadMoreButton
import com.example.ui.components.FairGoSkeletonList
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.util.ContactActions
import com.example.ui.util.TrialPolicy
import java.io.File

@Composable
fun HotelsScreen(
    hotels: List<HotelRestaurantEntity>,
    menuItems: List<MenuItemEntity>,
    userPrefs: UserPrefsState,
    onOpenHotelLogin: () -> Unit,
    onSaveHotelProfile: (
        ownerEmail: String,
        name: String,
        businessCategory: String,
        city: String,
        area: String,
        address: String,
        phoneNumber: String,
        descriptionIdea: String,
        defaultDeliveryTime: String,
        coverPhotoPath: String,
        isOpen: Boolean
    ) -> Unit,
    onSaveMenuItem: (
        id: Long,
        hotelId: Long,
        name: String,
        category: String,
        pricePkr: Int,
        deliveryTime: String,
        description: String,
        photoPath: String,
        isAvailable: Boolean
    ) -> Unit,
    onDeleteMenuItem: (Long) -> Unit,
    onToggleMenuItemAvailability: (Long, Boolean) -> Unit,
    onCallPhone: (String) -> Unit,
    onFindBikeRider: () -> Unit,
    foodOrders: List<FoodOrderEntity> = emptyList(),
    restaurantReviews: List<RestaurantReviewEntity> = emptyList(),
    sponsoredBanners: List<SponsoredBannerEntity> = emptyList(),
    account: UserAccountEntity? = null,
    onPlaceFoodOrder: (
        hotel: HotelRestaurantEntity,
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        itemsSummary: String,
        totalAmountPkr: Int,
        notes: String
    ) -> Unit = { _, _, _, _, _, _, _ -> },
    onUpdateFoodOrderStatus: (FoodOrderEntity, String) -> Unit = { _, _ -> },
    onVerifyFoodHandover: (FoodOrderEntity, String) -> Unit = { _, _ -> },
    onMaskedCallCaptain: (FoodOrderEntity) -> Unit = {},
    onSubmitRestaurantReview: (HotelRestaurantEntity, Int, List<String>, String) -> Unit = { _, _, _, _ -> },
    onRequestBoost: (HotelRestaurantEntity, String, String) -> Unit = { _, _, _ -> },
    onOpenHelp: () -> Unit = {},
    onOpenWallet: () -> Unit = {},
    onBannerView: (Long) -> Unit = {},
    onBannerClick: (SponsoredBannerEntity) -> Unit = {},
    isGuestUser: Boolean = false,
    onRequireGuestLogin: (actionLabel: String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedBusinessCategory by remember { mutableStateOf("All") }
    var selectedFoodCategory by remember { mutableStateOf("All") }
    var showHotelEditor by remember { mutableStateOf(false) }
    var editingMenuItem by remember { mutableStateOf<MenuItemEntity?>(null) }
    var showAddMenuDialog by remember { mutableStateOf(false) }
    var orderTarget by remember { mutableStateOf<Pair<HotelRestaurantEntity, MenuItemEntity?>?>(null) }
    var handoverTarget by remember { mutableStateOf<FoodOrderEntity?>(null) }
    var reviewTarget by remember { mutableStateOf<HotelRestaurantEntity?>(null) }
    var showBoostDialog by remember { mutableStateOf(false) }
    var visibleHotelCount by remember(searchQuery, selectedBusinessCategory, selectedFoodCategory) {
        mutableIntStateOf(20)
    }
    var isHotelsHydrating by remember { mutableStateOf(true) }
    LaunchedEffect(hotels.size) {
        if (hotels.isNotEmpty()) {
            isHotelsHydrating = false
        } else {
            kotlinx.coroutines.delay(400L)
            isHotelsHydrating = false
        }
    }
    val hotelsContext = androidx.compose.ui.platform.LocalContext.current
    val hotelPrefs = remember(hotelsContext) { AppPreferences(hotelsContext) }
    LaunchedEffect(hotels) {
        if (hotels.isNotEmpty()) {
            hotelPrefs.saveCachedRestaurants(
                hotels.map {
                    CachedRestaurantSummary(
                        id = it.id,
                        name = it.name,
                        city = it.city,
                        area = it.area,
                        category = it.businessCategory,
                        deliveryTime = it.defaultDeliveryTime
                    )
                }
            )
        }
    }

    val isHotelOwner = userPrefs.gateStatus == GateStatus.VERIFIED && userPrefs.userRole == "HOTEL"
    val myHotel = remember(hotels, userPrefs.userEmail, isHotelOwner) {
        if (isHotelOwner && userPrefs.userEmail.isNotBlank()) {
            hotels.firstOrNull { it.ownerEmail.equals(userPrefs.userEmail, ignoreCase = true) }
        } else {
            null
        }
    }
    val myMenuItems = remember(menuItems, myHotel) {
        if (myHotel == null) emptyList() else menuItems.filter { it.hotelId == myHotel.id }
    }
    val myOrders = remember(foodOrders, myHotel, userPrefs.userEmail) {
        if (myHotel == null) emptyList()
        else foodOrders.filter {
            it.hotelId == myHotel.id ||
                (userPrefs.userEmail.isNotBlank() && it.ownerEmail.equals(userPrefs.userEmail, ignoreCase = true))
        }
    }
    val reviewsByHotel = remember(restaurantReviews) {
        restaurantReviews.groupBy { it.hotelId }
    }
    val menuByHotel = remember(menuItems) {
        menuItems.groupBy { it.hotelId }
    }
    val walletBalancePkr = account?.walletBalancePkr ?: 0
    val trialActive = account?.let { TrialPolicy.isTrialActive(it.trialEndsAt, it.trialEnabled) } ?: true
    val trialDaysLeft = account?.let { TrialPolicy.daysRemaining(it.trialEndsAt, it.trialEnabled) } ?: 30
    val keywordSuggestions = remember(searchQuery, hotels) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else {
            val fromKeywords = SampleData.foodAutocompleteKeywords.filter { it.lowercase().contains(q) }
            val fromHotels = hotels.map { it.name }.filter { it.lowercase().contains(q) }
            (fromKeywords + fromHotels).distinct().take(6)
        }
    }

    val filteredHotels = remember(hotels, menuByHotel, searchQuery, selectedBusinessCategory, selectedFoodCategory) {
        val q = searchQuery.trim().lowercase()
        hotels.filter { hotel ->
            val bizMatch = selectedBusinessCategory == "All" ||
                hotel.businessCategory.equals(selectedBusinessCategory, ignoreCase = true)
            val hotelMenu = menuByHotel[hotel.id].orEmpty()
            val foodCatMatch = selectedFoodCategory == "All" ||
                hotelMenu.any { it.category.equals(selectedFoodCategory, ignoreCase = true) }
            val queryMatch = q.isEmpty() ||
                hotel.name.lowercase().contains(q) ||
                hotel.city.lowercase().contains(q) ||
                hotel.area.lowercase().contains(q) ||
                hotel.businessCategory.lowercase().contains(q) ||
                hotel.descriptionIdea.lowercase().contains(q) ||
                hotelMenu.any {
                    it.name.lowercase().contains(q) ||
                        it.category.lowercase().contains(q) ||
                        it.description.lowercase().contains(q)
                }
            bizMatch && foodCatMatch && queryMatch
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("hotels_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner
        item(key = "hotels_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(DeepBlueDark)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hotels_food_banner),
                    contentDescription = "Hotels and restaurants fresh Pakistani food delivery",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    DeepBlueDark.copy(alpha = 0.92f),
                                    DeepBlueDark.copy(alpha = 0.52f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                imageVector = Icons.Rounded.Restaurant,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Hotels & Food Menus",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Text(
                        text = "Order Fresh Food\n& Find Bike Delivery",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "${hotels.size} Places",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "${menuItems.size} Menu Items",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Hotel Owner Studio OR Partner Login Prompt
        item(key = "hotel_owner_panel") {
            if (isHotelOwner) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = EmeraldContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, Emerald.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = Emerald)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = myHotel?.name ?: "My Hotel / Restaurant Studio",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OnEmeraldContainer
                                )
                                Text(
                                    text = if (myHotel == null) {
                                        "Create your restaurant idea, category & start uploading menu pictures."
                                    } else {
                                        "${myHotel.businessCategory} • ${myHotel.city} • ${myHotel.defaultDeliveryTime} • ${myMenuItems.size} dish(es)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnEmeraldContainer.copy(alpha = 0.85f)
                                )
                            }
                        }

                        // Trial & Wallet Status Pill
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (trialActive) AmberContainer else EmeraldContainer
                        ) {
                            Text(
                                text = if (trialActive) {
                                    "Free Trial Active: $trialDaysLeft Days Left (0% Commission)"
                                } else {
                                    "Low 2% Commission • Wallet: PKR $walletBalancePkr"
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (trialActive) AmberWarning else OnEmeraldContainer
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showHotelEditor = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("manage_hotel_profile_button")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (myHotel == null) "Setup Profile" else "Edit Profile", maxLines = 1)
                            }
                            if (myHotel != null) {
                                Button(
                                    onClick = { showAddMenuDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepBlue, contentColor = Color.White),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("upload_menu_dish_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add Dish", maxLines = 1, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (myHotel != null) {
                                Button(
                                    onClick = { showBoostDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706), contentColor = Color.White),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("promote_restaurant_button")
                                ) {
                                    Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Promote", maxLines = 1, fontWeight = FontWeight.Bold)
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenWallet,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("restaurant_open_wallet_button")
                            ) {
                                Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("PKR $walletBalancePkr", maxLines = 1)
                            }
                            IconButton(
                                onClick = onOpenHelp,
                                modifier = Modifier.testTag("restaurant_help_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = "Help & Report Issue", tint = DeepBlue)
                            }
                        }

                        if (myOrders.isNotEmpty()) {
                            HorizontalDivider(color = Emerald.copy(alpha = 0.25f))
                            Text(
                                text = "Food Pickup Queue (${myOrders.size}) • Privacy-Shielded",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = OnEmeraldContainer
                            )
                            myOrders.take(5).forEach { ord ->
                                FoodPickupPrivacyCard(
                                    order = ord,
                                    onOpenHandoverPin = { handoverTarget = it },
                                    onOpenMaskedCall = { onMaskedCallCaptain(ord) }
                                )
                                if (ord.status == "PENDING") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { onUpdateFoodOrderStatus(ord, "ACCEPTED") },
                                            colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                        ) { Text("Accept Order") }
                                        OutlinedButton(
                                            onClick = { onUpdateFoodOrderStatus(ord, "REJECTED") },
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                        ) { Text("Decline") }
                                    }
                                }
                            }
                            handoverTarget?.let { targetOrder ->
                                RestaurantHandoverPinDialog(
                                    order = targetOrder,
                                    onDismiss = { handoverTarget = null },
                                    onConfirmPin = { enteredPin ->
                                        onVerifyFoodHandover(targetOrder, enteredPin)
                                        handoverTarget = null
                                    }
                                )
                            }
                        }

                        if (myHotel != null) {
                            val myHotelReviews = reviewsByHotel[myHotel.id].orEmpty()
                            if (myHotelReviews.isNotEmpty()) {
                                val goodCount = myHotelReviews.count { it.sentiment == "GOOD" }
                                val badCount = myHotelReviews.count { it.sentiment == "BAD" }
                                HorizontalDivider(color = Emerald.copy(alpha = 0.25f))
                                Text(
                                    text = "Customer Ratings (${goodCount} Good • ${badCount} Bad)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OnEmeraldContainer
                                )
                                myHotelReviews.take(3).forEach { rev ->
                                    Text(
                                        text = "${"★".repeat(rev.starRating)} ${rev.reviewerName}: ${rev.comment.ifBlank { rev.tags }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnEmeraldContainer
                                    )
                                }
                            }
                        }

                        if (myHotel != null && myMenuItems.isNotEmpty()) {
                            HorizontalDivider(color = Emerald.copy(alpha = 0.25f))
                            Text(
                                text = "My Uploaded Menu (${myMenuItems.size})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = OnEmeraldContainer
                            )
                            myMenuItems.forEach { item ->
                                OwnerMenuRow(
                                    item = item,
                                    onToggleAvailable = { next -> onToggleMenuItemAvailability(item.id, next) },
                                    onEdit = { editingMenuItem = item },
                                    onDelete = { onDeleteMenuItem(item.id) }
                                )
                            }
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = DeepBlue,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Own a Hotel or Restaurant?",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Login securely to share your idea, upload menu photos, prices & delivery time.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = onOpenHotelLogin,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepBlue, contentColor = Color.White),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hotels_partner_login_button")
                        ) {
                            Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Login", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Search Bar with Smart Keyword Autocomplete
        item(key = "hotels_search") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { if (it != searchQuery) searchQuery = it },
                    placeholder = { Text("Search restaurant, biryani, BBQ, city…", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }, modifier = Modifier.testTag("clear_hotels_search_button")) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                }
                            }
                            IconButton(onClick = onOpenHelp, modifier = Modifier.testTag("hotels_help_button")) {
                                Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = "Help & Report Issue")
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        keyboardType = KeyboardType.Text,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Search
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_hotels_input")
                )
                if (keywordSuggestions.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        keywordSuggestions.forEach { suggestion ->
                            FilterChip(
                                selected = false,
                                onClick = { searchQuery = suggestion },
                                label = { Text(suggestion, maxLines = 1) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }
        }

        // Sponsored Deals Carousel (non-intrusive)
        if (sponsoredBanners.isNotEmpty()) {
            item(key = "hotels_sponsored_banners") {
                SponsoredBannerCarousel(
                    banners = sponsoredBanners,
                    placement = "RESTAURANT_TAB",
                    sectionTitle = "Featured Restaurant Deals",
                    onBannerView = onBannerView,
                    onBannerClick = onBannerClick
                )
            }
        }

        // Business Category Filter Row
        item(key = "hotel_business_categories") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Place Category",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SampleData.hotelBusinessCategories.forEach { cat ->
                        val selected = selectedBusinessCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { selectedBusinessCategory = cat },
                            label = { Text(cat, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepBlue,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("filter_hotel_biz_${cat.lowercase().replace(" ", "_").replace("&", "and")}")
                        )
                    }
                }
            }
        }

        // Food Menu Category Filter Row
        item(key = "food_menu_categories") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Food & Menu Category",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SampleData.foodMenuCategories.forEach { cat ->
                        val selected = selectedFoodCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFoodCategory = cat },
                            leadingIcon = if (cat != "All") {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Fastfood,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else {
                                null
                            },
                            label = { Text(cat, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Emerald,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("filter_food_cat_${cat.lowercase().replace(" ", "_").replace("&", "and")}")
                        )
                    }
                }
            }
        }

        // Count Header + Book Bike Rider shortcut
        item(key = "hotels_count_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${filteredHotels.size} Hotel${if (filteredHotels.size == 1) "" else "s"} & Restaurant${if (filteredHotels.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(
                    onClick = onFindBikeRider,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hotels_find_bike_rider_button")
                ) {
                    Icon(Icons.Rounded.TwoWheeler, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Bike Riders", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (filteredHotels.isEmpty() && isHotelsHydrating) {
            item(key = "hotels_skeleton_loader") {
                FairGoSkeletonList(count = 3)
            }
        } else if (filteredHotels.isEmpty()) {
            item(key = "hotels_empty") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Restaurant,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            modifier = Modifier.size(40.dp)
                        )
                        Text("No matching hotels or dishes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Try another food category or clear your search.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            val pagedHotels = filteredHotels.take(visibleHotelCount)
            items(pagedHotels, key = { it.id }) { hotel ->
                val matchingMenu = menuByHotel[hotel.id].orEmpty().filter { item ->
                    selectedFoodCategory == "All" || item.category.equals(selectedFoodCategory, ignoreCase = true)
                }
                HotelRestaurantCard(
                    hotel = hotel,
                    menuItems = matchingMenu,
                    reviews = reviewsByHotel[hotel.id].orEmpty(),
                    onCall = { onCallPhone(hotel.phoneNumber) },
                    onBookBikeDelivery = onFindBikeRider,
                    onOrder = { dish ->
                        if (isGuestUser) {
                            onRequireGuestLogin("order food from ${hotel.name}")
                        } else {
                            orderTarget = hotel to dish
                        }
                    },
                    onRate = { reviewTarget = hotel }
                )
            }
            if (visibleHotelCount < filteredHotels.size) {
                item(key = "hotels_load_more") {
                    FairGoLoadMoreButton(
                        shownCount = pagedHotels.size,
                        totalCount = filteredHotels.size,
                        labelPrefix = "Load More Restaurants",
                        pageSize = 20,
                        tag = "hotels_load_more_btn",
                        onLoadMore = { visibleHotelCount += 20 }
                    )
                }
            }
        }
    }

    if (showHotelEditor) {
        HotelProfileEditorDialog(
            initialHotel = myHotel,
            defaultOwnerName = userPrefs.userName,
            defaultPhone = userPrefs.userPhone,
            onSave = { name, bizCat, city, area, addr, phone, idea, deliveryTime, coverPath, isOpen ->
                onSaveHotelProfile(
                    userPrefs.userEmail,
                    name,
                    bizCat,
                    city,
                    area,
                    addr,
                    phone,
                    idea,
                    deliveryTime,
                    coverPath,
                    isOpen
                )
                showHotelEditor = false
            },
            onDismiss = { showHotelEditor = false }
        )
    }

    if (showAddMenuDialog && myHotel != null) {
        MenuItemEditorDialog(
            hotelId = myHotel.id,
            defaultDeliveryTime = myHotel.defaultDeliveryTime,
            initialItem = null,
            onSave = { id, hId, name, cat, price, deliveryTime, desc, photoPath, avail ->
                onSaveMenuItem(id, hId, name, cat, price, deliveryTime, desc, photoPath, avail)
                showAddMenuDialog = false
            },
            onDismiss = { showAddMenuDialog = false }
        )
    }

    editingMenuItem?.let { current ->
        MenuItemEditorDialog(
            hotelId = current.hotelId,
            defaultDeliveryTime = current.deliveryTime,
            initialItem = current,
            onSave = { id, hId, name, cat, price, deliveryTime, desc, photoPath, avail ->
                onSaveMenuItem(id, hId, name, cat, price, deliveryTime, desc, photoPath, avail)
                editingMenuItem = null
            },
            onDismiss = { editingMenuItem = null }
        )
    }

    orderTarget?.let { (hotel, dish) ->
        FoodOrderDialog(
            hotel = hotel,
            menuItem = dish,
            defaultName = userPrefs.userName,
            defaultPhone = userPrefs.userPhone,
            defaultAddress = account?.homeAddress.orEmpty(),
            onSubmitOrder = { cName, cPhone, addr, itemsSummary, totalPkr, notes ->
                onPlaceFoodOrder(hotel, cName, cPhone, addr, itemsSummary, totalPkr, notes)
            },
            onDismiss = { orderTarget = null }
        )
    }

    reviewTarget?.let { hotel ->
        RestaurantReviewDialog(
            hotel = hotel,
            onSubmit = { stars, tags, comment ->
                onSubmitRestaurantReview(hotel, stars, tags, comment)
            },
            onDismiss = { reviewTarget = null }
        )
    }

    if (showBoostDialog && myHotel != null) {
        BoostRestaurantDialog(
            hotel = myHotel,
            walletBalancePkr = walletBalancePkr,
            onConfirmBoost = { title, subtitle ->
                onRequestBoost(myHotel, title, subtitle)
            },
            onDismiss = { showBoostDialog = false }
        )
    }
}

@Composable
private fun OwnerMenuRow(
    item: MenuItemEntity,
    onToggleAvailable: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MenuThumbnail(photoPath = item.photoPath, contentDescription = item.name, sizeDp = 56)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(item.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "${item.category} • ${ContactActions.formatPkr(item.pricePkr)} • ${item.deliveryTime}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Switch(checked = item.isAvailable, onCheckedChange = onToggleAvailable)
            IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_menu_${item.id}")) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit dish", tint = DeepBlue, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_menu_${item.id}")) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete dish", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun HotelRestaurantCard(
    hotel: HotelRestaurantEntity,
    menuItems: List<MenuItemEntity>,
    reviews: List<RestaurantReviewEntity>,
    onCall: () -> Unit,
    onBookBikeDelivery: () -> Unit,
    onOrder: (MenuItemEntity?) -> Unit,
    onRate: () -> Unit
) {
    val avgRating = remember(reviews) {
        if (reviews.isEmpty()) 0.0 else reviews.map { it.starRating }.average()
    }
    val goodCount = remember(reviews) { reviews.count { it.sentiment == "GOOD" } }
    val badCount = remember(reviews) { reviews.count { it.sentiment == "BAD" } }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hotel_card_${hotel.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
                    .background(DeepBlueDark)
            ) {
                if (hotel.coverPhotoPath.isNotBlank() && File(hotel.coverPhotoPath).exists()) {
                    AsyncImage(
                        model = File(hotel.coverPhotoPath),
                        contentDescription = hotel.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_hotels_food_banner),
                        contentDescription = hotel.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(shape = RoundedCornerShape(50), color = DeepBlue) {
                        Text(
                            text = hotel.businessCategory,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (hotel.isOpen) Emerald else MaterialTheme.colorScheme.error
                    ) {
                        Text(
                            text = if (hotel.isOpen) "Open" else "Closed",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = hotel.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (hotel.isVerified) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Verified partner",
                            tint = Emerald,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text(
                            text = listOf(hotel.area, hotel.city).filter { it.isNotBlank() }.joinToString(", "),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(shape = RoundedCornerShape(50), color = AmberContainer) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(13.dp))
                            Text(
                                text = hotel.defaultDeliveryTime,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = AmberWarning
                            )
                        }
                    }
                }

                if (hotel.descriptionIdea.isNotBlank()) {
                    Text(
                        text = hotel.descriptionIdea,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Ratings & Good/Bad Sentiment Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(50), color = AmberContainer) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(13.dp))
                            Text(
                                text = if (reviews.isEmpty()) "New" else String.format(java.util.Locale.US, "%.1f (%d)", avgRating, reviews.size),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = AmberWarning
                            )
                        }
                    }
                    Surface(shape = RoundedCornerShape(50), color = EmeraldContainer) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.ThumbUp, contentDescription = null, tint = Emerald, modifier = Modifier.size(12.dp))
                            Text("$goodCount Good", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = OnEmeraldContainer)
                        }
                    }
                    if (badCount > 0) {
                        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.errorContainer) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.ThumbDown, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(12.dp))
                                Text("$badCount Bad", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                if (menuItems.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "Menu & Prices",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    menuItems.forEach { dish ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MenuThumbnail(photoPath = dish.photoPath, contentDescription = dish.name, sizeDp = 64)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = dish.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = ContactActions.formatPkr(dish.pricePkr),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Emerald
                                        )
                                    }
                                    if (dish.description.isNotBlank()) {
                                        Text(
                                            text = dish.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = dish.category,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                        Text(
                                            text = dish.deliveryTime,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (!dish.isAvailable) {
                                            Text(
                                                text = "• Sold Out",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onOrder(menuItems.firstOrNull()) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBlue, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("hotel_order_${hotel.id}")
                    ) {
                        Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Order Food", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onRate,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("hotel_rate_${hotel.id}")
                    ) {
                        Icon(Icons.Rounded.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Rate", fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onCall,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("hotel_call_${hotel.id}")
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Call", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onBookBikeDelivery,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("hotel_bike_${hotel.id}")
                    ) {
                        Icon(Icons.Rounded.TwoWheeler, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Bike Delivery", fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuThumbnail(
    photoPath: String,
    contentDescription: String,
    sizeDp: Int
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        if (photoPath.isNotBlank() && File(photoPath).exists()) {
            AsyncImage(
                model = File(photoPath),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Fastfood,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                modifier = Modifier.size((sizeDp / 2).dp)
            )
        }
    }
}
