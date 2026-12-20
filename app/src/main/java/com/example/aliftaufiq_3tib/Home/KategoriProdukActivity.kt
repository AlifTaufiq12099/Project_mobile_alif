package com.example.aliftaufiq_3tib.Home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.aliftaufiq_3tib.Home.anyaman.ProdukAdapter
import com.example.aliftaufiq_3tib.Home.pengrajin.PengrajinRepository
import com.example.aliftaufiq_3tib.R
import com.example.aliftaufiq_3tib.data.api.RetrofitClient
import com.example.aliftaufiq_3tib.data.model.Produk
import com.example.aliftaufiq_3tib.databinding.ActivityKategoriProdukBinding
import kotlinx.coroutines.launch

class KategoriProdukActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKategoriProdukBinding
    private lateinit var adapter: ProdukAdapter
    private var kategoriProduk: List<Produk> = emptyList()
    private var kategoriName: String = KATEGORI_LAINNYA

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityKategoriProdukBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        kategoriName = intent.getStringExtra(EXTRA_KATEGORI) ?: KATEGORI_LAINNYA

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = if (kategoriName == KATEGORI_LAINNYA) "Semua Produk Kriya" else kategoriName
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        binding.tvKategoriTitle.text = if (kategoriName == KATEGORI_LAINNYA) {
            "Koleksi Lengkap Kriya Nusantara"
        } else {
            "Kategori $kategoriName"
        }
        binding.tvKategoriDesc.text = descriptionForCategory(kategoriName)

        adapter = ProdukAdapter { produk ->
            startActivity(ProdukDetailActivity.createIntent(this, produk))
        }
        binding.rvKategoriProduk.apply {
            layoutManager = GridLayoutManager(this@KategoriProdukActivity, 2)
            adapter = this@KategoriProdukActivity.adapter
        }

        binding.etSearchKategori.doAfterTextChanged { text ->
            applySearch(text?.toString().orEmpty())
        }

        loadProduk()
    }

    private fun loadProduk() {
        binding.progressKategori.visibility = View.VISIBLE
        binding.tvEmptyKategori.visibility = View.GONE

        lifecycleScope.launch {
            val remoteProduk = runCatching {
                RetrofitClient.service.getProduk(RetrofitClient.API_KEY)
            }.getOrDefault(emptyList())

            val curatedProduk = PengrajinRepository.listPengrajin.flatMap { it.produkUnggulan }

            val merged = mutableListOf<Produk>()
            val seen = mutableSetOf<String>()
            (remoteProduk + curatedProduk).forEach { item ->
                val key = item.nama.trim().lowercase()
                if (seen.add(key)) {
                    merged.add(item)
                }
            }

            kategoriProduk = filterByCategory(merged, kategoriName)
            binding.progressKategori.visibility = View.GONE
            applySearch(binding.etSearchKategori.text?.toString().orEmpty())
        }
    }

    private fun filterByCategory(all: List<Produk>, kategori: String): List<Produk> {
        if (kategori == KATEGORI_LAINNYA) return all

        val keywords = when (kategori) {
            KATEGORI_BATIK_TENUN -> listOf("batik", "tenun", "kain", "syal", "taplak")
            KATEGORI_UKIRAN_KAYU -> listOf("ukir", "kayu", "topeng", "jati", "relief", "pajangan")
            KATEGORI_KERAMIK -> listOf("keramik", "gerabah", "cangkir", "vas", "guci", "terracotta")
            KATEGORI_PERHIASAN -> listOf("perhiasan", "perak", "cincin", "anting", "kalung", "gelang")
            else -> listOf(kategori.lowercase())
        }

        return all.filter { item ->
            val combined = "${item.kategori.orEmpty()} ${item.nama} ${item.deskripsi.orEmpty()}".lowercase()
            keywords.any { combined.contains(it) }
        }
    }

    private fun applySearch(query: String) {
        val q = query.trim().lowercase()
        val filtered = if (q.isEmpty()) {
            kategoriProduk
        } else {
            kategoriProduk.filter { item ->
                item.nama.lowercase().contains(q) ||
                    item.kategori.orEmpty().lowercase().contains(q) ||
                    item.pengrajin.orEmpty().lowercase().contains(q) ||
                    item.deskripsi.orEmpty().lowercase().contains(q)
            }
        }
        adapter.updateData(filtered)
        if (filtered.isEmpty()) {
            binding.tvEmptyKategori.text = if (q.isEmpty()) {
                "Belum ada produk di kategori $kategoriName"
            } else {
                "Produk \"$query\" tidak ditemukan"
            }
            binding.tvEmptyKategori.visibility = View.VISIBLE
        } else {
            binding.tvEmptyKategori.visibility = View.GONE
        }
    }

    private fun descriptionForCategory(kategori: String): String = when (kategori) {
        KATEGORI_BATIK_TENUN -> "Kain batik tulis, tenun ikat tradisional, syal, dan tekstil etnik khas Nusantara."
        KATEGORI_UKIRAN_KAYU -> "Karya ukir kayu jati, topeng tradisional, dan hiasan relief buatan maestro ukir."
        KATEGORI_KERAMIK -> "Cangkir, vas bunga, dan gerabah tanah liat berglazur khas sentra keramik lokal."
        KATEGORI_PERHIASAN -> "Perhiasan perak tradisional dan aksesori etnik buatan tangan perajin daerah."
        else -> "Jelajahi seluruh produk kerajinan tangan pilihan dari berbagai pengrajin Nusantara."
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
        const val EXTRA_KATEGORI = "extra_kategori"
        const val KATEGORI_BATIK_TENUN = "Batik & Tenun"
        const val KATEGORI_UKIRAN_KAYU = "Ukiran Kayu"
        const val KATEGORI_KERAMIK = "Keramik"
        const val KATEGORI_PERHIASAN = "Perhiasan"
        const val KATEGORI_LAINNYA = "Lainnya"

        fun createIntent(context: Context, kategori: String): Intent {
            return Intent(context, KategoriProdukActivity::class.java).apply {
                putExtra(EXTRA_KATEGORI, kategori)
            }
        }
    }
}
