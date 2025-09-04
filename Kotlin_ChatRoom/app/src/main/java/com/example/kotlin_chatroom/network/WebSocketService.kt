package com.example.kotlin_chatroom.network

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.example.kotlin_chatroom.data.model.ChatMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class ChatWebSocketService : Service() {

    private val scope = CoroutineScope(Dispatchers.IO + Job())
    private var webSocket: WebSocket? = null

    private val _connectionState = MutableStateFlow(false)
    val connectionState = _connectionState.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages = _messages.asStateFlow()

    private val messageChannel = Channel<ChatMessage>(Channel.BUFFERED)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val token = intent?.getStringExtra(EXTRA_TOKEN) ?: return START_NOT_STICKY
        connectWebSocket(token)
        return START_STICKY
    }

    private fun connectWebSocket(token: String) {
        val client = OkHttpClient.Builder()
            .readTimeout(0, TimeUnit.MILLISECONDS)
            .build()

        val request = Request.Builder()
            .url("ws://10.0.2.2:8000/ws/chat/?token=$token")
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                _connectionState.value = true
                Log.d(TAG, "WebSocket connected")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleIncomingMessage(text)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                _connectionState.value = false
                Log.d(TAG, "WebSocket closing: $code - $reason")
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                _connectionState.value = false
                Log.e(TAG, "WebSocket failure: ${t.message}")
            }
        })
    }

    private fun handleIncomingMessage(text: String) {
        try {
            val json = JSONObject(text)
            val type = json.getString("type")

            when (type) {
                "chat_message" -> {
                    val message = ChatMessage(
                        id = json.optInt("id", 0),
                        sender = json.getString("user"),
                        content = json.getString("message"),
                        timestamp = json.optString("timestamp", ""),
                        userId = json.optInt("user_id", 0)
                    )
                    scope.launch {
                        messageChannel.send(message)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing message: ${e.message}")
        }
    }

    fun sendMessage(content: String) {
        val message = JSONObject().apply {
            put("type", "chat_message")
            put("content", content)
        }
        webSocket?.send(message.toString())
    }

    override fun onDestroy() {
        webSocket?.close(1000, "Service destroyed")
        super.onDestroy()
    }

    companion object {
        private const val TAG = "ChatWebSocketService"
        const val EXTRA_TOKEN = "extra_token"
    }
}