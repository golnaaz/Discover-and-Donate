package com.golnaz.discoverdonate.feature.discover.ui

sealed interface DiscoverEvent {
    data class OnError(val message: String) : DiscoverEvent
}