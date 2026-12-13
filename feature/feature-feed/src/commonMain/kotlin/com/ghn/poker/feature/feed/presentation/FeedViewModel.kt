package com.ghn.poker.feature.feed.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.ghn.gizmodb.common.models.NewsCategory
import com.ghn.poker.core.network.ApiResponse
import com.ghn.poker.feature.feed.domain.model.FeedItem
import com.ghn.poker.feature.feed.domain.usecase.FeedUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FeedViewModel(
    private val feedUseCase: FeedUseCase
) : ViewModel() {

    val state: StateFlow<FeedState>
        field = MutableStateFlow(FeedState())

    private val actions = MutableSharedFlow<FeedAction>(replay = 1)

    init {
        viewModelScope.launch {
            actions.collect { action ->
                Logger.d("FeedViewModel") { "Action: $action" }
                handleAction(action)
            }
        }
        onDispatch(FeedAction.Init)
    }

    fun onDispatch(action: FeedAction) {
        actions.tryEmit(action)
    }

    private suspend fun handleAction(action: FeedAction) {
        when (action) {
            FeedAction.Init -> getFeed(refresh = false)
            FeedAction.Refresh -> getFeed(refresh = true)
            is FeedAction.OnTabItemClick -> state.update { it.copy(tabIndex = action.index) }
        }
    }

    private suspend fun getFeed(refresh: Boolean) {
        state.update {
            if (refresh) it.copy(isRefreshing = true) else it.copy(feed = LoadableDataState.Loading)
        }
        val feed = when (val result = feedUseCase.getFeed()) {
            is ApiResponse.Error -> {
                Logger.e { "Rss fetch failed $result" }
                if (refresh && state.value.feed.isLoaded) state.value.feed else LoadableDataState.Error
            }

            is ApiResponse.Success -> {
                val groups = result.body.groupBy { it.category }
                val news = groups[NewsCategory.NEWS].orEmpty()
                val strategy = groups[NewsCategory.STRATEGY].orEmpty()
                if (news.isEmpty() && strategy.isEmpty()) {
                    LoadableDataState.Empty
                } else {
                    LoadableDataState.Loaded(FeedsContainer(news, strategy))
                }
            }
        }
        state.update {
            val onlyStrategy = feed.dataOrNull?.items?.isEmpty() == true
            it.copy(feed = feed, isRefreshing = false, tabIndex = if (onlyStrategy) 1 else it.tabIndex)
        }
    }
}

data class FeedState(
    val tabIndex: Int = 0,
    val feed: LoadableDataState<FeedsContainer> = LoadableDataState.Loading,
    val isRefreshing: Boolean = false
) {
    fun stories(compact: Boolean): List<FeedItem> = if (compact && tabIndex == 0) feed.dataOrNull?.items.orEmpty() else selectedFeed

    val selectedFeed: List<FeedItem>
        get() {
            if (feed !is LoadableDataState.Loaded) return emptyList()
            return if (tabIndex == 0) feed.data.articles else feed.data.strategy
        }
}

data class FeedsContainer(
    val items: List<FeedItem>,
    val strategy: List<FeedItem>,
) {
    // Keep a list below the cover even on days with only a handful of stories.
    val featured = items.take((items.size - 1).coerceIn(1, 7))
    val articles = items.drop(featured.size)
}

sealed interface FeedAction {
    data object Init : FeedAction
    data class OnTabItemClick(val index: Int) : FeedAction
    data object Refresh : FeedAction
}

sealed interface FeedEffect

sealed class LoadableDataState<out T> {
    data object Loading : LoadableDataState<Nothing>()

    data object Empty : LoadableDataState<Nothing>()

    data object Error : LoadableDataState<Nothing>()

    data class Loaded<out T>(val data: T) : LoadableDataState<T>()

    val dataOrNull: T?
        get() = (this as? Loaded<T>)?.data

    val isLoading: Boolean get() = this is Loading
    val isLoaded: Boolean get() = this is Loaded
}
