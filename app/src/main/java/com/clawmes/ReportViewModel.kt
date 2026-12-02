package com.clawmes

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.clawmes.report.ReportSection
import com.clawmes.section.cellularSection
import com.clawmes.section.identitySection
import com.clawmes.section.installedAppsSection
import com.clawmes.section.ipSection
import com.clawmes.section.regionSection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ReportViewModel(app: Application) : AndroidViewModel(app) {
    private val builders: List<suspend (Context) -> ReportSection> = listOf(
        ::identitySection,
        ::installedAppsSection,
        ::regionSection,
        ::ipSection,
        ::cellularSection,
    )

    var sections by mutableStateOf(List<ReportSection?>(builders.size) { null })
        private set

    init {
        builders.forEachIndexed { index, build ->
            viewModelScope.launch {
                val section = withContext(Dispatchers.IO) { build(app) }
                sections = sections.toMutableList().also { it[index] = section }
            }
        }
    }
}
