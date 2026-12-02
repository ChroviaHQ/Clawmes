package com.clawmes.source

import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.GetBillingConfigParams
import com.android.billingclient.api.PendingPurchasesParams
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.resume

suspend fun playBillingCountry(ctx: Context): String = withTimeout(SDK_TIMEOUT) {
    val client = BillingClient.newBuilder(ctx)
        .setListener { _, _ -> }
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .build()
    try {
        val setup = client.connect()
        if (setup.responseCode != BillingResponseCode.OK) return@withTimeout "Setup failed: ${setup.describe()}"
        suspendCancellableCoroutine { continuation ->
            client.getBillingConfigAsync(GetBillingConfigParams.newBuilder().build()) { result, config ->
                continuation.resume(config?.countryCode ?: result.describe())
            }
        }
    } finally {
        client.endConnection()
    }
}

private suspend fun BillingClient.connect(): BillingResult = suspendCancellableCoroutine { continuation ->
    startConnection(object : BillingClientStateListener {
        override fun onBillingSetupFinished(result: BillingResult) {
            if (continuation.isActive) continuation.resume(result)
        }

        override fun onBillingServiceDisconnected() {
            if (continuation.isActive) {
                continuation.resume(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.SERVICE_DISCONNECTED).build(),
                )
            }
        }
    })
}

private fun BillingResult.describe(): String {
    val name = when (responseCode) {
        BillingResponseCode.OK -> "OK"
        BillingResponseCode.USER_CANCELED -> "USER_CANCELED"
        BillingResponseCode.SERVICE_UNAVAILABLE -> "SERVICE_UNAVAILABLE"
        BillingResponseCode.BILLING_UNAVAILABLE -> "BILLING_UNAVAILABLE"
        BillingResponseCode.ITEM_UNAVAILABLE -> "ITEM_UNAVAILABLE"
        BillingResponseCode.DEVELOPER_ERROR -> "DEVELOPER_ERROR"
        BillingResponseCode.ERROR -> "ERROR"
        BillingResponseCode.FEATURE_NOT_SUPPORTED -> "FEATURE_NOT_SUPPORTED"
        BillingResponseCode.SERVICE_DISCONNECTED -> "SERVICE_DISCONNECTED"
        BillingResponseCode.NETWORK_ERROR -> "NETWORK_ERROR"
        else -> "CODE_$responseCode"
    }
    return if (debugMessage.isEmpty()) name else "$name: $debugMessage"
}
