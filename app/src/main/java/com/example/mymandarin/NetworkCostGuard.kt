package com.example.mymandarin

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.io.IOException

/** Prevents large model downloads on metered networks and reports disconnected devices clearly. */
object NetworkCostGuard {
    fun isUnmetered(context: Context): Boolean {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    }

    fun requireUnmetered(context: Context) {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: throw IOException("Cannot check the internet connection. Try again when the connection is available.")
        val network = manager.activeNetwork
            ?: throw IOException("No internet connection. Turn on Wi-Fi or mobile data, then retry. Already downloaded offline models can still be restored.")
        val capabilities = manager.getNetworkCapabilities(network)
            ?: throw IOException("No internet connection is available. Turn on Wi-Fi or mobile data, then retry. Already downloaded offline models can still be restored.")
        if (!capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
            throw IOException("No internet connection. Turn on Wi-Fi or mobile data, then retry. Already downloaded offline models can still be restored.")
        }
        if (!capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)) {
            throw IOException("Model downloads require unmetered Wi-Fi. Mobile-data downloads are blocked to avoid data charges. Already downloaded offline models can still be restored.")
        }
    }
}
