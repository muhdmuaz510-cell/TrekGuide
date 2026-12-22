package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val avatarUri: String? = null,
    val membershipPlan: String = "FREE", // FREE, PREMIUM, HIGH_END
    val ecoPoints: Int = 0,
    val fitnessLevel: String = "Intermediate",
    val emergencyContactName: String = "Aina Hakim",
    val emergencyContactPhone: String = "+60 12-345 6789",
    val memberSinceMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "trails")
data class TrailEntity(
    @PrimaryKey val id: String,
    val name: String,
    val state: String,
    val location: String,
    val difficulty: String, // Easy, Moderate, Difficult, Extreme
    val distanceKm: Double,
    val durationMinutes: Int,
    val elevationM: Int,
    val description: String,
    val equipmentCsv: String,
    val permitInfo: String,
    val safetyNotes: String,
    val bestPeriod: String,
    val artworkTheme: String, // kinabalu, broga, mossy, gasing, tabur, datuk, frim, angsi, penang, ledang
    val startLat: Double,
    val startLng: Double,
    val isFavorite: Boolean = false,
    val isOfflineSaved: Boolean = false,
    val offlineSizeMb: Double = 14.5,
    val rating: Double = 4.6,
    val isDemoUnverified: Boolean = true
)

@Entity(tableName = "hiking_sessions")
data class HikingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val trailId: String,
    val trailName: String,
    val dateMillis: Long,
    val distanceKm: Double,
    val durationSeconds: Long,
    val elevationGainM: Int,
    val avgSpeedKmh: Double,
    val difficulty: String,
    val checkpointsSummary: String,
    val notes: String = ""
)

@Entity(tableName = "guides")
data class GuideEntity(
    @PrimaryKey val id: String,
    val name: String,
    val certification: String,
    val experienceYears: Int,
    val specialization: String,
    val location: String,
    val languages: String,
    val rating: Double,
    val reviewCount: Int,
    val pricePerDayRm: Int,
    val phone: String,
    val email: String,
    val bio: String,
    val initials: String,
    val avatarTone: String, // forest, moss, earth, teal, amber, slate
    val isFavorite: Boolean = false
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val guideId: String,
    val guideName: String,
    val trailName: String,
    val trekDateMillis: Long,
    val participants: Int,
    val totalCostRm: Int,
    val status: String, // Pending, Confirmed, Completed, Cancelled
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "emergency_alerts")
data class EmergencyAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val latitude: Double,
    val longitude: Double,
    val locationLabel: String,
    val timestampMillis: Long,
    val status: String, // Simulated Sent, Resolved
    val message: String,
    val isSimulated: Boolean = true
)

@Entity(tableName = "community_posts")
data class CommunityPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val authorName: String,
    val authorInitials: String,
    val authorBadge: String,
    val trailName: String,
    val content: String,
    val distanceKm: Double? = null,
    val elevationM: Int? = null,
    val photoUri: String? = null,
    val category: String = "Trip Report",
    val likesCount: Int = 0,
    val isLikedByMe: Boolean = false,
    val commentsCount: Int = 0,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "community_comments")
data class CommunityCommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val postId: Int,
    val authorName: String,
    val content: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "community_events")
data class CommunityEventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val trailName: String,
    val dateLabel: String,
    val organizer: String,
    val difficulty: String,
    val slotsFilled: Int,
    val slotsTotal: Int,
    val isJoined: Boolean = false
)

@Entity(tableName = "saved_plans")
data class SavedPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val fitnessLevel: String,
    val experience: String,
    val preferredDifficulty: String,
    val availableHours: Int,
    val preferredState: String,
    val preferredDistanceKm: Int,
    val objective: String,
    val recommendedTrailIdsCsv: String,
    val summaryNote: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val title: String,
    val message: String,
    val category: String, // Reminder, Weather, Booking, Safety, Achievement, Subscription
    val timestampMillis: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "subscription_history")
data class SubscriptionHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val planName: String,
    val priceRm: Double,
    val status: String, // Active, Cancelled, Upgraded
    val actionLabel: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val renewalDateMillis: Long? = null
)

@Entity(
    tableName = "badge_progress",
    primaryKeys = ["userId", "badgeKey"]
)
data class BadgeProgressEntity(
    val userId: Int,
    val badgeKey: String,
    val isEarned: Boolean,
    val earnedAtMillis: Long? = null
)
