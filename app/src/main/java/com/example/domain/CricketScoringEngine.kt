package com.example.domain

import com.example.data.model.ActiveMatch
import com.example.data.model.BroadcastAlert
import com.example.data.model.BroadcastAlertType
import com.example.data.model.CricketBatter
import com.example.data.model.CricketBowler
import com.example.data.model.CricketInningsState
import com.example.data.model.CricketMatchState
import com.example.data.model.DismissalType
import com.example.data.model.MatchStatus
import com.example.data.model.SportType
import com.example.data.model.TimelineEvent
import java.util.UUID

data class ScoringResult(
    val match: ActiveMatch,
    val event: TimelineEvent? = null,
    val alert: BroadcastAlert? = null
)

object CricketScoringEngine {

    fun createNewMatch(
        tournamentTitle: String,
        venue: String,
        teamAName: String,
        teamAShort: String,
        teamBName: String,
        teamBShort: String,
        totalOvers: Int,
        battingFirstTeamIndex: Int,
        strikerName: String,
        nonStrikerName: String,
        bowlerName: String
    ): ActiveMatch {
        val strikerId = newId("bat")
        val nonStrikerId = newId("bat")
        val bowlerId = newId("bowl")
        val bowlingTeamIndex = if (battingFirstTeamIndex == 0) 1 else 0

        val firstInnings = CricketInningsState(
            battingTeamIndex = battingFirstTeamIndex,
            strikerId = strikerId,
            nonStrikerId = nonStrikerId,
            currentBowlerId = bowlerId,
            batters = listOf(
                CricketBatter(id = strikerId, name = strikerName.ifBlank { "ব্যাটার ১" }, teamIndex = battingFirstTeamIndex),
                CricketBatter(id = nonStrikerId, name = nonStrikerName.ifBlank { "ব্যাটার ২" }, teamIndex = battingFirstTeamIndex)
            ),
            bowlers = listOf(
                CricketBowler(id = bowlerId, name = bowlerName.ifBlank { "বোলার ১" }, teamIndex = bowlingTeamIndex)
            )
        )

        return ActiveMatch(
            sport = SportType.CRICKET,
            tournamentTitle = tournamentTitle.ifBlank { "স্থানীয় চ্যাম্পিয়নশিপ কাপ" },
            venue = venue.ifBlank { "প্রধান মাঠ" },
            teamAName = teamAName.ifBlank { "ঢাকা টাইগার্স" },
            teamAShort = teamAShort.ifBlank { makeShortCode(teamAName, "DHK") },
            teamBName = teamBName.ifBlank { "চট্টগ্রাম ভাইকিংস" },
            teamBShort = teamBShort.ifBlank { makeShortCode(teamBName, "CTG") },
            status = MatchStatus.LIVE,
            cricket = CricketMatchState(
                totalOvers = totalOvers.coerceIn(1, 50),
                currentInningsNumber = 1,
                firstInnings = firstInnings
            )
        )
    }

