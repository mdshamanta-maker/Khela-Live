package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.ActiveMatch
import com.example.data.model.BroadcastAlert
import com.example.data.model.ReplayState
import com.example.data.model.SportType
import com.example.data.model.StreamConnectionState
import com.example.data.model.StreamSettings
import com.example.streaming.LiveStreamController
import com.example.ui.components.BroadcastAlertOverlay
import com.example.ui.components.LivePulsingBadge
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.ControlSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedConsole
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.FloodlightEmerald
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LiveBroadcastRed
import com.example.ui.theme.StreamMonoStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.VoidPitch
import com.example.ui.viewmodel.StreamRuntimeState
import com.pedro.library.view.OpenGlView
import kotlinx.coroutines.delay

@Composable
fun LiveStudioScreen(
    activeMatch: ActiveMatch?,
    streamSettings: StreamSettings,
    streamRuntime: StreamRuntimeState,
    replayState: ReplayState,
    overlayBitmap: Bitmap?,
    activeAlert: BroadcastAlert?,
    onBackToHome: () -> Unit,
    onOpenFacebookSettings: () -> Unit,
    onOpenFullScorer: () -> Unit,
    onStreamStateChanged: (StreamConnectionState, String) -> Unit,
    onBitrateUpdate: (Long) -> Unit,
    onToggleMute: () -> Unit,
    onSetTorch: (Boolean) -> Unit,
    onToggleOverlay: () -> Unit,
    onToggleLogos: () -> Unit,
    onToggleOverlayPosition: () -> Unit,
    onCaptureReplayFrame: (Bitmap) -> Unit,
    onStartReplay: (slowMotion: Boolean) -> Unit,
    onStopReplay: () -> Unit,
    onCricketRun: (Int) -> Unit,
    onCricketWide: () -> Unit,
    onCricketNoBall: () -> Unit,
    onCricketQuickWicket: () -> Unit,
    onFootballGoal: (Int) -> Unit,
    onFootballYellow: (Int) -> Unit,
    onFootballRed: (Int) -> Unit,
    onFootballToggleClock: () -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToHome() }

    val context = LocalContext.current
    var hasPermissions by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val camOk = result[Manifest.permission.CAMERA] == true
        val micOk = result[Manifest.permission.RECORD_AUDIO] == true
        hasPermissions = camOk && micOk
    }

    val streamController = remember {
        LiveStreamController(
            context = context,
            onStateChanged = onStreamStateChanged,
            onBitrateUpdate = onBitrateUpdate
        )
    }

    LaunchedEffect(overlayBitmap, streamRuntime.isOverlayEnabled) {
        overlayBitmap?.let { bmp ->
            streamController.updateOverlayBitmap(bmp, streamRuntime.isOverlayEnabled)
        }
    }

    LaunchedEffect(streamRuntime.isMuted) {
        streamController.setMuted(streamRuntime.isMuted)
    }

    // Rolling 10-second live frame buffer capture loop (~400ms per frame -> 25 frames = 10s)
    LaunchedEffect(hasPermissions, replayState.isPlaying) {
        while (hasPermissions && !replayState.isPlaying) {
            streamController.captureReplayFrame { frame ->
                onCaptureReplayFrame(frame)
            }
            delay(400L)
        }
    }

    DisposableEffect(Unit) {
        onDispose { streamController.release() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VoidPitch)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Broadcast Telemetry Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LivePulsingBadge(
                    text = when {
                        replayState.isPlaying -> "REPLAY ${replayState.remainingSeconds}s"
                        streamRuntime.connectionState == StreamConnectionState.LIVE -> "LIVE ${streamRuntime.durationText}"
                        streamRuntime.connectionState == StreamConnectionState.CONNECTING -> "CONNECTING"
                        else -> "OFF AIR"
                    },
                    isLive = streamRuntime.connectionState == StreamConnectionState.LIVE || replayState.isPlaying
                )
                Text(
                    text = streamSettings.destination.labelBn,
                    style = MaterialTheme.typography.labelLarge,
                    color = FacebookBlue
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ElevatedConsole,
                modifier = Modifier.border(1.dp, HairlineBorder, RoundedCornerShape(10.dp))
            ) {
                Text(
                    text = if (streamRuntime.connectionState == StreamConnectionState.LIVE) {
                        "${streamRuntime.bitrateKbps} kbps • ${streamSettings.quality.height}p"
                    } else "${streamSettings.quality.height}p • লোগো: ${streamSettings.activeLogoCount}/3",
                    style = StreamMonoStyle,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Camera / Live Stream Monitor Frame (16:10 broadcast aspect)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .clip(RoundedCornerShape(20.dp))
                .background(ControlSurface)
                .border(
                    width = if (replayState.isPlaying || streamRuntime.connectionState == StreamConnectionState.LIVE) 2.dp else 1.dp,
                    color = when {
                        replayState.isPlaying -> TrophyGold
                        streamRuntime.connectionState == StreamConnectionState.LIVE -> LiveBroadcastRed
                        else -> HairlineBorder
                    },
                    shape = RoundedCornerShape(20.dp)
                )
        ) {
            if (hasPermissions) {
                AndroidView(
                    factory = { ctx ->
                        OpenGlView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            streamController.attachView(this, true)
                        }
                    },
                    update = { glView ->
                        streamController.attachView(glView, true)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_stadium_hero),
                    contentDescription = stringResource(id = R.string.cd_stadium_hero),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(VoidPitch.copy(alpha = 0.65f))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Videocam,
                        contentDescription = null,
                        tint = FloodlightEmerald,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.label_permission_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = stringResource(id = R.string.label_permission_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Button(
                        onClick = {
                            permissionLauncher.launch(
                                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FloodlightEmerald,
                            contentColor = VoidPitch
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("grant_camera_permission_button")
                    ) {
                        Text(stringResource(id = R.string.label_grant_permission), fontWeight = FontWeight.Bold)
                    }
                }
            }

            // On-screen overlay preview (mirrors exact burned-in RTMP bitmap including logos & 10s replay!)
            if (streamRuntime.isOverlayEnabled && overlayBitmap != null && !overlayBitmap.isRecycled) {
                Image(
                    bitmap = overlayBitmap.asImageBitmap(),
                    contentDescription = "লাইভ স্কোরবোর্ড, লোগো ও রিপ্লে ওভারলে প্রিভিউ",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (!replayState.isPlaying) {
                BroadcastAlertOverlay(
                    alert = activeAlert,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        // 10-Second Instant Replay Console Strip
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ControlSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    if (replayState.isPlaying) TrophyGold else HairlineBorder,
                    RoundedCornerShape(16.dp)
                )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (replayState.isPlaying) onStopReplay() else onStartReplay(false)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (replayState.isPlaying) LiveBroadcastRed else TrophyGold,
                            contentColor = if (replayState.isPlaying) Color.White else VoidPitch
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.35f)
                            .heightIn(min = 48.dp)
                            .testTag("replay_10s_button")
                    ) {
                        Icon(
                            imageVector = if (replayState.isPlaying) Icons.Filled.Stop else Icons.Filled.Replay10,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (replayState.isPlaying) "রিপ্লে বন্ধ (${replayState.remainingSeconds}s)" else "রিপ্লে ১০ সেকেন্ড",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = { onStartReplay(true) },
                        enabled = !replayState.isPlaying,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("replay_slowmo_button")
                    ) {
                        Icon(Icons.Filled.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("স্লো-মো", maxLines = 1)
                    }
                }

                if (replayState.isPlaying) {
                    LinearProgressIndicator(
                        progress = { replayState.progress },
                        color = TrophyGold,
                        trackColor = ElevatedConsole,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50.dp))
                    )
                } else {
                    Text(
                        text = if (replayState.bufferedFrameCount > 0) {
                            "বাফার প্রস্তুত: ${replayState.bufferedFrameCount} ফ্রেম (~${(replayState.bufferedFrameCount * 0.4f).toInt()} সে. ভিডিও)"
                        } else "ক্যামেরা চালু হলে শেষ ১০ সেকেন্ড স্বয়ংক্রিয়ভাবে সংরক্ষিত হবে (এখন কার্ড রিপ্লে ব্যবহারযোগ্য)।",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Primary Broadcast Control Console
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudioControlIcon(
                icon = Icons.Filled.Cameraswitch,
                contentDescription = stringResource(id = R.string.cd_flip_camera),
                active = false,
                onClick = { streamController.switchCamera() }
            )
            StudioControlIcon(
                icon = if (streamRuntime.isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                contentDescription = stringResource(id = R.string.cd_toggle_mic),
                active = streamRuntime.isMuted,
                activeColor = LiveBroadcastRed,
                onClick = onToggleMute
            )
            StudioControlIcon(
                icon = if (streamRuntime.isTorchOn) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                contentDescription = stringResource(id = R.string.cd_toggle_torch),
                active = streamRuntime.isTorchOn,
                activeColor = TrophyGold,
                onClick = {
                    val result = streamController.setTorch(!streamRuntime.isTorchOn)
                    onSetTorch(result)
                }
            )
            StudioControlIcon(
                icon = if (streamRuntime.isOverlayEnabled) Icons.Filled.Layers else Icons.Filled.LayersClear,
                contentDescription = stringResource(id = R.string.cd_toggle_overlay),
                active = streamRuntime.isOverlayEnabled,
                activeColor = FloodlightEmerald,
                onClick = onToggleOverlay
            )
            StudioControlIcon(
                icon = Icons.Filled.Image,
                contentDescription = "কর্নার লোগো চালু বা বন্ধ করুন",
                active = streamSettings.showLogosOnStream && streamSettings.activeLogoCount > 0,
                activeColor = TrophyGold,
                onClick = {
                    if (streamSettings.activeLogoCount == 0 && !streamSettings.logoTopLeft.hasLogo && !streamSettings.logoTopRight.hasLogo && !streamSettings.logoThird.hasLogo) {
                        onOpenFacebookSettings()
                    } else {
                        onToggleLogos()
                    }
                }
            )
            StudioControlIcon(
                icon = Icons.Filled.SwapVert,
                contentDescription = stringResource(id = R.string.cd_overlay_position),
                active = false,
                onClick = onToggleOverlayPosition
            )
        }

        // Go Live / Stop Live Big Action Button
        val isStreaming = streamRuntime.connectionState == StreamConnectionState.LIVE ||
            streamRuntime.connectionState == StreamConnectionState.CONNECTING
        Button(
            onClick = {
                if (isStreaming) {
                    streamController.stopStream()
                } else if (!hasPermissions) {
                    permissionLauncher.launch(
                        arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                    )
                } else if (!streamSettings.isConfigured) {
                    onOpenFacebookSettings()
                } else {
                    streamController.startStream(streamSettings)
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isStreaming) ElevatedConsole else LiveBroadcastRed,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .border(
                    width = 1.dp,
                    color = if (isStreaming) LiveBroadcastRed else Color.Transparent,
                    shape = RoundedCornerShape(16.dp)
                )
                .testTag("studio_go_live_button")
        ) {
            Icon(
                imageVector = if (isStreaming) Icons.Filled.Stop else Icons.Filled.FiberManualRecord,
                contentDescription = null,
                tint = if (isStreaming) LiveBroadcastRed else Color.White,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = when {
                    streamRuntime.connectionState == StreamConnectionState.LIVE -> "লাইভ বন্ধ করুন (${streamRuntime.durationText})"
                    streamRuntime.connectionState == StreamConnectionState.CONNECTING -> "সংযোগ বাতিল করুন"
                    !streamSettings.isConfigured -> "ফেসবুক Stream Key ও লোগো সেট করুন"
                    else -> "ফেসবুক লাইভ শুরু করুন"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // Compact In-Camera Live Scoring Bar
        if (activeMatch != null) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ControlSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, HairlineBorder, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ক্যামেরার সাথেই দ্রুত স্কোরিং",
                                style = MaterialTheme.typography.labelMedium,
                                color = FloodlightEmerald
                            )
                            Text(
                                text = activeMatch.shortSummaryLine,
                                fontFamily = BarlowCondensedFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = TextPrimary
                            )
                        }
                        IconButton(onClick = onUndo) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Undo,
                                contentDescription = stringResource(id = R.string.action_undo),
                                tint = TextSecondary
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenFullScorer,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("সম্পূর্ণ স্কোর")
                        }
                    }

                    if (activeMatch.sport == SportType.CRICKET) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            QuickScoreButton("0", ElevatedConsole, TextPrimary, Modifier.weight(1f)) { onCricketRun(0) }
                            QuickScoreButton("1", ElevatedConsole, TextPrimary, Modifier.weight(1f)) { onCricketRun(1) }
                            QuickScoreButton("2", ElevatedConsole, TextPrimary, Modifier.weight(1f)) { onCricketRun(2) }
                            QuickScoreButton("4", TrophyGold, VoidPitch, Modifier.weight(1f)) { onCricketRun(4) }
                            QuickScoreButton("6", FloodlightEmerald, VoidPitch, Modifier.weight(1f)) { onCricketRun(6) }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickScoreButton("WD", ElectricCyan, VoidPitch, Modifier.weight(1f), onCricketWide)
                            QuickScoreButton("NB", ElectricCyan, VoidPitch, Modifier.weight(1f), onCricketNoBall)
                            QuickScoreButton("W (আউট)", LiveBroadcastRed, Color.White, Modifier.weight(1.4f), onCricketQuickWicket)
                        }
                    } else {
                        val fb = activeMatch.football
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickScoreButton(
                                "গোল ${activeMatch.teamAShort}",
                                FloodlightEmerald,
                                VoidPitch,
                                Modifier.weight(1f)
                            ) { onFootballGoal(0) }
                            QuickScoreButton(
                                "গোল ${activeMatch.teamBShort}",
                                ElectricCyan,
                                VoidPitch,
                                Modifier.weight(1f)
                            ) { onFootballGoal(1) }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickScoreButton("YC A", TrophyGold, VoidPitch, Modifier.weight(1f)) { onFootballYellow(0) }
                            QuickScoreButton("RC A", LiveBroadcastRed, Color.White, Modifier.weight(1f)) { onFootballRed(0) }
                            QuickScoreButton("YC B", TrophyGold, VoidPitch, Modifier.weight(1f)) { onFootballYellow(1) }
                            Button(
                                onClick = onFootballToggleClock,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElevatedConsole,
                                    contentColor = TextPrimary
                                ),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    if (fb?.isClockRunning == true) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(fb?.clockText ?: "00:00", fontFamily = BarlowCondensedFontFamily, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun StudioControlIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    activeColor: Color = FloodlightEmerald,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (active) activeColor.copy(alpha = 0.2f) else ControlSurface,
        modifier = Modifier
            .border(1.dp, if (active) activeColor else HairlineBorder, RoundedCornerShape(14.dp))
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) activeColor else TextPrimary,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun QuickScoreButton(
    label: String,
    background: Color,
    foreground: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = background, contentColor = foreground),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            maxLines = 1
        )
    }
}
