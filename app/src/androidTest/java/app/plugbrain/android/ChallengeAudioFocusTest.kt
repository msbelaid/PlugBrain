package app.plugbrain.android

import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.plugbrain.android.ui.challenges.ChallengeActivity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

private const val WAIT_SECONDS = 5L
private const val QUIET_SECONDS = 2L

/**
 * Stands in for a blocked app playing a video in a picture-in-picture window (#329): it holds the
 * audio focus the way a video player does, and pauses when it loses it.
 */
@RunWith(AndroidJUnit4::class)
class ChallengeAudioFocusTest {
    @get:Rule
    val screenshotOnFailure = ScreenshotOnFailureRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val focusChanges = LinkedBlockingQueue<Int>()

    private val videoPlayer =
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                    .build(),
            )
            .setOnAudioFocusChangeListener({ focusChanges.add(it) }, Handler(Looper.getMainLooper()))
            .build()

    private var challenge: ActivityScenario<ChallengeActivity>? = null

    @After
    fun tearDown() {
        challenge?.close()
        audioManager.abandonAudioFocusRequest(videoPlayer)
    }

    @Test
    fun theChallengePausesAVideoAndPausesItAgainWhenPlayed() {
        play()

        challenge = ActivityScenario.launch(ChallengeActivity::class.java)
        assertEquals("The video kept playing over the challenge", AudioManager.AUDIOFOCUS_LOSS, nextFocusChange())

        // Play pressed in the picture-in-picture window.
        play()
        assertEquals("The video played again over the challenge", AudioManager.AUDIOFOCUS_LOSS, nextFocusChange())
    }

    @Test
    fun theVideoCanPlayOnceTheChallengeIsGone() {
        challenge = ActivityScenario.launch(ChallengeActivity::class.java)
        challenge?.close()
        challenge = null

        play()
        assertTrue(
            "The closed challenge still took the focus",
            focusChanges.poll(QUIET_SECONDS, TimeUnit.SECONDS) == null,
        )
    }

    private fun play() {
        focusChanges.clear()
        assertEquals(
            AudioManager.AUDIOFOCUS_REQUEST_GRANTED,
            audioManager.requestAudioFocus(videoPlayer),
        )
    }

    private fun nextFocusChange(): Int? = focusChanges.poll(WAIT_SECONDS, TimeUnit.SECONDS)
}