    fun recordLegalRuns(match: ActiveMatch, runs: Int): ScoringResult {
        val state = match.cricket ?: return ScoringResult(match)
        if (match.status == MatchStatus.FINISHED) return ScoringResult(match)
        val inn = state.activeInnings

        val updatedBatters = inn.batters.map { b ->
            if (b.id == inn.strikerId) {
                b.copy(
                    runs = b.runs + runs,
                    balls = b.balls + 1,
                    fours = b.fours + if (runs == 4) 1 else 0,
                    sixes = b.sixes + if (runs == 6) 1 else 0
                )
            } else b
        }

        val updatedBowlers = inn.bowlers.map { bw ->
            if (bw.id == inn.currentBowlerId) {
                bw.copy(
                    legalBalls = bw.legalBalls + 1,
                    runsConceded = bw.runsConceded + runs
                )
            } else bw
        }

        val overLabel = "${inn.legalBalls / 6}.${(inn.legalBalls % 6) + 1}"
        val ballToken = if (runs == 0) "•" else runs.toString()
        val newLegalBalls = inn.legalBalls + 1
        val isOverComplete = newLegalBalls % 6 == 0
        val newOverRuns = inn.currentOverRuns + runs
        val finalBowlers = if (isOverComplete && newOverRuns == 0) {
            updatedBowlers.map { if (it.id == inn.currentBowlerId) it.copy(maidens = it.maidens + 1) else it }
        } else updatedBowlers

        var nextStrikerId = inn.strikerId
        var nextNonStrikerId = inn.nonStrikerId
        if (runs % 2 == 1) {
            val tmp = nextStrikerId
            nextStrikerId = nextNonStrikerId
            nextNonStrikerId = tmp
        }
        if (isOverComplete) {
            val tmp = nextStrikerId
            nextStrikerId = nextNonStrikerId
            nextNonStrikerId = tmp
        }

        val updatedInnings = inn.copy(
            runs = inn.runs + runs,
            legalBalls = newLegalBalls,
            currentOverBalls = if (isOverComplete) listOf(ballToken) else inn.currentOverBalls + ballToken,
            currentOverRuns = if (isOverComplete) 0 else newOverRuns,
            strikerId = nextStrikerId,
            nonStrikerId = nextNonStrikerId,
            batters = updatedBatters,
            bowlers = finalBowlers
        )

        val strikerName = inn.striker?.name ?: "ব্যাটার"
        val bowlerName = inn.currentBowler?.name ?: "বোলার"
        val eventKind = when (runs) {
            4 -> "FOUR"
            6 -> "SIX"
            else -> "RUN"
        }
        val title = when (runs) {
            0 -> "ডট বল • $bowlerName → $strikerName"
            4 -> "চার! $strikerName দুর্দান্ত বাউন্ডারি মারলেন"
            6 -> "ছক্কা! $strikerName বল পাঠালেন গ্যালারিতে"
            else -> "$runs রান • $strikerName ($bowlerName)"
        }
        val alert = when (runs) {
            4 -> BroadcastAlert(BroadcastAlertType.FOUR, "চার! FOUR", strikerName, System.currentTimeMillis())
            6 -> BroadcastAlert(BroadcastAlertType.SIX, "ছক্কা! SIX", strikerName, System.currentTimeMillis())
            else -> null
        }

        val finalized = finalizeInningsState(
            match = match,
            baseState = state,
            updatedInnings = updatedInnings,
            overCompleted = isOverComplete
        )
        return ScoringResult(
            match = finalized,
            event = TimelineEvent(
                id = newId("ev"),
                badge = if (runs == 0) "0" else "$runs",
                title = title,
                subtitle = "ওভার $overLabel",
                teamIndex = inn.battingTeamIndex,
                kind = eventKind
            ),
            alert = alert
        )
    }

    fun recordWide(match: ActiveMatch, extraRuns: Int = 0): ScoringResult {
        val state = match.cricket ?: return ScoringResult(match)
        if (match.status == MatchStatus.FINISHED) return ScoringResult(match)
        val inn = state.activeInnings
        val totalAdd = 1 + extraRuns

        val updatedBowlers = inn.bowlers.map { bw ->
            if (bw.id == inn.currentBowlerId) bw.copy(runsConceded = bw.runsConceded + totalAdd) else bw
        }
        var strikerId = inn.strikerId
        var nonStrikerId = inn.nonStrikerId
        if (extraRuns % 2 == 1) {
            val tmp = strikerId; strikerId = nonStrikerId; nonStrikerId = tmp
        }
        val token = if (extraRuns > 0) "WD+$extraRuns" else "WD"
        val updatedInnings = inn.copy(
            runs = inn.runs + totalAdd,
            extrasWides = inn.extrasWides + totalAdd,
            currentOverBalls = inn.currentOverBalls + token,
            currentOverRuns = inn.currentOverRuns + totalAdd,
            strikerId = strikerId,
            nonStrikerId = nonStrikerId,
            bowlers = updatedBowlers
        )
        val finalized = finalizeInningsState(match, state, updatedInnings, overCompleted = false)
        return ScoringResult(
            match = finalized,
            event = TimelineEvent(
                id = newId("ev"),
                badge = token,
                title = "ওয়াইড বল (+$totalAdd)",
                subtitle = "ওভার ${inn.oversText}",
                teamIndex = inn.battingTeamIndex,
                kind = "EXTRA"
            )
        )
    }

