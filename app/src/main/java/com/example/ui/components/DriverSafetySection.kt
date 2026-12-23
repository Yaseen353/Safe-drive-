package com.example.ui.components

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoDelete
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.AppLanguage
import com.example.data.UserPrefsState
import com.example.data.local.ChildSafetyLogEntity
import com.example.data.local.DriverEntity
import com.example.ui.LocalAppStrings
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.util.ContactActions
import com.example.ui.util.DailyReminderScheduler
import com.example.ui.util.VerificationMediaStorage
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun DailyReminderCard(
    userPrefs: UserPrefsState,
    onSaveReminderSettings: (
        enabled: Boolean,
        pickHour: Int,
        pickMinute: Int,
        dropHour: Int,
        dropMinute: Int
    ) -> Unit,
    onTestReminder: (phase: String, timeLabel: String) -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val pickText = DailyReminderScheduler.formatTime(userPrefs.pickHour, userPrefs.pickMinute)
    val dropText = DailyReminderScheduler.formatTime(userPrefs.dropHour, userPrefs.dropMinute)

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSaveReminderSettings(
                true,
                userPrefs.pickHour,
                userPrefs.pickMinute,
                userPrefs.dropHour,
                userPrefs.dropMinute
            )
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_reminder_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (userPrefs.reminderEnabled) 1.5.dp else 1.dp,
            color = if (userPrefs.reminderEnabled) Emerald.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (userPrefs.reminderEnabled) EmeraldContainer else MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Alarm,
                                contentDescription = null,
                                tint = if (userPrefs.reminderEnabled) Emerald else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Column {
                        Text(
                            text = s.dailyReminderTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (userPrefs.reminderEnabled) "Active: $pickText & $dropText" else "Tap times below & enable alarm",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = userPrefs.reminderEnabled,
                    onCheckedChange = { wantEnable ->
                        if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (!granted) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                return@Switch
                            }
                        }
                        onSaveReminderSettings(
                            wantEnable,
                            userPrefs.pickHour,
                            userPrefs.pickMinute,
                            userPrefs.dropHour,
                            userPrefs.dropMinute
                        )
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Emerald
                    ),
                    modifier = Modifier.testTag("daily_reminder_switch")
                )
            }

            // Wait-at-time notice
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmeraldContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, Emerald.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = s.reminderWaitHint,
                    modifier = Modifier.padding(10.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = OnEmeraldContainer
                )
            }

            // Pick Time & Drop Time Pickers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                onSaveReminderSettings(
                                    userPrefs.reminderEnabled,
                                    hour,
                                    minute,
                                    userPrefs.dropHour,
                                    userPrefs.dropMinute
                                )
                            },
                            userPrefs.pickHour,
                            userPrefs.pickMinute,
                            false
                        ).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("pick_time_button")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(s.pickTimeLabel, style = MaterialTheme.typography.labelSmall)
                        Text(pickText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                onSaveReminderSettings(
                                    userPrefs.reminderEnabled,
                                    userPrefs.pickHour,
                                    userPrefs.pickMinute,
                                    hour,
                                    minute
                                )
                            },
                            userPrefs.dropHour,
                            userPrefs.dropMinute,
                            false
                        ).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("drop_time_button")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(s.dropTimeLabel, style = MaterialTheme.typography.labelSmall)
                        Text(dropText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Test notification button
            OutlinedButton(
                onClick = { onTestReminder("PICK", pickText) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("test_reminder_button")
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("${s.testReminderNow} ($pickText)", maxLines = 1)
            }
        }
    }
}

