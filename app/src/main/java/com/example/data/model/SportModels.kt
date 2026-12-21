package com.example.data.model

enum class SportType(val labelBn: String) {
    CRICKET("ক্রিকেট"),
    FOOTBALL("ফুটবল")
}

enum class MatchStatus(val labelBn: String) {
    LIVE("লাইভ"),
    FINISHED("সমাপ্ত")
}

enum class StreamDestination(val labelBn: String, val defaultServerUrl: String) {
    FACEBOOK("Facebook Live", "rtmps://live-api-s.facebook.com:443/rtmp/"),
    YOUTUBE("YouTube Live", "rtmp://a.rtmp.youtube.com/live2/"),
    CUSTOM("Custom RTMP/RTMPS", "")
}

enum class VideoQualityPreset(
    val labelBn: String,
    val width: Int,
    val height: Int,
    val defaultBitrateKbps: Int
) {
    SD_480P("480p (কম ডেটা)", 854, 480, 1500),
    HD_720P("720p HD (সেরা)", 1280, 720, 2800),
    FHD_1080P("1080p Full HD", 1920, 1080, 4200)
}

enum class OverlayPosition(val labelBn: String) {
    BOTTOM("নিচে"),
    TOP("উপরে")
}

enum class DismissalType(val labelBn: String, val shortCode: String) {
    BOWLED("বোল্ড", "b"),
    CAUGHT("ক্যাচ আউট", "c"),
    LBW("এলবিডব্লিউ", "lbw"),
    RUN_OUT("রান আউট", "run out"),
    STUMPED("স্টাম্পড", "st"),
    HIT_WICKET("হিট উইকেট", "hw")
}

enum class StreamConnectionState {
    IDLE,
    CONNECTING,
    LIVE,
    ERROR
}

enum class BroadcastAlertType {
    NONE,
    FOUR,
    SIX,
    WICKET,
    GOAL,
    YELLOW_CARD,
    RED_CARD,
    INNINGS_END
}

data class BroadcastAlert(
    val type: BroadcastAlertType = BroadcastAlertType.NONE,
    val title: String = "",
    val subtitle: String = "",
    val timestampMs: Long = 0L
)

data class LogoSlotConfig(
    val filePath: String = "",
    val enabled: Boolean = true,
    val label: String = ""
) {
    val hasLogo: Boolean
        get() = filePath.isNotBlank()
}

data class ReplayState(
    val isPlaying: Boolean = false,
    val remainingSeconds: Int = 0,
    val totalSeconds: Int = 10,
    val progress: Float = 0f,
    val isVideoFrameReplay: Boolean = false,
    val headline: String = "",
    val detail: String = "",
    val bufferedFrameCount: Int = 0,
    val isSlowMotion: Boolean = false
)

data class StreamSettings(
    val destination: StreamDestination = StreamDestination.FACEBOOK,
    val serverUrl: String = StreamDestination.FACEBOOK.defaultServerUrl,
    val streamKey: String = "",
    val quality: VideoQualityPreset = VideoQualityPreset.HD_720P,
    val fps: Int = 30,
    val bitrateKbps: Int = 2800,
    val tournamentTitle: String = "স্থানীয় চ্যাম্পিয়নশিপ কাপ",
    val channelName: String = "খেলা লাইভ",
    val showTickerOnStream: Boolean = true,
    val overlayPosition: OverlayPosition = OverlayPosition.BOTTOM,
    val logoTopLeft: LogoSlotConfig = LogoSlotConfig(label = "বাম কর্নার"),
    val logoTopRight: LogoSlotConfig = LogoSlotConfig(label = "ডান কর্নার"),
    val logoThird: LogoSlotConfig = LogoSlotConfig(label = "৩য় স্পনসর লোগো"),
    val logoSizeScale: Float = 1.0f, // 0.7f .. 1.5f
    val showLogoBackdrop: Boolean = true,
    val showLogosOnStream: Boolean = true
) {
    val fullRtmpUrl: String
        get() {
            val base = serverUrl.trim()
            val key = streamKey.trim()
            if (base.isEmpty() || key.isEmpty()) return ""
            return if (base.endsWith("/")) "$base$key" else "$base/$key"
        }

    val isConfigured: Boolean
        get() = serverUrl.isNotBlank() && streamKey.isNotBlank()

    val activeLogoCount: Int
        get() = listOf(logoTopLeft, logoTopRight, logoThird).count { it.hasLogo && it.enabled }
}

data class CricketBatter(
    val id: String,
    val name: String,
    val runs: Int = 0,
    val balls: Int = 0,
    val fours: Int = 0,
    val sixes: Int = 0,
    val isOut: Boolean = false,
    val dismissalText: String = "",
    val teamIndex: Int = 0 // 0 = Team A, 1 = Team B
) {
    val strikeRate: Double
        get() = if (balls == 0) 0.0 else (runs * 100.0) / balls
}

data class CricketBowler(
    val id: String,
    val name: String,
    val legalBalls: Int = 0,
    val maidens: Int = 0,
    val runsConceded: Int = 0,
    val wickets: Int = 0,
    val teamIndex: Int = 1 // Bowling team
) {
    val oversText: String
        get() = "${legalBalls / 6}.${legalBalls % 6}"

    val economy: Double
        get() = if (legalBalls == 0) 0.0 else runsConceded / (legalBalls / 6.0)
}