    fun recordNoBall(match: ActiveMatch, batRuns: Int = 0): ScoringResult {
        val state = match.cricket ?: return ScoringResult(match)
        if (match.status == MatchStatus.FINISHED) return ScoringResult(match)
        val inn = state.activeInnings
        val totalAdd = 1 + batRuns

        val updatedBatters = if (batRuns > 0) {
            inn.batters.map { b ->
                if (b.id == inn.strikerId) {
                    b.copy(
                        runs = b.runs + batRuns,
                        fours = b.fours + if (batRuns == 4) 1 else 0,
                        sixes = b.sixes + if (batRuns == 6) 1 else 0
                    )
                } else b
            }
        } else inn.batters

        val updatedBowlers = inn.bowlers.map { bw ->
            if (bw.id == inn.currentBowlerId) bw.copy(runsConceded = bw.runsConceded + totalAdd) else bw
        }
        var strikerId = inn.strikerId
        var nonStrikerId = inn.nonStrikerId
        if (batRuns % 2 == 1) {
            val tmp = strikerId; strikerId = nonStrikerId; nonStrikerId = tmp
        }
        val token = if (batRuns > 0) "NB+$batRuns" else "NB"
        val updatedInnings = inn.copy(
            runs = inn.runs + totalAdd,
            extrasNoBalls = inn.extrasNoBalls + 1,
            currentOverBalls = inn.currentOverBalls + token,
            currentOverRuns = inn.currentOverRuns + totalAdd,
            strikerId = strikerId,
            nonStrikerId = nonStrikerId,
            batters = updatedBatters,
            bowlers = updatedBowlers
        )
        val alert = when (batRuns) {
            4 -> BroadcastAlert(BroadcastAlertType.FOUR, "নো বলে চার!", inn.striker?.name ?: "", System.currentTimeMillis())
            6 -> BroadcastAlert(BroadcastAlertType.SIX, "নো বলে ছক্কা!", inn.striker?.name ?: "", System.currentTimeMillis())
            else -> null
        }
        val finalized = finalizeInningsState(match, state, updatedInnings, overCompleted = false)
        return ScoringResult(
            match = finalized,
            event = TimelineEvent(
                id = newId("ev"),
                badge = token,
                title = "নো বল (+$totalAdd) • ফ্রি হিট!",
                subtitle = "ওভার ${inn.oversText}",
                teamIndex = inn.battingTeamIndex,
                kind = "EXTRA"
            ),
            alert = alert
        )
    }

    fun recordByeOrLegBye(match: ActiveMatch, runs: Int, isLegBye: Boolean): ScoringResult {
        val state = match.cricket ?: return ScoringResult(match)
        if (match.status == MatchStatus.FINISHED) return ScoringResult(match)
        val inn = state.activeInnings

        val updatedBatters = inn.batters.map { b ->
            if (b.id == inn.strikerId) b.copy(balls = b.balls + 1) else b
        }
        val updatedBowlers = inn.bowlers.map { bw ->
            if (bw.id == inn.currentBowlerId) bw.copy(legalBalls = bw.legalBalls + 1) else bw
        }
        val newLegalBalls = inn.legalBalls + 1
        val isOverComplete = newLegalBalls % 6 == 0
        val prefix = if (isLegBye) "LB" else "B"
        val token = "$runs$prefix"
        val overLabel = "${inn.legalBalls / 6}.${(inn.legalBalls % 6) + 1}"

        var strikerId = inn.strikerId
        var nonStrikerId = inn.nonStrikerId
        if (runs % 2 == 1) {
            val tmp = strikerId; strikerId = nonStrikerId; nonStrikerId = tmp
        }
        if (isOverComplete) {
            val tmp = strikerId; strikerId = nonStrikerId; nonStrikerId = tmp
        }

        val updatedInnings = inn.copy(
            runs = inn.runs + runs,
            legalBalls = newLegalBalls,
            extrasByes = if (!isLegBye) inn.extrasByes + runs else inn.extrasByes,
            extrasLegByes = if (isLegBye) inn.extrasLegByes + runs else inn.extrasLegByes,
            currentOverBalls = if (isOverComplete) listOf(token) else inn.currentOverBalls + token,
            currentOverRuns = if (isOverComplete) 0 else inn.currentOverRuns,
            strikerId = strikerId,
            nonStrikerId = nonStrikerId,
            batters = updatedBatters,
            bowlers = updatedBowlers
        )
        val finalized = finalizeInningsState(match, state, updatedInnings, overCompleted = isOverComplete)
        return ScoringResult(
            match = finalized,
            event = TimelineEvent(
                id = newId("ev"),
                badge = token,
                title = "${if (isLegBye) "লেগ বাই" else "বাই"} • $runs রান",
                subtitle = "ওভার $overLabel",
                teamIndex = inn.battingTeamIndex,
                kind = "EXTRA"
            )
        )
    }

