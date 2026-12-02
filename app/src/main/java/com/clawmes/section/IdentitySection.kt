package com.clawmes.section

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import com.clawmes.report.ReportSection
import com.clawmes.report.section
import com.clawmes.source.await
import com.clawmes.source.internetNetworks
import com.clawmes.source.ipv6ByInterface
import com.clawmes.source.widevineDeviceId
import com.google.android.gms.ads.identifier.AdvertisingIdClient
import com.google.android.gms.appset.AppSet
import com.google.android.gms.appset.AppSetIdInfo

@SuppressLint("HardwareIds")
suspend fun identitySection(ctx: Context): ReportSection = section(
    "Identity",
    note = "This app holds no runtime permissions. Values below are what any app can read by default.",
) {
    item("Android ID (per signing key)") {
        Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID)
    }
    item("Advertising ID") {
        val info = AdvertisingIdClient.getAdvertisingIdInfo(ctx)
        val limited = if (info.isLimitAdTrackingEnabled) " (ad tracking limited)" else ""
        "${info.id}$limited"
    }
    item("App Set ID") {
        val info = AppSet.getClient(ctx).appSetIdInfo.await()
        val scope = when (info.scope) {
            AppSetIdInfo.SCOPE_APP -> "app"
            AppSetIdInfo.SCOPE_DEVELOPER -> "developer"
            else -> "unknown ${info.scope}"
        }
        "${info.id} (scope: $scope)"
    }
    item("Widevine device ID") { widevineDeviceId() }
    val linkLocal = internetNetworks(ctx).filterNot { it.isVpn }.ipv6ByInterface { it.isLinkLocalAddress }
    group("Link-local IPv6", linkLocal) { (nic, addresses) ->
        item("Link-local IPv6 ($nic)") { addresses.joinToString("\n") }
    }
}
