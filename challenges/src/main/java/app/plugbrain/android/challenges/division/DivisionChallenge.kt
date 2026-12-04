package app.plugbrain.android.challenges.division

import app.plugbrain.android.challenges.Operator
import app.plugbrain.android.challenges.TwoOperandsChallenge

/**
 * Exact division: [operand1] is always a multiple of [operand2].
 */
interface DivisionChallenge : TwoOperandsChallenge {
  override val operationType: Operator
    get() = Operator.DIVISION

  override fun checkAnswer(response: Int): Boolean {
    return (response * operand2 == operand1)
  }
}
