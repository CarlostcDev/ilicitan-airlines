package com.carlostcdev.ilicitanairlines.data.network

import com.carlostcdev.ilicitanairlines.data.local.session.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException
import java.io.IOException
import java.security.GeneralSecurityException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val sessionManager: SessionManager
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.priorResponse != null) return null
        val request = response.request
        if (!request.url.isHttps || request.url.host != "api.ilicitan-airlines.com" || request.url.port != 443) return null
        val sessionTag = request.tag(SessionTag::class.java) ?: return null
        val authorization = request.header("Authorization") ?: return null
        if (!authorization.startsWith("Bearer ")) return null
        val previousToken = authorization.removePrefix("Bearer ")
        val token = try {
            runBlocking { sessionManager.refreshAccessToken(previousToken, sessionTag.sessionId) }
        } catch (e: HttpException) {
            throw IOException("No se ha podido renovar la sesión", e)
        } catch (e: GeneralSecurityException) {
            throw IOException("No se ha podido acceder a la sesión", e)
        } ?: return null
        if (token == previousToken) return null
        return request.newBuilder().header("Authorization", "Bearer $token").build()
    }
}