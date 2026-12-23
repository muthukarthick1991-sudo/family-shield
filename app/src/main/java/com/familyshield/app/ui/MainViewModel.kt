package com.familyshield.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.familyshield.app.data.AppPrefs
import com.familyshield.app.data.Role
import com.familyshield.app.data.SharingConsent
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainViewModel(private val prefs: AppPrefs) : ViewModel() {

    val role: StateFlow<Role> = prefs.role
        .stateIn(viewModelScope, SharingStarted.Eagerly, Role.UNSET)
    val consent: StateFlow<SharingConsent> = prefs.consent
        .stateIn(viewModelScope, SharingStarted.Eagerly, SharingConsent())
    val displayName: StateFlow<String> = prefs.displayName
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val groupCode: StateFlow<String> = prefs.groupCode
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val sharingPaused: StateFlow<Boolean> = prefs.sharingPaused
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun chooseRole(role: Role, name: String) = viewModelScope.launch {
        prefs.setRole(role)
        prefs.setDisplayName(name)
        if (prefs.memberId.first().isEmpty()) {
            prefs.setMemberId("m-" + Random.nextLong(1_000_000, 9_999_999))
        }
    }

    /** Child joins with a code the parent shares; parent creates a code. */
    fun setGroupCode(code: String) = viewModelScope.launch { prefs.setGroupCode(code) }

    fun generateGroupCode(): String {
        val letters = ('A'..'Z') + ('0'..'9')
        return (1..6).map { letters.random() }.joinToString("")
    }

    fun saveConsent(c: SharingConsent) = viewModelScope.launch {
        prefs.saveConsent(c.copy(
            acceptedAtMillis = System.currentTimeMillis(),
            acceptedByName = prefs.displayName.first()
        ))
    }

    fun setPaused(paused: Boolean) = viewModelScope.launch { prefs.setSharingPaused(paused) }

    fun resetAll() = viewModelScope.launch { prefs.clearAll() }
}

class MainViewModelFactory(private val prefs: AppPrefs) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        MainViewModel(prefs) as T
}
