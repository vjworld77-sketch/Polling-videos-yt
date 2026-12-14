package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.data.StreamItem
import com.example.ui.PlayerStatus
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.ArenaBlue
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGoldBorder
import com.example.ui.theme.ArenaGreenBright
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.ArenaRedBright
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaTextPrimary
import com.example.ui.theme.ArenaTextSecondary
import java.util.Locale

@Composable
fun YouTubePlayerBox(
    currentStream: StreamItem?,
    playerStatus: PlayerStatus,
    overlayText: String,
    isInlinePlayerActive: Boolean,
    playerMute: Boolean,
    isAudioOnlyPreview: Boolean,
    audioPreviewRemainingSec: Int,
    audioPreviewStartSec: Int,
    audioPreviewNonce: Int,
    isFullscreen: Boolean,
    onActivateInlinePlayer: () -> Unit,
    onToggleFullscreen: (Boolean) -> Unit,
    onWebViewFrameError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val videoId = currentStream?.videoId
    var customFullscreenView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }
    var rendererCrashed by remember(videoId) { mutableStateOf(false) }
    var retryToken by remember { mutableIntStateOf(0) }

    val playerContent: @Composable (Modifier) -> Unit = { containerModifier ->
        Box(
            modifier = containerModifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFDCFCE7), Color(0xFFDBEAFE))
                    )
                )
                .border(1.dp, ArenaBorder)
        ) {
            if (videoId.isNullOrBlank()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LiveTv,
                            contentDescription = "Live TV Placeholder",
                            tint = ArenaTextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = overlayText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArenaTextSecondary
                        )
                    }
                }
            } else if (!isInlinePlayerActive) {
                // Native 16:9 Live TV Stage (avoids eager Chromium startup until user taps Play)
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = "https://img.youtube.com/vi/$videoId/hqdefault.jpg",
                        contentDescription = currentStream.channel,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF0F172A).copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Button(
                            onClick = onActivateInlinePlayer,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArenaRed,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(24.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tv_tap_to_play_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LiveTv,
                                contentDescription = "Watch Live",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Watch Live Stream",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else if (rendererCrashed) {
                // Safe fallback if Chromium renderer process crashed on a constrained device/emulator
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = "https://img.youtube.com/vi/$videoId/hqdefault.jpg",
                        contentDescription = currentStream.channel,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    rendererCrashed = false
                                    retryToken += 1
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArenaBlue,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Retry Player",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reload Player")
                            }
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse("https://www.youtube.com/watch?v=$videoId")
                                            )
                                        )
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.OpenInNew,
                                    contentDescription = "Watch on YouTube",
                                    tint = ArenaGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("YouTube", color = ArenaGold)
                            }
                        }
                    }
                }
            } else {
                val loadKey =
                    "${videoId}_${playerMute}_${audioPreviewStartSec}_${audioPreviewNonce}_$retryToken"
                YouTubeWebView(
                    videoId = videoId,
                    loadKey = loadKey,
                    mute = playerMute,
                    startSeconds = audioPreviewStartSec,
                    onFrameError = onWebViewFrameError,
                    onRendererCrash = { rendererCrashed = true },
                    onEnterCustomFullscreen = { view, callback ->
                        customFullscreenView = view
                        customViewCallback = callback
                        onToggleFullscreen(true)
                    },
                    onExitCustomFullscreen = {
                        customFullscreenView = null
                        customViewCallback = null
                        onToggleFullscreen(false)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Full Audio-Only 5s Random Preview Cover Overlay (hides video, keeps audio playing unmuted)
            if (isAudioOnlyPreview && currentStream != null) {
                AudioOnlyPreviewOverlay(
                    channelName = currentStream.channel,
                    remainingSec = audioPreviewRemainingSec,
                    randomStartSec = audioPreviewStartSec,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Bottom-left overlay status badge
            val badgeTextColor = when (playerStatus) {
                PlayerStatus.SKIPPING, PlayerStatus.IDLE -> Color(0xFFFCA5A5)
                PlayerStatus.LOADING, PlayerStatus.LIVE -> Color(0xFF4ADE80)
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF0F172A).copy(alpha = 0.85f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("player_status_badge"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            if (playerStatus == PlayerStatus.SKIPPING) ArenaRed else badgeTextColor
                        )
                )
                Text(
                    text = overlayText,
                    style = MaterialTheme.typography.labelMedium,
                    color = badgeTextColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Top-right fullscreen toggle button
            IconButton(
                onClick = {
                    if (isFullscreen) {
                        customViewCallback?.onCustomViewHidden()
                        customFullscreenView = null
                        customViewCallback = null
                        onToggleFullscreen(false)
                    } else {
                        onToggleFullscreen(true)
                    }
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(48.dp)
                    .testTag("player_fullscreen_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0F172A).copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFullscreen) {
                            Icons.Filled.FullscreenExit
                        } else {
                            Icons.Filled.Fullscreen
                        },
                        contentDescription = if (isFullscreen) "Exit Fullscreen" else "Fullscreen",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    if (isFullscreen) {
        Dialog(
            onDismissRequest = {
                customViewCallback?.onCustomViewHidden()
                customFullscreenView = null
                customViewCallback = null
                onToggleFullscreen(false)
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                val nativeCustomView = customFullscreenView
                if (nativeCustomView != null) {
                    AndroidView(
                        factory = { ctx ->
                            FrameLayout(ctx).apply {
                                (nativeCustomView.parent as? ViewGroup)?.removeView(nativeCustomView)
                                addView(
                                    nativeCustomView,
                                    FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    playerContent(Modifier.fillMaxSize())
                }
            }
        }
    } else {
        playerContent(
            modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(ArenaSurface)
        )
    }
}

@Composable
private fun AudioOnlyPreviewOverlay(
    channelName: String,
    remainingSec: Int,
    randomStartSec: Int,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "eq")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 450),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq_bar"
    )

    val mins = randomStartSec / 60
    val secs = randomStartSec % 60
    val clipTimestamp = String.format(Locale.US, "%02d:%02d", mins, secs)

    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFDCFCE7),
                        Color(0xFFE0F2FE),
                        Color(0xFFDBEAFE)
                    )
                )
            )
            .padding(16.dp)
            .testTag("audio_only_preview_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(1.dp, ArenaBlue, RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.GraphicEq,
                    contentDescription = "Audio Only Preview",
                    tint = ArenaBlue,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "AUDIO ONLY • ${remainingSec}s LEFT",
                    color = ArenaBlue,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // Animated audio bars
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.height(26.dp)
            ) {
                val weights = listOf(0.55f, 1.0f, 0.7f, 0.9f, 0.6f, 0.95f, 0.5f)
                weights.forEachIndexed { idx, w ->
                    val factor = if (idx % 2 == 0) pulse else (1.35f - pulse).coerceIn(0.35f, 1f)
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .height((24f * w * factor).dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(ArenaGreenBright)
                    )
                }
            }

            Text(
                text = "$channelName • Random Clip @ $clipTimestamp",
                color = ArenaTextPrimary,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "Listen full 5 seconds to unlock Up / Down Vote",
                color = ArenaTextSecondary,
                style = MaterialTheme.typography.bodySmall
            )

            LinearProgressIndicator(
                progress = { ((5 - remainingSec).coerceIn(0, 5)) / 5f },
                color = ArenaGreenBright,
                trackColor = Color.White,
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeWebView(
    videoId: String,
    loadKey: String,
    mute: Boolean,
    startSeconds: Int,
    onFrameError: (String) -> Unit,
    onRendererCrash: () -> Unit,
    onEnterCustomFullscreen: (View, WebChromeClient.CustomViewCallback) -> Unit,
    onExitCustomFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val webView = remember(context) {
        WebView(context).apply {
            setBackgroundColor(AndroidColor.BLACK)
            // Use LAYER_TYPE_NONE to avoid forcing a dedicated DRM rendernode on virtualized GPUs
            setLayerType(View.LAYER_TYPE_NONE, null)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                loadWithOverviewMode = true
                useWideViewPort = true
                builtInZoomControls = false
                displayZoomControls = false
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                cacheMode = WebSettings.LOAD_DEFAULT
            }

            webChromeClient = object : WebChromeClient() {
                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    if (view != null && callback != null) {
                        onEnterCustomFullscreen(view, callback)
                    }
                }

                override fun onHideCustomView() {
                    onExitCustomFullscreen()
                }
            }

            webViewClient = object : WebViewClient() {
                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        val activeTag = view?.tag as? WebViewTag
                        if (activeTag != null) {
                            onFrameError(activeTag.videoId)
                        }
                    }
                }

                override fun onReceivedHttpError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    errorResponse: WebResourceResponse?
                ) {
                    if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 200) >= 400) {
                        val activeTag = view?.tag as? WebViewTag
                        if (activeTag != null) {
                            onFrameError(activeTag.videoId)
                        }
                    }
                }

                override fun onRenderProcessGone(
                    view: WebView?,
                    detail: RenderProcessGoneDetail?
                ): Boolean {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        onRendererCrash()
                        return true
                    }
                    return super.onRenderProcessGone(view, detail)
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner, webView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> webView.onResume()
                Lifecycle.Event.ON_PAUSE -> webView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.destroy()
        }
    }

    AndroidView(
        factory = { webView },
        update = { view ->
            val currentTag = view.tag as? WebViewTag
            if (currentTag?.loadKey != loadKey) {
                view.tag = WebViewTag(loadKey = loadKey, videoId = videoId)
                val muteFlag = if (mute) 1 else 0
                val startParam = if (startSeconds > 0) "&start=$startSeconds" else ""
                val embedUrl =
                    "https://www.youtube.com/embed/$videoId?autoplay=1&mute=$muteFlag&rel=0&playsinline=1$startParam"
                view.loadUrl(embedUrl, mapOf("Referer" to "https://www.youtube.com"))
            }
        },
        modifier = modifier
    )
}

private data class WebViewTag(
    val loadKey: String,
    val videoId: String
)
