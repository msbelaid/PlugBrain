package app.plugbrain.android.appsusage

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * [AppsUsageStats] for screens. Reading usage asks the system for every event in the window, which
 * blocks, so each read here runs on [dispatcher] and callers on the main thread stay responsive.
 * MathLockService decides synchronously on each window change and keeps using [AppsUsageStats].
 */
class MainSafeUsageStats(
  private val usageStats: AppsUsageStats,
  private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
  /** @return minutes [packages] were in the foreground between [startTime] and [endTime]. */
  suspend fun totalMinutes(startTime: Long, endTime: Long, packages: Set<String>): Long =
    withContext(dispatcher) { usageStats.getTotalAppsUsageDuration(startTime, endTime, packages) }
}
