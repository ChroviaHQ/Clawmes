package com.clawmes.source

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import java.net.Inet6Address

enum class Transport(val label: String, val capability: Int?) {
    VPN("VPN", NetworkCapabilities.TRANSPORT_VPN),
    WIFI("Wi-Fi", NetworkCapabilities.TRANSPORT_WIFI),
    CELLULAR("Cellular", NetworkCapabilities.TRANSPORT_CELLULAR),
    ETHERNET("Ethernet", NetworkCapabilities.TRANSPORT_ETHERNET),
    OTHER("Other", null),
}

class InternetNetwork(val network: Network, val transport: Transport, val link: LinkProperties?) {
    val isVpn get() = transport == Transport.VPN

    fun ipv6(accept: (Inet6Address) -> Boolean): List<String> =
        link?.linkAddresses.orEmpty()
            .map { it.address }
            .filterIsInstance<Inet6Address>()
            .filter(accept)
            .map { it.hostAddress.orEmpty().substringBefore('%') }
            .distinct()
}

@Suppress("DEPRECATION")
fun internetNetworks(ctx: Context): List<InternetNetwork> {
    val cm = ctx.getSystemService(ConnectivityManager::class.java)
    return cm.allNetworks.mapNotNull { network ->
        val caps = cm.getNetworkCapabilities(network)
            ?.takeIf { it.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) }
            ?: return@mapNotNull null
        val transport = Transport.entries.first { it.capability == null || caps.hasTransport(it.capability) }
        InternetNetwork(network, transport, cm.getLinkProperties(network))
    }
}

fun List<InternetNetwork>.ipv6ByInterface(accept: (Inet6Address) -> Boolean): List<Pair<String, List<String>>> =
    mapNotNull { net -> net.link?.interfaceName?.let { it to net.ipv6(accept) } }
        .filter { (_, addresses) -> addresses.isNotEmpty() }

fun Inet6Address.isGlobalUnicast(): Boolean =
    !isLinkLocalAddress && !isSiteLocalAddress && !isLoopbackAddress && !isAnyLocalAddress &&
        (address[0].toInt() and 0xfe) != 0xfc
