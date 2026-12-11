package io.github.elyaerokhina.devicereadinessagent.core

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlinx.coroutines.delay

class CheckRunnerTest {

    private class FakeCheck(
        override val id: String,
        private val result: CheckResult
    ) : Check {
        override suspend fun run(): CheckResult = result
    }

    private class ThrowingCheck(override val id: String) : Check {
        override suspend fun run(): CheckResult = throw IllegalStateException("нет сети")
    }

    @Test
    fun `runs all checks and returns their results in order`() = runTest {
        val passed = FakeCheck("memory", CheckResult.Passed("memory", 5))
        val failed = FakeCheck("disk", CheckResult.Failed("disk", 5, "свободно 200 МБ, нужно 500"))
        val runner = CheckRunner(listOf(passed, failed))
        val results = runner.runAll()
        val expected = listOf(
            CheckResult.Passed("memory", 5),
            CheckResult.Failed("disk", 5, "свободно 200 МБ, нужно 500")
        )
        assertEquals(expected, results)
    }

    @Test
    fun `failing check becomes Error and does not stop the others`() = runTest {
        val memoryCheck = FakeCheck("memory", CheckResult.Passed("memory", 5))
        val networkCheck = ThrowingCheck("network")
        val diskCheck = FakeCheck("disk", CheckResult.Failed("disk", 5, "не хватает места"))

        val results = CheckRunner(listOf(memoryCheck, networkCheck, diskCheck)).runAll()

        assertEquals(3, results.size)
        assertEquals(CheckResult.Passed("memory", 5), results[0])
        assertTrue(results[1] is CheckResult.Error)
        assertEquals("network", results[1].checkId)
        assertEquals(CheckResult.Failed("disk", 5, "не хватает места"), results[2])
    }

    @Test
    fun `slow check times out and the next check still returns a result`() = runTest {
        val slowCheck = object : Check {
            override val id = "slow"
            override suspend fun run(): CheckResult {
                delay(11_000)
                return CheckResult.Passed(id, 11_000)
            }
        }
        val diskResult = CheckResult.Passed("disk", 5)
        val diskCheck = FakeCheck("disk", diskResult)
        val results = CheckRunner(listOf(slowCheck, diskCheck)).runAll()
        assertTrue("Медленная проверка должна вернуть Error", results[0] is CheckResult.Error)
        assertEquals("slow", results[0].checkId)
        assertEquals(diskResult, results[1])
    }
}