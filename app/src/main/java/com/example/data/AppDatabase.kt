package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [UserProfile::class, Contact::class, ChatMessage::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun contactDao(): ContactDao
    abstract fun chatMessageDao(): ChatMessageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "messenger_database"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database)
                }
            }
        }

        suspend fun populateDatabase(db: AppDatabase) {
            val userProfileDao = db.userProfileDao()
            val contactDao = db.contactDao()
            val chatMessageDao = db.chatMessageDao()

            // 1. User profile
            val myProfile = UserProfile(
                id = 1,
                name = "Tú mismo",
                statusMessage = "¡Hola a todos! 😊",
                statusType = "available",
                avatarIndex = 0
            )
            userProfileDao.insertOrUpdateProfile(myProfile)

            // 2. Clear table and seed contacts
            val contacts = listOf(
                Contact(
                    name = "María García",
                    email = "maria.garcia@hotmail.com",
                    statusMessage = "En el trabajo 💼",
                    statusType = "available",
                    groupName = "Favoritos",
                    avatarIndex = 1,
                    lastMessageTime = System.currentTimeMillis() - 7200000
                ),
                Contact(
                    name = "Carlos Rodríguez",
                    email = "carlitos_rod@live.com",
                    statusMessage = "Comiendo 🍕",
                    statusType = "away",
                    groupName = "Favoritos",
                    avatarIndex = 2,
                    lastMessageTime = System.currentTimeMillis() - 3600000
                ),
                Contact(
                    name = "Ana López",
                    email = "ana_linda99@msn.com",
                    statusMessage = "Escuchando música 🎵",
                    statusType = "available",
                    groupName = "Amigos",
                    avatarIndex = 3,
                    lastMessageTime = System.currentTimeMillis() - 600000
                ),
                Contact(
                    name = "Pablo Martínez",
                    email = "pablito_m@live.com",
                    statusMessage = "Jugando CS 1.6 - Ocupado",
                    statusType = "busy",
                    groupName = "Amigos",
                    avatarIndex = 4,
                    lastMessageTime = System.currentTimeMillis() - 300000
                ),
                Contact(
                    name = "Jefe 😅",
                    email = "jefazo_pro@empresa.com",
                    statusMessage = "Trabajando duro (miento) xd",
                    statusType = "available",
                    groupName = "Trabajo",
                    avatarIndex = 5,
                    lastMessageTime = System.currentTimeMillis() - 10000000
                ),
                Contact(
                    name = "Compañero 1",
                    email = "compu_dev@empresa.com",
                    statusMessage = "offline",
                    statusType = "offline",
                    groupName = "Trabajo",
                    avatarIndex = 6,
                    lastMessageTime = 0
                ),
                Contact(
                    name = "Laura Sánchez",
                    email = "laurita_sanchez@msn.com",
                    statusMessage = "offline",
                    statusType = "offline",
                    groupName = "Amigos",
                    avatarIndex = 7,
                    lastMessageTime = 0
                ),
                Contact(
                    name = "Diego Torres",
                    email = "diego_rock@live.com",
                    statusMessage = "offline",
                    statusType = "offline",
                    groupName = "Amigos",
                    avatarIndex = 8,
                    lastMessageTime = 0
                )
            )

            // Insert contacts and seed chat messages
            contacts.forEach { contact ->
                val contactId = contactDao.insertContact(contact).toInt()
                seedMessagesForContact(contactId, contact.name, chatMessageDao)
            }
        }

        private suspend fun seedMessagesForContact(contactId: Int, name: String, messageDao: ChatMessageDao) {
            when (name) {
                "María García" -> {
                    messageDao.insertMessage(ChatMessage(
                        contactId = contactId,
                        senderName = "María García",
                        isMe = false,
                        content = "¡Hola! ¿Viste los diseños nuevos?",
                        timestamp = System.currentTimeMillis() - 7300000
                    ))
                    messageDao.insertMessage(ChatMessage(
                        contactId = contactId,
                        senderName = "Tú",
                        isMe = true,
                        content = "Hola María, ¡sí! Me encantan, están geniales, muy Metro xd",
                        timestamp = System.currentTimeMillis() - 7250000
                    ))
                    messageDao.insertMessage(ChatMessage(
                        contactId = contactId,
                        senderName = "María García",
                        isMe = false,
                        content = "Síii, ¡todo super plano y limpio! Bueno te dejo, sigo en mi reunión 💼",
                        timestamp = System.currentTimeMillis() - 7200000
                    ))
                }
                "Ana López" -> {
                    messageDao.insertMessage(ChatMessage(
                        contactId = contactId,
                        senderName = "Ana López",
                        isMe = false,
                        content = "Holaaa! ¿Tienes cargadas las canciones de Linkin Park nuevas? dnd las bajaste? :P",
                        timestamp = System.currentTimeMillis() - 1200000
                    ))
                    messageDao.insertMessage(ChatMessage(
                        contactId = contactId,
                        senderName = "Tú",
                        isMe = true,
                        content = "Ey!! Sii, las bajé de Ares, pásame tu correo y te las paso por msn!",
                        timestamp = System.currentTimeMillis() - 900000
                    ))
                    messageDao.insertMessage(ChatMessage(
                        contactId = contactId,
                        senderName = "Ana López",
                        isMe = false,
                        content = "Sipi, es ana_linda99@msn.com, pásamelas cuando tengas un rato! jaja",
                        timestamp = System.currentTimeMillis() - 600000
                    ))
                }
            }
        }
    }
}
