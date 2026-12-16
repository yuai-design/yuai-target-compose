package design.yuai.target.compose

import com.sun.net.httpserver.HttpServer
import org.json.JSONObject
import java.io.File
import java.net.InetSocketAddress
import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BridgeClientTest {
    @Test
    fun manifestsAreValidJson() {
        val repoRoot = File("..").canonicalFile
        val androidPort = JSONObject(File(repoRoot, "android.port.json").readText())
        assertTrue(androidPort.getInt("version") > 0)
        val ports = androidPort.getJSONArray("ports")
        assertTrue(ports.length() > 0, "android.port.json should define at least one port")

        val material3Pack = JSONObject(File(repoRoot, "material3.pack.json").readText())
        assertTrue(material3Pack.getInt("version") > 0)
        assertNotNull(material3Pack.optJSONArray("widgets"))
    }

    @Test
    fun handoffEnvelopeFromJsonParsesFieldsAndDefaults() {
        val env = HandoffEnvelope.fromJson(
            """
            {
              "version": 1,
              "bundle_url": "https://example.test/app.ybc",
              "bundle_hash": null,
              "snapshot": "AQID",
              "bridge_url": "https://example.test/_yuai/bridge"
            }
            """.trimIndent(),
        )
        assertEquals(1, env.version)
        assertEquals("https://example.test/app.ybc", env.bundleUrl)
        assertNull(env.bundleHash)
        assertEquals("AQID", env.snapshot)
        assertEquals("https://example.test/_yuai/bridge", env.bridgeUrl)
        assertEquals("hydrate", env.mode)
    }

    @Test
    fun decodeSnapshotStripsMacPrefix() {
        val payload = ByteArray(36) { idx -> if (idx < 32) 0xAA.toByte() else (idx - 31).toByte() }
        val encoded = Base64.getEncoder().encodeToString(payload)

        val stripped = YuaiBridgeClient.decodeSnapshot(encoded, stripMac = true)
        assertContentEquals(byteArrayOf(1, 2, 3, 4), stripped)

        val full = YuaiBridgeClient.decodeSnapshot(encoded, stripMac = false)
        assertEquals(36, full.size)
    }

    @Test
    fun fetchHandoffAndResolveBridgeBatchWorkOverHttp() {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val port = server.address.port
        val baseUrl = "http://127.0.0.1:$port"

        val receivedBodies = mutableListOf<String>()
        server.createContext("/_yuai/handoff") { ex ->
            val body = """
                {
                  "version": 1,
                  "bundle_url": "$baseUrl/app.ybc",
                  "bundle_hash": "sha256:test",
                  "snapshot": "AQID",
                  "bridge_url": "$baseUrl/_yuai/bridge",
                  "mode": "hydrate"
                }
            """.trimIndent().toByteArray()
            ex.responseHeaders.add("Content-Type", "application/json")
            ex.sendResponseHeaders(200, body.size.toLong())
            ex.responseBody.use { it.write(body) }
        }
        server.createContext("/_yuai/bridge") { ex ->
            receivedBodies.add(ex.requestBody.bufferedReader().readText())
            val body = """
                {
                  "responses": [
                    { "type": "data_result", "demand_id": "d1", "data": { "count": 5 } }
                  ]
                }
            """.trimIndent().toByteArray()
            ex.responseHeaders.add("Content-Type", "application/json")
            ex.sendResponseHeaders(200, body.size.toLong())
            ex.responseBody.use { it.write(body) }
        }
        server.start()

        try {
            val env = YuaiBridgeClient.fetchHandoff("$baseUrl/_yuai/handoff")
            assertEquals("$baseUrl/app.ybc", env.bundleUrl)
            assertEquals("sha256:test", env.bundleHash)

            val initialBatch = """
                {
                  "patches": [],
                  "demands": [
                    { "op": "subscribe", "demand_id": "d1", "source": "api", "query": "stats", "args": {} }
                  ],
                  "commands": [
                    { "command_id": 1, "source": "api", "command": "ping", "args": {} }
                  ]
                }
            """.trimIndent()

            val dispatched = mutableListOf<String>()
            val batches = YuaiBridgeClient.resolveBridgeBatch(env.bridgeUrl, initialBatch) { msgJson ->
                dispatched.add(msgJson)
                """{"patches":[{"op":"set_text","node_id":1,"text":"5"}]}"""
            }

            assertEquals(1, receivedBodies.size)
            val sent = JSONObject(receivedBodies[0]).getJSONArray("requests")
            assertEquals(2, sent.length())
            assertEquals("command", sent.getJSONObject(0).getString("op"))
            assertEquals("subscribe", sent.getJSONObject(1).getString("op"))
            assertEquals(1, dispatched.size)
            assertEquals(2, batches.size)
        } finally {
            server.stop(0)
        }
    }
}
