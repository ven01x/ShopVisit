package com.example.shopvisit.data.remote

enum class NetworkMode(val displayName: String) {
    ONLINE("Online"),
    OFFLINE("Offline"),
    FLAKY("Flaky Network (50% failure)");
}
