package app.plugbrain.android.challenges.sequence

/**
 * Each term is the sum of the two before it. Example: 3, 4, 7, 11, ? (answer: 18)
 */
class SumOfPreviousTwoChallenge : SequenceChallenge() {
  override val numbers: List<Int> = generate()

  override val difficultyLevel: Int = 9

  private fun generate(): List<Int> {
    val terms = mutableListOf((1..9).random(), (1..9).random())
    repeat(3) { terms += terms.takeLast(2).sum() }
    return terms
  }
}
