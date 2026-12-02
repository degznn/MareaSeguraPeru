package com.example.mareaseguraperu.ui.marine

import org.junit.Assert.assertEquals
import org.junit.Test

class CloudSyncStatusTest {
    @Test
    fun `la nube solo se menciona con sesion iniciada`() {
        assertEquals("Guardados en la nube", CloudSyncStatus.SYNCED.messageFor(signedIn = true))
        assertEquals(CloudSyncStatus.SAVED_WITHOUT_ACCOUNT, CloudSyncStatus.SYNCED.messageFor(signedIn = false))
    }

    @Test
    fun `los demas estados no cambian sin cuenta`() {
        assertEquals(CloudSyncStatus.ERROR.message, CloudSyncStatus.ERROR.messageFor(signedIn = false))
        assertEquals(CloudSyncStatus.SYNCING.message, CloudSyncStatus.SYNCING.messageFor(signedIn = false))
    }
}
