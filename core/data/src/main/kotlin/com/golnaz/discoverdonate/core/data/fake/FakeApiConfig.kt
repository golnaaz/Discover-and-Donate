package com.golnaz.discoverdonate.core.data.fake

enum class FakeApiMode { SUCCESS, ALWAYS_FAIL, FLAKY }
internal object FakeApiConfig {
    val catalogDelay = 1_500L
    val donationDelay = 2_000L
    val mode: FakeApiMode = FakeApiMode.FLAKY
    val failureRate = 0.4f  // used when mode = FLAKY
}