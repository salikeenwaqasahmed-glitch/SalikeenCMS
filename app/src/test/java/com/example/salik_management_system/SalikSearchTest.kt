package com.example.salik_management_system

import com.example.salik_management_system.features.saliks.domain.model.ApprovalStatus
import com.example.salik_management_system.features.saliks.domain.model.Area
import com.example.salik_management_system.features.saliks.domain.model.Bazam
import com.example.salik_management_system.features.saliks.domain.model.Salik
import com.example.salik_management_system.features.saliks.domain.model.SalikSearch
import com.example.salik_management_system.features.saliks.domain.model.kDefaultBazamId
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SalikSearchTest {

    @Test
    fun phonePartialMatch_localPrefix() {
        assertTrue(SalikSearch.phoneMatchesQuery("9233123456789", "03312"))
        assertTrue(SalikSearch.phoneMatchesQuery("03331234567", "3312"))
    }

    @Test
    fun phonePartialMatch_noFalseOnEmptyStored() {
        assertFalse(SalikSearch.phoneMatchesQuery("", "03312"))
    }

    @Test
    fun matchesTextQuery_byAreaName() {
        val salik = sampleSalik(areaId = "a1")
        val areas = listOf(Area(areaId = "a1", areaName = "G-11", bazamId = kDefaultBazamId))
        assertTrue(SalikSearch.matchesTextQuery(salik, "g-11", areas, emptyList()))
    }

    @Test
    fun matchesBazamFilter_resolvesEmptySalikBazamFromArea() {
        val salik = sampleSalik(bazamId = "", areaId = "a1")
        val areas = listOf(Area(areaId = "a1", areaName = "Sector", bazamId = "i-10"))
        assertTrue(SalikSearch.matchesBazamFilter(salik, kDefaultBazamId, areas))
        assertFalse(SalikSearch.matchesBazamFilter(salik, "other-bazam", areas))
    }

    private fun sampleSalik(
        bazamId: String = kDefaultBazamId,
        areaId: String = "a1",
        isActive: Boolean = true,
    ) = Salik(
        salikId = "1",
        name = "Test",
        nameEnglish = "Test",
        nameUrdu = "",
        fatherName = "Father",
        mobileNumber = "03001234567",
        whatsappNumber = "",
        areaId = areaId,
        address = "",
        genderId = "Male",
        bazamId = bazamId,
        dateOfBaith = "2020-01-01",
        referenceName = "",
        createdDate = "2020-01-01",
        modifiedDate = "2020-01-01",
        approvalStatus = ApprovalStatus.Approved,
        isActive = isActive,
    )
}
