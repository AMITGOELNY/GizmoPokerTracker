package com.ghn.poker.feature.feed.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghn.gizmodb.common.models.NewsCategory
import com.ghn.poker.core.preferences.NewsPreferences
import com.ghn.poker.core.ui.components.GizmoLoadingIndicator
import com.ghn.poker.core.ui.components.Velvet.ControlSize
import com.ghn.poker.core.ui.components.Velvet.FeatureTitle
import com.ghn.poker.core.ui.components.Velvet.Gold
import com.ghn.poker.core.ui.components.Velvet.Inkwell
import com.ghn.poker.core.ui.components.Velvet.Ivory
import com.ghn.poker.core.ui.components.Velvet.Mist
import com.ghn.poker.core.ui.components.VelvetHeader
import com.ghn.poker.core.ui.components.VelvetSectionTitle
import com.ghn.poker.core.ui.components.VelvetSurface
import com.ghn.poker.core.ui.preview.PHONE_HEIGHT
import com.ghn.poker.core.ui.preview.PHONE_WIDTH
import com.ghn.poker.core.ui.preview.PreviewDevices
import com.ghn.poker.core.ui.preview.SurfacePreview
import com.ghn.poker.feature.feed.domain.model.FeedItem
import com.ghn.poker.feature.feed.presentation.FeedAction
import com.ghn.poker.feature.feed.presentation.FeedState
import com.ghn.poker.feature.feed.presentation.FeedViewModel
import com.ghn.poker.feature.feed.presentation.FeedsContainer
import com.ghn.poker.feature.feed.presentation.LoadableDataState
import gizmopoker.core.core_resources.generated.resources.try_again
import gizmopoker.feature.feature_feed.generated.resources.*
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import gizmopoker.core.core_resources.generated.resources.Res as CoreRes

@Composable
fun FeedScreen(
    viewModel: FeedViewModel = koinViewModel(),
    onFeedItemClick: (String) -> Unit
) {
    val preferences = koinInject<NewsPreferences>()
    val compact by preferences.compactLayout.collectAsState()
    val state by viewModel.state.collectAsState()
    FeedScreenContent(state, compact, viewModel::onDispatch, onFeedItemClick)
}

@Composable
private fun FeedScreenContent(
    state: FeedState,
    compact: Boolean,
    onAction: (FeedAction) -> Unit,
    onFeedItemClick: (String) -> Unit
) {
    VelvetSurface {
        VelvetHeader(stringResource(Res.string.news_feed))
        when (state.feed) {
            LoadableDataState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                GizmoLoadingIndicator()
            }

            LoadableDataState.Empty, LoadableDataState.Error -> {
                val error = state.feed == LoadableDataState.Error
                NewsMessage(
                    stringResource(if (error) Res.string.feed_error_title else Res.string.feed_empty_title),
                    stringResource(if (error) Res.string.feed_error_message else Res.string.feed_empty_message),
                    stringResource(if (error) CoreRes.string.try_again else Res.string.feed_refresh)
                ) { onAction(FeedAction.Init) }
            }

            is LoadableDataState.Loaded -> {
                val refresh = { onAction(FeedAction.Refresh) }
                FeedTabs(state, onAction)
                val pullState = rememberPullToRefreshState()
                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = refresh,
                    state = pullState,
                    modifier = Modifier.fillMaxSize(),
                    indicator = {
                        PullToRefreshDefaults.Indicator(
                            state = pullState,
                            isRefreshing = state.isRefreshing,
                            modifier = Modifier.align(Alignment.TopCenter),
                            containerColor = Gold,
                            color = Inkwell
                        )
                    }
                ) {
                    AnimatedContent(
                        targetState = state,
                        contentKey = { it.tabIndex },
                        transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(130)) },
                        label = "News section"
                    ) { current ->
                        NewsList(current, compact, refresh, onFeedItemClick)
                    }
                }
            }
        }
    }
}

@Composable
private fun NewsList(
    state: FeedState,
    compact: Boolean,
    onRefresh: () -> Unit,
    onFeedItemClick: (String) -> Unit
) {
    val index = state.tabIndex
    val covers = if (compact || index != 0) emptyList() else state.feed.dataOrNull?.featured.orEmpty()
    val stories = state.stories(compact)
    if (covers.isEmpty() && stories.isEmpty()) {
        NewsMessage(
            stringResource(if (index == 0) Res.string.feed_empty_title else Res.string.feed_section_empty_title),
            stringResource(if (index == 0) Res.string.feed_empty_message else Res.string.feed_section_empty_message),
            stringResource(Res.string.feed_refresh),
            onRefresh
        )
        return
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 18.dp)
    ) {
        if (covers.isNotEmpty()) {
            item { FeaturedStories(covers, onFeedItemClick) }
            if (stories.isNotEmpty()) {
                item {
                    VelvetSectionTitle(
                        stringResource(Res.string.more_stories),
                        Modifier.padding(start = 20.dp, top = 12.dp)
                    )
                }
            }
        }
        items(stories) { story ->
            StoryRow(story, compact) { onFeedItemClick(story.link) }
        }
    }
}

