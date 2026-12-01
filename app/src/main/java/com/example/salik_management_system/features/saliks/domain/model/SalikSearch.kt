package com.example.salik_management_system.features.saliks.domain.model

import com.example.salik_management_system.core.data.resolveSalikBazamId

object SalikSearch {
    fun normalizeDigits(phone: String): String =
        phone.replace(Regex("[^0-9]"), "")

    /** Local PK substring match: `03312` can match `923312…`. */
    fun phoneMatchesQuery(storedPhone: String, queryDigits: String): Boolean {
        if (queryDigits.isEmpty()) return true
        val stored = normalizeDigits(storedPhone)
        if (stored.isEmpty()) return false
        if (stored.contains(queryDigits)) return true
        if (queryDigits.length < 4) return false
        val storedLocal = toLocalPkDigits(stored)
        val queryLocal = toLocalPkDigits(queryDigits)
        if (storedLocal.contains(queryLocal)) return true
        return storedLocal.takeLast(10).contains(queryLocal) ||
            queryLocal.takeLast(10).let { q -> storedLocal.contains(q) }
    }

    private fun toLocalPkDigits(digits: String): String {
        val d = digits.trim()
        when {
            d.startsWith("92") && d.length > 2 -> return "0" + d.drop(2)
            d.startsWith("0") -> return d
            else -> return d
        }
    }

    fun matchesTextQuery(
        salik: Salik,
        queryLower: String,
        areas: List<Area>,
        bazams: List<Bazam>,
    ): Boolean {
        if (queryLower.isEmpty()) return true
        val area = areas.firstOrNull { it.areaId.equals(salik.areaId, ignoreCase = true) }
        val effectiveBazamId = resolveSalikBazamId(salik.bazamId, salik.areaId, areas)
        val bazam = bazams.firstOrNull { it.bazamId.equals(effectiveBazamId, ignoreCase = true) }
            ?: bazams.firstOrNull { isDefaultBazam(it.bazamId, it.bazamName) && isDefaultBazam(effectiveBazamId) }

        val textFields = listOfNotNull(
            salik.name,
            salik.nameEnglish,
            salik.nameUrdu,
            salik.fatherName,
            salik.referenceName,
            salik.address,
            salik.areaId,
            area?.areaName,
            effectiveBazamId,
            bazam?.bazamName,
            salik.dateOfBaith,
            SalikDates.formatBaithDate(salik.dateOfBaith).takeIf { it != "—" },
        )
        if (textFields.any { it.lowercase().contains(queryLower) }) return true

        val queryDigits = normalizeDigits(queryLower)
        if (queryDigits.isNotEmpty()) {
            if (phoneMatchesQuery(salik.mobileNumber, queryDigits)) return true
            if (phoneMatchesQuery(salik.whatsappNumber, queryDigits)) return true
        }
        return false
    }

    fun matchesBazamFilter(
        salik: Salik,
        targetBazamId: String?,
        areas: List<Area>,
    ): Boolean {
        if (targetBazamId == null) return true
        val effective = resolveSalikBazamId(salik.bazamId, salik.areaId, areas)
        if (effective.equals(targetBazamId, ignoreCase = true)) return true
        return isDefaultBazam(targetBazamId) && isDefaultBazam(effective)
    }
}
