package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.ActiveMatch
import com.example.data.model.BroadcastAlert
import com.example.data.model.CricketInningsState
import com.example.data.model.DismissalType
import com.example.data.model.MatchStatus
import com.example.ui.components.BallTokenChip
import com.example.ui.components.BroadcastAlertOverlay
import com.example.ui.components.LivePulsingBadge
import com.example.ui.components.QuickNameDialog
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.ControlSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedConsole
import com.example.ui.theme.FloodlightEmerald
import com.example.ui.theme.FloodlightEmeraldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LiveBroadcastRed
import com.example.ui.theme.ScoreDisplayLarge
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.VoidPitch

@Composable
fun CricketScorerScreen(
    match: ActiveMatch,
    activeAlert: BroadcastAlert?,
    onBackToHome: () -> Unit,
    onOpenStudio: () -> Unit,
    onAddRuns: (Int) -> Unit,
    onAddWide: (Int) -> Unit,
    onAddNoBall: (Int) -> Unit,
    onAddBye: (Int, Boolean) -> Unit,
    onAddWicket: (DismissalType, String, String, Int) -> Unit,
    onSwapStrike: () -> Unit,
    onSetBowler: (String) -> Unit,
    onSetNewBatter: (String) -> Unit,
    onStartSecondInnings: (String, String, String) -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToHome() }

    val state = match.cricket ?: return
    val inn = state.activeInnings
    var selectedTab by remember { mutableIntStateOf(0) }
    var showWicketDialog by remember { mutableStateOf(false) }
    var showBowlerDialog by remember { mutableStateOf(false) }
    var showNewBatterDialog by remember { mutableStateOf(false) }
    var showSecondInningsDialog by remember { mutableStateOf(false) }
    var showExtrasSheet by remember { mutableStateOf<String?>(null) } // "WD", "NB", "B", "LB"

    val battingTeamName = if (inn.battingTeamIndex == 0) match.teamAName else match.teamBName
    val battingTeamShort = if (inn.battingTeamIndex == 0) match.teamAShort else match.teamBShort
    val bowlingTeamName = if (inn.battingTeamIndex == 0) match.teamBName else match.teamAName

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidPitch)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // TV Broadcast Header Scoreboard
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(ControlSurface, FloodlightEmeraldContainer.copy(alpha = 0.7f))
                            )
                        )
                        .border(1.dp, FloodlightEmerald.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                    text = if (match.status == MatchStatus.LIVE) "LIVE • INN ${state.currentInningsNumber}" else "FINISHED",
                                    isLive = match.status == MatchStatus.LIVE
                                )
                                Text(
                                    text = battingTeamShort,
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = FloodlightEmerald
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = LiveBroadcastRed,
                                modifier = Modifier
                                    .clickable(onClick = onOpenStudio)
                                    .testTag("scorer_go_live_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Filled.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Text("ফেসবুক লাইভ", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                }
                            }
                        }

                        Text(
                            text = "$battingTeamName বনাম $bowlingTeamName",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "${inn.runs}/${inn.wickets}",
                                    style = ScoreDisplayLarge,
                                    color = TextPrimary
                                )
                                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                                    Text(
                                        text = "(${inn.oversText} / ${state.totalOvers} ওভার)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TrophyGold
                                    )
                                    Text(
                                        text = "CRR: ${"%.2f".format(inn.crr)} • এক্সট্রা: ${inn.totalExtras}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        if (inn.targetRuns != null && match.status == MatchStatus.LIVE) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = VoidPitch.copy(alpha = 0.65f)
                            ) {
                                Text(
                                    text = "লক্ষ্য ${inn.targetRuns} • প্রয়োজন ${state.runsNeeded} রান, বাকি ${state.ballsRemaining} বল (RRR ${"%.2f".format(state.rrr ?: 0.0)})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TrophyGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        if (state.resultSummary.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = TrophyGold
                            ) {
                                Text(
                                    text = state.resultSummary,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = VoidPitch,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Prompt cards for innings/bowler/batter
            if (state.inningsPromptReady && match.status == MatchStatus.LIVE) {
                item {
                    Button(
                        onClick = { showSecondInningsDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = TrophyGold, contentColor = VoidPitch),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) {
                        Text("১ম ইনিংস সমাপ্ত • ২য় ইনিংস শুরু করুন", fontWeight = FontWeight.Bold)
                    }
                }
            } else if (state.needsNewBowler && match.status == MatchStatus.LIVE) {
                item {
                    Button(
                        onClick = { showBowlerDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = VoidPitch),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                    ) {
                        Text("ওভার শেষ • নতুন বোলার নির্বাচন করুন", fontWeight = FontWeight.Bold)
                    }
                }
            } else if (state.needsNewBatter && match.status == MatchStatus.LIVE) {
                item {
                    Button(
                        onClick = { showNewBatterDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = FloodlightEmerald, contentColor = VoidPitch),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                    ) {
                        Text("নতুন ব্যাটার যুক্ত করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Tab Bar
            item {
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = ControlSurface,
                    contentColor = FloodlightEmerald,
                    modifier = Modifier.clip(RoundedCornerShape(14.dp))
                ) {
                    listOf("স্কোরিং", "স্কোরকার্ড", "বল-বাই-বল").forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(title, fontWeight = FontWeight.SemiBold) }
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    // Batters & Bowler live panel
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = ControlSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, HairlineBorder, RoundedCornerShape(18.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("ব্যাটিং (ক্রিজে)", style = MaterialTheme.typography.labelLarge, color = FloodlightEmerald)
                                    TextButtonWithIcon(
                                        label = "স্ট্রাইক বদল",
                                        icon = Icons.Filled.SwapHoriz,
                                        onClick = onSwapStrike
                                    )
                                }
                                inn.striker?.let { s ->
                                    BatterLiveRow(s.name, s.runs, s.balls, s.fours, s.sixes, s.strikeRate, isStriker = true)
                                }
                                inn.nonStriker?.let { ns ->
                                    BatterLiveRow(ns.name, ns.runs, ns.balls, ns.fours, ns.sixes, ns.strikeRate, isStriker = false)
                                }
                                HorizontalDivider(color = HairlineBorder)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    inn.currentBowler?.let { bw ->
                                        Column {
                                            Text(
                                                text = "বোলার: ${bw.name}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = ElectricCyan
                                            )
                                            Text(
                                                text = "${bw.oversText} ওভার • ${bw.maidens} মেইডেন • ${bw.runsConceded} রান • ${bw.wickets} উইকেট (Eco ${"%.1f".format(bw.economy)})",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    IconButton(onClick = { showBowlerDialog = true }) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = stringResource(id = R.string.action_change_bowler),
                                            tint = ElectricCyan
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Current Over Ball-by-Ball Bubbles
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ControlSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, HairlineBorder, RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("এই ওভার:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                                if (inn.currentOverBalls.isEmpty()) {
                                    Text("বল করা হয়নি", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                } else {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(inn.currentOverBalls) { token ->
                                            BallTokenChip(token)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Scoring Keypad
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = ControlSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, HairlineBorder, RoundedCornerShape(22.dp))
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    KeypadRunButton("0", "ডট", ElevatedConsole, TextPrimary, Modifier.weight(1f).testTag("run_0_btn")) { onAddRuns(0) }
                                    KeypadRunButton("1", "সিঙ্গেল", ElevatedConsole, TextPrimary, Modifier.weight(1f).testTag("run_1_btn")) { onAddRuns(1) }
                                    KeypadRunButton("2", "ডাবল", ElevatedConsole, TextPrimary, Modifier.weight(1f).testTag("run_2_btn")) { onAddRuns(2) }
                                    KeypadRunButton("3", "ট্রিপল", ElevatedConsole, TextPrimary, Modifier.weight(1f).testTag("run_3_btn")) { onAddRuns(3) }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    KeypadRunButton("4", "চার", TrophyGold, VoidPitch, Modifier.weight(1.2f).testTag("run_4_btn")) { onAddRuns(4) }
                                    KeypadRunButton("6", "ছক্কা", FloodlightEmerald, VoidPitch, Modifier.weight(1.2f).testTag("run_6_btn")) { onAddRuns(6) }
                                    KeypadRunButton("W", "উইকেট", LiveBroadcastRed, Color.White, Modifier.weight(1.2f).testTag("wicket_btn")) {
                                        showWicketDialog = true
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ExtraActionChip("WD", "ওয়াইড", Modifier.weight(1f)) { showExtrasSheet = "WD" }
                                    ExtraActionChip("NB", "নো বল", Modifier.weight(1f)) { showExtrasSheet = "NB" }
                                    ExtraActionChip("B", "বাই", Modifier.weight(1f)) { showExtrasSheet = "B" }
                                    ExtraActionChip("LB", "লেগ বাই", Modifier.weight(1f)) { showExtrasSheet = "LB" }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = onUndo,
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("cricket_undo_btn")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("আনডু")
                                    }
                                    if (state.currentInningsNumber == 1 && match.status == MatchStatus.LIVE) {
                                        OutlinedButton(
                                            onClick = { showSecondInningsDialog = true },
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                        ) {
                                            Text("ইনিংস শেষ")
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { showNewBatterDialog = true },
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                        ) {
                                            Text("ব্যাটার যোগ")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Full Scorecard Tab
                    item {
                        InningsScorecardCard(
                            title = "১ম ইনিংস • ${if (state.firstInnings.battingTeamIndex == 0) match.teamAName else match.teamBName}",
                            innings = state.firstInnings
                        )
                    }
                    state.secondInnings?.let { second ->
                        item {
                            InningsScorecardCard(
                                title = "২য় ইনিংস • ${if (second.battingTeamIndex == 0) match.teamAName else match.teamBName}",
                                innings = second
                            )
                        }
                    }
                }

                2 -> {
                    // Ball-by-Ball Commentary Timeline
                    if (match.events.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ControlSurface,
                                modifier = Modifier.fillMaxWidth().padding(20.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(18.dp)
                                ) {
                                    Icon(Icons.Filled.SportsCricket, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(34.dp))
                                    Spacer(Modifier.height(8.dp))
                                    Text("এখনও কোনো বল রেকর্ড হয়নি", color = TextSecondary)
                                }
                            }
                        }
                    } else {
                        items(match.events, key = { it.id }) { ev ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ControlSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, HairlineBorder, RoundedCornerShape(14.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    BallTokenChip(ev.badge)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ev.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        if (ev.subtitle.isNotBlank()) {
                                            Text(ev.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }

        BroadcastAlertOverlay(
            alert = activeAlert,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 72.dp)
        )
    }

    // Dialogs
    if (showWicketDialog) {
        WicketDialog(
            onDismiss = { showWicketDialog = false },
            onConfirm = { type, fielder, newBatter, runsBefore ->
                showWicketDialog = false
                onAddWicket(type, fielder, newBatter, runsBefore)
            }
        )
    }
    if (showBowlerDialog) {
        QuickNameDialog(
            title = "বোলার নির্বাচন / পরিবর্তন",
            label = "বোলারের নাম লিখুন",
            suggestions = inn.bowlers.map { it.name },
            onDismiss = { showBowlerDialog = false },
            onConfirm = { name ->
                showBowlerDialog = false
                if (name.isNotBlank()) onSetBowler(name)
            }
        )
    }
    if (showNewBatterDialog) {
        QuickNameDialog(
            title = "নতুন ব্যাটার যুক্ত করুন",
            label = "ব্যাটারের নাম",
            onDismiss = { showNewBatterDialog = false },
            onConfirm = { name ->
                showNewBatterDialog = false
                if (name.isNotBlank()) onSetNewBatter(name)
            }
        )
    }
    if (showSecondInningsDialog) {
        SecondInningsDialog(
            target = state.firstInnings.runs + 1,
            onDismiss = { showSecondInningsDialog = false },
            onStart = { s, ns, bw ->
                showSecondInningsDialog = false
                onStartSecondInnings(s, ns, bw)
            }
        )
    }
    showExtrasSheet?.let { kind ->
        ExtrasDialog(
            kind = kind,
            onDismiss = { showExtrasSheet = null },
            onPick = { extraRuns ->
                showExtrasSheet = null
                when (kind) {
                    "WD" -> onAddWide(extraRuns)
                    "NB" -> onAddNoBall(extraRuns)
                    "B" -> onAddBye(extraRuns.coerceAtLeast(1), false)
                    "LB" -> onAddBye(extraRuns.coerceAtLeast(1), true)
                }
            }
        )
    }
}

@Composable
private fun BatterLiveRow(
    name: String,
    runs: Int,
    balls: Int,
    fours: Int,
    sixes: Int,
    sr: Double,
    isStriker: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isStriker) ElevatedConsole else Color.Transparent)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = if (isStriker) "$name *" else name,
            style = MaterialTheme.typography.titleMedium,
            color = if (isStriker) TextPrimary else TextSecondary,
            modifier = Modifier.weight(1.4f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "$runs($balls)",
            fontFamily = BarlowCondensedFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = if (isStriker) FloodlightEmerald else TextSecondary,
            modifier = Modifier.width(68.dp),
            textAlign = TextAlign.End
        )
        Text(
            text = "4s:$fours  6s:$sixes  SR:${"%.0f".format(sr)}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.weight(1.3f),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun TextButtonWithIcon(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ElevatedConsole,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = FloodlightEmerald, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
        }
    }
}

@Composable
private fun KeypadRunButton(
    value: String,
    caption: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp),
        modifier = modifier.heightIn(min = 66.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp,
                lineHeight = 28.sp
            )
            Text(text = caption, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun ExtraActionChip(
    code: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ElevatedConsole,
        modifier = modifier
            .border(1.dp, ElectricCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .heightIn(min = 50.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(4.dp)
        ) {
            Text(code, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = ElectricCyan)
            Text(label, fontSize = 10.sp, color = TextSecondary, maxLines = 1)
        }
    }
}

@Composable
private fun InningsScorecardCard(title: String, innings: CricketInningsState) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ControlSurface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, HairlineBorder, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = FloodlightEmerald)
                Text(
                    "${innings.runs}/${innings.wickets} (${innings.oversText})",
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = TextPrimary
                )
            }
            HorizontalDivider(color = HairlineBorder)
            Text("ব্যাটিং", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            innings.batters.forEach { b ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1.8f)) {
                        Text(b.name, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Text(
                            text = if (b.isOut) b.dismissalText else "নট আউট",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (b.isOut) TextSecondary else FloodlightEmerald
                        )
                    }
                    Text(
                        "${b.runs}(${b.balls})",
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = TextPrimary,
                        modifier = Modifier.width(62.dp),
                        textAlign = TextAlign.End
                    )
                    Text(
                        "${b.fours}/${b.sixes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TrophyGold,
                        modifier = Modifier.width(46.dp),
                        textAlign = TextAlign.End
                    )
                }
            }
            HorizontalDivider(color = HairlineBorder)
            Text(
                "এক্সট্রা: ${innings.totalExtras} (WD ${innings.extrasWides}, NB ${innings.extrasNoBalls}, B ${innings.extrasByes}, LB ${innings.extrasLegByes})",
                style = MaterialTheme.typography.bodySmall,
                color = ElectricCyan
            )
            HorizontalDivider(color = HairlineBorder)
            Text("বোলিং", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            innings.bowlers.forEach { bw ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(bw.name, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.weight(1.4f))
                    Text(
                        "${bw.oversText}-${bw.maidens}-${bw.runsConceded}-${bw.wickets}",
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = ElectricCyan
                    )
                }
            }
        }
    }
}

@Composable
private fun WicketDialog(
    onDismiss: () -> Unit,
    onConfirm: (DismissalType, String, String, Int) -> Unit
) {
    var selectedType by remember { mutableStateOf(DismissalType.BOWLED) }
    var fielder by remember { mutableStateOf("") }
    var newBatter by remember { mutableStateOf("") }
    var runsBefore by remember { mutableIntStateOf(0) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ControlSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, LiveBroadcastRed.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("উইকেট! আউটের ধরন", style = MaterialTheme.typography.headlineMedium, color = LiveBroadcastRed)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DismissalType.entries.take(3).forEach { dt ->
                        FilterChip(
                            selected = selectedType == dt,
                            onClick = { selectedType = dt },
                            label = { Text(dt.labelBn, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LiveBroadcastRed,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DismissalType.entries.drop(3).forEach { dt ->
                        FilterChip(
                            selected = selectedType == dt,
                            onClick = { selectedType = dt },
                            label = { Text(dt.labelBn, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LiveBroadcastRed,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                if (selectedType == DismissalType.CAUGHT || selectedType == DismissalType.RUN_OUT || selectedType == DismissalType.STUMPED) {
                    OutlinedTextField(
                        value = fielder,
                        onValueChange = { fielder = it },
                        label = { Text("ফিল্ডার / উইকেটকিপারের নাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = newBatter,
                    onValueChange = { newBatter = it },
                    label = { Text("নতুন ব্যাটারের নাম (ঐচ্ছিক)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("বাতিল")
                    }
                    Button(
                        onClick = { onConfirm(selectedType, fielder, newBatter, runsBefore) },
                        colors = ButtonDefaults.buttonColors(containerColor = LiveBroadcastRed, contentColor = Color.White),
                        modifier = Modifier.weight(1.3f).heightIn(min = 48.dp)
                    ) {
                        Text("উইকেট নিশ্চিত", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExtrasDialog(
    kind: String,
    onDismiss: () -> Unit,
    onPick: (Int) -> Unit
) {
    val title = when (kind) {
        "WD" -> "ওয়াইড (WD) অতিরিক্ত রান"
        "NB" -> "নো বল (NB) ব্যাটের রান"
        "B" -> "বাই (B) রান সংখ্যা"
        else -> "লেগ বাই (LB) রান সংখ্যা"
    }
    val options = if (kind == "WD" || kind == "NB") listOf(0, 1, 2, 4, 6) else listOf(1, 2, 3, 4)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ControlSurface,
            modifier = Modifier.border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { n ->
                        Button(
                            onClick = { onPick(n) },
                            colors = ButtonDefaults.buttonColors(containerColor = ElevatedConsole, contentColor = TextPrimary),
                            modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = if (kind == "WD" || kind == "NB") "+$n" else "$n",
                                fontFamily = BarlowCondensedFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }
                    }
                }
                OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("বাতিল")
                }
            }
        }
    }
}

@Composable
private fun SecondInningsDialog(
    target: Int,
    onDismiss: () -> Unit,
    onStart: (String, String, String) -> Unit
) {
    var s by remember { mutableStateOf("ওপেনার ১") }
    var ns by remember { mutableStateOf("ওপেনার ২") }
    var bw by remember { mutableStateOf("বোলার ১") }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ControlSurface,
            modifier = Modifier.border(1.dp, TrophyGold.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("২য় ইনিংস শুরু • লক্ষ্য $target", style = MaterialTheme.typography.titleLarge, color = TrophyGold)
                OutlinedTextField(value = s, onValueChange = { s = it }, label = { Text("স্ট্রাইকার") }, singleLine = true)
                OutlinedTextField(value = ns, onValueChange = { ns = it }, label = { Text("নন-স্ট্রাইকার") }, singleLine = true)
                OutlinedTextField(value = bw, onValueChange = { bw = it }, label = { Text("ওপেনিং বোলার") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("বাতিল")
                    }
                    Button(
                        onClick = { onStart(s, ns, bw) },
                        colors = ButtonDefaults.buttonColors(containerColor = TrophyGold, contentColor = VoidPitch),
                        modifier = Modifier.weight(1.3f).heightIn(min = 48.dp)
                    ) {
                        Text("শুরু করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
