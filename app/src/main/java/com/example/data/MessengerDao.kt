package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileSynchronous(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfile)

    @Update
    suspend fun updateProfile(profile: UserProfile)
}

@Dao
interface ContactDao {
    @Query("SELECT * FROM contacts ORDER BY (CASE statusType WHEN 'offline' THEN 1 ELSE 0 END) ASC, name ASC")
    fun getAllContactsFlow(): Flow<List<Contact>>

    @Query("SELECT * FROM contacts WHERE id = :id LIMIT 1")
    suspend fun getContactById(id: Int): Contact?

    @Query("SELECT * FROM contacts WHERE id = :id LIMIT 1")
    fun getContactByIdFlow(id: Int): Flow<Contact?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: Contact): Long

    @Update
    suspend fun updateContact(contact: Contact)

    @Query("DELETE FROM contacts WHERE id = :id")
    suspend fun deleteContact(id: Int)

    @Query("UPDATE contacts SET isTyping = :isTyping WHERE id = :id")
    suspend fun setTypingState(id: Int, isTyping: Boolean)

    @Query("UPDATE contacts SET unreadCount = :count WHERE id = :id")
    suspend fun setUnreadCount(id: Int, count: Int)

    @Query("UPDATE contacts SET lastMessageTime = :timestamp WHERE id = :id")
    suspend fun updateLastMessageTime(id: Int, timestamp: Long)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages WHERE contactId = :contactId ORDER BY timestamp ASC")
    fun getMessagesForContact(contactId: Int): Flow<List<ChatMessage>>

    @Query("SELECT * FROM chat_messages WHERE contactId = :contactId ORDER BY timestamp ASC")
    suspend fun getMessagesForContactList(contactId: Int): List<ChatMessage>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage): Long

    @Query("DELETE FROM chat_messages WHERE contactId = :contactId")
    suspend fun clearMessagesForContact(contactId: Int)

    @Query("DELETE FROM chat_messages")
    suspend fun clearAllMessages()
}
