package com.omerosman.duaa100.data

object Arabic {
    private val tashkeel = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")

    fun stripTashkeel(s: String): String = s.replace(tashkeel, "")

    fun normalize(s: String): String = stripTashkeel(s)
        .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا').replace('ٱ', 'ا')
        .replace('ة', 'ه').replace('ى', 'ي').replace('ؤ', 'و').replace('ئ', 'ي')
        .replace(Regex("[﴿﴾«»(),.،؛:*۞\\[\\]]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()

    fun digits(n: Int): String = digits(n.toString())

    fun digits(s: String): String = buildString {
        for (c in s) append(if (c in '0'..'9') ('٠' + (c - '0')) else c)
    }
}
