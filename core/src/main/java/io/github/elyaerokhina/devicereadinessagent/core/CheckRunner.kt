package io.github.elyaerokhina.devicereadinessagent.core

import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

class CheckRunner(
    private val checks: List<Check>,
    private val timeoutMs: Long = 10_000
) {
    init {
        require(timeoutMs > 0) { "Таймаут должен быть больше нуля" }
    }

    suspend fun runAll(): List<CheckResult> {
        return checks.map { check ->
            try {
                withTimeoutOrNull(timeoutMs.milliseconds) {
                    check.run()
                } ?: CheckResult.Error(
                    check.id,
                    timeoutMs,
                    "Проверка не завершилась за $timeoutMs мс"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                CheckResult.Error(check.id, 0, e.message ?: "Неизвестная ошибка", e)
            }
        }
    }
}