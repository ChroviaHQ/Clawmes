package com.clawmes.section

import android.content.Context
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import com.clawmes.report.ReportSection
import com.clawmes.report.section
import com.clawmes.report.yesNo

suspend fun cellularSection(ctx: Context): ReportSection = section("SIM & Cellular") {
    val telephony = ctx.getSystemService(TelephonyManager::class.java)
    (0 until telephony.activeModemCount).forEach { slot ->
        val sim = "SIM ${slot + 1}"
        val subId = SubscriptionManager.getSubscriptionId(slot)
        if (!SubscriptionManager.isValidSubscriptionId(subId)) {
            item(sim) { "No SIM" }
            return@forEach
        }
        val slotTelephony = telephony.createForSubscriptionId(subId)
        item("$sim country") { slotTelephony.simCountryIso }
        item("$sim operator") { operator(slotTelephony.simOperatorName, slotTelephony.simOperator) }
        item("$sim carrier") { "${slotTelephony.simCarrierIdName} (${slotTelephony.simCarrierId})" }
        item("$sim network country") { slotTelephony.networkCountryIso }
        item("$sim network operator") { operator(slotTelephony.networkOperatorName, slotTelephony.networkOperator) }
        item("$sim roaming") { yesNo(slotTelephony.isNetworkRoaming) }
    }
}

private fun operator(name: String?, mccMnc: String?): String? =
    mccMnc?.ifEmpty { null }?.let { "${name.orEmpty()} (MCC/MNC $it)".trim() }
