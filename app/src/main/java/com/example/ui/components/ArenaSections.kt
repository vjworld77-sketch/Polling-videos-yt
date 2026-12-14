package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BlogPost
import com.example.data.QuotaInfo
import com.example.data.StreamItem
import com.example.ui.ArenaLogic
import com.example.ui.theme.ArenaAmber
import com.example.ui.theme.ArenaAmberTint
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.ArenaBlue
import com.example.ui.theme.ArenaBlueBright
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaFacebook
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGoldBorder
import com.example.ui.theme.ArenaGoldTint
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaGreenBright
import com.example.ui.theme.ArenaGreenDark
import com.example.ui.theme.ArenaInstagram
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.ArenaRedBright
import com.example.ui.theme.ArenaRedDark
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ArenaTextPrimary
import com.example.ui.theme.ArenaTextSecondary
import com.example.ui.theme.ArenaVerifiedBg
import com.example.ui.theme.ArenaWhatsApp
import java.text.NumberFormat
import java.util.Locale

private fun formatNumber(value: Int): String =
    NumberFormat.getIntegerInstance(Locale.US).format(value)

@Composable
fun ControlsBarSection(
    watching: Int,
    coins: Int,
    likes: Int,
    videoPlayDurationSeconds: Int,
    videoPlaySecondsRemaining: Int,
    onNextVideoClick: () -> Unit,
    onLikeClick: () -> Unit,
    onShareClick: () -> Unit,
    onAdvertiseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playMins = videoPlaySecondsRemaining / 60
    val playSecs = videoPlaySecondsRemaining % 60
    val playTimeFormatted = String.format(Locale.US, "%02d:%02d", playMins, playSecs)
    val totalMins = (videoPlayDurationSeconds / 60).coerceAtLeast(1)

    Surface(
        color = ArenaSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ArenaBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Row 1: Watching counter + Gold coins pill + Video play time | Next Video button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Watching counter
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ArenaRed.copy(alpha = 0.10f))
                            .border(1.dp, ArenaRed.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 7.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Visibility,
                            contentDescription = "Watching",
                            tint = ArenaRedBright,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = formatNumber(watching),
                            color = ArenaRedBright,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    // Gold Coin Pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ArenaGoldTint)
                            .border(1.dp, ArenaGoldBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 7.dp, vertical = 6.dp)
                            .testTag("coins_balance_pill")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MonetizationOn,
                            contentDescription = "Coins",
                            tint = ArenaGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "$coins",
                            color = ArenaGold,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }

                    // Active Video Play Time Countdown (per creator's selected duration)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ArenaVerifiedBg)
                            .border(1.dp, ArenaGreen, RoundedCornerShape(8.dp))
                            .padding(horizontal = 7.dp, vertical = 6.dp)
                            .testTag("video_play_timer_pill")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = "Video Play Time",
                            tint = ArenaGreenDark,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "$playTimeFormatted/${totalMins}m",
                            color = ArenaGreenDark,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Button(
                    onClick = onNextVideoClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArenaBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("next_video_button")
                ) {
                    Text(
                        text = "Next Video",
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "Next Video",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Row 2: Action Pills (Likes, Share, Advertise With Us)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onLikeClick,
                    border = BorderStroke(1.dp, ArenaBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ArenaSurfaceElevated,
                        contentColor = ArenaTextPrimary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("like_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ThumbUp,
                        contentDescription = "Likes",
                        tint = ArenaBlueBright,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Likes: ${formatNumber(likes)}",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onShareClick,
                    border = BorderStroke(1.dp, ArenaBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ArenaVerifiedBg,
                        contentColor = ArenaTextPrimary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(0.72f)
                        .heightIn(min = 48.dp)
                        .testTag("share_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share",
                        tint = ArenaGreenDark,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Share",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onAdvertiseClick,
                    border = BorderStroke(1.dp, ArenaGoldBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ArenaGoldTint,
                        contentColor = ArenaGold
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .heightIn(min = 48.dp)
                        .testTag("advertise_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Campaign,
                        contentDescription = "Advertise With Us",
                        tint = ArenaGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Advertise With Us",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun PkBattleSection(
    pkFirst: StreamItem?,
    pkSecond: StreamItem?,
    pkScore1: Int,
    pkScore2: Int,
    onBoostFirst: () -> Unit,
    onBoostSecond: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (pkFirst == null || pkSecond == null) return

    val targetRatio = ArenaLogic.calculatePkRatio(pkScore1, pkScore2)
    val animatedRatio by animateFloatAsState(
        targetValue = targetRatio,
        animationSpec = tween(durationMillis = 250),
        label = "pk_ratio"
    )
    val leaderText = when {
        pkScore1 > pkScore2 -> "1st Leading Rank"
        pkScore2 > pkScore1 -> "2nd Leading Rank"
        else -> "Rank Tied"
    }

    Surface(
        color = ArenaSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ArenaBlue.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header + rank-only badge (PK only ranks videos, does not control playback time)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = "PK Rank",
                        tint = ArenaBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "1ST VS 2ND PK RANK",
                        color = ArenaBlueBright,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(ArenaSurfaceElevated)
                        .border(1.dp, ArenaBlue.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("pk_rank_badge")
                ) {
                    Text(
                        text = leaderText,
                        color = ArenaBlueBright,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Contender Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "1st: ${pkFirst.channel}",
                    color = ArenaGreenBright,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "2nd: ${pkSecond.channel}",
                    color = ArenaRedBright,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Split Horizontal Progress Bar (Green #16A34A vs Red #DC2626)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .border(1.dp, ArenaBorder, RoundedCornerShape(11.dp))
            ) {
                Box(
                    modifier = Modifier
                        .weight(animatedRatio)
                        .fillMaxHeight()
                        .background(ArenaGreenDark),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "$pkScore1",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f - animatedRatio)
                        .fillMaxHeight()
                        .background(ArenaRed),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = "$pkScore2",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            // Interactive Touch Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onBoostFirst,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArenaGreenDark,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("pk_boost_first_button")
                ) {
                    Text(
                        text = "1st ($pkScore1)",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Button(
                    onClick = onBoostSecond,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArenaRed,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("pk_boost_second_button")
                ) {
                    Text(
                        text = "2nd ($pkScore2)",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun TrendingHeader(
    quota: QuotaInfo,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                contentDescription = "Trending",
                tint = ArenaGold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Top 25 Trending List",
                style = MaterialTheme.typography.titleMedium,
                color = ArenaTextPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        val quotaColor = if (quota.isFull) ArenaRedBright else ArenaGreenBright
        val quotaBg = if (quota.isFull) ArenaRed.copy(alpha = 0.16f) else ArenaGreenDark.copy(alpha = 0.18f)
        Text(
            text = quota.displayText,
            color = quotaColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(quotaBg)
                .border(1.dp, quotaColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .testTag("quota_status_badge")
        )
    }
}

@Composable
fun TrendingStreamCard(
    rank: Int,
    stream: StreamItem,
    isPlaying: Boolean,
    isVoteUnlocked: Boolean,
    isPreviewingAudio: Boolean,
    audioPreviewRemainingSec: Int,
    onPlayClick: () -> Unit,
    onVoteUpClick: () -> Unit,
    onVoteDownClick: () -> Unit,
    onVerifyNowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg = if (stream.verified) ArenaVerifiedBg else ArenaSurface
    val cardBorder = when {
        isPlaying -> ArenaGoldBorder
        stream.verified -> ArenaGreen
        else -> ArenaBorder
    }

    Surface(
        color = cardBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("stream_card_${stream.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            if (isPlaying) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .fillMaxHeight()
                        .background(ArenaGold)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (rank <= 3) ArenaGoldTint else ArenaSurfaceElevated
                                )
                                .border(
                                    1.dp,
                                    if (rank <= 3) ArenaGoldBorder else ArenaBorder,
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "#$rank",
                                color = if (rank <= 3) ArenaGold else ArenaTextPrimary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stream.channel,
                                color = ArenaTextPrimary,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${formatNumber(stream.votes)} Votes • Play ${stream.durationMinutes}m",
                                    color = ArenaTextSecondary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (isPlaying) {
                                    Text(
                                        text = "• PLAYING",
                                        color = ArenaGold,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    if (stream.verified) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.White.copy(alpha = 0.85f))
                                .border(1.dp, ArenaGreen, RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Verified",
                                tint = ArenaGreenDark,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "VERIFIED",
                                color = ArenaGreenDark,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ArenaAmberTint)
                                .border(1.dp, ArenaAmber, RoundedCornerShape(6.dp))
                                .clickable(onClick = onVerifyNowClick)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("verify_now_badge_${stream.id}")
                        ) {
                            Text(
                                text = "Not Verified - Verify Now",
                                color = ArenaAmber,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 3 Action Buttons: Play (5s Audio Preview) | Up (50) | Down (50)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = onPlayClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPreviewingAudio) ArenaGold else ArenaBlue,
                            contentColor = if (isPreviewingAudio) ArenaBackground else Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1.05f)
                            .heightIn(min = 48.dp)
                            .testTag("play_button_${stream.id}")
                    ) {
                        Icon(
                            imageVector = if (isPreviewingAudio) Icons.Filled.GraphicEq else Icons.Filled.PlayArrow,
                            contentDescription = "Play 5s Audio",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (isPreviewingAudio) {
                                "Audio ${audioPreviewRemainingSec}s"
                            } else if (isVoteUnlocked) {
                                "Play"
                            } else {
                                "Play (5s)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = onVoteUpClick,
                        border = BorderStroke(
                            1.dp,
                            if (isVoteUnlocked) ArenaGreen.copy(alpha = 0.75f) else ArenaBorder
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isVoteUnlocked) {
                                ArenaGreenDark.copy(alpha = 0.18f)
                            } else {
                                ArenaSurfaceElevated
                            },
                            contentColor = if (isVoteUnlocked) ArenaGreenBright else ArenaTextSecondary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(0.98f)
                            .heightIn(min = 48.dp)
                            .testTag("vote_up_button_${stream.id}")
                    ) {
                        Icon(
                            imageVector = if (isVoteUnlocked) Icons.Filled.ArrowUpward else Icons.Filled.Lock,
                            contentDescription = "Vote Up",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Up (50)",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = onVoteDownClick,
                        border = BorderStroke(
                            1.dp,
                            if (isVoteUnlocked) ArenaRed.copy(alpha = 0.75f) else ArenaBorder
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isVoteUnlocked) {
                                ArenaRedDark.copy(alpha = 0.16f)
                            } else {
                                ArenaSurfaceElevated
                            },
                            contentColor = if (isVoteUnlocked) ArenaRedBright else ArenaTextSecondary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(0.98f)
                            .heightIn(min = 48.dp)
                            .testTag("vote_down_button_${stream.id}")
                    ) {
                        Icon(
                            imageVector = if (isVoteUnlocked) Icons.Filled.ArrowDownward else Icons.Filled.Lock,
                            contentDescription = "Vote Down",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Down (50)",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                }

                Text(
                    text = if (isVoteUnlocked) {
                        "5s Audio Verified — Up / Down Vote unlocked"
                    } else {
                        "Tap Play (5s) for random audio preview to unlock Up / Down Vote"
                    },
                    color = if (isVoteUnlocked) ArenaGreenBright else ArenaTextSecondary,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
fun WaitingQueueCard(
    rank: Int,
    stream: StreamItem,
    onBoostClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ArenaSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, ArenaBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "#$rank • ${stream.channel}",
                    color = ArenaTextPrimary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatNumber(stream.votes)} Votes • Waiting Queue",
                    color = ArenaTextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onBoostClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArenaBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("boost_waiting_button_${stream.id}")
            ) {
                Text(
                    text = "Boost to Top 25",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun DailyUpdatesHeader(
    isLoading: Boolean,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Newspaper,
                contentDescription = "Daily Updates",
                tint = ArenaBlueBright,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Latest Daily Updates",
                style = MaterialTheme.typography.titleMedium,
                color = ArenaTextPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        IconButton(
            onClick = onRefreshClick,
            enabled = !isLoading,
            modifier = Modifier.size(48.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = ArenaBlueBright
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Refresh Updates",
                    tint = ArenaTextSecondary
                )
            }
        }
    }
}

@Composable
fun BlogPostSummaryCard(
    post: BlogPost,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ArenaSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, ArenaBorder),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("blog_post_card_${post.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = post.title,
                    color = ArenaTextPrimary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = post.publishedFormatted,
                    color = ArenaTextSecondary,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            if (post.snippet.isNotBlank()) {
                Text(
                    text = post.snippet,
                    color = ArenaTextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun TestimonialsSection(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Player & Streamer Reviews",
            style = MaterialTheme.typography.titleMedium,
            color = ArenaTextPrimary,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TestimonialCard(
                quote = "\"Pasted my live link with Go Live + and won the PK battle! Winner video played automatically on the main TV.\"",
                author = "Rohit Gaming (Verified Streamer)",
                accent = ArenaGreenBright,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            TestimonialCard(
                quote = "\"Voted my favorite stream to #1 trending using my 1,000 coins. Super fast mobile arena!\"",
                author = "Aarav Rajput (VIP Member)",
                accent = ArenaGold,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun TestimonialCard(
    quote: String,
    author: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ArenaSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, ArenaBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = quote,
                color = ArenaTextPrimary,
                style = MaterialTheme.typography.bodySmall,
                lineHeight = 17.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = author,
                    color = accent,
                    style = MaterialTheme.typography.labelSmall,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun OfficialChannelsSection(
    onWhatsAppClick: () -> Unit,
    onFacebookClick: () -> Unit,
    onInstagramClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ArenaSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ArenaBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Official Channels",
                color = ArenaTextPrimary,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onWhatsAppClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArenaWhatsApp,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("social_whatsapp_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Chat,
                        contentDescription = "WhatsApp",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "WhatsApp",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onFacebookClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArenaFacebook,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("social_facebook_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Groups,
                        contentDescription = "Facebook",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Facebook",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onInstagramClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArenaInstagram,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("social_instagram_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhotoCamera,
                        contentDescription = "Instagram",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Instagram",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
