package com.example.data.local

import com.example.data.model.CricketBatter
import com.example.data.model.CricketBowler
import com.example.data.model.CricketInningsState
import com.example.data.model.CricketMatchState
import com.example.data.model.FootballHalf
import com.example.data.model.FootballMatchState
import org.json.JSONArray
import org.json.JSONObject

object MatchStateCodec {

    fun encodeCricket(state: CricketMatchState): String {
        val root = JSONObject()
        root.put("totalOvers", state.totalOvers)
        root.put("currentInningsNumber", state.currentInningsNumber)
        root.put("firstInnings", encodeInnings(state.firstInnings))
        state.secondInnings?.let { root.put("secondInnings", encodeInnings(it)) }
        root.put("resultSummary", state.resultSummary)
        root.put("needsNewBowler", state.needsNewBowler)
        root.put("needsNewBatter", state.needsNewBatter)
        root.put("inningsPromptReady", state.inningsPromptReady)
        return root.toString()
    }

    fun decodeCricket(json: String): CricketMatchState {
        return runCatching {
            val root = JSONObject(json)
            CricketMatchState(
                totalOvers = root.optInt("totalOvers", 6),
                currentInningsNumber = root.optInt("currentInningsNumber", 1),
                firstInnings = decodeInnings(root.getJSONObject("firstInnings")),
                secondInnings = if (root.has("secondInnings")) decodeInnings(root.getJSONObject("secondInnings")) else null,
                resultSummary = root.optString("resultSummary", ""),
                needsNewBowler = root.optBoolean("needsNewBowler", false),
                needsNewBatter = root.optBoolean("needsNewBatter", false),
                inningsPromptReady = root.optBoolean("inningsPromptReady", false)
            )
        }.getOrElse { CricketMatchState() }
    }

