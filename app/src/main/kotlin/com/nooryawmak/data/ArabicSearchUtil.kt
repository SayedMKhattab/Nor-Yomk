package com.nooryawmak.data

data class NormalizedArabicTarget(
    val stripped: String,
    val alefExpanded: String
)

object ArabicSearchUtil {
    private val DIACRITICS_REGEX = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u06D6-\\u06ED\\u0640]")
    private val WHITESPACE_REGEX = Regex("\\s+")

    private fun normalizeCommon(input: String): String {
        val noMarks = DIACRITICS_REGEX.replace(input, "")
        val sb = StringBuilder(noMarks.length)
        for (ch in noMarks) {
            when (ch) {
                'ٱ', 'أ', 'إ', 'آ' -> sb.append('ا')
                'ى' -> sb.append('ي')
                'ة' -> sb.append('ه')
                else -> sb.append(ch)
            }
        }
        return WHITESPACE_REGEX.replace(sb.toString(), " ").trim().lowercase()
    }

    fun normalizeStrip(input: String): String {
        return normalizeCommon(input.replace("\u0670", ""))
    }

    fun normalizeAlefExpanded(input: String): String {
        val expanded = input
            .replace("و\u0670", "ا")
            .replace("\u0670", "ا")
        return normalizeCommon(expanded).replace("ءا", "ا")
    }

    fun prepareTarget(input: String): NormalizedArabicTarget {
        return NormalizedArabicTarget(
            stripped = normalizeStrip(input),
            alefExpanded = normalizeAlefExpanded(input)
        )
    }

    fun prepareQuery(query: String): NormalizedArabicTarget {
        return prepareTarget(query)
    }

    fun matchesPrepared(target: NormalizedArabicTarget, query: NormalizedArabicTarget): Boolean {
        val q1 = query.stripped
        val q2 = query.alefExpanded
        if (q1.isEmpty() && q2.isEmpty()) return true

        if (q1.isNotEmpty() && (target.stripped.contains(q1) || target.alefExpanded.contains(q1))) {
            return true
        }
        if (q2.isNotEmpty() && q2 != q1 && (target.stripped.contains(q2) || target.alefExpanded.contains(q2))) {
            return true
        }

        val qWords1 = q1.split(' ').filter { it.isNotEmpty() }
        if (qWords1.size <= 1) return false
        val qWords2 = if (q2.isNotEmpty()) q2.split(' ').filter { it.isNotEmpty() } else qWords1

        for (j in qWords1.indices) {
            val w1 = qWords1[j]
            val w2 = qWords2.getOrElse(j) { w1 }
            val hit = target.stripped.contains(w1) ||
                target.alefExpanded.contains(w1) ||
                (w2 != w1 && (target.stripped.contains(w2) || target.alefExpanded.contains(w2)))
            if (!hit) return false
        }

        val tWords1 = target.stripped.split(' ')
        val tWords2 = target.alefExpanded.split(' ')
        if (tWords1.size != tWords2.size || tWords1.size < qWords1.size) return false

        for (start in 0..(tWords1.size - qWords1.size)) {
            var ok = true
            for (j in qWords1.indices) {
                val qw1 = qWords1[j]
                val qw2 = qWords2.getOrElse(j) { qw1 }
                if (!tWords1[start + j].contains(qw1) &&
                    !tWords2[start + j].contains(qw1) &&
                    !tWords1[start + j].contains(qw2) &&
                    !tWords2[start + j].contains(qw2)
                ) {
                    ok = false
                    break
                }
            }
            if (ok) return true
        }

        return false
    }

    fun matches(target: String, rawQuery: String): Boolean {
        val q = prepareQuery(rawQuery)
        if (q.stripped.isEmpty() && q.alefExpanded.isEmpty()) return true
        return matchesPrepared(prepareTarget(target), q)
    }
}
