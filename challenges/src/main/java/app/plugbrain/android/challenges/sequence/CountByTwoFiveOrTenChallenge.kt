package app.plugbrain.android.challenges.sequence

/**
 * Count up by 2, 5 or 10 from a random start. Example: 15, 20, 25, ? (answer: 30)
 */
class CountByTwoFiveOrTenChallenge : SequenceChallenge() {
  override val numbers: List<Int> = generate()

  override val difficultyLevel: Int = 1

  private fun generate(): List<Int> {
    val step = listOf(2, 5, 10).random()
    val start = (1..20).random()
    return List(4) { start + it * step }
  }
}
