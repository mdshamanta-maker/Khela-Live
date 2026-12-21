package com.example.domain

import com.example.data.model.ActiveMatch
import com.example.data.model.BroadcastAlert
import com.example.data.model.BroadcastAlertType
import com.example.data.model.FootballHalf
import com.example.data.model.FootballMatchState
import com.example.data.model.MatchStatus
import com.example.data.model.SportType
import com.example.data.model.TimelineEvent
import java.util.UUID

object FootballScoringEngine {

    fun createNewMatch(
        tournamentTitle: String,
        venue: String,
        teamAName: String,
        teamAShort: String,
        teamBName: String,
        teamBShort: String
    ): ActiveMatch {
        return ActiveMatch(
            sport = SportType.FOOTBALL,
            tournamentTitle = tournamentTitle.ifBlank { "গোল্ড কাপ ফুটবল টুর্নামেন্ট" },
            venue = venue.ifBlank { "স্টেডিয়াম মাঠ" },
            teamAName = teamAName.ifBlank { "বাংলাদেশ স্পোর্টিং" },
            teamAShort = teamAShort.ifBlank { CricketScoringEngine.makeShortCode(teamAName, "BSP") },
            teamBName = teamBName.ifBlank { "আবাহনী একাদশ" },
            teamBShort = teamBShort.ifBlank { CricketScoringEngine.makeShortCode(teamBName, "ABA") },
            status = MatchStatus.LIVE,
            football = FootballMatchState()
        )
    }

    fun recordGoal(match: ActiveMatch, teamIndex: Int, scorerName: String): ScoringResult {
        val fb = match.football ?: return ScoringResult(match)
        val updated = if (teamIndex == 0) {
            fb.copy(scoreA = fb.scoreA + 1, shotsA = fb.shotsA + 1)
        } else {
            fb.copy(scoreB = fb.scoreB + 1, shotsB = fb.shotsB + 1)
        }
        val teamName = if (teamIndex == 0) match.teamAName else match.teamBName
        val scorer = scorerName.trim().ifBlank { "$teamName খেলোয়াড়" }
        return ScoringResult(
            match = match.copy(football = updated, updatedAtMs = System.currentTimeMillis()),
            event = TimelineEvent(
                id = newId("goal"),
                badge = "GOAL",
                title = "গোল! $scorer ($teamName)",
                subtitle = "${fb.minuteLabel} • স্কোর ${updated.scoreA}-${updated.scoreB}",
                teamIndex = teamIndex,
                kind = "GOAL"
            ),
            alert = BroadcastAlert(
                type = BroadcastAlertType.GOAL,
                title = "গোল! GOAL!",
                subtitle = "$scorer • $teamName",
                timestampMs = System.currentTimeMillis()
            )
        )
    }

    fun recordYellowCard(match: ActiveMatch, teamIndex: Int, playerName: String): ScoringResult {
        val fb = match.football ?: return ScoringResult(match)
        val updated = if (teamIndex == 0) fb.copy(yellowCardsA = fb.yellowCardsA + 1) else fb.copy(yellowCardsB = fb.yellowCardsB + 1)
        val teamName = if (teamIndex == 0) match.teamAName else match.teamBName
        val who = playerName.trim().ifBlank { teamName }
        return ScoringResult(
            match = match.copy(football = updated, updatedAtMs = System.currentTimeMillis()),
            event = TimelineEvent(
                id = newId("yc"),
                badge = "YC",
                title = "হলুদ কার্ড • $who",
                subtitle = "${fb.minuteLabel} • $teamName",
                teamIndex = teamIndex,
                kind = "YELLOW"
            ),
            alert = BroadcastAlert(
                type = BroadcastAlertType.YELLOW_CARD,
                title = "হলুদ কার্ড",
                subtitle = who,
                timestampMs = System.currentTimeMillis()
            )
        )
    }

