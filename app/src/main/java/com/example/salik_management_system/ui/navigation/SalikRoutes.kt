package com.example.salik_management_system.ui.navigation

import android.net.Uri

object SalikRoutes {
    const val Login = "login"
    const val Dashboard = "dashboard"
    const val Bazams = "bazams/{bazamId}"
    const val Saliks = "saliks?areaId={areaId}&bazamId={bazamId}&type={type}"
    const val SalikProfile = "saliks/profile/{id}"

    const val SalikAdd = "saliks/add"
    const val SalikEdit = "saliks/edit/{id}"
    const val SalikPending = "saliks/pending"
    const val SalikDuplicates = "saliks/duplicates"
    const val SalikMessageQueue = "saliks/message-queue"
    const val Settings = "settings"

    fun bazams(bazamId: String) = "bazams/${Uri.encode(bazamId)}"

    fun saliks(areaId: String? = null, bazamId: String? = null, type: String? = null): String {
        fun q(value: String?) = Uri.encode(value.orEmpty())
        return "saliks?areaId=${q(areaId)}&bazamId=${q(bazamId)}&type=${q(type)}"
    }

    fun salikProfile(id: String) = "saliks/profile/$id"

    fun salikEdit(id: String) = "saliks/edit/$id"

    fun showsBottomBar(route: String?): Boolean {
        if (route == null) return false
        return route == Dashboard || route == Saliks || route == Settings
    }
}
