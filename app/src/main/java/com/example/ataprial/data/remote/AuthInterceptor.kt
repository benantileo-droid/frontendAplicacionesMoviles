package com.example.ataprial.data.remote

import com.example.ataprial.data.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor : Interceptor {

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {

        val token = SessionManager.obtenerToken()

        val request = chain.request().newBuilder()

        if (!token.isNullOrBlank()) {
            request.header(
                "Authorization",
                "Bearer $token"
            )
        }

        return chain.proceed(request.build())
    }
}