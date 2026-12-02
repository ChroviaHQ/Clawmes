package com.clawmes.section

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.clawmes.report.ReportSection
import com.clawmes.report.section

suspend fun installedAppsSection(ctx: Context): ReportSection = section("Installed Apps") {
    val apps = ctx.packageManager
        .getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0))
        .filter { it.packageName != ctx.packageName }
    val userInstalled = apps.filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 }.map { it.packageName }.sorted()
    item("Count (all / user-installed)") { "${apps.size} / ${userInstalled.size}" }
    item("User-installed apps") { userInstalled.joinToString("\n") }
}
