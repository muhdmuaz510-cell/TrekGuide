package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        TrailEntity::class,
        HikingSessionEntity::class,
        GuideEntity::class,
        BookingEntity::class,
        EmergencyAlertEntity::class,
        CommunityPostEntity::class,
        CommunityCommentEntity::class,
        CommunityEventEntity::class,
        SavedPlanEntity::class,
        NotificationEntity::class,
        SubscriptionHistoryEntity::class,
        BadgeProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TrekGuideDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun trailDao(): TrailDao
    abstract fun hikingSessionDao(): HikingSessionDao
    abstract fun guideDao(): GuideDao
    abstract fun bookingDao(): BookingDao
    abstract fun emergencyAlertDao(): EmergencyAlertDao
    abstract fun communityDao(): CommunityDao
    abstract fun savedPlanDao(): SavedPlanDao
    abstract fun notificationDao(): NotificationDao
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun badgeDao(): BadgeDao

    companion object {
        @Volatile
        private var instance: TrekGuideDatabase? = null

        fun getInstance(context: Context): TrekGuideDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TrekGuideDatabase::class.java,
                    "trekguide_local.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
