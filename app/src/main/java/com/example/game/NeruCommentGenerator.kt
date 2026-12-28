package com.example.game

/**
 * Generates warm, context-aware result commentary from Neru-sensei ending with "にゃ".
 * Mirrors buildNeruComment() in docs/index.html 1:1.
 */
object NeruCommentGenerator {
    data class Comment(
        val main: String,
        val tip: String? = null,
    )

    fun build(result: GameResult): Comment {
        val main = when {
            result.isSurvival && result.isNewRecord ->
                "しんきろく たっせい！とってもすごいスピードにゃ🐾"
            result.newRewardsCount > 0 ->
                "ごほうびゲットだにゃ！きせかえも見てみるにゃ🐾"
            result.earnedTableStar && result.updatedTableStars >= 3 && result.updatedTable != null ->
                "${result.updatedTable}のだん マスターおめでとうだにゃ！つぎの段もバッチリにゃ🐾"
            result.isWeakPractice && result.weakClearedCount > 0 ->
                "にがてを ${result.weakClearedCount}もん こくふく！よくがんばったにゃ🐾"
            result.isWeakPractice ->
                "にがてに むきあって えらいにゃ！またちょっとずつ やるにゃ🐾"
            result.isPractice && result.practiceTable != null && result.wrongEquations.isEmpty() ->
                "${result.practiceTable}のだん ノーミス！かんぺきだにゃ🐾"
            result.isPractice && result.practiceTable != null ->
                "${result.practiceTable}のだん さいごまでえらいにゃ！すぐおぼえるにゃ🐾"
            result.isSurvival && result.correctCount >= 25 ->
                "${result.correctCount}もん とっぱ！もうくくマスターきゅうだにゃ🐾"
            result.isSurvival && result.correctCount >= 12 ->
                "${result.correctCount}もん せいかい！おやつパワーもバッチリだったにゃ🐾"
            result.isSurvival ->
                "いいちょうしだにゃ！つぎはもっとたくさん いけるにゃ🐾"
            result.stars >= 3 && result.wrongEquations.isEmpty() ->
                "ぜんもんせいかい＆ほし3つ！てんさいだにゃ🐾"
            result.stars >= 3 ->
                "ほし3つおめでとう！とってもはやかったにゃ🐾"
            result.stars == 2 && result.isCleared ->
                "クリアおめでとう！そのちょうしで ほし3つねらうにゃ🐾"
            result.stars == 2 ->
                "たくさんせいかいできたにゃ！あとすこしでクリアだにゃ🐾"
            result.correctCount == 0 ->
                "だいじょうぶだにゃ！まずはれんしゅうモードから やるにゃ🐾"
            else ->
                "おつかれさまだにゃ！もういっかい あそべばもっとできるようになるにゃ🐾"
        }

        val firstWrong = result.wrongEquations.firstOrNull()
        val tip = if (firstWrong != null) {
            "「${firstWrong.left}×${firstWrong.right}＝${firstWrong.answer}」をおぼえておくといいにゃ！"
        } else {
            null
        }

        return Comment(main = main, tip = tip)
    }
}
