package app.plugbrain.android.appsusage

import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.concurrent.Executors

class MainSafeUsageStatsTest {
    private val usageThread = Executors.newSingleThreadExecutor { Thread(it, "usage-reads") }

    private val stats =
        object : AppsUsageStats {
            var readOnThread: String? = null
            var asked: Triple<Long, Long, Set<String>>? = null

            override fun getTotalAppsUsageDuration(
                startTime: Long,
                endTime: Long,
                filterPackages: Set<String>,
            ): Long {
                readOnThread = Thread.currentThread().name
                asked = Triple(startTime, endTime, filterPackages)
                return 7
            }

            override fun getUsagePerPackage(
                startTime: Long,
                endTime: Long,
                filterPackages: Set<String>,
            ): Map<String, Long> = emptyMap()
        }

    @Test
    fun `reads the usage on its dispatcher, not on the caller's thread`() {
        val dispatcher = usageThread.asCoroutineDispatcher()
        try {
            val minutes =
                runBlocking {
                    MainSafeUsageStats(stats, dispatcher)
                        .totalMinutes(startTime = 1, endTime = 2, packages = setOf("app"))
                }

            assertEquals(7L, minutes)
            assertEquals(Triple(1L, 2L, setOf("app")), stats.asked)
            // Coroutine debug mode adds " @coroutine#N" to the thread name.
            assertEquals("usage-reads", stats.readOnThread?.substringBefore(" @"))
        } finally {
            dispatcher.close()
        }
    }
}
