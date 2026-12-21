package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.BroadcastAlert
import com.example.data.model.BroadcastAlertType
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.ControlSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedConsole
import com.example.ui.theme.FloodlightEmerald
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LiveBroadcastRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.VoidPitch

@Composable
fun LivePulsingBadge(
    text: String = "LIVE",
    isLive: Boolean = true,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "pulse_alpha"
    )
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50.dp))
            .background(if (isLive) LiveBroadcastRed else ElevatedConsole)
            .border(
                width = 1.dp,
                color = if (isLive) LiveBroadcastRed.copy(alpha = 0.7f) else HairlineBorder,
                shape = RoundedCornerShape(50.dp)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .alpha(if (isLive) pulseAlpha else 0.7f)
                .clip(CircleShape)
                .background(if (isLive) Color.White else TextSecondary)
        )
        Text(
            text = text,
            color = if (isLive) Color.White else TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = BarlowCondensedFontFamily,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun BallTokenChip(token: String, modifier: Modifier = Modifier) {
    val bgColor = when {
        token.startsWith("W") && token != "WD" -> LiveBroadcastRed
        token == "4" -> TrophyGold
        token == "6" -> FloodlightEmerald
        token.startsWith("WD") || token.startsWith("NB") -> ElectricCyan
        token.endsWith("LB") || token.endsWith("B") -> ElevatedConsole
        else -> ElevatedConsole
    }
    val fgColor = when {
        token == "4" || token == "6" || token.startsWith("WD") || token.startsWith("NB") -> VoidPitch
        else -> TextPrimary
    }
    Box(
        modifier = modifier
            .size(if (token.length > 2) 34.dp else 30.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, HairlineBorder.copy(alpha = 0.5f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = token,
            color = fgColor,
            fontSize = if (token.length > 2) 10.sp else 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = BarlowCondensedFontFamily,
            maxLines = 1
        )
    }
}

@Composable
fun BroadcastAlertOverlay(
    alert: BroadcastAlert?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = alert != null && alert.type != BroadcastAlertType.NONE,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.85f),
        exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.9f),
        modifier = modifier
    ) {
        if (alert != null) {
            val accent = when (alert.type) {
                BroadcastAlertType.FOUR, BroadcastAlertType.YELLOW_CARD -> TrophyGold
                BroadcastAlertType.SIX, BroadcastAlertType.GOAL -> FloodlightEmerald
                BroadcastAlertType.WICKET, BroadcastAlertType.RED_CARD -> LiveBroadcastRed
                else -> ElectricCyan
            }
            val onAccent = if (alert.type == BroadcastAlertType.WICKET || alert.type == BroadcastAlertType.RED_CARD) {
                Color.White
            } else VoidPitch
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = accent,
                shadowElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = alert.title,
                        color = onAccent,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (alert.subtitle.isNotBlank()) {
                        Text(
                            text = alert.subtitle,
                            color = onAccent.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NewCricketMatchDialog(
    defaultTournament: String,
    onDismiss: () -> Unit,
    onCreate: (
        tournament: String,
        venue: String,
        teamA: String,
        teamB: String,
        overs: Int,
        battingFirstTeamIndex: Int,
        striker: String,
        nonStriker: String,
        bowler: String
    ) -> Unit
) {
    var tournament by remember { mutableStateOf(defaultTournament) }
    var venue by remember { mutableStateOf("প্রধান স্টেডিয়াম") }
    var teamA by remember { mutableStateOf("ঢাকা টাইগার্স") }
    var teamB by remember { mutableStateOf("চট্টগ্রাম ভাইকিংস") }
    var overs by remember { mutableIntStateOf(6) }
    var battingFirst by remember { mutableIntStateOf(0) }
    var striker by remember { mutableStateOf("তামিম") }
    var nonStriker by remember { mutableStateOf("লিটন") }
    var bowler by remember { mutableStateOf("তাসকিন") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ControlSurface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, HairlineBorder, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "নতুন ক্রিকেট ম্যাচ",
                    style = MaterialTheme.typography.headlineMedium,
                    color = FloodlightEmerald
                )

                OutlinedTextField(
                    value = tournament,
                    onValueChange = { tournament = it },
                    label = { Text("টুর্নামেন্টের নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = venue,
                    onValueChange = { venue = it },
                    label = { Text("মাঠ / ভেন্যু") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = teamA,
                        onValueChange = { teamA = it },
                        label = { Text("দল A") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = teamB,
                        onValueChange = { teamB = it },
                        label = { Text("দল B") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("মোট ওভার", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 6, 10, 12, 20).forEach { ov ->
                        FilterChip(
                            selected = overs == ov,
                            onClick = { overs = ov },
                            label = { Text("$ov") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FloodlightEmerald,
                                selectedLabelColor = VoidPitch
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Text("প্রথমে ব্যাটিং", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = battingFirst == 0,
                        onClick = { battingFirst = 0 },
                        label = { Text(teamA.ifBlank { "দল A" }, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FloodlightEmerald,
                            selectedLabelColor = VoidPitch
                        )
                    )
                    FilterChip(
                        selected = battingFirst == 1,
                        onClick = { battingFirst = 1 },
                        label = { Text(teamB.ifBlank { "দল B" }, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FloodlightEmerald,
                            selectedLabelColor = VoidPitch
                        )
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = striker,
                        onValueChange = { striker = it },
                        label = { Text("স্ট্রাইকার") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = nonStriker,
                        onValueChange = { nonStriker = it },
                        label = { Text("নন-স্ট্রাইকার") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = bowler,
                    onValueChange = { bowler = it },
                    label = { Text("ওপেনিং বোলার") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text("বাতিল")
                    }
                    Button(
                        onClick = {
                            onCreate(
                                tournament, venue, teamA, teamB,
                                overs, battingFirst, striker, nonStriker, bowler
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FloodlightEmerald,
                            contentColor = VoidPitch
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .heightIn(min = 48.dp)
                            .testTag("create_cricket_confirm_button")
                    ) {
                        Text("ম্যাচ শুরু", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun NewFootballMatchDialog(
    defaultTournament: String,
    onDismiss: () -> Unit,
    onCreate: (tournament: String, venue: String, teamA: String, teamB: String) -> Unit
) {
    var tournament by remember { mutableStateOf(defaultTournament) }
    var venue by remember { mutableStateOf("ফুটবল মাঠ") }
    var teamA by remember { mutableStateOf("বাংলাদেশ স্পোর্টিং") }
    var teamB by remember { mutableStateOf("আবাহনী একাদশ") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ControlSurface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, HairlineBorder, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "নতুন ফুটবল ম্যাচ",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ElectricCyan
                )
                OutlinedTextField(
                    value = tournament,
                    onValueChange = { tournament = it },
                    label = { Text("টুর্নামেন্টের নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = venue,
                    onValueChange = { venue = it },
                    label = { Text("মাঠ / ভেন্যু") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = teamA,
                    onValueChange = { teamA = it },
                    label = { Text("হোম দল (দল A)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = teamB,
                    onValueChange = { teamB = it },
                    label = { Text("অ্যাওয়ে দল (দল B)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text("বাতিল")
                    }
                    Button(
                        onClick = { onCreate(tournament, venue, teamA, teamB) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = VoidPitch
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .heightIn(min = 48.dp)
                            .testTag("create_football_confirm_button")
                    ) {
                        Text("ম্যাচ শুরু", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickNameDialog(
    title: String,
    label: String,
    confirmText: String = "সংরক্ষণ",
    suggestions: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ControlSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, HairlineBorder, RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(label) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (suggestions.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        suggestions.take(3).forEach { s ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ElevatedConsole,
                                modifier = Modifier
                                    .clickable { name = s }
                                    .heightIn(min = 48.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(s, style = MaterialTheme.typography.labelMedium, color = FloodlightEmerald)
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("বাতিল") }
                    Button(
                        onClick = { onConfirm(name) },
                        colors = ButtonDefaults.buttonColors(containerColor = FloodlightEmerald, contentColor = VoidPitch),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text(confirmText, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
