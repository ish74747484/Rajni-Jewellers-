package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "marketing_posts")
data class MarketingPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val themePrompt: String,
    val adNumber: Int,
    val bucket: String,
    val visualDescription: String,
    val adCopyText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "catalog_items")
data class CatalogItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val rawDetails: String,
    val premiumDescription: String,
    val technicalSpecsMarkdown: String,
    val companionSuggestions: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notification_drafts")
data class NotificationDraft(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val topicPrompt: String,
    val liveRateAlert: String,
    val savingScheme: String,
    val vipInvitation: String,
    val liveRateBanner: String = "",
    val savingSchemeBanner: String = "",
    val vipInvitationBanner: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "customer_messages")
data class CustomerMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientContext: String,
    val festivalGreeting: String,
    val showroomInvitation: String,
    val orderLoyaltyUpdate: String,
    val timestamp: Long = System.currentTimeMillis()
)
