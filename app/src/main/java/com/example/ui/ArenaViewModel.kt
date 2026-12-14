package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ArenaConstants
import com.example.data.ArenaRepository
import com.example.data.BlogPost
import com.example.data.BottomPolicyTab
import com.example.data.CoinDataStore
import com.example.data.QuotaInfo
import com.example.data.StreamItem
import com.example.data.YouTubeUrlParser
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.max

enum class PlayerStatus {
    LOADING,
    LIVE,
    SKIPPING,
    IDLE
}

sealed interface ActiveScreen {
    data object HomeArena : ActiveScreen
    data class PostReader(val post: BlogPost) : ActiveScreen
    data class AdminDashboard(val url: String) : ActiveScreen
}

sealed interface ActiveDialog {
    data object None : ActiveDialog
    data object GoLive : ActiveDialog
    data object Subscription : ActiveDialog
    data object AdminPassword : ActiveDialog
}

data class GoLiveUiState(
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

data class ArenaUiState(
    val isLoadingStreams: Boolean = true,
    val streamError: String? = null,
    val streams: List<StreamItem> = emptyList(),
    val pendingSheetCount: Int = 0,
    val currentStream: StreamItem? = null,
    val playerStatus: PlayerStatus = PlayerStatus.IDLE,
    val playerOverlayText: String = "Loading Live Stream...",
    val isInlinePlayerActive: Boolean = false,
    val playerMute: Boolean = true,
    val isAudioOnlyPreview: Boolean = false,
    val audioPreviewRemainingSec: Int = 0,
    val audioPreviewStartSec: Int = 0,
    val audioPreviewNonce: Int = 0,
    val unlockedVoteStreamIds: Set<String> = emptySet(),
    val videoPlayDurationSeconds: Int = 60,
    val videoPlaySecondsRemaining: Int = 60,
    val likes: Int = 4820,
    val watching: Int = 53257,
    val coins: Int = CoinDataStore.DEFAULT_COINS,
    val quota: QuotaInfo = QuotaInfo(freeUsed = 0, freeLimit = 10),
    val pkFirst: StreamItem? = null,
    val pkSecond: StreamItem? = null,
    val pkScore1: Int = 50,
    val pkScore2: Int = 50,
    val selectedSubmissionDurationMinutes: Int = 1,
    val blogPosts: List<BlogPost> = emptyList(),
    val isLoadingBlog: Boolean = true,
    val blogError: String? = null,
    val blogBaseUrl: String = ArenaRepository.DEFAULT_BLOGGER_BASE_URL,
    val adminUrl: String = ArenaRepository.DEFAULT_ADMIN_URL,
    val whatsappUrl: String = ArenaRepository.DEFAULT_WHATSAPP_URL,
    val facebookUrl: String = ArenaRepository.DEFAULT_FACEBOOK_URL,
    val instagramUrl: String = ArenaRepository.DEFAULT_INSTAGRAM_URL,
    val activeScreen: ActiveScreen = ActiveScreen.HomeArena,
    val activeDialog: ActiveDialog = ActiveDialog.None,
    val expandedPolicyTab: BottomPolicyTab? = null,
    val isPlayerFullscreen: Boolean = false,
    val goLiveState: GoLiveUiState = GoLiveUiState()
)

class ArenaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ArenaRepository()
    private val coinDataStore = CoinDataStore(application.applicationContext)

    private val _uiState = MutableStateFlow(ArenaUiState())
    val uiState: StateFlow<ArenaUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private var watchdogJob: Job? = null
    private var audioPreviewJob: Job? = null
    private var videoTimerJob: Job? = null
    private var consecutiveSkips = 0

    init {
        observePersistence()
        refreshArena(autoPlayFirst = true)
    }

    private fun observePersistence() {
        viewModelScope.launch {
            coinDataStore.coinsFlow.collect { coins ->
                _uiState.update { it.copy(coins = coins) }
            }
        }
        viewModelScope.launch {
            val savedBlogUrl = coinDataStore.bloggerBaseUrlFlow.first()
            val effectiveBlogUrl = savedBlogUrl ?: ArenaRepository.DEFAULT_BLOGGER_BASE_URL
            _uiState.update { it.copy(blogBaseUrl = effectiveBlogUrl) }
            refreshBlogPosts(effectiveBlogUrl)
        }
    }

    fun refreshArena(autoPlayFirst: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingStreams = it.streams.isEmpty(), streamError = null) }
            repository.fetchArenaData()
                .onSuccess { payload ->
                    val approvedOnly = ArenaLogic.filterApprovedStreams(payload.streams)
                    val sorted = ArenaLogic.sortStreams(approvedOnly)
                    val (firstPk, secondPk) = ArenaLogic.selectPkContenders(sorted)
                    val prevState = _uiState.value
                    val contendersChanged =
                        firstPk?.id != prevState.pkFirst?.id || secondPk?.id != prevState.pkSecond?.id

                    val nextBlogUrl = payload.blogBaseUrl ?: prevState.blogBaseUrl
                    _uiState.update { state ->
                        state.copy(
                            isLoadingStreams = false,
                            streamError = null,
                            streams = sorted,
                            pendingSheetCount = payload.pendingCount,
                            likes = payload.likes,
                            watching = payload.watching,
                            quota = payload.quota,
                            pkFirst = firstPk,
                            pkSecond = secondPk,
                            pkScore1 = if (contendersChanged) 50 else state.pkScore1,
                            pkScore2 = if (contendersChanged) 50 else state.pkScore2,
                            blogBaseUrl = nextBlogUrl,
                            adminUrl = payload.adminUrl ?: state.adminUrl,
                            whatsappUrl = payload.whatsappUrl ?: state.whatsappUrl,
                            facebookUrl = payload.facebookUrl ?: state.facebookUrl,
                            instagramUrl = payload.instagramUrl ?: state.instagramUrl
                        )
                    }

                    if (payload.blogBaseUrl != null && payload.blogBaseUrl != prevState.blogBaseUrl) {
                        refreshBlogPosts(payload.blogBaseUrl)
                    }

                    val active = _uiState.value.currentStream
                    val updatedActive = active?.let { curr -> sorted.find { it.id == curr.id } }
                    if (updatedActive != null && !autoPlayFirst) {
                        _uiState.update { it.copy(currentStream = updatedActive) }
                    } else if (sorted.isNotEmpty() && (autoPlayFirst || active == null)) {
                        consecutiveSkips = 0
                        playStream(sorted.first(), audioOnlyPreview = false)
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingStreams = false,
                            streamError = err.message ?: "Unable to connect to arena server."
                        )
                    }
                }
        }
    }

    fun refreshBlogPosts(baseUrl: String = _uiState.value.blogBaseUrl) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingBlog = true, blogError = null) }
            repository.fetchBloggerPosts(baseUrl)
                .onSuccess { posts ->
                    _uiState.update {
                        it.copy(
                            blogPosts = posts,
                            isLoadingBlog = false,
                            blogError = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingBlog = false,
                            blogError = err.message ?: "Unable to load daily updates."
                        )
                    }
                }
        }
    }

    fun updateBlogBaseUrl(newUrl: String) {
        val clean = newUrl.trim().trimEnd('/')
        if (clean.isEmpty()) return
        val normalized = if (clean.startsWith("http://") || clean.startsWith("https://")) {
            clean
        } else {
            "https://$clean"
        }
        viewModelScope.launch {
            coinDataStore.setBloggerBaseUrl(normalized)
            _uiState.update { it.copy(blogBaseUrl = normalized) }
            refreshBlogPosts(normalized)
            _events.emit("Blog feed URL updated.")
        }
    }

    fun setSubmissionDurationMinutes(minutes: Int) {
        if (minutes in ArenaConstants.PK_DURATION_OPTIONS) {
            _uiState.update { it.copy(selectedSubmissionDurationMinutes = minutes) }
        }
    }

    fun playStream(
        stream: StreamItem,
        resetSkipCounter: Boolean = true,
        audioOnlyPreview: Boolean = false
    ) {
        if (resetSkipCounter) {
            consecutiveSkips = 0
        }
        watchdogJob?.cancel()
        audioPreviewJob?.cancel()
        videoTimerJob?.cancel()

        val randomStartSec = if (audioOnlyPreview) (10..120).random() else 0
        val streamPlayDurationSec = ArenaLogic.resolveVideoDurationSeconds(stream)

        _uiState.update {
            it.copy(
                currentStream = stream,
                playerStatus = PlayerStatus.LOADING,
                playerOverlayText = if (audioOnlyPreview) {
                    "Loading 5s Audio Preview…"
                } else {
                    "Loading Live Stream..."
                },
                isInlinePlayerActive = it.isInlinePlayerActive || audioOnlyPreview,
                playerMute = !audioOnlyPreview,
                isAudioOnlyPreview = audioOnlyPreview,
                audioPreviewRemainingSec = if (audioOnlyPreview) 5 else 0,
                audioPreviewStartSec = randomStartSec,
                audioPreviewNonce = it.audioPreviewNonce + 1,
                videoPlayDurationSeconds = streamPlayDurationSec,
                videoPlaySecondsRemaining = streamPlayDurationSec
            )
        }

        watchdogJob = viewModelScope.launch {
            val result = withTimeoutOrNull(3000L) {
                repository.checkYouTubeOEmbed(stream.videoId)
            }
            if (!isActive) return@launch

            if (result != null && result.valid) {
                consecutiveSkips = 0
                val badge = if (stream.verified) {
                    "VERIFIED: ${stream.channel}"
                } else {
                    "LIVE: ${stream.channel}"
                }
                _uiState.update {
                    it.copy(
                        playerStatus = PlayerStatus.LIVE,
                        playerOverlayText = badge
                    )
                }

                startVideoPlaybackCountdown(stream)

                if (audioOnlyPreview) {
                    startFiveSecondAudioPreview(stream)
                }
            } else {
                handleStreamStartFailure(stream)
            }
        }
    }

    private fun startVideoPlaybackCountdown(stream: StreamItem) {
        videoTimerJob?.cancel()
        videoTimerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val state = _uiState.value
                if (state.currentStream?.id != stream.id) return@launch

                val nextSec = state.videoPlaySecondsRemaining - 1
                if (nextSec <= 0) {
                    skipToNextVideo(fromWatchdog = false)
                    return@launch
                } else {
                    _uiState.update { it.copy(videoPlaySecondsRemaining = nextSec) }
                }
            }
        }
    }

    private fun startFiveSecondAudioPreview(stream: StreamItem) {
        audioPreviewJob?.cancel()
        audioPreviewJob = viewModelScope.launch {
            for (remaining in 5 downTo 1) {
                _uiState.update {
                    it.copy(
                        isAudioOnlyPreview = true,
                        audioPreviewRemainingSec = remaining
                    )
                }
                delay(1000L)
            }
            _uiState.update { state ->
                state.copy(
                    isAudioOnlyPreview = false,
                    audioPreviewRemainingSec = 0,
                    unlockedVoteStreamIds = state.unlockedVoteStreamIds + stream.id,
                    playerOverlayText = "5s AUDIO VERIFIED: ${stream.channel}"
                )
            }
            _events.emit("5s audio verified for ${stream.channel}! You can now Up or Down vote.")
        }
    }

    fun onWebViewFrameError(videoId: String) {
        val curr = _uiState.value.currentStream ?: return
        if (curr.videoId == videoId && _uiState.value.playerStatus == PlayerStatus.LOADING) {
            watchdogJob?.cancel()
            audioPreviewJob?.cancel()
            videoTimerJob?.cancel()
            watchdogJob = viewModelScope.launch {
                handleStreamStartFailure(curr)
            }
        }
    }

    private suspend fun handleStreamStartFailure(stream: StreamItem) {
        audioPreviewJob?.cancel()
        videoTimerJob?.cancel()
        val totalStreams = _uiState.value.streams.size
        consecutiveSkips += 1
        _uiState.update {
            it.copy(
                playerStatus = PlayerStatus.SKIPPING,
                isAudioOnlyPreview = false,
                audioPreviewRemainingSec = 0,
                playerOverlayText = "${stream.channel} didn't start in 3s — skipping..."
            )
        }
        delay(850L)
        if (totalStreams > 1 && consecutiveSkips < totalStreams) {
            skipToNextVideo(fromWatchdog = true)
        } else {
            _uiState.update {
                it.copy(
                    playerStatus = PlayerStatus.IDLE,
                    playerOverlayText = "Stream unavailable — tap Next Video or Play"
                )
            }
        }
    }

    fun skipToNextVideo(fromWatchdog: Boolean = false) {
        if (!fromWatchdog) {
            consecutiveSkips = 0
        }
        val currentList = _uiState.value.streams
        if (currentList.isEmpty()) return

        val effectiveList = if (!fromWatchdog && currentList.size > 25) {
            val promoted = ArenaLogic.promoteWaitingStreamOnNext(currentList)
            updateStreamsAndPk(promoted)
            promoted
        } else {
            currentList
        }

        val currentId = _uiState.value.currentStream?.id
        val currentIndex = effectiveList.indexOfFirst { it.id == currentId }
        val nextIndex = if (currentIndex == -1 || currentIndex + 1 >= effectiveList.size) {
            0
        } else {
            currentIndex + 1
        }
        playStream(effectiveList[nextIndex], resetSkipCounter = !fromWatchdog, audioOnlyPreview = false)
    }

    // PK only ranks videos — it never switches or overrides video playback time
    fun boostPkFirst() {
        _uiState.update { it.copy(pkScore1 = it.pkScore1 + 5) }
    }

    fun boostPkSecond() {
        _uiState.update { it.copy(pkScore2 = it.pkScore2 + 5) }
    }

    fun likeArena() {
        _uiState.update { it.copy(likes = it.likes + 1) }
        viewModelScope.launch {
            repository.sendLike()
        }
    }

    fun voteUp(stream: StreamItem) {
        viewModelScope.launch {
            if (stream.id !in _uiState.value.unlockedVoteStreamIds) {
                _events.emit("Tap Play and listen to the full 5s audio preview first to unlock voting.")
                return@launch
            }
            val spent = coinDataStore.spendCoins(50)
            if (!spent) {
                _events.emit("Out of Coins.")
                return@launch
            }
            val updated = _uiState.value.streams.map {
                if (it.id == stream.id) it.copy(votes = it.votes + 1) else it
            }
            updateStreamsAndPk(ArenaLogic.sortStreams(updated))
            repository.sendVote(stream.id, delta = 1)
        }
    }

    fun voteDown(stream: StreamItem) {
        viewModelScope.launch {
            if (stream.id !in _uiState.value.unlockedVoteStreamIds) {
                _events.emit("Tap Play and listen to the full 5s audio preview first to unlock voting.")
                return@launch
            }
            val spent = coinDataStore.spendCoins(50)
            if (!spent) {
                _events.emit("Out of Coins.")
                return@launch
            }
            val updated = _uiState.value.streams.map {
                if (it.id == stream.id) it.copy(votes = max(0, it.votes - 1)) else it
            }
            updateStreamsAndPk(ArenaLogic.sortStreams(updated))
            repository.sendVote(stream.id, delta = -1)
        }
    }

    fun boostWaitingStream(stream: StreamItem) {
        viewModelScope.launch {
            val spent = coinDataStore.spendCoins(50)
            if (!spent) {
                _events.emit("Out of Coins.")
                return@launch
            }
            val updated = _uiState.value.streams.map {
                if (it.id == stream.id) it.copy(votes = it.votes + 1) else it
            }
            updateStreamsAndPk(ArenaLogic.sortStreams(updated))
            repository.sendVote(stream.id, delta = 1)
        }
    }

    private fun updateStreamsAndPk(sorted: List<StreamItem>) {
        val (firstPk, secondPk) = ArenaLogic.selectPkContenders(sorted)
        _uiState.update { state ->
            val contendersChanged =
                firstPk?.id != state.pkFirst?.id || secondPk?.id != state.pkSecond?.id
            val refreshedCurrent = state.currentStream?.let { curr ->
                sorted.find { it.id == curr.id }
            } ?: state.currentStream
            state.copy(
                streams = sorted,
                currentStream = refreshedCurrent,
                pkFirst = firstPk,
                pkSecond = secondPk,
                pkScore1 = if (contendersChanged) 50 else state.pkScore1,
                pkScore2 = if (contendersChanged) 50 else state.pkScore2
            )
        }
    }

    fun submitGoLive(urlOrId: String, password: String, utr: String, durationMinutes: Int) {
        val extractedId = YouTubeUrlParser.extractVideoId(urlOrId)
        if (extractedId == null) {
            _uiState.update {
                it.copy(
                    goLiveState = GoLiveUiState(
                        error = "Please enter a valid YouTube link or 11-character Video ID."
                    )
                )
            }
            return
        }
        val cleanPassword = password.trim()
        if (cleanPassword.isEmpty()) {
            _uiState.update {
                it.copy(
                    goLiveState = GoLiveUiState(
                        error = "Please enter your password (pwd)."
                    )
                )
            }
            return
        }
        val cleanUtr = utr.trim()
        if (cleanUtr.isNotEmpty() && (cleanUtr.length != 12 || !cleanUtr.all { it.isDigit() })) {
            _uiState.update {
                it.copy(
                    goLiveState = GoLiveUiState(
                        error = "UTR must be a 12-digit number, or leave blank for a free slot."
                    )
                )
            }
            return
        }

        val validDuration = durationMinutes.coerceAtLeast(1)
        _uiState.update { it.copy(selectedSubmissionDurationMinutes = validDuration) }

        viewModelScope.launch {
            _uiState.update {
                it.copy(goLiveState = GoLiveUiState(isSubmitting = true))
            }
            val oembed = repository.checkYouTubeOEmbed(extractedId)
            if (!oembed.valid) {
                _uiState.update {
                    it.copy(
                        goLiveState = GoLiveUiState(
                            isSubmitting = false,
                            error = oembed.errorMessage
                                ?: "YouTube video cannot be embedded or was not found."
                        )
                    )
                }
                return@launch
            }

            val channelName = oembed.authorName ?: oembed.title ?: "Live Gamer"
            repository.submitGoLive(
                videoId = extractedId,
                channel = channelName,
                password = cleanPassword,
                utr = cleanUtr,
                durationMinutes = validDuration
            ).onSuccess { resp ->
                if (resp.success) {
                    _uiState.update {
                        it.copy(
                            activeDialog = ActiveDialog.None,
                            goLiveState = GoLiveUiState()
                        )
                    }
                    _events.emit("${resp.msg} (Play time: ${validDuration}m • Appears in Trending once marked OK in Sheet)")
                    refreshArena(autoPlayFirst = false)
                } else {
                    _uiState.update {
                        it.copy(
                            goLiveState = GoLiveUiState(
                                isSubmitting = false,
                                error = resp.msg
                            )
                        )
                    }
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        goLiveState = GoLiveUiState(
                            isSubmitting = false,
                            error = err.message ?: "Network error submitting stream."
                        )
                    )
                }
            }
        }
    }

    fun openDialog(dialog: ActiveDialog) {
        _uiState.update {
            it.copy(
                activeDialog = dialog,
                goLiveState = GoLiveUiState()
            )
        }
    }

    fun dismissDialog() {
        _uiState.update {
            it.copy(
                activeDialog = ActiveDialog.None,
                goLiveState = GoLiveUiState()
            )
        }
    }

    fun switchSubscriptionToGoLive(durationMinutes: Int) {
        _uiState.update {
            it.copy(
                selectedSubmissionDurationMinutes = durationMinutes,
                activeDialog = ActiveDialog.GoLive,
                goLiveState = GoLiveUiState()
            )
        }
    }

    fun openPost(post: BlogPost) {
        _uiState.update {
            it.copy(
                activeScreen = ActiveScreen.PostReader(post),
                expandedPolicyTab = null
            )
        }
    }

    fun openAdminWithPassword(password: String): Boolean {
        return if (password.trim() == "5700") {
            _uiState.update {
                it.copy(
                    activeDialog = ActiveDialog.None,
                    activeScreen = ActiveScreen.AdminDashboard(it.adminUrl),
                    expandedPolicyTab = null
                )
            }
            true
        } else {
            false
        }
    }

    fun navigateHome() {
        _uiState.update {
            it.copy(
                activeScreen = ActiveScreen.HomeArena,
                activeDialog = ActiveDialog.None,
                expandedPolicyTab = null,
                isPlayerFullscreen = false
            )
        }
    }

    fun togglePolicyTab(tab: BottomPolicyTab) {
        _uiState.update { state ->
            state.copy(
                expandedPolicyTab = if (state.expandedPolicyTab == tab) null else tab
            )
        }
    }

    fun closePolicyTab() {
        _uiState.update { it.copy(expandedPolicyTab = null) }
    }

    fun setPlayerFullscreen(fullscreen: Boolean) {
        _uiState.update { it.copy(isPlayerFullscreen = fullscreen) }
    }

    fun activateInlinePlayer() {
        _uiState.update {
            it.copy(
                isInlinePlayerActive = true,
                playerMute = false
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        watchdogJob?.cancel()
        audioPreviewJob?.cancel()
        videoTimerJob?.cancel()
    }
}
