package app.plugbrain.android.challenges

import app.plugbrain.android.challenges.division.DivisionThreeDigitBySingleDigitChallenge
import app.plugbrain.android.challenges.division.DivisionTwoDigitBySingleDigitChallenge
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DivisionChallengeTest {
    @Test
    fun `test two digit by single digit`() {
        repeat(1000) {
            val challenge = DivisionTwoDigitBySingleDigitChallenge()
            val a = challenge.operand1
            val b = challenge.operand2
            assertEquals(5, challenge.difficultyLevel)
            assertTrue(a in 10..99, "$a is not in 10..99")
            assertTrue(b in 2..9, "$b is not in 2..9")
            assertEquals(0, a % b, "$a / $b is not exact")
            assertEquals("$a / $b", challenge.string())
            assertTrue(challenge.checkAnswer(a / b), "should accept ${a / b}")
            assertFalse(challenge.checkAnswer(a / b + 1), "should refuse ${a / b + 1}")
        }
    }

    @Test
    fun `test three digit by single digit`() {
        repeat(1000) {
            val challenge = DivisionThreeDigitBySingleDigitChallenge()
            val a = challenge.operand1
            val b = challenge.operand2
            assertEquals(8, challenge.difficultyLevel)
            assertTrue(a in 100..999, "$a is not in 100..999")
            assertTrue(b in 2..9, "$b is not in 2..9")
            assertEquals(0, a % b, "$a / $b is not exact")
            assertEquals("$a / $b", challenge.string())
            assertTrue(challenge.checkAnswer(a / b), "should accept ${a / b}")
            assertFalse(challenge.checkAnswer(a / b + 1), "should refuse ${a / b + 1}")
        }
    }

    @Test
    fun `test every divisor from 2 to 9 is used`() {
        val twoDigit = List(1000) { DivisionTwoDigitBySingleDigitChallenge().operand2 }.toSet()
        val threeDigit = List(1000) { DivisionThreeDigitBySingleDigitChallenge().operand2 }.toSet()
        assertEquals((2..9).toSet(), twoDigit)
        assertEquals((2..9).toSet(), threeDigit)
    }
}
