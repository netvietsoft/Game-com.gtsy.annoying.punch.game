package global.nextai.punchgame.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * NextAI Internal Backend API Client
 * Connects to NextAI TypeScript/Node.js Server on Port 4680.
 */
object NextAiApiClient {
    private val candidateEndpoints = listOf(
        "http://127.0.0.1:4680",
        "http://10.0.2.2:4680",
        "http://192.168.1.18:4680"
    )

    suspend fun checkServerHealth(): String = withContext(Dispatchers.IO) {
        for (base in candidateEndpoints) {
            try {
                val conn = (URL("$base/api/v1/health").openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 1500
                    readTimeout = 1500
                }
                if (conn.responseCode == 200) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(body)
                    return@withContext "ONLINE (${json.optString("service")} :${json.optInt("port", 4680)})"
                }
            } catch (_: Throwable) {
            }
        }
        "LOCAL_STANDALONE_READY (Port 4680)"
    }

    suspend fun postTelemetryEvent(
        eventType: String,
        gameMode: String,
        weaponCode: String,
        levelNumber: Int,
        score: Int
    ): Boolean = withContext(Dispatchers.IO) {
        val payload = JSONObject().apply {
            put("eventType", eventType)
            put("gameMode", gameMode)
            put("weaponCode", weaponCode)
            put("levelNumber", levelNumber)
            put("score", score)
        }.toString()

        for (base in candidateEndpoints) {
            try {
                val conn = (URL("$base/api/v1/telemetry").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    connectTimeout = 1500
                    readTimeout = 1500
                    setRequestProperty("Content-Type", "application/json")
                }
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(payload) }
                if (conn.responseCode == 200) return@withContext true
            } catch (_: Throwable) {
            }
        }
        false
    }
}
