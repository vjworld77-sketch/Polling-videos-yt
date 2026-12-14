package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ArenaRepository
import com.example.ui.ActiveDialog
import com.example.ui.ActiveScreen
import com.example.ui.ArenaViewModel
import com.example.ui.components.AdminPasswordDialog
import com.example.ui.components.ArenaTopBar
import com.example.ui.components.FixedBottomPolicyBar
import com.example.ui.components.GoLiveDialog
import com.example.ui.components.SubscriptionDialog
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.HomeArenaScreen
import com.example.ui.screens.PostReaderScreen
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.LiveGamingArenaTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.parseColor("#FFFFFF"),
                AndroidColor.parseColor("#FFFFFF")
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.parseColor("#FFFFFF"),
                AndroidColor.parseColor("#FFFFFF")
            )
        )
        setContent {
            LiveGamingArenaTheme {
                LiveGamingArenaApp(
                    onExitRequested = { finish() }
                )
            }
        }
    }
}

@Composable
fun LiveGamingArenaApp(
    onExitRequested: () -> Unit,
    viewModel: ArenaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var lastBackPressMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Priority BackHandler:
    // 1. Fullscreen player -> 2. Open modal -> 3. Inline bottom policy box ->
    // 4. Secondary screen (Post Reader / Admin) -> 5. Double-back confirm exit on Home
    BackHandler(enabled = true) {
        when {
            uiState.isPlayerFullscreen -> {
                viewModel.setPlayerFullscreen(false)
            }
            uiState.activeDialog != ActiveDialog.None -> {
                viewModel.dismissDialog()
            }
            uiState.expandedPolicyTab != null -> {
                viewModel.closePolicyTab()
            }
            uiState.activeScreen !is ActiveScreen.HomeArena -> {
                viewModel.navigateHome()
            }
            else -> {
                val now = System.currentTimeMillis()
                if (now - lastBackPressMs < 2000L) {
                    onExitRequested()
                } else {
                    lastBackPressMs = now
                    Toast.makeText(
                        context,
                        context.getString(R.string.exit_confirm_message),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    val openAdvertiseEmail: () -> Unit = {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse(
                "mailto:${ArenaRepository.CONTACT_EMAIL}?subject=${Uri.encode("Advertise With Us")}"
            )
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(
                context,
                "Email ${ArenaRepository.CONTACT_EMAIL}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val openExternalUrl: (String) -> Unit = { url ->
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure {
            Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
        }
    }

    val shareCurrentStream: () -> Unit = {
        val current = uiState.currentStream
        val shareText = if (current != null) {
            "Watch ${current.channel} LIVE on Live Gaming Arena! https://www.youtube.com/watch?v=${current.videoId}"
        } else {
            "Join Live Gaming Arena for live streams and PK battles!"
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Live Gaming Arena")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, "Share Live Stream"))
        }
    }

    val copyUpiToClipboard: (String) -> Unit = { upi ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("UPI ID", upi))
        Toast.makeText(context, "UPI ID copied: $upi", Toast.LENGTH_SHORT).show()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBackground)
    ) {
        Scaffold(
            containerColor = ArenaBackground,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .align(Alignment.Center)
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ArenaBackground)
            ) {
                // Top Navigation Bar (respects status bar inset)
                ArenaTopBar(
                    onHomeClick = {
                        viewModel.navigateHome()
                        coroutineScope.launch {
                            listState.animateScrollToItem(0)
                        }
                    },
                    onSubscriptionClick = {
                        viewModel.openDialog(ActiveDialog.Subscription)
                    },
                    onGoLiveClick = {
                        viewModel.openDialog(ActiveDialog.GoLive)
                    },
                    onAdminClick = {
                        viewModel.openDialog(ActiveDialog.AdminPassword)
                    },
                    modifier = Modifier.statusBarsPadding()
                )

                // Active Screen Content
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (val screen = uiState.activeScreen) {
                        is ActiveScreen.HomeArena -> {
                            HomeArenaScreen(
                                uiState = uiState,
                                listState = listState,
                                onToggleFullscreen = { viewModel.setPlayerFullscreen(it) },
                                onActivateInlinePlayer = { viewModel.activateInlinePlayer() },
                                onWebViewFrameError = { viewModel.onWebViewFrameError(it) },
                                onNextVideoClick = { viewModel.skipToNextVideo(fromWatchdog = false) },
                                onLikeClick = { viewModel.likeArena() },
                                onShareClick = shareCurrentStream,
                                onAdvertiseClick = openAdvertiseEmail,
                                onBoostPkFirst = { viewModel.boostPkFirst() },
                                onBoostPkSecond = { viewModel.boostPkSecond() },
                                onPlayStream = { stream ->
                                    viewModel.playStream(stream, audioOnlyPreview = true)
                                },
                                onVoteUp = { stream -> viewModel.voteUp(stream) },
                                onVoteDown = { stream -> viewModel.voteDown(stream) },
                                onBoostWaiting = { stream -> viewModel.boostWaitingStream(stream) },
                                onVerifyNowClick = { viewModel.openDialog(ActiveDialog.Subscription) },
                                onRefreshStreams = { viewModel.refreshArena(autoPlayFirst = false) },
                                onRefreshBlog = { viewModel.refreshBlogPosts() },
                                onOpenBlogPost = { post -> viewModel.openPost(post) },
                                onWhatsAppClick = { openExternalUrl(uiState.whatsappUrl) },
                                onFacebookClick = { openExternalUrl(uiState.facebookUrl) },
                                onInstagramClick = { openExternalUrl(uiState.instagramUrl) }
                            )
                        }

                        is ActiveScreen.PostReader -> {
                            PostReaderScreen(
                                post = screen.post,
                                onHomeBackClick = { viewModel.navigateHome() },
                                onAdvertiseClick = openAdvertiseEmail
                            )
                        }

                        is ActiveScreen.AdminDashboard -> {
                            AdminDashboardScreen(
                                adminUrl = screen.url,
                                currentBlogBaseUrl = uiState.blogBaseUrl,
                                onUpdateBlogBaseUrl = { viewModel.updateBlogBaseUrl(it) },
                                onHomeBackClick = { viewModel.navigateHome() }
                            )
                        }
                    }
                }

                // Fixed Bottom Policy Bar + Expandable Inline Policy Card (respects navigation bar inset)
                FixedBottomPolicyBar(
                    expandedTab = uiState.expandedPolicyTab,
                    onTabClick = { tab -> viewModel.togglePolicyTab(tab) },
                    onClosePolicy = { viewModel.closePolicyTab() },
                    onEmailContactClick = openAdvertiseEmail
                )
            }

            // Suppress unused warning while keeping Scaffold snackbar placement intact
            @Suppress("UNUSED_EXPRESSION")
            innerPadding
        }
    }

    // Modals
    when (uiState.activeDialog) {
        ActiveDialog.GoLive -> {
            GoLiveDialog(
                state = uiState.goLiveState,
                selectedDurationMinutes = uiState.selectedSubmissionDurationMinutes,
                onSelectDurationMinutes = { mins -> viewModel.setSubmissionDurationMinutes(mins) },
                onDismiss = { viewModel.dismissDialog() },
                onSubmit = { urlOrId, password, utr, durationMinutes ->
                    viewModel.submitGoLive(urlOrId, password, utr, durationMinutes)
                }
            )
        }

        ActiveDialog.Subscription -> {
            SubscriptionDialog(
                selectedDurationMinutes = uiState.selectedSubmissionDurationMinutes,
                onSelectDurationMinutes = { mins -> viewModel.setSubmissionDurationMinutes(mins) },
                onDismiss = { viewModel.dismissDialog() },
                onCopyUpi = copyUpiToClipboard,
                onGoLiveWithUtr = { mins -> viewModel.switchSubscriptionToGoLive(mins) }
            )
        }

        ActiveDialog.AdminPassword -> {
            AdminPasswordDialog(
                onDismiss = { viewModel.dismissDialog() },
                onValidatePassword = { pwd -> viewModel.openAdminWithPassword(pwd) }
            )
        }

        ActiveDialog.None -> Unit
    }
}
