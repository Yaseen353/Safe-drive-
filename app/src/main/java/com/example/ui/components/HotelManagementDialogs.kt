package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.SampleData
import com.example.data.local.HotelRestaurantEntity
import com.example.data.local.MenuItemEntity
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.Emerald
import com.example.ui.util.VerificationMediaStorage
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun HotelProfileEditorDialog(
    initialHotel: HotelRestaurantEntity?,
    defaultOwnerName: String,
    defaultPhone: String,
    onSave: (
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
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val businessCategories = remember { SampleData.hotelBusinessCategories.filter { it != "All" } }

    var name by remember { mutableStateOf(initialHotel?.name ?: defaultOwnerName) }
    var businessCategory by remember { mutableStateOf(initialHotel?.businessCategory ?: "Restaurant") }
    var city by remember { mutableStateOf(initialHotel?.city ?: "Hyderabad") }
    var area by remember { mutableStateOf(initialHotel?.area ?: "") }
    var address by remember { mutableStateOf(initialHotel?.address ?: "") }
    var phone by remember { mutableStateOf(com.example.ui.util.InputFormatters.extractDigits(initialHotel?.phoneNumber ?: defaultPhone, com.example.ui.util.InputFormatters.PK_PHONE_MAX_DIGITS)) }
    var descriptionIdea by remember { mutableStateOf(initialHotel?.descriptionIdea ?: "") }
    var defaultDeliveryTime by remember { mutableStateOf(initialHotel?.defaultDeliveryTime ?: "30-40 min") }
    var coverPhotoPath by remember { mutableStateOf(initialHotel?.coverPhotoPath ?: "") }
    var isOpen by remember { mutableStateOf(initialHotel?.isOpen ?: true) }
    var isSavingPhoto by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isSavingPhoto = true
            scope.launch {
                val saved = VerificationMediaStorage.savePickedImage(context, uri, "hotel_cover")
                if (saved != null) {
                    if (coverPhotoPath.isNotBlank() && coverPhotoPath != saved) {
                        VerificationMediaStorage.deleteFileIfExists(coverPhotoPath)
                    }
                    coverPhotoPath = saved
                }
                isSavingPhoto = false
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = DeepBlue)
                        Text(
                            text = if (initialHotel == null) "Setup Hotel / Restaurant" else "Edit Hotel & Idea",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_hotel_editor_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                // Cover photo picker
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    if (coverPhotoPath.isNotBlank() && File(coverPhotoPath).exists()) {
                        AsyncImage(
                            model = File(coverPhotoPath),
                            contentDescription = "Hotel cover photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = "Upload Restaurant Cover Photo",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (isSavingPhoto) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                }

                OutlinedButton(
                    onClick = {
                        coverPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("hotel_pick_cover_button")
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (coverPhotoPath.isBlank()) "Choose Cover Photo" else "Change Cover Photo")
                }

                Text(
                    text = "Business Category",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    businessCategories.forEach { cat ->
                        val selected = businessCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { businessCategory = cat },
                            label = { Text(cat, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepBlue,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hotel_biz_cat_${cat.lowercase().replace(" ", "_").replace("&", "and")}")
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Hotel / Restaurant Name *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hotel_name_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it; errorMsg = null },
                        label = { Text("City *") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hotel_city_input")
                    )
                    OutlinedTextField(
                        value = area,
                        onValueChange = { area = it },
                        label = { Text("Area / Road") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hotel_area_input")
                    )
                }

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Full Address / Landmark") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hotel_address_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { raw ->
                            val digits = com.example.ui.util.InputFormatters.extractDigits(raw, com.example.ui.util.InputFormatters.PK_PHONE_MAX_DIGITS)
                            if (digits != phone) { phone = digits; errorMsg = null }
                        },
                        label = { Text("Order Phone *") },
                        placeholder = { Text("0315-1234567") },
                        visualTransformation = com.example.ui.util.InputFormatters.pkPhoneVisualTransformation,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, autoCorrectEnabled = false),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hotel_phone_input")
                    )
                    OutlinedTextField(
                        value = defaultDeliveryTime,
                        onValueChange = { defaultDeliveryTime = it },
                        label = { Text("Delivery Time") },
                        placeholder = { Text("30-40 min") },
                        leadingIcon = { Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hotel_delivery_time_input")
                    )
                }

                OutlinedTextField(
                    value = descriptionIdea,
                    onValueChange = { descriptionIdea = it },
                    label = { Text("Your Idea / Specialty & Deals") },
                    placeholder = { Text("e.g. Fresh charcoal BBQ, family deals & fast bike delivery...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hotel_idea_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (isOpen) "Open for Orders" else "Currently Closed",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Show live badge to customers",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isOpen,
                        onCheckedChange = { isOpen = it },
                        modifier = Modifier.testTag("hotel_open_switch")
                    )
                }

                if (!errorMsg.isNullOrBlank()) {
                    Text(
                        text = errorMsg ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        when {
                            name.trim().length < 2 -> errorMsg = "Please enter your hotel or restaurant name."
                            city.trim().length < 2 -> errorMsg = "Please enter your city."
                            phone.filter { it.isDigit() }.length < 7 -> errorMsg = "Please enter a valid contact phone number."
                            else -> onSave(
                                name,
                                businessCategory,
                                city,
                                area,
                                address,
                                com.example.ui.util.InputFormatters.formatPkPhone(phone),
                                descriptionIdea,
                                defaultDeliveryTime,
                                coverPhotoPath,
                                isOpen
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("hotel_save_profile_button")
                ) {
                    Text(
                        text = if (initialHotel == null) "Save & Launch My Restaurant" else "Save Restaurant Changes",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun MenuItemEditorDialog(
    hotelId: Long,
    defaultDeliveryTime: String,
    initialItem: MenuItemEntity?,
    onSave: (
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
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val foodCategories = remember { SampleData.foodMenuCategories.filter { it != "All" } }

    var name by remember { mutableStateOf(initialItem?.name ?: "") }
    var category by remember { mutableStateOf(initialItem?.category ?: "Biryani") }
    var priceInput by remember { mutableStateOf(initialItem?.pricePkr?.toString() ?: "") }
    var deliveryTime by remember { mutableStateOf(initialItem?.deliveryTime ?: defaultDeliveryTime.ifBlank { "30-40 min" }) }
    var description by remember { mutableStateOf(initialItem?.description ?: "") }
    var photoPath by remember { mutableStateOf(initialItem?.photoPath ?: "") }
    var isAvailable by remember { mutableStateOf(initialItem?.isAvailable ?: true) }
    var isSavingPhoto by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val foodPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isSavingPhoto = true
            scope.launch {
                val saved = VerificationMediaStorage.savePickedImage(context, uri, "menu_food")
                if (saved != null) {
                    if (photoPath.isNotBlank() && photoPath != saved) {
                        VerificationMediaStorage.deleteFileIfExists(photoPath)
                    }
                    photoPath = saved
                }
                isSavingPhoto = false
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Fastfood, contentDescription = null, tint = Emerald)
                        Text(
                            text = if (initialItem == null) "Upload Menu Item" else "Edit Menu Item",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_menu_editor_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                // Food photo upload area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoPath.isNotBlank() && File(photoPath).exists()) {
                        AsyncImage(
                            model = File(photoPath),
                            contentDescription = "Food menu photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Add Food / Menu Picture",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (isSavingPhoto) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                }

                OutlinedButton(
                    onClick = {
                        foodPhotoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("menu_pick_photo_button")
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (photoPath.isBlank()) "Upload Food Picture" else "Change Food Picture")
                }

                Text(
                    text = "Food Category",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    foodCategories.forEach { cat ->
                        val selected = category == cat
                        FilterChip(
                            selected = selected,
                            onClick = { category = cat },
                            label = { Text(cat, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Emerald,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("menu_cat_${cat.lowercase().replace(" ", "_").replace("&", "and")}")
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Dish / Menu Item Name *") },
                    placeholder = { Text("e.g. Chicken Dum Biryani") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("menu_name_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = { raw ->
                            priceInput = raw.filter { it.isDigit() }
                            errorMsg = null
                        },
                        label = { Text("Price (PKR) *") },
                        placeholder = { Text("450") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("menu_price_input")
                    )
                    OutlinedTextField(
                        value = deliveryTime,
                        onValueChange = { deliveryTime = it },
                        label = { Text("Delivery Time *") },
                        placeholder = { Text("25-35 min") },
                        leadingIcon = { Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("menu_delivery_time_input")
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Portion / Special Idea") },
                    placeholder = { Text("Full plate, raita, salad or combo deal details...") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("menu_description_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (isAvailable) "Available Now" else "Sold Out",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Customers can order this dish right away",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isAvailable,
                        onCheckedChange = { isAvailable = it },
                        modifier = Modifier.testTag("menu_available_switch")
                    )
                }

                if (!errorMsg.isNullOrBlank()) {
                    Text(
                        text = errorMsg ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        val price = priceInput.toIntOrNull() ?: 0
                        when {
                            name.trim().length < 2 -> errorMsg = "Please enter the dish name."
                            price <= 0 -> errorMsg = "Please enter a valid price in PKR."
                            deliveryTime.trim().isEmpty() -> errorMsg = "Please enter estimated delivery time."
                            else -> onSave(
                                initialItem?.id ?: 0L,
                                hotelId,
                                name,
                                category,
                                price,
                                deliveryTime,
                                description,
                                photoPath,
                                isAvailable
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepBlue, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("menu_save_item_button")
                ) {
                    Text(
                        text = if (initialItem == null) "Publish Menu Item" else "Save Menu Changes",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
