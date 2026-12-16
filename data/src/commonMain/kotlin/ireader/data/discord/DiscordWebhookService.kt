package ireader.data.discord

import io.ktor.client.HttpClient
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/**
 * Data-layer service for posting to Discord.
 *
 * Routing priority:
 * 1. Cloudflare Worker proxy (`proxyUrl` → `POST /v1/webhooks/discord`) — recommended, zero client secrets.
 * 2. Supabase Edge Function proxy (`supabaseUrl` → `POST /functions/v1/discord-webhook`).
 * 3. Direct Discord webhook URL (legacy fallback for self-hosted builds).
 */
@OptIn(ExperimentalEncodingApi::class)
class DiscordWebhookService(
    private val httpClient: HttpClient,
    private val webhookUrl: String = "",
    private val supabaseUrl: String = "",
    private val supabaseKey: String = "",
    private val proxyUrl: String = "",
) {
    private val normalizedProxyUrl: String get() = proxyUrl.trim().trimEnd('/')

    val isConfigured: Boolean
        get() = normalizedProxyUrl.isNotBlank() || supabaseUrl.isNotBlank() || webhookUrl.isNotBlank()

    suspend fun postCharacterArt(
        imageBytes: ByteArray,
        characterName: String,
        bookTitle: String,
        bookAuthor: String = "",
        aiModel: String = "",
        prompt: String = "",
        username: String = "IReader"
    ): Result<String> {
        return try {
            val content = buildString {
                append("**New Character Art Generated!**\n\n")
                append("📖 **Character:** $characterName\n")
                append("📚 **From:** $bookTitle")
                if (bookAuthor.isNotBlank()) {
                    append(" by $bookAuthor")
                }
                append("\n")
                if (aiModel.isNotBlank()) {
                    append("🤖 **AI Model:** $aiModel\n")
                }
                if (prompt.isNotBlank() && prompt.length <= 500) {
                    append("💭 **Prompt:** $prompt\n")
                }
            }
            val fileName = "${characterName.replace(" ", "_")}.jpg"

            when {
                normalizedProxyUrl.isNotBlank() -> {
                    val bodyJson = buildJsonObject {
                        put("type", "character_art")
                        put("content", content)
                        put("username", username)
                        put("fileBase64", Base64.Default.encode(imageBytes))
                        put("fileName", fileName)
                        put("fileMimeType", "image/jpeg")
                    }.toString()

                    val response = httpClient.post("$normalizedProxyUrl/v1/webhooks/discord") {
                        header(HttpHeaders.ContentType, "application/json")
                        setBody(bodyJson)
                    }
                    if (response.status.isSuccess()) Result.success("Posted to Discord successfully!")
                    else Result.failure(Exception("Community proxy failed: ${response.status}"))
                }

                supabaseUrl.isNotBlank() -> {
                    val bodyJson = buildJsonObject {
                        put("type", "character_art")
                        put("content", content)
                        put("username", username)
                        put("fileBase64", Base64.Default.encode(imageBytes))
                        put("fileName", fileName)
                    }.toString()

                    val response = httpClient.post("${supabaseUrl.trimEnd('/')}/functions/v1/discord-webhook") {
                        header("apikey", supabaseKey)
                        header("Authorization", "Bearer $supabaseKey")
                        header(HttpHeaders.ContentType, "application/json")
                        setBody(bodyJson)
                    }
                    if (response.status.isSuccess()) Result.success("Posted to Discord successfully!")
                    else Result.failure(Exception("Supabase proxy failed: ${response.status}"))
                }

                webhookUrl.isNotBlank() -> {
                    val response = httpClient.post(webhookUrl) {
                        setBody(
                            MultiPartFormDataContent(
                                formData {
                                    append("content", content)
                                    append("username", username)
                                    append(
                                        "file",
                                        imageBytes,
                                        Headers.build {
                                            append(HttpHeaders.ContentType, "image/jpeg")
                                            append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                                        }
                                    )
                                }
                            )
                        )
                    }
                    if (response.status.isSuccess()) Result.success("Posted to Discord successfully!")
                    else Result.failure(Exception("Discord webhook failed: ${response.status}"))
                }

                else -> Result.failure(Exception("Discord webhook not configured"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun testWebhook(): Result<Unit> {
        return postMessage("✅ IReader Discord webhook integration is working!")
    }

    suspend fun postMessage(content: String, username: String = "IReader", type: String = "share"): Result<Unit> {
        if (!isConfigured) {
            return Result.failure(Exception("Discord webhook not configured"))
        }
        return try {
            when {
                normalizedProxyUrl.isNotBlank() -> {
                    val bodyJson = buildJsonObject {
                        put("type", type)
                        put("content", content.take(1900))
                        put("username", username)
                    }.toString()

                    val response = httpClient.post("$normalizedProxyUrl/v1/webhooks/discord") {
                        header(HttpHeaders.ContentType, "application/json")
                        setBody(bodyJson)
                    }
                    if (response.status.isSuccess()) Result.success(Unit)
                    else Result.failure(Exception("Community proxy failed: ${response.status}"))
                }

                supabaseUrl.isNotBlank() -> {
                    val bodyJson = buildJsonObject {
                        put("type", type)
                        put("content", content.take(1900))
                        put("username", username)
                    }.toString()

                    val response = httpClient.post("${supabaseUrl.trimEnd('/')}/functions/v1/discord-webhook") {
                        header("apikey", supabaseKey)
                        header("Authorization", "Bearer $supabaseKey")
                        header(HttpHeaders.ContentType, "application/json")
                        setBody(bodyJson)
                    }
                    if (response.status.isSuccess()) Result.success(Unit)
                    else Result.failure(Exception("Supabase proxy failed: ${response.status}"))
                }

                else -> {
                    val response = httpClient.post(webhookUrl) {
                        setBody(
                            MultiPartFormDataContent(
                                formData {
                                    append("content", content.take(1900))
                                    append("username", username)
                                }
                            )
                        )
                    }
                    if (response.status.isSuccess()) Result.success(Unit)
                    else Result.failure(Exception("Discord webhook failed: ${response.status}"))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun postCrashReport(
        exceptionType: String,
        exceptionMessage: String,
        stackTrace: String,
        deviceModel: String,
        appVersion: String,
        androidVersion: String
    ): Result<Unit> {
        if (!isConfigured) {
            return Result.failure(Exception("Crash webhook not configured"))
        }
        return try {
            when {
                normalizedProxyUrl.isNotBlank() -> {
                    val bodyJson = buildJsonObject {
                        put("type", "crash_report")
                        put("username", "IReader Crash Reporter")
                        putJsonArray("embeds") {
                            addJsonObject {
                                put("title", "🚨 Crash: $exceptionType")
                                put(
                                    "description",
                                    "**Message:** ${exceptionMessage.take(200)}\n\n```\n${stackTrace.take(3000)}\n```"
                                )
                                putJsonArray("fields") {
                                    addJsonObject {
                                        put("name", "App Version")
                                        put("value", appVersion)
                                        put("inline", true)
                                    }
                                    addJsonObject {
                                        put("name", "Device")
                                        put("value", deviceModel)
                                        put("inline", true)
                                    }
                                    addJsonObject {
                                        put("name", "OS Version")
                                        put("value", androidVersion)
                                        put("inline", true)
                                    }
                                }
                            }
                        }
                    }.toString()

                    val response = httpClient.post("$normalizedProxyUrl/v1/webhooks/discord") {
                        header(HttpHeaders.ContentType, "application/json")
                        setBody(bodyJson)
                    }
                    if (response.status.isSuccess()) Result.success(Unit)
                    else Result.failure(Exception("Community proxy crash webhook failed: ${response.status}"))
                }

                supabaseUrl.isNotBlank() -> {
                    val bodyJson = buildJsonObject {
                        put("type", "crash_report")
                        put("title", "🚨 Crash: $exceptionType")
                        put(
                            "description",
                            "**Message:** ${exceptionMessage.take(200)}\n\n```\n${stackTrace.take(3000)}\n```"
                        )
                        put("username", "IReader Crash Reporter")
                        putJsonArray("fields") {
                            addJsonObject {
                                put("name", "App Version")
                                put("value", appVersion)
                                put("inline", true)
                            }
                            addJsonObject {
                                put("name", "Device")
                                put("value", deviceModel)
                                put("inline", true)
                            }
                            addJsonObject {
                                put("name", "OS Version")
                                put("value", androidVersion)
                                put("inline", true)
                            }
                        }
                    }.toString()

                    val response = httpClient.post("${supabaseUrl.trimEnd('/')}/functions/v1/discord-webhook") {
                        header("apikey", supabaseKey)
                        header("Authorization", "Bearer $supabaseKey")
                        header(HttpHeaders.ContentType, "application/json")
                        setBody(bodyJson)
                    }
                    if (response.status.isSuccess()) Result.success(Unit)
                    else Result.failure(Exception("Supabase crash webhook failed: ${response.status}"))
                }

                else -> {
                    val response = httpClient.post(webhookUrl) {
                        setBody(
                            MultiPartFormDataContent(
                                formData {
                                    append(
                                        "content",
                                        "🚨 **Crash: $exceptionType**\n$exceptionMessage\n```\n${stackTrace.take(1500)}\n```"
                                    )
                                    append("username", "IReader Crash Reporter")
                                }
                            )
                        )
                    }
                    if (response.status.isSuccess()) Result.success(Unit)
                    else Result.failure(Exception("Discord crash webhook failed: ${response.status}"))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
