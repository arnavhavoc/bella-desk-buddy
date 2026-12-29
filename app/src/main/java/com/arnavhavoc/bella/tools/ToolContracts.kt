package com.arnavhavoc.bella.tools

/**
 * Phase 2/3 contract for typed PC-only and internal Bella tool execution.
 * PC tools must never fall back to executing on the phone.
 */
data class ToolExecutionResult(
    val toolName: String,
    val success: Boolean,
    val summary: String,
    val latencyMs: Long
)

interface PcToolExecutor {
    suspend fun isPcConnected(): Boolean
    suspend fun execute(toolName: String, argsJson: String): ToolExecutionResult
}
