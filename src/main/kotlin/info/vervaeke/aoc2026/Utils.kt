package info.vervaeke.aoc2026


fun readLines(resourceName: String): List<String> {
    val stream = requireNotNull(object {}.javaClass.classLoader.getResourceAsStream(resourceName)) {
        "Resource not found: $resourceName"
    }
    return stream.bufferedReader().use { reader ->
        reader.readLines().map { it.trim() }
    }
}


