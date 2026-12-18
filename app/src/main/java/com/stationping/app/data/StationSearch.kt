package com.stationping.app.data

private fun normalized(text: String) = text.lowercase().filter { it.isLetterOrDigit() }

// Count adjacent swaps as one typo. Only compare prefixes within the allowed length.
private fun prefixErrors(query: String, target: String, limit: Int, whole: Boolean = false): Int {
    if (target.length < query.length - limit) return limit + 1
    val size = minOf(query.length + limit, target.length)
    var older = IntArray(size + 1)
    var previous = IntArray(size + 1) { it }
    var row = IntArray(size + 1)
    for (i in 1..query.length) {
        row[0] = i
        var best = i
        for (j in 1..size) {
            val cost = if (query[i - 1] == target[j - 1]) 0 else 1
            row[j] = minOf(previous[j] + 1, row[j - 1] + 1, previous[j - 1] + cost)
            if (i > 1 && j > 1 && query[i - 1] == target[j - 2] && query[i - 2] == target[j - 1]) {
                row[j] = minOf(row[j], older[j - 2] + 1)
            }
            best = minOf(best, row[j])
        }
        if (best > limit) return limit + 1
        val spare = older
        older = previous
        previous = row
        row = spare
    }
    return if (whole) previous[size] else previous.minOrNull() ?: limit + 1
}

fun <T> rankedStations(query: String, items: List<T>, code: (T) -> String, name: (T) -> String): List<T> {
    val key = normalized(query)
    if (key.isEmpty() || key.length > 80) return emptyList()
    val limit = if (key.length >= 8) 2 else 1
    return items.mapNotNull { item ->
        val id = normalized(code(item))
        val full = normalized(name(item))
        val rank = when {
            id == key -> 0
            full == key -> 1
            id.startsWith(key) -> 2
            full.startsWith(key) -> 3
            name(item).split(' ').any { it.equals(key, true) } -> 4
            full.contains(key) || id.contains(key) -> 5
            key.length >= 3 && id.length == key.length && prefixErrors(key, id, 1) == 1 -> 6
            key.length >= 4 -> {
                val errors = prefixErrors(key, full, limit)
                if (errors > limit) return@mapNotNull null
                6 + errors
            }
            else -> return@mapNotNull null
        }
        (rank * 1000 + full.length) to item
    }.sortedBy { it.first }.map { it.second }
}

private val wordBreak = Regex("[^\\p{L}\\p{N}]+")

// Only rank identifiers and names. Never match text inside the stop list.
fun rankedTrains(query: String, rows: Sequence<String>): List<String> {
    val key = normalized(query)
    if (key.length !in 2..80) return emptyList()
    val numeric = key.all { it.isDigit() }
    val limit = if (key.length >= 8) 2 else 1
    return rows.mapNotNull { row ->
        val number = row.substringBefore('\t')
        val name = row.substringAfter('\t').substringBefore('\t')
        val rank = if (numeric) {
            when {
                number == key -> 0
                number.startsWith(key) -> 1
                number.contains(key) -> 2
                key.length == 5 && number.length == 5 && prefixErrors(key, number, 1, whole = true) == 1 -> 3
                else -> return@mapNotNull null
            }
        } else {
            val full = normalized(name)
            when {
                full == key -> 0
                full.startsWith(key) -> 1
                full.contains(key) -> 2
                key.length < 4 -> return@mapNotNull null
                else -> {
                    val words = name.lowercase().split(wordBreak)
                    val errors = words.indices.minOfOrNull { i ->
                        prefixErrors(key, words.drop(i).joinToString(""), limit)
                    } ?: return@mapNotNull null
                    if (errors > limit) return@mapNotNull null
                    2 + errors
                }
            }
        }
        rank to (number + "\t" + name)
    }.sortedBy { it.first }.take(30).map { it.second }.toList()
}

