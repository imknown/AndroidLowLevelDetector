package net.imknown.android.forefrontinfo.ui.base.detect

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.imknown.android.forefrontinfo.R
import net.imknown.android.forefrontinfo.base.MyApplication
import net.imknown.android.forefrontinfo.ui.base.list.MyModelTitle
import net.imknown.android.forefrontinfo.ui.home.mapper.HomeModelMapper
import net.imknown.android.forefrontinfo.ui.theme.StatusColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

// The engine's per-entry guard contract (moved here from the retired mapper thin guard): an
// unexpected exception anywhere in an entry's chain degrades into that entry's own failure
// rows when the entry provides failureRows, and rethrows when it does not (pages whose
// repositories guard themselves); coroutine cancellation rethrows, results land in list order,
// and the synthesized Failed rides the entry's own translation. Asserts row shape and colors
// only, never the exact display text.
@RunWith(RobolectricTestRunner::class)
class DetectionEngineTest {

    private val mapper by lazy { HomeModelMapper(MyApplication.instance) }

    private fun developerOptionsDetector(exec: () -> DetectResult<Boolean>) = detector(
        "entry-under-test",
        exec = exec
    ) { result ->
        listOf(mapper.toDeveloperOptionsModel(result))
    }

    @Test
    fun `unexpected exception in the chain degrades to the entry failure row`() {
        val rows = runBlocking {
            listOf(developerOptionsDetector { throw IllegalStateException("probe") }).detectAll()
        }

        assertEquals(1, rows.size)
        val row = rows.single()
        assertEquals(MyModelTitle.Res(R.string.developer_options_status_title), row.title)
        assertEquals(StatusColor.CRITICAL, row.color)
        assertTrue(row.detail.isNotEmpty())
    }

    @Test
    fun `cancellation from the chain rethrows`() {
        assertThrows(CancellationException::class.java) {
            runBlocking {
                val _ = listOf(
                    developerOptionsDetector { throw CancellationException("cancelled") }
                ).detectAll()
            }
        }
    }

    @Test
    fun `rows land in list order`() {
        val rows = runBlocking {
            listOf(
                developerOptionsDetector { DetectResult.Found(true) },
                developerOptionsDetector { DetectResult.Found(false) }
            ).detectAll()
        }

        assertEquals(
            listOf(StatusColor.NO_PROBLEM, StatusColor.CRITICAL),
            rows.map { it.color }
        )
    }

    @Test
    fun `failed result passes through to the failure row`() {
        val rows = runBlocking {
            listOf(developerOptionsDetector { DetectResult.Failed(IllegalStateException("boom")) }).detectAll()
        }

        assertEquals(StatusColor.CRITICAL, rows.single().color)
    }

    @Test
    fun `raw detector chain exception expands to the two authored failure rows`() {
        // Mechanism test: the engine expands whatever failureRows returns, in order. The
        // production fallbacks themselves are asserted in HomeModelMapperTest.
        val rows = runBlocking {
            listOf(
                rawDetector(
                    "entry-1",
                    run = { throw IllegalStateException("probe") },
                    failureRows = { cause ->
                        listOf(
                            mapper.toFailureModel(R.string.security_patch_level_title, cause),
                            mapper.toFailureModel(R.string.vendor_security_patch_level_title, cause)
                        )
                    }
                )
            ).detectAll()
        }

        assertEquals(2, rows.size)
        assertEquals(
            listOf(
                MyModelTitle.Res(R.string.security_patch_level_title),
                MyModelTitle.Res(R.string.vendor_security_patch_level_title)
            ),
            rows.map { it.title }
        )
        assertEquals(listOf(StatusColor.CRITICAL, StatusColor.CRITICAL), rows.map { it.color })
        assertTrue(rows.all { it.detail.isNotEmpty() })
    }

    @Test
    fun `cancellation from the chain stops the remaining entries`() {
        val laterEntriesRan = mutableListOf<String>()

        assertThrows(CancellationException::class.java) {
            runBlocking {
                val _ = listOf(
                    detector<Boolean>("entry-1", exec = { throw CancellationException("cancelled") }) {
                        error("first entry's translate must not run after cancellation")
                    },
                    rawDetector(
                        "entry-2",
                        run = {
                            laterEntriesRan.add("entry-2")
                            error("second entry must not run after cancellation")
                        },
                        failureRows = { error("unreachable") }
                    )
                ).detectAll()
            }
        }

        assertTrue(laterEntriesRan.isEmpty())
    }

    @Test
    fun `cancelling the job between entries stops the remaining ones via ensureActive`() {
        val laterEntriesRan = mutableListOf<String>()
        val job = Job()

        runBlocking {
            val worker = CoroutineScope(job).launch {
                val _ = listOf(
                    developerOptionsDetector(exec = { job.cancel(); DetectResult.Found(true) }),
                    rawDetector(
                        "entry-2",
                        run = {
                            laterEntriesRan.add("entry-2")
                            error("second entry must not run after the job was cancelled")
                        },
                        failureRows = { error("unreachable") }
                    )
                ).detectAll()
            }
            worker.join()
            assertTrue(worker.isCancelled)
        }

        assertTrue(laterEntriesRan.isEmpty())
    }

    @Test
    fun `a false precondition skips the entry without running its chain`() {
        val rows = runBlocking {
            listOf(
                detector<Boolean>(
                    "entry-1",
                    exec = { error("a skipped entry's chain must not run") },
                    translate = { error("unreachable") },
                    precondition = { false }
                ),
                detector("entry-2", exec = { DetectResult.Found(true) }) {
                    listOf(mapper.toDeveloperOptionsModel(it))
                }
            ).detectAll()
        }

        assertEquals(1, rows.size)
        assertEquals(StatusColor.NO_PROBLEM, rows.single().color)
    }

    @Test
    fun `a true precondition runs the entry like any other`() {
        val rows = runBlocking {
            listOf(
                detector(
                    "entry-1",
                    exec = { DetectResult.Found(false) },
                    translate = { listOf(mapper.toDeveloperOptionsModel(it)) },
                    precondition = { true }
                )
            ).detectAll()
        }

        assertEquals(StatusColor.CRITICAL, rows.single().color)
    }

    @Test
    fun `an entry without failure rows rethrows its chain exception`() {
        val laterEntriesRan = mutableListOf<String>()

        assertThrows(IllegalStateException::class.java) {
            runBlocking {
                val _ = listOf(
                    rawDetector("entry-1", run = { throw IllegalStateException("probe") }),
                    rawDetector(
                        "entry-2",
                        run = {
                            laterEntriesRan.add("entry-2")
                            error("second entry must not run after a rethrowing entry")
                        },
                        failureRows = { error("unreachable") }
                    )
                ).detectAll()
            }
        }

        assertTrue(laterEntriesRan.isEmpty())
    }
}
