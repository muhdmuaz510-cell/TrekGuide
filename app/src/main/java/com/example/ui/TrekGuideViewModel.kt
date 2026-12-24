package com.example.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface ArIdUiState {
    data object Idle : ArIdUiState
    data object Loading : ArIdUiState
    data class Success(val result: NatureIdResult) : ArIdUiState
    data class Error(val message: String) : ArIdUiState
}

sealed interface PlannerAiUiState {
    data object Idle : PlannerAiUiState
    data object Loading : PlannerAiUiState
    data class Success(val items: List<AiTrailRecommendation>) : PlannerAiUiState
    data class Error(val message: String) : PlannerAiUiState
}

data class HikeStats(
    val totalHikes: Int = 0,
    val totalDistanceKm: Double = 0.0,
    val totalElevationM: Int = 0,
    val totalDurationSeconds: Long = 0L,
    val avgSpeedKmh: Double = 0.0,
    val highestElevationM: Int = 0
)

data class WearableState(
    val connected: Boolean = true,
    val deviceName: String = "TrekBeacon Mini S2",
    val batteryPercent: Int = 84,
    val gpsLocked: Boolean = true,
    val sosArmed: Boolean = true
)

sealed interface AuthUiState {
    data object Loading : AuthUiState
    data object SignedOut : AuthUiState
    data class SignedIn(val user: UserEntity) : AuthUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class TrekGuideViewModel(application: Application) : AndroidViewModel(application) {
    private val db = TrekGuideDatabase.getInstance(application)
    private val prefs = SessionPreferences(application)
    val repo = TrekGuideRepository(db, prefs)

    private val _sessionUserId = MutableStateFlow<Int?>(null)
    private val _initialized = MutableStateFlow(false)
    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val checklistPrefs = application.getSharedPreferences("trekguide_trail_checklists", Context.MODE_PRIVATE)

    private val _arUiState = MutableStateFlow<ArIdUiState>(ArIdUiState.Idle)
    val arUiState: StateFlow<ArIdUiState> = _arUiState.asStateFlow()

    private val _plannerUiState = MutableStateFlow<PlannerAiUiState>(PlannerAiUiState.Idle)
    val plannerUiState: StateFlow<PlannerAiUiState> = _plannerUiState.asStateFlow()

    private val _trailChecklists = MutableStateFlow<Map<String, Set<String>>>(loadAllTrailChecklists())
    val trailChecklists: StateFlow<Map<String, Set<String>>> = _trailChecklists.asStateFlow()

    private val _aiResults = MutableStateFlow<List<AiTrailRecommendation>>(emptyList())
    val aiResults: StateFlow<List<AiTrailRecommendation>> = _aiResults.asStateFlow()

    private val _activeNavTrailId = MutableStateFlow("bukit_broga")
    val activeNavTrailId: StateFlow<String> = _activeNavTrailId.asStateFlow()

    private val _wearableState = MutableStateFlow(WearableState())
    val wearableState: StateFlow<WearableState> = _wearableState.asStateFlow()

    private val _checkedSafetyIds = MutableStateFlow<Set<String>>(emptySet())
    val checkedSafetyIds: StateFlow<Set<String>> = _checkedSafetyIds.asStateFlow()

    private val _selectedWeatherPeak = MutableStateFlow(MountainWeatherClient.seaMountainPresets.first())
    val selectedWeatherPeak: StateFlow<MountainPeakPreset> = _selectedWeatherPeak.asStateFlow()

    private val _weatherState = MutableStateFlow<MountainWeatherUiState>(MountainWeatherUiState.Loading)
    val weatherState: StateFlow<MountainWeatherUiState> = _weatherState.asStateFlow()

    private val weatherCache = mutableMapOf<String, MountainWeatherData>()

    val appPreferences: StateFlow<AppPreferences> = repo.preferencesFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences()
    )

