package app.plugbrain.android.challenges.addition

/**
 * Doubles of 1 to 4. Example: 3 + 3
 */
class AdditionSmallDoublesChallenge : AdditionChallenge {
  override val operand1: Int = (1..4).random()
  override val operand2: Int = operand1
  override val difficultyLevel: Int = 0
}
