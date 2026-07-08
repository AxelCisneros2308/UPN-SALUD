package com.example.upnsalud

import com.example.upnsalud.presentation.viewmodel.UpnViewModel
import org.junit.Assert.assertEquals
import org.junit.Test

class UpnViewModelTest {

    @Test
    fun xpConstantsArePositive() {
        assert(UpnViewModel.XP_WATER > 0)
        assert(UpnViewModel.XP_SLEEP > 0)
        assert(UpnViewModel.XP_EXERCISE > 0)
        assert(UpnViewModel.XP_FOOD > 0)
        assert(UpnViewModel.XP_MOOD > 0)
        assert(UpnViewModel.XP_STUDY > 0)
    }

    @Test
    fun maxXpIsOneThousand() {
        assertEquals(1000, UpnViewModel.MAX_XP)
    }

    @Test
    fun exerciseAndStudyHaveLargerStep() {
        assertEquals(15, UpnViewModel.STEP_EXERCISE)
        assertEquals(15, UpnViewModel.STEP_STUDY)
        assertEquals(1, UpnViewModel.STEP_DEFAULT)
    }

    @Test
    fun sleepXpIsHigherThanWater() {
        assert(UpnViewModel.XP_SLEEP > UpnViewModel.XP_WATER)
    }
}
