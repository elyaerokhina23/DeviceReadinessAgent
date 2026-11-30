package io.github.elyaerokhina.devicereadinessagent.core

class CheckRunner(private val checks: List<Check>) {

    fun runAll(): List<CheckResult> {
        return checks.map { check ->
            try {
                check.run()
            } catch (e: Exception) {
                CheckResult.Error(check.id, 0, e.message ?: "неизвестная ошибка", e)
            }
        }
    }
}