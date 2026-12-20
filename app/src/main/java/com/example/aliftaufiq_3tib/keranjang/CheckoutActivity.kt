package com.example.aliftaufiq_3tib.keranjang

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.aliftaufiq_3tib.R
import com.example.aliftaufiq_3tib.data.AppDatabase
import com.example.aliftaufiq_3tib.data.api.RetrofitClient
import com.example.aliftaufiq_3tib.data.model.PesananRequest
import com.example.aliftaufiq_3tib.data.toRupiah
import com.example.aliftaufiq_3tib.databinding.ActivityCheckoutBinding
import kotlinx.coroutines.launch

class CheckoutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheckoutBinding
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Checkout"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        db = AppDatabase.getInstance(this)

        val total = intent.getLongExtra("total", 0L)
        val produk = intent.getStringExtra("produk") ?: "-"

        binding.tvRingkasan.text = produk
        binding.tvTotal.text = "Total: ${total.toRupiah()}"

        // Auto-isi data pembeli dari profil yang tersimpan
        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        binding.etNama.setText(sharedPref.getString("username", ""))
        binding.etHp.setText(sharedPref.getString("no_hp", ""))
        binding.etAlamat.setText(sharedPref.getString("alamat", ""))

        binding.btnKirim.setOnClickListener {
            val nama = binding.etNama.text.toString().trim()
            val hp = binding.etHp.text.toString().trim()
            val alamat = binding.etAlamat.text.toString().trim()
            val catatan = binding.etCatatan.text.toString().trim()

            if (nama.isBlank() || alamat.isBlank()) {
                Toast.makeText(
                    this, "Nama dan alamat wajib diisi", Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val body = PesananRequest(
                namaPembeli = nama,
                noHp = hp,
                alamat = alamat,
                catatan = catatan,
                produk = produk,
                total = total
            )

            binding.btnKirim.isEnabled = false
            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.pesananService.addPesanan(
                        RetrofitClient.API_KEY, body
                    )
                    if (response.isSuccessful) {
                        db.cartDao().clear()
                        Toast.makeText(
                            this@CheckoutActivity,
                            "Pesanan berhasil dikirim",
                            Toast.LENGTH_SHORT
                        ).show()
                        startActivity(Intent(this@CheckoutActivity, PesananSayaActivity::class.java))
                        finish()
                    } else {
                        binding.btnKirim.isEnabled = true
                        val err = response.errorBody()?.string()
                        Log.e("CHECKOUT", "HTTP ${response.code()}: $err")
                        Toast.makeText(
                            this@CheckoutActivity,
                            "Gagal ${response.code()}: ${err ?: ""}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } catch (e: Exception) {
                    binding.btnKirim.isEnabled = true
                    Log.e("CHECKOUT", "Gagal kirim pesanan", e)
                    Toast.makeText(
                        this@CheckoutActivity,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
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
}
