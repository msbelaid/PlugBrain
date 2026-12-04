package app.plugbrain.android.challenges.division

/**
 * 2-digit number divided by a single digit. Example: 84 / 7
 */
class DivisionTwoDigitBySingleDigitChallenge : DivisionChallenge {
  override val operand2: Int = (2..9).random()

  // The smallest and largest answers that keep operand1 at two digits.
  private val answer: Int = ((10 + operand2 - 1) / operand2..99 / operand2).random()
  override val operand1: Int = operand2 * answer
  override val difficultyLevel: Int = 5
}
