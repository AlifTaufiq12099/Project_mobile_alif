package com.example.aliftaufiq_3tib.Message

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.aliftaufiq_3tib.databinding.ItemChatReceivedBinding
import com.example.aliftaufiq_3tib.databinding.ItemChatSentBinding

data class ChatBubble(
    val text: String,
    val time: String,
    val isFromMe: Boolean
)

class ChatBubbleAdapter(
    private val items: MutableList<ChatBubble>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_RECEIVED = 0
        private const val TYPE_SENT = 1
    }

    inner class ReceivedViewHolder(val binding: ItemChatReceivedBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class SentViewHolder(val binding: ItemChatSentBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun getItemViewType(position: Int): Int {
        return if (items[position].isFromMe) TYPE_SENT else TYPE_RECEIVED
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_SENT) {
            SentViewHolder(ItemChatSentBinding.inflate(inflater, parent, false))
        } else {
            ReceivedViewHolder(ItemChatReceivedBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is SentViewHolder) {
            holder.binding.tvBubbleMessage.text = item.text
            holder.binding.tvBubbleTime.text = "${item.time} ✓✓"
        } else if (holder is ReceivedViewHolder) {
            holder.binding.tvBubbleMessage.text = item.text
            holder.binding.tvBubbleTime.text = item.time
        }
    }

    override fun getItemCount(): Int = items.size

    fun addMessage(message: ChatBubble) {
        items.add(message)
        notifyItemInserted(items.lastIndex)
    }
}
