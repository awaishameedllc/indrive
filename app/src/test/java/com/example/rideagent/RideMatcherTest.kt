package com.example.rideagent
import org.junit.Assert.*
import org.junit.Test
class RideMatcherTest {
    private val cities = RideMatcher.defaultCities
    @Test fun matchesDifferentCities() {
        assertTrue(RideMatcher.isIntercity("Lahore, Pakistan", "Islamabad", cities))
    }
    @Test fun rejectsSameUnknownAndAmbiguous() {
        assertFalse(RideMatcher.isIntercity("Lahore", "Lahore Cantt", cities))
        assertFalse(RideMatcher.isIntercity("Lahore", "Unknown", cities))
        assertFalse(RideMatcher.isIntercity("Lahore", "Islamabad / Rawalpindi", cities))
        assertNull(RideMatcher.cityFor("Lahorean", cities))
    }
}
