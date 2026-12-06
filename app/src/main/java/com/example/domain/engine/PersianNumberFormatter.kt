package com.example.domain.engine

import java.util.Locale

object PersianNumberFormatter {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun formatDigits(input: String, usePersianDigits: Boolean): String {
        if (!usePersianDigits) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatNumber(value: Int, usePersianDigits: Boolean): String {
        return formatDigits(value.toString(), usePersianDigits)
    }

    fun formatDuration(totalSeconds: Int, usePersianDigits: Boolean): String {
        val safeSeconds = totalSeconds.coerceAtLeast(0)
        val minutes = safeSeconds / 60
        val seconds = safeSeconds % 60
        val raw = String.format(Locale.US, "%02d:%02d", minutes, seconds)
        return formatDigits(raw, usePersianDigits)
    }

    fun formatDigit(digit: Char, usePersianDigits: Boolean): String {
        if (!usePersianDigits || digit !in '0'..'9') return digit.toString()
        return persianDigits[digit - '0'].toString()
    }
}