    private fun encodeInnings(inn: CricketInningsState): JSONObject {
        val obj = JSONObject()
        obj.put("battingTeamIndex", inn.battingTeamIndex)
        obj.put("runs", inn.runs)
        obj.put("wickets", inn.wickets)
        obj.put("legalBalls", inn.legalBalls)
        obj.put("extrasWides", inn.extrasWides)
        obj.put("extrasNoBalls", inn.extrasNoBalls)
        obj.put("extrasByes", inn.extrasByes)
        obj.put("extrasLegByes", inn.extrasLegByes)
        if (inn.targetRuns != null) obj.put("targetRuns", inn.targetRuns)
        val overArr = JSONArray()
        inn.currentOverBalls.forEach { overArr.put(it) }
        obj.put("currentOverBalls", overArr)
        obj.put("currentOverRuns", inn.currentOverRuns)
        obj.put("strikerId", inn.strikerId)
        obj.put("nonStrikerId", inn.nonStrikerId)
        obj.put("currentBowlerId", inn.currentBowlerId)

        val battersArr = JSONArray()
        inn.batters.forEach { b ->
            battersArr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("name", b.name)
                    put("runs", b.runs)
                    put("balls", b.balls)
                    put("fours", b.fours)
                    put("sixes", b.sixes)
                    put("isOut", b.isOut)
                    put("dismissalText", b.dismissalText)
                    put("teamIndex", b.teamIndex)
                }
            )
        }
        obj.put("batters", battersArr)

        val bowlersArr = JSONArray()
        inn.bowlers.forEach { bw ->
            bowlersArr.put(
                JSONObject().apply {
                    put("id", bw.id)
                    put("name", bw.name)
                    put("legalBalls", bw.legalBalls)
                    put("maidens", bw.maidens)
                    put("runsConceded", bw.runsConceded)
                    put("wickets", bw.wickets)
                    put("teamIndex", bw.teamIndex)
                }
            )
        }
        obj.put("bowlers", bowlersArr)
        return obj
    }

    private fun decodeInnings(obj: JSONObject): CricketInningsState {
        val overArr = obj.optJSONArray("currentOverBalls") ?: JSONArray()
        val overBalls = buildList {
            for (i in 0 until overArr.length()) add(overArr.optString(i))
        }
        val battersArr = obj.optJSONArray("batters") ?: JSONArray()
        val batters = buildList {
            for (i in 0 until battersArr.length()) {
                val b = battersArr.getJSONObject(i)
                add(
                    CricketBatter(
                        id = b.optString("id"),
                        name = b.optString("name"),
                        runs = b.optInt("runs", 0),
                        balls = b.optInt("balls", 0),
                        fours = b.optInt("fours", 0),
                        sixes = b.optInt("sixes", 0),
                        isOut = b.optBoolean("isOut", false),
                        dismissalText = b.optString("dismissalText", ""),
                        teamIndex = b.optInt("teamIndex", 0)
                    )
                )
            }
        }
        val bowlersArr = obj.optJSONArray("bowlers") ?: JSONArray()
        val bowlers = buildList {
            for (i in 0 until bowlersArr.length()) {
                val bw = bowlersArr.getJSONObject(i)
                add(
                    CricketBowler(
                        id = bw.optString("id"),
                        name = bw.optString("name"),
                        legalBalls = bw.optInt("legalBalls", 0),
                        maidens = bw.optInt("maidens", 0),
                        runsConceded = bw.optInt("runsConceded", 0),
                        wickets = bw.optInt("wickets", 0),
                        teamIndex = bw.optInt("teamIndex", 1)
                    )
                )
            }
        }
        return CricketInningsState(
            battingTeamIndex = obj.optInt("battingTeamIndex", 0),
            runs = obj.optInt("runs", 0),
            wickets = obj.optInt("wickets", 0),
            legalBalls = obj.optInt("legalBalls", 0),
            extrasWides = obj.optInt("extrasWides", 0),
            extrasNoBalls = obj.optInt("extrasNoBalls", 0),
            extrasByes = obj.optInt("extrasByes", 0),
            extrasLegByes = obj.optInt("extrasLegByes", 0),
            targetRuns = if (obj.has("targetRuns")) obj.optInt("targetRuns") else null,
            currentOverBalls = overBalls,
            currentOverRuns = obj.optInt("currentOverRuns", 0),
            strikerId = obj.optString("strikerId"),
            nonStrikerId = obj.optString("nonStrikerId"),
            currentBowlerId = obj.optString("currentBowlerId"),
            batters = batters,
            bowlers = bowlers
        )
    }

    fun encodeFootball(state: FootballMatchState): String {
        return JSONObject().apply {
            put("scoreA", state.scoreA)
            put("scoreB", state.scoreB)
            put("elapsedSeconds", state.elapsedSeconds)
            put("addedMinutes", state.addedMinutes)
            put("half", state.half.name)
            put("yellowCardsA", state.yellowCardsA)
            put("yellowCardsB", state.yellowCardsB)
            put("redCardsA", state.redCardsA)
            put("redCardsB", state.redCardsB)
            put("cornersA", state.cornersA)
            put("cornersB", state.cornersB)
            put("foulsA", state.foulsA)
            put("foulsB", state.foulsB)
            put("shotsA", state.shotsA)
            put("shotsB", state.shotsB)
            put("possessionA", state.possessionA)
        }.toString()
    }

    fun decodeFootball(json: String): FootballMatchState {
        return runCatching {
            val obj = JSONObject(json)
            val halfName = obj.optString("half", FootballHalf.FIRST_HALF.name)
            val half = FootballHalf.entries.firstOrNull { it.name == halfName } ?: FootballHalf.FIRST_HALF
            FootballMatchState(
                scoreA = obj.optInt("scoreA", 0),
                scoreB = obj.optInt("scoreB", 0),
                elapsedSeconds = obj.optInt("elapsedSeconds", 0),
                addedMinutes = obj.optInt("addedMinutes", 0),
                half = half,
                isClockRunning = false,
                yellowCardsA = obj.optInt("yellowCardsA", 0),
                yellowCardsB = obj.optInt("yellowCardsB", 0),
                redCardsA = obj.optInt("redCardsA", 0),
                redCardsB = obj.optInt("redCardsB", 0),
                cornersA = obj.optInt("cornersA", 0),
                cornersB = obj.optInt("cornersB", 0),
                foulsA = obj.optInt("foulsA", 0),
                foulsB = obj.optInt("foulsB", 0),
                shotsA = obj.optInt("shotsA", 0),
                shotsB = obj.optInt("shotsB", 0),
                possessionA = obj.optInt("possessionA", 50)
            )
        }.getOrElse { FootballMatchState() }
    }
}
