package com.example.mymandarin

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.io.IOException

/** Blocks large model downloads on metered networks so no mobile-data charges are triggered. */
object NetworkCostGuard {
    fun isUnmetered(context: Context): Boolean {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    }

    fun requireUnmetered(context: Context) {
        if (!isUnmetered(context)) {
            throw IOException("Model downloads are blocked on metered networks. Connect to unmetered Wi-Fi; no mobile-data or paid download fallback is used.")
        }
    }
}