    fun recordRedCard(match: ActiveMatch, teamIndex: Int, playerName: String): ScoringResult {
        val fb = match.football ?: return ScoringResult(match)
        val updated = if (teamIndex == 0) fb.copy(redCardsA = fb.redCardsA + 1) else fb.copy(redCardsB = fb.redCardsB + 1)
        val teamName = if (teamIndex == 0) match.teamAName else match.teamBName
        val who = playerName.trim().ifBlank { teamName }
        return ScoringResult(
            match = match.copy(football = updated, updatedAtMs = System.currentTimeMillis()),
            event = TimelineEvent(
                id = newId("rc"),
                badge = "RC",
                title = "লাল কার্ড • $who",
                subtitle = "${fb.minuteLabel} • $teamName",
                teamIndex = teamIndex,
                kind = "RED"
            ),
            alert = BroadcastAlert(
                type = BroadcastAlertType.RED_CARD,
                title = "লাল কার্ড!",
                subtitle = who,
                timestampMs = System.currentTimeMillis()
            )
        )
    }

    fun recordCorner(match: ActiveMatch, teamIndex: Int): ScoringResult {
        val fb = match.football ?: return ScoringResult(match)
        val updated = if (teamIndex == 0) fb.copy(cornersA = fb.cornersA + 1) else fb.copy(cornersB = fb.cornersB + 1)
        val teamName = if (teamIndex == 0) match.teamAName else match.teamBName
        return ScoringResult(
            match = match.copy(football = updated, updatedAtMs = System.currentTimeMillis()),
            event = TimelineEvent(
                id = newId("cor"),
                badge = "COR",
                title = "কর্নার • $teamName",
                subtitle = fb.minuteLabel,
                teamIndex = teamIndex,
                kind = "CORNER"
            )
        )
    }

    fun recordFoul(match: ActiveMatch, teamIndex: Int): ScoringResult {
        val fb = match.football ?: return ScoringResult(match)
        val updated = if (teamIndex == 0) fb.copy(foulsA = fb.foulsA + 1) else fb.copy(foulsB = fb.foulsB + 1)
        val teamName = if (teamIndex == 0) match.teamAName else match.teamBName
        return ScoringResult(
            match = match.copy(football = updated, updatedAtMs = System.currentTimeMillis()),
            event = TimelineEvent(
                id = newId("fl"),
                badge = "FL",
                title = "ফাউল • $teamName",
                subtitle = fb.minuteLabel,
                teamIndex = teamIndex,
                kind = "FOUL"
            )
        )
    }

    fun recordShot(match: ActiveMatch, teamIndex: Int): ScoringResult {
        val fb = match.football ?: return ScoringResult(match)
        val updated = if (teamIndex == 0) fb.copy(shotsA = fb.shotsA + 1) else fb.copy(shotsB = fb.shotsB + 1)
        val teamName = if (teamIndex == 0) match.teamAName else match.teamBName
        return ScoringResult(
            match = match.copy(football = updated, updatedAtMs = System.currentTimeMillis()),
            event = TimelineEvent(
                id = newId("sh"),
                badge = "SH",
                title = "শট অন টার্গেট • $teamName",
                subtitle = fb.minuteLabel,
                teamIndex = teamIndex,
                kind = "INFO"
            )
        )
    }

    fun setHalf(match: ActiveMatch, half: FootballHalf): ActiveMatch {
        val fb = match.football ?: return match
        val updatedElapsed = when (half) {
            FootballHalf.SECOND_HALF -> maxOf(fb.elapsedSeconds, 45 * 60)
            FootballHalf.EXTRA_TIME -> maxOf(fb.elapsedSeconds, 90 * 60)
            else -> fb.elapsedSeconds
        }
        val status = if (half == FootballHalf.FULL_TIME) MatchStatus.FINISHED else MatchStatus.LIVE
        val stopClock = half == FootballHalf.HALF_TIME || half == FootballHalf.FULL_TIME
        return match.copy(
            status = status,
            football = fb.copy(
                half = half,
                elapsedSeconds = updatedElapsed,
                isClockRunning = if (stopClock) false else fb.isClockRunning
            ),
            updatedAtMs = System.currentTimeMillis()
        )
    }

    private fun newId(prefix: String): String = "${prefix}_${UUID.randomUUID().toString().take(8)}"
}
