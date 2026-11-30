package io.github.elyaerokhina.devicereadinessagent.core

sealed class CheckResult {
    abstract val checkId: String
    abstract val durationMs: Long

    data class Passed(
        override val checkId: String,
        override val durationMs: Long,
        val message: String? = null
    ) : CheckResult()

    data class Failed(
        override val checkId: String,
        override val durationMs: Long,
        val message: String
    ) : CheckResult()

    data class Skipped(
        override val checkId: String,
        override val durationMs: Long,
        val message: String
    ) : CheckResult()

    data class Error(
        override val checkId: String,
        override val durationMs: Long,
        val message: String,
        val cause: Throwable? = null
    ) : CheckResult()
}