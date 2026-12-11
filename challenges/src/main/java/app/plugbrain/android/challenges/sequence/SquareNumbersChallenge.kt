package app.plugbrain.android.challenges.sequence

/**
 * Consecutive square numbers. Example: 16, 25, 36, ? (answer: 49)
 */
class SquareNumbersChallenge : SequenceChallenge() {
  override val numbers: List<Int> = generate()

  override val difficultyLevel: Int = 7

  private fun generate(): List<Int> {
    val first = (1..9).random()
    return List(4) { first + it }.map { it * it }
  }
}
