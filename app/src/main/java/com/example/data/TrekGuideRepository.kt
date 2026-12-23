package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit
import kotlin.math.abs

class TrekGuideRepository(
    private val db: TrekGuideDatabase,
    val prefs: SessionPreferences
) {
    val preferencesFlow: Flow<AppPreferences> = prefs.preferencesFlow
    val allTrails: Flow<List<TrailEntity>> = db.trailDao().observeAllTrails()
    val allGuides: Flow<List<GuideEntity>> = db.guideDao().observeGuides()
    val communityPosts: Flow<List<CommunityPostEntity>> = db.communityDao().observePosts()
    val communityEvents: Flow<List<CommunityEventEntity>> = db.communityDao().observeEvents()
    val leaderboard: Flow<List<UserEntity>> = db.userDao().observeLeaderboard()

    suspend fun initialize(): Int {
        return DatabaseSeeder.seedIfEmpty(db)
    }

    fun observeUser(userId: Int): Flow<UserEntity?> = db.userDao().observeUser(userId)
    fun observeTrail(trailId: String): Flow<TrailEntity?> = db.trailDao().observeTrail(trailId)
    fun observeSessions(userId: Int): Flow<List<HikingSessionEntity>> = db.hikingSessionDao().observeSessions(userId)
    fun observeBookings(userId: Int): Flow<List<BookingEntity>> = db.bookingDao().observeBookings(userId)
    fun observeAlerts(userId: Int): Flow<List<EmergencyAlertEntity>> = db.emergencyAlertDao().observeAlerts(userId)
    fun observePlans(userId: Int): Flow<List<SavedPlanEntity>> = db.savedPlanDao().observePlans(userId)
    fun observeNotifications(userId: Int): Flow<List<NotificationEntity>> = db.notificationDao().observeNotifications(userId)
    fun observeSubscriptionHistory(userId: Int): Flow<List<SubscriptionHistoryEntity>> = db.subscriptionDao().observeHistory(userId)
    fun observeBadges(userId: Int): Flow<List<BadgeProgressEntity>> = db.badgeDao().observeBadges(userId)
    fun observeComments(postId: Int): Flow<List<CommunityCommentEntity>> = db.communityDao().observeComments(postId)

    // --- Authentication ---
    suspend fun login(email: String, password: String, rememberMe: Boolean): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        val user = db.userDao().getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No account found with that email."))
        if (!PasswordHasher.verify(password, user.passwordSalt, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        prefs.setActiveSession(user.id, rememberMe)
        return Result.success(user)
    }

    suspend fun register(
        fullName: String,
        email: String,
        password: String,
        avatarUri: String?
    ): Result<UserEntity> {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Please enter your full name."))
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        if (db.userDao().getUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalArgumentException("An account with this email already exists."))
        }
        val salt = PasswordHasher.generateSalt()
        val newUser = UserEntity(
            fullName = cleanName,
            email = cleanEmail,
            passwordHash = PasswordHasher.hashPassword(password, salt),
            passwordSalt = salt,
            avatarUri = avatarUri,
            membershipPlan = "FREE",
            ecoPoints = 50,
            fitnessLevel = "Beginner"
        )
        val newId = db.userDao().insertUser(newUser).toInt()
        db.badgeDao().upsertBadges(
            StaticCatalogs.badges.map { BadgeProgressEntity(newId, it.key, false, null) }
        )
        db.notificationDao().insertNotification(
            NotificationEntity(
                userId = newId,
                title = "Welcome to TrekGuide!",
                message = "You earned +50 starter Eco Points. Explore Malaysian trails and stay safe out there.",
                category = "Achievement"
            )
        )
        db.subscriptionDao().insertHistory(
            SubscriptionHistoryEntity(
                userId = newId,
                planName = "Free Explorer",
                priceRm = 0.0,
                status = "Active",
                actionLabel = "Starter account created"
            )
        )
        prefs.setActiveSession(newId, true)
        return Result.success(newUser.copy(id = newId))
    }

    suspend fun logout() {
        prefs.setActiveSession(null, true)
    }

    suspend fun updateProfile(
        userId: Int,
        fullName: String,
        fitnessLevel: String,
        emergencyContactName: String,
        emergencyContactPhone: String,
        avatarUri: String?
    ): Result<Unit> {
        val current = db.userDao().getUserById(userId)
            ?: return Result.failure(IllegalStateException("User not found"))
        db.userDao().updateUser(
            current.copy(
                fullName = fullName.trim().ifBlank { current.fullName },
                fitnessLevel = fitnessLevel,
                emergencyContactName = emergencyContactName.trim(),
                emergencyContactPhone = emergencyContactPhone.trim(),
                avatarUri = avatarUri ?: current.avatarUri
            )
        )
        return Result.success(Unit)
    }

    suspend fun changePassword(userId: Int, currentPassword: String, newPassword: String): Result<Unit> {
        val current = db.userDao().getUserById(userId)
            ?: return Result.failure(IllegalStateException("User not found"))
        if (!PasswordHasher.verify(currentPassword, current.passwordSalt, current.passwordHash)) {
            return Result.failure(IllegalArgumentException("Current password is incorrect."))
        }
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        }
        val newSalt = PasswordHasher.generateSalt()
        db.userDao().updateUser(
            current.copy(
                passwordSalt = newSalt,
                passwordHash = PasswordHasher.hashPassword(newPassword, newSalt)
            )
        )
        return Result.success(Unit)
    }

    // --- Trails ---
    suspend fun toggleTrailFavorite(trailId: String, favorite: Boolean) {
        db.trailDao().setFavorite(trailId, favorite)
    }

    suspend fun toggleTrailOffline(trailId: String, saved: Boolean) {
        db.trailDao().setOfflineSaved(trailId, saved)
    }

    // --- Hiking Sessions & Auto Gamification ---
    suspend fun saveHikingSession(
        userId: Int,
        trail: TrailEntity,
        distanceKm: Double,
        durationSeconds: Long,
        elevationGainM: Int,
        checkpointsSummary: String,
        notes: String = ""
    ): List<String> {
        val hours = (durationSeconds / 3600.0).coerceAtLeast(1.0 / 60.0)
        val avgSpeed = (distanceKm / hours).coerceIn(0.4, 15.0)
        val session = HikingSessionEntity(
            userId = userId,
            trailId = trail.id,
            trailName = trail.name,
            dateMillis = System.currentTimeMillis(),
            distanceKm = distanceKm,
            durationSeconds = durationSeconds,
            elevationGainM = elevationGainM,
            avgSpeedKmh = (avgSpeed * 10.0).toInt() / 10.0,
            difficulty = trail.difficulty,
            checkpointsSummary = checkpointsSummary,
            notes = notes
        )
        db.hikingSessionDao().insertSession(session)

        val earnedPts = (distanceKm * 25 + elevationGainM * 0.25).toInt().coerceAtLeast(40)
        db.userDao().addEcoPoints(userId, earnedPts)

        val unlocked = mutableListOf<String>()
        val sessions = db.hikingSessionDao().observeSessions(userId).first()
        val badges = db.badgeDao().observeBadges(userId).first().associateBy { it.badgeKey }
        val totalDist = sessions.sumOf { it.distanceKm }
        val uniqueTrails = sessions.map { it.trailId }.toSet().size
        val maxElev = sessions.maxOfOrNull { it.elevationGainM } ?: 0

        suspend fun tryUnlock(key: String, title: String, pts: Int) {
            if (badges[key]?.isEarned != true) {
                db.badgeDao().upsertBadge(BadgeProgressEntity(userId, key, true, System.currentTimeMillis()))
                db.userDao().addEcoPoints(userId, pts)
                db.notificationDao().insertNotification(
                    NotificationEntity(
                        userId = userId,
                        title = "Badge Unlocked: $title!",
                        message = "You earned +$pts Eco Points on ${trail.name}.",
                        category = "Achievement"
                    )
                )
                unlocked.add(title)
            }
        }

        if (sessions.isNotEmpty()) tryUnlock("first_adventure", "First Adventure", 100)
        if (uniqueTrails >= 3) tryUnlock("trail_explorer", "Trail Explorer", 200)
        if (maxElev >= 1000 || trail.elevationM >= 1000) tryUnlock("mountain_conqueror", "Mountain Conqueror", 350)
        if (sessions.size >= 10) tryUnlock("ten_hikes", "10 Hikes Completed", 400)
        if (totalDist >= 50.0) tryUnlock("fifty_km", "50 KM Explorer", 350)

        return unlocked
    }

    suspend fun awardEcoPoints(userId: Int, delta: Int, badgeKey: String? = null) {
        db.userDao().addEcoPoints(userId, delta)
        if (badgeKey != null) {
            db.badgeDao().upsertBadge(
                BadgeProgressEntity(userId, badgeKey, true, System.currentTimeMillis())
            )
        }
    }

    // --- Guides & Bookings ---
    suspend fun toggleGuideFavorite(guideId: String, favorite: Boolean) {
        db.guideDao().setFavorite(guideId, favorite)
    }

    suspend fun createBooking(
        userId: Int,
        guide: GuideEntity,
        trailName: String,
        dateMillis: Long,
        participants: Int,
        notes: String
    ) {
        val totalCost = guide.pricePerDayRm * participants
        db.bookingDao().insertBooking(
            BookingEntity(
                userId = userId,
                guideId = guide.id,
                guideName = guide.name,
                trailName = trailName,
                trekDateMillis = dateMillis,
                participants = participants,
                totalCostRm = totalCost,
                status = "Pending",
                notes = notes
            )
        )
        db.notificationDao().insertNotification(
            NotificationEntity(
                userId = userId,
                title = "Booking Requested: ${guide.name}",
                message = "Request sent for $trailName ($participants hikers, RM$totalCost). Demo listing.",
                category = "Booking"
            )
        )
    }

    suspend fun updateBookingStatus(userId: Int, bookingId: Int, guideName: String, newStatus: String) {
        db.bookingDao().updateStatus(bookingId, newStatus)
        db.notificationDao().insertNotification(
            NotificationEntity(
                userId = userId,
                title = "Booking $newStatus",
                message = "Your guide booking with $guideName is now marked as $newStatus.",
                category = "Booking"
            )
        )
    }

    // --- Safety Alerts ---
    suspend fun triggerSimulatedSos(
        userId: Int,
        latitude: Double,
        longitude: Double,
        locationLabel: String,
        message: String
    ): EmergencyAlertEntity {
        val alert = EmergencyAlertEntity(
            userId = userId,
            latitude = latitude,
            longitude = longitude,
            locationLabel = locationLabel,
            timestampMillis = System.currentTimeMillis(),
            status = "Simulated Sent",
            message = message,
            isSimulated = true
        )
        val id = db.emergencyAlertDao().insertAlert(alert).toInt()
        db.notificationDao().insertNotification(
            NotificationEntity(
                userId = userId,
                title = "SIMULATED SOS Alert Logged",
                message = "Saved GPS %.4f, %.4f locally. No real responders were contacted.".format(latitude, longitude),
                category = "Safety"
            )
        )
        return alert.copy(id = id)
    }

    // --- Community ---
    suspend fun createPost(
        authorName: String,
        trailName: String,
        content: String,
        distanceKm: Double?,
        elevationM: Int?,
        photoUri: String?,
        category: String
    ) {
        val initials = authorName.trim().split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
        db.communityDao().insertPost(
            CommunityPostEntity(
                authorName = authorName,
                authorInitials = initials.ifEmpty { "TG" },
                authorBadge = "Trail Adventurer",
                trailName = trailName,
                content = content.trim(),
                distanceKm = distanceKm,
                elevationM = elevationM,
                photoUri = photoUri,
                category = category
            )
        )
    }

    suspend fun togglePostLike(post: CommunityPostEntity) {
        val newLiked = !post.isLikedByMe
        db.communityDao().toggleLike(post.id, newLiked, if (newLiked) 1 else -1)
    }

    suspend fun addComment(postId: Int, authorName: String, content: String) {
        db.communityDao().insertComment(
            CommunityCommentEntity(postId = postId, authorName = authorName, content = content.trim())
        )
        db.communityDao().incrementComments(postId)
    }

    suspend fun toggleJoinEvent(event: CommunityEventEntity) {
        val join = !event.isJoined
        db.communityDao().toggleJoinEvent(event.id, join, if (join) 1 else -1)
    }

    // --- Subscriptions (Simulated) ---
    suspend fun switchSubscription(userId: Int, plan: SubscriptionPlanSpec) {
        val now = System.currentTimeMillis()
        val renew = if (plan.key == "FREE") null else now + TimeUnit.DAYS.toMillis(30)
        val status = if (plan.key == "FREE") "Cancelled" else "Active"
        val action = if (plan.key == "FREE") "Returned to Free Explorer (Simulated)" else "Activated ${plan.name} (Simulated)"
        db.userDao().updatePlan(userId, plan.key)
        db.subscriptionDao().insertHistory(
            SubscriptionHistoryEntity(
                userId = userId,
                planName = plan.name,
                priceRm = plan.priceMonthlyRm,
                status = status,
                actionLabel = action,
                timestampMillis = now,
                renewalDateMillis = renew
            )
        )
        db.notificationDao().insertNotification(
            NotificationEntity(
                userId = userId,
                title = "Subscription Updated: ${plan.name}",
                message = "Simulated plan switch complete. No real payment was processed.",
                category = "Subscription"
            )
        )
    }

    // --- Notifications ---
    suspend fun markNotificationRead(id: Int) = db.notificationDao().markRead(id)
    suspend fun markAllNotificationsRead(userId: Int) = db.notificationDao().markAllRead(userId)

    // --- Rule-Based AI Trek Planner Engine ---
    suspend fun generateRecommendations(
        fitnessLevel: String,
        experience: String,
        preferredDifficulty: String,
        availableHours: Int,
        preferredState: String,
        preferredDistanceKm: Int,
        objective: String
    ): List<AiTrailRecommendation> {
        val trails = db.trailDao().getAllTrailsOnce()
        val maxMinutes = availableHours * 60
        return trails.map { trail ->
            var score = 50
            val reasons = mutableListOf<String>()

            // Difficulty match
            val targetDiff = when {
                preferredDifficulty != "All" -> preferredDifficulty
                fitnessLevel == "Beginner" || experience == "First-time hiker" -> "Easy"
                fitnessLevel == "Intermediate" -> "Moderate"
                else -> "Difficult"
            }
            if (trail.difficulty.equals(targetDiff, ignoreCase = true)) {
                score += 22
                reasons += "matches your $targetDiff difficulty comfort"
            } else if (
                (targetDiff == "Moderate" && trail.difficulty == "Easy") ||
                (targetDiff == "Difficult" && trail.difficulty == "Moderate") ||
                (targetDiff == "Extreme" && trail.difficulty == "Difficult")
            ) {
                score += 10
                reasons += "offers a safe step-up challenge"
            } else {
                score -= 12
            }

            // Duration match
            if (trail.durationMinutes <= maxMinutes) {
                score += 16
                reasons += "fits inside your ${availableHours}h window"
            } else if (trail.durationMinutes <= maxMinutes + 60) {
                score += 4
            } else {
                score -= 18
            }

            // State / Country match
            val trailCountry = StaticCatalogs.countryForState(trail.state)
            if (preferredState != "All States" && preferredState != "All Regions" &&
                (trail.state.equals(preferredState, ignoreCase = true) || trailCountry.equals(preferredState, ignoreCase = true))
            ) {
                score += 14
                reasons += "located in $preferredState"
            }

            // Distance match
            val distDelta = abs(trail.distanceKm - preferredDistanceKm)
            if (distDelta <= 2.5) {
                score += 10
                reasons += "near your ${preferredDistanceKm} km goal"
            } else if (distDelta <= 5.0) {
                score += 3
            }

            // Objective bonus
            when (objective) {
                "Sunrise Views" -> if (trail.id in listOf("bukit_broga", "mount_kinabalu", "gunung_datuk", "mount_bromo", "mount_pulag", "mount_rinjani", "kawah_ijen")) {
                    score += 10
                    reasons += "famous for sunrise vistas"
                }
                "Nature & Eco" -> if (trail.id in listOf("cameron_mossy", "frim_kepong", "penang_hill", "doi_inthanon", "macritchie_treetop", "bukit_timah", "langbiang")) {
                    score += 10
                    reasons += "rich rainforest biodiversity"
                }
                "Fitness Climb" -> if (trail.id in listOf("gunung_angsi", "gunung_datuk", "bukit_gasing", "gunung_ledang")) {
                    score += 10
                    reasons += "great vertical training gain"
                }
                "Summit Challenge" -> if (trail.elevationM >= 800) {
                    score += 10
                    reasons += "rewarding ${trail.elevationM}m summit"
                }
            }

            val finalScore = score.coerceIn(35, 99)
            val reasonText = if (reasons.isEmpty()) {
                "Popular Malaysian trail offering balanced scenery and accessible routing."
            } else {
                "Recommended because it ${reasons.take(3).joinToString(", ")}."
            }
            AiTrailRecommendation(
                trail = trail,
                matchScore = finalScore,
                reason = reasonText,
                equipment = trail.equipmentCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                safetyAdvice = trail.safetyNotes
            )
        }.sortedByDescending { it.matchScore }.take(3)
    }

    suspend fun savePlan(
        userId: Int,
        fitnessLevel: String,
        experience: String,
        preferredDifficulty: String,
        availableHours: Int,
        preferredState: String,
        preferredDistanceKm: Int,
        objective: String,
        recommendations: List<AiTrailRecommendation>
    ) {
        val summary = recommendations.joinToString(" • ") { "${it.trail.name} (${it.matchScore}%)" }
        db.savedPlanDao().insertPlan(
            SavedPlanEntity(
                userId = userId,
                fitnessLevel = fitnessLevel,
                experience = experience,
                preferredDifficulty = preferredDifficulty,
                availableHours = availableHours,
                preferredState = preferredState,
                preferredDistanceKm = preferredDistanceKm,
                objective = objective,
                recommendedTrailIdsCsv = recommendations.joinToString(",") { it.trail.id },
                summaryNote = summary
            )
        )
    }

    suspend fun deletePlan(planId: Int) = db.savedPlanDao().deletePlan(planId)

    // Simulated AR Recognition
    fun simulateArMatch(selectedCategory: String, seed: Int): NatureEntry {
        val pool = if (selectedCategory == "All") {
            StaticCatalogs.arNatureCatalog
        } else {
            StaticCatalogs.arNatureCatalog.filter { it.category == selectedCategory }
                .ifEmpty { StaticCatalogs.arNatureCatalog }
        }
        return pool[abs(seed) % pool.size]
    }
}
