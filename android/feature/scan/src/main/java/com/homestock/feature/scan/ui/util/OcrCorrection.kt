package com.homestock.feature.scan.ui.util

/**
 * OCR and barcode correction utilities.
 * Handles checksum validation and common OCR misread corrections.
 */
object OcrCorrection {

    // Common Chinese OCR misreads: {wrong -> correct}
    private val chineseMisreads = mapOf(
        "王" to "玉", "玉" to "王",
        "目" to "日", "日" to "目",
        "巳" to "已", "已" to "巳",
        "入" to "人", "人" to "入",
        "士" to "土", "土" to "士",
        "千" to "干", "干" to "千",
        "厂" to "广", "广" to "厂",
        "大" to "太", "太" to "大",
        "了" to "子", "子" to "了",
        "与" to "与",  // skip
        "万" to "万",
        "丐" to "丐",
        "丈" to "丈",
        "三" to "三",
        // Brand names common misreads
        "伊犁" to "伊利",
        "蒙牛" to "蒙牛",
        "雪碧" to "雪碧",
        "可乐" to "可乐",
    )

    // High-frequency misread pairs (Latin characters + numbers)
    private val asciiMisreads = mapOf(
        "0" to "O", "O" to "0",
        "1" to "l", "l" to "1", "1" to "I", "I" to "1",
        "2" to "Z", "Z" to "2",
        "5" to "S", "S" to "5",
        "6" to "G",
        "8" to "B", "B" to "8",
        "g" to "9",
        "q" to "9",
    )

    // Known product name dictionary for disambiguation
    private val knownProducts = listOf(
        "可口可乐", "百事可乐", "雪碧", "芬达", "美年达",
        "农夫山泉", "怡宝", "娃哈哈", "康师傅", "统一",
        "蒙牛", "伊利", "光明", "三元",
        "海天酱油", "李锦记", "金龙鱼", "福临门",
        "青岛啤酒", "雪花啤酒", "哈尔滨啤酒",
        "康师傅方便面", "统一方便面", "今麦郎",
    )

    /**
     * Correct common OCR misreads in product name text.
     */
    fun correctOcrText(text: String): String {
        if (text.isBlank()) return text

        var corrected = text

        // Apply Chinese character corrections
        chineseMisreads.forEach { (wrong, correct) ->
            corrected = corrected.replace(wrong, correct)
        }

        // Apply ASCII corrections (selective, avoid breaking valid codes)
        corrected = corrected.map { char ->
            asciiMisreads[char.toString()]?.let { correctedChar ->
                // Only correct if it creates a more plausible result
                if (isMorePlausible(char.toString(), correctedChar)) {
                    correctedChar
                } else char
            } ?: char
        }.joinToString("")

        return corrected
    }

    /**
     * Validate EAN-13 barcode checksum.
     * Returns the corrected barcode if valid, or null if cannot be corrected.
     */
    fun validateEan13(barcode: String): Boolean {
        if (barcode.length != 13 || !barcode.all { it.isDigit() }) return false
        val digits = barcode.map { it.digitToInt() }
        val sum = digits.take(12).mapIndexed { index, d ->
            d * if (index % 2 == 0) 1 else 3
        }.sum()
        val checkDigit = (10 - (sum % 10)) % 10
        return checkDigit == digits[12]
    }

    /**
     * Validate UPC-A barcode checksum.
     * Returns the corrected barcode if valid, or null if cannot be corrected.
     */
    fun validateUpcA(barcode: String): Boolean {
        if (barcode.length != 12 || !barcode.all { it.isDigit() }) return false
        val digits = barcode.map { it.digitToInt() }
        val sum = digits.take(11).mapIndexed { index, d ->
            d * if (index % 2 == 0) 3 else 1
        }.sum()
        val checkDigit = (10 - (sum % 10)) % 10
        return checkDigit == digits[11]
    }

    /**
     * Attempt to correct a barcode by fixing the checksum digit.
     * Returns corrected barcode or null if cannot be corrected.
     */
    fun fixEan13Checksum(barcode: String): String? {
        if (barcode.length != 13 || !barcode.dropLast(1).all { it.isDigit() }) return null
        val digits = barcode.map { it.digitToInt() }
        val sum = digits.take(12).mapIndexed { index, d ->
            d * if (index % 2 == 0) 1 else 3
        }.sum()
        val correctCheck = (10 - (sum % 10)) % 10
        if (correctCheck == digits[12]) return null // already correct
        return barcode.dropLast(1) + correctCheck.toString()
    }

    /**
     * Find closest known product name using Levenshtein distance.
     */
    fun suggestProductName(input: String): String? {
        if (input.length < 2) return null
        val inputLower = input.lowercase()
        var bestMatch: String? = null
        var bestDistance = Int.MAX_VALUE

        for (product in knownProducts) {
            val distance = levenshtein(inputLower, product.lowercase())
            if (distance < bestDistance && distance <= minOf(2, input.length / 3)) {
                bestDistance = distance
                bestMatch = product
            }
        }
        return bestMatch
    }

    /**
     * Levenshtein distance between two strings.
     */
    fun levenshtein(s1: String, s2: String): Int {
        val m = s1.length
        val n = s2.length
        if (m == 0) return n
        if (n == 0) return m

        val dp = Array(m + 1) { IntArray(n + 1) }
        for (i in 0..m) dp[i][0] = i
        for (j in 0..n) dp[0][j] = j

        for (i in 1..m) {
            for (j in 1..n) {
                val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,      // deletion
                    dp[i][j - 1] + 1,      // insertion
                    dp[i - 1][j - 1] + cost // substitution
                )
            }
        }
        return dp[m][n]
    }

    /**
     * Check if correcting char a to char b makes the string more plausible.
     * Simple heuristic: don't correct digits to letters in pure-numeric contexts.
     */
    private fun isMorePlausible(wrong: String, correct: String): Boolean {
        // If the string is all digits (barcode-like), prefer digit corrections
        val wasDigit = wrong[0].isDigit()
        val isDigit = correct[0].isDigit()
        if (wasDigit && !isDigit) return false // changing digit to letter is suspicious
        return true
    }
}
