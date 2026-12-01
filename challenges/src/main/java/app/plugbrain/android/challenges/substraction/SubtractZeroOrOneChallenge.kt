package app.plugbrain.android.challenges.substraction

/**
 * Minus zero or one. Example: 6 - 1
 */
class SubtractZeroOrOneChallenge : SubstractionChallenge {
  override val operand1: Int = (2..9).random()
  override val operand2: Int = (0..1).random()
  override val difficultyLevel: Int = 0
}
