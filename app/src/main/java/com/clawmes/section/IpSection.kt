package com.clawmes.section

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Uri
import com.clawmes.report.ReportSection
import com.clawmes.report.section
import com.clawmes.report.yesNo
import com.clawmes.source.IpInfoClient
import com.clawmes.source.internetNetworks
import com.clawmes.source.ipv6ByInterface
import com.clawmes.source.isGlobalUnicast

suspend fun ipSection(ctx: Context): ReportSection = section("IP Address") {
    val cm = ctx.getSystemService(ConnectivityManager::class.java)
    val networks = internetNetworks(ctx)
    item("VPN active") { yesNo(networks.any { it.isVpn }) }
    item("System proxy") {
        cm.defaultProxy?.let { proxy ->
            proxy.pacFileUrl.takeUnless { it == Uri.EMPTY }?.toString() ?: "${proxy.host}:${proxy.port}"
        }
    }
    item("Egress IP (ipinfo)") { IpInfoClient.egress() }
    group("Underlying network", networks.filterNot { it.isVpn }) { net ->
        item("${net.transport.label} link") { net.link?.describe() }
        item("Egress via ${net.transport.label} (ipinfo)") { IpInfoClient.egress(net.network) }
    }
    group("Global IPv6", networks.ipv6ByInterface { it.isGlobalUnicast() }) { (nic, addresses) ->
        item("IPv6 on $nic") { addresses.joinToString("\n") }
        item("IPv6 on $nic (ipinfo)") { IpInfoClient.locate(addresses.first()) }
    }
}

private fun LinkProperties.describe(): String = buildList {
    add("Interface $interfaceName")
    linkAddresses.forEach { add("Address ${it.address.hostAddress}") }
    routes.filter { it.isDefaultRoute && it.hasGateway() }.forEach { add("Gateway ${it.gateway?.hostAddress}") }
    dnsServers.forEach { add("DNS ${it.hostAddress}") }
    domains?.let { add("Domains $it") }
    privateDnsServerName?.let { add("Private DNS $it") }
    add("Private DNS active ${yesNo(isPrivateDnsActive)}")
}.joinToString("\n")
