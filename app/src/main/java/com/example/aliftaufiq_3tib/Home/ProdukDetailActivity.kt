package com.example.aliftaufiq_3tib.Home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.aliftaufiq_3tib.R
import com.example.aliftaufiq_3tib.data.AppDatabase
import com.example.aliftaufiq_3tib.data.ProdukImageResolver
import com.example.aliftaufiq_3tib.data.entity.CartEntity
import com.example.aliftaufiq_3tib.data.model.Produk
import com.example.aliftaufiq_3tib.data.toRupiah
import com.example.aliftaufiq_3tib.databinding.ActivityProdukDetailBinding
import kotlinx.coroutines.launch

class ProdukDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProdukDetailBinding
    private var quantity = 1
    private var hargaProduk = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityProdukDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Detail Produk"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        val nama = intent.getStringExtra(EXTRA_NAMA) ?: "Produk Kriya"
        hargaProduk = intent.getLongExtra(EXTRA_HARGA, 0L)
        val kategori = intent.getStringExtra(EXTRA_KATEGORI)?.takeIf { it.isNotBlank() } ?: "Kriya Nusantara"
        val pengrajin = intent.getStringExtra(EXTRA_PENGRAJIN)?.takeIf { it.isNotBlank() } ?: "Pengrajin Lokal"
        val gambarUrl = intent.getStringExtra(EXTRA_GAMBAR_URL).orEmpty()
        val deskripsiRaw = intent.getStringExtra(EXTRA_DESKRIPSI)
        val deskripsi = if (!deskripsiRaw.isNullOrBlank()) {
            deskripsiRaw
        } else {
            "$nama merupakan produk kerajinan tangan kategori $kategori yang dibuat secara teliti oleh $pengrajin. Cocok untuk koleksi pribadi maupun hadiah khas Nusantara."
        }

        binding.tvNamaDetail.text = nama
        binding.tvHargaDetail.text = hargaProduk.toRupiah()
        binding.tvKategoriDetail.text = kategori
        binding.tvPengrajinDetail.text = "Oleh $pengrajin"
        binding.tvDeskripsiDetail.text = deskripsi

        Glide.with(this)
            .load(ProdukImageResolver.resolve(nama, kategori, gambarUrl))
            .placeholder(R.drawable.prod_tas_rotan)
            .error(R.drawable.prod_tas_rotan)
            .centerCrop()
            .into(binding.imgProdukDetail)

        updateQtyUI()

        binding.btnMinus.setOnClickListener {
            if (quantity > 1) {
                quantity--
                updateQtyUI()
            }
        }

        binding.btnPlus.setOnClickListener {
            quantity++
            updateQtyUI()
        }

        binding.btnAddCart.setOnClickListener {
            addToCart(nama, hargaProduk, gambarUrl, quantity)
        }
    }

    private fun updateQtyUI() {
        binding.tvQty.text = quantity.toString()
        val subtotal = hargaProduk * quantity
        binding.btnAddCart.text = "+ Keranjang • ${subtotal.toRupiah()}"
    }

    private fun addToCart(nama: String, harga: Long, gambarUrl: String, qty: Int) {
        lifecycleScope.launch {
            val db = AppDatabase.getInstance(this@ProdukDetailActivity)
            val existing = db.cartDao().findByProductName(nama)
            if (existing != null) {
                db.cartDao().update(existing.copy(quantity = existing.quantity + qty))
            } else {
                db.cartDao().insert(
                    CartEntity(
                        productName = nama,
                        price = harga,
                        quantity = qty,
                        imageUrl = gambarUrl
                    )
                )
            }
            Toast.makeText(
                this@ProdukDetailActivity,
                "$nama (x$qty) ditambahkan ke keranjang",
                Toast.LENGTH_SHORT
            ).show()
            finish()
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
        const val EXTRA_NAMA = "extra_nama"
        const val EXTRA_HARGA = "extra_harga"
        const val EXTRA_KATEGORI = "extra_kategori"
        const val EXTRA_PENGRAJIN = "extra_pengrajin"
        const val EXTRA_DESKRIPSI = "extra_deskripsi"
        const val EXTRA_GAMBAR_URL = "extra_gambar_url"

        fun createIntent(context: Context, produk: Produk): Intent {
            return Intent(context, ProdukDetailActivity::class.java).apply {
                putExtra(EXTRA_NAMA, produk.nama)
                putExtra(EXTRA_HARGA, produk.harga)
                putExtra(EXTRA_KATEGORI, produk.kategori)
                putExtra(EXTRA_PENGRAJIN, produk.pengrajin)
                putExtra(EXTRA_DESKRIPSI, produk.deskripsi)
                putExtra(EXTRA_GAMBAR_URL, produk.gambarUrl)
            }
        }
    }
}
