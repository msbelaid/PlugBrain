package app.plugbrain.android.challenges.sequence

/**
 * Double or triple the previous term. Example: 3, 6, 12, ? (answer: 24)
 */
class DoublingOrTriplingChallenge : SequenceChallenge() {
  override val numbers: List<Int> = generate()

  override val difficultyLevel: Int = 6

  private fun generate(): List<Int> {
    val start = (1..9).random()
    val factor = listOf(2, 3).random()
    return generateSequence(start) { it * factor }.take(4).toList()
  }
}
