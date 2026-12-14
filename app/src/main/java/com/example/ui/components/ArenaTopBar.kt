package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArenaBlue
import com.example.ui.theme.ArenaBlueBright
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGoldBorder
import com.example.ui.theme.ArenaGoldBright
import com.example.ui.theme.ArenaGoldTint
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaGreenDark
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.ArenaRedDark
import com.example.ui.theme.ArenaSubscriptionBlue
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaVerifiedBg

@Composable
fun ArenaTopBar(
    onHomeClick: () -> Unit,
    onSubscriptionClick: () -> Unit,
    onGoLiveClick: () -> Unit,
    onAdminClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ArenaSurface,
        modifier = modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = ArenaBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Home (Light Mint Green)
            Button(
                onClick = onHomeClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArenaVerifiedBg,
                    contentColor = ArenaGreenDark
                ),
                border = BorderStroke(1.dp, ArenaGreen.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(0.95f)
                    .heightIn(min = 48.dp)
                    .testTag("nav_home_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Home,
                        contentDescription = "Home",
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Home",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 2. Subscription (#1E40AF Royal Blue)
            Button(
                onClick = onSubscriptionClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArenaSubscriptionBlue,
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, ArenaBlue.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1.1f)
                    .heightIn(min = 48.dp)
                    .testTag("nav_subscription_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.WorkspacePremium,
                        contentDescription = "Subscription",
                        tint = ArenaGoldBright,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Subscription",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 3. + Go Live + (Glowing green/blue-accented or crimson live button)
            Box(
                modifier = Modifier
                    .weight(1.25f)
                    .heightIn(min = 48.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(8.dp),
                        ambientColor = ArenaRed,
                        spotColor = ArenaRed
                    )
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(ArenaRed, ArenaRedDark)
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .clickable(onClick = onGoLiveClick)
                    .testTag("nav_go_live_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LiveTv,
                        contentDescription = "Go Live",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "+ Go Live +",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 4. Admin (Gold / Blue tint)
            Button(
                onClick = onAdminClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArenaGoldTint,
                    contentColor = ArenaGold
                ),
                border = BorderStroke(1.dp, ArenaGoldBorder),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(0.95f)
                    .heightIn(min = 48.dp)
                    .testTag("nav_admin_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = "Admin",
                        tint = ArenaBlueBright,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Admin",
                        style = MaterialTheme.typography.labelMedium,
                        color = ArenaGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
