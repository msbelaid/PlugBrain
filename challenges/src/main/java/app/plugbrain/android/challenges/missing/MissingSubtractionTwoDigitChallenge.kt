package app.plugbrain.android.challenges.missing

import app.plugbrain.android.challenges.MissingChallenge
import app.plugbrain.android.challenges.Operator

/**
 * Subtraction with a missing number, every number 2-digit.
 * Examples:
 * - ? - 38 = 45 (answer: 83)
 * - 83 - ? = 45 (answer: 38)
 */
class MissingSubtractionTwoDigitChallenge : MissingChallenge() {
  override val result: Int = (10..89).random()
  override val operand2: Int = (10..99 - result).random()
  override val operand1: Int = result + operand2
  override val operationType: Operator = Operator.SUBTRACTION

  override val difficultyLevel: Int = 7
}