@Composable
private fun FeedTabs(state: FeedState, onAction: (FeedAction) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 14.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            Modifier.weight(1f).widthIn(max = 360.dp).clip(CircleShape)
                .background(Color(0x66021714)).padding(4.dp).selectableGroup()
        ) {
            listOf(Res.string.articles, Res.string.strategy).forEachIndexed { index, title ->
                val active = index == state.tabIndex
                val fill by animateColorAsState(if (active) Gold else Color.Transparent, label = "Category")
                Text(
                    stringResource(title),
                    modifier = Modifier.weight(1f).clip(CircleShape).background(fill)
                        .selectable(active, role = Role.Tab) { onAction(FeedAction.OnTabItemClick(index)) }
                        .padding(vertical = 10.dp),
                    fontWeight = FontWeight.SemiBold,
                    autoSize = ControlSize,
                    lineHeight = 20.sp,
                    maxLines = 1,
                    color = if (active) Inkwell else Ivory,
                    textAlign = TextAlign.Center
                )
            }
        }
        IconButton(
            onClick = { onAction(FeedAction.Refresh) },
            enabled = !state.isRefreshing,
            colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0x66021714), contentColor = Gold)
        ) {
            Icon(Icons.Default.Refresh, stringResource(Res.string.feed_refresh))
        }
    }
}

@Composable
private fun NewsMessage(title: String, message: String, action: String, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StoryArtwork(Modifier.size(116.dp).clip(CircleShape), featured = false)
        Text(
            title,
            Modifier.padding(top = 24.dp),
            style = FeatureTitle,
            color = Ivory,
            textAlign = TextAlign.Center
        )
        Text(
            message,
            Modifier.padding(vertical = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = Mist,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Inkwell)
        ) {
            Text(action)
        }
    }
}

private fun sampleFeed(): FeedsContainer {
    fun story(title: String, day: Int, category: NewsCategory = NewsCategory.NEWS) = FeedItem(
        link = "",
        image = "",
        title = title,
        pubDate = LocalDate(2026, 7, day),
        category = category,
        site = if (category == NewsCategory.NEWS) "The Rail" else "Study Room"
    )
    return FeedsContainer(
        items = listOf(
            story("Final table set after a marathon night in Las Vegas", 18),
            story("Miami hosts the summer championship", 18),
            story("A first bracelet on the last hand of the night", 17),
            story("A new tournament series brings deep stacks to the East Coast", 16),
            story("Local qualifier takes the chip lead into day three", 16),
            story("Big O draws a record field", 15),
            story("Heads-up challenge ends in a split pot", 14),
            story("Five hands that shaped the main event", 13),
            story("Weekend schedule adds a second flight for the mystery bounty", 12)
        ),
        strategy = listOf(
            story("When to check back top pair on a connected board", 17, NewsCategory.STRATEGY),
            story("Sizing your river bet for thin value", 14, NewsCategory.STRATEGY)
        )
    )
}

@Composable
private fun FeedPreview(state: FeedState, compact: Boolean = false) = SurfacePreview {
    FeedScreenContent(state, compact, onAction = {}, onFeedItemClick = {})
}

@PreviewDevices
@Composable
private fun VisualFeedPreview() = FeedPreview(FeedState(feed = LoadableDataState.Loaded(sampleFeed())))

@Preview(name = "Compact list", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun CompactFeedPreview() = FeedPreview(FeedState(feed = LoadableDataState.Loaded(sampleFeed())), compact = true)

@Preview(name = "Strategy", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun StrategyFeedPreview() = FeedPreview(FeedState(tabIndex = 1, feed = LoadableDataState.Loaded(sampleFeed())))

@Preview(name = "Loading", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun LoadingFeedPreview() = FeedPreview(FeedState())

@Preview(name = "Empty", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun EmptyFeedPreview() = FeedPreview(FeedState(feed = LoadableDataState.Empty))

@Preview(name = "Error", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun ErrorFeedPreview() = FeedPreview(FeedState(feed = LoadableDataState.Error))
