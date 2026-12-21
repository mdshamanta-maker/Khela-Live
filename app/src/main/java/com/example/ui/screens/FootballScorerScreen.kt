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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActiveMatch
import com.example.data.model.BroadcastAlert
import com.example.data.model.FootballHalf
import com.example.data.model.MatchStatus
import com.example.ui.components.BroadcastAlertOverlay
import com.example.ui.components.LivePulsingBadge
import com.example.ui.components.QuickNameDialog
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.ControlSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.ElevatedConsole
import com.example.ui.theme.FloodlightEmerald
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LiveBroadcastRed
import com.example.ui.theme.ScoreDisplayLarge
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.VoidPitch

private data class PendingFootballEvent(val kind: String, val teamIndex: Int)

@Composable
fun FootballScorerScreen(
    match: ActiveMatch,
    activeAlert: BroadcastAlert?,
    onBackToHome: () -> Unit,
    onOpenStudio: () -> Unit,
    onToggleClock: () -> Unit,
    onSetHalf: (FootballHalf) -> Unit,
    onAddAddedMinute: () -> Unit,
    onRecordGoal: (Int, String) -> Unit,
    onRecordYellow: (Int, String) -> Unit,
    onRecordRed: (Int, String) -> Unit,
    onRecordCorner: (Int) -> Unit,
    onRecordFoul: (Int) -> Unit,
    onRecordShot: (Int) -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToHome() }

    val fb = match.football ?: return
    var selectedTab by remember { mutableIntStateOf(0) }
    var pendingEvent by remember { mutableStateOf<PendingFootballEvent?>(null) }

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
            // TV Score Bug Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(ControlSurface, ElectricCyanContainer.copy(alpha = 0.75f))
                            )
                        )
                        .border(1.dp, ElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                        .padding(16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LivePulsingBadge(
                                text = "${fb.half.badge} • ${fb.half.labelBn}",
                                isLive = match.status == MatchStatus.LIVE && fb.isClockRunning
                            )
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = LiveBroadcastRed,
                                modifier = Modifier.clickable(onClick = onOpenStudio)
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = match.teamAShort,
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = FloodlightEmerald
                                )
                                Text(
                                    text = match.teamAName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Text(
                                text = "${fb.scoreA}  -  ${fb.scoreB}",
                                style = ScoreDisplayLarge,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = match.teamBShort,
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = ElectricCyan
                                )
                                Text(
                                    text = match.teamBName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Clock Pill + Controls
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = VoidPitch.copy(alpha = 0.7f),
                                modifier = Modifier.border(1.dp, TrophyGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            ) {
                                Text(
                                    text = if (fb.addedMinutes > 0) "${fb.clockText} +${fb.addedMinutes}'" else fb.clockText,
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 28.sp,
                                    color = TrophyGold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }
                            Button(
                                onClick = onToggleClock,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (fb.isClockRunning) TrophyGold else FloodlightEmerald,
                                    contentColor = VoidPitch
                                ),
                                modifier = Modifier.heightIn(min = 48.dp).testTag("football_clock_toggle_btn")
                            ) {
                                Icon(
                                    if (fb.isClockRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(if (fb.isClockRunning) "বিরতি" else "শুরু", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onAddAddedMinute,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("1'")
                            }
                        }
                    }
                }
            }

            // Half Selector Chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FootballHalf.entries.forEach { half ->
                        FilterChip(
                            selected = fb.half == half,
                            onClick = { onSetHalf(half) },
                            label = { Text(half.badge, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan,
                                selectedLabelColor = VoidPitch
                            ),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        )
                    }
                }
            }

            // Tab Bar
            item {
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = ControlSurface,
                    contentColor = ElectricCyan,
                    modifier = Modifier.clip(RoundedCornerShape(14.dp))
                ) {
                    listOf("কন্ট্রোল", "টাইমলাইন", "পরিসংখ্যান").forEachIndexed { idx, title ->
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
                    item {
                        TeamActionConsole(
                            teamTitle = match.teamAName,
                            teamShort = match.teamAShort,
                            accent = FloodlightEmerald,
                            onGoal = { pendingEvent = PendingFootballEvent("GOAL", 0) },
                            onYellow = { pendingEvent = PendingFootballEvent("YC", 0) },
                            onRed = { pendingEvent = PendingFootballEvent("RC", 0) },
                            onCorner = { onRecordCorner(0) },
                            onFoul = { onRecordFoul(0) },
                            onShot = { onRecordShot(0) }
                        )
                    }
                    item {
                        TeamActionConsole(
                            teamTitle = match.teamBName,
                            teamShort = match.teamBShort,
                            accent = ElectricCyan,
                            onGoal = { pendingEvent = PendingFootballEvent("GOAL", 1) },
                            onYellow = { pendingEvent = PendingFootballEvent("YC", 1) },
                            onRed = { pendingEvent = PendingFootballEvent("RC", 1) },
                            onCorner = { onRecordCorner(1) },
                            onFoul = { onRecordFoul(1) },
                            onShot = { onRecordShot(1) }
                        )
                    }
                    item {
                        OutlinedButton(
                            onClick = onUndo,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("football_undo_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("শেষ ইভেন্ট আনডু করুন")
                        }
                    }
                }

                1 -> {
                    if (match.events.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ControlSurface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Filled.SportsSoccer, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(34.dp))
                                    Spacer(Modifier.height(8.dp))
                                    Text("এখনও কোনো ইভেন্ট রেকর্ড হয়নি", color = TextSecondary)
                                }
                            }
                        }
                    } else {
                        items(match.events, key = { it.id }) { ev ->
                            val badgeColor = when (ev.kind) {
                                "GOAL" -> FloodlightEmerald
                                "YELLOW" -> TrophyGold
                                "RED" -> LiveBroadcastRed
                                else -> ElectricCyan
                            }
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
                                    Surface(shape = RoundedCornerShape(8.dp), color = badgeColor) {
                                        Text(
                                            ev.badge,
                                            color = if (ev.kind == "RED") Color.White else VoidPitch,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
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

                2 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = ControlSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, HairlineBorder, RoundedCornerShape(20.dp))
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                StatCompareRow("গোল", fb.scoreA, fb.scoreB)
                                StatCompareRow("শট অন টার্গেট", fb.shotsA, fb.shotsB)
                                StatCompareRow("কর্নার", fb.cornersA, fb.cornersB)
                                StatCompareRow("ফাউল", fb.foulsA, fb.foulsB)
                                StatCompareRow("হলুদ কার্ড", fb.yellowCardsA, fb.yellowCardsB)
                                StatCompareRow("লাল কার্ড", fb.redCardsA, fb.redCardsB)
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

    pendingEvent?.let { evt ->
        val teamName = if (evt.teamIndex == 0) match.teamAName else match.teamBName
        val (title, label) = when (evt.kind) {
            "GOAL" -> "গোল! • $teamName" to "গোলদাতার নাম (ঐচ্ছিক)"
            "YC" -> "হলুদ কার্ড • $teamName" to "খেলোয়াড়ের নাম (ঐচ্ছিক)"
            else -> "লাল কার্ড • $teamName" to "খেলোয়াড়ের নাম (ঐচ্ছিক)"
        }
        QuickNameDialog(
            title = title,
            label = label,
            confirmText = "রেকর্ড করুন",
            onDismiss = { pendingEvent = null },
            onConfirm = { playerName ->
                pendingEvent = null
                when (evt.kind) {
                    "GOAL" -> onRecordGoal(evt.teamIndex, playerName)
                    "YC" -> onRecordYellow(evt.teamIndex, playerName)
                    else -> onRecordRed(evt.teamIndex, playerName)
                }
            }
        )
    }
}

@Composable
private fun TeamActionConsole(
    teamTitle: String,
    teamShort: String,
    accent: Color,
    onGoal: () -> Unit,
    onYellow: () -> Unit,
    onRed: () -> Unit,
    onCorner: () -> Unit,
    onFoul: () -> Unit,
    onShot: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ControlSurface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "$teamTitle ($teamShort)",
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onGoal,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = VoidPitch),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.5f).heightIn(min = 52.dp).testTag("goal_${teamShort}_btn")
                ) {
                    Text("⚽ গোল!", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
                Button(
                    onClick = onYellow,
                    colors = ButtonDefaults.buttonColors(containerColor = TrophyGold, contentColor = VoidPitch),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                    contentPadding = PaddingValues(4.dp)
                ) {
                    Text("হলুদ", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onRed,
                    colors = ButtonDefaults.buttonColors(containerColor = LiveBroadcastRed, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                    contentPadding = PaddingValues(4.dp)
                ) {
                    Text("লাল", fontWeight = FontWeight.Bold)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onCorner,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    contentPadding = PaddingValues(4.dp)
                ) { Text("কর্নার +1", fontSize = 12.sp) }
                OutlinedButton(
                    onClick = onFoul,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    contentPadding = PaddingValues(4.dp)
                ) { Text("ফাউল +1", fontSize = 12.sp) }
                OutlinedButton(
                    onClick = onShot,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    contentPadding = PaddingValues(4.dp)
                ) { Text("শট +1", fontSize = 12.sp) }
            }
        }
    }
}

@Composable
private fun StatCompareRow(label: String, valA: Int, valB: Int) {
    val total = (valA + valB).coerceAtLeast(1)
    val fracA = valA.toFloat() / total.toFloat()
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("$valA", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = FloodlightEmerald)
            Text(label, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Text("$valB", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = ElectricCyan)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(ElevatedConsole)
        ) {
            if (valA > 0) {
                Box(modifier = Modifier.weight(fracA.coerceAtLeast(0.05f)).height(8.dp).background(FloodlightEmerald))
            }
            if (valB > 0) {
                Box(modifier = Modifier.weight((1f - fracA).coerceAtLeast(0.05f)).height(8.dp).background(ElectricCyan))
            }
        }
    }
}
