package com.carlostcdev.ilicitanairlines.data.network

import com.carlostcdev.ilicitanairlines.data.local.session.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.HttpException
import java.io.IOException
import java.security.GeneralSecurityException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        if (!request.url.isHttps || request.url.host != "api.ilicitan-airlines.com" || request.url.port != 443) {
            throw IOException("Destino de autenticación no permitido")
        }

        val session = try {
            runBlocking { sessionManager.getValidSession() }
        } catch (e: HttpException) {
            throw IOException("No se ha podido renovar la sesión", e)
        } catch (e: GeneralSecurityException) {
            throw IOException("No se ha podido acceder a la sesión", e)
        } ?: throw IOException("No existe una sesión autenticada")

        return chain.proceed(
            request.newBuilder()
                .header("Authorization", "Bearer ${session.accessToken}")
                .tag(SessionTag::class.java, SessionTag(session.sessionId))
                .build()
        )
    }
}