package app.plugbrain.android.challenges.sequence

/**
 * Count up by 3, 4, 6, 7, 8 or 9 from a random start. Example: 13, 20, 27, ? (answer: 34)
 */
class CountByThreeToNineChallenge : SequenceChallenge() {
  override val numbers: List<Int> = generate()

  override val difficultyLevel: Int = 4

  private fun generate(): List<Int> {
    val step = listOf(3, 4, 6, 7, 8, 9).random()
    val start = (1..20).random()
    return List(4) { start + it * step }
  }
}
