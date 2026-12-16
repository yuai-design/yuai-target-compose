package design.yuai.target.compose

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * `yuai-wire/v1` Server -> Client VM handoff envelope.
 */
data class HandoffEnvelope(
    val version: Int,
    val bundleUrl: String,
    val bundleHash: String? = null,
    val snapshot: String,
    val bridgeUrl: String,
    val mode: String = "hydrate",
) {
    companion object {
        fun fromJson(json: String): HandoffEnvelope {
            val obj = JSONObject(json)
            return HandoffEnvelope(
                version = obj.optInt("version", 1),
                bundleUrl = obj.getString("bundle_url"),
                bundleHash = if (obj.isNull("bundle_hash")) null else obj.optString("bundle_hash", null),
                snapshot = obj.getString("snapshot"),
                bridgeUrl = obj.getString("bridge_url"),
                mode = obj.optString("mode", "hydrate"),
            )
        }
    }
}

/**
 * Client-side `yuai-wire/v1` VM handoff & Source Bridge client for Android / Jetpack Compose
 * using `HttpURLConnection`.
 */
object YuaiBridgeClient {
    /**
     * Decode a base64-encoded `.ysnap` payload from a [HandoffEnvelope], stripping the leading
     * 32-byte HMAC-SHA256 tag when [stripMac] is true and the payload exceeds 32 bytes.
     */
    fun decodeSnapshot(base64: String, stripMac: Boolean = true): ByteArray {
        val raw = Base64.decode(base64, Base64.DEFAULT)
        return if (stripMac && raw.size > 32) raw.copyOfRange(32, raw.size) else raw
    }

    /**
     * Fetch a `yuai-wire/v1` [HandoffEnvelope] from `GET /_yuai/handoff?...`.
     */
    fun fetchHandoff(
        url: String,
        headers: Map<String, String> = emptyMap(),
    ): HandoffEnvelope {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            for ((k, v) in headers) {
                setRequestProperty(k, v)
            }
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IOException("Yuai handoff HTTP error: $code")
            }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            return HandoffEnvelope.fromJson(body)
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Resolve remote `demands` and `commands` in an `OutputBatch` JSON string by posting
     * `yuai-wire/v1` request batches to [bridgeUrl] and feeding `BridgeResponse` items back
     * into the local VM via [dispatch].
     *
     * Returns all `OutputBatch` JSON strings produced (starting with [batchJson]).
     */
    fun resolveBridgeBatch(
        bridgeUrl: String,
        batchJson: String,
        headers: Map<String, String> = emptyMap(),
        maxRounds: Int = 8,
        dispatch: (String) -> String,
    ): List<String> {
        val allBatches = mutableListOf(batchJson)
        var pending = extractBridgeRequests(batchJson)

        for (round in 0 until maxRounds) {
            if (pending.length() == 0) break

            val payload = JSONObject().put("requests", pending).toString()
            val conn = (URL(bridgeUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
                for ((k, v) in headers) {
                    setRequestProperty(k, v)
                }
            }
            val replyBody = try {
                conn.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(payload) }
                val code = conn.responseCode
                if (code !in 200..299) {
                    throw IOException("Yuai bridge HTTP error: $code")
                }
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } finally {
                conn.disconnect()
            }

            val reply = JSONObject(replyBody)
            val responses = reply.optJSONArray("responses") ?: break
            if (responses.length() == 0) break

            val nextRequests = JSONArray()
            for (i in 0 until responses.length()) {
                val msg = responses.optJSONObject(i) ?: continue
                val type = msg.optString("type")
                if (type == "data_result" || type == "stream_delta" || type == "command_result") {
                    val outBatchJson = dispatch(msg.toString())
                    allBatches.add(outBatchJson)
                    val more = extractBridgeRequests(outBatchJson)
                    for (j in 0 until more.length()) {
                        nextRequests.put(more.get(j))
                    }
                }
            }
            pending = nextRequests
        }

        return allBatches
    }

    private fun extractBridgeRequests(batchJson: String): JSONArray {
        val batch = JSONObject(batchJson)
        val requests = JSONArray()

        val commands = batch.optJSONArray("commands")
        if (commands != null) {
            for (i in 0 until commands.length()) {
                val cmd = commands.optJSONObject(i) ?: continue
                requests.put(
                    JSONObject()
                        .put("op", "command")
                        .put("command_id", cmd.optInt("command_id"))
                        .put("source", cmd.optString("source"))
                        .put("command", cmd.optString("command"))
                        .put("args", cmd.optJSONObject("args") ?: JSONObject()),
                )
            }
        }

        val demands = batch.optJSONArray("demands")
        if (demands != null) {
            for (i in 0 until demands.length()) {
                val d = demands.optJSONObject(i) ?: continue
                val op = d.optString("op")
                if (op == "subscribe" || op == "refresh") {
                    requests.put(
                        JSONObject()
                            .put("op", op)
                            .put("demand_id", d.optString("demand_id"))
                            .put("source", d.optString("source"))
                            .put("query", d.optString("query"))
                            .put("args", d.optJSONObject("args") ?: JSONObject()),
                    )
                } else if (op == "unsubscribe") {
                    requests.put(
                        JSONObject()
                            .put("op", "unsubscribe")
                            .put("demand_id", d.optString("demand_id")),
                    )
                }
            }
        }

        return requests
    }
}
