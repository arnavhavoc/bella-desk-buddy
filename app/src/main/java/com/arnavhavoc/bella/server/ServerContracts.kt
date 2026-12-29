package com.arnavhavoc.bella.server

/**
 * Phase 2/4 contract for the embedded Ktor TLS server + mDNS (_belladesk._tcp) + Web Dashboard.
 */
interface BellaLanServer {
    val isRunning: Boolean
    val endpointUrl: String?
    suspend fun start(port: Int = 8443)
    suspend fun stop()
}
