package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Queue
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BlogPost
import com.example.data.StreamItem
import com.example.ui.ArenaUiState
import com.example.ui.components.BlogPostSummaryCard
import com.example.ui.components.ControlsBarSection
import com.example.ui.components.DailyUpdatesHeader
import com.example.ui.components.OfficialChannelsSection
import com.example.ui.components.PkBattleSection
import com.example.ui.components.TestimonialsSection
import com.example.ui.components.TrendingHeader
import com.example.ui.components.TrendingStreamCard
import com.example.ui.components.WaitingQueueCard
import com.example.ui.components.YouTubePlayerBox
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.ArenaBlue
import com.example.ui.theme.ArenaBlueBright
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaRedBright
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaTextPrimary
import com.example.ui.theme.ArenaTextSecondary

@Composable
fun HomeArenaScreen(
    uiState: ArenaUiState,
    listState: LazyListState,
    onToggleFullscreen: (Boolean) -> Unit,
    onActivateInlinePlayer: () -> Unit,
    onWebViewFrameError: (String) -> Unit,
    onNextVideoClick: () -> Unit,
    onLikeClick: () -> Unit,
    onShareClick: () -> Unit,
    onAdvertiseClick: () -> Unit,
    onBoostPkFirst: () -> Unit,
    onBoostPkSecond: () -> Unit,
    onPlayStream: (StreamItem) -> Unit,
    onVoteUp: (StreamItem) -> Unit,
    onVoteDown: (StreamItem) -> Unit,
    onBoostWaiting: (StreamItem) -> Unit,
    onVerifyNowClick: () -> Unit,
    onRefreshStreams: () -> Unit,
    onRefreshBlog: () -> Unit,
    onOpenBlogPost: (BlogPost) -> Unit,
    onWhatsAppClick: () -> Unit,
    onFacebookClick: () -> Unit,
    onInstagramClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val top25 = uiState.streams.take(25)
    val waitingQueue = if (uiState.streams.size > 25) uiState.streams.drop(25) else emptyList()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaBackground)
    ) {
        // Sticky 16:9 Live TV Player pinned at top of Home Screen
        YouTubePlayerBox(
            currentStream = uiState.currentStream,
            playerStatus = uiState.playerStatus,
            overlayText = uiState.playerOverlayText,
            isInlinePlayerActive = uiState.isInlinePlayerActive,
            playerMute = uiState.playerMute,
            isAudioOnlyPreview = uiState.isAudioOnlyPreview,
            audioPreviewRemainingSec = uiState.audioPreviewRemainingSec,
            audioPreviewStartSec = uiState.audioPreviewStartSec,
            audioPreviewNonce = uiState.audioPreviewNonce,
            isFullscreen = uiState.isPlayerFullscreen,
            onActivateInlinePlayer = onActivateInlinePlayer,
            onToggleFullscreen = onToggleFullscreen,
            onWebViewFrameError = onWebViewFrameError
        )

        // Scrollable Arena Body
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "controls_bar") {
                ControlsBarSection(
                    watching = uiState.watching,
                    coins = uiState.coins,
                    likes = uiState.likes,
                    videoPlayDurationSeconds = uiState.videoPlayDurationSeconds,
                    videoPlaySecondsRemaining = uiState.videoPlaySecondsRemaining,
                    onNextVideoClick = onNextVideoClick,
                    onLikeClick = onLikeClick,
                    onShareClick = onShareClick,
                    onAdvertiseClick = onAdvertiseClick
                )
            }

            if (uiState.pkFirst != null && uiState.pkSecond != null) {
                item(key = "pk_battle") {
                    PkBattleSection(
                        pkFirst = uiState.pkFirst,
                        pkSecond = uiState.pkSecond,
                        pkScore1 = uiState.pkScore1,
                        pkScore2 = uiState.pkScore2,
                        onBoostFirst = onBoostPkFirst,
                        onBoostSecond = onBoostPkSecond
                    )
                }
            }

            item(key = "trending_header") {
                TrendingHeader(quota = uiState.quota)
            }

            if (uiState.pendingSheetCount > 0) {
                item(key = "pending_sheet_info") {
                    Text(
                        text = "${uiState.pendingSheetCount} submitted stream(s) awaiting OK approval in Google Sheet",
                        color = ArenaGold,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                }
            }

            if (uiState.isLoadingStreams && uiState.streams.isEmpty()) {
                item(key = "streams_loading") {
                    Surface(
                        color = ArenaSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ArenaBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = ArenaGold,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Loading Live Arena streams…",
                                color = ArenaTextSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            } else if (uiState.streamError != null && uiState.streams.isEmpty()) {
                item(key = "streams_error") {
                    Surface(
                        color = ArenaSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ArenaBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = uiState.streamError,
                                color = ArenaRedBright,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(
                                onClick = onRefreshStreams,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArenaBlue,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Retry Streams")
                            }
                        }
                    }
                }
            } else if (uiState.streams.isEmpty()) {
                item(key = "streams_empty") {
                    Surface(
                        color = ArenaSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ArenaBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LiveTv,
                                contentDescription = null,
                                tint = ArenaTextSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "No OK-approved streams right now. Tap + Go Live + to submit!",
                                color = ArenaTextSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = top25,
                    key = { _, item -> "top_${item.id}" }
                ) { index, stream ->
                    val isCurrent = uiState.currentStream?.id == stream.id
                    TrendingStreamCard(
                        rank = index + 1,
                        stream = stream,
                        isPlaying = isCurrent,
                        isVoteUnlocked = stream.id in uiState.unlockedVoteStreamIds,
                        isPreviewingAudio = isCurrent && uiState.isAudioOnlyPreview,
                        audioPreviewRemainingSec = uiState.audioPreviewRemainingSec,
                        onPlayClick = { onPlayStream(stream) },
                        onVoteUpClick = { onVoteUp(stream) },
                        onVoteDownClick = { onVoteDown(stream) },
                        onVerifyNowClick = onVerifyNowClick
                    )
                }
            }

            if (waitingQueue.isNotEmpty()) {
                item(key = "waiting_queue_header") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Queue,
                            contentDescription = "Waiting Queue",
                            tint = ArenaGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Waiting Queue (${waitingQueue.size})",
                            color = ArenaTextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                itemsIndexed(
                    items = waitingQueue,
                    key = { _, item -> "wait_${item.id}" }
                ) { index, stream ->
                    WaitingQueueCard(
                        rank = 26 + index,
                        stream = stream,
                        onBoostClick = { onBoostWaiting(stream) }
                    )
                }
            }

            // Latest Daily Updates (Blogger Feed)
            item(key = "daily_updates_header") {
                DailyUpdatesHeader(
                    isLoading = uiState.isLoadingBlog,
                    onRefreshClick = onRefreshBlog
                )
            }

            if (uiState.blogPosts.isNotEmpty()) {
                itemsIndexed(
                    items = uiState.blogPosts.take(15),
                    key = { _, post -> "blog_${post.id}" }
                ) { _, post ->
                    BlogPostSummaryCard(
                        post = post,
                        onClick = { onOpenBlogPost(post) }
                    )
                }
            } else if (!uiState.isLoadingBlog) {
                item(key = "blog_empty_or_error") {
                    Surface(
                        color = ArenaSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ArenaBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiState.blogError
                                    ?: "No daily updates found for ${uiState.blogBaseUrl}",
                                color = ArenaTextSecondary,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = onRefreshBlog,
                                border = BorderStroke(1.dp, ArenaBorder),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = "Retry",
                                    color = ArenaBlueBright,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }

            item(key = "testimonials") {
                TestimonialsSection()
            }

            item(key = "official_channels") {
                OfficialChannelsSection(
                    onWhatsAppClick = onWhatsAppClick,
                    onFacebookClick = onFacebookClick,
                    onInstagramClick = onInstagramClick
                )
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
