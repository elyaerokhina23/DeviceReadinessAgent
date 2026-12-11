package io.github.elyaerokhina.devicereadinessagent.core

interface Check {
    val id: String
    suspend fun run(): CheckResult
}