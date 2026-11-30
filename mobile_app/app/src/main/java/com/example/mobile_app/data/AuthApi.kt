package com.example.mobile_app.data

import com.example.mobile_app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class AuthSession(val accessToken: String, val profile: UserProfile)

class AuthException(message: String) : Exception(message)

object AuthApi {
    suspend fun register(profile: UserProfile, password: String) {
        val body = credentials(profile.email, password)
            .put("full_name", profile.fio)
            .put("organization", profile.organization)
            .put("industry", profile.sphere)
        request("/auth/register", body = body)
    }

    suspend fun login(email: String, password: String): AuthSession {
        val response = request("/auth/login", body = credentials(email, password))
        val token = readResponse { response.getString("access_token") }
        val profile = request("/me", token = token)
        return readResponse {
            AuthSession(
                accessToken = token,
                profile = UserProfile(
                    fio = profile.getString("full_name"),
                    email = profile.getString("email"),
                    organization = profile.getString("organization"),
                    sphere = profile.getString("industry")
                )
            )
        }
    }

    private fun credentials(email: String, password: String): JSONObject =
        JSONObject().put("email", email.trim()).put("password", password)

    private suspend fun request(
        path: String,
        body: JSONObject? = null,
        token: String? = null
    ): JSONObject = backendRequest(path, body, token, ::JSONObject)
}

internal suspend fun <T> backendRequest(
    path: String,
    body: JSONObject? = null,
    token: String? = null,
    decode: (String) -> T
): T = withContext(Dispatchers.IO) {
    val baseUrl = BuildConfig.API_BASE_URL
    if (baseUrl.isBlank()) throw AuthException("Адрес сервера не настроен")

    try {
        val connection = URL(baseUrl + path).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Accept", "application/json")
            if (token != null) connection.setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }

            val status = connection.responseCode
            if (status !in 200..299) {
                val message = when (status) {
                    401 -> if (token == null) "Неверный email или пароль" else "Войдите снова"
                    409 -> "Этот email уже зарегистрирован"
                    422 -> "Проверьте email и заполнение полей"
                    else -> "Ошибка сервера ($status). Попробуйте ещё раз"
                }
                throw AuthException(message)
            }
            readResponse {
                decode(connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() })
            }
        } finally {
            connection.disconnect()
        }
    } catch (_: IOException) {
        throw AuthException("Не удалось подключиться к серверу. Проверьте соединение")
    }
}

private inline fun <T> readResponse(read: () -> T): T = try {
    read()
} catch (_: JSONException) {
    throw AuthException("Сервер вернул некорректный ответ")
}
