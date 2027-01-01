package com.arflix.tv.ui.screens.settings

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

internal sealed class CancuPinResult {
    data class Success(
        val portalUrl: String,
        val username: String,
        val password: String,
        val customerName: String? = null,
        val expiresAt: String? = null,
    ) : CancuPinResult()

    data class Failure(val message: String) : CancuPinResult()
}

internal object CancuPinClient {
    private const val SUPABASE_URL = "https://ffautpzlzzxkquozilsa.supabase.co"
    private const val SUPABASE_PUBLISHABLE_KEY = "sb_publishable_BpShsw3euRgszyTjinRmIg_-o6VZsUf"
    private const val DEFAULT_PORTAL_URL = "https://tv.extremeiptv.net"

    suspend fun lookupPin(rawPin: String): CancuPinResult = withContext(Dispatchers.IO) {
        val cleanedPin = rawPin
            .replace(" ", "")
            .replace("-", "")
            .uppercase()

        if (cleanedPin.length < 4) {
            return@withContext CancuPinResult.Failure("Please enter a valid CanCU TV PIN (at least 4 characters).")
        }

        val url = URL("$SUPABASE_URL/rest/v1/rpc/login_with_pin")
        var connection: HttpURLConnection? = null
        try {
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 12_000
                readTimeout = 12_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
                setRequestProperty("apikey", SUPABASE_PUBLISHABLE_KEY)
            }

            val payload = JSONObject().put("p_pin", cleanedPin).toString()
            connection.outputStream.use { out ->
                out.write(payload.toByteArray(Charsets.UTF_8))
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (code !in 200..299) {
                return@withContext CancuPinResult.Failure("Could not verify your PIN right now. Please try again.")
            }

            val json = JSONObject(body)
            val ok = json.optBoolean("ok", false)
            if (!ok) {
                val msg = json.optString("error").takeIf { it.isNotBlank() }
                    ?: "PIN not found or expired."
                return@withContext CancuPinResult.Failure(msg)
            }

            val portalUrl = json.optString("portal_url").trim().ifEmpty { DEFAULT_PORTAL_URL }
            val username = json.optString("username").trim()
            val password = json.optString("password").trim()
            if (username.isEmpty() || password.isEmpty()) {
                return@withContext CancuPinResult.Failure("This PIN is missing login details. Contact CanCU TV support.")
            }

            CancuPinResult.Success(
                portalUrl = portalUrl,
                username = username,
                password = password,
                customerName = json.optString("customer_name").takeIf { it.isNotBlank() },
                expiresAt = json.optString("expires_at").takeIf { it.isNotBlank() },
            )
        } catch (_: Exception) {
            CancuPinResult.Failure("No connection to CanCU TV. Check your internet and try again.")
        } finally {
            connection?.disconnect()
        }
    }
}
