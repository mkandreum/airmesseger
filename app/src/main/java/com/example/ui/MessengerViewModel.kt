package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Vibrator
import android.os.VibrationEffect
import android.os.Build
import android.util.Log
import androidx.annotation.Keep
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class MessengerViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = MessengerRepository(database)

    // User settings and UI state
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allContacts: StateFlow<List<Contact>> = repository.allContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI filters and configurations
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTab = MutableStateFlow(0) // 0: Contacts, 1: Chats, 2: Feed/Novedades
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _windowMode = MutableStateFlow("mobile") // mobile / desktop
    val windowMode: StateFlow<String> = _windowMode.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _activeContactId = MutableStateFlow<Int?>(null)
    val activeContactId: StateFlow<Int?> = _activeContactId.asStateFlow()

    val activeContact: StateFlow<Contact?> = _activeContactId
        .flatMapLatest { id ->
            if (id != null) repository.getContactFlow(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeConversation: StateFlow<List<ChatMessage>> = _activeContactId
        .flatMapLatest { id ->
            if (id != null) repository.getMessagesForContact(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Visual shake trigger counter for Nudges
    private val _shakeTrigger = MutableStateFlow(0)
    val shakeTrigger: StateFlow<Int> = _shakeTrigger.asStateFlow()

    // Sliding bottom MSN-style notification popup
    private val _toastNotification = MutableStateFlow<WlmNotification?>(null)
    val toastNotification: StateFlow<WlmNotification?> = _toastNotification.asStateFlow()

    // Font formatting states for current input
    val textFontName = MutableStateFlow("Segoe UI")
    val textFontColor = MutableStateFlow("#1A1A1A")
    val textIsBold = MutableStateFlow(false)
    val textIsItalic = MutableStateFlow(false)
    val textIsUnderline = MutableStateFlow(false)

    // Window position coordinates for the Desktop Drag & Drop Simulation
    val desktopWindowPositions = mutableStateMapOf<String, Pair<Float, Float>>()
    val desktopWindowMaximized = mutableStateMapOf<String, Boolean>()

    // Simple OkHttp client for direct REST calls to Gemini with adequate timeout
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    init {
        // Position initial windows for desktop simulator
        desktopWindowPositions["contacts"] = Pair(60f, 100f)
        desktopWindowPositions["chat"] = Pair(380f, 120f)
        desktopWindowPositions["news"] = Pair(150f, 150f)
        
        desktopWindowMaximized["contacts"] = false
        desktopWindowMaximized["chat"] = false
        desktopWindowMaximized["news"] = false

        viewModelScope.launch {
            // Give audio synth a brief second to settle, then play the lovely retro login sound
            delay(1000)
            AudioSynth.playLoginSwirl()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedTab(tab: Int) {
        _selectedTab.value = tab
    }

    fun setWindowMode(mode: String) {
        _windowMode.value = mode
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun setActiveContact(contactId: Int?) {
        _activeContactId.value = contactId
        if (contactId != null) {
            viewModelScope.launch {
                repository.setUnreadCount(contactId, 0)
            }
        }
    }

    fun updateProfile(name: String, statusMessage: String, statusType: String, avatarIndex: Int) {
        viewModelScope.launch {
            val current = repository.userProfile.first()
            val updated = UserProfile(
                id = 1,
                name = name.ifBlank { "Tú" },
                statusMessage = statusMessage,
                statusType = statusType,
                avatarIndex = avatarIndex
            )
            if (current == null) {
                repository.insertProfile(updated)
            } else {
                repository.updateProfile(updated)
            }
            // Synthesize short log status update beep sound
            AudioSynth.playMsnOnline(getApplication())
        }
    }

    fun addContact(name: String, email: String, statusMessage: String, groupName: String, avatarIndex: Int) {
        viewModelScope.launch {
            val newContact = Contact(
                name = name,
                email = email,
                statusMessage = statusMessage,
                statusType = "available",
                groupName = groupName,
                avatarIndex = avatarIndex,
                lastMessageTime = System.currentTimeMillis()
            )
            repository.insertContact(newContact)
            // Beep sounds
            AudioSynth.playMsnOnline(getApplication())
        }
    }

    fun deleteContact(id: Int) {
        viewModelScope.launch {
            repository.deleteContact(id)
            if (_activeContactId.value == id) {
                _activeContactId.value = null
            }
        }
    }

    fun sendMessage(text: String) {
        val contactId = _activeContactId.value ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            val userMsg = ChatMessage(
                contactId = contactId,
                senderName = "Tú",
                isMe = true,
                content = text,
                fontColor = textFontColor.value,
                isBold = textIsBold.value,
                isItalic = textIsItalic.value,
                isUnderline = textIsUnderline.value
            )
            repository.insertMessage(userMsg)
            
            // Get contact info to respond accordingly
            val contact = repository.getContact(contactId) ?: return@launch
            
            // Trigger background simulation bot answer loop
            triggerBotResponse(contact, text)
        }
    }

    fun sendNudge() {
        val contactId = _activeContactId.value ?: return
        viewModelScope.launch {
            // Play physical vibration on sender's phone
            triggerNudgePhysicalVibe()
            
            // Play buzzer sound
            AudioSynth.playNudgeBuzz(getApplication())
            
            // Shake visual user interface
            triggerVisualShake()

            // Insert nudge chat message indicator
            val nudgeMsg = ChatMessage(
                contactId = contactId,
                senderName = "Tú",
                isMe = true,
                content = "Has enviado un zumbido. ⚡",
                isNudge = true
            )
            repository.insertMessage(nudgeMsg)

            val contact = repository.getContact(contactId) ?: return@launch
            
            // Delay and receive a nudge back occasionally!
            delay(1500)
            receiveBotNudge(contact)
        }
    }

    private suspend fun receiveBotNudge(contact: Contact) {
        // Play buzzer sound
        AudioSynth.playNudgeBuzz(getApplication())
        // Shake visual UI
        triggerVisualShake()
        // Vibrate
        triggerNudgePhysicalVibe()

        // Insert reply nudge
        val nudgeMsg = ChatMessage(
            contactId = contact.id,
            senderName = contact.name,
            isMe = false,
            content = "¡Te ha enviado un zumbido! ⚡",
            isNudge = true
        )
        repository.insertMessage(nudgeMsg)

        // Show toast notifications if chat is not actively focused on this contact
        if (_activeContactId.value != contact.id) {
            triggerMsnNotification(contact.name, "¡Te envió un zumbido!", contact.avatarIndex)
            repository.setUnreadCount(contact.id, contact.unreadCount + 1)
        }
    }

    private fun triggerVisualShake() {
        _shakeTrigger.value = _shakeTrigger.value + 1
    }

    private fun triggerNudgePhysicalVibe() {
        val vibrator = getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        vibrator?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = VibrationEffect.createWaveform(longArrayOf(0, 150, 80, 200, 80, 150), -1)
                it.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                it.vibrate(500)
            }
        }
    }

    private fun triggerMsnNotification(title: String, body: String, avatarIndex: Int) {
        viewModelScope.launch {
            _toastNotification.value = WlmNotification(title, body, avatarIndex)
            AudioSynth.playMsnMessage(getApplication())
            delay(4000)
            _toastNotification.value = null
        }
    }

    private fun triggerBotResponse(contact: Contact, userMessage: String) {
        viewModelScope.launch {
            // 1. Enter typing state after short delay
            delay(1000)
            repository.setTypingState(contact.id, true)
            
            // Keep typing for a natural 1.5 - 2.5 seconds
            val typingDuration = (1500..2500).random().toLong()
            delay(typingDuration)
            
            // 2. Fetch or generate response message
            val responseText = generateBotReplyText(contact, userMessage)
            
            // 3. Insert response message into database
            val botMsg = ChatMessage(
                contactId = contact.id,
                senderName = contact.name,
                isMe = false,
                content = responseText
            )
            repository.insertMessage(botMsg)
            
            // 4. Leave typing state and update triggers
            repository.setTypingState(contact.id, false)
            
            // If chat window is active, just play the ding sound. Otherwise trigger popup toast and badge count!
            if (_activeContactId.value == contact.id) {
                AudioSynth.playMsnMessage(getApplication())
            } else {
                triggerMsnNotification(contact.name, responseText, contact.avatarIndex)
                repository.setUnreadCount(contact.id, contact.unreadCount + 1)
            }
        }
    }

    private suspend fun generateBotReplyText(contact: Contact, userMessage: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val hasGemini = apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY"
        
        if (hasGemini) {
            try {
                return withContext(Dispatchers.IO) {
                    val prompt = """
                        You are representing a MSN Messenger (Windows Live Messenger 2012) chat contact named '${contact.name}' in Spanish.
                        Your email address is '${contact.email}'.
                        Your current connectivity status is '${contact.statusType}' and status message is '${contact.statusMessage}'.
                        The user just messaged you: '$userMessage'.
                        Respond naturally as this specific chat contact in conversational Spanish.
                        Your response MUST:
                        1. Be informal, friendly, nostalgic, or appropriate to the contact's persona.
                        2. Be extremely brief (1 to 2 short sentences max).
                        3. Use classic MSN emoji emoticons like :D, :P, xD, :O, :), ;), :-( etc.
                        4. Occasionally use slight chat abreviations (tmb, xq, dnd, msn, k, ola, tq) but keep it fully legible and fun.
                        5. Never say you are an AI. You are a real MSN user corresponding in 2012.
                        Please output ONLY the direct response text. No wrappers or introductory phrases.
                    """.trimIndent()

                    val jsonReq = JSONObject().apply {
                        put("contents", JSONArray().apply {
                            put(JSONObject().apply {
                                put("parts", JSONArray().apply {
                                    put(JSONObject().apply {
                                        put("text", prompt)
                                    })
                                })
                            })
                        })
                    }

                    val request = Request.Builder()
                        .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                        .post(jsonReq.toString().toRequestBody("application/json".toMediaType()))
                        .build()

                    okHttpClient.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) throw IOException("Failed to call Gemini API: ${response.code}")
                        val resBody = response.body?.string() ?: ""
                        val jsonRes = JSONObject(resBody)
                        val candidates = jsonRes.getJSONArray("candidates")
                        val firstCandidate = candidates.getJSONObject(0)
                        val contentObj = firstCandidate.getJSONObject("content")
                        val partsArr = contentObj.getJSONArray("parts")
                        val textAnswer = partsArr.getJSONObject(0).getString("text")
                        textAnswer.trim()
                    }
                }
            } catch (e: Exception) {
                Log.e("WLM_GEMINI", "Failed to retrieve Gemini response: ${e.message}", e)
                // Fallback to offline MSN responses
            }
        }

        // --- RETRO MSN FALLBACK ENGINE ---
        val cleanMsg = userMessage.lowercase().trim()
        val msnEmoticons = listOf(":D", ":P", "xD", ":)", ";)", ":-O", "B)", ":S", ":(")
        val randomEmo = { msnEmoticons.random() }

        return when {
            cleanMsg.contains("hola") || cleanMsg.contains("ola") || cleanMsg.contains("buenas") -> {
                val replies = listOf(
                    "¡Ey hola! ¿cómo vas? ${randomEmo()} todo bien?",
                    "¡Holaaa! dnd andabas? xd hacía rato no escribías",
                    "Aloo, qué hacías? jaja acabo de volver de la cocina"
                )
                replies.random()
            }
            cleanMsg.contains("como estas") || cleanMsg.contains("como andas") || cleanMsg.contains("qué tal") || cleanMsg.contains("que tal") -> {
                val replies = listOf(
                    "Bien bien, tmb charlando con gente por acá y escuchando algo de música. ¿Y tú? ${randomEmo()}",
                    "Todo tranqui acribillando el CS 1.6 xd ¿qué andas haciendo?",
                    "Acá andamos, un poco cansado de la oficina xq el Jefe anda insoportable hoy jajaja"
                )
                replies.random()
            }
            cleanMsg.contains("zumbido") || cleanMsg.contains("campana") || cleanMsg.contains("nudge") -> {
                listOf(
                    "¡Oye xq me das zumbido! ¡Me vibra toda la pc y se me traba el Ares! jajaja xd",
                    "¡Ay! ¡Qué susto me diste con el zumbido! Jajajaja casi tiro el café ${randomEmo()}",
                    "Zumbido devuelto!! jaja a que te tiembla la pantalla tmb xd !"
                ).random()
            }
            cleanMsg.contains("jajaja") || cleanMsg.contains("xd") || cleanMsg.contains("jeje") -> {
                listOf(
                    "Jajajaja literal xd te pasas",
                    "Jajajaja, oye viste la foto de perfil k puso Carlos? de risa xd",
                    "Jaja sipi. Che me agregas luego al Facebook? xq casi no me conecto tanto por acá"
                ).random()
            }
            cleanMsg.contains("musica") || cleanMsg.contains("cancion") || cleanMsg.contains("linkin") || cleanMsg.contains("mp3") -> {
                listOf(
                    "Uff yo ando bajando el album de Coldplay por Ares tmb, va a 10kb/s jajaja lento xd",
                    "Síi pásame tu correo y te paso un par de temas x msn! Espero que no se trabe al 99% xd",
                    "Escuchando música too, viva el Winamp de toda la vida jajaja ${randomEmo()}!"
                ).random()
            }
            cleanMsg.contains("chao") || cleanMsg.contains("adios") || cleanMsg.contains("me voy") || cleanMsg.contains("bye") || cleanMsg.contains("piro") -> {
                listOf(
                    "Dale chao, pon el subnick 'Ocupado' para saber xd un abrazo!",
                    "Nos vemos dps! Agrégalo al historial de chat p/ acordarte lo k hablamos jajaja xd. Bye!",
                    "Chaooo! Apago la compu tmb q hay tormenta y mi mamá dice que se va a quemar jajaja"
                ).random()
            }
            cleanMsg.contains("jefe") || cleanMsg.contains("trabajo") || cleanMsg.contains("compañero") -> {
                listOf(
                    "Uyy el jefe ya pasó x mi cubículo dándome tareas como loco xd dnd te escondes??",
                    "El trabajo anda super ajetreado, menos mal tengo WLM minimizado para pasar el rato jajaja ddd",
                    "Jaja tmb ando fingiendo q programula un montón para q no me digan nada xd"
                ).random()
            }
            else -> {
                val genericReplies = listOf(
                    "Oye de verdad?? Qué copado ${randomEmo()}",
                    "Jajaja sipi, comparto 100%. Por cierto, ¿viste lo que subí al Fotolog?",
                    "Ah ya veo. Oye, me ando bajando una peli por Torrent, ojalá termine de bajar mañana xd",
                    "Jajaja xd que loco. Che se me traba un toque el msn, si no respondo es q se cayó el internet",
                    "Sii tmb opino igual! Oye viste que van a cerrar el Messenger en abril del año q viene? Tristeza total :( espero q sea broma",
                    "Seee. Bueno mándame otro zumbido q ando medio dormido frente a la pantalla xd jajaja"
                )
                genericReplies.random()
            }
        }
    }
}

data class WlmNotification(
    val title: String,
    val body: String,
    val avatarIndex: Int
)
