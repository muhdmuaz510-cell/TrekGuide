package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUser(id: Int): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): UserEntity?

    @Query("SELECT * FROM users ORDER BY ecoPoints DESC LIMIT 20")
    fun observeLeaderboard(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET ecoPoints = ecoPoints + :delta WHERE id = :userId")
    suspend fun addEcoPoints(userId: Int, delta: Int)

    @Query("UPDATE users SET membershipPlan = :plan WHERE id = :userId")
    suspend fun updatePlan(userId: Int, plan: String)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int
}

@Dao
interface TrailDao {
    @Query("SELECT * FROM trails ORDER BY rating DESC")
    fun observeAllTrails(): Flow<List<TrailEntity>>

    @Query("SELECT * FROM trails WHERE id = :trailId LIMIT 1")
    fun observeTrail(trailId: String): Flow<TrailEntity?>

    @Query("SELECT * FROM trails")
    suspend fun getAllTrailsOnce(): List<TrailEntity>

    @Query("SELECT COUNT(*) FROM trails")
    suspend fun countTrails(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrails(trails: List<TrailEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTrailsIfMissing(trails: List<TrailEntity>)

    @Query("UPDATE trails SET isFavorite = :favorite WHERE id = :trailId")
    suspend fun setFavorite(trailId: String, favorite: Boolean)

    @Query("UPDATE trails SET isOfflineSaved = :saved WHERE id = :trailId")
    suspend fun setOfflineSaved(trailId: String, saved: Boolean)
}

@Dao
interface HikingSessionDao {
    @Query("SELECT * FROM hiking_sessions WHERE userId = :userId ORDER BY dateMillis DESC")
    fun observeSessions(userId: Int): Flow<List<HikingSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: HikingSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<HikingSessionEntity>)

    @Query("SELECT COUNT(*) FROM hiking_sessions WHERE userId = :userId")
    suspend fun countSessionsForUser(userId: Int): Int
}

@Dao
interface GuideDao {
    @Query("SELECT * FROM guides ORDER BY rating DESC")
    fun observeGuides(): Flow<List<GuideEntity>>

    @Query("SELECT COUNT(*) FROM guides")
    suspend fun countGuides(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuides(guides: List<GuideEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGuidesIfMissing(guides: List<GuideEntity>)

    @Query("UPDATE guides SET isFavorite = :favorite WHERE id = :guideId")
    suspend fun setFavorite(guideId: String, favorite: Boolean)
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings WHERE userId = :userId ORDER BY trekDateMillis ASC")
    fun observeBookings(userId: Int): Flow<List<BookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookings(bookings: List<BookingEntity>)

    @Query("UPDATE bookings SET status = :status WHERE id = :bookingId")
    suspend fun updateStatus(bookingId: Int, status: String)
}

@Dao
interface EmergencyAlertDao {
    @Query("SELECT * FROM emergency_alerts WHERE userId = :userId ORDER BY timestampMillis DESC")
    fun observeAlerts(userId: Int): Flow<List<EmergencyAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: EmergencyAlertEntity): Long
}

@Dao
interface CommunityDao {
    @Query("SELECT * FROM community_posts ORDER BY timestampMillis DESC")
    fun observePosts(): Flow<List<CommunityPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: CommunityPostEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<CommunityPostEntity>)

    @Query("SELECT COUNT(*) FROM community_posts")
    suspend fun countPosts(): Int

    @Query("UPDATE community_posts SET isLikedByMe = :liked, likesCount = likesCount + :delta WHERE id = :postId")
    suspend fun toggleLike(postId: Int, liked: Boolean, delta: Int)

    @Query("SELECT * FROM community_comments WHERE postId = :postId ORDER BY timestampMillis ASC")
    fun observeComments(postId: Int): Flow<List<CommunityCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommunityCommentEntity)

    @Query("UPDATE community_posts SET commentsCount = commentsCount + 1 WHERE id = :postId")
    suspend fun incrementComments(postId: Int)

    @Query("SELECT * FROM community_events ORDER BY slotsFilled DESC")
    fun observeEvents(): Flow<List<CommunityEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<CommunityEventEntity>)

    @Query("UPDATE community_events SET isJoined = :joined, slotsFilled = slotsFilled + :delta WHERE id = :eventId")
    suspend fun toggleJoinEvent(eventId: String, joined: Boolean, delta: Int)
}

@Dao
interface SavedPlanDao {
    @Query("SELECT * FROM saved_plans WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observePlans(userId: Int): Flow<List<SavedPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: SavedPlanEntity): Long

    @Query("DELETE FROM saved_plans WHERE id = :planId")
    suspend fun deletePlan(planId: Int)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY timestampMillis DESC")
    fun observeNotifications(userId: Int): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: Int)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllRead(userId: Int)
}

@Dao
interface SubscriptionDao {
    @Query("SELECT * FROM subscription_history WHERE userId = :userId ORDER BY timestampMillis DESC")
    fun observeHistory(userId: Int): Flow<List<SubscriptionHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(record: SubscriptionHistoryEntity)
}

@Dao
interface BadgeDao {
    @Query("SELECT * FROM badge_progress WHERE userId = :userId")
    fun observeBadges(userId: Int): Flow<List<BadgeProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBadge(badge: BadgeProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBadges(badges: List<BadgeProgressEntity>)
}
