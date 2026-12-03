package app.plugbrain.android.ui.challenges

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager

/**
 * Holds audio focus while the challenge covers the screen. A blocked app can keep playing a video
 * in a picture-in-picture window, which Android draws above every app, the challenge included.
 * Taking the focus pauses it, as a phone call would (#329). If the video is started again from that
 * window, the focus is taken back so it pauses again.
 */
class ChallengeAudioFocus(context: Context) {
  private val audioManager = context.getSystemService(AudioManager::class.java)
  private var isHeld = false

  private val request =
    AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
      .setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_GAME)
          .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
          .build(),
      )
      // Paused, not lowered: ducking would keep the video playing.
      .setWillPauseWhenDucked(true)
      .setOnAudioFocusChangeListener(::onFocusChange)
      .build()

  fun hold() {
    isHeld = true
    audioManager.requestAudioFocus(request)
  }

  fun release() {
    isHeld = false
    audioManager.abandonAudioFocusRequest(request)
  }

  private fun onFocusChange(change: Int) {
    // Only a lasting loss means another app started playing. A call takes the focus for a while
    // and gives it back when it ends.
    if (isHeld && change == AudioManager.AUDIOFOCUS_LOSS) audioManager.requestAudioFocus(request)
  }
}
