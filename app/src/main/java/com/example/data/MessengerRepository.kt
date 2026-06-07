package com.example.data

import kotlinx.coroutines.flow.Flow

class MessengerRepository(private val db: AppDatabase) {
    val userProfile: Flow<UserProfile?> = db.userProfileDao().getUserProfile()
    val allContacts: Flow<List<Contact>> = db.contactDao().getAllContactsFlow()

    fun getContactFlow(contactId: Int): Flow<Contact?> {
        return db.contactDao().getContactByIdFlow(contactId)
    }

    suspend fun getContact(contactId: Int): Contact? {
        return db.contactDao().getContactById(contactId)
    }

    suspend fun updateProfile(profile: UserProfile) {
        db.userProfileDao().updateProfile(profile)
    }

    suspend fun insertProfile(profile: UserProfile) {
        db.userProfileDao().insertOrUpdateProfile(profile)
    }

    suspend fun insertContact(contact: Contact): Int {
        return db.contactDao().insertContact(contact).toInt()
    }

    suspend fun updateContact(contact: Contact) {
        db.contactDao().updateContact(contact)
    }

    suspend fun deleteContact(id: Int) {
        db.contactDao().deleteContact(id)
    }

    suspend fun setTypingState(id: Int, isTyping: Boolean) {
        db.contactDao().setTypingState(id, isTyping)
    }

    suspend fun setUnreadCount(id: Int, count: Int) {
        db.contactDao().setUnreadCount(id, count)
    }

    fun getMessagesForContact(contactId: Int): Flow<List<ChatMessage>> {
        return db.chatMessageDao().getMessagesForContact(contactId)
    }

    suspend fun insertMessage(message: ChatMessage): Long {
        // Also update contact's last message timestamp
        db.contactDao().updateLastMessageTime(message.contactId, message.timestamp)
        return db.chatMessageDao().insertMessage(message)
    }

    suspend fun clearMessagesForContact(contactId: Int) {
        db.chatMessageDao().clearMessagesForContact(contactId)
    }
}
