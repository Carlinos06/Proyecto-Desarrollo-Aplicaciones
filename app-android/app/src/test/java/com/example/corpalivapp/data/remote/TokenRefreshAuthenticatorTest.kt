package com.example.corpalivapp.data.remote

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class TokenRefreshAuthenticatorTest {

    private val tokenStore: TokenStore = mockk(relaxed = true)
    private val authenticator = TokenRefreshAuthenticator(tokenStore)

    private fun respuesta401(
        token: String = "token-viejo",
        conReintentoPrevio: Boolean = false
    ): Response {
        val request = Request.Builder()
            .url("http://localhost:9090/vinculaciones/solicitudes")
            .header("Authorization", "Bearer $token")
            .build()
        val builder = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
            .body("".toResponseBody(null))
        if (conReintentoPrevio) {
            // OkHttp exige que la respuesta previa no tenga body.
            builder.priorResponse(
                Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(401)
                    .message("Unauthorized")
                    .build()
            )
        }
        return builder.build()
    }

    @Test
    fun `si otro hilo ya renovo el token reintenta con el access token vigente`() {
        every { tokenStore.getAccessToken() } returns "token-nuevo"

        val reintento = authenticator.authenticate(null, respuesta401())

        assertNotNull(reintento)
        assertEquals("Bearer token-nuevo", reintento!!.header("Authorization"))
    }

    @Test
    fun `sin refresh token no puede renovar y devuelve null`() {
        every { tokenStore.getAccessToken() } returns "token-viejo"
        every { tokenStore.getRefreshToken() } returns null

        val reintento = authenticator.authenticate(null, respuesta401())

        assertNull(reintento)
    }

    @Test
    fun `no reintenta mas de una vez tras un 401 previo`() {
        val reintento = authenticator.authenticate(null, respuesta401(conReintentoPrevio = true))

        assertNull(reintento)
        verify(exactly = 0) { tokenStore.getAccessToken() }
    }

    @Test
    fun `sin header Authorization no intenta renovar`() {
        val request = Request.Builder().url("http://localhost:9090/contenidos/public/inicio").build()
        val response = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
            .body("".toResponseBody(null))
            .build()

        assertNull(authenticator.authenticate(null, response))
        verify(exactly = 0) { tokenStore.getAccessToken() }
    }
}
