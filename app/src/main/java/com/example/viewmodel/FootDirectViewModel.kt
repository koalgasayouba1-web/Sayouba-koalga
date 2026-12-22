package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FavoritesPreferences
import com.example.data.FootballRepository
import com.example.data.LeaguesCatalog
import com.example.model.AppTab
import com.example.model.FavoriteClub
import com.example.model.FootballMatch
import com.example.model.LeagueInfo
import com.example.model.LeagueStandings
import com.example.model.MatchDetail
import com.example.model.NewsArticle
import com.example.model.ThemeMode
import com.example.model.UiState
import com.example.util.DateFormatFr
import com.example.util.DateOption
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class MainUiState(
    val activeTab: AppTab = AppTab.LIVE,
    val dateOptions: List<DateOption> = DateFormatFr.buildDateStrip(),
    val selectedDateIndex: Int = 2, // Today
    val selectedMatchFilter: String = "ALL", // ALL, LIVE, FAVORITES, or league.code
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val matchesState: UiState<List<FootballMatch>> = UiState.Loading,
    val isRefreshingMatches: Boolean = false,
    val lastUpdatedLabel: String? = null,
    val selectedMatch: FootballMatch? = null,
    val matchDetailState: UiState<MatchDetail> = UiState.Loading,
    val isRefreshingDetail: Boolean = false,
    val newsState: UiState<List<NewsArticle>> = UiState.Loading,
    val isRefreshingNews: Boolean = false,
    val selectedNewsFilter: String = "Toutes",
    val selectedArticle: NewsArticle? = null,
    val selectedStandingsLeague: LeagueInfo = LeaguesCatalog.LIGUE_1,
    val standingsState: UiState<LeagueStandings> = UiState.Loading,
    val showSettingsSheet: Boolean = false
)

class FootDirectViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FootballRepository()
    private val preferences = FavoritesPreferences(application.applicationContext)

    private val standingsCache = mutableMapOf<String, LeagueStandings>()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val favoriteMatchIds: StateFlow<Set<String>> = preferences.favoriteMatchIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val favoriteClubs: StateFlow<List<FavoriteClub>> = preferences.favoriteClubs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val themeMode: StateFlow<ThemeMode> = preferences.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.DARK)

    val autoRefreshEnabled: StateFlow<Boolean> = preferences.autoRefreshEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    init {
        loadMatches(showLoading = true)
        loadNews(showLoading = true)
        loadStandings(LeaguesCatalog.LIGUE_1, forceRefresh = false)
        startLivePollingTicker()
    }

    private fun startLivePollingTicker() {
        viewModelScope.launch {
            while (isActive) {
                delay(45_000L)
                if (autoRefreshEnabled.value) {
                    val state = _uiState.value
                    val isToday = state.dateOptions.getOrNull(state.selectedDateIndex)?.isToday == true
                    if (isToday && state.selectedMatch == null && state.activeTab == AppTab.LIVE) {
                        loadMatches(showLoading = false, isUserPull = false)
                    } else if (state.selectedMatch?.isLive == true) {
                        refreshSelectedMatchDetail(silent = true)
                    }
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectDate(index: Int) {
        if (index == _uiState.value.selectedDateIndex) return
        _uiState.update { it.copy(selectedDateIndex = index) }
        loadMatches(showLoading = true)
    }

    fun selectMatchFilter(filter: String) {
        _uiState.update { it.copy(selectedMatchFilter = filter) }
    }

    fun toggleSearch(active: Boolean) {
        _uiState.update {
            it.copy(
                isSearchActive = active,
                searchQuery = if (active) it.searchQuery else ""
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun loadMatches(showLoading: Boolean = false, isUserPull: Boolean = false) {
        val selectedDate = _uiState.value.dateOptions
            .getOrNull(_uiState.value.selectedDateIndex)
            ?.apiParam ?: return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    matchesState = if (showLoading) UiState.Loading else it.matchesState,
                    isRefreshingMatches = isUserPull
                )
            }
            val result = repository.fetchMatchesForDate(selectedDate)
            result.fold(
                onSuccess = { list ->
                    _uiState.update { current ->
                        val updatedSelected = current.selectedMatch?.let { sel ->
                            list.firstOrNull { it.id == sel.id } ?: sel
                        }
                        current.copy(
                            matchesState = UiState.Success(list),
                            isRefreshingMatches = false,
                            lastUpdatedLabel = "Mis à jour à ${DateFormatFr.formatHourMinute(System.currentTimeMillis())}",
                            selectedMatch = updatedSelected
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { current ->
                        val nextState = if (current.matchesState is UiState.Success && !showLoading) {
                            current.matchesState
                        } else {
                            UiState.Error(err.message ?: "Impossible de charger les scores en direct.")
                        }
                        current.copy(
                            matchesState = nextState,
                            isRefreshingMatches = false
                        )
                    }
                }
            )
        }
    }

    fun openMatchDetail(match: FootballMatch) {
        _uiState.update {
            it.copy(
                selectedMatch = match,
                matchDetailState = UiState.Loading
            )
        }
        refreshSelectedMatchDetail(silent = false)
    }

    fun closeMatchDetail() {
        _uiState.update { it.copy(selectedMatch = null) }
    }

    fun refreshSelectedMatchDetail(silent: Boolean = false) {
        val match = _uiState.value.selectedMatch ?: return
        viewModelScope.launch {
            if (!silent) {
                _uiState.update {
                    it.copy(
                        matchDetailState = if (it.matchDetailState is UiState.Success) it.matchDetailState else UiState.Loading,
                        isRefreshingDetail = true
                    )
                }
            }
            repository.fetchMatchDetail(match).fold(
                onSuccess = { detail ->
                    _uiState.update {
                        if (it.selectedMatch?.id == match.id) {
                            it.copy(
                                selectedMatch = detail.match,
                                matchDetailState = UiState.Success(detail),
                                isRefreshingDetail = false
                            )
                        } else it
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        if (it.selectedMatch?.id == match.id) {
                            val next = if (it.matchDetailState is UiState.Success) {
                                it.matchDetailState
                            } else {
                                UiState.Error(err.message ?: "Détails du match momentanément indisponibles.")
                            }
                            it.copy(
                                matchDetailState = next,
                                isRefreshingDetail = false
                            )
                        } else it
                    }
                }
            )
        }
    }

    fun loadNews(showLoading: Boolean = false, isUserPull: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    newsState = if (showLoading) UiState.Loading else it.newsState,
                    isRefreshingNews = isUserPull
                )
            }
            repository.fetchNews().fold(
                onSuccess = { articles ->
                    _uiState.update {
                        it.copy(
                            newsState = UiState.Success(articles),
                            isRefreshingNews = false
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        val next = if (it.newsState is UiState.Success && !showLoading) {
                            it.newsState
                        } else {
                            UiState.Error(err.message ?: "Impossible de charger les actualités.")
                        }
                        it.copy(
                            newsState = next,
                            isRefreshingNews = false
                        )
                    }
                }
            )
        }
    }

    fun selectNewsFilter(filter: String) {
        _uiState.update { it.copy(selectedNewsFilter = filter) }
    }

    fun openArticle(article: NewsArticle) {
        _uiState.update { it.copy(selectedArticle = article) }
    }

    fun closeArticle() {
        _uiState.update { it.copy(selectedArticle = null) }
    }

    fun selectStandingsLeague(league: LeagueInfo) {
        _uiState.update { it.copy(selectedStandingsLeague = league) }
        loadStandings(league, forceRefresh = false)
    }

    fun loadStandings(league: LeagueInfo, forceRefresh: Boolean) {
        val cached = standingsCache[league.code]
        if (cached != null && !forceRefresh) {
            _uiState.update { it.copy(standingsState = UiState.Success(cached)) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(standingsState = UiState.Loading) }
            repository.fetchStandings(league).fold(
                onSuccess = { standings ->
                    standingsCache[league.code] = standings
                    _uiState.update {
                        if (it.selectedStandingsLeague.code == league.code) {
                            it.copy(standingsState = UiState.Success(standings))
                        } else it
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        if (it.selectedStandingsLeague.code == league.code) {
                            it.copy(
                                standingsState = UiState.Error(
                                    err.message ?: "Classement indisponible pour ${league.shortNameFr}."
                                )
                            )
                        } else it
                    }
                }
            )
        }
    }

    fun toggleFavoriteMatch(matchId: String) {
        viewModelScope.launch {
            preferences.toggleFavoriteMatch(matchId)
        }
    }

    fun toggleFavoriteClub(club: FavoriteClub) {
        viewModelScope.launch {
            preferences.toggleFavoriteClub(club)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferences.setThemeMode(mode)
        }
    }

    fun setAutoRefresh(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setAutoRefresh(enabled)
        }
    }

    fun setSettingsSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showSettingsSheet = visible) }
    }
}
