package com.example.ui.screens

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.LogoSlotConfig
import com.example.data.model.OverlayPosition
import com.example.data.model.StreamDestination
import com.example.data.model.StreamSettings
import com.example.data.model.VideoQualityPreset
import com.example.ui.theme.ControlSurface
import com.example.ui.theme.ElevatedConsole
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.FacebookBlueContainer
import com.example.ui.theme.FloodlightEmerald
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LiveBroadcastRed
import com.example.ui.theme.StreamMonoStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.VoidPitch
import java.io.File

@Composable
fun FacebookSettingsScreen(
    settings: StreamSettings,
    onBackToHome: () -> Unit,
    onSave: (StreamSettings) -> Unit,
    onPickLogo: (slotIndex: Int, uri: Uri) -> Unit,
    onToggleLogoSlot: (slotIndex: Int, enabled: Boolean) -> Unit,
    onRemoveLogoSlot: (slotIndex: Int) -> Unit,
    onToggleAllLogos: () -> Unit,
    onUpdateLogoScale: (Float) -> Unit,
    onToggleLogoBackdrop: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToHome() }

    val context = LocalContext.current
    var destination by remember(settings) { mutableStateOf(settings.destination) }
    var serverUrl by remember(settings) { mutableStateOf(settings.serverUrl) }
    var streamKey by remember(settings) { mutableStateOf(settings.streamKey) }
    var quality by remember(settings) { mutableStateOf(settings.quality) }
    var fps by remember(settings) { mutableIntStateOf(settings.fps) }
    var bitrate by remember(settings) { mutableFloatStateOf(settings.bitrateKbps.toFloat()) }
    var tournamentTitle by remember(settings) { mutableStateOf(settings.tournamentTitle) }
    var channelName by remember(settings) { mutableStateOf(settings.channelName) }
    var showTicker by remember(settings) { mutableStateOf(settings.showTickerOnStream) }
    var overlayPos by remember(settings) { mutableStateOf(settings.overlayPosition) }
    var keyVisible by remember { mutableStateOf(false) }

    var activeLogoSlotForPicker by remember { mutableIntStateOf(0) }
    val logoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickLogo(activeLogoSlotForPicker, uri)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VoidPitch)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header card with Facebook Live Guide
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = FacebookBlueContainer,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, FacebookBlue.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.LiveTv, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    Text(
                        text = "ফেসবুক লাইভ সংযোগ গাইড",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }
                Text(
                    text = "১. Facebook Live Producer খুলুন (আপনার পেজ বা প্রোফাইল থেকে)\n" +
                        "২. \"Streaming Software\" সিলেক্ট করুন\n" +
                        "৩. Server URL ও Stream Key কপি করে নিচে পেস্ট করে সেভ করুন\n" +
                        "৪. এবার 'লাইভ' ট্যাবে গিয়ে সরাসরি ব্রডকাস্ট শুরু করুন!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
                OutlinedButton(
                    onClick = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/live/producer/"))
                            context.startActivity(intent)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Facebook Live Producer খুলুন", color = Color.White)
                }
            }
        }

        // Custom Corner Logos (up to 3 logos on live Facebook frame)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ControlSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, TrophyGold.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "লাইভ ফ্রেম লোগো (৩টি পর্যন্ত)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TrophyGold
                        )
                        Text(
                            text = "দুই পাশের কর্নারে ও নিচে স্পনসর লোগো যুক্ত করুন — ফেসবুক লাইভে সরাসরি দেখাবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = settings.showLogosOnStream,
                        onCheckedChange = { onToggleAllLogos() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = VoidPitch,
                            checkedTrackColor = FloodlightEmerald
                        )
                    )
                }

                LogoSlotEditorRow(
                    slotIndex = 0,
                    title = "লোগো ১ (বাম কর্নার)",
                    config = settings.logoTopLeft,
                    onPick = {
                        activeLogoSlotForPicker = 0
                        logoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onToggle = { onToggleLogoSlot(0, it) },
                    onRemove = { onRemoveLogoSlot(0) }
                )

                LogoSlotEditorRow(
                    slotIndex = 1,
                    title = "লোগো ২ (ডান কর্নার)",
                    config = settings.logoTopRight,
                    onPick = {
                        activeLogoSlotForPicker = 1
                        logoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onToggle = { onToggleLogoSlot(1, it) },
                    onRemove = { onRemoveLogoSlot(1) }
                )

                LogoSlotEditorRow(
                    slotIndex = 2,
                    title = "লোগো ৩ (স্পনসর কর্নার)",
                    config = settings.logoThird,
                    onPick = {
                        activeLogoSlotForPicker = 2
                        logoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onToggle = { onToggleLogoSlot(2, it) },
                    onRemove = { onRemoveLogoSlot(2) }
                )

                Column {
                    Text(
                        text = "লোগোর সাইজ: ${(settings.logoSizeScale * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = FloodlightEmerald
                    )
                    Slider(
                        value = settings.logoSizeScale,
                        onValueChange = { onUpdateLogoScale(it) },
                        valueRange = 0.7f..1.5f,
                        colors = SliderDefaults.colors(
                            thumbColor = TrophyGold,
                            activeTrackColor = TrophyGold
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("লোগোর পেছনে ডার্ক ব্যাকড্রপ বক্স", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Switch(
                        checked = settings.showLogoBackdrop,
                        onCheckedChange = { onToggleLogoBackdrop() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = VoidPitch,
                            checkedTrackColor = FloodlightEmerald
                        )
                    )
                }
            }
        }

        // Destination & RTMP Keys
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ControlSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, HairlineBorder, RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("স্ট্রিমিং প্ল্যাটফর্ম", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StreamDestination.entries.forEach { dest ->
                        FilterChip(
                            selected = destination == dest,
                            onClick = {
                                destination = dest
                                if (dest.defaultServerUrl.isNotBlank()) serverUrl = dest.defaultServerUrl
                            },
                            label = {
                                Text(
                                    when (dest) {
                                        StreamDestination.FACEBOOK -> "Facebook"
                                        StreamDestination.YOUTUBE -> "YouTube"
                                        StreamDestination.CUSTOM -> "Custom"
                                    }
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FacebookBlue,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = serverUrl,
                    onValueChange = { serverUrl = it },
                    label = { Text("Server URL (RTMPS)") },
                    textStyle = StreamMonoStyle.copy(color = TextPrimary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("server_url_input")
                )

                OutlinedTextField(
                    value = streamKey,
                    onValueChange = { streamKey = it },
                    label = { Text("Stream Key") },
                    textStyle = StreamMonoStyle.copy(color = TextPrimary),
                    singleLine = true,
                    visualTransformation = if (keyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { keyVisible = !keyVisible }) {
                            Icon(
                                imageVector = if (keyVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (keyVisible) "লুকান" else "দেখান",
                                tint = TextSecondary
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("stream_key_input")
                )
            }
        }

        // Video Quality & Encoding
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ControlSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, HairlineBorder, RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("ভিডিও কোয়ালিটি ও বিটরেট", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VideoQualityPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = quality == preset,
                            onClick = {
                                quality = preset
                                bitrate = preset.defaultBitrateKbps.toFloat()
                            },
                            label = { Text("${preset.height}p") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FloodlightEmerald,
                                selectedLabelColor = VoidPitch
                            ),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(24, 30).forEach { f ->
                        FilterChip(
                            selected = fps == f,
                            onClick = { fps = f },
                            label = { Text("$f FPS") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FloodlightEmerald,
                                selectedLabelColor = VoidPitch
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "ভিডিও বিটরেট: ${bitrate.toInt()} kbps",
                        style = MaterialTheme.typography.labelLarge,
                        color = FloodlightEmerald
                    )
                    Slider(
                        value = bitrate,
                        onValueChange = { bitrate = it },
                        valueRange = 1000f..5000f,
                        colors = SliderDefaults.colors(
                            thumbColor = FloodlightEmerald,
                            activeTrackColor = FloodlightEmerald
                        )
                    )
                }
            }
        }

        // Broadcast Overlay Branding
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ControlSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, HairlineBorder, RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("স্কোরবোর্ড ব্র্যান্ডিং", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                OutlinedTextField(
                    value = channelName,
                    onValueChange = { channelName = it },
                    label = { Text("চ্যানেল / পেজের নাম (ওয়াটারমার্ক)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tournamentTitle,
                    onValueChange = { tournamentTitle = it },
                    label = { Text("টুর্নামেন্টের নাম (টিকার)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("লাইভ টিকার দেখান", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                    Switch(
                        checked = showTicker,
                        onCheckedChange = { showTicker = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = VoidPitch, checkedTrackColor = FloodlightEmerald)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OverlayPosition.entries.forEach { pos ->
                        FilterChip(
                            selected = overlayPos == pos,
                            onClick = { overlayPos = pos },
                            label = { Text("ওভারলে: ${pos.labelBn}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FloodlightEmerald,
                                selectedLabelColor = VoidPitch
                            ),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        )
                    }
                }
            }
        }

        Button(
            onClick = {
                onSave(
                    settings.copy(
                        destination = destination,
                        serverUrl = serverUrl,
                        streamKey = streamKey,
                        quality = quality,
                        fps = fps,
                        bitrateKbps = bitrate.toInt(),
                        tournamentTitle = tournamentTitle,
                        channelName = channelName,
                        showTickerOnStream = showTicker,
                        overlayPosition = overlayPos
                    )
                )
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = FloodlightEmerald,
                contentColor = VoidPitch
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .testTag("save_stream_settings_button")
        ) {
            Icon(Icons.Filled.Save, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("সেটিংস সংরক্ষণ করুন", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun LogoSlotEditorRow(
    slotIndex: Int,
    title: String,
    config: LogoSlotConfig,
    onPick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onRemove: () -> Unit
) {
    val thumbBitmap = remember(config.filePath) {
        if (config.filePath.isNotBlank() && File(config.filePath).exists()) {
            runCatching { BitmapFactory.decodeFile(config.filePath) }.getOrNull()
        } else null
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ElevatedConsole,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, HairlineBorder, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(VoidPitch)
                    .border(1.dp, HairlineBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (thumbBitmap != null) {
                    Image(
                        bitmap = thumbBitmap.asImageBitmap(),
                        contentDescription = title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(4.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Image,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                Text(
                    text = if (config.hasLogo) (if (config.enabled) "ফ্রেমে চালু" else "বন্ধ করা আছে") else "কোনো লোগো নেই",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (config.hasLogo && config.enabled) FloodlightEmerald else TextSecondary
                )
            }

            IconButton(
                onClick = onPick,
                modifier = Modifier.testTag("pick_logo_${slotIndex}_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.AddPhotoAlternate,
                    contentDescription = "$title লোগো নির্বাচন করুন",
                    tint = TrophyGold
                )
            }

            if (config.hasLogo) {
                Switch(
                    checked = config.enabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = VoidPitch,
                        checkedTrackColor = FloodlightEmerald
                    )
                )
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "$title মুছে ফেলুন",
                        tint = LiveBroadcastRed
                    )
                }
            }
        }
    }
}