    fun recordWicket(
        match: ActiveMatch,
        dismissalType: DismissalType,
        fielderName: String,
        newBatterName: String,
        runsBeforeWicket: Int = 0
    ): ScoringResult {
        val state = match.cricket ?: return ScoringResult(match)
        if (match.status == MatchStatus.FINISHED) return ScoringResult(match)
        val inn = state.activeInnings

        val outBatter = inn.striker
        val bowler = inn.currentBowler
        val dismissalDesc = when (dismissalType) {
            DismissalType.BOWLED -> "b ${bowler?.name ?: "বোলার"}"
            DismissalType.CAUGHT -> if (fielderName.isNotBlank()) "c $fielderName b ${bowler?.name ?: ""}" else "c&b ${bowler?.name ?: ""}"
            DismissalType.LBW -> "lbw b ${bowler?.name ?: ""}"
            DismissalType.STUMPED -> "st ${fielderName.ifBlank { "wk" }} b ${bowler?.name ?: ""}"
            DismissalType.RUN_OUT -> "run out (${fielderName.ifBlank { "ফিল্ডার" }})"
            DismissalType.HIT_WICKET -> "hit wicket b ${bowler?.name ?: ""}"
        }

        val creditBowlerWicket = dismissalType != DismissalType.RUN_OUT
        val newWickets = inn.wickets + 1
        val newLegalBalls = inn.legalBalls + 1
        val isOverComplete = newLegalBalls % 6 == 0
        val overLabel = "${inn.legalBalls / 6}.${(inn.legalBalls % 6) + 1}"

        val updatedBattersMutable = inn.batters.map { b ->
            if (b.id == inn.strikerId) {
                b.copy(
                    runs = b.runs + runsBeforeWicket,
                    balls = b.balls + 1,
                    isOut = true,
                    dismissalText = dismissalDesc
                )
            } else b
        }.toMutableList()

        val newStrikerId: String
        val needsNewBatter: Boolean
        if (newWickets < 10) {
            if (newBatterName.isNotBlank()) {
                val created = CricketBatter(
                    id = newId("bat"),
                    name = newBatterName.trim(),
                    teamIndex = inn.battingTeamIndex
                )
                updatedBattersMutable.add(created)
                newStrikerId = created.id
                needsNewBatter = false
            } else {
                newStrikerId = ""
                needsNewBatter = true
            }
        } else {
            newStrikerId = inn.strikerId
            needsNewBatter = false
        }

        val updatedBowlers = inn.bowlers.map { bw ->
            if (bw.id == inn.currentBowlerId) {
                bw.copy(
                    legalBalls = bw.legalBalls + 1,
                    runsConceded = bw.runsConceded + runsBeforeWicket,
                    wickets = bw.wickets + if (creditBowlerWicket) 1 else 0
                )
            } else bw
        }

        val token = if (runsBeforeWicket > 0) "W+$runsBeforeWicket" else "W"
        val updatedInnings = inn.copy(
            runs = inn.runs + runsBeforeWicket,
            wickets = newWickets,
            legalBalls = newLegalBalls,
            currentOverBalls = if (isOverComplete) listOf(token) else inn.currentOverBalls + token,
            currentOverRuns = if (isOverComplete) 0 else inn.currentOverRuns + runsBeforeWicket,
            strikerId = if (isOverComplete && !needsNewBatter) inn.nonStrikerId else newStrikerId,
            nonStrikerId = if (isOverComplete && !needsNewBatter) newStrikerId else inn.nonStrikerId,
            batters = updatedBattersMutable,
            bowlers = updatedBowlers
        )

        val finalized = finalizeInningsState(
            match = match,
            baseState = state.copy(needsNewBatter = needsNewBatter),
            updatedInnings = updatedInnings,
            overCompleted = isOverComplete
        )

        val outName = outBatter?.name ?: "ব্যাটার"
        return ScoringResult(
            match = finalized,
            event = TimelineEvent(
                id = newId("ev"),
                badge = "W",
                title = "উইকেট! $outName (${dismissalType.labelBn})",
                subtitle = "$dismissalDesc • ওভার $overLabel",
                teamIndex = inn.battingTeamIndex,
                kind = "WICKET"
            ),
            alert = BroadcastAlert(
                type = BroadcastAlertType.WICKET,
                title = "উইকেট! WICKET",
                subtitle = "$outName (${outBatter?.runs ?: 0})",
                timestampMs = System.currentTimeMillis()
            )
        )
    }

