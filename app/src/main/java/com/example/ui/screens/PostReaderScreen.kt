package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.text.style.URLSpan
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.HtmlCompat
import coil.compose.AsyncImage
import com.example.data.BlogPost
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.ArenaBlue
import com.example.ui.theme.ArenaBlueBright
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGoldBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ArenaTextPrimary
import com.example.ui.theme.ArenaTextSecondary

@Composable
fun PostReaderScreen(
    post: BlogPost,
    onHomeBackClick: () -> Unit,
    onAdvertiseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val inlineImages = remember(post.id, post.htmlContent) {
        extractImageUrls(post.htmlContent).filter { it != post.thumbnailUrl }
    }
    val annotatedBody = remember(post.id, post.htmlContent) {
        htmlToAnnotatedString(post.htmlContent) { url ->
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaBackground)
    ) {
        // Reader Top Bar (no TV player)
        Surface(
            color = ArenaSurface,
            border = BorderStroke(1.dp, ArenaBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onHomeBackClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArenaBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("post_reader_home_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Home",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Home", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onAdvertiseClick,
                    border = BorderStroke(1.dp, ArenaGoldBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ArenaSurfaceElevated,
                        contentColor = ArenaGold
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("post_reader_advertise_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Campaign,
                        contentDescription = "Advertise With Us",
                        tint = ArenaGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Advertise With Us", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = post.title,
                color = ArenaTextPrimary,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${post.publishedFormatted} • ${post.authorName}",
                    color = ArenaTextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )

                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(post.link)))
                        }
                    },
                    border = BorderStroke(1.dp, ArenaBorder),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.OpenInNew,
                        contentDescription = "Open Original Post",
                        tint = ArenaBlueBright,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Browser",
                        color = ArenaBlueBright,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            if (!post.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = post.thumbnailUrl,
                    contentDescription = post.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, ArenaBorder, RoundedCornerShape(12.dp))
                )
            }

            Surface(
                color = ArenaSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ArenaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = annotatedBody,
                        color = ArenaTextPrimary,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 24.sp
                    )

                    inlineImages.take(4).forEach { imageUrl ->
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = post.title,
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, ArenaBorder, RoundedCornerShape(10.dp))
                        )
                    }
                }
            }
        }
    }
}

private fun extractImageUrls(html: String): List<String> {
    val imgRegex = Regex("""<img[^>]+src=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    return imgRegex.findAll(html)
        .mapNotNull { it.groupValues.getOrNull(1)?.trim() }
        .filter { it.startsWith("http://") || it.startsWith("https://") }
        .distinct()
        .toList()
}

private fun htmlToAnnotatedString(
    html: String,
    onLinkClick: (String) -> Unit
): AnnotatedString {
    val spanned = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY)
    val plain = spanned.toString().replace("\uFFFC", "").trim()
    val urlSpans = spanned.getSpans(0, spanned.length, URLSpan::class.java)

    return buildAnnotatedString {
        append(plain)
        urlSpans.forEach { span ->
            val start = spanned.getSpanStart(span).coerceIn(0, plain.length)
            val end = spanned.getSpanEnd(span).coerceIn(start, plain.length)
            if (start < end) {
                addLink(
                    LinkAnnotation.Url(
                        url = span.url,
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = ArenaBlueBright,
                                textDecoration = TextDecoration.Underline
                            )
                        ),
                        linkInteractionListener = {
                            onLinkClick(span.url)
                        }
                    ),
                    start = start,
                    end = end
                )
            }
        }
    }
}