data class CricketInningsState(
    val battingTeamIndex: Int = 0,
    val runs: Int = 0,
    val wickets: Int = 0,
    val legalBalls: Int = 0,
    val extrasWides: Int = 0,
    val extrasNoBalls: Int = 0,
    val extrasByes: Int = 0,
    val extrasLegByes: Int = 0,
    val targetRuns: Int? = null,
    val currentOverBalls: List<String> = emptyList(),
    val currentOverRuns: Int = 0,
    val strikerId: String = "",
    val nonStrikerId: String = "",
    val currentBowlerId: String = "",
    val batters: List<CricketBatter> = emptyList(),
    val bowlers: List<CricketBowler> = emptyList()
) {
    val oversText: String
        get() = "${legalBalls / 6}.${legalBalls % 6}"

    val totalExtras: Int
        get() = extrasWides + extrasNoBalls + extrasByes + extrasLegByes

    val crr: Double
        get() = if (legalBalls == 0) 0.0 else runs / (legalBalls / 6.0)

    val striker: CricketBatter?
        get() = batters.firstOrNull { it.id == strikerId }

    val nonStriker: CricketBatter?
        get() = batters.firstOrNull { it.id == nonStrikerId }

    val currentBowler: CricketBowler?
        get() = bowlers.firstOrNull { it.id == currentBowlerId }
}

data class CricketMatchState(
    val totalOvers: Int = 6,
    val currentInningsNumber: Int = 1,
    val firstInnings: CricketInningsState = CricketInningsState(battingTeamIndex = 0),
    val secondInnings: CricketInningsState? = null,
    val resultSummary: String = "",
    val needsNewBowler: Boolean = false,
    val needsNewBatter: Boolean = false,
    val inningsPromptReady: Boolean = false
) {
    val activeInnings: CricketInningsState
        get() = if (currentInningsNumber == 2 && secondInnings != null) secondInnings else firstInnings

    val runsNeeded: Int?
        get() = activeInnings.targetRuns?.let { maxOf(0, it - activeInnings.runs) }

    val ballsRemaining: Int
        get() = maxOf(0, totalOvers * 6 - activeInnings.legalBalls)

    val rrr: Double?
        get() {
            val need = runsNeeded ?: return null
            if (ballsRemaining <= 0) return null
            return need / (ballsRemaining / 6.0)
        }
}

enum class FootballHalf(val badge: String, val labelBn: String) {
    FIRST_HALF("1H", "প্রথমার্ধ"),
    HALF_TIME("HT", "বিরতি"),
    SECOND_HALF("2H", "দ্বিতীয়ার্ধ"),
    EXTRA_TIME("ET", "অতিরিক্ত সময়"),
    FULL_TIME("FT", "সমাপ্ত")
}

data class FootballMatchState(
    val scoreA: Int = 0,
    val scoreB: Int = 0,
    val elapsedSeconds: Int = 0,
    val addedMinutes: Int = 0,
    val half: FootballHalf = FootballHalf.FIRST_HALF,
    val isClockRunning: Boolean = false,
    val yellowCardsA: Int = 0,
    val yellowCardsB: Int = 0,
    val redCardsA: Int = 0,
    val redCardsB: Int = 0,
    val cornersA: Int = 0,
    val cornersB: Int = 0,
    val foulsA: Int = 0,
    val foulsB: Int = 0,
    val shotsA: Int = 0,
    val shotsB: Int = 0,
    val possessionA: Int = 50
) {
    val clockText: String
        get() {
            val mins = elapsedSeconds / 60
            val secs = elapsedSeconds % 60
            return "%02d:%02d".format(mins, secs)
        }

    val minuteLabel: String
        get() = "${(elapsedSeconds / 60) + 1}'"
}

data class TimelineEvent(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String = "",
    val teamIndex: Int = 0,
    val kind: String = "INFO", // FOUR, SIX, WICKET, EXTRA, RUN, GOAL, YELLOW, RED, SUB, CORNER, FOUL
    val timestampMs: Long = System.currentTimeMillis()
)

data class ActiveMatch(
    val id: Long = 0L,
    val sport: SportType = SportType.CRICKET,
    val tournamentTitle: String = "স্থানীয় চ্যাম্পিয়নশিপ কাপ",
    val venue: String = "প্রধান মাঠ",
    val teamAName: String = "ঢাকা টাইগার্স",
    val teamAShort: String = "DHK",
    val teamBName: String = "চট্টগ্রাম ভাইকিংস",
    val teamBShort: String = "CTG",
    val status: MatchStatus = MatchStatus.LIVE,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis(),
    val cricket: CricketMatchState? = null,
    val football: FootballMatchState? = null,
    val events: List<TimelineEvent> = emptyList()
) {
    val shortSummaryLine: String
        get() = when (sport) {
            SportType.CRICKET -> {
                val inn = cricket?.activeInnings
                if (inn != null) {
                    val battingCode = if (inn.battingTeamIndex == 0) teamAShort else teamBShort
                    "$battingCode ${inn.runs}/${inn.wickets} (${inn.oversText})"
                } else "0/0 (0.0)"
            }
            SportType.FOOTBALL -> {
                val fb = football
                if (fb != null) "$teamAShort ${fb.scoreA} - ${fb.scoreB} $teamBShort (${fb.half.badge})" else "0 - 0"
            }
        }
}
