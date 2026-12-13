package com.example.aliftaufiq_3tib.Message

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.aliftaufiq_3tib.R
import com.example.aliftaufiq_3tib.databinding.ActivityMessageBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MessageActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMessageBinding
    private lateinit var chatAdapter: ChatBubbleAdapter
    private val messages = mutableListOf<ChatBubble>()
    private val gson = Gson()
    private var senderName: String = "Pengrajin"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMessageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        senderName = intent.getStringExtra("SENDER") ?: "Pengrajin"
        val initialMessage = intent.getStringExtra("PESAN") ?: "Halo, ada yang bisa dibantu?"
        val avatarUrl = intent.getStringExtra("AVATAR")

        binding.txtnama.text = senderName
        Glide.with(this)
            .load(avatarUrl)
            .placeholder(R.drawable.ic_user)
            .error(R.drawable.ic_user)
            .circleCrop()
            .into(binding.imgAvatarChat)

        binding.btnBackChat.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        loadMessages(initialMessage)

        chatAdapter = ChatBubbleAdapter(messages)
        val layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        binding.rvChat.layoutManager = layoutManager
        binding.rvChat.adapter = chatAdapter

        binding.btnSend.setOnClickListener {
            sendCurrentMessage()
        }

        binding.etMessageInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendCurrentMessage()
                true
            } else {
                false
            }
        }
    }

    private fun loadMessages(initialMessage: String) {
        val pref = getSharedPreferences(PREF_CHAT, MODE_PRIVATE)
        val json = pref.getString(chatKey(), null)
        if (!json.isNullOrBlank()) {
            val type = object : TypeToken<List<ChatBubble>>() {}.type
            val saved: List<ChatBubble> = runCatching {
                gson.fromJson<List<ChatBubble>>(json, type)
            }.getOrDefault(emptyList())
            if (saved.isNotEmpty()) {
                messages.addAll(saved)
                return
            }
        }

        messages.add(
            ChatBubble(
                text = initialMessage,
                time = currentTime(),
                isFromMe = false
            )
        )
        saveMessages()
    }

    private fun sendCurrentMessage() {
        val text = binding.etMessageInput.text.toString().trim()
        if (text.isEmpty()) return

        binding.etMessageInput.setText("")
        val userMsg = ChatBubble(
            text = text,
            time = currentTime(),
            isFromMe = true
        )
        chatAdapter.addMessage(userMsg)
        binding.rvChat.smoothScrollToPosition(messages.lastIndex)
        saveMessages()

        // Simulasi balasan otomatis dari lawan chat
        binding.tvStatusOnline.text = "● Sedang mengetik..."
        lifecycleScope.launch {
            delay(900)
            val replyText = buildAutoReply(text)
            chatAdapter.addMessage(
                ChatBubble(
                    text = replyText,
                    time = currentTime(),
                    isFromMe = false
                )
            )
            binding.tvStatusOnline.text = "● Online"
            binding.rvChat.smoothScrollToPosition(messages.lastIndex)
            saveMessages()
        }
    }

    private fun buildAutoReply(userText: String): String {
        val q = userText.lowercase()
        return when {
            q.contains("harga") || q.contains("berapa") || q.contains("diskon") ->
                "Untuk harga sesuai katalog ya Kak, kalau ambil lebih dari 3 pcs bisa dapat potongan khusus!"
            q.contains("stok") || q.contains("ready") ->
                "Ready stok Kak! Bisa langsung dimasukkan ke keranjang dan checkout ya."
            q.contains("kirim") || q.contains("packing") || q.contains("ongkir") ->
                "Pengiriman aman pakai bubble wrap & dus tebal, diproses maksimal 1x24 jam setelah pesanan masuk."
            q.contains("custom") ->
                "Bisa banget Kak! Silakan tulis ukuran/motif yang diinginkan di catatan saat checkout ya."
            q.contains("makasih") || q.contains("terima kasih") ->
                "Sama-sama Kak! Senang bisa membantu, semoga suka dengan produk KriyaKu."
            else ->
                "Baik Kak, pesan sudah kami terima. Ada lagi yang ingin ditanyakan soal produk kami?"
        }
    }

    private fun saveMessages() {
        val pref = getSharedPreferences(PREF_CHAT, MODE_PRIVATE)
        pref.edit().putString(chatKey(), gson.toJson(messages)).apply()
    }

    private fun chatKey(): String = "chat_${senderName.trim().lowercase()}"

    private fun currentTime(): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }

    companion object {
        private const val PREF_CHAT = "chat_history_pref"
    }
}
