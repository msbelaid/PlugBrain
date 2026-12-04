package app.plugbrain.android.challenges.missing

import app.plugbrain.android.challenges.MissingChallenge
import app.plugbrain.android.challenges.Operator

/**
 * Division with a missing number: a 3-digit number divided by a 2-digit number,
 * giving a single digit.
 * Examples:
 * - 252 / ? = 7 (answer: 36)
 * - ? / 36 = 7 (answer: 252)
 */
class MissingDivisionThreeDigitBySingleDigitChallenge : MissingChallenge() {
  override val result: Int = (2..9).random()

  // The smallest 2-digit divisor that keeps operand1 at three digits, up to 99.
  override val operand2: Int = (maxOf(10, (100 + result - 1) / result)..99).random()
  override val operand1: Int = operand2 * result
  override val operationType: Operator = Operator.DIVISION

  override val difficultyLevel: Int = 10
}
