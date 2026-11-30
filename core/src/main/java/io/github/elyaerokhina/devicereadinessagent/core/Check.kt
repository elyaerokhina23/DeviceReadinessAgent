package io.github.elyaerokhina.devicereadinessagent.core

interface Check {
    val id: String
    fun run(): CheckResult
}