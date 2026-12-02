package com.clawmes.section

import android.content.Context
import android.os.LocaleList
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import com.clawmes.report.ReportSection
import com.clawmes.report.section
import com.clawmes.report.yesNo
import com.clawmes.source.playBillingCountry
import java.util.TimeZone

suspend fun regionSection(ctx: Context): ReportSection = section(
    "Region",
    note = "Google Play regionCode is returned only by the server-side Google Play Developer API " +
        "for a completed purchase or subscription.",
) {
    item("Play country (Billing)") { playBillingCountry(ctx) }
    item("Locales") { LocaleList.getDefault().toLanguageTags().replace(",", "\n") }
    item("Time zone") { TimeZone.getDefault().id }
    item("Auto time zone") {
        yesNo(Settings.Global.getInt(ctx.contentResolver, Settings.Global.AUTO_TIME_ZONE, 1) == 1)
    }
    item("Default input method") {
        Settings.Secure.getString(ctx.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
    }
    item("Enabled input methods") {
        val imm = ctx.getSystemService(InputMethodManager::class.java)
        imm.enabledInputMethodList.joinToString("\n") { ime ->
            val languages = imm.getEnabledInputMethodSubtypeList(ime, true)
                .map { it.languageTag }
                .filter { it.isNotEmpty() }
                .distinct()
            if (languages.isEmpty()) ime.packageName else "${ime.packageName} [${languages.joinToString(", ")}]"
        }
    }
}
