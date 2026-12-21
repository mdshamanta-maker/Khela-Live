package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ActiveMatch
import com.example.data.model.MatchStatus
import com.example.data.model.SportType
import com.example.data.model.StreamSettings
import com.example.ui.components.LivePulsingBadge
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.ControlSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.ElevatedConsole
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.FacebookBlueContainer
import com.example.ui.theme.FloodlightEmerald
import com.example.ui.theme.FloodlightEmeraldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LiveBroadcastRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.VoidPitch

@Composable
fun HomeScreen(
    activeMatch: ActiveMatch?,
    savedMatches: List<ActiveMatch>,
    streamSettings: StreamSettings,
    onNewCricket: () -> Unit,
    onNewFootball: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenScorer: () -> Unit,
    onOpenFacebookSettings: () -> Unit,
    onResumeMatch: (Long, Boolean) -> Unit,
    onDeleteMatch: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(VoidPitch),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Broadcast Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(214.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, HairlineBorder, RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_stadium_hero),
                    contentDescription = stringResource(id = R.string.cd_stadium_hero),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    VoidPitch.copy(alpha = 0.96f),
                                    VoidPitch.copy(alpha = 0.78f),
                                    VoidPitch.copy(alpha = 0.25f)
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    VoidPitch.copy(alpha = 0.90f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LivePulsingBadge(text = "BROADCAST STUDIO", isLive = true)
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = FacebookBlue.copy(alpha = 0.22f),
                            modifier = Modifier
                                .border(1.dp, FacebookBlue.copy(alpha = 0.6f), RoundedCornerShape(50.dp))
                                .clickable(onClick = onOpenFacebookSettings)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LiveTv,
                                    contentDescription = "Facebook Live",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (streamSettings.isConfigured) "FB প্রস্তুত" else "FB সেটআপ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(id = R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary,
                            fontSize = 30.sp
                        )
                        Text(
                            text = "সরাসরি ফেসবুক লাইভে ক্রিকেট ও ফুটবল ম্যাচ স্ট্রিম করুন রিয়েল-টাইম টিভি স্কোরবোর্ডসহ।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            maxLines = 2
                        )
                        Spacer(Modifier.height(6.dp))
                        Button(
                            onClick = onOpenStudio,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LiveBroadcastRed,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hero_go_live_button")
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("লাইভ স্টুডিও খুলুন", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick New Match Launchers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickSportCard(
                    title = "নতুন ক্রিকেট ম্যাচ",
                    subtitle = "ব্যাটার, বোলার ও ওভার স্কোরিং",
                    icon = Icons.Filled.SportsCricket,
                    accent = FloodlightEmerald,
                    container = FloodlightEmeraldContainer,
                    onClick = onNewCricket,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("new_cricket_match_card")
                )
                QuickSportCard(
                    title = "নতুন ফুটবল ম্যাচ",
                    subtitle = "টাইমার, গোল, কার্ড ও স্ট্যাটস",
                    icon = Icons.Filled.SportsSoccer,
                    accent = ElectricCyan,
                    container = ElectricCyanContainer,
                    onClick = onNewFootball,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("new_football_match_card")
                )
            }
        }

        // Facebook Live Readiness Strip
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (streamSettings.isConfigured) ControlSurface else FacebookBlueContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (streamSettings.isConfigured) FloodlightEmerald.copy(alpha = 0.45f) else FacebookBlue.copy(alpha = 0.55f),
                        RoundedCornerShape(18.dp)
                    )
                    .clickable(onClick = onOpenFacebookSettings)
                    .testTag("fb_status_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (streamSettings.isConfigured) FloodlightEmeraldContainer else FacebookBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (streamSettings.isConfigured) Icons.Filled.LiveTv else Icons.Filled.Settings,
                            contentDescription = null,
                            tint = if (streamSettings.isConfigured) FloodlightEmerald else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (streamSettings.isConfigured) {
                                "${streamSettings.destination.labelBn} সংযোগ প্রস্তুত"
                            } else "ফেসবুক লাইভ Stream Key যুক্ত করুন",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (streamSettings.isConfigured) {
                                "${streamSettings.quality.labelBn} • ${streamSettings.bitrateKbps} kbps • ${streamSettings.fps} fps"
                            } else "Facebook Live Producer থেকে Server URL ও Stream Key পেস্ট করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = if (streamSettings.isConfigured) FloodlightEmerald else Color.White
                    )
                }
            }
        }

        // Active Match Resume Banner
        if (activeMatch != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ControlSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, TrophyGold.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (activeMatch.sport == SportType.CRICKET) Icons.Filled.SportsCricket else Icons.Filled.SportsSoccer,
                                    contentDescription = null,
                                    tint = TrophyGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "চলমান ${activeMatch.sport.labelBn} ম্যাচ",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TrophyGold
                                )
                            }
                            LivePulsingBadge(
                                text = activeMatch.status.labelBn,
                                isLive = activeMatch.status == MatchStatus.LIVE
                            )
                        }

                        Text(
                            text = "${activeMatch.teamAName} বনাম ${activeMatch.teamBName}",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeMatch.shortSummaryLine,
                            fontFamily = BarlowCondensedFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            color = FloodlightEmerald
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onOpenScorer,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FloodlightEmerald,
                                    contentColor = VoidPitch
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("resume_scorer_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("স্কোরিং", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = onOpenStudio,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LiveBroadcastRed,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("resume_studio_button")
                            ) {
                                Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("লাইভ ক্যামেরা", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Saved Matches Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.label_saved_matches),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "${savedMatches.size}টি ম্যাচ",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }
        }

        if (savedMatches.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ControlSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, HairlineBorder, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_matches),
                            contentDescription = stringResource(id = R.string.cd_empty_matches),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(145.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Text(
                            text = stringResource(id = R.string.label_empty_matches_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(id = R.string.label_empty_matches_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(savedMatches, key = { it.id }) { match ->
                SavedMatchCard(
                    match = match,
                    onOpenScorer = { onResumeMatch(match.id, false) },
                    onOpenStudio = { onResumeMatch(match.id, true) },
                    onDelete = { onDeleteMatch(match.id) }
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun QuickSportCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    container: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ControlSurface,
        modifier = modifier
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun SavedMatchCard(
    match: ActiveMatch,
    onOpenScorer: () -> Unit,
    onOpenStudio: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = if (match.sport == SportType.CRICKET) FloodlightEmerald else ElectricCyan
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ControlSurface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, HairlineBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenScorer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElevatedConsole),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (match.sport == SportType.CRICKET) Icons.Filled.SportsCricket else Icons.Filled.SportsSoccer,
                    contentDescription = match.sport.labelBn,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${match.teamAName} বনাম ${match.teamBName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = match.shortSummaryLine,
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = accent
                )
                Text(
                    text = "${match.tournamentTitle} • ${match.venue}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onOpenStudio) {
                Icon(
                    imageVector = Icons.Filled.Videocam,
                    contentDescription = "লাইভ ক্যামেরায় খুলুন",
                    tint = LiveBroadcastRed,
                    modifier = Modifier.size(22.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = stringResource(id = R.string.cd_delete_match),
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
