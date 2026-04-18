package com.homestock.util

object VersionChecker {
    fun compareVersions(current: String, latest: String): Int {
        val currentParts = parseVersion(current)
        val latestParts = parseVersion(latest)

        for (i in 0..2) {
            when {
                currentParts[i] < latestParts[i] -> return -1
                currentParts[i] > latestParts[i] -> return 1
            }
        }
        return 0
    }

    private fun parseVersion(version: String): List<Int> {
        return version.split(".").mapIndexed { index, part ->
            if (index < 3) part.toIntOrNull() ?: 0 else 0
        }.let { parts -> (parts + listOf(0, 0, 0)).take(3) }
    }
}