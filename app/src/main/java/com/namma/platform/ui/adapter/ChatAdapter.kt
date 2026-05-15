package com.namma.platform.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.namma.platform.R
import com.namma.platform.data.model.ChatMessage

class ChatAdapter(
    private val context: Context,
    private val messages: MutableList<ChatMessage>
) : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    class ChatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val llUser: LinearLayout = view.findViewById(R.id.llUserMessage)
        val llBot: LinearLayout = view.findViewById(R.id.llBotMessage)
        val tvUser: TextView = view.findViewById(R.id.tvUserMessage)
        val tvBot: TextView = view.findViewById(R.id.tvBotMessage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.item_chat_message, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val message = messages[position]
        if (message.isUser) {
            holder.llUser.visibility = View.VISIBLE
            holder.llBot.visibility = View.GONE
            holder.tvUser.text = message.text
        } else {
            holder.llUser.visibility = View.GONE
            holder.llBot.visibility = View.VISIBLE
            holder.tvBot.text = message.text
        }
    }

    override fun getItemCount() = messages.size

    fun addMessage(message: ChatMessage) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }
}
