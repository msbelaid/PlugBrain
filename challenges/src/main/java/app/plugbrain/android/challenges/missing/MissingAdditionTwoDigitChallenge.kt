package app.plugbrain.android.challenges.missing

import app.plugbrain.android.challenges.MissingChallenge
import app.plugbrain.android.challenges.Operator

/**
 * Addition with a missing number, every number 2-digit.
 * Examples:
 * - 47 + ? = 82 (answer: 35)
 * - ? + 35 = 82 (answer: 47)
 */
class MissingAdditionTwoDigitChallenge : MissingChallenge() {
  override val operand1: Int = (10..89).random()
  override val operand2: Int = (10..99 - operand1).random()
  override val result: Int = operand1 + operand2
  override val operationType: Operator = Operator.ADDITION

  override val difficultyLevel: Int = 6
}
