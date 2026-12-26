package com.example.core.config

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ConnectivityStatus {
    CONNECTED,
    SLOW,
    OFFLINE,
}

class NetworkMonitor(context: Context) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _status = MutableStateFlow(currentStatus())
    val status: StateFlow<ConnectivityStatus> = _status.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _status.value = currentStatus()
        }

        override fun onLost(network: Network) {
            _status.value = currentStatus()
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities,
        ) {
            _status.value = mapCapabilities(networkCapabilities)
        }
    }

    init {
        runCatching {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            connectivityManager.registerNetworkCallback(request, callback)
        }
    }

    fun refresh(): ConnectivityStatus {
        val status = currentStatus()
        _status.value = status
        return status
    }

    private fun currentStatus(): ConnectivityStatus {
        val network = connectivityManager.activeNetwork ?: return ConnectivityStatus.OFFLINE
        val caps = connectivityManager.getNetworkCapabilities(network) ?: return ConnectivityStatus.OFFLINE
        return mapCapabilities(caps)
    }

    private fun mapCapabilities(caps: NetworkCapabilities): ConnectivityStatus {
        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        if (!hasInternet) return ConnectivityStatus.OFFLINE
        val downstreamKbps = caps.linkDownstreamBandwidthKbps
        return if (downstreamKbps in 1..400) ConnectivityStatus.SLOW else ConnectivityStatus.CONNECTED
    }

    fun unregister() {
        runCatching { connectivityManager.unregisterNetworkCallback(callback) }
    }
}
