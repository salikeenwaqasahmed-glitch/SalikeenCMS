package com.example.salik_management_system.features.saliks.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.salik_management_system.auth.data.AuthRepository
import com.example.salik_management_system.features.saliks.data.repository.AreaRepository
import com.example.salik_management_system.features.saliks.data.repository.SalikRepository
import com.example.salik_management_system.features.saliks.domain.model.Area
import com.example.salik_management_system.features.saliks.domain.model.Bazam
import com.example.salik_management_system.features.saliks.domain.model.Salik
import com.example.salik_management_system.features.saliks.domain.model.isDefaultBazam
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class BazamAreasUiState(
    val bazamId: String = "",
    val bazam: Bazam? = null,
    val areasForBazam: List<Area> = emptyList(),
    val areaCounts: Map<String, Int> = emptyMap(),
    val allCount: Int = 0,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class BazamAreasViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    authRepository: AuthRepository,
    salikRepository: SalikRepository,
    areaRepository: AreaRepository,
) : ViewModel() {
    private val routeBazamId: String = savedStateHandle.get<String>("bazamId").orEmpty()

    val uiState: StateFlow<BazamAreasUiState> = authRepository.session
        .flatMapLatest { session ->
            combine(
                salikRepository.watchDirectory(session),
                areaRepository.watchAreas(),
                areaRepository.watchBazams(),
            ) { saliks, areas, bazams ->
                buildState(routeBazamId, saliks, areas, bazams)
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, BazamAreasUiState(bazamId = routeBazamId))

    companion object {
        internal fun buildState(
            bazamId: String,
            allSaliks: List<Salik>,
            areas: List<Area>,
            bazams: List<Bazam>,
        ): BazamAreasUiState {
            val isTargetDefault = isDefaultBazam(bazamId)
            val bazam = bazams.firstOrNull {
                it.bazamId.equals(bazamId, ignoreCase = true) ||
                    (isTargetDefault && isDefaultBazam(it.bazamId, it.bazamName))
            }

            val saliksForBazam = allSaliks.filter { s ->
                s.isActive && (
                    s.bazamId.equals(bazamId, ignoreCase = true) ||
                        (isTargetDefault && isDefaultBazam(s.bazamId))
                    )
            }

            val matchedKnownAreas = areas.filter { a ->
                a.bazamId.equals(bazamId, ignoreCase = true) ||
                    (isTargetDefault && isDefaultBazam(a.bazamId))
            }

            val knownAreaKeys = matchedKnownAreas
                .flatMap { listOf(it.areaId.trim().lowercase(), it.areaName.trim().lowercase()) }
                .toSet()

            val extraAreasFromSaliks = saliksForBazam
                .map { it.areaId.trim() }
                .filter { it.isNotEmpty() && it.lowercase() !in knownAreaKeys }
                .distinctBy { it.lowercase() }
                .map { Area(areaId = it, areaName = it, bazamId = bazamId) }

            val areasForBazam = (matchedKnownAreas + extraAreasFromSaliks)
                .distinctBy { it.areaId.trim().lowercase() }
                .sortedBy { it.areaName.lowercase() }

            val areaCounts = areasForBazam.associate { area ->
                val count = saliksForBazam.count { s ->
                    s.areaId.equals(area.areaId, ignoreCase = true) ||
                        s.areaId.trim().equals(area.areaName.trim(), ignoreCase = true)
                }
                area.areaId to count
            }

            return BazamAreasUiState(
                bazamId = bazamId,
                bazam = bazam,
                areasForBazam = areasForBazam,
                areaCounts = areaCounts,
                allCount = saliksForBazam.size,
            )
        }
    }
}
