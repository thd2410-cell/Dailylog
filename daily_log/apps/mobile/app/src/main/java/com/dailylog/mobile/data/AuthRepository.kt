package com.dailylog.mobile.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class AuthRepository(
    private val api: ApiClient = ApiClient(),
) {
    suspend fun register(
        email: String,
        password: String,
        name: String,
    ): AuthSession = withContext(Dispatchers.IO) {
        val payload = JSONObject()
            .put("email", email)
            .put("password", password)
            .put("name", name)

        parseSession(api.post("/auth/register", payload = payload))
    }

    suspend fun login(
        email: String,
        password: String,
    ): AuthSession = withContext(Dispatchers.IO) {
        val payload = JSONObject()
            .put("email", email)
            .put("password", password)

        parseSession(api.post("/auth/login", payload = payload))
    }

    suspend fun logout(): String = withContext(Dispatchers.IO) {
        val response = api.post("/auth/logout")
        response.optString("message", "로그아웃 처리 완료")
    }

    private fun parseSession(response: JSONObject): AuthSession {
        val user = response.getJSONObject("user")
        return AuthSession(
            user = AuthUser(
                id = user.getString("id"),
                email = user.getString("email"),
                name = user.getString("name"),
            ),
            accessToken = response.optString("accessToken"),
        )
    }
}

data class AuthSession(
    val user: AuthUser,
    val accessToken: String,
)

data class AuthUser(
    val id: String,
    val email: String,
    val name: String,
)
