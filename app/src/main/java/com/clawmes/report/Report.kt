package com.clawmes.report

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

data class ReportItem(val label: String, val value: String, val failed: Boolean = false)

data class ReportSection(
    val title: String,
    val items: List<ReportItem>,
    val note: String? = null,
)

class SectionBuilder {
    internal val pending = mutableListOf<Pair<String, suspend () -> String?>>()

    fun item(label: String, read: suspend () -> String?) {
        pending += label to read
    }

    fun <T> group(emptyLabel: String, entries: Collection<T>, rows: (T) -> Unit) {
        if (entries.isEmpty()) item(emptyLabel) { null } else entries.forEach(rows)
    }
}

suspend fun section(title: String, note: String? = null, build: SectionBuilder.() -> Unit): ReportSection {
    val builder = SectionBuilder()
    runCatching { builder.build() }.onFailure { error -> builder.item("Error") { throw error } }
    val items = builder.pending.parallelMap { (label, read) -> evaluate(label, read) }
    return ReportSection(title, items, note)
}

fun yesNo(value: Boolean) = if (value) "Yes" else "No"

private const val MISSING = "(none)"

private suspend fun evaluate(label: String, read: suspend () -> String?): ReportItem = try {
    ReportItem(label, read()?.ifEmpty { null } ?: MISSING)
} catch (e: Throwable) {
    currentCoroutineContext().ensureActive()
    e.failure(label)
}

private fun Throwable.failure(label: String) = ReportItem(label, "${javaClass.simpleName}: $message", failed = true)

private suspend fun <T, R> List<T>.parallelMap(transform: suspend (T) -> R): List<R> =
    coroutineScope { map { async(Dispatchers.IO) { transform(it) } }.awaitAll() }
