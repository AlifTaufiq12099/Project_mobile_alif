package com.example.aliftaufiq_3tib.Home.pengrajin

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.aliftaufiq_3tib.Home.ProdukDetailActivity
import com.example.aliftaufiq_3tib.Home.anyaman.ProdukAdapter
import com.example.aliftaufiq_3tib.Message.MessageActivity
import com.example.aliftaufiq_3tib.R
import com.example.aliftaufiq_3tib.data.api.RetrofitClient
import com.example.aliftaufiq_3tib.data.model.Produk
import com.example.aliftaufiq_3tib.databinding.ActivityPengrajinDetailBinding
import kotlinx.coroutines.launch

class PengrajinDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPengrajinDetailBinding
    private lateinit var produkAdapter: ProdukAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityPengrajinDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val pengrajinId = intent.getIntExtra(EXTRA_PENGRAJIN_ID, 1)
        val pengrajin = PengrajinRepository.getById(pengrajinId) ?: PengrajinRepository.listPengrajin.first()

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = pengrajin.nama
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        binding.imgAvatarPengrajin.setImageResource(pengrajin.avatarRes)
        binding.tvNamaPengrajin.text = pengrajin.nama
        binding.tvDaerahPengrajin.text = pengrajin.daerah
        binding.tvKeahlianPengrajin.text = pengrajin.keahlian
        binding.tvStatPengrajin.text = "★ ${pengrajin.rating}  •  Pengalaman ${pengrajin.pengalaman}"
        binding.tvBioPengrajin.text = pengrajin.bio

        binding.btnChatPengrajin.setOnClickListener {
            val chatIntent = Intent(this, MessageActivity::class.java).apply {
                putExtra("SENDER", pengrajin.nama)
                putExtra("PESAN", "Halo! Saya ${pengrajin.nama} dari ${pengrajin.daerah}. Ada karya ${pengrajin.keahlian} yang ingin ditanyakan?")
            }
            startActivity(chatIntent)
        }

        produkAdapter = ProdukAdapter { produk ->
            startActivity(ProdukDetailActivity.createIntent(this, produk))
        }
        binding.rvProdukUnggulan.apply {
            layoutManager = GridLayoutManager(this@PengrajinDetailActivity, 2)
            adapter = produkAdapter
        }

        // Tampilkan langsung produk unggulan bawaan, lalu gabungkan dengan produk Supabase jika ada
        produkAdapter.updateData(pengrajin.produkUnggulan)
        loadSupabaseProductsForArtisan(pengrajin)
    }

    private fun loadSupabaseProductsForArtisan(pengrajin: Pengrajin) {
        lifecycleScope.launch {
            val remoteMatched = runCatching {
                val all = RetrofitClient.service.getProduk(RetrofitClient.API_KEY)
                all.filter { p ->
                    val artisanField = p.pengrajin.orEmpty().lowercase()
                    artisanField.contains(pengrajin.namaPendek.lowercase()) ||
                        artisanField.contains(pengrajin.nama.lowercase())
                }
            }.getOrDefault(emptyList())

            if (remoteMatched.isNotEmpty()) {
                val merged = mutableListOf<Produk>()
                val seenNames = mutableSetOf<String>()
                (remoteMatched + pengrajin.produkUnggulan).forEach { item ->
                    val key = item.nama.trim().lowercase()
                    if (seenNames.add(key)) {
                        merged.add(item)
                    }
                }
                produkAdapter.updateData(merged)
            }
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

    companion object {
        const val EXTRA_PENGRAJIN_ID = "extra_pengrajin_id"

        fun createIntent(context: Context, pengrajinId: Int): Intent {
            return Intent(context, PengrajinDetailActivity::class.java).apply {
                putExtra(EXTRA_PENGRAJIN_ID, pengrajinId)
            }
        }
    }
}
