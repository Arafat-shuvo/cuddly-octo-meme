package com.arafat.cuddlychat

import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChatMessage(
    val id: String,
    val sender: String,
    val text: String,
    val time: String,
    val mine: Boolean
)

class ChatViewModel : ViewModel() {
    private val _messages = MutableStateFlow(
        listOf(
            ChatMessage("welcome-1", "Cuddly Chat", "Welcome! This is your new conversation space.", "09:40", false),
            ChatMessage("welcome-2", "You", "Nice! The chat interface is working.", "09:41", true)
        )
    )
    val messages = _messages.asStateFlow()

    private val _status = MutableStateFlow("Local preview • Firebase not connected")
    val status = _status.asStateFlow()
    private var registration: ListenerRegistration? = null
    private var auth: FirebaseAuth? = null
    private var firestore: FirebaseFirestore? = null

    init { connectFirebaseIfConfigured() }

    private fun connectFirebaseIfConfigured() {
        try {
            if (FirebaseApp.getApps(AppContextHolder.context).isEmpty()) {
                _status.value = "Preview mode • Add Firebase configuration"
                return
            }
            auth = FirebaseAuth.getInstance()
            firestore = FirebaseFirestore.getInstance()
            val currentAuth = auth ?: return
            if (currentAuth.currentUser != null) {
                startListening(currentAuth.currentUser!!.uid)
            } else {
                currentAuth.signInAnonymously().addOnSuccessListener {
                    it.user?.uid?.let(::startListening)
                }.addOnFailureListener { _status.value = "Firebase sign-in failed" }
            }
        } catch (_: Exception) {
            _status.value = "Preview mode • Add Firebase configuration"
        }
    }

    private fun startListening(uid: String) {
        _status.value = "Connected • General chat"
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            firestore?.collection("users")?.document(uid)?.set(
                mapOf("fcmToken" to token), com.google.firebase.firestore.SetOptions.merge()
            )
        }
        registration = firestore?.collection("rooms")?.document("general")
            ?.collection("messages")?.orderBy("createdAt")
            ?.addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                _messages.value = snapshot.documents.map { doc ->
                    val senderId = doc.getString("senderId").orEmpty()
                    ChatMessage(
                        id = doc.id,
                        sender = doc.getString("senderName") ?: "Member",
                        text = doc.getString("text").orEmpty(),
                        time = (doc.getTimestamp("createdAt")?.toDate() ?: Date()).let {
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(it)
                        },
                        mine = senderId == uid
                    )
                }
            }
    }

    fun send(raw: String) {
        val text = raw.trim()
        if (text.isEmpty()) return
        val user = auth?.currentUser
        val db = firestore
        if (user != null && db != null) {
            db.collection("rooms").document("general").collection("messages").add(
                mapOf(
                    "senderId" to user.uid,
                    "senderName" to (user.displayName ?: "You"),
                    "text" to text,
                    "createdAt" to com.google.firebase.Timestamp.now()
                )
            ).addOnFailureListener { _status.value = "Message could not be sent" }
        } else {
            val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            _messages.value = _messages.value + ChatMessage(
                id = System.nanoTime().toString(), sender = "You", text = text, time = time, mine = true
            )
        }
    }

    override fun onCleared() {
        registration?.remove()
        super.onCleared()
    }
}
