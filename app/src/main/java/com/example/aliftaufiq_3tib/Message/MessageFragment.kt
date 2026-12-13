package com.example.aliftaufiq_3tib.Message

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.example.aliftaufiq_3tib.R
import com.example.aliftaufiq_3tib.databinding.FragmentMessageBinding

class MessageFragment : Fragment() {
    private var _binding: FragmentMessageBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: MessageAdapter
    private var activeCategory = "semua"

    private val messageList = listOf(
        MessageModel("Alya", "Kak, tas anyaman rotan Lombok-nya masih ready stok?", "https://i.pravatar.cc/150?img=1", "10:24", 2, "umum"),
        MessageModel("Budi", "Bisa custom ukuran untuk kain tenun ikatnya nggak ya?", "https://i.pravatar.cc/150?img=2", "09:45", 1, "custom"),
        MessageModel("Citra", "Topeng ukir kayu jati ini bahannya pake jati tua kan Kak?", "https://i.pravatar.cc/150?img=3", "09:12", 0, "umum"),
        MessageModel("Dika", "Pesanan saya kira-kira kapan dikirim ya Kak?", "https://i.pravatar.cc/150?img=4", "Kemarin", 1, "transaksi"),
        MessageModel("Eka", "Kalo kirim ke luar pulau packing-nya aman nggak?", "https://i.pravatar.cc/150?img=5", "Kemarin", 0, "umum"),
        MessageModel("Fajar", "Cangkir keramik Kasongan kalau ambil 10 dapet diskon?", "https://i.pravatar.cc/150?img=6", "Kemarin", 0, "umum"),
        MessageModel("Gita", "Draft custom order #KRY-2408 udah saya setujui ya", "https://i.pravatar.cc/150?img=7", "12 Des", 3, "custom"),
        MessageModel("Hana", "Makasih Kak, produknya udah sampe dan bagus banget!", "https://i.pravatar.cc/150?img=8", "11 Des", 0, "transaksi"),
        MessageModel("Irfan", "Bisa minta tolong dibungkus pake kado sekalian Kak?", "https://i.pravatar.cc/150?img=9", "10 Des", 0, "transaksi"),
        MessageModel("Joko", "Halo, pembayaran via transfer bank sudah saya selesaikan", "https://i.pravatar.cc/150?img=10", "09 Des", 1, "transaksi")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMessageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Pesan & Obrolan"

        adapter = MessageAdapter(requireContext(), messageList.toMutableList())
        binding.listMessageItems.adapter = adapter

        binding.chipGroupFilterPesan.setOnCheckedStateChangeListener { _, checkedIds ->
            activeCategory = when (checkedIds.firstOrNull()) {
                R.id.chipCustomOrder -> "custom"
                R.id.chipTransaksiAktif -> "transaksi"
                else -> "semua"
            }
            applyFilters()
        }

        binding.etSearchMessage.doAfterTextChanged {
            applyFilters()
        }

        binding.listMessageItems.alpha = 0f
        binding.listMessageItems.translationY = 24f
        binding.listMessageItems.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(350)
            .start()
    }

    private fun applyFilters() {
        val query = binding.etSearchMessage.text?.toString().orEmpty().trim().lowercase()
        val filtered = messageList.filter { item ->
            val matchCat = activeCategory == "semua" || item.category == activeCategory
            val matchQuery = query.isEmpty() ||
                item.senderName.lowercase().contains(query) ||
                item.messageText.lowercase().contains(query)
            matchCat && matchQuery
        }
        adapter.updateData(filtered)
        binding.tvEmptyMessage.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
