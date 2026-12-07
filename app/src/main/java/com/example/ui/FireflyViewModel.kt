package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PlayerProgress
import com.example.data.ProgressRepository
import com.example.feedback.GardenAudioAndHaptics
import com.example.game.Direction
import com.example.game.GridPos
import com.example.game.HintAction
import com.example.game.LevelCatalog
import com.example.game.LevelDefinition
import com.example.game.MirrorTilt
import com.example.game.PathOutcome
import com.example.game.PathSimulator
import com.example.game.TraceResult
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BoardSnapshot(
    val arrowDirections: Map<GridPos, Direction>,
    val mirrorTilts: Map<GridPos, MirrorTilt>
)

data class GameUiState(
    val level: LevelDefinition = LevelCatalog.levels.first(),
    val arrowDirections: Map<GridPos, Direction> = LevelCatalog.levels.first().initialArrowDirections(),
    val mirrorTilts: Map<GridPos, MirrorTilt> = LevelCatalog.levels.first().initialMirrorTilts(),
    val cumulativeRotations: Map<GridPos, Float> = LevelCatalog.levels.first().initialArrowDirections()
        .mapValues { (_, dir) -> dir.degrees },
    val mirrorAngles: Map<GridPos, Float> = LevelCatalog.levels.first().initialMirrorTilts()
        .mapValues { (_, tilt) -> tilt.degrees },
    val undoStack: List<BoardSnapshot> = emptyList(),
    val movesCount: Int = 0,
    val isSimulating: Boolean = false,
    val traceResult: TraceResult? = null,
    val activeStepIndex: Int = -1,
    val isLanternLit: Boolean = false,
    val showWinSheet: Boolean = false,
    val lastEarnedStars: Int = 3,
    val isDailyChallenge: Boolean = false,
    val feedbackMessage: String? = null,
    val isErrorFeedback: Boolean = false,
    val stoppedPos: GridPos? = null,
    val hintedPos: GridPos? = null
)

class FireflyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProgressRepository(application)
    val feedback = GardenAudioAndHaptics(application)

    val progress: StateFlow<PlayerProgress> = repository.progressFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PlayerProgress()
        )

    private val _gameState = MutableStateFlow(GameUiState())
    val gameState: StateFlow<GameUiState> = _gameState.asStateFlow()

    private var simulationJob: Job? = null
    private var currentDailyDateKey: String? = null

    init {
        viewModelScope.launch {
            progress.collect { current ->
                feedback.soundEnabled = current.soundEnabled
                feedback.vibrationEnabled = current.vibrationEnabled
            }
        }
    }

    fun loadLevel(levelId: Int) {
        simulationJob?.cancel()
        val isDaily = levelId == LevelCatalog.DAILY_LEVEL_ID
        val level = if (isDaily) {
            val (dateKey, dailyLevel) = LevelCatalog.dailyPuzzleForToday()
            currentDailyDateKey = dateKey
            dailyLevel
        } else {
            currentDailyDateKey = null
            LevelCatalog.byId(levelId)
        }
        val initialArrows = level.initialArrowDirections()
        val initialMirrors = level.initialMirrorTilts()
        _gameState.value = GameUiState(
            level = level,
            arrowDirections = initialArrows,
            mirrorTilts = initialMirrors,
            cumulativeRotations = initialArrows.mapValues { (_, dir) -> dir.degrees },
            mirrorAngles = initialMirrors.mapValues { (_, tilt) -> tilt.degrees },
            undoStack = emptyList(),
            movesCount = 0,
            isSimulating = false,
            traceResult = null,
            activeStepIndex = -1,
            isLanternLit = false,
            showWinSheet = false,
            lastEarnedStars = 3,
            isDailyChallenge = isDaily,
            feedbackMessage = null,
            isErrorFeedback = false,
            stoppedPos = null,
            hintedPos = null
        )
    }

    fun rotateTile(pos: GridPos) {
        val current = _gameState.value
        if (current.isSimulating || current.showWinSheet) return

        val currentDir = current.arrowDirections[pos]
        if (currentDir != null) {
            val nextDir = currentDir.rotateClockwise()
            val updatedArrows = current.arrowDirections.toMutableMap().apply { this[pos] = nextDir }
            val prevRotation = current.cumulativeRotations[pos] ?: currentDir.degrees
            val updatedRotations = current.cumulativeRotations.toMutableMap().apply {
                this[pos] = prevRotation + 90f
            }
            feedback.onTileRotated()
            _gameState.update { state ->
                state.copy(
                    arrowDirections = updatedArrows,
                    cumulativeRotations = updatedRotations,
                    undoStack = state.undoStack + BoardSnapshot(state.arrowDirections, state.mirrorTilts),
                    movesCount = state.movesCount + 1,
                    traceResult = null,
                    activeStepIndex = -1,
                    isLanternLit = false,
                    feedbackMessage = null,
                    isErrorFeedback = false,
                    stoppedPos = null,
                    hintedPos = null
                )
            }
            return
        }

        val currentTilt = current.mirrorTilts[pos]
        if (currentTilt != null) {
            val nextTilt = currentTilt.toggle()
            val updatedMirrors = current.mirrorTilts.toMutableMap().apply { this[pos] = nextTilt }
            val prevAngle = current.mirrorAngles[pos] ?: currentTilt.degrees
            val updatedMirrorAngles = current.mirrorAngles.toMutableMap().apply {
                this[pos] = prevAngle + 90f
            }
            feedback.onTileRotated()
            _gameState.update { state ->
                state.copy(
                    mirrorTilts = updatedMirrors,
                    mirrorAngles = updatedMirrorAngles,
                    undoStack = state.undoStack + BoardSnapshot(state.arrowDirections, state.mirrorTilts),
                    movesCount = state.movesCount + 1,
                    traceResult = null,
                    activeStepIndex = -1,
                    isLanternLit = false,
                    feedbackMessage = null,
                    isErrorFeedback = false,
                    stoppedPos = null,
                    hintedPos = null
                )
            }
        }
    }

    fun undo() {
        val current = _gameState.value
        if (current.isSimulating) {
            stopSimulation()
        }
        val stack = current.undoStack
        if (stack.isEmpty()) return
        val previous = stack.last()

        val updatedRotations = current.cumulativeRotations.toMutableMap()
        previous.arrowDirections.forEach { (pos, targetDir) ->
            val currentAngle = updatedRotations[pos] ?: targetDir.degrees
            val currentMod = ((currentAngle % 360f) + 360f) % 360f
            val delta = targetDir.degrees - currentMod
            val shortestDelta = when {
                delta > 180f -> delta - 360f
                delta < -180f -> delta + 360f
                else -> delta
            }
            updatedRotations[pos] = currentAngle + shortestDelta
        }

        val updatedMirrorAngles = current.mirrorAngles.toMutableMap()
        previous.mirrorTilts.forEach { (pos, targetTilt) ->
            if (current.mirrorTilts[pos] != targetTilt) {
                val cur = updatedMirrorAngles[pos] ?: targetTilt.degrees
                updatedMirrorAngles[pos] = cur - 90f
            }
        }

        feedback.onTileRotated()

        _gameState.update { state ->
            state.copy(
                arrowDirections = previous.arrowDirections,
                mirrorTilts = previous.mirrorTilts,
                cumulativeRotations = updatedRotations,
                mirrorAngles = updatedMirrorAngles,
                undoStack = stack.dropLast(1),
                movesCount = (state.movesCount - 1).coerceAtLeast(0),
                traceResult = null,
                activeStepIndex = -1,
                isLanternLit = false,
                showWinSheet = false,
                feedbackMessage = null,
                isErrorFeedback = false,
                stoppedPos = null,
                hintedPos = null
            )
        }
    }

    fun restart() {
        simulationJob?.cancel()
        val current = _gameState.value
        val initialArrows = current.level.initialArrowDirections()
        val initialMirrors = current.level.initialMirrorTilts()
        val changed = current.arrowDirections != initialArrows || current.mirrorTilts != initialMirrors

        val updatedRotations = current.cumulativeRotations.toMutableMap()
        initialArrows.forEach { (pos, targetDir) ->
            val currentAngle = updatedRotations[pos] ?: targetDir.degrees
            val currentMod = ((currentAngle % 360f) + 360f) % 360f
            val delta = targetDir.degrees - currentMod
            val shortestDelta = when {
                delta > 180f -> delta - 360f
                delta < -180f -> delta + 360f
                else -> delta
            }
            updatedRotations[pos] = currentAngle + shortestDelta
        }

        val updatedMirrorAngles = current.mirrorAngles.toMutableMap()
        initialMirrors.forEach { (pos, targetTilt) ->
            if (current.mirrorTilts[pos] != targetTilt) {
                updatedMirrorAngles[pos] = (updatedMirrorAngles[pos] ?: targetTilt.degrees) + 90f
            }
        }

        _gameState.update { state ->
            state.copy(
                arrowDirections = initialArrows,
                mirrorTilts = initialMirrors,
                cumulativeRotations = updatedRotations,
                mirrorAngles = updatedMirrorAngles,
                undoStack = if (changed) {
                    state.undoStack + BoardSnapshot(state.arrowDirections, state.mirrorTilts)
                } else state.undoStack,
                movesCount = 0,
                isSimulating = false,
                traceResult = null,
                activeStepIndex = -1,
                isLanternLit = false,
                showWinSheet = false,
                feedbackMessage = null,
                isErrorFeedback = false,
                stoppedPos = null,
                hintedPos = null
            )
        }
    }

    fun useHint() {
        val current = _gameState.value
        if (current.isSimulating || current.showWinSheet) return

        val action = PathSimulator.findNextHintAction(
            level = current.level,
            currentArrows = current.arrowDirections,
            currentMirrors = current.mirrorTilts
        )
        if (action == null) {
            _gameState.update { state ->
                state.copy(
                    hintedPos = null,
                    feedbackMessage = "Your path is ready! Tap Test Path to guide the firefly.",
                    isErrorFeedback = false,
                    stoppedPos = null
                )
            }
            return
        }

        feedback.onHintUsed()

        when (action) {
            is HintAction.RotateArrow -> {
                val (pos, targetDir) = action
                val updatedArrows = current.arrowDirections.toMutableMap().apply { this[pos] = targetDir }
                val prevAngle = current.cumulativeRotations[pos] ?: (current.arrowDirections[pos]?.degrees ?: 0f)
                val currentMod = ((prevAngle % 360f) + 360f) % 360f
                var cwDelta = (targetDir.degrees - currentMod + 360f) % 360f
                if (cwDelta == 0f) cwDelta = 360f
                val updatedRotations = current.cumulativeRotations.toMutableMap().apply {
                    this[pos] = prevAngle + cwDelta
                }

                _gameState.update { state ->
                    state.copy(
                        arrowDirections = updatedArrows,
                        cumulativeRotations = updatedRotations,
                        undoStack = state.undoStack + BoardSnapshot(state.arrowDirections, state.mirrorTilts),
                        movesCount = state.movesCount + 1,
                        traceResult = null,
                        activeStepIndex = -1,
                        hintedPos = pos,
                        feedbackMessage = "Hint: Turned the highlighted arrow to point ${targetDir.label}.",
                        isErrorFeedback = false,
                        stoppedPos = null
                    )
                }
            }
            is HintAction.FlipMirror -> {
                val (pos, targetTilt) = action
                val updatedMirrors = current.mirrorTilts.toMutableMap().apply { this[pos] = targetTilt }
                val prevAngle = current.mirrorAngles[pos] ?: (current.mirrorTilts[pos]?.degrees ?: 45f)
                val updatedMirrorAngles = current.mirrorAngles.toMutableMap().apply {
                    this[pos] = prevAngle + 90f
                }

                _gameState.update { state ->
                    state.copy(
                        mirrorTilts = updatedMirrors,
                        mirrorAngles = updatedMirrorAngles,
                        undoStack = state.undoStack + BoardSnapshot(state.arrowDirections, state.mirrorTilts),
                        movesCount = state.movesCount + 1,
                        traceResult = null,
                        activeStepIndex = -1,
                        hintedPos = pos,
                        feedbackMessage = "Hint: Flipped the highlighted mirror to ${targetTilt.symbol}.",
                        isErrorFeedback = false,
                        stoppedPos = null
                    )
                }
            }
        }
    }

    fun testPath() {
        val current = _gameState.value
        if (current.isSimulating) {
            stopSimulation()
            return
        }

        val result = PathSimulator.simulate(current.level, current.arrowDirections, current.mirrorTilts)
        if (result.steps.isEmpty()) return

        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            _gameState.update { state ->
                state.copy(
                    isSimulating = true,
                    traceResult = result,
                    activeStepIndex = 0,
                    isLanternLit = false,
                    showWinSheet = false,
                    feedbackMessage = null,
                    isErrorFeedback = false,
                    stoppedPos = null,
                    hintedPos = null
                )
            }

            val stepDelay = if (result.steps.size > 22) 155L else 210L
            for (i in result.steps.indices) {
                _gameState.update { it.copy(activeStepIndex = i) }
                feedback.onFireflyStep(i)
                if (i < result.steps.lastIndex) {
                    delay(stepDelay)
                }
            }

            delay(180L)

            when (val outcome = result.outcome) {
                is PathOutcome.Success -> {
                    feedback.onLanternLit()
                    val usedMoves = current.movesCount.coerceAtLeast(1)
                    val earnedStars = current.level.calculateStars(usedMoves)
                    _gameState.update { state ->
                        state.copy(
                            isSimulating = false,
                            isLanternLit = true,
                            lastEarnedStars = earnedStars,
                            feedbackMessage = outcome.friendlyMessage(),
                            isErrorFeedback = false,
                            stoppedPos = null
                        )
                    }
                    if (current.isDailyChallenge) {
                        currentDailyDateKey?.let { repository.markDailyCompleted(it) }
                    } else {
                        repository.markLevelCompleted(
                            levelId = current.level.id,
                            moves = usedMoves,
                            stars = earnedStars
                        )
                    }
                    delay(400L)
                    _gameState.update { it.copy(showWinSheet = true) }
                }
                else -> {
                    feedback.onPathBlockedOrStopped()
                    val stopAt = when (outcome) {
                        is PathOutcome.HitWall -> outcome.lastPos
                        is PathOutcome.HitBlocked -> outcome.blockedPos
                        is PathOutcome.HitEmpty -> outcome.emptyPos
                        is PathOutcome.LoopDetected -> outcome.repeatPos
                        is PathOutcome.MissedDewdrops -> outcome.goalPos
                        is PathOutcome.HitClosedGate -> outcome.gatePos
                        is PathOutcome.Success -> null
                    }
                    _gameState.update { state ->
                        state.copy(
                            isSimulating = false,
                            feedbackMessage = outcome.friendlyMessage(),
                            isErrorFeedback = true,
                            stoppedPos = stopAt
                        )
                    }
                }
            }
        }
    }

    private fun stopSimulation() {
        simulationJob?.cancel()
        _gameState.update { state ->
            state.copy(
                isSimulating = false,
                activeStepIndex = -1,
                traceResult = null
            )
        }
    }

    fun dismissWinSheet() {
        _gameState.update { it.copy(showWinSheet = false) }
    }

    fun dismissFeedbackBanner() {
        _gameState.update { it.copy(feedbackMessage = null, stoppedPos = null, hintedPos = null) }
    }

    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch {
            repository.setSoundEnabled(enabled)
        }
    }

    fun toggleVibration(enabled: Boolean) {
        viewModelScope.launch {
            repository.setVibrationEnabled(enabled)
        }
    }

    fun markTutorialSeen() {
        viewModelScope.launch {
            repository.setTutorialSeen(true)
        }
    }

    fun setThemePreference(preference: ThemePreference) {
        viewModelScope.launch {
            repository.setThemePreference(preference)
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetProgress()
        }
    }
}
