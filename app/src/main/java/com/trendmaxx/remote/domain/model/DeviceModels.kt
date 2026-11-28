package com.trendmaxx.remote.domain.model

data class DiscoveredDevice(
    val alias: String,
    val ip: String,
    val port: String,
    val model: String,
    val version: String,
)

data class PairedDevice(
    val deviceId: String,
    val alias: String,
    val ip: String,
    val port: String,
    val lastUsedAt: Long = System.currentTimeMillis(),
)
