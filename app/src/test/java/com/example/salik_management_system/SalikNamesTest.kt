package com.example.salik_management_system

import com.example.salik_management_system.features.saliks.domain.model.Salik
import com.example.salik_management_system.features.saliks.domain.model.SalikNames
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SalikNamesTest {
    @Test
    fun formatDisplayName_bothLanguages() {
        assertEquals("Ali / علی", SalikNames.formatDisplayName("Ali", "علی"))
    }

    @Test
    fun formatDisplayName_englishOnly() {
        assertEquals("Ali", SalikNames.formatDisplayName("Ali", ""))
    }

    @Test
    fun splitDisplayName_roundTrip() {
        val split = SalikNames.splitDisplayName("Ali / علی")
        assertEquals("Ali" to "علی", split)
    }

    @Test
    fun fromMap_readsEnglishAndUrdu() {
        val salik = Salik.fromMap(
            mapOf(
                "nameEnglish" to "Ali",
                "nameUrdu" to "علی",
                "fatherName" to "Ahmed",
                "mobileNumber" to "0300",
                "dateOfBaith" to "2020-01-01",
            ),
            id = "x",
        )
        assertEquals("Ali", salik.nameEnglish)
        assertEquals("علی", salik.nameUrdu)
        assertEquals("Ali / علی", salik.name)
    }

    @Test
    fun hasAtLeastOneName() {
        assertTrue(SalikNames.hasAtLeastOneName("Ali", ""))
        assertTrue(SalikNames.hasAtLeastOneName("", "علی"))
    }

    @Test
    fun bidiIsolateLtr_wrapsPhone() {
        val wrapped = SalikNames.bidiIsolateLtr("03001234567")
        assertTrue(wrapped.startsWith("\u2066"))
        assertTrue(wrapped.endsWith("\u2069"))
        assertEquals("03001234567", wrapped.substring(1, wrapped.length - 1))
    }
}
