package app.plugbrain.android.challenges

import app.plugbrain.android.challenges.sequence.CountByOneChallenge
import app.plugbrain.android.challenges.sequence.CountByThreeToNineChallenge
import app.plugbrain.android.challenges.sequence.CountByTwoFiveOrTenChallenge
import app.plugbrain.android.challenges.sequence.CountDownBySingleDigitChallenge
import app.plugbrain.android.challenges.sequence.DoublingOrTriplingChallenge
import app.plugbrain.android.challenges.sequence.SequenceChallenge
import app.plugbrain.android.challenges.sequence.SquareNumbersChallenge
import app.plugbrain.android.challenges.sequence.SumOfPreviousTwoChallenge
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SequenceChallengeTest {
    @Test
    fun `every sequence has its suggested level`() {
        assertEquals(0, CountByOneChallenge().difficultyLevel)
        assertEquals(1, CountByTwoFiveOrTenChallenge().difficultyLevel)
        assertEquals(4, CountByThreeToNineChallenge().difficultyLevel)
        assertEquals(5, CountDownBySingleDigitChallenge().difficultyLevel)
        assertEquals(6, DoublingOrTriplingChallenge().difficultyLevel)
        assertEquals(7, SquareNumbersChallenge().difficultyLevel)
        assertEquals(9, SumOfPreviousTwoChallenge().difficultyLevel)
    }

    @Test
    fun `every sequence shows its terms and a question mark`() {
        sampleEverySequence { challenge ->
            val shownTerms = if (challenge is SumOfPreviousTwoChallenge) 4 else 3
            assertEquals(shownTerms + 1, challenge.numbers.size)
            assertEquals(
                challenge.numbers.dropLast(1).joinToString(", ") + ", ?",
                challenge.string(),
            )
        }
    }

    @Test
    fun `every sequence accepts its answer and nothing next to it`() {
        sampleEverySequence { challenge ->
            assertTrue(challenge.checkAnswer(challenge.answer), challenge.string())
            assertFalse(challenge.checkAnswer(challenge.answer - 1), challenge.string())
            assertFalse(challenge.checkAnswer(challenge.answer + 1), challenge.string())
        }
    }

    @Test
    fun `every sequence stays at zero or more`() {
        sampleEverySequence { challenge ->
            assertTrue(challenge.numbers.all { it >= 0 }, challenge.string())
        }
    }

    @Test
    fun `count by one adds one each time`() {
        repeat(50) {
            val challenge = CountByOneChallenge()
            assertEquals(0, challenge.difficultyLevel)
            assertConstantStep(challenge, listOf(1))
        }
    }

    @Test
    fun `count by two five or ten uses one step`() {
        repeat(50) {
            val challenge = CountByTwoFiveOrTenChallenge()
            assertEquals(1, challenge.difficultyLevel)
            assertConstantStep(challenge, listOf(2, 5, 10))
        }
    }

    @Test
    fun `count by three to nine uses one step`() {
        repeat(50) {
            val challenge = CountByThreeToNineChallenge()
            assertEquals(4, challenge.difficultyLevel)
            assertConstantStep(challenge, listOf(3, 4, 6, 7, 8, 9))
        }
    }

    @Test
    fun `count down by a single digit never goes below zero`() {
        repeat(50) {
            val challenge = CountDownBySingleDigitChallenge()
            assertEquals(5, challenge.difficultyLevel)
            val steps = challenge.numbers.zipWithNext { a, b -> a - b }
            assertTrue(steps.distinct().size == 1, challenge.string())
            assertTrue(steps.all { it in 1..9 }, challenge.string())
            assertTrue(challenge.numbers.all { it >= 0 }, challenge.string())
        }
    }

    @Test
    fun `doubling or tripling repeats the same factor`() {
        repeat(50) {
            val challenge = DoublingOrTriplingChallenge()
            assertEquals(6, challenge.difficultyLevel)
            val ratios = challenge.numbers.zipWithNext { a, b -> b / a }
            assertTrue(ratios.distinct().size == 1, challenge.string())
            assertTrue(ratios.all { it == 2 || it == 3 }, challenge.string())
        }
    }

    @Test
    fun `square numbers are consecutive squares`() {
        repeat(50) {
            val challenge = SquareNumbersChallenge()
            assertEquals(7, challenge.difficultyLevel)
            val roots = challenge.numbers.map { Math.sqrt(it.toDouble()).toInt() }
            assertTrue(
                challenge.numbers.zip(roots).all { (number, root) -> root * root == number },
                challenge.string(),
            )
            assertEquals(List(4) { roots.first() + it }, roots, challenge.string())
        }
    }

    @Test
    fun `each term is the sum of the two before`() {
        repeat(50) {
            val challenge = SumOfPreviousTwoChallenge()
            assertEquals(9, challenge.difficultyLevel)
            for (index in 2 until challenge.numbers.size) {
                assertEquals(
                    challenge.numbers[index - 2] + challenge.numbers[index - 1],
                    challenge.numbers[index],
                    challenge.string(),
                )
            }
        }
    }

    private fun sampleEverySequence(check: (SequenceChallenge) -> Unit) {
        repeat(50) {
            listOf(
                CountByOneChallenge(),
                CountByTwoFiveOrTenChallenge(),
                CountByThreeToNineChallenge(),
                CountDownBySingleDigitChallenge(),
                DoublingOrTriplingChallenge(),
                SquareNumbersChallenge(),
                SumOfPreviousTwoChallenge(),
            ).forEach(check)
        }
    }

    private fun assertConstantStep(
        challenge: SequenceChallenge,
        allowed: List<Int>,
    ) {
        val steps = challenge.numbers.zipWithNext { a, b -> b - a }
        assertTrue(steps.distinct().size == 1, challenge.string())
        assertTrue(steps.all { it in allowed }, "${challenge.string()} step not in $allowed")
    }
}
