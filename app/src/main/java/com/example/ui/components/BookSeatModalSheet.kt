package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.BookingInquiryEntity
import com.example.data.local.DriverEntity
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.util.ContactActions
import com.example.ui.util.DataPrivacyMasker
import com.example.ui.util.FairGoPrivacyUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookSeatModalSheet(
    driver: DriverEntity,
    submittedInquiry: BookingInquiryEntity?,
    onDismiss: () -> Unit,
    onSubmit: (
        parentName: String,
        contactNumber: String,
        parentEmail: String,
        childName: String,
        pickupLocation: String,
        schoolName: String,
        seatsRequested: Int,
        preferredShift: String,
        notes: String
    ) -> Unit,
    onEmailDriver: (BookingInquiryEntity) -> Unit,
    onOpenChat: () -> Unit,
    onOpenDashboard: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        if (submittedInquiry != null) {
            InquirySuccessContent(
                inquiry = submittedInquiry,
                onEmailDriver = { onEmailDriver(submittedInquiry) },
                onOpenChat = onOpenChat,
                onOpenDashboard = onOpenDashboard,
                onDone = onDismiss
            )
        } else {
            BookingFormContent(
                driver = driver,
                onDismiss = onDismiss,
                onSubmit = onSubmit
            )
        }
    }
}