@Composable
fun DailyChildCountCard(
    drivers: List<DriverEntity>,
    userPrefs: UserPrefsState,
    onSubmitLog: (
        driver: DriverEntity,
        phase: String,
        timeLabel: String,
        expectedCount: Int,
        countedChildren: Int,
        photoPath: String,
        note: String
    ) -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    if (drivers.isEmpty()) return

    var selectedDriverId by remember(drivers) { mutableStateOf(drivers.first().id) }
    val selectedDriver = drivers.find { it.id == selectedDriverId } ?: drivers.first()
    var phase by remember { mutableStateOf("PICK") }
    var expectedCount by remember { mutableIntStateOf(6) }
    var countedChildren by remember { mutableIntStateOf(6) }
    var note by remember { mutableStateOf("") }
    var photoPath by remember { mutableStateOf("") }
    var isSavingPhoto by remember { mutableStateOf(false) }

    val timeLabel = if (phase == "PICK") {
        DailyReminderScheduler.formatTime(userPrefs.pickHour, userPrefs.pickMinute)
    } else {
        DailyReminderScheduler.formatTime(userPrefs.dropHour, userPrefs.dropMinute)
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isSavingPhoto = true
                val saved = VerificationMediaStorage.savePickedImage(context, uri, "safety_rollcall")
                if (saved != null) {
                    VerificationMediaStorage.deleteFileIfExists(photoPath)
                    photoPath = saved
                }
                isSavingPhoto = false
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("child_safety_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Column {
                    Text(s.childSafetyTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(s.childSafetySub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Choose Driver / Van
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                drivers.take(8).forEach { driver ->
                    val selected = driver.id == selectedDriver.id
                    FilterChip(
                        selected = selected,
                        onClick = { selectedDriverId = driver.id },
                        label = { Text(driver.fullName, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Pick Time vs Drop Time toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = phase == "PICK",
                    onClick = { phase = "PICK" },
                    label = { Text("${s.phasePick} (${DailyReminderScheduler.formatTime(userPrefs.pickHour, userPrefs.pickMinute)})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldContainer,
                        selectedLabelColor = OnEmeraldContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("safety_phase_pick")
                )
                FilterChip(
                    selected = phase == "DROP",
                    onClick = { phase = "DROP" },
                    label = { Text("${s.phaseDrop} (${DailyReminderScheduler.formatTime(userPrefs.dropHour, userPrefs.dropMinute)})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("safety_phase_drop")
                )
            }

            // Steppers for Expected vs Counted Children
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CountStepperBox(
                    label = s.expectedChildren,
                    value = expectedCount,
                    onMinus = { if (expectedCount > 1) expectedCount-- },
                    onPlus = { if (expectedCount < 30) expectedCount++ },
                    tagPrefix = "expected_count",
                    modifier = Modifier.weight(1f)
                )
                CountStepperBox(
                    label = s.countedChildren,
                    value = countedChildren,
                    onMinus = { if (countedChildren > 0) countedChildren-- },
                    onPlus = { if (countedChildren < 30) countedChildren++ },
                    accent = countedChildren == expectedCount,
                    tagPrefix = "counted_safe",
                    modifier = Modifier.weight(1f)
                )
            }

            // Mismatch Warning
            if (countedChildren != expectedCount) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AmberContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (userPrefs.language == AppLanguage.URDU) {
                            "توجہ: $expectedCount میں سے $countedChildren بچوں کی گنتی ہوئی ہے — روانہ ہونے سے پہلے دوبارہ چیک کریں۔"
                        } else {
                            "Check carefully: $countedChildren of $expectedCount children counted. Confirm missing child before departing."
                        },
                        modifier = Modifier.padding(10.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = AmberWarning
                    )
                }
            }

            // Safety Photo Preview + Picker Button
            if (photoPath.isNotBlank() && File(photoPath).exists()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = File(photoPath),
                        contentDescription = "Safety roll-call photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    IconButton(
                        onClick = {
                            VerificationMediaStorage.deleteFileIfExists(photoPath)
                            photoPath = ""
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(50), color = Color.Black.copy(alpha = 0.6f)) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove photo",
                                tint = Color.White,
                                modifier = Modifier.padding(6.dp)
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = !isSavingPhoto,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("attach_safety_photo_button")
            ) {
                Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (photoPath.isBlank()) s.attachSafetyPhoto else "Change Safety Photo")
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note for Parents (Optional)") },
                placeholder = { Text("e.g., All children seated safely inside van") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("safety_note_input")
            )

            Button(
                onClick = {
                    onSubmitLog(selectedDriver, phase, timeLabel, expectedCount, countedChildren, photoPath, note)
                    note = ""
                    photoPath = ""
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_safety_log_button")
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(s.logAndSendParents, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun CountStepperBox(
    label: String,
    value: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    tagPrefix: String,
    accent: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (accent) EmeraldContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, if (accent) Emerald.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMinus, modifier = Modifier.testTag("${tagPrefix}_minus")) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease")
                }
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onPlus, modifier = Modifier.testTag("${tagPrefix}_plus")) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase")
                }
            }
        }
    }
}

@Composable
fun MonthlyArchiveCard(
    userPrefs: UserPrefsState,
    messageCount: Int,
    safetyLogCount: Int,
    onParentEmailChange: (String) -> Unit,
    onDriverEmailChange: (String) -> Unit,
    onExportPdfNow: () -> Unit,
    onRunCleanupNow: () -> Unit
) {
    val s = LocalAppStrings.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("monthly_archive_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmberContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.AutoDelete, contentDescription = null, tint = AmberWarning)
                    }
                }
                Column {
                    Text(s.archiveTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "$messageCount chat messages • $safetyLogCount safety logs stored",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = s.archiveSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = userPrefs.parentArchiveEmail,
                onValueChange = onParentEmailChange,
                label = { Text(s.parentEmailArchive) },
                leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("archive_parent_email_input")
            )

            OutlinedTextField(
                value = userPrefs.driverArchiveEmail,
                onValueChange = onDriverEmailChange,
                label = { Text(s.driverEmailArchive) },
                leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("archive_driver_email_input")
            )

            if (userPrefs.lastArchiveSummary.isNotBlank()) {
                Text(
                    text = "Last archive: ${userPrefs.lastArchiveSummary}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Emerald,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onExportPdfNow,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepBlue, contentColor = Color.White),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(48.dp)
                        .testTag("archive_export_pdf_button")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.exportPdfEmail, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onRunCleanupNow,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(48.dp)
                        .testTag("archive_cleanup_button")
                ) {
                    Text(s.runCleanupNow, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
fun SafetyLogHistoryCard(log: ChildSafetyLogEntity) {
    val file = remember(log.photoPath) {
        if (log.photoPath.isNotBlank()) File(log.photoPath).takeIf { it.exists() } else null
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (file != null) {
                AsyncImage(
                    model = file,
                    contentDescription = "Safety log photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldContainer,
                    modifier = Modifier.size(60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Emerald)
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${log.driverName} • ${log.phase} @ ${log.timeLabel}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Safe Count: ${log.countedChildren}/${log.expectedCount} children • ${ContactActions.formatRelativeTime(log.createdAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (log.countedChildren == log.expectedCount) Emerald else AmberWarning,
                    fontWeight = FontWeight.SemiBold
                )
                if (log.note.isNotBlank()) {
                    Text(
                        text = log.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
