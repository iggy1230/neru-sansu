package com.example.game

/**
 * Traditional Japanese multiplication table (九九) readings for 1..9 × 1..9.
 * Splits each phrase into the prompt chant (e.g. "さぶろく") and answer reading (e.g. "じゅうはち")
 * so practice hints can nudge recall without spoiling the answer.
 */
data class KukuReading(
    val chant: String,
    val answer: String,
) {
    val full: String get() = "$chant $answer"
    val hint: String get() = "$chant …"
}

object KukuReadingTable {
    private val table: Array<Array<KukuReading>> = arrayOf(
        // 1の段
        arrayOf(
            KukuReading("いんいちが", "いち"),
            KukuReading("いんにが", "に"),
            KukuReading("いんさんが", "さん"),
            KukuReading("いんしが", "し"),
            KukuReading("いんごが", "ご"),
            KukuReading("いんろくが", "ろく"),
            KukuReading("いんしちが", "しち"),
            KukuReading("いんはちが", "はち"),
            KukuReading("いんくが", "く"),
        ),
        // 2の段
        arrayOf(
            KukuReading("にいちが", "に"),
            KukuReading("ににんが", "し"),
            KukuReading("にさんが", "ろく"),
            KukuReading("にしが", "はち"),
            KukuReading("にご", "じゅう"),
            KukuReading("にろく", "じゅうに"),
            KukuReading("にしち", "じゅうし"),
            KukuReading("にはち", "じゅうろく"),
            KukuReading("にく", "じゅうはち"),
        ),
        // 3の段
        arrayOf(
            KukuReading("さんいちが", "さん"),
            KukuReading("さんにが", "ろく"),
            KukuReading("さざんが", "く"),
            KukuReading("さんし", "じゅうに"),
            KukuReading("さんご", "じゅうご"),
            KukuReading("さぶろく", "じゅうはち"),
            KukuReading("さんしち", "にじゅういち"),
            KukuReading("さんぱ", "にじゅうし"),
            KukuReading("さんく", "にじゅうしち"),
        ),
        // 4の段
        arrayOf(
            KukuReading("しいちが", "し"),
            KukuReading("しにが", "はち"),
            KukuReading("しさん", "じゅうに"),
            KukuReading("しし", "じゅうろく"),
            KukuReading("しご", "にじゅう"),
            KukuReading("しろく", "にじゅうし"),
            KukuReading("ししち", "にじゅうはち"),
            KukuReading("しは", "さんじゅうに"),
            KukuReading("しく", "さんじゅうろく"),
        ),
        // 5の段
        arrayOf(
            KukuReading("ごいちが", "ご"),
            KukuReading("ごに", "じゅう"),
            KukuReading("ごさん", "じゅうご"),
            KukuReading("ごし", "にじゅう"),
            KukuReading("ごご", "にじゅうご"),
            KukuReading("ごろく", "さんじゅう"),
            KukuReading("ごしち", "さんじゅうご"),
            KukuReading("ごは", "しじゅう"),
            KukuReading("ごく", "しじゅうご"),
        ),
        // 6の段
        arrayOf(
            KukuReading("ろくいちが", "ろく"),
            KukuReading("ろくに", "じゅうに"),
            KukuReading("ろくさん", "じゅうはち"),
            KukuReading("ろくし", "にじゅうし"),
            KukuReading("ろくご", "さんじゅう"),
            KukuReading("ろくろく", "さんじゅうろく"),
            KukuReading("ろくしち", "しじゅうに"),
            KukuReading("ろくは", "しじゅうはち"),
            KukuReading("ろっく", "ごじゅうし"),
        ),
        // 7の段
        arrayOf(
            KukuReading("しちいちが", "しち"),
            KukuReading("しちに", "じゅうし"),
            KukuReading("しちさん", "にじゅういち"),
            KukuReading("しちし", "にじゅうはち"),
            KukuReading("しちご", "さんじゅうご"),
            KukuReading("しちろく", "しじゅうに"),
            KukuReading("しちしち", "しじゅうく"),
            KukuReading("しちは", "ごじゅうろく"),
            KukuReading("しちく", "ろくじゅうさん"),
        ),
        // 8の段
        arrayOf(
            KukuReading("はちいちが", "はち"),
            KukuReading("はちに", "じゅうろく"),
            KukuReading("はちさん", "にじゅうし"),
            KukuReading("はちし", "さんじゅうに"),
            KukuReading("はちご", "しじゅう"),
            KukuReading("はちろく", "しじゅうはち"),
            KukuReading("はちしち", "ごじゅうろく"),
            KukuReading("はっぱ", "ろくじゅうし"),
            KukuReading("はっく", "しちじゅうに"),
        ),
        // 9の段
        arrayOf(
            KukuReading("くいちが", "く"),
            KukuReading("くに", "じゅうはち"),
            KukuReading("くさん", "にじゅうしち"),
            KukuReading("くし", "さんじゅうろく"),
            KukuReading("くご", "しじゅうご"),
            KukuReading("くろく", "ごじゅうし"),
            KukuReading("くしち", "ろくじゅうさん"),
            KukuReading("くは", "しちじゅうに"),
            KukuReading("くく", "はちじゅういち"),
        ),
    )

    fun readingFor(left: Int, right: Int): KukuReading? {
        if (left !in 1..9 || right !in 1..9) return null
        return table[left - 1][right - 1]
    }
}
