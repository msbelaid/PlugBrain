package app.plugbrain.android.blocking

import android.app.Activity
import android.app.UiAutomation
import android.content.Intent
import android.os.SystemClock
import android.provider.Settings
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import androidx.test.uiautomator.Configurator
import androidx.test.uiautomator.UiDevice
import app.plugbrain.android.R
import app.plugbrain.android.datastore.BLOCKED_APPS_KEY
import app.plugbrain.android.datastore.BLOCK_APPS_TOGGLE_KEY
import app.plugbrain.android.datastore.BLOCK_INTERVAL_KEY
import app.plugbrain.android.datastore.CHALLENGE_ON_APP_OPEN_KEY
import app.plugbrain.android.datastore.MINIMAL_DIFFICULTY_KEY
import app.plugbrain.android.datastore.PROGRESSIVE_DIFFICULTY_KEY
import app.plugbrain.android.datastore.getProgressiveDifficulty
import app.plugbrain.android.datastore.setLastBlockTime
import app.plugbrain.android.datastore.setLastChallengeTime
import app.plugbrain.android.datastore.setLastUnblockTime
import app.plugbrain.android.onboarding.DevicePermissions
import app.plugbrain.android.ui.challenges.ChallengeActivity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.koin.core.context.GlobalContext
import kotlin.math.sqrt

/** The system Settings app plays the distracting app: it's on every emulator and stays open. */
const val DISTRACTING_APP = "com.android.settings"

private const val TIMEOUT = 10_000L
private const val RELAUNCH_EVERY = 3_000L

// Longer than MathLockService's 700 ms recheck, plus Settings finishing its start-up.
private const val CHALLENGE_SETTLE = 1_500L

// Every challenge text: "3 + 1", "3 + ? = 4", "3 + 1 = ?", "4² = ?", "√49 = ?", "(46 + 72) ÷ 2" or "4, 5, 6, ?".
private val CHALLENGE_TEXT =
    Regex("""\S+ [-+x/] \S+(?: [-+x/] \S+)*(?: = \S+)?|\d+² = \?|√\d+ = \?|\(\d+(?: \+ \d+)+\) (?:÷|x) \d+|\d+(?:, \d+)+, \?""")

/**
 * Sets up PlugBrain as after onboarding, opens the distracting app and solves challenges, for the
 * tests of MathLockService and the challenge screen.
 */
class BlockingTestDriver(private val composeRule: ComposeTestRule) {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    val dataStore: DataStore<Preferences> get() = GlobalContext.get().get()

    val device: UiDevice
    val permissions: DevicePermissions

    init {
        // Keeps MathLockService running once it's enabled, as on a real phone.
        Configurator.getInstance().uiAutomationFlags = UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES
        device = UiDevice.getInstance(instrumentation)
        permissions = DevicePermissions(device, context.packageName)
    }

    /**
     * A finished setup that blocks [DISTRACTING_APP] after [blockInterval] minutes of use, and also
     * when it opens if [challengeOnAppOpen] is on. [lastUnblock] is when a challenge was last solved.
     */
    fun setUpBlocking(
        blockInterval: Int = 1,
        difficulty: Int = 0,
        blocked: Boolean = false,
        lastChallenge: Long = System.currentTimeMillis(),
        challengeOnAppOpen: Boolean = false,
        lastUnblock: Long? = null,
    ) {
        runBlocking {
            dataStore.edit {
                it.clear()
                it[BLOCKED_APPS_KEY] = setOf(DISTRACTING_APP)
                it[BLOCK_INTERVAL_KEY] = blockInterval
                it[MINIMAL_DIFFICULTY_KEY] = 0
                it[PROGRESSIVE_DIFFICULTY_KEY] = difficulty
                it[BLOCK_APPS_TOGGLE_KEY] = blocked
                it[CHALLENGE_ON_APP_OPEN_KEY] = challengeOnAppOpen
            }
            // Use from before the test, such as the Settings screens of the onboarding test, doesn't count.
            dataStore.setLastBlockTime(System.currentTimeMillis())
            dataStore.setLastChallengeTime(lastChallenge)
            lastUnblock?.let { dataStore.setLastUnblockTime(it) }
        }
    }

    fun turnOnPlugBrain() {
        permissions.grantOverlay()
        permissions.grantAccessibility()
    }

    fun reset() {
        device.pressHome()
        // Settings plays the distracting app; a later test that opens Settings starts it fresh.
        device.executeShellCommand("am force-stop $DISTRACTING_APP")
        permissions.revokeAll()
        closeChallenges()
        runBlocking { dataStore.edit { it.clear() } }
    }

