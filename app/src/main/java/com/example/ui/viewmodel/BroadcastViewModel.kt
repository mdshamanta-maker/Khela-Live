package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.StreamPreferences
import com.example.data.model.ActiveMatch
import com.example.data.model.BroadcastAlert
import com.example.data.model.DismissalType
import com.example.data.model.FootballHalf
import com.example.data.model.LogoSlotConfig
import com.example.data.model.OverlayPosition
import com.example.data.model.ReplayState
import com.example.data.model.SportType
import com.example.data.model.StreamConnectionState
import com.example.data.model.StreamSettings
import com.example.data.model.TimelineEvent
import com.example.data.repository.MatchRepository
import com.example.domain.CricketScoringEngine
import com.example.domain.FootballScoringEngine
import com.example.domain.ScoringResult
import com.example.streaming.LoadedLogos
import com.example.streaming.LogoStorage
import com.example.streaming.ScoreboardOverlayRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab {
    HOME,
    STUDIO,
    SCORER,
    FACEBOOK
}

data class StreamRuntimeState(
    val connectionState: StreamConnectionState = StreamConnectionState.IDLE,
    val statusMessage: String = "প্রস্তুত • লাইভ শুরু করতে ট্যাপ করুন",
    val bitrateKbps: Long = 0L,
    val durationSeconds: Int = 0,
    val isMuted: Boolean = false,
    val isTorchOn: Boolean = false,
    val isOverlayEnabled: Boolean = true
) {
    val durationText: String
        get() {
            val h = durationSeconds / 3600
            val m = (durationSeconds % 3600) / 60
            val s = durationSeconds % 60
            return if (h > 0) "%02d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
        }
}

private data class UndoSnapshot(
    val match: ActiveMatch,
    val addedEventId: String?
)

class BroadcastViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = MatchRepository(database.matchDao())
    private val streamPrefs = StreamPreferences(application)
    private val overlayRenderer = ScoreboardOverlayRenderer(application)

    val savedMatches: StateFlow<List<ActiveMatch>> = repository.allMatches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentTab = MutableStateFlow(AppTab.HOME)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _activeMatch = MutableStateFlow<ActiveMatch?>(null)
    val activeMatch: StateFlow<ActiveMatch?> = _activeMatch.asStateFlow()

    private val _streamSettings = MutableStateFlow(streamPrefs.load())
    val streamSettings: StateFlow<StreamSettings> = _streamSettings.asStateFlow()

    private val _streamRuntime = MutableStateFlow(StreamRuntimeState())
    val streamRuntime: StateFlow<StreamRuntimeState> = _streamRuntime.asStateFlow()

    private val _activeAlert = MutableStateFlow<BroadcastAlert?>(null)
    val activeAlert: StateFlow<BroadcastAlert?> = _activeAlert.asStateFlow()

    private val _overlayBitmap = MutableStateFlow<Bitmap?>(null)
    val overlayBitmap: StateFlow<Bitmap?> = _overlayBitmap.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _replayState = MutableStateFlow(ReplayState())
    val replayState: StateFlow<ReplayState> = _replayState.asStateFlow()

    private var loadedLogos = LoadedLogos()
    private val replayFrameBuffer = ArrayDeque<Bitmap>()
    private var activeReplayFrame: Bitmap? = null
    private val maxBufferedFrames = 25 // ~10s at 400ms interval

    private val undoStack = ArrayDeque<UndoSnapshot>()
    private var footballClockJob: Job? = null
    private var streamTimerJob: Job? = null
    private var alertClearJob: Job? = null
    private var replayJob: Job? = null

    init {
        reloadLogosFromDisk()
        refreshOverlayBitmap()
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun updateStreamSettings(settings: StreamSettings) {
        _streamSettings.value = settings
        streamPrefs.save(settings)
        refreshOverlayBitmap()
        _toastMessage.value = "ফেসবুক লাইভ সেটিংস সংরক্ষিত হয়েছে"
    }

    fun toggleOverlayEnabled() {
        _streamRuntime.value = _streamRuntime.value.copy(
            isOverlayEnabled = !_streamRuntime.value.isOverlayEnabled
        )
        refreshOverlayBitmap()
    }

    fun toggleAllLogos() {
        val current = _streamSettings.value
        val updated = current.copy(showLogosOnStream = !current.showLogosOnStream)
        _streamSettings.value = updated
        streamPrefs.save(updated)
        refreshOverlayBitmap()
    }

    fun saveLogoFromUri(slotIndex: Int, uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                LogoStorage.saveLogoFromUri(getApplication(), slotIndex, uri)
            }
            if (savedPath == null) {
                _toastMessage.value = "লোগো লোড করা যায়নি"
                return@launch
            }
            val current = _streamSettings.value
            val updated = when (slotIndex) {
                0 -> current.copy(logoTopLeft = LogoSlotConfig(savedPath, true, "বাম কর্নার"))
                1 -> current.copy(logoTopRight = LogoSlotConfig(savedPath, true, "ডান কর্নার"))
                else -> current.copy(logoThird = LogoSlotConfig(savedPath, true, "৩য় স্পনসর লোগো"))
            }
            _streamSettings.value = updated
            streamPrefs.save(updated)
            reloadLogosFromDisk()
            refreshOverlayBitmap()
            _toastMessage.value = "লোগো যুক্ত হয়েছে!"
        }
    }

    fun toggleLogoSlot(slotIndex: Int, enabled: Boolean) {
        val current = _streamSettings.value
        val updated = when (slotIndex) {
            0 -> current.copy(logoTopLeft = current.logoTopLeft.copy(enabled = enabled))
            1 -> current.copy(logoTopRight = current.logoTopRight.copy(enabled = enabled))
            else -> current.copy(logoThird = current.logoThird.copy(enabled = enabled))
        }
        _streamSettings.value = updated
        streamPrefs.save(updated)
        refreshOverlayBitmap()
    }

    fun removeLogoSlot(slotIndex: Int) {
        val current = _streamSettings.value
        val pathToDelete = when (slotIndex) {
            0 -> current.logoTopLeft.filePath
            1 -> current.logoTopRight.filePath
            else -> current.logoThird.filePath
        }
        LogoStorage.deleteLogo(pathToDelete)
        val updated = when (slotIndex) {
            0 -> current.copy(logoTopLeft = LogoSlotConfig(label = "বাম কর্নার"))
            1 -> current.copy(logoTopRight = LogoSlotConfig(label = "ডান কর্নার"))
            else -> current.copy(logoThird = LogoSlotConfig(label = "৩য় স্পনসর লোগো"))
        }
        _streamSettings.value = updated
        streamPrefs.save(updated)
        reloadLogosFromDisk()
        refreshOverlayBitmap()
        _toastMessage.value = "লোগো মুছে ফেলা হয়েছে"
    }

    fun updateLogoScale(scale: Float) {
        val updated = _streamSettings.value.copy(logoSizeScale = scale.coerceIn(0.7f, 1.5f))
        _streamSettings.value = updated
        streamPrefs.save(updated)
        refreshOverlayBitmap()
    }

    fun toggleLogoBackdrop() {
        val updated = _streamSettings.value.copy(showLogoBackdrop = !_streamSettings.value.showLogoBackdrop)
        _streamSettings.value = updated
        streamPrefs.save(updated)
        refreshOverlayBitmap()
    }

    private fun reloadLogosFromDisk() {
        val s = _streamSettings.value
        loadedLogos = LoadedLogos(
            topLeft = LogoStorage.loadLogoBitmap(s.logoTopLeft.filePath),
            topRight = LogoStorage.loadLogoBitmap(s.logoTopRight.filePath),
            third = LogoStorage.loadLogoBitmap(s.logoThird.filePath)
        )
    }

    fun addReplayFrame(frame: Bitmap) {
        if (_replayState.value.isPlaying) {
            frame.recycle()
            return
        }
        synchronized(replayFrameBuffer) {
            replayFrameBuffer.addLast(frame)
            while (replayFrameBuffer.size > maxBufferedFrames) {
                val dropped = replayFrameBuffer.removeFirst()
                if (!dropped.isRecycled) dropped.recycle()
            }
            val count = replayFrameBuffer.size
            if (count != _replayState.value.bufferedFrameCount) {
                _replayState.value = _replayState.value.copy(bufferedFrameCount = count)
            }
        }
    }

    fun startTenSecondReplay(slowMotion: Boolean = false) {
        if (_replayState.value.isPlaying) {
            stopReplay()
            return
        }
        val snapshotFrames: List<Bitmap> = synchronized(replayFrameBuffer) {
            val copy = replayFrameBuffer.filter { !it.isRecycled }
            if (slowMotion && copy.size > 12) copy.takeLast(12) else copy
        }
        val (headline, detail) = buildLastMomentSummary(_activeMatch.value)
        val totalMs = 10_000L
        val hasVideoFrames = snapshotFrames.isNotEmpty()

        replayJob?.cancel()
        replayJob = viewModelScope.launch {
            val stepMs = if (hasVideoFrames) (totalMs / snapshotFrames.size).coerceIn(180L, 1000L) else 250L
            val totalSteps = (totalMs / stepMs).toInt().coerceAtLeast(1)

            for (step in 0 until totalSteps) {
                val elapsedMs = step * stepMs
                val remainingSec = (((totalMs - elapsedMs) + 999L) / 1000L).toInt().coerceIn(0, 10)
                val progress = elapsedMs.toFloat() / totalMs.toFloat()
                if (hasVideoFrames) {
                    val frameIndex = ((step.toFloat() / totalSteps) * snapshotFrames.size).toInt()
                        .coerceIn(0, snapshotFrames.lastIndex)
                    activeReplayFrame = snapshotFrames[frameIndex]
                } else {
                    activeReplayFrame = null
                }
                _replayState.value = ReplayState(
                    isPlaying = true,
                    remainingSeconds = remainingSec,
                    totalSeconds = 10,
                    progress = progress,
                    isVideoFrameReplay = hasVideoFrames,
                    headline = headline,
                    detail = detail,
                    bufferedFrameCount = snapshotFrames.size,
                    isSlowMotion = slowMotion
                )
                refreshOverlayBitmap()
                delay(stepMs)
            }
            stopReplay()
        }
        if (!hasVideoFrames) {
            _toastMessage.value = "ক্যামেরা ফ্রেম এখনো জমা হয়নি • স্কোর কার্ড রিপ্লে চলছে (১০ সে.)"
        }
    }

    fun stopReplay() {
        replayJob?.cancel()
        replayJob = null
        activeReplayFrame = null
        val buffered = synchronized(replayFrameBuffer) { replayFrameBuffer.size }
        _replayState.value = ReplayState(isPlaying = false, bufferedFrameCount = buffered)
        refreshOverlayBitmap()
    }

    private fun buildLastMomentSummary(match: ActiveMatch?): Pair<String, String> {
        if (match == null) return "১০ সেকেন্ডের রিপ্লে" to "খেলা লাইভ ব্রডকাস্ট"
        val lastEvent = match.events.firstOrNull()
        return when (match.sport) {
            SportType.CRICKET -> {
                val inn = match.cricket?.activeInnings
                val overStr = inn?.currentOverBalls?.takeLast(6)?.joinToString("  ").orEmpty()
                if (lastEvent != null) {
                    lastEvent.title to (if (overStr.isNotBlank()) "এই ওভার: $overStr" else lastEvent.subtitle)
                } else {
                    "ওভার ${inn?.oversText ?: "0.0"} রিপ্লে" to (if (overStr.isNotBlank()) overStr else match.shortSummaryLine)
                }
            }
            SportType.FOOTBALL -> {
                if (lastEvent != null) {
                    lastEvent.title to "${lastEvent.subtitle} • স্কোর ${match.shortSummaryLine}"
                } else {
                    "ম্যাচ রিপ্লে" to match.shortSummaryLine
                }
            }
        }
    }

    fun toggleOverlayPosition() {
        val next = if (_streamSettings.value.overlayPosition == OverlayPosition.BOTTOM) {
            OverlayPosition.TOP
        } else OverlayPosition.BOTTOM
        val updated = _streamSettings.value.copy(overlayPosition = next)
        _streamSettings.value = updated
        streamPrefs.save(updated)
        refreshOverlayBitmap()
    }

    fun toggleMute() {
        _streamRuntime.value = _streamRuntime.value.copy(isMuted = !_streamRuntime.value.isMuted)
    }

    fun setTorch(enabled: Boolean) {
        _streamRuntime.value = _streamRuntime.value.copy(isTorchOn = enabled)
    }

    fun onStreamStateChanged(state: StreamConnectionState, message: String) {
        _streamRuntime.value = _streamRuntime.value.copy(
            connectionState = state,
            statusMessage = message
        )
        if (state == StreamConnectionState.LIVE) {
            startStreamTimer()
        } else if (state == StreamConnectionState.IDLE || state == StreamConnectionState.ERROR) {
            stopStreamTimer()
        }
    }

    fun onBitrateUpdate(kbps: Long) {
        _streamRuntime.value = _streamRuntime.value.copy(bitrateKbps = kbps)
    }

    private fun startStreamTimer() {
        if (streamTimerJob?.isActive == true) return
        streamTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _streamRuntime.value = _streamRuntime.value.copy(
                    durationSeconds = _streamRuntime.value.durationSeconds + 1
                )
            }
        }
    }

    private fun stopStreamTimer() {
        streamTimerJob?.cancel()
        streamTimerJob = null
        _streamRuntime.value = _streamRuntime.value.copy(durationSeconds = 0, bitrateKbps = 0L)
    }

    // Match Lifecycle
    fun createCricketMatch(
        tournamentTitle: String,
        venue: String,
        teamAName: String,
        teamBName: String,
        overs: Int,
        battingFirstTeamIndex: Int,
        strikerName: String,
        nonStrikerName: String,
        bowlerName: String
    ) {
        viewModelScope.launch {
            stopFootballClock()
            undoStack.clear()
            val match = CricketScoringEngine.createNewMatch(
                tournamentTitle = tournamentTitle.ifBlank { _streamSettings.value.tournamentTitle },
                venue = venue,
                teamAName = teamAName,
                teamAShort = CricketScoringEngine.makeShortCode(teamAName, "DHK"),
                teamBName = teamBName,
                teamBShort = CricketScoringEngine.makeShortCode(teamBName, "CTG"),
                totalOvers = overs,
                battingFirstTeamIndex = battingFirstTeamIndex,
                strikerName = strikerName,
                nonStrikerName = nonStrikerName,
                bowlerName = bowlerName
            )
            val savedId = repository.saveMatch(match)
            val persisted = match.copy(id = savedId)
            _activeMatch.value = persisted
            _currentTab.value = AppTab.SCORER
            refreshOverlayBitmap()
        }
    }

    fun createFootballMatch(
        tournamentTitle: String,
        venue: String,
        teamAName: String,
        teamBName: String
    ) {
        viewModelScope.launch {
            stopFootballClock()
            undoStack.clear()
            val match = FootballScoringEngine.createNewMatch(
                tournamentTitle = tournamentTitle.ifBlank { _streamSettings.value.tournamentTitle },
                venue = venue,
                teamAName = teamAName,
                teamAShort = CricketScoringEngine.makeShortCode(teamAName, "TMA"),
                teamBName = teamBName,
                teamBShort = CricketScoringEngine.makeShortCode(teamBName, "TMB")
            )
            val savedId = repository.saveMatch(match)
            val persisted = match.copy(id = savedId)
            _activeMatch.value = persisted
            _currentTab.value = AppTab.SCORER
            refreshOverlayBitmap()
        }
    }

    fun openMatch(matchId: Long, goToStudio: Boolean = false) {
        viewModelScope.launch {
            stopFootballClock()
            undoStack.clear()
            val full = repository.loadFullMatch(matchId) ?: return@launch
            _activeMatch.value = full
            _currentTab.value = if (goToStudio) AppTab.STUDIO else AppTab.SCORER
            refreshOverlayBitmap()
        }
    }

    fun deleteMatch(matchId: Long) {
        viewModelScope.launch {
            repository.deleteMatch(matchId)
            if (_activeMatch.value?.id == matchId) {
                stopFootballClock()
                _activeMatch.value = null
                refreshOverlayBitmap()
            }
            _toastMessage.value = "ম্যাচ মুছে ফেলা হয়েছে"
        }
    }

    // Cricket Actions
    fun cricketAddRuns(runs: Int) {
        val current = _activeMatch.value ?: return
        applyScoringResult(current, CricketScoringEngine.recordLegalRuns(current, runs))
    }

    fun cricketAddWide(extraRuns: Int = 0) {
        val current = _activeMatch.value ?: return
        applyScoringResult(current, CricketScoringEngine.recordWide(current, extraRuns))
    }

    fun cricketAddNoBall(batRuns: Int = 0) {
        val current = _activeMatch.value ?: return
        applyScoringResult(current, CricketScoringEngine.recordNoBall(current, batRuns))
    }

    fun cricketAddBye(runs: Int, isLegBye: Boolean) {
        val current = _activeMatch.value ?: return
        applyScoringResult(current, CricketScoringEngine.recordByeOrLegBye(current, runs, isLegBye))
    }

    fun cricketAddWicket(
        type: DismissalType,
        fielderName: String,
        newBatterName: String,
        runsBeforeWicket: Int
    ) {
        val current = _activeMatch.value ?: return
        applyScoringResult(
            current,
            CricketScoringEngine.recordWicket(current, type, fielderName, newBatterName, runsBeforeWicket)
        )
    }

    fun cricketSwapStrike() {
        val current = _activeMatch.value ?: return
        val updated = CricketScoringEngine.swapStrike(current)
        persistMatch(updated)
    }

    fun cricketSetBowler(name: String) {
        val current = _activeMatch.value ?: return
        val updated = CricketScoringEngine.setBowler(current, name)
        persistMatch(updated)
    }

    fun cricketSetNewBatter(name: String) {
        val current = _activeMatch.value ?: return
        val updated = CricketScoringEngine.setNewBatter(current, name)
        persistMatch(updated)
    }

    fun cricketStartSecondInnings(strikerName: String, nonStrikerName: String, bowlerName: String) {
        val current = _activeMatch.value ?: return
        applyScoringResult(
            current,
            CricketScoringEngine.startSecondInnings(current, strikerName, nonStrikerName, bowlerName)
        )
    }

    // Football Actions
    fun footballToggleClock() {
        val current = _activeMatch.value ?: return
        val fb = current.football ?: return
        if (fb.isClockRunning) {
            stopFootballClock()
        } else {
            val started = current.copy(football = fb.copy(isClockRunning = true))
            _activeMatch.value = started
            refreshOverlayBitmap()
            footballClockJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    val m = _activeMatch.value ?: break
                    val f = m.football ?: break
                    if (!f.isClockRunning) break
                    val ticked = m.copy(football = f.copy(elapsedSeconds = f.elapsedSeconds + 1))
                    _activeMatch.value = ticked
                    if ((f.elapsedSeconds + 1) % 5 == 0) {
                        repository.saveMatch(ticked)
                    }
                    refreshOverlayBitmap()
                }
            }
        }
    }

    private fun stopFootballClock() {
        footballClockJob?.cancel()
        footballClockJob = null
        val current = _activeMatch.value ?: return
        val fb = current.football ?: return
        if (fb.isClockRunning) {
            val stopped = current.copy(football = fb.copy(isClockRunning = false))
            _activeMatch.value = stopped
            viewModelScope.launch { repository.saveMatch(stopped) }
            refreshOverlayBitmap()
        }
    }

    fun footballSetHalf(half: FootballHalf) {
        val current = _activeMatch.value ?: return
        val updated = FootballScoringEngine.setHalf(current, half)
        if (half == FootballHalf.HALF_TIME || half == FootballHalf.FULL_TIME) {
            footballClockJob?.cancel()
            footballClockJob = null
        }
        persistMatch(updated)
    }

    fun footballAddAddedMinute() {
        val current = _activeMatch.value ?: return
        val fb = current.football ?: return
        persistMatch(current.copy(football = fb.copy(addedMinutes = (fb.addedMinutes + 1).coerceAtMost(15))))
    }

    fun footballRecordGoal(teamIndex: Int, scorerName: String) {
        val current = _activeMatch.value ?: return
        applyScoringResult(current, FootballScoringEngine.recordGoal(current, teamIndex, scorerName))
    }

    fun footballRecordYellow(teamIndex: Int, playerName: String) {
        val current = _activeMatch.value ?: return
        applyScoringResult(current, FootballScoringEngine.recordYellowCard(current, teamIndex, playerName))
    }

    fun footballRecordRed(teamIndex: Int, playerName: String) {
        val current = _activeMatch.value ?: return
        applyScoringResult(current, FootballScoringEngine.recordRedCard(current, teamIndex, playerName))
    }

    fun footballRecordCorner(teamIndex: Int) {
        val current = _activeMatch.value ?: return
        applyScoringResult(current, FootballScoringEngine.recordCorner(current, teamIndex))
    }

    fun footballRecordFoul(teamIndex: Int) {
        val current = _activeMatch.value ?: return
        applyScoringResult(current, FootballScoringEngine.recordFoul(current, teamIndex))
    }

    fun footballRecordShot(teamIndex: Int) {
        val current = _activeMatch.value ?: return
        applyScoringResult(current, FootballScoringEngine.recordShot(current, teamIndex))
    }

    fun undoLastAction() {
        val snapshot = undoStack.removeLastOrNull() ?: run {
            _toastMessage.value = "আনডু করার মতো কিছু নেই"
            return
        }
        viewModelScope.launch {
            snapshot.addedEventId?.let { repository.removeEvent(it) }
            repository.saveMatch(snapshot.match)
            _activeMatch.value = snapshot.match
            refreshOverlayBitmap()
            _toastMessage.value = "শেষ এন্ট্রি বাতিল হয়েছে"
        }
    }

    private fun applyScoringResult(previous: ActiveMatch, result: ScoringResult) {
        undoStack.addLast(UndoSnapshot(previous, result.event?.id))
        if (undoStack.size > 30) undoStack.removeFirst()

        val updatedEvents: List<TimelineEvent> = if (result.event != null) {
            listOf(result.event) + previous.events
        } else previous.events

        val nextMatch = result.match.copy(events = updatedEvents)
        _activeMatch.value = nextMatch

        viewModelScope.launch {
            repository.saveMatch(nextMatch)
            result.event?.let { repository.addEvent(nextMatch.id, it) }
        }

        if (result.alert != null) {
            showTransientAlert(result.alert)
        } else {
            refreshOverlayBitmap()
        }
    }

    private fun persistMatch(match: ActiveMatch) {
        _activeMatch.value = match
        refreshOverlayBitmap()
        viewModelScope.launch { repository.saveMatch(match) }
    }

    private fun showTransientAlert(alert: BroadcastAlert) {
        _activeAlert.value = alert
        refreshOverlayBitmap()
        alertClearJob?.cancel()
        alertClearJob = viewModelScope.launch {
            delay(4000L)
            _activeAlert.value = null
            refreshOverlayBitmap()
        }
    }

    private fun refreshOverlayBitmap() {
        val settings = _streamSettings.value
        val bitmap = overlayRenderer.renderOverlayBitmap(
            width = settings.quality.width,
            height = settings.quality.height,
            match = _activeMatch.value,
            settings = settings,
            alert = _activeAlert.value,
            logos = loadedLogos,
            replayState = _replayState.value,
            replayFrame = activeReplayFrame
        )
        _overlayBitmap.value = bitmap
    }

    override fun onCleared() {
        super.onCleared()
        footballClockJob?.cancel()
        streamTimerJob?.cancel()
        alertClearJob?.cancel()
        replayJob?.cancel()
        synchronized(replayFrameBuffer) {
            replayFrameBuffer.forEach { if (!it.isRecycled) it.recycle() }
            replayFrameBuffer.clear()
        }
    }
}
