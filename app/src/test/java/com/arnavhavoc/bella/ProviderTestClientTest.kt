package com.arnavhavoc.bella.brain

import com.arnavhavoc.bella.core.InMemoryLatencyTracker
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProviderTestClientTest {

    private lateinit var server: MockWebServer
    private lateinit var tracker: InMemoryLatencyTracker
    private lateinit var tester: OkHttpProviderTester

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        tracker = InMemoryLatencyTracker()
        val base = server.url("/").toString().trimEnd('/')
        tester = OkHttpProviderTester(
            client = OkHttpClient(),
            latencyRecorder = tracker,
            geminiBaseUrl = base,
            groqBaseUrl = base
        )
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `testGeminiInteractions sends expected path header and payload`() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"id":"int_1","outputs":[{"type":"text","text":"OK"}]}""")
        )

        val result = tester.testGeminiInteractions("test-gemini-key", "gemini-4-hydrogen")

        assertTrue(result.success)
        assertEquals(200, result.httpCode)
        assertTrue(result.message.contains("OK"))

        val recorded = server.takeRequest()
        assertEquals("/v1beta/interactions", recorded.path)
        assertEquals("test-gemini-key", recorded.getHeader("x-goog-api-key"))
        val body = recorded.body.readUtf8()
        assertTrue(body.contains("\"model\":\"gemini-4-hydrogen\""))
        assertTrue(body.contains("\"input\""))
        assertEquals(1, tracker.samples.value.size)
        assertEquals("test_gemini_interactions", tracker.samples.value.first().stage)
    }

    @Test
    fun `testGroqChat sends bearer auth and chat completions payload`() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"choices":[{"message":{"content":"OK"}}]}""")
        )

        val result = tester.testGroqChat("test-groq-key", "openai/gpt-oss-120b")

        assertTrue(result.success)
        assertEquals(200, result.httpCode)
        assertTrue(result.message.contains("OK"))

        val recorded = server.takeRequest()
        assertEquals("/openai/v1/chat/completions", recorded.path)
        assertEquals("Bearer test-groq-key", recorded.getHeader("Authorization"))
        val body = recorded.body.readUtf8()
        assertTrue(body.contains("\"model\":\"openai/gpt-oss-120b\""))
        assertTrue(body.contains("\"messages\""))
    }

    @Test
    fun `blank keys fail fast without network call`() = runTest {
        val gemini = tester.testGeminiInteractions("   ", "gemini-4-hydrogen")
        val groq = tester.testGroqChat("", "openai/gpt-oss-120b")

        assertFalse(gemini.success)
        assertFalse(groq.success)
        assertEquals(0, server.requestCount)
    }
}
