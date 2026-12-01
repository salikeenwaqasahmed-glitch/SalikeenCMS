package com.example.salik_management_system

import com.example.salik_management_system.features.saliks.domain.model.ApprovalStatus
import com.example.salik_management_system.features.saliks.ui.viewmodel.filtersFromNav
import com.example.salik_management_system.features.saliks.ui.viewmodel.matchesAddedRange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SalikListFiltersNavTest {

    @Test
    fun typeAll_clearsFilters() {
        val f = filtersFromNav("all", "area1", "baz1")
        assertNull(f.gender)
        assertNull(f.areaId)
        assertNull(f.bazamId)
        assertNull(f.status)
    }

    @Test
    fun typeMale_setsGender() {
        val f = filtersFromNav("male", null, null)
        assertEquals("Male", f.gender)
        assertEquals(ApprovalStatus.Approved, f.status)
    }

    @Test
    fun areaBazamFromNav_whenTypeMissing() {
        val f = filtersFromNav(null, "a1", "b1")
        assertEquals("a1", f.areaId)
        assertEquals("b1", f.bazamId)
    }

    @Test
    fun addedRange_inclusiveAndHandlesBadDates() {
        val from = LocalDate.of(2026, 11, 1)
        val to = LocalDate.of(2026, 11, 20)
        assertTrue(matchesAddedRange("2026-11-01", from, to))
        assertTrue(matchesAddedRange("2026-11-20T10:15:00", from, to))
        assertFalse(matchesAddedRange("2026-10-31", from, to))
        assertFalse(matchesAddedRange("2026-11-21", from, to))
        assertFalse(matchesAddedRange("", from, to))
        assertTrue(matchesAddedRange("", null, null))
    }
}
