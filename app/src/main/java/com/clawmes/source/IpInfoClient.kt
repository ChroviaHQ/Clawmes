package com.clawmes.source

import android.net.Network
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object IpInfoClient {
    private const val TIMEOUT_MS = 8000

    fun egress(network: Network? = null): String = fetch("https://ipinfo.io/json", network)

    fun locate(address: String): String = fetch("https://ipinfo.io/$address/json", null)

    private fun fetch(url: String, network: Network?): String {
        val target = URL(url)
        val conn = (network?.openConnection(target) ?: target.openConnection()) as HttpURLConnection
        conn.connectTimeout = TIMEOUT_MS
        conn.readTimeout = TIMEOUT_MS
        val json = try {
            JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
        } finally {
            conn.disconnect()
        }
        val place = listOf("city", "region", "country").map(json::optString).filter { it.isNotEmpty() }.joinToString(", ")
        return listOf(json.optString("ip"), place, json.optString("org")).filter { it.isNotEmpty() }.joinToString("\n")
    }
}
