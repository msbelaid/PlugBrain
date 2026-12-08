package app.plugbrain.android.challenges.division

/**
 * 3-digit number divided by a single digit. Example: 432 / 6
 */
class DivisionThreeDigitBySingleDigitChallenge : DivisionChallenge {
  override val operand2: Int = (2..9).random()

  // The smallest and largest answers that keep operand1 at three digits.
  private val answer: Int = ((100 + operand2 - 1) / operand2..999 / operand2).random()
  override val operand1: Int = operand2 * answer
  override val difficultyLevel: Int = 8
}
