package com.example.mareaseguraperu.data.cloud

import org.junit.Assert.assertEquals
import org.junit.Test

class CloudOwnerPathTest {
    @Test
    fun `con sesion los datos van al perfil del usuario`() {
        assertEquals("usuarios/abc123", CloudOwnerPath.of(uid = "abc123", installationId = "equipo-1"))
    }

    @Test
    fun `sin sesion los datos siguen en la instalacion`() {
        assertEquals("instalaciones/equipo-1", CloudOwnerPath.of(uid = null, installationId = "equipo-1"))
    }
}
