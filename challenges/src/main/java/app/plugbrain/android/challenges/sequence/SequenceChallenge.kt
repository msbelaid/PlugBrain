package app.plugbrain.android.challenges.sequence

import app.plugbrain.android.challenges.NumericalChallenge

/**
 * Base class for "what comes next" sequence challenges.
 * [numbers] holds every term, answer included: the last one is shown as "?".
 *
 * Example: 4, 5, 6, ? (numbers = [4, 5, 6, 7])
 */
abstract class SequenceChallenge : NumericalChallenge {
  /** Every term, answer included: only the terms before the last are shown. */
  abstract val numbers: List<Int>

  val answer: Int get() = numbers.last()

  override fun checkAnswer(response: Int): Boolean {
    return response == answer
  }

  override fun string(): String {
    return numbers.dropLast(1).joinToString(", ") + ", ?"
  }
}