    /**
     * Finishes challenge screens left open, for example one the service reopened right after a
     * solve. A later test could otherwise see that old screen instead of a new challenge.
     *
     * The service can still open another challenge while this runs (it may not have seen yet that
     * accessibility was turned off), so every check finishes whatever is open again.
     */
    fun closeChallenges() {
        val closed =
            waitFor {
                onMainThread {
                    openChallenges().filterNot { it.isFinishing }.forEach { it.finish() }
                    openChallenges().isEmpty()
                }
            }
        assertTrue("A challenge screen didn't close", closed)
    }

    private fun openChallenges(): List<Activity> =
        Stage.values()
            .filter { it != Stage.DESTROYED }
            .flatMap { ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(it) }
            .filterIsInstance<ChallengeActivity>()

    private fun <T> onMainThread(block: () -> T): T {
        var result: T? = null
        instrumentation.runOnMainSync { result = block() }
        @Suppress("UNCHECKED_CAST")
        return result as T
    }

    fun openDistractingApp() {
        val intent =
            Intent(Settings.ACTION_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        context.startActivity(intent)
    }

    /**
     * Opens the distracting app until [condition] holds. MathLockService connects a moment after
     * accessibility is turned on and only reacts to apps opening, so the first open can go unseen.
     */
    fun openDistractingAppUntil(
        timeout: Long = TIMEOUT,
        relaunchEvery: Long = RELAUNCH_EVERY,
        condition: () -> Boolean,
    ): Boolean {
        val deadline = SystemClock.uptimeMillis() + timeout
        while (SystemClock.uptimeMillis() < deadline) {
            openDistractingApp()
            if (waitFor(minOf(relaunchEvery, deadline - SystemClock.uptimeMillis()), condition)) return true
        }
        return condition()
    }

    fun awaitChallenge(
        timeout: Long = TIMEOUT,
        relaunchEvery: Long = RELAUNCH_EVERY,
    ) {
        assertTrue(
            "The challenge didn't open over the distracting app",
            openDistractingAppUntil(timeout, relaunchEvery) { ChallengeActivity.isCoveringScreen },
        )
    }

    /**
     * Waits until the challenge has stayed on screen for [CHALLENGE_SETTLE] ms. Settings is still
     * starting when the challenge first opens and can come back over it, and MathLockService then
     * opens the challenge again. A test that leaves the challenge before that would see the late
     * launch bring it back, as on the API 34 emulator after pressing Home.
     */
    fun awaitSettledChallenge() {
        awaitChallenge()
        var coveringSince = SystemClock.uptimeMillis()
        assertTrue(
            "The challenge didn't stay on screen for $CHALLENGE_SETTLE ms",
            waitFor {
                val now = SystemClock.uptimeMillis()
                if (!ChallengeActivity.isCoveringScreen) coveringSince = now
                now - coveringSince >= CHALLENGE_SETTLE
            },
        )
    }

    /** Answers the challenge on screen and unlocks the apps, as a user does. */
    fun solveChallengeAndUnlock(
        blockInterval: Int = 1,
        beforeUnlocking: () -> Unit = {},
    ) {
        val question = hasChallengeText()
        waitUntilShown(question)
        val texts = composeRule.onNode(question).fetchSemanticsNode().config[SemanticsProperties.Text]
        val text = texts.first { CHALLENGE_TEXT.matches(it.text) }.text
        // One key at a time: text put in all at once counts as pasted and gets a new challenge.
        answer(text).toString().forEach { composeRule.onNode(hasSetTextAction()).performTextInput(it.toString()) }
        clickWhenEnabled(context.getString(R.string.challenge_check_answer))
        val unlock = context.getString(R.string.challenge_unlock_app, blockInterval)
        waitUntilShown(hasText(unlock) and hasClickAction() and isEnabled())
        beforeUnlocking()
        clickWhenEnabled(unlock)
    }

    fun difficulty(): Int = runBlocking { dataStore.getProgressiveDifficulty().first() }

    fun awaitDifficulty(expected: Int): Boolean = waitFor(TIMEOUT) { difficulty() == expected }

    fun waitFor(
        timeout: Long = TIMEOUT,
        condition: () -> Boolean,
    ): Boolean {
        val deadline = SystemClock.uptimeMillis() + timeout
        while (SystemClock.uptimeMillis() < deadline) {
            if (condition()) return true
            SystemClock.sleep(200)
        }
        return condition()
    }

    private fun clickWhenEnabled(label: String) {
        val button = hasText(label) and hasClickAction() and isEnabled()
        waitUntilShown(button)
        composeRule.onNode(button).performClick()
    }

    private fun waitUntilShown(matcher: SemanticsMatcher) {
        try {
            composeRule.waitUntil(TIMEOUT) {
                try {
                    composeRule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
                } catch (ignored: IllegalStateException) {
                    // Thrown until the challenge screen has set its content.
                    false
                }
            }
        } catch (e: ComposeTimeoutException) {
            throw AssertionError("Nothing ${matcher.description} after $TIMEOUT ms. On screen: ${textsOnScreen()}", e)
        }
    }

    private fun textsOnScreen(): List<String> =
        try {
            composeRule
                .onAllNodes(SemanticsMatcher("any node") { true }, useUnmergedTree = true)
                .fetchSemanticsNodes()
                .flatMap { node -> node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }
        } catch (ignored: IllegalStateException) {
            emptyList()
        }

    private fun hasChallengeText() =
        SemanticsMatcher("shows a challenge like \"3 + 1\", \"4² = ?\", \"√49 = ?\", \"(46 + 72) ÷ 2\" or \"4, 5, 6, ?\"") { node ->
            node.config.getOrNull(SemanticsProperties.Text).orEmpty().any { CHALLENGE_TEXT.matches(it.text) }
        }

    /** Works out the answer from the text, for every kind of challenge the levels can give. */
    private fun answer(challenge: String): Int =
        if (challenge.endsWith(", ?")) {
            answerSequence(challenge.removeSuffix(", ?").split(", ").map { it.toInt() })
        } else if (challenge.startsWith("(")) {
            val numbers = challenge.removePrefix("(").substringBefore(")").split(" + ").map { it.toInt() }
            val (operator, operand) = challenge.substringAfter(") ").split(" ")
            when (operator) {
                "÷" -> numbers.sum() / operand.toInt()
                "x" -> numbers.sum() * operand.toInt()
                else -> error("Unexpected operator $operator in $challenge")
            }
        } else if (challenge.startsWith("√")) {
            val radicand = challenge.removePrefix("√").substringBefore(" ").toInt()
            Math.sqrt(radicand.toDouble()).toInt()
        } else {
            answerEquation(challenge)
        }

    /**
     * The next term of a sequence: counting, doubling or tripling, consecutive squares, or the sum
     * of the two terms before.
     */
    private fun answerSequence(terms: List<Int>): Int {
        val differences = terms.zipWithNext { a, b -> b - a }
        val ratios = terms.zipWithNext { a, b -> if (a != 0 && b % a == 0) b / a else null }
        val factor = ratios.distinct().singleOrNull()
        val roots = terms.map { sqrt(it.toDouble()).toInt() }
        return when {
            differences.distinct().size == 1 -> terms.last() + differences.first()
            factor != null -> terms.last() * factor
            roots.zipWithNext().all { (a, b) -> b - a == 1 } &&
                terms.zip(roots).all { (term, root) -> root * root == term } -> {
                val nextRoot = roots.last() + 1
                nextRoot * nextRoot
            }
            else -> terms.takeLast(2).sum()
        }
    }

    /** "a op b", "? op b = r", "n² = ?" and "√n = ?", the shapes without the average. */
    private fun answerEquation(challenge: String): Int {
        val tokens = challenge.split(" ")
        if (tokens.getOrNull(3) == "=") {
            val (left, operator, right) = tokens
            val result = tokens[4].toInt()
            return when {
                left == "?" -> missingLeft(operator, right.toInt(), result)
                right == "?" -> missingRight(left.toInt(), operator, result)
                else -> error("Unexpected missing-value challenge $challenge")
            }
        }
        return when {
            challenge.contains("% x ") -> {
                val (percent, base) = challenge.split("% x ")
                percent.toInt() * base.toInt() / 100
            }
            tokens[0].endsWith("²") -> {
                val n = tokens[0].removeSuffix("²").toInt()
                n * n
            }
            else -> {
                var total = 0
                var term = tokens[0].toInt()
                var sign = 1
                for (index in 1 until tokens.size step 2) {
                    val operator = tokens[index]
                    val operand = tokens[index + 1].toInt()
                    when (operator) {
                        "x" -> term *= operand
                        "/" -> term /= operand
                        "+" -> {
                            total += sign * term
                            term = operand
                            sign = 1
                        }
                        "-" -> {
                            total += sign * term
                            term = operand
                            sign = -1
                        }
                        else -> error("Unexpected operator $operator in $challenge")
                    }
                }
                total + sign * term
            }
        }
    }

    /** "? op b = r" */
    private fun missingLeft(
        operator: String,
        b: Int,
        r: Int,
    ): Int =
        when (operator) {
            "+" -> r - b
            "-" -> r + b
            "x" -> r / b
            else -> r * b
        }

    /** "a op ? = r" */
    private fun missingRight(
        a: Int,
        operator: String,
        r: Int,
    ): Int =
        when (operator) {
            "+" -> r - a
            "-" -> a - r
            "x" -> r / a
            else -> a / r
        }
}
