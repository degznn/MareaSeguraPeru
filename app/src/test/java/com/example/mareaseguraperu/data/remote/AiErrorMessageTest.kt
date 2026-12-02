package com.example.mareaseguraperu.data.remote

import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.net.UnknownHostException

class AiErrorMessageTest {
    private fun http(code: Int) = HttpException(Response.error<Any>(code, ResponseBody.create(null, "")))

    @Test
    fun `sin red pide conectarse`() {
        assertEquals(AiErrorMessage.NO_CONNECTION, AiErrorMessage.from(UnknownHostException("generativelanguage.googleapis.com")))
    }

    @Test
    fun `sin clave explica que la IA no esta configurada`() {
        assertEquals(AiErrorMessage.NOT_CONFIGURED, AiErrorMessage.from(AiNotConfiguredException()))
    }

    @Test
    fun `distingue limite de uso y falla del servidor`() {
        assertEquals(AiErrorMessage.LIMIT, AiErrorMessage.from(http(429)))
        assertEquals(AiErrorMessage.SERVER, AiErrorMessage.from(http(503)))
        assertEquals(AiErrorMessage.GENERIC, AiErrorMessage.from(http(400)))
    }

    @Test
    fun `otros errores usan el mensaje general`() {
        assertEquals(AiErrorMessage.GENERIC, AiErrorMessage.from(IllegalStateException("vacío")))
    }
}
