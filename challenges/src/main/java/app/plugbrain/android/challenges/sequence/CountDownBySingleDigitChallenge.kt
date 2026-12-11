package app.plugbrain.android.challenges.sequence

/**
 * Count down by a single digit. The last term is never below zero.
 * Example: 52, 46, 40, ? (answer: 34)
 */
class CountDownBySingleDigitChallenge : SequenceChallenge() {
  override val numbers: List<Int> = generate()

  override val difficultyLevel: Int = 5

  private fun generate(): List<Int> {
    val step = (1..9).random()
    // Three steps down from the start, so the last term stays at zero or more.
    val start = (3 * step..3 * step + 50).random()
    return List(4) { start - it * step }
  }
}
