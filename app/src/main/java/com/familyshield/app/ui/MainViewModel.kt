package com.familyshield.app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.familyshield.app.data.*
import com.familyshield.app.child.LocationCollector
import com.familyshield.app.sync.Sync
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainViewModel(
    private val prefs: AppPrefs,
    private val rulesStore: FamilyRulesStore,
    private val eventsStore: EventsStore
) : ViewModel() {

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
    val rules: StateFlow<FamilyRules> = rulesStore.rules
        .stateIn(viewModelScope, SharingStarted.Eagerly, FamilyRules())
    val events: StateFlow<List<SafetyEvent>> = eventsStore.events
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Live cloud data (empty in local-only mode).
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val remoteEvents: StateFlow<List<SafetyEvent>> = prefs.groupCode
        .flatMapLatest { g -> if (g.isBlank()) flowOf(emptyList()) else Sync.repo.observeEvents(g) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val members: StateFlow<List<MemberState>> = prefs.groupCode
        .flatMapLatest { g -> if (g.isBlank()) flowOf(emptyList()) else Sync.repo.observeMembers(g) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Local + cloud events, newest first, de-duplicated. */
    val allEvents: StateFlow<List<SafetyEvent>> =
        combine(events, remoteEvents) { local, remote ->
            (remote + local)
                .distinctBy { it.type + ":" + it.timeMillis }
                .sortedByDescending { it.timeMillis }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // --- setup ---
    fun chooseRole(role: Role, name: String) = viewModelScope.launch {
        prefs.setRole(role)
        prefs.setDisplayName(name)
        if (prefs.memberId.first().isEmpty()) {
            prefs.setMemberId("m-" + Random.nextLong(1_000_000, 9_999_999))
        }
    }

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

    // --- family rules ---
    fun upsertLimit(limit: AppLimit) = viewModelScope.launch { rulesStore.upsertLimit(limit) }
    fun removeLimit(pkg: String) = viewModelScope.launch { rulesStore.removeLimit(pkg) }
    fun toggleBlockedApp(pkg: String) = viewModelScope.launch { rulesStore.toggleBlockedApp(pkg) }
    fun setDowntime(dt: Downtime) = viewModelScope.launch { rulesStore.setDowntime(dt) }
    fun grantBonus(minutes: Int) = viewModelScope.launch { rulesStore.grantBonusMinutes(minutes) }
    fun setContentFilter(on: Boolean) = viewModelScope.launch { rulesStore.setContentFilter(on) }

    fun addGeofence(label: String, lat: Double, lng: Double, radiusM: Float) = viewModelScope.launch {
        rulesStore.addGeofence(
            Geofence(id = "gf-" + System.currentTimeMillis(), label = label, lat = lat, lng = lng, radiusM = radiusM)
        )
    }
    fun removeGeofence(id: String) = viewModelScope.launch { rulesStore.removeGeofence(id) }

    fun addContact(name: String, phone: String) = viewModelScope.launch {
        rulesStore.addContact(ApprovedContact(name, phone))
    }
    fun removeContact(phone: String) = viewModelScope.launch { rulesStore.removeContact(phone) }

    /** Best-effort current location for placing a geofence "here". */
    fun currentLocation(context: Context, onResult: (Double?, Double?) -> Unit) {
        LocationCollector(context).lastKnown { p -> onResult(p?.lat, p?.lng) }
    }

    // --- safety ---
    fun raiseSos(context: Context) {
        val lc = LocationCollector(context)
        lc.lastKnown { ping -> addEvent(SafetyEvent("SOS", "Emergency alert", ping?.lat, ping?.lng)) }
    }

    fun checkIn(context: Context) {
        val lc = LocationCollector(context)
        lc.lastKnown { ping -> addEvent(SafetyEvent("CHECKIN", "I'm safe", ping?.lat, ping?.lng)) }
    }

    fun clearEvents() = viewModelScope.launch { eventsStore.clear() }

    private fun addEvent(e: SafetyEvent) = viewModelScope.launch {
        eventsStore.add(e)
        Sync.repo.pushEvent(prefs.groupCode.first(), prefs.memberId.first(), e)
    }
}

class MainViewModelFactory(
    private val prefs: AppPrefs,
    private val rulesStore: FamilyRulesStore,
    private val eventsStore: EventsStore
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        MainViewModel(prefs, rulesStore, eventsStore) as T
}