    val currentUser: StateFlow<UserEntity?> = _sessionUserId.flatMapLatest { id ->
        if (id == null) flowOf(null) else repo.observeUser(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val authState: StateFlow<AuthUiState> = combine(_initialized, currentUser) { init, user ->
        when {
            !init -> AuthUiState.Loading
            user == null -> AuthUiState.SignedOut
            else -> AuthUiState.SignedIn(user)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AuthUiState.Loading)

    val trails: StateFlow<List<TrailEntity>> = repo.allTrails.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val guides: StateFlow<List<GuideEntity>> = repo.allGuides.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val posts: StateFlow<List<CommunityPostEntity>> = repo.communityPosts.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val events: StateFlow<List<CommunityEventEntity>> = repo.communityEvents.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val leaderboard: StateFlow<List<UserEntity>> = repo.leaderboard.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val sessions: StateFlow<List<HikingSessionEntity>> = _sessionUserId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repo.observeSessions(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hikeStats: StateFlow<HikeStats> = sessions.map { list ->
        if (list.isEmpty()) {
            HikeStats()
        } else {
            val totalDist = list.sumOf { it.distanceKm }
            val totalDur = list.sumOf { it.durationSeconds }
            val totalElev = list.sumOf { it.elevationGainM }
            val maxElev = list.maxOfOrNull { it.elevationGainM } ?: 0
            val avgSpd = list.map { it.avgSpeedKmh }.average()
            HikeStats(
                totalHikes = list.size,
                totalDistanceKm = totalDist,
                totalElevationM = totalElev,
                totalDurationSeconds = totalDur,
                avgSpeedKmh = avgSpd,
                highestElevationM = maxElev
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HikeStats())

    val bookings: StateFlow<List<BookingEntity>> = _sessionUserId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repo.observeBookings(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val emergencyAlerts: StateFlow<List<EmergencyAlertEntity>> = _sessionUserId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repo.observeAlerts(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedPlans: StateFlow<List<SavedPlanEntity>> = _sessionUserId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repo.observePlans(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = _sessionUserId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repo.observeNotifications(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationCount: StateFlow<Int> = notifications.map { list ->
        list.count { !it.isRead }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val subscriptionHistory: StateFlow<List<SubscriptionHistoryEntity>> = _sessionUserId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repo.observeSubscriptionHistory(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val badges: StateFlow<List<BadgeProgressEntity>> = _sessionUserId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repo.observeBadges(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repo.initialize()
            val savedPrefs = repo.preferencesFlow.first()
            if (savedPrefs.activeUserId != null) {
                _sessionUserId.value = savedPrefs.activeUserId
            }
            _initialized.value = true
        }
        refreshWeather(force = false)
    }

    fun selectWeatherPeak(peak: MountainPeakPreset) {
        _selectedWeatherPeak.value = peak
        val cached = weatherCache[peak.id]
        if (cached != null) {
            _weatherState.value = MountainWeatherUiState.Success(cached)
        } else {
            refreshWeather(force = true)
        }
    }

    fun refreshWeather(force: Boolean = true) {
        val peak = _selectedWeatherPeak.value
        if (!force && weatherCache.containsKey(peak.id)) {
            _weatherState.value = MountainWeatherUiState.Success(weatherCache.getValue(peak.id))
            return
        }
        _weatherState.value = MountainWeatherUiState.Loading
        viewModelScope.launch {
            MountainWeatherClient.fetchForecast(peak)
                .onSuccess { data ->
                    weatherCache[peak.id] = data
                    if (_selectedWeatherPeak.value.id == peak.id) {
                        _weatherState.value = MountainWeatherUiState.Success(data)
                    }
                }
                .onFailure { err ->
                    if (_selectedWeatherPeak.value.id == peak.id) {
                        _weatherState.value = MountainWeatherUiState.Error(
                            err.message ?: "Unable to load live weather."
                        )
                    }
                }
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun consumeMessage() {
        _snackbarMessage.value = null
    }

    fun selectNavTrail(trailId: String) {
        _activeNavTrailId.value = trailId
    }

    fun login(email: String, password: String, rememberMe: Boolean) {
        viewModelScope.launch {
            _authError.value = null
            repo.login(email, password, rememberMe)
                .onSuccess { user ->
                    _sessionUserId.value = user.id
                    showMessage("Welcome back, ${user.fullName}!")
                }
                .onFailure { _authError.value = it.message ?: "Login failed." }
        }
    }

    fun register(fullName: String, email: String, password: String, confirm: String, avatarUri: String?) {
        viewModelScope.launch {
            _authError.value = null
            if (password != confirm) {
                _authError.value = "Passwords do not match."
                return@launch
            }
            repo.register(fullName, email, password, avatarUri)
                .onSuccess { user ->
                    _sessionUserId.value = user.id
                    showMessage("Account created! +50 Eco Points earned.")
                }
                .onFailure { _authError.value = it.message ?: "Registration failed." }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repo.logout()
            _sessionUserId.value = null
        }
    }

    fun updateProfile(
        fullName: String,
        fitnessLevel: String,
        emergencyContactName: String,
        emergencyContactPhone: String,
        avatarUri: String?
    ) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            repo.updateProfile(uid, fullName, fitnessLevel, emergencyContactName, emergencyContactPhone, avatarUri)
                .onSuccess { showMessage("Profile updated locally.") }
                .onFailure { showMessage(it.message ?: "Update failed.") }
        }
    }

    fun changePassword(current: String, next: String, confirm: String) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            if (next != confirm) {
                showMessage("New passwords do not match.")
                return@launch
            }
            repo.changePassword(uid, current, next)
                .onSuccess { showMessage("Password updated securely.") }
                .onFailure { showMessage(it.message ?: "Password change failed.") }
        }
    }

    fun toggleTrailFavorite(trail: TrailEntity) {
        viewModelScope.launch {
            repo.toggleTrailFavorite(trail.id, !trail.isFavorite)
            showMessage(if (!trail.isFavorite) "Saved ${trail.name} to favourites." else "Removed from favourites.")
        }
    }

    fun toggleTrailOffline(trail: TrailEntity) {
        viewModelScope.launch {
            repo.toggleTrailOffline(trail.id, !trail.isOfflineSaved)
            showMessage(
                if (!trail.isOfflineSaved) "${trail.name} saved offline (${trail.offlineSizeMb} MB demo pack)."
                else "Removed offline map for ${trail.name}."
            )
        }
    }

    fun completeHikingSession(
        trail: TrailEntity,
        distanceKm: Double,
        durationSeconds: Long,
        elevationGainM: Int,
        checkpoints: String,
        notes: String = "",
        onDone: (List<String>) -> Unit = {}
    ) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            val unlocked = repo.saveHikingSession(
                uid, trail, distanceKm, durationSeconds, elevationGainM, checkpoints, notes
            )
            onDone(unlocked)
            showMessage("Session saved! ${if (unlocked.isNotEmpty()) "Unlocked: ${unlocked.joinToString()}" else "+Eco Points earned."}")
        }
    }

    fun toggleGuideFavorite(guide: GuideEntity) {
        viewModelScope.launch {
            repo.toggleGuideFavorite(guide.id, !guide.isFavorite)
        }
    }

    fun bookGuide(guide: GuideEntity, trailName: String, dateMillis: Long, participants: Int, notes: String) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            repo.createBooking(uid, guide, trailName, dateMillis, participants, notes)
            showMessage("Booking request sent to ${guide.name} (demo listing).")
        }
    }

    fun updateBookingStatus(booking: BookingEntity, newStatus: String) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            repo.updateBookingStatus(uid, booking.id, booking.guideName, newStatus)
            showMessage("Booking marked as $newStatus.")
        }
    }

    fun triggerSos(lat: Double, lng: Double, label: String, message: String) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            repo.triggerSimulatedSos(uid, lat, lng, label, message)
            showMessage("SIMULATED SOS alert saved locally. No responders contacted.")
        }
    }

    fun toggleWearableConnection() {
        _wearableState.update { current ->
            val next = !current.connected
            current.copy(connected = next, gpsLocked = next, sosArmed = next)
        }
    }

    fun toggleSafetyChecklist(item: SafetyChecklistItem) {
        val uid = _sessionUserId.value ?: return
        val wasChecked = item.id in _checkedSafetyIds.value
        val updated = if (wasChecked) _checkedSafetyIds.value - item.id else _checkedSafetyIds.value + item.id
        _checkedSafetyIds.value = updated
        if (!wasChecked) {
            viewModelScope.launch {
                val badgeKey = if (updated.size >= StaticCatalogs.safetyChecklist.size) "eco_warrior" else null
                repo.awardEcoPoints(uid, item.ecoPoints, badgeKey)
                showMessage("+${item.ecoPoints} Eco Points for safety prep!")
            }
        }
    }

    private fun loadAllTrailChecklists(): Map<String, Set<String>> {
        val result = mutableMapOf<String, Set<String>>()
        checklistPrefs.all.forEach { (key, value) ->
            if (value is Set<*>) {
                result[key] = value.mapNotNull { it as? String }.toSet()
            }
        }
        return result
    }

    fun toggleTrailChecklistItem(trailId: String, item: String) {
        val current = _trailChecklists.value[trailId].orEmpty()
        val updated = if (item in current) current - item else current + item
        _trailChecklists.update { it + (trailId to updated) }
        checklistPrefs.edit().putStringSet(trailId, updated).apply()
    }

    fun clearArResult() {
        _arUiState.value = ArIdUiState.Idle
    }

    fun identifyNatureBitmap(bitmap: Bitmap) {
        _arUiState.value = ArIdUiState.Loading
        viewModelScope.launch {
            try {
                val res = TrekGuideAiClient.identifyNatureSubject(bitmap)
                _arUiState.value = ArIdUiState.Success(res)
            } catch (e: TimeoutCancellationException) {
                Log.e("TrekGuideVM", "Gemini flora ID timed out", e)
                _arUiState.value = ArIdUiState.Error("Identification timed out. Please check your connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TrekGuideVM", "Gemini flora ID failed", e)
                _arUiState.value = ArIdUiState.Error(e.localizedMessage ?: "Unable to analyze this image right now.")
            }
        }
    }

    fun identifyNatureUri(uri: Uri) {
        _arUiState.value = ArIdUiState.Loading
        viewModelScope.launch {
            try {
                val bitmap = withContext(Dispatchers.IO) {
                    decodeScaledBitmap(getApplication(), uri, 1024)
                } ?: throw IllegalStateException("Could not read image from gallery.")
                val res = TrekGuideAiClient.identifyNatureSubject(bitmap)
                _arUiState.value = ArIdUiState.Success(res)
            } catch (e: TimeoutCancellationException) {
                Log.e("TrekGuideVM", "Gemini gallery ID timed out", e)
                _arUiState.value = ArIdUiState.Error("Identification timed out. Please check your connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TrekGuideVM", "Gemini gallery ID failed", e)
                _arUiState.value = ArIdUiState.Error(e.localizedMessage ?: "Unable to analyze the selected photo.")
            }
        }
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri, maxEdge: Int): Bitmap? {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        var sample = 1
        while (boundsOpts.outWidth / sample > maxEdge * 2 || boundsOpts.outHeight / sample > maxEdge * 2) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)
        }
    }

    fun generateAiPlan(
        fitnessLevel: String,
        experience: String,
        preferredDifficulty: String,
        availableHours: Int,
        preferredState: String,
        preferredDistanceKm: Int,
        objective: String
    ) {
        val catalog = trails.value
        if (catalog.isEmpty()) {
            _plannerUiState.value = PlannerAiUiState.Error("Trail catalog is still loading. Please try again.")
            return
        }
        _plannerUiState.value = PlannerAiUiState.Loading
        viewModelScope.launch {
            try {
                val drafts = TrekGuideAiClient.planTreks(
                    trails = catalog,
                    fitnessLevel = fitnessLevel,
                    experience = experience,
                    preferredDifficulty = preferredDifficulty,
                    availableHours = availableHours,
                    preferredState = preferredState,
                    preferredDistanceKm = preferredDistanceKm,
                    objective = objective
                )
                val byId = catalog.associateBy { it.id }
                val recs = drafts.mapNotNull { draft ->
                    val trail = byId[draft.trailId] ?: return@mapNotNull null
                    val gear = if (draft.gearTips.isNotEmpty()) draft.gearTips
                    else trail.equipmentCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    AiTrailRecommendation(
                        trail = trail,
                        matchScore = draft.matchScore,
                        reason = draft.reason,
                        equipment = gear,
                        safetyAdvice = draft.safetyAdvice
                    )
                }
                if (recs.isEmpty()) {
                    _plannerUiState.value = PlannerAiUiState.Error("No matching trails were returned. Please try again.")
                } else {
                    _aiResults.value = recs
                    _plannerUiState.value = PlannerAiUiState.Success(recs)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("TrekGuideVM", "Gemini trek planner timed out", e)
                _plannerUiState.value = PlannerAiUiState.Error("Trek planning timed out. Please check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TrekGuideVM", "Gemini trek planner failed", e)
                _plannerUiState.value = PlannerAiUiState.Error(e.localizedMessage ?: "Gemini could not generate a trek plan right now.")
            }
        }
    }

    fun saveCurrentAiPlan(
        fitnessLevel: String,
        experience: String,
        preferredDifficulty: String,
        availableHours: Int,
        preferredState: String,
        preferredDistanceKm: Int,
        objective: String
    ) {
        val uid = _sessionUserId.value ?: return
        val results = _aiResults.value
        if (results.isEmpty()) return
        viewModelScope.launch {
            repo.savePlan(
                uid, fitnessLevel, experience, preferredDifficulty,
                availableHours, preferredState, preferredDistanceKm, objective, results
            )
            showMessage("Trek plan saved to your profile.")
        }
    }

    fun deleteSavedPlan(planId: Int) {
        viewModelScope.launch {
            repo.deletePlan(planId)
            showMessage("Saved plan removed.")
        }
    }

    fun createPost(
        trailName: String,
        content: String,
        distanceKm: Double?,
        elevationM: Int?,
        photoUri: String?,
        category: String
    ) {
        val author = currentUser.value?.fullName ?: return
        if (content.isBlank()) return
        viewModelScope.launch {
            repo.createPost(author, trailName, content, distanceKm, elevationM, photoUri, category)
            showMessage("Post shared with the TrekGuide community!")
        }
    }

    fun toggleLike(post: CommunityPostEntity) {
        viewModelScope.launch { repo.togglePostLike(post) }
    }

    fun observeComments(postId: Int): Flow<List<CommunityCommentEntity>> = repo.observeComments(postId)

    fun addComment(postId: Int, content: String) {
        val author = currentUser.value?.fullName ?: return
        if (content.isBlank()) return
        viewModelScope.launch { repo.addComment(postId, author, content) }
    }

    fun toggleJoinEvent(event: CommunityEventEntity) {
        viewModelScope.launch {
            repo.toggleJoinEvent(event)
            showMessage(if (!event.isJoined) "Joined ${event.title}!" else "Left ${event.title}.")
        }
    }

    fun switchSubscription(plan: SubscriptionPlanSpec) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            repo.switchSubscription(uid, plan)
            showMessage("Switched to ${plan.name}.")
        }
    }

    fun markNotificationRead(id: Int) {
        viewModelScope.launch { repo.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            repo.markAllNotificationsRead(uid)
            showMessage("All notifications marked as read.")
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { repo.prefs.setDarkMode(enabled) }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            repo.prefs.setLanguage(lang)
            showMessage("Language preference saved: $lang")
        }
    }

    fun setNotificationPref(key: String, enabled: Boolean) {
        viewModelScope.launch { repo.prefs.setNotificationPref(key, enabled) }
    }

    fun setShareLocation(enabled: Boolean) {
        viewModelScope.launch { repo.prefs.setShareLocation(enabled) }
    }

    fun setPublicProfile(enabled: Boolean) {
        viewModelScope.launch { repo.prefs.setPublicProfile(enabled) }
    }
}
