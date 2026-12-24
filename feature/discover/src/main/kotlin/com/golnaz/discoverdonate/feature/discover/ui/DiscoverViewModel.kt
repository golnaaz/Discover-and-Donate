package com.golnaz.discoverdonate.feature.discover.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.golnaz.discoverdonate.core.domain.usecase.ObserveCatalog
import com.golnaz.discoverdonate.core.domain.usecase.RefreshCatalog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class DiscoverViewModel @Inject constructor(
    private val refreshCatalog: RefreshCatalog,
    observeCatalog: ObserveCatalog,
) : ViewModel() {

    private val _event = Channel<DiscoverEvent>()
    val event = _event.receiveAsFlow()

    internal val state = observeCatalog()
        .map { catalog ->
            val activeCampaigns = catalog.campaigns.filter { it.isActive }

            val urgentCampaign = catalog.urgentId?.let { id -> activeCampaigns.find { it.id == id } }
            val spotlightCampaign = catalog.spotlightId?.let { id -> activeCampaigns.find { it.id == id } }
            val highlighted = (urgentCampaign ?: spotlightCampaign)?.toUiState()

            val sections = catalog.categories.mapNotNull { category ->
                val campaigns = activeCampaigns
                    .filter { it.categoryId == category.id }
                    .map { it.toUiState() }
                    .toPersistentList()
                if (campaigns.isEmpty()) null
                else DiscoverUiState.Loaded.Section(category = category, campaigns = campaigns)
            }.toPersistentList()

            if (highlighted == null && sections.isEmpty()) return@map DiscoverUiState.Empty

            DiscoverUiState.Loaded(
                highlighted = highlighted,
                isUrgent = urgentCampaign != null,
                sections = sections,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DiscoverUiState.Loading,
        )

    init {
        viewModelScope.launch { runRefresh() }
    }

    fun retry() {
        viewModelScope.launch { runRefresh() }
    }

    private suspend fun runRefresh() {
        runCatching {
            refreshCatalog()
        }.onFailure { e ->
            if (e is CancellationException) throw e
            _event.send(DiscoverEvent.OnError(e.message ?: "Failed to load"))
        }
    }
}