    fun swapStrike(match: ActiveMatch): ActiveMatch {
        val state = match.cricket ?: return match
        val inn = state.activeInnings
        val swapped = inn.copy(strikerId = inn.nonStrikerId, nonStrikerId = inn.strikerId)
        return updateActiveInnings(match, state, swapped)
    }

    fun setBowler(match: ActiveMatch, bowlerName: String): ActiveMatch {
        val state = match.cricket ?: return match
        val trimmed = bowlerName.trim()
        if (trimmed.isEmpty()) return match
        val inn = state.activeInnings
        val existing = inn.bowlers.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }
        val updatedBowlers: List<CricketBowler>
        val chosenId: String
        if (existing != null) {
            updatedBowlers = inn.bowlers
            chosenId = existing.id
        } else {
            val created = CricketBowler(
                id = newId("bowl"),
                name = trimmed,
                teamIndex = if (inn.battingTeamIndex == 0) 1 else 0
            )
            updatedBowlers = inn.bowlers + created
            chosenId = created.id
        }
        val updatedInnings = inn.copy(currentBowlerId = chosenId, bowlers = updatedBowlers)
        return updateActiveInnings(match, state.copy(needsNewBowler = false), updatedInnings)
    }

    fun setNewBatter(match: ActiveMatch, batterName: String): ActiveMatch {
        val state = match.cricket ?: return match
        val trimmed = batterName.trim()
        if (trimmed.isEmpty()) return match
        val inn = state.activeInnings
        val created = CricketBatter(
            id = newId("bat"),
            name = trimmed,
            teamIndex = inn.battingTeamIndex
        )
        val updatedInnings = inn.copy(
            strikerId = created.id,
            batters = inn.batters + created
        )
        return updateActiveInnings(match, state.copy(needsNewBatter = false), updatedInnings)
    }

    fun startSecondInnings(
        match: ActiveMatch,
        strikerName: String,
        nonStrikerName: String,
        bowlerName: String
    ): ScoringResult {
        val state = match.cricket ?: return ScoringResult(match)
        val first = state.firstInnings
        val secondBattingTeam = if (first.battingTeamIndex == 0) 1 else 0
        val target = first.runs + 1

        val sId = newId("bat")
        val nsId = newId("bat")
        val bwId = newId("bowl")
        val secondInnings = CricketInningsState(
            battingTeamIndex = secondBattingTeam,
            targetRuns = target,
            strikerId = sId,
            nonStrikerId = nsId,
            currentBowlerId = bwId,
            batters = listOf(
                CricketBatter(id = sId, name = strikerName.ifBlank { "ওপেনার ১" }, teamIndex = secondBattingTeam),
                CricketBatter(id = nsId, name = nonStrikerName.ifBlank { "ওপেনার ২" }, teamIndex = secondBattingTeam)
            ),
            bowlers = listOf(
                CricketBowler(id = bwId, name = bowlerName.ifBlank { "বোলার ১" }, teamIndex = first.battingTeamIndex)
            )
        )
        val updatedState = state.copy(
            currentInningsNumber = 2,
            secondInnings = secondInnings,
            needsNewBatter = false,
            needsNewBowler = false,
            inningsPromptReady = false
        )
        val chasingTeamName = if (secondBattingTeam == 0) match.teamAName else match.teamBName
        return ScoringResult(
            match = match.copy(cricket = updatedState, updatedAtMs = System.currentTimeMillis()),
            event = TimelineEvent(
                id = newId("ev"),
                badge = "2ND",
                title = "দ্বিতীয় ইনিংস শুরু • লক্ষ্য $target রান",
                subtitle = "$chasingTeamName ব্যাটিং করছে",
                teamIndex = secondBattingTeam,
                kind = "INFO"
            ),
            alert = BroadcastAlert(
                type = BroadcastAlertType.INNINGS_END,
                title = "টার্গেট $target রান",
                subtitle = chasingTeamName,
                timestampMs = System.currentTimeMillis()
            )
        )
    }

    private fun finalizeInningsState(
        match: ActiveMatch,
        baseState: CricketMatchState,
        updatedInnings: CricketInningsState,
        overCompleted: Boolean
    ): ActiveMatch {
        val oversUp = updatedInnings.legalBalls >= baseState.totalOvers * 6
        val allOut = updatedInnings.wickets >= 10
        val targetReached = updatedInnings.targetRuns != null && updatedInnings.runs >= updatedInnings.targetRuns

        var status = match.status
        var resultSummary = baseState.resultSummary
        var inningsPromptReady = false
        var needsNewBowler = overCompleted && !oversUp && !allOut && !targetReached

        if (baseState.currentInningsNumber == 1 && (oversUp || allOut)) {
            inningsPromptReady = true
            needsNewBowler = false
        } else if (baseState.currentInningsNumber == 2 && (targetReached || oversUp || allOut)) {
            status = MatchStatus.FINISHED
            needsNewBowler = false
            val first = baseState.firstInnings
            val firstTeam = if (first.battingTeamIndex == 0) match.teamAName else match.teamBName
            val secondTeam = if (updatedInnings.battingTeamIndex == 0) match.teamAName else match.teamBName
            resultSummary = when {
                updatedInnings.runs > first.runs -> "$secondTeam জয়ী ${10 - updatedInnings.wickets} উইকেটে"
                updatedInnings.runs < first.runs -> "$firstTeam জয়ী ${first.runs - updatedInnings.runs} রানে"
                else -> "ম্যাচ টাই হয়েছে!"
            }
        }

        val updatedState = if (baseState.currentInningsNumber == 1) {
            baseState.copy(
                firstInnings = updatedInnings,
                needsNewBowler = needsNewBowler,
                inningsPromptReady = inningsPromptReady,
                resultSummary = resultSummary
            )
        } else {
            baseState.copy(
                secondInnings = updatedInnings,
                needsNewBowler = needsNewBowler,
                inningsPromptReady = false,
                resultSummary = resultSummary
            )
        }

        return match.copy(
            status = status,
            cricket = updatedState,
            updatedAtMs = System.currentTimeMillis()
        )
    }

    private fun updateActiveInnings(
        match: ActiveMatch,
        state: CricketMatchState,
        innings: CricketInningsState
    ): ActiveMatch {
        val nextState = if (state.currentInningsNumber == 1) {
            state.copy(firstInnings = innings)
        } else {
            state.copy(secondInnings = innings)
        }
        return match.copy(cricket = nextState, updatedAtMs = System.currentTimeMillis())
    }

    fun makeShortCode(name: String, fallback: String): String {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return fallback
        val ascii = cleaned.filter { it.isLetterOrDigit() && it.code < 128 }
        return if (ascii.length >= 3) ascii.take(3).uppercase() else cleaned.take(3).uppercase()
    }

    private fun newId(prefix: String): String = "${prefix}_${UUID.randomUUID().toString().take(8)}"
}
