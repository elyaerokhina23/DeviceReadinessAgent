package io.github.elyaerokhina.devicereadinessagent.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CheckRunnerTest {

    private class FakeCheck(
        override val id: String,
        private val result: CheckResult
    ) : Check {
        override fun run(): CheckResult = result
    }

    private class ThrowingCheck(override val id: String) : Check {
        override fun run(): CheckResult = throw IllegalStateException("нет сети")
    }

    @Test
    fun `runs all checks and returns their results in order`() {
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
    fun `failing check becomes Error and does not stop the others`() {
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
}