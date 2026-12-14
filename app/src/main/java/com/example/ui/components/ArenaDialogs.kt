package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ArenaConstants
import com.example.data.ArenaRepository
import com.example.data.BottomPolicyTab
import com.example.ui.GoLiveUiState
import com.example.ui.theme.ArenaBlue
import com.example.ui.theme.ArenaBlueBright
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGoldBorder
import com.example.ui.theme.ArenaGoldTint
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaGreenDark
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.ArenaRedBright
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ArenaTextPrimary
import com.example.ui.theme.ArenaTextSecondary
import com.example.ui.theme.ArenaVerifiedBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PkDurationSelector(
    selectedMinutes: Int,
    enabled: Boolean,
    onSelectMinutes: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Timer,
                contentDescription = null,
                tint = ArenaBlue,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "Select Video Play Time (Minutes)",
                color = ArenaBlueBright,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            maxItemsInEachRow = 5
        ) {
            ArenaConstants.PK_DURATION_OPTIONS.forEach { mins ->
                val isSelected = mins == selectedMinutes
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) ArenaVerifiedBg else ArenaSurfaceElevated
                        )
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) ArenaGreen else ArenaBorder,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable(enabled = enabled) { onSelectMinutes(mins) }
                        .testTag("duration_option_${mins}m"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${mins}m",
                        color = if (isSelected) ArenaGreenDark else ArenaTextPrimary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun GoLiveDialog(
    state: GoLiveUiState,
    selectedDurationMinutes: Int,
    onSelectDurationMinutes: (Int) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (urlOrId: String, password: String, utr: String, durationMinutes: Int) -> Unit
) {
    var videoInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var utrInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!state.isSubmitting) onDismiss() },
        containerColor = ArenaSurface,
        titleContentColor = ArenaTextPrimary,
        textContentColor = ArenaTextPrimary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LiveTv,
                    contentDescription = null,
                    tint = ArenaRedBright
                )
                Text(
                    text = "Go Live in Arena",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Paste your YouTube URL or 11-char Video ID and pick how long your video will play. Submissions save to the Sheet and enter Trending once marked OK.",
                    color = ArenaTextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )

                OutlinedTextField(
                    value = videoInput,
                    onValueChange = { videoInput = it },
                    label = { Text("YouTube URL or 11-char ID") },
                    placeholder = { Text("https://youtube.com/live/...") },
                    singleLine = true,
                    enabled = !state.isSubmitting,
                    colors = arenaTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("go_live_url_input")
                )

                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = { Text("Password (pwd)") },
                    placeholder = { Text("Enter password") },
                    singleLine = true,
                    enabled = !state.isSubmitting,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = arenaTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("go_live_password_input")
                )

                OutlinedTextField(
                    value = utrInput,
                    onValueChange = { input ->
                        if (input.length <= 12 && input.all { it.isDigit() }) {
                            utrInput = input
                        }
                    },
                    label = { Text("Optional 12-Digit UPI UTR (Verified Badge)") },
                    placeholder = { Text("12-digit UTR for Green Verified") },
                    singleLine = true,
                    enabled = !state.isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = arenaTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("go_live_utr_input")
                )

                PkDurationSelector(
                    selectedMinutes = selectedDurationMinutes,
                    enabled = !state.isSubmitting,
                    onSelectMinutes = onSelectDurationMinutes
                )

                if (!state.error.isNullOrBlank()) {
                    Text(
                        text = state.error,
                        color = ArenaRedBright,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ArenaRed.copy(alpha = 0.10f))
                            .border(1.dp, ArenaRed, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(videoInput, passwordInput, utrInput, selectedDurationMinutes)
                },
                enabled = !state.isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArenaGreenDark,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("go_live_submit_button")
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Verifying…")
                } else {
                    Text("Submit (${selectedDurationMinutes}m)", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !state.isSubmitting,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel", color = ArenaTextSecondary)
            }
        }
    )
}

@Composable
fun SubscriptionDialog(
    selectedDurationMinutes: Int,
    onSelectDurationMinutes: (Int) -> Unit,
    onDismiss: () -> Unit,
    onCopyUpi: (String) -> Unit,
    onGoLiveWithUtr: (Int) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaSurface,
        titleContentColor = ArenaTextPrimary,
        textContentColor = ArenaTextPrimary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.WorkspacePremium,
                    contentDescription = null,
                    tint = ArenaGold
                )
                Text(
                    text = "VIP & Green Verified Badge",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = ArenaVerifiedBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ArenaGreen)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = null,
                                tint = ArenaGreenDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Priority PK Rank & Top Trending Placement",
                                color = ArenaGreenDark,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Text(
                            text = "Verified streams rank above free slots, play for your chosen duration, and enter Trending once marked OK in the Sheet.",
                            color = ArenaTextPrimary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                PkDurationSelector(
                    selectedMinutes = selectedDurationMinutes,
                    enabled = true,
                    onSelectMinutes = onSelectDurationMinutes
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ArenaSurfaceElevated)
                        .border(1.dp, ArenaBlue.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Official UPI ID",
                        color = ArenaTextSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = ArenaRepository.UPI_ID,
                        color = ArenaBlueBright,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.testTag("upi_id_text")
                    )
                    OutlinedButton(
                        onClick = { onCopyUpi(ArenaRepository.UPI_ID) },
                        border = BorderStroke(1.dp, ArenaGoldBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ArenaGoldTint,
                            contentColor = ArenaGold
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("copy_upi_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy UPI ID",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy UPI ID", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onGoLiveWithUtr(selectedDurationMinutes) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArenaGreenDark,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("enter_utr_go_live_button")
            ) {
                Text(
                    text = "Enter UTR & Go Live (${selectedDurationMinutes}m)",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Close", color = ArenaTextSecondary)
            }
        }
    )
}

@Composable
fun AdminPasswordDialog(
    onDismiss: () -> Unit,
    onValidatePassword: (String) -> Boolean
) {
    var password by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaSurface,
        titleContentColor = ArenaBlueBright,
        textContentColor = ArenaTextPrimary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AdminPanelSettings,
                    contentDescription = null,
                    tint = ArenaBlueBright
                )
                Text(
                    text = "Admin Access",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter the admin passcode to open the Blogger / Arena Management Dashboard.",
                    color = ArenaTextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorText = null
                    },
                    label = { Text("Admin Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = arenaTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input")
                )
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        color = ArenaRedBright,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!onValidatePassword(password)) {
                        errorText = "Incorrect admin password."
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArenaBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_unlock_button")
            ) {
                Text("Open Dashboard", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel", color = ArenaTextSecondary)
            }
        }
    )
}

