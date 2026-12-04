package app.plugbrain.android.challenges.missing

import app.plugbrain.android.challenges.MissingChallenge
import app.plugbrain.android.challenges.Operator

/**
 * Multiplication with a missing number: a 2-digit number times a single digit.
 * Examples:
 * - ? x 6 = 138 (answer: 23)
 * - 23 x ? = 138 (answer: 6)
 */
class MissingMultiplicationSingleByTwoDigitChallenge : MissingChallenge() {
  override val operand1: Int = (10..99).random()

  // Never 0 (any number would fit) or 1 (too easy).
  override val operand2: Int = (2..9).random()
  override val result: Int = operand1 * operand2
  override val operationType: Operator = Operator.MULTIPLICATION

  override val difficultyLevel: Int = 9
}
