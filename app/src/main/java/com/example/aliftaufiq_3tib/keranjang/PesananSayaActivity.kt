package com.example.aliftaufiq_3tib.keranjang

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aliftaufiq_3tib.R
import com.example.aliftaufiq_3tib.data.api.RetrofitClient
import com.example.aliftaufiq_3tib.data.model.Pesanan
import com.example.aliftaufiq_3tib.databinding.ActivityPesananSayaBinding
import kotlinx.coroutines.launch

class PesananSayaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPesananSayaBinding
    private lateinit var adapter: PesananAdapter
    private var allPesanan: List<Pesanan> = emptyList()
    private var currentUser: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityPesananSayaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Pesanan Saya"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        val sharedPref = getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        currentUser = sharedPref.getString("username", "").orEmpty().trim()

        adapter = PesananAdapter()
        binding.rvPesanan.apply {
            layoutManager = LinearLayoutManager(this@PesananSayaActivity)
            adapter = this@PesananSayaActivity.adapter
        }

        binding.chipGroupPesanan.setOnCheckedStateChangeListener { _, _ ->
            applyFilter()
        }

        binding.emptyStatePesanan.setOnClickListener {
            loadPesanan()
        }

        loadPesanan()
    }

    override fun onResume() {
        super.onResume()
        loadPesanan()
    }

    private fun loadPesanan() {
        if (allPesanan.isEmpty()) {
            binding.progressPesanan.visibility = View.VISIBLE
            binding.emptyStatePesanan.visibility = View.GONE
        }

        lifecycleScope.launch {
            try {
                allPesanan = RetrofitClient.pesananService.getPesanan(RetrofitClient.API_KEY)
                binding.progressPesanan.visibility = View.GONE
                applyFilter()
            } catch (e: Exception) {
                binding.progressPesanan.visibility = View.GONE
                if (allPesanan.isEmpty()) {
                    binding.tvEmptyTitle.text = "Gagal Memuat Pesanan"
                    binding.tvEmptyDesc.text = "Ketuk di sini untuk mencoba lagi."
                    binding.emptyStatePesanan.visibility = View.VISIBLE
                }
                Toast.makeText(
                    this@PesananSayaActivity,
                    "Gagal memuat pesanan: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun applyFilter() {
        val onlyMine = binding.chipMilikSaya.isChecked
        val filtered = if (onlyMine && currentUser.isNotBlank()) {
            allPesanan.filter { it.namaPembeli.contains(currentUser, ignoreCase = true) }
        } else {
            allPesanan
        }

        adapter.updateData(filtered)
        if (filtered.isEmpty()) {
            binding.rvPesanan.visibility = View.GONE
            binding.tvEmptyTitle.text = "Belum Ada Pesanan"
            binding.tvEmptyDesc.text = if (onlyMine && currentUser.isNotBlank()) {
                "Belum ada pesanan atas nama \"$currentUser\"."
            } else {
                "Pesanan yang kamu checkout dari keranjang akan muncul di sini."
            }
            binding.emptyStatePesanan.visibility = View.VISIBLE
        } else {
            binding.rvPesanan.visibility = View.VISIBLE
            binding.emptyStatePesanan.visibility = View.GONE
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