@Composable
fun FixedBottomPolicyBar(
    expandedTab: BottomPolicyTab?,
    onTabClick: (BottomPolicyTab) -> Unit,
    onClosePolicy: () -> Unit,
    onEmailContactClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ArenaSurface)
            .navigationBarsPadding()
    ) {
        AnimatedVisibility(
            visible = expandedTab != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            if (expandedTab != null) {
                Surface(
                    color = ArenaSurfaceElevated,
                    border = BorderStroke(1.dp, ArenaBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = policyTitle(expandedTab),
                                color = ArenaBlueBright,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = onClosePolicy,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Close policy info",
                                    tint = ArenaTextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = policyBody(expandedTab),
                            color = ArenaTextPrimary,
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 18.sp
                        )

                        if (expandedTab == BottomPolicyTab.CONTACT) {
                            TextButton(
                                onClick = onEmailContactClick,
                                contentPadding = PaddingValues(horizontal = 0.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = "Email: ${ArenaRepository.CONTACT_EMAIL}",
                                    color = ArenaBlueBright,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }

        // Fixed 5-button bottom navigation bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.dp, color = ArenaBorder)
                .background(ArenaSurface)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomPolicyTab.entries.forEach { tab ->
                val isSelected = tab == expandedTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) ArenaBlue else Color.Transparent
                        )
                        .clickable { onTabClick(tab) }
                        .testTag("bottom_tab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        color = if (isSelected) Color.White else ArenaTextSecondary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun policyTitle(tab: BottomPolicyTab): String = when (tab) {
    BottomPolicyTab.CONTACT -> "Contact & Support"
    BottomPolicyTab.DISCLAIMER -> "Disclaimer"
    BottomPolicyTab.PRIVACY -> "Privacy Policy"
    BottomPolicyTab.RULES -> "Arena Rules"
    BottomPolicyTab.FAQ -> "Frequently Asked Questions"
}

private fun policyBody(tab: BottomPolicyTab): String = when (tab) {
    BottomPolicyTab.CONTACT ->
        "For business inquiries, sponsorships, stream support, or copyright queries, email ${ArenaRepository.CONTACT_EMAIL}. Official UPI for VIP verification: ${ArenaRepository.UPI_ID}."
    BottomPolicyTab.DISCLAIMER ->
        "All live streams are embedded directly from public YouTube broadcasts submitted by creators. Live Gaming Arena does not host video files on its servers and respects YouTube Terms of Service."
    BottomPolicyTab.PRIVACY ->
        "Your virtual coin balance (arena_coins_v3) is stored locally on your device. Stream votes, likes, and Go Live submissions are synced with our arena sheet backend without collecting sensitive device files."
    BottomPolicyTab.RULES ->
        "1. Only embeddable YouTube streams are permitted and must be marked OK in the Google Sheet before entering Trending.\n2. Play a stream's 5-second random audio-only preview first to unlock Up / Down voting (50 coins per vote).\n3. Verified streams (UPI UTR ${ArenaRepository.UPI_ID}) receive priority ranking.\n4. Each video plays for the exact duration (1–120 minutes) selected by its creator; PK Battle ranks videos only and does not alter video play time."
    BottomPolicyTab.FAQ ->
        "Q: How do I go live?\nA: Tap '+ Go Live +' or 'Subscription', pick your video play time (1–120 mins), paste your YouTube URL or 11-char ID, enter your password (pwd), and optionally add your 12-digit UPI UTR. Once marked OK in the Sheet, it enters the Trending List.\nQ: Why are Up/Down votes locked?\nA: Tap Play (5s) and listen to the full 5-second random audio preview to unlock voting on that stream."
}

@Composable
private fun arenaTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = ArenaTextPrimary,
    unfocusedTextColor = ArenaTextPrimary,
    focusedBorderColor = ArenaBlue,
    unfocusedBorderColor = ArenaBorder,
    focusedLabelColor = ArenaBlueBright,
    unfocusedLabelColor = ArenaTextSecondary,
    cursorColor = ArenaBlue
)
