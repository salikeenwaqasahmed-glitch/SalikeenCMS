package com.example.salik_management_system

import com.example.salik_management_system.features.saliks.domain.model.ApprovalStatus
import com.example.salik_management_system.features.saliks.ui.viewmodel.filtersFromNav
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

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
}
