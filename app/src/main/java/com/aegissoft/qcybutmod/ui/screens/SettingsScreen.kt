package com.aegissoft.qcybutmod.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.widget.Toast
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.aegissoft.qcybutmod.BuildConfig
import com.aegissoft.qcybutmod.core.audio.AegisVoiceAssistant
import com.aegissoft.qcybutmod.core.audio.FemaleVoiceInstaller
import com.aegissoft.qcybutmod.core.audio.VoiceSettings
import com.aegissoft.qcybutmod.core.audio.VoiceSource
import com.aegissoft.qcybutmod.core.bluetooth.BleConnectionManager
import com.aegissoft.qcybutmod.core.models.CaseEstimate
import com.aegissoft.qcybutmod.core.models.ProductDatabase
import com.aegissoft.qcybutmod.core.models.caseText
import com.aegissoft.qcybutmod.core.net.PanelRepository
import com.aegissoft.qcybutmod.core.utils.CrashReporter
import com.aegissoft.qcybutmod.core.utils.AegisLogger
import com.aegissoft.qcybutmod.ui.components.AegisCard
import com.aegissoft.qcybutmod.ui.theme.*

@Composable
fun SettingsScreen(
    bleManager: BleConnectionManager,
    currentTheme: AppThemeColor,
    onThemeSelected: (AppThemeColor) -> Unit,
    onBack: () -> Unit
) {
    val state by bleManager.deviceState.collectAsState()
    val actionHistory by bleManager.actionHistory.collectAsState()
    val panelStatus by PanelRepository.status.collectAsState()
    val theme = LocalAppThemeColor.current
    val haptic = LocalHapticFeedback.current

    var showRenameDialog by remember { mutableStateOf(false) }
    var renameInput by remember(state.modelName) { mutableStateOf(state.modelName) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showUnpairDialog by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    // Hoisted: the Prompt Tone card (separate LazyColumn item) also gates its slider on this.
    var voiceSource by remember { mutableStateOf(VoiceSettings.getVoiceSource(context)) }
    var modelMenuExpanded by remember { mutableStateOf(false) }
    val applyForcedModel: (Int?) -> Unit = { id ->
        bleManager.applyForcedModel(id)
        modelMenuExpanded = false
        Toast.makeText(
            context,
            if (id == null) "Automatic model detection" else "Model: ${ProductDatabase.getProduct(id).title}",
            Toast.LENGTH_SHORT
        ).show()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(OledBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurfaceVariant)
                        .size(42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = theme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Settings & Customization",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Appearance, headset sounds and device management",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Theme Palettes Picker (including Dynamic Material You)
        item {
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = theme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "aegis Surface & Material You Theme",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Text(
                    text = "aegis colours on OLED black, or a Material You theme that matches your wallpaper",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                var themeMenuExpanded by remember { mutableStateOf(false) }

                // Active Theme Card with Dropdown Trigger
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DarkSurfaceVariant,
                        border = BorderStroke(1.dp, theme.primary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                themeMenuExpanded = !themeMenuExpanded
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(theme.primary)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentTheme.title,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Tap to change the theme",
                                    color = TextTertiary,
                                    fontSize = 11.sp
                                )
                            }
                            Icon(
                                imageVector = if (themeMenuExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Open Menu",
                                tint = theme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = themeMenuExpanded,
                        onDismissRequest = { themeMenuExpanded = false },
                        modifier = Modifier
                            .background(DarkSurfaceVariant)
                            .border(BorderStroke(1.dp, Color(0xFF282830)), RoundedCornerShape(8.dp))
                    ) {
                        AppThemeColor.values().forEach { themeOption ->
                            val isSelected = currentTheme == themeOption
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(themeOption.primary)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = themeOption.title,
                                            color = if (isSelected) themeOption.primary else TextPrimary,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 13.sp
                                        )
                                    }
                                },
                                trailingIcon = {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = themeOption.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                },
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onThemeSelected(themeOption)
                                    themeMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Quick-Select Horizontal Color Dot Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppThemeColor.values().forEach { themeOption ->
                        val isSelected = currentTheme == themeOption
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) themeOption.primary.copy(alpha = 0.18f) else Color.Transparent)
                                .border(
                                    BorderStroke(
                                        if (isSelected) 1.5.dp else 0.dp,
                                        if (isSelected) themeOption.primary else Color.Transparent
                                    ),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onThemeSelected(themeOption)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(themeOption.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = if (themeOption == AppThemeColor.AMBER || themeOption == AppThemeColor.CYAN) Color.Black else Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Seslendirme ve Anons Kaynağı (Voice Announcement & Source)
        item {
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                val voiceAssistant = remember { AegisVoiceAssistant.getInstance(context) }
                var ttsRate by remember { mutableStateOf(VoiceSettings.getTtsRate(context)) }
                var ttsVolume by remember { mutableStateOf(VoiceSettings.getTtsVolume(context)) }
                var gender by remember { mutableStateOf(VoiceSettings.getVoiceGender(context)) }
                // TTS ayarlarından (ses paketi indirme) dönüşte sorguyu tazelemek için:
                var resumeTick by remember { mutableStateOf(0) }
                val lifecycleOwner = remember(context) {
                    var c: android.content.Context? = context
                    while (c is android.content.ContextWrapper && c !is android.app.Activity) c = c.baseContext
                    c as? androidx.lifecycle.LifecycleOwner
                }
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) resumeTick++
                    }
                    lifecycleOwner?.lifecycle?.addObserver(observer)
                    onDispose { lifecycleOwner?.lifecycle?.removeObserver(observer) }
                }
                // Her recomposition'da taze sorgulanır (async TTS init + dönüş + cinsiyet değişimi)
                val femaleVoiceReady = remember(resumeTick) { voiceAssistant.hasFemaleEnglishVoice() }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = null,
                            tint = theme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Voice Prompt Source",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Which voice announces mode changes and alerts",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 3 Source Options — one shared container, selected row highlighted
                    // (per-row borders made the outline look broken)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = DarkSurfaceVariant,
                        border = BorderStroke(1.dp, DarkBorder)
                    ) {
                        Column {
                            VoiceSource.entries.forEach { src ->
                                val isSelected = voiceSource == src
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) theme.primary.copy(alpha = 0.10f)
                                            else Color.Transparent
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            voiceSource = src
                                            bleManager.applyVoiceSource(src)
                                            if (src == VoiceSource.AEGIS_TR) {
                                                voiceAssistant.speak("aegis English voice prompts are on")
                                            }
                                        }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = src.title,
                                            color = if (isSelected) theme.primary else TextPrimary,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = src.subtitle,
                                            color = TextSecondary,
                                            fontSize = 10.5.sp
                                        )
                                    }
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = null,
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = theme.primary,
                                            unselectedColor = DarkBorder
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Extra TTS Controls when aegis TR is active
                    if (voiceSource == VoiceSource.AEGIS_TR) {
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = DarkBorder, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Speech Rate
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Speech Rate",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "%.2fx".format(ttsRate),
                                color = theme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Slider(
                            value = ttsRate,
                            onValueChange = {
                                ttsRate = it
                                VoiceSettings.setTtsRate(context, it)
                                voiceAssistant.applySpeechSettings()
                            },
                            valueRange = 0.8f..1.5f,
                            steps = 6,
                            colors = SliderDefaults.colors(thumbColor = theme.primary, activeTrackColor = theme.primary)
                        )

                        // Speech Volume
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Volume",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${(ttsVolume * 100).toInt()}%",
                                color = theme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Slider(
                            value = ttsVolume,
                            onValueChange = {
                                ttsVolume = it
                                VoiceSettings.setTtsVolume(context, it)
                            },
                            valueRange = 0.2f..1.0f,
                            steps = 7,
                            colors = SliderDefaults.colors(thumbColor = theme.primary, activeTrackColor = theme.primary)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Voice Gender
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Voice Type",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = gender == "female",
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        gender = "female"
                                        VoiceSettings.setVoiceGender(context, "female")
                                        voiceAssistant.applySpeechSettings()
                                        voiceAssistant.testSpeech()
                                    },
                                    label = { Text("Female", fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Color.Transparent,
                                        selectedContainerColor = theme.primary.copy(alpha = 0.10f)
                                    ),
                                    border = BorderStroke(1.dp, DarkBorder)
                                )
                                FilterChip(
                                    selected = gender == "male",
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        gender = "male"
                                        VoiceSettings.setVoiceGender(context, "male")
                                        voiceAssistant.applySpeechSettings()
                                        voiceAssistant.testSpeech()
                                    },
                                    label = { Text("Male", fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Color.Transparent,
                                        selectedContainerColor = theme.primary.copy(alpha = 0.10f)
                                    ),
                                    border = BorderStroke(1.dp, DarkBorder)
                                )
                            }
                        }

                        if (!femaleVoiceReady) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DarkSurfaceVariant,
                                border = BorderStroke(1.dp, DarkBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.RecordVoiceOver,
                                            contentDescription = null,
                                            tint = WarningAmber,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "English female voice not installed",
                                            color = TextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    FemaleVoiceInstaller.guidance.forEach { line ->
                                        Text(
                                            text = "• $line",
                                            color = TextTertiary,
                                            fontSize = 10.sp,
                                            lineHeight = 14.sp
                                        )
                                    }
                                    if (gender == "female") {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Until then, a higher pitch (1.35×) simulates a female voice.",
                                            color = WarningAmber,
                                            fontSize = 10.sp,
                                            lineHeight = 14.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val ok = runCatching {
                                                FemaleVoiceInstaller.open(context)
                                            }.getOrDefault(false)
                                            if (!ok) {
                                                Toast.makeText(
                                                    context,
                                                    "Couldn't open the voice pack screen — Google TTS isn't installed.",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = theme.primary.copy(alpha = 0.15f)
                                        ),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Download,
                                            contentDescription = null,
                                            tint = theme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Download voice pack",
                                            color = theme.primary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "English female voice ready",
                                    color = SuccessGreen,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                voiceAssistant.testSpeech("aegis English voice assistant is ready and working")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = theme.primary.copy(alpha = 0.15f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = theme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Test Voice",
                                color = theme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Case battery reminder
        item {
            var reminderOn by remember { mutableStateOf(bleManager.caseReminder.isEnabled) }
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Case Charge Reminder",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Notifies you when the case is probably below ${CaseEstimate.REMIND_AT}%. Tap Case is full on the home screen each time you fully charge it.",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = reminderOn,
                        onCheckedChange = { enabled ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            bleManager.caseReminder.isEnabled = enabled
                            reminderOn = enabled
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OledBlack,
                            checkedTrackColor = theme.primary
                        )
                    )
                }
            }
        }

        // Prompt Tone Volume
        item {
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = theme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Headset Beep Volume",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Text(
                        // Firmware tone level is meaningless while the firmware voice is muted
                        text = if (voiceSource == VoiceSource.FIRMWARE_EN) "${state.promptVolume}/15" else "Off",
                        color = theme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = state.promptVolume.toFloat(),
                    onValueChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        bleManager.setPromptVolume(it.toInt())
                    },
                    enabled = voiceSource == VoiceSource.FIRMWARE_EN,
                    valueRange = 0f..15f,
                    steps = 14,
                    colors = SliderDefaults.colors(thumbColor = theme.primary, activeTrackColor = theme.primary)
                )
                if (voiceSource != VoiceSource.FIRMWARE_EN) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "The headset's own voice is muted; this only works with the \"Headset (built-in English)\" source.",
                        color = TextTertiary,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // Channel Balance Slider
        item {
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = theme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Channel Balance (Left / Right)",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    val balText = when {
                        state.channelBalance == 10 -> "Centre"
                        state.channelBalance < 10 -> "Left ${(10 - state.channelBalance) * 10}%"
                        else -> "Right ${(state.channelBalance - 10) * 10}%"
                    }
                    Text(
                        text = balText,
                        color = theme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = state.channelBalance.toFloat(),
                    onValueChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        bleManager.setChannelBalance(it.toInt())
                    },
                    valueRange = 0f..20f,
                    steps = 19,
                    colors = SliderDefaults.colors(thumbColor = theme.primary, activeTrackColor = theme.primary)
                )
            }
        }

        // Device Management & Hardware Technical Specs
        item {
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Device Management & Hardware Info",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Visible Current Device Name Card + Explicit "Adlandır" Button
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurfaceVariant,
                    border = BorderStroke(1.dp, theme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Current Device Name",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = state.modelName.ifEmpty { "QCY MeloBuds Pro" },
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                renameInput = state.modelName
                                showRenameDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = theme.primary),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = OledBlack,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Rename",
                                color = OledBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Manuel model seçimi: otomatik algılama / genel QCY / ürün listesi
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Headset Model",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            val effectiveVid = ProductDatabase.forcedVendorId ?: state.vendorId
                            val effectiveProduct = ProductDatabase.getProduct(effectiveVid)
                            Text(
                                text = effectiveProduct.title,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            if (effectiveProduct.title.startsWith("QCY Device (0x")) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Model not recognised — using generic features (unverified)",
                                    color = WarningAmber,
                                    fontSize = 10.sp
                                )
                            } else if (ProductDatabase.forcedVendorId != null) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Manual selection active (choose Automatic to go back to detection)",
                                    color = TextTertiary,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box {
                            Button(
                                onClick = { modelMenuExpanded = true },
                                colors = ButtonDefaults.buttonColors(containerColor = theme.primary),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(
                                    text = "Change",
                                    color = OledBlack,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            DropdownMenu(
                                expanded = modelMenuExpanded,
                                onDismissRequest = { modelMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Automatic (detected)", fontSize = 13.sp) },
                                    onClick = { applyForcedModel(null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Generic QCY Device", fontSize = 13.sp) },
                                    onClick = { applyForcedModel(0) }
                                )
                                ProductDatabase.getAllProducts()
                                    .sortedBy { it.title }
                                    .forEach { p ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = p.title + if (p.subTitle.isNotEmpty()) " • ${p.subTitle}" else "",
                                                    fontSize = 13.sp,
                                                    maxLines = 1,
                                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                )
                                            },
                                            onClick = { applyForcedModel(p.vendorId) }
                                        )
                                    }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Technical Info Grid
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurfaceVariant)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val classicMac = state.classicMac.ifEmpty { state.bleAddress.ifEmpty { "--" } }
                    // Show BLE GATT MAC only when it is a DISTINCT address; after a failed
                    // direct-LE attempt bleAddress falls back to classicMac and would duplicate the row.
                    val bleMac = state.bleAddress
                        .takeIf { it.isNotEmpty() && !it.equals(state.classicMac, ignoreCase = true) }
                        ?: "--"
                    val fw = state.firmwareVersion.ifEmpty { "--" }
                    val vendorHex = "0x${state.vendorId.toString(16).uppercase()} (${state.vendorId})"
                    val rssiStr = if (state.isConnected && state.rssi in -104..-11) {
                        val pct = (((state.rssi + 95) * 100f) / 70f).toInt().coerceIn(1, 100)
                        "${state.rssi} dBm ($pct%)"
                    } else "-- (Not Connected)"

                    val c = state.caseText(System.currentTimeMillis())
                    val battStr = if (state.isConnected) {
                        val l = if (state.battery.leftLevel in 0..100) "${state.battery.leftLevel}%" else "--"
                        val r = if (state.battery.rightLevel in 0..100) "${state.battery.rightLevel}%" else "--"
                        "L: $l  |  R: $r  |  Case: $c"
                    } else "L: --  |  R: --  |  Case: $c"

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Classic BT MAC (BR/EDR)", color = TextSecondary, fontSize = 12.sp)
                        Text(text = classicMac, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "BLE GATT MAC", color = TextSecondary, fontSize = 12.sp)
                        Text(text = bleMac, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Vendor ID / Chip", color = TextSecondary, fontSize = 12.sp)
                        Text(text = "$vendorHex • WQ7033", color = theme.primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Firmware Version", color = TextSecondary, fontSize = 12.sp)
                        Text(text = fw, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Live Battery Levels", color = TextSecondary, fontSize = 12.sp)
                        Text(text = battStr, color = if (state.isConnected) SuccessGreen else TextTertiary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (state.battery.systemLevel in 1..100) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "System (HFP)", color = TextSecondary, fontSize = 12.sp)
                            Text(text = "${state.battery.systemLevel}%", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Signal Strength (RSSI)", color = TextSecondary, fontSize = 12.sp)
                        Text(text = rssiStr, color = if (state.isConnected) theme.primary else DangerRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Protocol Status", color = TextSecondary, fontSize = 12.sp)
                        Text(
                            text = if (state.isConnected) "Connected (BLE GATT + A2DP)" else "Disconnected",
                            color = if (state.isConnected) SuccessGreen else TextTertiary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Actions: Disconnect/Reconnect & Unpair (Row 1), Factory Reset (Row 2)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Disconnect / Reconnect Button
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (state.isConnected) {
                                    bleManager.disconnect()
                                } else {
                                    bleManager.reconnectSelectedDevice()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.isConnected) DarkSurfaceVariant else theme.primary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (state.isConnected) Icons.Rounded.LinkOff else Icons.Rounded.BluetoothConnected,
                                contentDescription = null,
                                tint = if (state.isConnected) TextPrimary else OledBlack,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (state.isConnected) "Disconnect" else "Reconnect",
                                color = if (state.isConnected) TextPrimary else OledBlack,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        // Unpair Button
                        Button(
                            onClick = { showUnpairDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = WarningAmber,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Remove Pairing",
                                color = WarningAmber,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // Reset Button (Full width)
                    Button(
                        onClick = { showResetDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = DangerRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Factory Reset",
                            color = DangerRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Panel JSON durum satırı (firmware delta takibi — Task 11)
        item {
            val panelStatusText = when (val s = panelStatus) {
                is PanelRepository.Status.Idle -> "—"
                is PanelRepository.Status.Fetching -> "Refreshing..."
                is PanelRepository.Status.Ok -> s.file
                is PanelRepository.Status.Error -> "Error: ${s.message}"
            }
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Panel JSON: ${if (state.vendorId == 0) "--" else state.vendorId} • ${state.firmwareVersion.ifEmpty { "--" }} • $panelStatusText",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        // Log Yönetimi (Forensic Debug Logs)
        item {
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Terminal,
                        contentDescription = null,
                        tint = theme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Diagnostic Logs",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "The qcy_debug.log file and live device records",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val logContent = AegisLogger.getLogText()
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "QCYbutMOD Diagnostic Log")
                                putExtra(Intent.EXTRA_TEXT, logContent)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Log"))
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = theme.primary.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            tint = theme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Share Log",
                            color = theme.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Button(
                        onClick = {
                            AegisLogger.clear()
                            Toast.makeText(context, "Logs cleared", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkBorder),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Clear",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Son Hareketler (Action Memory)
        item {
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = theme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Recent Actions",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Your latest headset actions (newest first)",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(
                        onClick = {
                            bleManager.clearActionHistory()
                            Toast.makeText(context, "Action history cleared", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear history",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (actionHistory.isEmpty()) {
                    Text(
                        text = "No actions yet.",
                        color = TextTertiary,
                        fontSize = 12.sp
                    )
                } else {
                    actionHistory.take(8).forEach { entry ->
                        val timeText = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date(entry.attemptedAt))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = timeText,
                                color = TextTertiary,
                                fontSize = 11.sp,
                                modifier = Modifier.width(38.dp)
                            )
                            Icon(
                                imageVector = if (entry.success) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = if (entry.success) "Succeeded" else "Failed",
                                tint = if (entry.success) SuccessGreen else DangerRed,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.feature,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                Text(
                                    text = entry.targetDevice,
                                    color = TextTertiary,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                if (entry.detail.isNotBlank()) {
                                    Text(
                                        text = entry.detail,
                                        color = TextTertiary,
                                        fontSize = 10.sp,
                                        maxLines = 2,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    if (actionHistory.size > 8) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "+${actionHistory.size - 8} more",
                            color = TextTertiary,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(start = 46.dp)
                        )
                    }
                }
            }
        }

        // About & aegisSoft Signature
        item {
            AegisCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = DarkSurfaceVariant
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = theme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "QCYbutMOD v${BuildConfig.VERSION_NAME}",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Developer: mrSpy / aegisSoft (aegissoft.com.tr) • Unofficial English edition",
                    color = theme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Local-first, with no ads. Checks QCY's server for control-panel data by model and firmware version.",
                    color = TextTertiary,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "This APK is debug-signed. To update it, you may need to uninstall the current version first.",
                    color = TextTertiary,
                    fontSize = 10.sp
                )
                if (CrashReporter.lastCrashFile(context) != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            CrashReporter.shareIntent(context)?.let {
                                context.startActivity(Intent.createChooser(it, "Share crash report"))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, WarningAmber),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WarningAmber)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BugReport,
                            contentDescription = null,
                            tint = WarningAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Share crash report",
                            color = WarningAmber,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    // Rename Dialog
    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text(text = "Rename Headset", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    label = { Text("New Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = theme.primary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        bleManager.renameDevice(renameInput.trim())
                        showRenameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.primary)
                ) {
                    Text(text = "Save", color = OledBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text(text = "Cancel", color = TextSecondary)
                }
            },
            containerColor = DarkSurface
        )
    }

    // Reset Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(text = "Factory Reset", color = DangerRed) },
            text = {
                Text(
                    text = "This erases all settings and pairings stored on the headset and restarts it. Are you sure?",
                    color = TextPrimary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        bleManager.factoryReset()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text(text = "Yes, Reset", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(text = "Cancel", color = TextSecondary)
                }
            },
            containerColor = DarkSurface
        )
    }

    // Unpair Dialog
    if (showUnpairDialog) {
        AlertDialog(
            onDismissRequest = { showUnpairDialog = false },
            title = { Text(text = "Remove Device Pairing", color = WarningAmber) },
            text = {
                Text(
                    text = "This removes the headset's Bluetooth pairing from your phone and disconnects it. Continue?",
                    color = TextPrimary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val targetAddr = state.classicMac.ifEmpty { state.bleAddress }
                        bleManager.unpairDevice(targetAddr)
                        showUnpairDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarningAmber)
                ) {
                    Text(text = "Yes, Remove Pairing", color = OledBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnpairDialog = false }) {
                    Text(text = "Cancel", color = TextSecondary)
                }
            },
            containerColor = DarkSurface
        )
    }
}
