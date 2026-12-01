package com.example.salik_management_system.features.saliks.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.salik_management_system.auth.data.AuthRepository
import com.example.salik_management_system.auth.domain.UserSession
import com.example.salik_management_system.core.sync.SyncService
import com.example.salik_management_system.core.utils.AccessControl
import com.example.salik_management_system.core.utils.AppLog
import com.example.salik_management_system.features.saliks.data.repository.AreaRepository
import com.example.salik_management_system.features.saliks.data.repository.SalikRepository
import com.example.salik_management_system.features.saliks.domain.model.Area
import com.example.salik_management_system.features.saliks.domain.model.Bazam
import com.example.salik_management_system.features.saliks.domain.model.DuplicateSalikException
import com.example.salik_management_system.features.saliks.domain.model.Salik
import com.example.salik_management_system.features.saliks.domain.model.SalikNames
import com.example.salik_management_system.features.saliks.domain.model.kDefaultBazamId
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class SalikFormState(
    val salikId: String? = null,
    val nameEnglish: String = "",
    val nameUrdu: String = "",
    val fatherName: String = "",
    val mobileNumber: String = "",
    val whatsappNumber: String = "",
    val genderId: String = "Male",
    val bazamId: String = "",
    val areaId: String = "",
    val address: String = "",
    val isNafiAsbat: Boolean = false,
    val isSahibEMehfil: Boolean = false,
    val referenceName: String = "",
    val dateOfBaith: String = LocalDate.now().toString(),
    val areas: List<Area> = emptyList(),
    val bazams: List<Bazam> = emptyList(),
    val canSetGender: Boolean = true,
    val isLoadingRecord: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val savedId: String? = null,
)

