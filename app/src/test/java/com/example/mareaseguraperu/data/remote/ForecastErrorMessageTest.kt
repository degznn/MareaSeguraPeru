package com.example.mareaseguraperu.data.remote

import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.net.UnknownHostException

class ForecastErrorMessageTest {
    @Test
    fun `sin red pide revisar la conexion`() {
        assertEquals(ForecastErrorMessage.NO_CONNECTION, ForecastErrorMessage.from(UnknownHostException("api")))
    }

    @Test
    fun `error del servidor sugiere esperar`() {
        assertEquals(ForecastErrorMessage.SERVER, ForecastErrorMessage.from(httpError(503)))
    }

    @Test
    fun `error de la consulta usa mensaje propio`() {
        assertEquals(ForecastErrorMessage.REQUEST, ForecastErrorMessage.from(httpError(400)))
    }

    @Test
    fun `otros errores usan el mensaje general`() {
        assertEquals(ForecastErrorMessage.UNKNOWN, ForecastErrorMessage.from(IllegalStateException("x")))
    }

    private fun httpError(code: Int) = HttpException(Response.error<Any>(code, ResponseBody.create(null, "")))
}
