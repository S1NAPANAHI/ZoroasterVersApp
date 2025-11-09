package com.example.zoroastervers.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
    val email: String,
    val displayName: String?,
    val subscriptionTier: String = "free",
    val subscriptionStatus: String = "inactive",
    val subscriptionEndDate: Long? = null,
    val avatarUrl: String? = null,
    val lastSyncAt: Long = 0
)