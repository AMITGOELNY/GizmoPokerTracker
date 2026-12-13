package com.ghn.poker.feature.feed.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.ghn.poker.core.ui.components.Velvet.FeatureTitle
import com.ghn.poker.core.ui.components.Velvet.Gold
import com.ghn.poker.core.ui.components.Velvet.Hairline
import com.ghn.poker.core.ui.components.Velvet.Inkwell
import com.ghn.poker.core.ui.components.Velvet.Ivory
import com.ghn.poker.core.ui.components.Velvet.Mist
import com.ghn.poker.feature.feed.domain.model.FeedItem
import gizmopoker.core.core_resources.generated.resources.ic_spades
import gizmopoker.core.core_resources.generated.resources.velvet_chip_top
import gizmopoker.feature.feature_feed.generated.resources.Res
import gizmopoker.feature.feature_feed.generated.resources.featured
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import gizmopoker.core.core_resources.generated.resources.Res as CoreRes

@Composable
internal fun FeaturedStories(stories: List<FeedItem>, onOpen: (String) -> Unit) {
    val pager = rememberPagerState { stories.size }
    val preview = LocalInspectionMode.current
    val entrance = remember { Animatable(if (preview) 1f else 0f) }
    LaunchedEffect(Unit) { entrance.animateTo(1f, tween(520)) }
    HorizontalPager(
        state = pager,
        contentPadding = PaddingValues(horizontal = 20.dp),
        pageSpacing = 12.dp,
        modifier = Modifier.fillMaxWidth().graphicsLayer {
            alpha = entrance.value
            translationY = (1f - entrance.value) * 14.dp.toPx()
        }
    ) { page ->
        val story = stories[page]
        val shape = RoundedCornerShape(20.dp)
        Box(
            Modifier.fillMaxWidth().clip(shape)
                .border(1.dp, Gold.copy(.28f), shape)
                .clickable(role = Role.Button) { onOpen(story.link) }
        ) {
            StoryPhoto(
                story.image,
                Modifier.matchParentSize().graphicsLayer {
                    val offset = pager.getOffsetDistanceInPages(page).coerceIn(-1f, 1f)
                    scaleX = 1.12f
                    scaleY = 1.12f
                    translationX = -offset * size.width * .06f
                },
                featured = true
            )
            Box(
                Modifier.matchParentSize().background(
                    Brush.verticalGradient(
                        0f to Color(0x11000908),
                        .22f to Color(0x40000908),
                        .6f to Color(0xD9000E0D),
                        1f to Color(0xFF021311)
                    )
                )
            )
            Column(
                Modifier.fillMaxWidth().heightIn(min = 200.dp).padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    Modifier.background(Inkwell.copy(.93f), CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(painterResource(CoreRes.drawable.ic_spades), null, Modifier.size(13.dp), tint = Gold)
                    Text(
                        stringResource(Res.string.featured).uppercase(),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.4.sp,
                        color = Gold
                    )
                }
                Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StoryCredit(story)
                    Text(
                        story.title,
                        style = FeatureTitle,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        color = Ivory
                    )
                }
            }
        }
    }
    if (stories.size > 1) {
        Row(
            Modifier.fillMaxWidth().padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            repeat(stories.size) { index ->
                val focus = 1f - abs(pager.getOffsetDistanceInPages(index)).coerceAtMost(1f)
                Spacer(Modifier.size(width = (6 + 16 * focus).dp, height = 5.dp).background(Gold.copy(.28f + .72f * focus), CircleShape))
            }
        }
    }
}

@Composable
internal fun StoryRow(story: FeedItem, compact: Boolean, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 20.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = if (compact) 10.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                StoryCredit(story)
                Text(
                    story.title,
                    color = Ivory,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    maxLines = if (compact) 2 else 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!compact) {
                StoryPhoto(story.image, Modifier.size(80.dp, 68.dp).clip(RoundedCornerShape(12.dp)), featured = false)
            }
        }
        HorizontalDivider(color = Hairline)
    }
}

@Composable
private fun StoryCredit(story: FeedItem) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (story.site.isNotBlank()) {
            Text(
                story.site,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = Gold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            story.dateFormatted,
            color = Mist,
            fontSize = 13.sp,
            lineHeight = 17.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StoryPhoto(url: String, modifier: Modifier, featured: Boolean) {
    var failed by remember(url) { mutableStateOf(false) }
    if (url.isBlank() || failed) {
        StoryArtwork(modifier, featured)
    } else {
        val context = LocalPlatformContext.current
        AsyncImage(
            model = remember(context, url) { ImageRequest.Builder(context).data(url).crossfade(220).build() },
            contentDescription = null,
            onError = { failed = true },
            contentScale = ContentScale.Crop,
            modifier = modifier.background(Inkwell)
        )
    }
}

@Composable
internal fun StoryArtwork(modifier: Modifier, featured: Boolean) {
    Box(
        modifier.background(Brush.linearGradient(listOf(Color(0xFF145245), Color(0xFF03221E))))
            .drawBehind {
                val center = Offset(size.width * .76f, size.height * .32f)
                repeat(3) {
                    drawCircle(Gold, size.width * (.41f + it * .015f), center, .4f, style = Stroke(1.dp.toPx()))
                }
            }
    ) {
        Image(
            painterResource(CoreRes.drawable.velvet_chip_top),
            null,
            Modifier.fillMaxSize().graphicsLayer {
                scaleX = if (featured) .9f else .85f
                scaleY = scaleX
                translationX = if (featured) size.width * .19f else 0f
                translationY = if (featured) size.height * -.14f else 0f
                rotationZ = -12f
            }
        )
    }
}
