package com.example.upnsalud

import com.example.upnsalud.domain.validation.SyncValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncValidatorTest {

    @Test
    fun debeSincronizarSiHayInternetSyncActivaYDatosPendientes() {
        assertTrue(
            SyncValidator.shouldSync(
                cloudSyncEnabled = true,
                hasInternet = true,
                hasPendingData = true
            )
        )
    }

    @Test
    fun noDebeSincronizarSiNoHayInternet() {
        assertFalse(
            SyncValidator.shouldSync(
                cloudSyncEnabled = true,
                hasInternet = false,
                hasPendingData = true
            )
        )
    }

    @Test
    fun noDebeSincronizarSiNoHayDatosPendientes() {
        assertFalse(
            SyncValidator.shouldSync(
                cloudSyncEnabled = true,
                hasInternet = true,
                hasPendingData = false
            )
        )
    }

    @Test
    fun debeMantenerPendienteSiNoHayInternet() {
        assertTrue(
            SyncValidator.shouldKeepPending(
                cloudSyncEnabled = true,
                hasInternet = false
            )
        )
    }

    @Test
    fun registroQuedaSincronizadoSiAWSRespondeCorrectamente() {
        assertTrue(SyncValidator.isSyncedAfterSuccess(true))
        assertFalse(SyncValidator.isSyncedAfterSuccess(false))
    }
}