@HiltViewModel
class SalikFormViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val salikRepository: SalikRepository,
    private val areaRepository: AreaRepository,
    private val syncService: SyncService,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val editId: String? = savedStateHandle["id"]
        ?: savedStateHandle.get<String>("salikId")

    private val contactNames = contactNameToFields(savedStateHandle.get<String>("contactName").orEmpty())

    private val _form = MutableStateFlow(
        SalikFormState(
            salikId = editId,
            nameEnglish = contactNames.first,
            nameUrdu = contactNames.second,
            mobileNumber = savedStateHandle.get<String>("contactPhone").orEmpty(),
            whatsappNumber = savedStateHandle.get<String>("contactPhone").orEmpty(),
        ),
    )
    val form: StateFlow<SalikFormState> = _form.asStateFlow()

    val session: StateFlow<UserSession?> = authRepository.session
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        viewModelScope.launch {
            areaRepository.watchAreas().collect { areas ->
                _form.update { it.copy(areas = areas) }
            }
        }
        viewModelScope.launch {
            areaRepository.watchBazams().collect { bazams ->
                _form.update { it.copy(bazams = bazams) }
            }
        }
        viewModelScope.launch {
            authRepository.session.collect { session ->
                if (session == null) return@collect
                _form.update {
                    it.copy(
                        canSetGender = AccessControl.canSetGender(session),
                        genderId = if (AccessControl.canSetGender(session)) {
                            it.genderId
                        } else {
                            AccessControl.effectiveGender(session, it.genderId)
                        },
                    )
                }
            }
        }
        if (!editId.isNullOrEmpty()) {
            viewModelScope.launch {
                val salik = salikRepository.getById(editId) ?: return@launch
                val (nameEn, nameUr) = salik.formNameFields()
                _form.update {
                    it.copy(
                        salikId = salik.salikId,
                        nameEnglish = nameEn,
                        nameUrdu = nameUr,
                        fatherName = salik.fatherName,
                        mobileNumber = salik.mobileNumber,
                        whatsappNumber = salik.whatsappNumber,
                        genderId = salik.genderId,
                        bazamId = salik.bazamId,
                        areaId = salik.areaId,
                        address = salik.address,
                        isNafiAsbat = salik.isNafiAsbat,
                        isSahibEMehfil = salik.isSahibEMehfil,
                        referenceName = salik.referenceName,
                        dateOfBaith = salik.dateOfBaith.ifEmpty { LocalDate.now().toString() },
                    )
                }
            }
        }
    }

    fun update(block: (SalikFormState) -> SalikFormState) {
        _form.update { prevState ->
            val newState = block(prevState)
            if (newState.areaId != prevState.areaId) {
                if (newState.areaId.startsWith("NEW:")) {
                    newState
                } else {
                    val area = newState.areas.find { it.areaId == newState.areaId }
                    if (area != null) {
                        newState.copy(bazamId = area.bazamId)
                    } else {
                        newState
                    }
                }
            } else {
                newState
            }
        }
    }

    fun load(salikId: String?) {
        if (salikId.isNullOrEmpty()) return
        if (_form.value.salikId == salikId && SalikNames.hasAtLeastOneName(_form.value.nameEnglish, _form.value.nameUrdu)) {
            return
        }
        viewModelScope.launch {
            _form.update { it.copy(isLoadingRecord = true, salikId = salikId) }

            val salik = salikRepository.getById(salikId)
            if (salik != null) {
                val (nameEn, nameUr) = salik.formNameFields()
                _form.update {
                    it.copy(
                        salikId = salik.salikId,
                        nameEnglish = nameEn,
                        nameUrdu = nameUr,
                        fatherName = salik.fatherName,
                        mobileNumber = salik.mobileNumber,
                        whatsappNumber = salik.whatsappNumber,
                        genderId = salik.genderId,
                        bazamId = salik.bazamId,
                        areaId = salik.areaId,
                        address = salik.address,
                        isNafiAsbat = salik.isNafiAsbat,
                        isSahibEMehfil = salik.isSahibEMehfil,
                        referenceName = salik.referenceName,
                        dateOfBaith = salik.dateOfBaith.ifEmpty { LocalDate.now().toString() },
                        isLoadingRecord = false,
                    )
                }
            } else {
                _form.update { it.copy(isLoadingRecord = false) }
            }
        }
    }

    fun save() {
        if (_form.value.isSaving) return
        viewModelScope.launch {
            val session = authRepository.session.value
            val state = _form.value

            AppLog.d("SalikFormVM", "Save clicked. Mode: ${if (state.salikId.isNullOrEmpty()) "CREATE" else "UPDATE (${state.salikId})"}")

            if (!SalikNames.hasAtLeastOneName(state.nameEnglish, state.nameUrdu) || state.mobileNumber.isBlank()) {
                AppLog.w("SalikFormVM", "Validation failed: Name or Mobile empty")
                _form.update { it.copy(error = "Enter name in English or Urdu, and mobile") }
                return@launch
            }
            _form.update { it.copy(isSaving = true, error = null) }
            try {
                var finalAreaId = state.areaId
                var finalBazamId = state.bazamId

                if (state.areaId.startsWith("NEW:")) {
                    val newAreaName = state.areaId.removePrefix("NEW:").trim()
                    if (newAreaName.isNotEmpty()) {
                        val existing = state.areas.find { it.areaName.equals(newAreaName, ignoreCase = true) }
                        if (existing != null) {
                            finalAreaId = existing.areaId
                            finalBazamId = existing.bazamId
                        } else {
                            val bazamForNewArea = kDefaultBazamId
                            val createdArea = areaRepository.createArea(
                                name = newAreaName,
                                bazamId = bazamForNewArea,
                            )
                            finalAreaId = createdArea.areaId
                            finalBazamId = createdArea.bazamId
                        }
                    } else {
                        _form.update { it.copy(isSaving = false, error = "Invalid new area name") }
                        return@launch
                    }
                }

                val gender = if (session != null) {
                    AccessControl.effectiveGender(session, state.genderId)
                } else {
                    state.genderId
                }
                val now = LocalDate.now().toString()
                val nameEn = state.nameEnglish.trim()
                val nameUr = state.nameUrdu.trim()
                val displayName = SalikNames.formatDisplayName(nameEn, nameUr)
                val salik = Salik(
                    salikId = state.salikId.orEmpty(),
                    name = displayName,
                    nameEnglish = nameEn,
                    nameUrdu = nameUr,
                    fatherName = state.fatherName.trim(),
                    mobileNumber = state.mobileNumber.trim(),
                    whatsappNumber = state.whatsappNumber.trim().ifEmpty { state.mobileNumber.trim() },
                    areaId = finalAreaId,
                    address = state.address.trim(),
                    genderId = gender,
                    bazamId = finalBazamId.ifEmpty { kDefaultBazamId },
                    dateOfBaith = state.dateOfBaith.ifEmpty { now },
                    referenceName = state.referenceName.trim(),
                    isNafiAsbat = state.isNafiAsbat,
                    isSahibEMehfil = state.isSahibEMehfil,
                    createdDate = now,
                    modifiedDate = now,
                )

                AppLog.d("SalikFormVM", "Executing repository action for $displayName")
                val id: String
                if (state.salikId.isNullOrEmpty()) {
                    AppLog.i("SalikFormVM", "Performing CREATE action")
                    id = salikRepository.create(salik, session)
                } else {
                    AppLog.i("SalikFormVM", "Performing UPDATE action for ID: ${state.salikId}")
                    salikRepository.update(salik, session)
                    id = state.salikId
                }

                AppLog.i("SalikFormVM", "Save successful. Final ID: $id")

                _form.update { it.copy(isSaving = false, savedId = id, message = "Success") }
            } catch (e: DuplicateSalikException) {
                AppLog.w("SalikFormVM", "Save failed: Duplicate detected (${e.reason})")
                _form.update {
                    it.copy(isSaving = false, error = "Duplicate salik (${e.reason})")
                }
            } catch (e: Exception) {
                AppLog.e("SalikFormVM", "Save failed: ${e.message}", e)
                _form.update {
                    it.copy(isSaving = false, error = e.message ?: "Save failed")
                }
            }
        }
    }

    fun clearSaved() {
        _form.update { it.copy(savedId = null) }
    }

    private fun Salik.formNameFields(): Pair<String, String> {
        if (nameEnglish.isNotBlank() || nameUrdu.isNotBlank()) {
            return nameEnglish to nameUrdu
        }
        val split = SalikNames.splitDisplayName(name)
        if (split.first.isBlank() && split.second.isBlank() && name.isNotBlank()) {
            return name to ""
        }
        return split
    }

    private fun contactNameToFields(contact: String): Pair<String, String> {
        if (contact.isBlank()) return "" to ""
        val split = SalikNames.splitDisplayName(contact)
        if (split.first.isBlank() && split.second.isBlank()) {
            return contact.trim() to ""
        }
        return split
    }
}