@Composable
private fun BookingFormContent(
    driver: DriverEntity,
    onDismiss: () -> Unit,
    onSubmit: (
        parentName: String,
        contactNumber: String,
        parentEmail: String,
        childName: String,
        pickupLocation: String,
        schoolName: String,
        seatsRequested: Int,
        preferredShift: String,
        notes: String
    ) -> Unit
) {
    val isTripOrRent = driver.serviceMode != "Monthly Pick & Drop"
    var parentName by remember { mutableStateOf("") }
    var contactNumber by remember { mutableStateOf("") }
    var parentEmail by remember { mutableStateOf("") }
    var childName by remember { mutableStateOf("") }
    var pickupLocation by remember { mutableStateOf(if (isTripOrRent) driver.fromCity else "") }
    var schoolName by remember { mutableStateOf(if (isTripOrRent && driver.toCity != "Anywhere") driver.toCity else "") }
    var seatsRequested by remember { mutableIntStateOf(1) }
    val shiftOptions = if (isTripOrRent) {
        listOf(
            "Drop Only",
            "Pick Only",
            "Return to Pickup Spot",
            "Full Day Family Trip",
            "Round Trip"
        )
    } else {
        listOf(
            "Pick & Drop (Both Ways)",
            "Drop Only",
            "Pick Only",
            "Return to Pickup Spot"
        )
    }
    var preferredShift by remember { mutableStateOf(shiftOptions.first()) }
    var notes by remember { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }

    val modalTitle = when (driver.serviceMode) {
        "For Rent" -> "Rent This Vehicle"
        "Family Booking" -> "Book Family Ride"
        "Point-to-Point" -> "Book This Trip"
        else -> "Book a Seat"
    }
    val maxSeats = driver.availableSeats.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        val maskedFirst = FairGoPrivacyUtils.firstNameOnly(driver.fullName)
        val capCode = FairGoPrivacyUtils.captainId(driver.id)
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = modalTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Booking request goes to $maskedFirst ($capCode). Personal phone, address & CNIC remain strictly private.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("close_booking_modal_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close booking form"
                )
            }
        }

        // Driver Summary Card (Masked Identity)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DriverAvatar(
                    name = maskedFirst,
                    isVerified = driver.isVerified,
                    photoPath = driver.driverPhotoPath
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "$maskedFirst • $capCode",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (driver.isVerified) {
                        VerifiedBadge()
                    } else {
                        PendingVerificationBadge()
                    }
                    LicenseVerificationBadge(
                        licenseStatus = driver.licenseStatus,
                        licenseGraceEndsAt = driver.licenseGraceEndsAt
                    )
                    Text(
                        text = "${driver.vehicleModel} • ${driver.registrationNumber}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${ContactActions.formatPkr(driver.monthlyFeePkr)}/${driver.pricingUnit.ifBlank { "month" }} • ${driver.morningTime} – ${driver.afternoonTime}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Parent Name
        OutlinedTextField(
            value = parentName,
            onValueChange = { parentName = it },
            label = { Text("Parent / Guardian Name *") },
            placeholder = { Text("e.g., Sana Ahmed") },
            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
            isError = showErrors && parentName.isBlank(),
            supportingText = if (showErrors && parentName.isBlank()) {
                { Text("Please enter your name") }
            } else null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("booking_parent_name_input")
        )

        // Contact Number
        OutlinedTextField(
            value = contactNumber,
            onValueChange = { raw ->
                val digits = com.example.ui.util.InputFormatters.extractDigits(raw, com.example.ui.util.InputFormatters.PK_PHONE_MAX_DIGITS)
                if (digits != contactNumber) contactNumber = digits
            },
            label = { Text("Phone Number *") },
            placeholder = { Text("e.g., 0315-1234567") },
            leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
            visualTransformation = com.example.ui.util.InputFormatters.pkPhoneVisualTransformation,
            isError = showErrors && contactNumber.filter { it.isDigit() }.length < 10,
            supportingText = if (showErrors && contactNumber.filter { it.isDigit() }.length < 10) {
                { Text("Enter a valid Pakistani phone number") }
            } else null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, autoCorrectEnabled = false),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("booking_contact_input")
        )

        // Parent Email (Optional — for monthly PDF reports & confirmation)
        OutlinedTextField(
            value = parentEmail,
            onValueChange = { parentEmail = it },
            label = { Text("Email Address (for PDF reports)") },
            placeholder = { Text("e.g., parent@example.com") },
            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("booking_email_input")
        )

        // Pickup Location / From
        OutlinedTextField(
            value = pickupLocation,
            onValueChange = { pickupLocation = it },
            label = { Text(if (isTripOrRent) "Pickup Point / From *" else "Pickup Location / Block *") },
            placeholder = { Text(if (isTripOrRent) "e.g., Kotri Station, Al-Mehran Town" else "e.g., Street 4, Naseem Nagar, Qasimabad") },
            leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
            isError = showErrors && pickupLocation.isBlank(),
            supportingText = if (showErrors && pickupLocation.isBlank()) {
                { Text("Please specify your pickup address or city") }
            } else null,
            singleLine = false,
            maxLines = 2,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("booking_pickup_input")
        )

        // Child's School / Office OR Destination To
        OutlinedTextField(
            value = schoolName,
            onValueChange = { schoolName = it },
            label = { Text(if (isTripOrRent) "Drop-off Destination / To *" else "Child's School / College / Office *") },
            placeholder = { Text(if (isTripOrRent) "e.g., Hyderabad Saddar, Civil Hospital" else "e.g., St. Bonaventure's / The City School") },
            leadingIcon = { Icon(Icons.Rounded.School, contentDescription = null) },
            isError = showErrors && schoolName.isBlank(),
            supportingText = if (showErrors && schoolName.isBlank()) {
                { Text(if (isTripOrRent) "Please enter your destination" else "Please enter school, campus, or office name") }
            } else null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("booking_school_input")
        )

        // Child's Name OR Family/Passenger Note (Optional)
        OutlinedTextField(
            value = childName,
            onValueChange = { childName = it },
            label = { Text(if (isTripOrRent) "Passengers / Family Details (Optional)" else "Child's / Student's Name & Grade (Optional)") },
            placeholder = { Text(if (isTripOrRent) "e.g., 2 adults & 2 kids" else "e.g., Ayesha (Grade 4)") },
            singleLine = true,
            keyboardOptions = KeyboardCapitalization.Words.let { KeyboardOptions(capitalization = it) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("booking_child_name_input")
        )

        // Seats Stepper Row
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Seats Needed",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Up to $maxSeats available now",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { if (seatsRequested > 1) seatsRequested-- },
                        enabled = seatsRequested > 1,
                        modifier = Modifier.testTag("booking_seats_minus")
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease seats")
                    }
                    Text(
                        text = seatsRequested.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(28.dp),
                        textAlign = TextAlign.Center
                    )
                    IconButton(
                        onClick = { if (seatsRequested < maxSeats) seatsRequested++ },
                        enabled = seatsRequested < maxSeats,
                        modifier = Modifier.testTag("booking_seats_plus")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase seats")
                    }
                }
            }
        }

        // Preferred Shift
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Preferred Shift",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                shiftOptions.forEach { shift ->
                    val selected = preferredShift == shift
                    FilterChip(
                        selected = selected,
                        onClick = { preferredShift = shift },
                        label = { Text(shift) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        }

        // Notes
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Special Notes / Landmark (Optional)") },
            placeholder = { Text("e.g., Gate 2 pickup, prefer front seat") },
            minLines = 2,
            maxLines = 3,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("booking_notes_input")
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Submit Button
        Button(
            onClick = {
                val phoneDigits = contactNumber.filter { it.isDigit() }.length
                val isValid = parentName.isNotBlank() &&
                    phoneDigits >= 10 &&
                    pickupLocation.isNotBlank() &&
                    schoolName.isNotBlank()
                if (!isValid) {
                    showErrors = true
                } else {
                    onSubmit(
                        parentName,
                        com.example.ui.util.InputFormatters.formatPkPhone(contactNumber),
                        parentEmail,
                        childName,
                        pickupLocation,
                        schoolName,
                        seatsRequested,
                        preferredShift,
                        notes
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("submit_booking_inquiry_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                text = "Send Booking Inquiry",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun InquirySuccessContent(
    inquiry: BookingInquiryEntity,
    onEmailDriver: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenDashboard: () -> Unit,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(EmeraldContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Inquiry sent",
                tint = Emerald,
                modifier = Modifier.size(36.dp)
            )
        }

        Text(
            text = "Booking Inquiry Sent!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        val invNo = inquiry.invoiceNumber.ifBlank { FairGoPrivacyUtils.invoiceNumber(inquiry.id, inquiry.createdAt) }
        val capCode = inquiry.captainCode.ifBlank { FairGoPrivacyUtils.captainId(inquiry.driverId) }
        val capFirst = FairGoPrivacyUtils.firstNameOnly(inquiry.driverName)
        Text(
            text = "Your privacy-shielded booking [$invNo] is now on $capFirst ($capCode)'s dashboard.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        // Summary box
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = EmeraldContainer.copy(alpha = 0.4f),
            border = BorderStroke(1.dp, Emerald.copy(alpha = 0.25f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SummaryLine("Invoice #", invNo)
                SummaryLine("Captain", "$capFirst ($capCode)")
                SummaryLine("Parent", "${inquiry.parentName} (${DataPrivacyMasker.maskPhone(inquiry.contactNumber)})")
                SummaryLine("Pickup", inquiry.pickupLocation)
                SummaryLine("School / Office", inquiry.schoolName)
                if (inquiry.childName.isNotBlank()) {
                    SummaryLine("Student", inquiry.childName)
                }
                SummaryLine("Request", "${inquiry.seatsRequested} seat(s) • ${inquiry.preferredShift}")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onOpenChat,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("inquiry_success_chat_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepBlue,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("In-App Chat", maxLines = 1)
            }
            OutlinedButton(
                onClick = onEmailDriver,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("inquiry_success_email_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Email Copy", maxLines = 1)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onOpenDashboard,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("view_dashboard_after_booking_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Dashboard, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Dashboard", maxLines = 1)
            }
            Button(
                onClick = onDone,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("inquiry_done_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Done")
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = OnEmeraldContainer.copy(alpha = 0.8f),
            modifier = Modifier.width(96.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = OnEmeraldContainer,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
    }
}
