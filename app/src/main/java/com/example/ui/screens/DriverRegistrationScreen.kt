package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.SampleData
import com.example.ui.components.DocumentUploadCard
import com.example.ui.components.LivenessVideoCard
import com.example.ui.components.LivenessVideoCaptureDialog
import com.example.ui.components.vehicleIconFor
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.util.ContactActions
import com.example.ui.util.VerificationMediaStorage
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun DriverRegistrationScreen(
    onBack: () -> Unit,
    onSubmitDriver: (
        fullName: String,
        phoneNumber: String,
        email: String,
        vehicleType: String,
        vehicleModel: String,
        registrationNumber: String,
        primaryArea: String,
        routeDescription: String,
        morningTime: String,
        afternoonTime: String,
        totalSeats: Int,
        monthlyFeePkr: Int,
        isAc: Boolean,
        serviceFocus: String,
        serviceMode: String,
        pricingUnit: String,
        fromCity: String,
        toCity: String,
        cnicNumber: String,
        homeAddress: String,
        licenseNumber: String,
        driverPhotoPath: String,
        cnicPhotoPath: String,
        licensePhotoPath: String,
        isOwnerSubmittingForDriver: Boolean,
        ownerName: String,
        ownerPhone: String,
        livenessPhotoPath: String,
        livenessVideoPath: String,
        hasRouteAssigned: Boolean,
        licenseStatus: String,
        vehicleRegCardPhotoPath: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isOwnerSubmittingForDriver by remember { mutableStateOf(false) }
    var ownerName by remember { mutableStateOf("") }
    var ownerPhone by remember { mutableStateOf("") }

    var fullName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var cnicNumber by remember { mutableStateOf("") }
    var homeAddress by remember { mutableStateOf("") }
    var licenseNumber by remember { mutableStateOf("") }
    var driverPhotoPath by remember { mutableStateOf("") }
    var livenessPhotoPath by remember { mutableStateOf("") }
    var livenessVideoPath by remember { mutableStateOf("") }
    var showLivenessRecorder by remember { mutableStateOf(false) }
    var cnicPhotoPath by remember { mutableStateOf("") }
    var cnicBackPhotoPath by remember { mutableStateOf("") }
    var licensePhotoPath by remember { mutableStateOf("") }
    var vehicleRegCardPhotoPath by remember { mutableStateOf("") }
    var licenseStatus by remember { mutableStateOf(com.example.ui.util.LicensePolicy.STATUS_PERMANENT) }
    var isSavingDriverPhoto by remember { mutableStateOf(false) }
    var isSavingCnicPhoto by remember { mutableStateOf(false) }
    var isSavingCnicBackPhoto by remember { mutableStateOf(false) }
    var isSavingLicensePhoto by remember { mutableStateOf(false) }
    var isSavingRegCardPhoto by remember { mutableStateOf(false) }
    var pendingCameraSlot by remember { mutableStateOf<String?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    val regCardPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isSavingRegCardPhoto = true
                val saved = VerificationMediaStorage.savePickedImage(context, uri, "reg_card_photo")
                if (saved != null) {
                    VerificationMediaStorage.deleteFileIfExists(vehicleRegCardPhotoPath)
                    vehicleRegCardPhotoPath = saved
                }
                isSavingRegCardPhoto = false
            }
        }
    }

    var vehicleType by remember { mutableStateOf("School Van") }
    var vehicleModel by remember { mutableStateOf("") }
    var registrationNumber by remember { mutableStateOf("") }
    var primaryArea by remember { mutableStateOf("Qasimabad") }
    var hasRouteAssigned by remember { mutableStateOf(true) }
    var routeDescription by remember { mutableStateOf("") }
    var morningTime by remember { mutableStateOf("7:30 AM") }
    var afternoonTime by remember { mutableStateOf("2:00 PM") }
    var totalSeats by remember { mutableIntStateOf(10) }
    var seatsInput by remember { mutableStateOf("10") }
    var monthlyFeeInput by remember { mutableStateOf("") }
    var isAc by remember { mutableStateOf(true) }
    var serviceFocus by remember { mutableStateOf("School Pick & Drop") }
    var serviceMode by remember { mutableStateOf("Monthly Pick & Drop") }
    var pricingUnit by remember { mutableStateOf("month") }
    var fromCity by remember { mutableStateOf("") }
    var toCity by remember { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }

    val driverPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isSavingDriverPhoto = true
                val saved = VerificationMediaStorage.savePickedImage(context, uri, "driver_photo")
                if (saved != null) {
                    VerificationMediaStorage.deleteFileIfExists(driverPhotoPath)
                    driverPhotoPath = saved
                }
                isSavingDriverPhoto = false
            }
        }
    }

    val cnicPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isSavingCnicPhoto = true
                val saved = VerificationMediaStorage.savePickedImage(context, uri, "cnic_photo")
                if (saved != null) {
                    VerificationMediaStorage.deleteFileIfExists(cnicPhotoPath)
                    cnicPhotoPath = saved
                }
                isSavingCnicPhoto = false
            }
        }
    }

    val cnicBackPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isSavingCnicBackPhoto = true
                val saved = VerificationMediaStorage.savePickedImage(context, uri, "cnic_back_photo")
                if (saved != null) {
                    VerificationMediaStorage.deleteFileIfExists(cnicBackPhotoPath)
                    cnicBackPhotoPath = saved
                }
                isSavingCnicBackPhoto = false
            }
        }
    }

    val licensePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isSavingLicensePhoto = true
                val saved = VerificationMediaStorage.savePickedImage(context, uri, "license_photo")
                if (saved != null) {
                    VerificationMediaStorage.deleteFileIfExists(licensePhotoPath)
                    licensePhotoPath = saved
                }
                isSavingLicensePhoto = false
            }
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { saved ->
        val file = pendingCameraFile
        val slot = pendingCameraSlot
        if (saved && file != null && file.exists() && file.length() > 0L) {
            scope.launch {
                val compressedPath = VerificationMediaStorage.compressExistingImageFile(file.absolutePath)
                when (slot) {
                    "driver" -> {
                        VerificationMediaStorage.deleteFileIfExists(driverPhotoPath)
                        driverPhotoPath = compressedPath
                    }
                    "cnic" -> {
                        VerificationMediaStorage.deleteFileIfExists(cnicPhotoPath)
                        cnicPhotoPath = compressedPath
                    }
                    "cnic_back" -> {
                        VerificationMediaStorage.deleteFileIfExists(cnicBackPhotoPath)
                        cnicBackPhotoPath = compressedPath
                    }
                    "license" -> {
                        VerificationMediaStorage.deleteFileIfExists(licensePhotoPath)
                        licensePhotoPath = compressedPath
                    }
                }
            }
        }
        pendingCameraFile = null
        pendingCameraSlot = null
    }

    fun launchCameraForSlot(slot: String) {
        val (file, uri) = VerificationMediaStorage.createCameraPhotoTarget(context, "${slot}_photo")
        pendingCameraFile = file
        pendingCameraSlot = slot
        takePictureLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val slot = pendingCameraSlot
        if (granted && slot != null) {
            launchCameraForSlot(slot)
        } else {
            pendingCameraSlot = null
        }
    }

    fun requestCameraPhoto(slot: String) {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            launchCameraForSlot(slot)
        } else {
            pendingCameraSlot = slot
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val uploadedPhotoCount = listOf(
        driverPhotoPath,
        if (livenessVideoPath.isNotBlank()) livenessVideoPath else livenessPhotoPath,
        cnicPhotoPath,
        cnicBackPhotoPath,
        licensePhotoPath.ifBlank { vehicleRegCardPhotoPath }
    ).count { it.isNotBlank() }

    val focusOptions = listOf(
        "School Pick & Drop",
        "School & College",
        "Office Carpool",
        "School & University"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("register_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Find Ride"
                    )
                }
                Column {
                    Text(
                        text = "List Your Vehicle",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Register your van, car, Hiace, or rickshaw across All Pakistan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Reassurance banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Emerald,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "New listings start as Pending Review. Switch on Admin Approval Mode in the Dashboard tab to verify and show the Verified Driver badge.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Submission Role: Driver vs Van Owner submitting hired driver info
            FormSectionCard(title = "Who Is Submitting?") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isOwnerSubmittingForDriver,
                        onClick = { isOwnerSubmittingForDriver = false },
                        leadingIcon = {
                            Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        label = { Text("I am the Driver", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("submit_role_driver")
                    )
                    FilterChip(
                        selected = isOwnerSubmittingForDriver,
                        onClick = { isOwnerSubmittingForDriver = true },
                        leadingIcon = {
                            Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        label = { Text("Van Owner", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("submit_role_owner")
                    )
                }

                if (isOwnerSubmittingForDriver) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = AmberContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "Not driving yourself? Enter your Van Owner contact and record the Van Owner Liveness Video Check below, then attach your hired driver's photo, CNIC, and license for Admin review.",
                            modifier = Modifier.padding(10.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = { ownerName = it },
                        label = { Text("Van Owner Full Name *") },
                        placeholder = { Text("e.g., Haji Akram") },
                        leadingIcon = { Icon(Icons.Rounded.Groups, contentDescription = null) },
                        isError = showErrors && isOwnerSubmittingForDriver && ownerName.isBlank(),
                        supportingText = if (showErrors && isOwnerSubmittingForDriver && ownerName.isBlank()) {
                            { Text("Required for owner submissions") }
                        } else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("owner_name_input")
                    )

                    OutlinedTextField(
                        value = ownerPhone,
                        onValueChange = { raw ->
                            val digits = com.example.ui.util.InputFormatters.extractDigits(raw, com.example.ui.util.InputFormatters.PK_PHONE_MAX_DIGITS)
                            if (digits != ownerPhone) ownerPhone = digits
                        },
                        label = { Text("Van Owner Phone Number *") },
                        placeholder = { Text("e.g., 0315-7654321") },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                        visualTransformation = com.example.ui.util.InputFormatters.pkPhoneVisualTransformation,
                        isError = showErrors && isOwnerSubmittingForDriver && ownerPhone.filter { it.isDigit() }.length < 10,
                        supportingText = if (showErrors && isOwnerSubmittingForDriver && ownerPhone.filter { it.isDigit() }.length < 10) {
                            { Text("Enter valid owner phone number") }
                        } else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, autoCorrectEnabled = false),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("owner_phone_input")
                    )

                    LivenessVideoCard(
                        videoPath = livenessVideoPath,
                        thumbnailPath = livenessPhotoPath,
                        title = "Van Owner Liveness Video Check",
                        subtitle = "Verify the Van Owner live: Shake head, Nod head, Blink eyes • Private for Admin review",
                        onRecordVideo = { showLivenessRecorder = true },
                        onRemove = {
                            VerificationMediaStorage.deleteFileIfExists(livenessVideoPath)
                            VerificationMediaStorage.deleteFileIfExists(livenessPhotoPath)
                            livenessVideoPath = ""
                            livenessPhotoPath = ""
                        }
                    )

                    OutlinedButton(
                        onClick = {
                            ContactActions.sendEmailRequestingDriverDocs(
                                context = context,
                                ownerName = ownerName,
                                ownerPhone = ownerPhone,
                                driverName = fullName,
                                driverEmail = email,
                                vehicleLabel = listOf(vehicleModel, registrationNumber).filter { it.isNotBlank() }.joinToString(" • ")
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("email_driver_request_docs_button")
                    ) {
                        Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Email Driver to Send KYC Docs", maxLines = 1)
                    }
                }
            }

            // Driver Details Section Card
            FormSectionCard(
                title = if (isOwnerSubmittingForDriver) "Hired Driver Details" else "Driver Details"
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name *") },
                    placeholder = { Text("e.g., Salman Memon") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    isError = showErrors && fullName.isBlank(),
                    supportingText = if (showErrors && fullName.isBlank()) {
                        { Text("Required") }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("driver_name_input")
                )

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { raw ->
                        val digits = com.example.ui.util.InputFormatters.extractDigits(raw, com.example.ui.util.InputFormatters.PK_PHONE_MAX_DIGITS)
                        if (digits != phoneNumber) phoneNumber = digits
                    },
                    label = { Text("Phone Number *") },
                    placeholder = { Text("e.g., 0315-1234567") },
                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                    visualTransformation = com.example.ui.util.InputFormatters.pkPhoneVisualTransformation,
                    isError = showErrors && phoneNumber.filter { it.isDigit() }.length < 10,
                    supportingText = if (showErrors && phoneNumber.filter { it.isDigit() }.length < 10) {
                        { Text("Enter a valid phone number") }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, autoCorrectEnabled = false),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("driver_phone_input")
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address (for PDF reports & inquiries)") },
                    placeholder = { Text("e.g., driver@example.pk") },
                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("driver_email_input")
                )
            }

            // Personal Verification Documents (Child Safety)
            FormSectionCard(title = "Child Safety Verification") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = Emerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Private — reviewed only by admin",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (uploadedPhotoCount == 5) EmeraldContainer else AmberContainer
                    ) {
                        Text(
                            text = "$uploadedPhotoCount/5 KYC Docs",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (uploadedPhotoCount == 5) OnEmeraldContainer else AmberWarning
                        )
                    }
                }

                // Mandatory Captain KYC Checklist pill
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Emerald.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Required for Captain Approval: CNIC Front & Back • Driving License • Vehicle Papers + Plate • Live Selfie Check (stays Pending Admin Approval until reviewed)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }

                OutlinedTextField(
                    value = cnicNumber,
                    onValueChange = { raw ->
                        val digits = com.example.ui.util.InputFormatters.extractDigits(raw, com.example.ui.util.InputFormatters.PK_CNIC_MAX_DIGITS)
                        if (digits != cnicNumber) cnicNumber = digits
                    },
                    label = { Text("CNIC Number *") },
                    placeholder = { Text("e.g., 41304-1234567-1") },
                    leadingIcon = { Icon(Icons.Rounded.CreditCard, contentDescription = null) },
                    visualTransformation = com.example.ui.util.InputFormatters.pkCnicVisualTransformation,
                    isError = showErrors && cnicNumber.filter { it.isDigit() }.length < 11,
                    supportingText = if (showErrors && cnicNumber.filter { it.isDigit() }.length < 11) {
                        { Text("Enter your valid 13-digit CNIC number") }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, autoCorrectEnabled = false),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("driver_cnic_input")
                )

                OutlinedTextField(
                    value = licenseNumber,
                    onValueChange = { licenseNumber = it.uppercase() },
                    label = { Text("Driving License Number *") },
                    placeholder = { Text("e.g., HYD-LTV-48219") },
                    leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                    isError = showErrors && licenseNumber.isBlank(),
                    supportingText = if (showErrors && licenseNumber.isBlank()) {
                        { Text("Required for child safety verification") }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("driver_license_input")
                )

                OutlinedTextField(
                    value = homeAddress,
                    onValueChange = { homeAddress = it },
                    label = { Text("Current Home Address *") },
                    placeholder = { Text("House, street, block, area & city") },
                    leadingIcon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                    isError = showErrors && homeAddress.isBlank(),
                    supportingText = if (showErrors && homeAddress.isBlank()) {
                        { Text("Required — kept private for admin verification") }
                    } else null,
                    minLines = 2,
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("driver_home_address_input")
                )

                // Camera + Zero-permission Android Photo Picker uploads
                DocumentUploadCard(
                    title = "Driver Profile Picture",
                    subtitle = "Click a live photo or pick from gallery",
                    icon = Icons.Rounded.Person,
                    imagePath = driverPhotoPath,
                    isSaving = isSavingDriverPhoto,
                    tagPrefix = "upload_driver_photo",
                    onTakePhoto = { requestCameraPhoto("driver") },
                    onPickPhoto = {
                        driverPhotoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onRemovePhoto = {
                        VerificationMediaStorage.deleteFileIfExists(driverPhotoPath)
                        driverPhotoPath = ""
                    }
                )

                if (!isOwnerSubmittingForDriver) {
                    LivenessVideoCard(
                        videoPath = livenessVideoPath,
                        thumbnailPath = livenessPhotoPath,
                        title = "Driver Liveness Video Check",
                        subtitle = "Open camera & record: Shake head, Nod head, Blink eyes • Private for Admin review",
                        onRecordVideo = { showLivenessRecorder = true },
                        onRemove = {
                            VerificationMediaStorage.deleteFileIfExists(livenessVideoPath)
                            VerificationMediaStorage.deleteFileIfExists(livenessPhotoPath)
                            livenessVideoPath = ""
                            livenessPhotoPath = ""
                        }
                    )
                }

                DocumentUploadCard(
                    title = "CNIC Front Picture *",
                    subtitle = "Click photo or pick from gallery",
                    icon = Icons.Rounded.CreditCard,
                    imagePath = cnicPhotoPath,
                    isSaving = isSavingCnicPhoto,
                    tagPrefix = "upload_cnic_photo",
                    onTakePhoto = { requestCameraPhoto("cnic") },
                    onPickPhoto = {
                        cnicPhotoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onRemovePhoto = {
                        VerificationMediaStorage.deleteFileIfExists(cnicPhotoPath)
                        cnicPhotoPath = ""
                    }
                )

                DocumentUploadCard(
                    title = "CNIC Back Picture *",
                    subtitle = "Back side with address — kept private for Admin only",
                    icon = Icons.Rounded.CreditCard,
                    imagePath = cnicBackPhotoPath,
                    isSaving = isSavingCnicBackPhoto,
                    tagPrefix = "upload_cnic_back_photo",
                    onTakePhoto = { requestCameraPhoto("cnic_back") },
                    onPickPhoto = {
                        cnicBackPhotoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onRemovePhoto = {
                        VerificationMediaStorage.deleteFileIfExists(cnicBackPhotoPath)
                        cnicBackPhotoPath = ""
                    }
                )

                // Flexible Driving License Status (3 Options)
                val isSchoolDriver = com.example.ui.util.LicensePolicy.isSchoolService(serviceFocus, vehicleType, serviceMode)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Driving License Status",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isSchoolDriver) {
                        Surface(
                            color = Color(0xFFFEF3C7),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B))
                        ) {
                            Text(
                                text = "Child Safety Rule: Permanent LTV Driving License is strictly mandatory for School Pick & Drop drivers.",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF92400E),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    listOf(
                        com.example.ui.util.LicensePolicy.STATUS_PERMANENT to "Permanent Driving License (100% Verified)",
                        com.example.ui.util.LicensePolicy.STATUS_LEARNER to "Learner Permit / Applied Receipt (30-Day Temp)",
                        com.example.ui.util.LicensePolicy.STATUS_NONE to "No License Yet (Apply within 30 Days)"
                    ).forEach { (key, label) ->
                        val selected = licenseStatus == key
                        val disabledForSchool = isSchoolDriver && key != com.example.ui.util.LicensePolicy.STATUS_PERMANENT
                        Surface(
                            onClick = { if (!disabledForSchool) licenseStatus = key },
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                disabledForSchool -> Color(0xFFF1F5F9)
                                selected -> Color(0xFFF0FDFA)
                                else -> Color.White
                            },
                            border = BorderStroke(
                                if (selected) 2.dp else 1.dp,
                                when {
                                    disabledForSchool -> Color(0xFFCBD5E1)
                                    selected -> Color(0xFF00BFA6)
                                    else -> Color(0xFFE2E8F0)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("license_option_${key.lowercase()}")
                        ) {
                            Text(
                                text = label + if (disabledForSchool) " (Unavailable for School Vans)" else "",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (disabledForSchool) Color(0xFF94A3B8) else Color(0xFF1E293B),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    }
                }

                if (licenseStatus == com.example.ui.util.LicensePolicy.STATUS_NONE) {
                    DocumentUploadCard(
                        title = "Vehicle Registration Card (Required)",
                        subtitle = "Grants 30-Day Grace Period — CNIC & Vehicle Verified",
                        icon = Icons.Rounded.CreditCard,
                        imagePath = vehicleRegCardPhotoPath,
                        isSaving = isSavingRegCardPhoto,
                        tagPrefix = "upload_reg_card_photo",
                        onTakePhoto = {
                            regCardPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onPickPhoto = {
                            regCardPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onRemovePhoto = {
                            VerificationMediaStorage.deleteFileIfExists(vehicleRegCardPhotoPath)
                            vehicleRegCardPhotoPath = ""
                        }
                    )
                } else {
                    DocumentUploadCard(
                        title = if (licenseStatus == com.example.ui.util.LicensePolicy.STATUS_LEARNER) {
                            "Learner Permit / Applied Receipt Picture"
                        } else {
                            "Driving License Picture"
                        },
                        subtitle = "Click photo or pick from gallery",
                        icon = Icons.Rounded.Badge,
                        imagePath = licensePhotoPath,
                        isSaving = isSavingLicensePhoto,
                        tagPrefix = "upload_license_photo",
                        onTakePhoto = { requestCameraPhoto("license") },
                        onPickPhoto = {
                            licensePhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onRemovePhoto = {
                            VerificationMediaStorage.deleteFileIfExists(licensePhotoPath)
                            licensePhotoPath = ""
                        }
                    )
                }
            }

            // Vehicle Details Section Card
            FormSectionCard(title = "Vehicle Details") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Vehicle Type",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SampleData.vehicleTypes.forEach { type ->
                            val selected = vehicleType == type
                            val chipLabel = when (type) {
                                "Hiace" -> "Hiace Shuttle"
                                "Car" -> "Car / Carpool"
                                "Rickshaw" -> "Rickshaw"
                                "Bike Rider" -> "Bike Rider"
                                else -> type
                            }
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    vehicleType = type
                                    val defaultSeats = when (type) {
                                        "Bike Rider" -> 1
                                        "Rickshaw" -> 3
                                        "Car" -> 4
                                        "Hiace" -> 14
                                        else -> 10
                                    }
                                    totalSeats = defaultSeats
                                    seatsInput = defaultSeats.toString()
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = vehicleIconFor(type),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                label = { Text(chipLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("vehicle_type_${type.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                // Vehicle Type Seat Capacity (auto-filled per vehicle type + editable)
                val seatPresets = when (vehicleType) {
                    "Bike Rider" -> listOf(1, 2)
                    "Rickshaw" -> listOf(2, 3, 4)
                    "Car" -> listOf(3, 4, 5, 7)
                    "Hiace" -> listOf(11, 12, 14, 15, 18)
                    else -> listOf(7, 8, 10, 12, 14)
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$vehicleType Seats *",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Type exact passenger seats for your $vehicleType",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        if (totalSeats > 1) {
                                            totalSeats--
                                            seatsInput = totalSeats.toString()
                                        }
                                    },
                                    enabled = totalSeats > 1,
                                    modifier = Modifier.testTag("register_seats_minus")
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease seats")
                                }
                                OutlinedTextField(
                                    value = seatsInput,
                                    onValueChange = { raw ->
                                        val digits = raw.filter { it.isDigit() }.take(2)
                                        seatsInput = digits
                                        digits.toIntOrNull()?.let { parsed ->
                                            totalSeats = parsed.coerceIn(1, 50)
                                        }
                                    },
                                    singleLine = true,
                                    isError = showErrors && (seatsInput.toIntOrNull() ?: 0) !in 1..50,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(10.dp),
                                    textStyle = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    ),
                                    modifier = Modifier
                                        .width(64.dp)
                                        .testTag("vehicle_seats_input")
                                )
                                IconButton(
                                    onClick = {
                                        if (totalSeats < 50) {
                                            totalSeats++
                                            seatsInput = totalSeats.toString()
                                        }
                                    },
                                    enabled = totalSeats < 50,
                                    modifier = Modifier.testTag("register_seats_plus")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase seats")
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            seatPresets.forEach { preset ->
                                FilterChip(
                                    selected = totalSeats == preset && seatsInput == preset.toString(),
                                    onClick = {
                                        totalSeats = preset
                                        seatsInput = preset.toString()
                                    },
                                    label = { Text("$preset seats", maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    ),
                                    modifier = Modifier.testTag("seat_preset_$preset")
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = vehicleModel,
                    onValueChange = { vehicleModel = it },
                    label = { Text("Vehicle Model *") },
                    placeholder = { Text("e.g., Suzuki Bolan, Toyota Corolla") },
                    leadingIcon = { Icon(Icons.Rounded.DirectionsCar, contentDescription = null) },
                    isError = showErrors && vehicleModel.isBlank(),
                    supportingText = if (showErrors && vehicleModel.isBlank()) {
                        { Text("Required") }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vehicle_model_input")
                )

                OutlinedTextField(
                    value = registrationNumber,
                    onValueChange = { registrationNumber = it.uppercase() },
                    label = { Text("Vehicle Number Plate *") },
                    placeholder = { Text("e.g., HYD-5542") },
                    leadingIcon = { Icon(Icons.Rounded.Pin, contentDescription = null) },
                    isError = showErrors && registrationNumber.isBlank(),
                    supportingText = if (showErrors && registrationNumber.isBlank()) {
                        { Text("Required") }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vehicle_plate_input")
                )

                // AC Toggle
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AcUnit,
                                contentDescription = null,
                                tint = if (isAc) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column {
                                Text(
                                    text = if (isAc) "Air Conditioned (AC)" else "Non-AC",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Toggle vehicle AC availability",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = isAc,
                            onCheckedChange = { isAc = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Emerald
                            ),
                            modifier = Modifier.testTag("vehicle_ac_switch")
                        )
                    }
                }
            }

            // Route, Timings & Pricing Section Card
            FormSectionCard(title = "Route, Timings & Fare") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Primary Area",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SampleData.hyderabadAreas.forEach { area ->
                            val selected = primaryArea == area
                            FilterChip(
                                selected = selected,
                                onClick = { primaryArea = area },
                                label = { Text(area) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }

                // Optional Route Toggle: With Fixed Route vs No Route Yet (Open for school passengers)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Route Status (Optional for New Drivers)",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = hasRouteAssigned,
                            onClick = { hasRouteAssigned = true },
                            label = { Text("With Route", maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("route_status_with_route")
                        )
                        FilterChip(
                            selected = !hasRouteAssigned,
                            onClick = { hasRouteAssigned = false },
                            label = { Text("No Route Yet", maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Emerald,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("route_status_no_route")
                        )
                    }
                    if (!hasRouteAssigned) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, Emerald.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "Listed as open for school passengers. Once parents book your van or car, open Dashboard → Vehicles → Add Route to save your school route & timings.",
                                modifier = Modifier.padding(10.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = OnEmeraldContainer
                            )
                        }
                    }
                }

                if (hasRouteAssigned) {
                    OutlinedTextField(
                        value = routeDescription,
                        onValueChange = { routeDescription = it },
                        label = { Text("Route / Areas Covered *") },
                        placeholder = { Text("e.g., Qasimabad Phase 2 → Saddar & City School") },
                        leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                        isError = showErrors && routeDescription.isBlank(),
                        supportingText = if (showErrors && routeDescription.isBlank()) {
                            { Text("List pickup neighborhoods and destinations") }
                        } else null,
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("route_description_input")
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Service Mode",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SampleData.serviceModes.forEach { mode ->
                            val selected = serviceMode == mode
                            val label = when (mode) {
                                "Point-to-Point" -> "From → To Trip"
                                "For Rent" -> "For Rent (Cheap)"
                                else -> mode
                            }
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    serviceMode = mode
                                    pricingUnit = when (mode) {
                                        "Point-to-Point", "Family Booking" -> "trip"
                                        "For Rent" -> "day"
                                        else -> "month"
                                    }
                                    serviceFocus = when (mode) {
                                        "Point-to-Point" -> "Point-to-Point Trip"
                                        "Family Booking" -> "Family Private Booking"
                                        "For Rent" -> "Budget Rental"
                                        else -> "School Pick & Drop"
                                    }
                                },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("service_mode_${mode.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                if (serviceMode != "Monthly Pick & Drop") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = fromCity,
                            onValueChange = { fromCity = it },
                            label = { Text("From (City/Area)") },
                            placeholder = { Text("e.g., Kotri") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("driver_from_city_input")
                        )
                        OutlinedTextField(
                            value = toCity,
                            onValueChange = { toCity = it },
                            label = { Text("To (Destination)") },
                            placeholder = { Text("e.g., Hyderabad") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("driver_to_city_input")
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Service Highlight",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        focusOptions.forEach { option ->
                            val selected = serviceFocus == option
                            FilterChip(
                                selected = selected,
                                onClick = { serviceFocus = option },
                                label = { Text(option) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = morningTime,
                        onValueChange = { morningTime = it },
                        label = { Text(if (hasRouteAssigned) "Morning Time *" else "Morning Time (Optional)") },
                        leadingIcon = { Icon(Icons.Rounded.Schedule, contentDescription = null) },
                        isError = showErrors && hasRouteAssigned && morningTime.isBlank(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("morning_time_input")
                    )
                    OutlinedTextField(
                        value = afternoonTime,
                        onValueChange = { afternoonTime = it },
                        label = { Text(if (hasRouteAssigned) "Afternoon Time *" else "Afternoon Time (Optional)") },
                        isError = showErrors && hasRouteAssigned && afternoonTime.isBlank(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("afternoon_time_input")
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Rate Type",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SampleData.pricingUnits.forEach { unit ->
                            val selected = pricingUnit == unit
                            val label = when (unit) {
                                "trip" -> "Per Trip"
                                "day" -> "Per Day (Rent)"
                                else -> "Per Month"
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { pricingUnit = unit },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                modifier = Modifier.testTag("pricing_unit_$unit")
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = monthlyFeeInput,
                    onValueChange = { newValue ->
                        monthlyFeeInput = newValue.filter { it.isDigit() }
                    },
                    label = {
                        Text(
                            when (pricingUnit) {
                                "trip" -> "Fare Per Trip (PKR) *"
                                "day" -> "Rent Per Day (PKR) *"
                                else -> "Monthly Fare (PKR) *"
                            }
                        )
                    },
                    placeholder = {
                        Text(
                            when (pricingUnit) {
                                "trip" -> "e.g., 350"
                                "day" -> "e.g., 3500"
                                else -> "e.g., 6500"
                            }
                        )
                    },
                    prefix = { Text("Rs. ") },
                    leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null) },
                    isError = showErrors && (monthlyFeeInput.toIntOrNull() ?: 0) < 100,
                    supportingText = if (showErrors && (monthlyFeeInput.toIntOrNull() ?: 0) < 100) {
                        { Text("Enter a valid fare in PKR (min Rs. 100)") }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("monthly_fee_input")
                )
            }

            // Submit Button
            Button(
                onClick = {
                    val fee = monthlyFeeInput.toIntOrNull() ?: 0
                    val phoneDigits = phoneNumber.filter { it.isDigit() }.length
                    val ownerValid = !isOwnerSubmittingForDriver || (
                        ownerName.isNotBlank() && ownerPhone.filter { it.isDigit() }.length >= 10
                    )
                    val routeValid = !hasRouteAssigned || (
                        routeDescription.isNotBlank() &&
                            morningTime.isNotBlank() &&
                            afternoonTime.isNotBlank()
                    )
                    val seatsValue = seatsInput.toIntOrNull() ?: 0
                    val isSchoolDriver = com.example.ui.util.LicensePolicy.isSchoolService(serviceFocus, vehicleType, serviceMode)
                    val effectiveLicenseStatus = if (isSchoolDriver) com.example.ui.util.LicensePolicy.STATUS_PERMANENT else licenseStatus
                    val licenseOk = when (effectiveLicenseStatus) {
                        com.example.ui.util.LicensePolicy.STATUS_PERMANENT -> licenseNumber.isNotBlank()
                        com.example.ui.util.LicensePolicy.STATUS_LEARNER -> licensePhotoPath.isNotBlank() || licenseNumber.isNotBlank()
                        com.example.ui.util.LicensePolicy.STATUS_NONE -> vehicleRegCardPhotoPath.isNotBlank()
                        else -> false
                    }
                    val isValid = ownerValid &&
                        fullName.isNotBlank() &&
                        phoneDigits >= 10 &&
                        cnicNumber.filter { it.isDigit() }.length >= 11 &&
                        licenseOk &&
                        homeAddress.isNotBlank() &&
                        vehicleModel.isNotBlank() &&
                        registrationNumber.isNotBlank() &&
                        seatsValue in 1..50 &&
                        routeValid &&
                        fee >= 100

                    if (!isValid) {
                        showErrors = true
                    } else {
                        val finalRoute = if (hasRouteAssigned) {
                            routeDescription
                        } else {
                            "No fixed route yet — open for school passengers in $primaryArea"
                        }
                        val finalMorning = if (hasRouteAssigned) morningTime else morningTime.ifBlank { "Flexible" }
                        val finalAfternoon = if (hasRouteAssigned) afternoonTime else afternoonTime.ifBlank { "Flexible" }
                        onSubmitDriver(
                            fullName,
                            com.example.ui.util.InputFormatters.formatPkPhone(phoneNumber),
                            email,
                            vehicleType,
                            vehicleModel,
                            registrationNumber,
                            primaryArea,
                            finalRoute,
                            finalMorning,
                            finalAfternoon,
                            seatsValue,
                            fee,
                            isAc,
                            serviceFocus,
                            serviceMode,
                            pricingUnit,
                            fromCity,
                            toCity,
                            com.example.ui.util.InputFormatters.formatPkCnic(cnicNumber),
                            homeAddress,
                            if (effectiveLicenseStatus == com.example.ui.util.LicensePolicy.STATUS_NONE) "PENDING-30D" else licenseNumber,
                            driverPhotoPath,
                            cnicPhotoPath,
                            licensePhotoPath,
                            isOwnerSubmittingForDriver,
                            ownerName,
                            if (ownerPhone.isNotBlank()) com.example.ui.util.InputFormatters.formatPkPhone(ownerPhone) else "",
                            livenessPhotoPath,
                            livenessVideoPath,
                            hasRouteAssigned,
                            effectiveLicenseStatus,
                            vehicleRegCardPhotoPath
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_driver_listing_button")
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Send for Verification",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showLivenessRecorder) {
        LivenessVideoCaptureDialog(
            onDismiss = { showLivenessRecorder = false },
            onVideoCaptured = { videoPath, thumbPath ->
                VerificationMediaStorage.deleteFileIfExists(livenessVideoPath)
                if (thumbPath.isNotBlank()) {
                    VerificationMediaStorage.deleteFileIfExists(livenessPhotoPath)
                    livenessPhotoPath = thumbPath
                }
                livenessVideoPath = videoPath
                showLivenessRecorder = false
            }
        )
    }
}

@Composable
private fun FormSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}
