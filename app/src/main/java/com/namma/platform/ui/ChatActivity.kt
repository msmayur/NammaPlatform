package com.namma.platform.ui

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.namma.platform.R
import com.namma.platform.data.model.ChatMessage
import com.namma.platform.ui.adapter.ChatAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class ChatActivity : AppCompatActivity() {

    // ⚠️ REPLACE THIS WITH YOUR ACTUAL GEMINI API KEY
    private val GEMINI_API_KEY = "AIzaSyB-MjZ5nHnBRJIWlrlmjrKn9zXbA7SPS4s"

    private val messages = mutableListOf<ChatMessage>()
    private lateinit var adapter: ChatAdapter
    private lateinit var rvChat: RecyclerView
    private lateinit var etInput: EditText
    private lateinit var tvTyping: TextView

    private val systemPrompt = """
        You are a helpful railway assistant for Namma Platform, an Indian Railways guide app 
        for rural Karnataka passengers. You help passengers in simple Kannada and English.
        Answer questions about:
        - Train coaches (General/Unreserved, Ladies, Sleeper, AC)
        - Platform information
        - Ticket booking guidance
        - Railway rules and etiquette
        - What to do if trains are delayed
        - Luggage rules
        - Emergency contacts (Railway helpline: 139)
        Keep answers short, simple, and helpful. Use both Kannada and English when possible.
        Always be friendly and patient with rural/elderly passengers.
    """.trimIndent()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        setupViews()
        addWelcomeMessage()
    }

    private fun setupViews() {
        rvChat = findViewById(R.id.rvChat)
        etInput = findViewById(R.id.etChatInput)
        tvTyping = findViewById(R.id.tvTyping)

        adapter = ChatAdapter(this, messages)
        rvChat.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        rvChat.adapter = adapter

        findViewById<Button>(R.id.btnChatBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnSend).setOnClickListener { sendMessage() }

        // Quick question buttons
        findViewById<Button>(R.id.btnQ1).setOnClickListener {
            sendQuickMessage("ಸಾಮಾನ್ಯ ಕೋಚ್ ಎಲ್ಲಿ ಇರುತ್ತದೆ? Where is the General coach?")
        }
        findViewById<Button>(R.id.btnQ2).setOnClickListener {
            sendQuickMessage("ರೈಲು ಟಿಕೆಟ್ ಹೇಗೆ ತೆಗೆಯುವುದು? How to book a train ticket?")
        }
        findViewById<Button>(R.id.btnQ3).setOnClickListener {
            sendQuickMessage("ರೈಲು ತಡವಾದರೆ ಏನು ಮಾಡಬೇಕು? What to do if train is late?")
        }
        findViewById<Button>(R.id.btnQ4).setOnClickListener {
            sendQuickMessage("Ladies coach rules and who can travel in it?")
        }

        etInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage()
                true
            } else false
        }
    }

    private fun addWelcomeMessage() {
        val welcome = ChatMessage(
            text = "ನಮಸ್ಕಾರ! 🙏 ನಾನು ನಿಮ್ಮ ರೈಲ್ವೆ ಸಹಾಯಕ.\n\nHello! I'm your railway assistant. Ask me anything about trains, coaches, tickets, or platform information!\n\nRailway Helpline: 139",
            isUser = false
        )
        adapter.addMessage(welcome)
    }

    private fun sendQuickMessage(text: String) {
        etInput.setText(text)
        sendMessage()
    }

    private fun sendMessage() {
        val text = etInput.text.toString().trim()
        if (text.isEmpty()) return

        etInput.setText("")
        adapter.addMessage(ChatMessage(text = text, isUser = true))
        scrollToBottom()

        tvTyping.visibility = View.VISIBLE

        lifecycleScope.launch {
            val response = callGeminiAPI(text)
            tvTyping.visibility = View.GONE
            adapter.addMessage(ChatMessage(text = response, isUser = false))
            scrollToBottom()
        }
    }

    private suspend fun callGeminiAPI(userMessage: String): String {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$GEMINI_API_KEY")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.doOutput = true
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val requestBody = JSONObject().apply {
                    put("contents", JSONArray().apply {
                        put(JSONObject().apply {
                            put("role", "user")
                            put("parts", JSONArray().apply {
                                put(JSONObject().put("text", "$systemPrompt\n\nUser: $userMessage"))
                            })
                        })
                    })
                    put("generationConfig", JSONObject().apply {
                        put("maxOutputTokens", 300)
                        put("temperature", 0.7)
                    })
                }

                val writer = OutputStreamWriter(connection.outputStream)
                writer.write(requestBody.toString())
                writer.flush()
                writer.close()

                val responseCode = connection.responseCode
                if (responseCode == 200) {
                    val response = connection.inputStream.bufferedReader().readText()
                    val json = JSONObject(response)
                    json.getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text")
                } else {
                    "ಕ್ಷಮಿಸಿ, ಸಂಪರ್ಕ ಸಮಸ್ಯೆ ಇದೆ.\nSorry, connection issue. Please try again.\n\nFor urgent help call: 139"
                }
            } catch (_: Exception) {
                "ಕ್ಷಮಿಸಿ, ಸಂಪರ್ಕ ಸಮಸ್ಯೆ ಇದೆ.\nSorry, I couldn't connect. Please check your internet.\n\nRailway Helpline: 139"
            }
        }
    }

    private fun scrollToBottom() {
        if (messages.isNotEmpty()) {
            rvChat.scrollToPosition(messages.size - 1)
        }
    }
}
