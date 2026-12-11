package app.plugbrain.android.challenges.sequence

/**
 * Count up by one. Example: 4, 5, 6, ? (answer: 7)
 */
class CountByOneChallenge : SequenceChallenge() {
  override val numbers: List<Int> = generate()

  override val difficultyLevel: Int = 0

  private fun generate(): List<Int> {
    val start = (1..9).random()
    return List(4) { start + it }
  }
}
