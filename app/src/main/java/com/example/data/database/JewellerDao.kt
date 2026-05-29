package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface JewellerDao {

    // --- Workflow 1: Social Media Post Queries ---
    @Query("SELECT * FROM marketing_posts ORDER BY timestamp DESC")
    fun getAllMarketingPosts(): Flow<List<MarketingPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketingPost(post: MarketingPost)

    @Query("DELETE FROM marketing_posts WHERE id = :id")
    suspend fun deleteMarketingPost(id: Int)

    @Query("DELETE FROM marketing_posts")
    suspend fun clearAllMarketingPosts()


    // --- Workflow 2: Catalog Items Queries ---
    @Query("SELECT * FROM catalog_items ORDER BY timestamp DESC")
    fun getAllCatalogItems(): Flow<List<CatalogItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCatalogItem(item: CatalogItem)

    @Query("DELETE FROM catalog_items WHERE id = :id")
    suspend fun deleteCatalogItem(id: Int)


    // --- Workflow 3: Notifications Queries ---
    @Query("SELECT * FROM notification_drafts ORDER BY timestamp DESC")
    fun getAllNotificationDrafts(): Flow<List<NotificationDraft>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotificationDraft(draft: NotificationDraft)

    @Query("DELETE FROM notification_drafts WHERE id = :id")
    suspend fun deleteNotificationDraft(id: Int)


    // --- Workflow 4: Customer Message Templates Queries ---
    @Query("SELECT * FROM customer_messages ORDER BY timestamp DESC")
    fun getAllCustomerMessages(): Flow<List<CustomerMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomerMessage(message: CustomerMessage)

    @Query("DELETE FROM customer_messages WHERE id = :id")
    suspend fun deleteCustomerMessage(id: Int)
}
