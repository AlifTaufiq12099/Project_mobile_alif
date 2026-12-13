package com.example.aliftaufiq_3tib.Message

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.bumptech.glide.Glide
import com.example.aliftaufiq_3tib.R
import com.example.aliftaufiq_3tib.databinding.ItemMessageBinding

class MessageAdapter(
    context: Context,
    private val messages: MutableList<MessageModel>
) : ArrayAdapter<MessageModel>(context, 0, messages) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding = if (convertView == null) {
            ItemMessageBinding.inflate(LayoutInflater.from(context), parent, false).also {
                it.root.tag = it
            }
        } else {
            convertView.tag as ItemMessageBinding
        }

        val data = messages[position]
        Glide.with(context)
            .load(data.avatarUrl)
            .placeholder(R.drawable.ic_user)
            .error(R.drawable.ic_user)
            .circleCrop()
            .into(binding.avatarImg)

        binding.textSender.text = data.senderName
        binding.textMessage.text = data.messageText
        binding.textTime.text = data.time

        if (data.unreadCount > 0) {
            binding.badgeUnread.visibility = View.VISIBLE
            binding.tvUnreadCount.text = data.unreadCount.toString()
        } else {
            binding.badgeUnread.visibility = View.GONE
        }

        binding.root.setOnClickListener {
            it.animate().scaleX(0.97f).scaleY(0.97f).setDuration(70).withEndAction {
                it.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
            }.start()
            val i = Intent(context, MessageActivity::class.java)
            i.putExtra("SENDER", data.senderName)
            i.putExtra("PESAN", data.messageText)
            i.putExtra("AVATAR", data.avatarUrl)
            context.startActivity(i)
        }

        return binding.root
    }

    fun updateData(newMessages: List<MessageModel>) {
        messages.clear()
        messages.addAll(newMessages)
        notifyDataSetChanged()
    }
}
