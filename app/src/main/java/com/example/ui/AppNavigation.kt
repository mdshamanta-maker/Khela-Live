package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Scoreboard
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Scoreboard
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.DismissalType
import com.example.data.model.SportType
import com.example.ui.components.NewCricketMatchDialog
import com.example.ui.components.NewFootballMatchDialog
import com.example.ui.screens.CricketScorerScreen
import com.example.ui.screens.FacebookSettingsScreen
import com.example.ui.screens.FootballScorerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveStudioScreen
import com.example.ui.theme.ControlSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.FloodlightEmerald
import com.example.ui.theme.FloodlightEmeraldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LiveBroadcastRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidPitch
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.BroadcastViewModel

private data class NavItemSpec(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_ITEMS = listOf(
    NavItemSpec(AppTab.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    NavItemSpec(AppTab.STUDIO, R.string.nav_studio, Icons.Filled.Videocam, Icons.Outlined.Videocam),
    NavItemSpec(AppTab.SCORER, R.string.nav_scorer, Icons.Filled.Scoreboard, Icons.Outlined.Scoreboard),
    NavItemSpec(AppTab.FACEBOOK, R.string.nav_facebook, Icons.Filled.LiveTv, Icons.Outlined.LiveTv)
)

@Composable
fun KhelaLiveApp(viewModel: BroadcastViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val activeMatch by viewModel.activeMatch.collectAsStateWithLifecycle()
    val savedMatches by viewModel.savedMatches.collectAsStateWithLifecycle()
    val streamSettings by viewModel.streamSettings.collectAsStateWithLifecycle()
    val streamRuntime by viewModel.streamRuntime.collectAsStateWithLifecycle()
    val replayState by viewModel.replayState.collectAsStateWithLifecycle()
    val overlayBitmap by viewModel.overlayBitmap.collectAsStateWithLifecycle()
    val activeAlert by viewModel.activeAlert.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    var showNewCricketDialog by remember { mutableStateOf(false) }
    var showNewFootballDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidPitch)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = VoidPitch,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = ControlSurface,
                        tonalElevation = 0.dp,
                        modifier = Modifier.border(0.5.dp, HairlineBorder)
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = currentTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(id = item.labelRes),
                                        tint = when {
                                            selected && item.tab == AppTab.STUDIO -> LiveBroadcastRed
                                            selected -> FloodlightEmerald
                                            else -> TextSecondary
                                        }
                                    )
                                },
                                label = { Text(stringResource(id = item.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedTextColor = if (item.tab == AppTab.STUDIO) LiveBroadcastRed else FloodlightEmerald,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = if (item.tab == AppTab.STUDIO) LiveBroadcastRed.copy(alpha = 0.18f) else FloodlightEmeraldContainer
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = ControlSurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .border(0.5.dp, HairlineBorder)
                    ) {
                        Spacer(Modifier.height(16.dp))
                        NAV_ITEMS.forEach { item ->
                            val selected = currentTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(id = item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(id = item.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = if (item.tab == AppTab.STUDIO) LiveBroadcastRed else FloodlightEmerald,
                                    selectedTextColor = if (item.tab == AppTab.STUDIO) LiveBroadcastRed else FloodlightEmerald,
                                    indicatorColor = FloodlightEmeraldContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)

                    when (currentTab) {
                        AppTab.HOME -> HomeScreen(
                            activeMatch = activeMatch,
                            savedMatches = savedMatches,
                            streamSettings = streamSettings,
                            onNewCricket = { showNewCricketDialog = true },
                            onNewFootball = { showNewFootballDialog = true },
                            onOpenStudio = { viewModel.selectTab(AppTab.STUDIO) },
                            onOpenScorer = { viewModel.selectTab(AppTab.SCORER) },
                            onOpenFacebookSettings = { viewModel.selectTab(AppTab.FACEBOOK) },
                            onResumeMatch = { id, goToStudio -> viewModel.openMatch(id, goToStudio) },
                            onDeleteMatch = { id -> viewModel.deleteMatch(id) },
                            modifier = contentModifier
                        )

                        AppTab.STUDIO -> LiveStudioScreen(
                            activeMatch = activeMatch,
                            streamSettings = streamSettings,
                            streamRuntime = streamRuntime,
                            replayState = replayState,
                            overlayBitmap = overlayBitmap,
                            activeAlert = activeAlert,
                            onBackToHome = { viewModel.selectTab(AppTab.HOME) },
                            onOpenFacebookSettings = { viewModel.selectTab(AppTab.FACEBOOK) },
                            onOpenFullScorer = { viewModel.selectTab(AppTab.SCORER) },
                            onStreamStateChanged = { st, msg -> viewModel.onStreamStateChanged(st, msg) },
                            onBitrateUpdate = { viewModel.onBitrateUpdate(it) },
                            onToggleMute = { viewModel.toggleMute() },
                            onSetTorch = { viewModel.setTorch(it) },
                            onToggleOverlay = { viewModel.toggleOverlayEnabled() },
                            onToggleLogos = { viewModel.toggleAllLogos() },
                            onToggleOverlayPosition = { viewModel.toggleOverlayPosition() },
                            onCaptureReplayFrame = { frame -> viewModel.addReplayFrame(frame) },
                            onStartReplay = { slowMo -> viewModel.startTenSecondReplay(slowMo) },
                            onStopReplay = { viewModel.stopReplay() },
                            onCricketRun = { viewModel.cricketAddRuns(it) },
                            onCricketWide = { viewModel.cricketAddWide(0) },
                            onCricketNoBall = { viewModel.cricketAddNoBall(0) },
                            onCricketQuickWicket = {
                                viewModel.cricketAddWicket(DismissalType.BOWLED, "", "", 0)
                            },
                            onFootballGoal = { team -> viewModel.footballRecordGoal(team, "") },
                            onFootballYellow = { team -> viewModel.footballRecordYellow(team, "") },
                            onFootballRed = { team -> viewModel.footballRecordRed(team, "") },
                            onFootballToggleClock = { viewModel.footballToggleClock() },
                            onUndo = { viewModel.undoLastAction() },
                            modifier = contentModifier
                        )

                        AppTab.SCORER -> {
                            val match = activeMatch
                            if (match == null) {
                                EmptyActiveMatchLauncher(
                                    onNewCricket = { showNewCricketDialog = true },
                                    onNewFootball = { showNewFootballDialog = true },
                                    modifier = contentModifier
                                )
                            } else if (match.sport == SportType.CRICKET) {
                                CricketScorerScreen(
                                    match = match,
                                    activeAlert = activeAlert,
                                    onBackToHome = { viewModel.selectTab(AppTab.HOME) },
                                    onOpenStudio = { viewModel.selectTab(AppTab.STUDIO) },
                                    onAddRuns = { viewModel.cricketAddRuns(it) },
                                    onAddWide = { viewModel.cricketAddWide(it) },
                                    onAddNoBall = { viewModel.cricketAddNoBall(it) },
                                    onAddBye = { runs, isLb -> viewModel.cricketAddBye(runs, isLb) },
                                    onAddWicket = { type, fielder, newBat, r ->
                                        viewModel.cricketAddWicket(type, fielder, newBat, r)
                                    },
                                    onSwapStrike = { viewModel.cricketSwapStrike() },
                                    onSetBowler = { viewModel.cricketSetBowler(it) },
                                    onSetNewBatter = { viewModel.cricketSetNewBatter(it) },
                                    onStartSecondInnings = { s, ns, bw ->
                                        viewModel.cricketStartSecondInnings(s, ns, bw)
                                    },
                                    onUndo = { viewModel.undoLastAction() },
                                    modifier = contentModifier
                                )
                            } else {
                                FootballScorerScreen(
                                    match = match,
                                    activeAlert = activeAlert,
                                    onBackToHome = { viewModel.selectTab(AppTab.HOME) },
                                    onOpenStudio = { viewModel.selectTab(AppTab.STUDIO) },
                                    onToggleClock = { viewModel.footballToggleClock() },
                                    onSetHalf = { viewModel.footballSetHalf(it) },
                                    onAddAddedMinute = { viewModel.footballAddAddedMinute() },
                                    onRecordGoal = { team, name -> viewModel.footballRecordGoal(team, name) },
                                    onRecordYellow = { team, name -> viewModel.footballRecordYellow(team, name) },
                                    onRecordRed = { team, name -> viewModel.footballRecordRed(team, name) },
                                    onRecordCorner = { team -> viewModel.footballRecordCorner(team) },
                                    onRecordFoul = { team -> viewModel.footballRecordFoul(team) },
                                    onRecordShot = { team -> viewModel.footballRecordShot(team) },
                                    onUndo = { viewModel.undoLastAction() },
                                    modifier = contentModifier
                                )
                            }
                        }

                        AppTab.FACEBOOK -> FacebookSettingsScreen(
                            settings = streamSettings,
                            onBackToHome = { viewModel.selectTab(AppTab.HOME) },
                            onSave = { viewModel.updateStreamSettings(it) },
                            onPickLogo = { slot, uri -> viewModel.saveLogoFromUri(slot, uri) },
                            onToggleLogoSlot = { slot, enabled -> viewModel.toggleLogoSlot(slot, enabled) },
                            onRemoveLogoSlot = { slot -> viewModel.removeLogoSlot(slot) },
                            onToggleAllLogos = { viewModel.toggleAllLogos() },
                            onUpdateLogoScale = { scale -> viewModel.updateLogoScale(scale) },
                            onToggleLogoBackdrop = { viewModel.toggleLogoBackdrop() },
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }

    if (showNewCricketDialog) {
        NewCricketMatchDialog(
            defaultTournament = streamSettings.tournamentTitle,
            onDismiss = { showNewCricketDialog = false },
            onCreate = { tour, venue, tA, tB, ov, batFirst, s, ns, bw ->
                showNewCricketDialog = false
                viewModel.createCricketMatch(tour, venue, tA, tB, ov, batFirst, s, ns, bw)
            }
        )
    }
    if (showNewFootballDialog) {
        NewFootballMatchDialog(
            defaultTournament = streamSettings.tournamentTitle,
            onDismiss = { showNewFootballDialog = false },
            onCreate = { tour, venue, tA, tB ->
                showNewFootballDialog = false
                viewModel.createFootballMatch(tour, venue, tA, tB)
            }
        )
    }
}

@Composable
private fun EmptyActiveMatchLauncher(
    onNewCricket: () -> Unit,
    onNewFootball: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidPitch)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ControlSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, HairlineBorder, RoundedCornerShape(24.dp))
                .padding(22.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("কোনো ম্যাচ চালু নেই", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(
                    "স্কোরিং শুরু করতে একটি নতুন ক্রিকেট অথবা ফুটবল ম্যাচ তৈরি করুন।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Button(
                    onClick = onNewCricket,
                    colors = ButtonDefaults.buttonColors(containerColor = FloodlightEmerald, contentColor = VoidPitch),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    Icon(Icons.Filled.SportsCricket, contentDescription = null)
                    Text("  নতুন ক্রিকেট ম্যাচ", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onNewFootball,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = VoidPitch),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    Icon(Icons.Filled.SportsSoccer, contentDescription = null)
                    Text("  নতুন ফুটবল ম্যাচ", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
